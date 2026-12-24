package net.kdt.pojavlaunch.modloaders.modpacks;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.modloaders.ModloaderDownloadListener;
import net.kdt.pojavlaunch.modloaders.modpacks.api.ModLoader;
import net.kdt.pojavlaunch.modloaders.modpacks.api.ModDownloader;
import net.kdt.pojavlaunch.modloaders.modpacks.models.Constants;
import net.kdt.pojavlaunch.modloaders.modpacks.models.CurseManifest;
import net.kdt.pojavlaunch.modloaders.modpacks.models.ModrinthIndex;
import net.kdt.pojavlaunch.utils.DownloadUtils;
import net.kdt.pojavlaunch.utils.ZipUtils;
import net.kdt.pojavlaunch.value.launcherprofiles.LauncherProfiles;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.zip.ZipFile;

/**
 * Network logic for mod updates and whole-modpack updates (Modrinth and CurseForge).
 * All methods are blocking and must run on a background thread.
 */
public final class ModUpdateChecker {
    private static final String MODRINTH_API = "https://api.modrinth.com/v2";
    private static final String CURSEFORGE_API = "https://api.curseforge.com/v1";
    private static final int TIMEOUT_MS = 20000;

    private ModUpdateChecker() {}

    // ---------------------------------------------------------------- helpers

    public interface ProgressListener {
        void onProgress(int percent, String message);
    }

    private static String userAgent() {
        return "Amethyst-Android/" + Tools.APP_NAME;
    }

    private static HttpURLConnection openConnection(String url, String method) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setRequestMethod(method);
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        connection.setRequestProperty("User-Agent", userAgent());
        connection.setRequestProperty("Accept", "application/json");
        return connection;
    }

    private static String readStream(InputStream stream) throws IOException {
        if (stream == null) return "";
        StringBuilder sb = new StringBuilder();
        byte[] buffer = new byte[8192];
        int read;
        while ((read = stream.read(buffer)) != -1) sb.append(new String(buffer, 0, read, StandardCharsets.UTF_8));
        return sb.toString();
    }

    private static String request(String url, String method, String body, Map<String, String> headers) throws IOException {
        HttpURLConnection connection = openConnection(url, method);
        if (headers != null) {
            for (Map.Entry<String, String> entry : headers.entrySet())
                connection.setRequestProperty(entry.getKey(), entry.getValue());
        }
        if (body != null) {
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json");
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            try (OutputStream output = connection.getOutputStream()) {
                output.write(bytes);
            }
        }
        int code = connection.getResponseCode();
        InputStream stream = code >= 200 && code < 300 ? connection.getInputStream() : connection.getErrorStream();
        String responseBody = readStream(stream);
        connection.disconnect();
        if (code < 200 || code >= 300) {
            throw new IOException("Server returned HTTP " + code + (responseBody.isEmpty() ? "" : ": " + trim(responseBody, 160)));
        }
        return responseBody;
    }

    private static String get(String url) throws IOException {
        return request(url, "GET", null, null);
    }

    private static String trim(String value, int max) {
        if (value == null) return "";
        String cleaned = value.replace('\n', ' ').replace('\r', ' ').trim();
        return cleaned.length() <= max ? cleaned : cleaned.substring(0, max) + "…";
    }

    private static String urlEncode(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8");
        } catch (Exception e) {
            return value;
        }
    }

    private static String sha1Of(File file) {
        return LocalModScanner.sha1(file);
    }

    private static boolean fileMatchesSha1(File file, String sha1) {
        if (sha1 == null || sha1.isEmpty()) return true;
        String actual = sha1Of(file);
        return actual != null && actual.equalsIgnoreCase(sha1);
    }

    private static String getString(JsonObject object, String key) {
        if (object == null) return null;
        JsonElement element = object.get(key);
        if (element == null || element.isJsonNull() || !element.isJsonPrimitive()) return null;
        try {
            return element.getAsString();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static JsonObject parseObject(String json) throws IOException {
        try {
            JsonElement element = JsonParser.parseString(json);
            if (element == null || !element.isJsonObject()) throw new IOException("Unexpected server response");
            return element.getAsJsonObject();
        } catch (IOException e) {
            throw e;
        } catch (Throwable ignored) {
            throw new IOException("Unexpected server response");
        }
    }

    private static JsonArray parseArray(String json) throws IOException {
        try {
            JsonElement element = JsonParser.parseString(json);
            if (element == null || !element.isJsonArray()) throw new IOException("Unexpected server response");
            return element.getAsJsonArray();
        } catch (IOException e) {
            throw e;
        } catch (Throwable ignored) {
            throw new IOException("Unexpected server response");
        }
    }

    // ---------------------------------------------------------------- mod update

    public static class ModUpdateResult {
        public static final int STATUS_UP_TO_DATE = 0;
        public static final int STATUS_UPDATE_AVAILABLE = 1;
        public static final int STATUS_NO_SOURCE = 2;
        public static final int STATUS_NO_COMPATIBLE = 3;

        public int status;
        public String projectId;
        public String currentVersionName;
        public String latestVersionName;
        public String url;
        public String sha1;
        public String fileName;
    }

    public static ModUpdateResult checkModUpdate(ModEntry mod, String loader, String mcVersion) throws IOException {
        ModUpdateResult result = new ModUpdateResult();
        result.currentVersionName = mod.version;
        if (mod.sha1 == null || mod.sha1.isEmpty() || mod.broken) {
            result.status = ModUpdateResult.STATUS_NO_SOURCE;
            return result;
        }
        String identifyBody = "{\"hashes\":[\"" + mod.sha1 + "\"],\"algorithm\":\"sha1\"}";
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        String identifyResponse = request(MODRINTH_API + "/version_files", "POST", identifyBody, headers);
        JsonObject identified = parseObject(identifyResponse);
        JsonObject currentVersion = identified.has(mod.sha1) && identified.get(mod.sha1).isJsonObject()
                ? identified.getAsJsonObject(mod.sha1) : null;
        if (currentVersion == null) {
            // Not a Modrinth file (for example a CurseForge jar). We cannot look for updates.
            result.status = ModUpdateResult.STATUS_NO_SOURCE;
            return result;
        }
        String projectId = getString(currentVersion, "project_id");
        String currentVersionId = getString(currentVersion, "id");
        if (projectId == null || projectId.isEmpty()) {
            result.status = ModUpdateResult.STATUS_NO_SOURCE;
            return result;
        }
        result.projectId = projectId;
        String currentName = getString(currentVersion, "name");
        if (currentName != null && !currentName.isEmpty()) result.currentVersionName = currentName;

        JsonArray versions = parseArray(get(MODRINTH_API + "/project/" + urlEncode(projectId) + "/version"));
        boolean compatibleExists = false;
        for (int i = 0; i < versions.size(); i++) {
            JsonElement element = versions.get(i);
            if (!element.isJsonObject()) continue;
            JsonObject version = element.getAsJsonObject();
            if (!matchesLoaderAndGame(version, loader, mcVersion)) continue;
            compatibleExists = true;
            String versionId = getString(version, "id");
            if (versionId != null && versionId.equals(currentVersionId)) continue;
            JsonObject file = primaryFile(version);
            if (file == null) continue;
            result.status = ModUpdateResult.STATUS_UPDATE_AVAILABLE;
            String versionName = getString(version, "name");
            result.latestVersionName = versionName != null && !versionName.isEmpty()
                    ? versionName : getString(version, "version_number");
            result.url = getString(file, "url");
            result.fileName = getString(file, "filename");
            JsonObject hashes = file.getAsJsonObject("hashes");
            result.sha1 = getString(hashes, "sha1");
            if (result.url == null) continue;
            return result;
        }
        result.status = compatibleExists ? ModUpdateResult.STATUS_UP_TO_DATE : ModUpdateResult.STATUS_NO_COMPATIBLE;
        return result;
    }

    private static boolean matchesLoaderAndGame(JsonObject version, String loader, String mcVersion) {
        if (loader != null && !loader.isEmpty()) {
            JsonElement loadersElement = version.get("loaders");
            if (loadersElement == null || !loadersElement.isJsonArray()) return false;
            boolean loaderMatch = false;
            for (JsonElement element : loadersElement.getAsJsonArray()) {
                if (element.isJsonPrimitive() && loader.equalsIgnoreCase(element.getAsString())) {
                    loaderMatch = true;
                    break;
                }
            }
            if (!loaderMatch) return false;
        }
        if (mcVersion != null && !mcVersion.isEmpty()) {
            JsonElement gamesElement = version.get("game_versions");
            if (gamesElement == null || !gamesElement.isJsonArray()) return false;
            boolean gameMatch = false;
            for (JsonElement element : gamesElement.getAsJsonArray()) {
                if (element.isJsonPrimitive() && mcVersion.equals(element.getAsString())) {
                    gameMatch = true;
                    break;
                }
            }
            if (!gameMatch) return false;
        }
        return true;
    }

    private static JsonObject primaryFile(JsonObject version) {
        JsonElement filesElement = version.get("files");
        if (filesElement == null || !filesElement.isJsonArray()) return null;
        JsonArray files = filesElement.getAsJsonArray();
        JsonObject first = null;
        for (int i = 0; i < files.size(); i++) {
            JsonElement element = files.get(i);
            if (!element.isJsonObject()) continue;
            JsonObject file = element.getAsJsonObject();
            if (first == null) first = file;
            JsonElement primary = file.get("primary");
            if (primary != null && primary.isJsonPrimitive() && primary.getAsBoolean()) return file;
        }
        return first;
    }

    /**
     * Download a mod update and replace the old file, keeping its enabled/disabled state.
     */
    public static void downloadModUpdate(ModEntry oldMod, ModUpdateResult update, File modsDir,
                                         ProgressListener listener) throws IOException {
        if (update.url == null) throw new IOException("No download URL for this update");
        if (modsDir == null) throw new IOException("Mods folder is not available");
        if (!modsDir.exists() && !modsDir.mkdirs())
            throw new IOException("Cannot create mods folder");
        String safeName = update.fileName == null ? null : new File(update.fileName).getName();
        if (safeName == null || safeName.trim().isEmpty()) {
            safeName = oldMod.baseName;
        }
        if (!safeName.endsWith(".jar")) safeName = safeName + ".jar";
        File tempFile = new File(modsDir, ".update_" + System.nanoTime() + ".tmp");
        try {
            DownloadUtils.downloadFileMonitored(update.url, tempFile, new byte[32768], (current, max) -> {
                if (listener != null) {
                    int percent = max > 0 ? (int) Math.min(99, (current * 100L) / max) : -1;
                    listener.onProgress(percent, "Downloading mod update");
                }
            });
            if (!fileMatchesSha1(tempFile, update.sha1))
                throw new IOException("Downloaded file failed hash check");
            String finalName = oldMod.enabled ? safeName : safeName + ".disabled";
            File finalFile = new File(modsDir, finalName);
            if (!oldMod.file.equals(finalFile) && oldMod.file.exists()) {
                //noinspection ResultOfMethodCallIgnored
                oldMod.file.delete();
            }
            if (finalFile.exists()) {
                //noinspection ResultOfMethodCallIgnored
                finalFile.delete();
            }
            if (!tempFile.renameTo(finalFile)) {
                // Fallback copy if rename fails across file systems
                try (FileInputStream in = new FileInputStream(tempFile);
                     OutputStream out = new java.io.FileOutputStream(finalFile)) {
                    byte[] copyBuffer = new byte[32768];
                    int copied;
                    while ((copied = in.read(copyBuffer)) != -1) out.write(copyBuffer, 0, copied);
                }
                //noinspection ResultOfMethodCallIgnored
                tempFile.delete();
            }
            if (listener != null) listener.onProgress(100, "Mod updated");
        } catch (IOException e) {
            //noinspection ResultOfMethodCallIgnored
            tempFile.delete();
            throw e;
        } catch (Throwable t) {
            //noinspection ResultOfMethodCallIgnored
            tempFile.delete();
            throw new IOException(t.getMessage() == null ? "Mod update failed" : t.getMessage(), t);
        }
    }

    // ---------------------------------------------------------------- pack update

    public static class PackUpdateResult {
        public static final int STATUS_UP_TO_DATE = 0;
        public static final int STATUS_UPDATE_AVAILABLE = 1;
        public static final int STATUS_NO_SOURCE = 2;

        public int status;
        public int apiSource;
        public String projectId;
        public String currentVersionName;
        public String latestVersionName;
        public String versionId;
        public String url;
        public String sha1;
        public String fileName;
    }

    public static PackUpdateResult checkPackUpdate(ModpackContext context, String curseforgeApiKey) throws IOException {
        PackUpdateResult result = new PackUpdateResult();
        result.apiSource = context.metadata == null ? -1 : context.metadata.apiSource;
        result.projectId = context.metadata == null ? null : context.metadata.projectId;
        result.currentVersionName = context.metadata == null ? null : context.metadata.versionName;
        if (context.metadata == null || !context.metadata.hasUpdateSource()) {
            result.status = PackUpdateResult.STATUS_NO_SOURCE;
            return result;
        }
        if (context.metadata.apiSource == Constants.SOURCE_MODRINTH) {
            checkModrinthPack(context, result);
        } else {
            checkCurseforgePack(context, result, curseforgeApiKey);
        }
        return result;
    }

    private static void checkModrinthPack(ModpackContext context, PackUpdateResult result) throws IOException {
        JsonArray versions = parseArray(get(MODRINTH_API + "/project/" + urlEncode(result.projectId) + "/version"));
        String mcVersion = context.getMcVersion();
        String loader = context.getLoaderType();
        for (int i = 0; i < versions.size(); i++) {
            JsonElement element = versions.get(i);
            if (!element.isJsonObject()) continue;
            JsonObject version = element.getAsJsonObject();
            String versionId = getString(version, "id");
            if (versionId == null || versionId.equals(context.metadata.versionId)) continue;
            if (!matchesLoaderAndGame(version, null, null)) continue;
            if (mcVersion != null && !versionHasGame(version, mcVersion)) continue;
            JsonObject file = primaryFile(version);
            if (file == null) continue;
            String url = getString(file, "url");
            if (url == null) continue;
            result.status = PackUpdateResult.STATUS_UPDATE_AVAILABLE;
            result.versionId = versionId;
            String versionName = getString(version, "name");
            result.latestVersionName = versionName != null && !versionName.isEmpty()
                    ? versionName : getString(version, "version_number");
            result.url = url;
            result.fileName = getString(file, "filename");
            result.sha1 = getString(file.getAsJsonObject("hashes"), "sha1");
            return;
        }
        result.status = PackUpdateResult.STATUS_UP_TO_DATE;
    }

    private static boolean versionHasGame(JsonObject version, String mcVersion) {
        JsonElement gamesElement = version.get("game_versions");
        if (gamesElement == null || !gamesElement.isJsonArray()) return false;
        for (JsonElement element : gamesElement.getAsJsonArray()) {
            if (element.isJsonPrimitive() && mcVersion.equals(element.getAsString())) return true;
        }
        return false;
    }

    private static Map<String, String> curseHeaders(String apiKey) {
        Map<String, String> headers = new HashMap<>();
        headers.put("x-api-key", apiKey);
        return headers;
    }

    private static void checkCurseforgePack(ModpackContext context, PackUpdateResult result, String apiKey) throws IOException {
        if (apiKey == null || apiKey.isEmpty() || "DUMMY".equals(apiKey)) {
            throw new IOException("CurseForge API key is not configured in this build");
        }
        String filesUrl = CURSEFORGE_API + "/mods/" + urlEncode(result.projectId) + "/files?index=0&pageSize=50";
        JsonObject response = parseObject(request(filesUrl, "GET", null, curseHeaders(apiKey)));
        JsonElement dataElement = response.get("data");
        if (dataElement == null || !dataElement.isJsonArray()) throw new IOException("Unexpected CurseForge response");
        JsonObject newest = null;
        for (JsonElement element : dataElement.getAsJsonArray()) {
            if (!element.isJsonObject()) continue;
            JsonObject file = element.getAsJsonObject();
            JsonElement serverPack = file.get("isServerPack");
            if (serverPack != null && serverPack.isJsonPrimitive() && serverPack.getAsBoolean()) continue;
            String id = getString(file, "id");
            if (id == null || id.equals(context.metadata.versionId)) continue;
            if (newest == null) {
                newest = file;
                continue;
            }
            String date = getString(file, "fileDate");
            String newestDate = getString(newest, "fileDate");
            if (date != null && newestDate != null && date.compareTo(newestDate) > 0) newest = file;
        }
        if (newest == null) {
            result.status = PackUpdateResult.STATUS_UP_TO_DATE;
            return;
        }
        String fileId = getString(newest, "id");
        String fileName = getString(newest, "fileName");
        result.versionId = fileId;
        result.latestVersionName = getString(newest, "displayName");
        result.fileName = fileName;
        retrieveCurseforgeHashes(newest, result);
        result.url = resolveCurseforgeDownloadUrl(result.projectId, fileId, fileName, apiKey);
        if (result.url == null) throw new IOException("Could not resolve the CurseForge download URL");
        result.status = PackUpdateResult.STATUS_UPDATE_AVAILABLE;
    }

    private static void retrieveCurseforgeHashes(JsonObject fileObject, PackUpdateResult result) {
        JsonElement hashesElement = fileObject.get("hashes");
        if (hashesElement == null || !hashesElement.isJsonArray()) return;
        for (JsonElement element : hashesElement.getAsJsonArray()) {
            if (!element.isJsonObject()) continue;
            JsonObject hash = element.getAsJsonObject();
            JsonElement algo = hash.get("algo");
            if (algo != null && algo.isJsonPrimitive() && algo.getAsInt() == 1) {
                result.sha1 = getString(hash, "value");
                return;
            }
        }
    }

    private static String resolveCurseforgeDownloadUrl(String projectId, String fileId, String fileName, String apiKey) {
        try {
            JsonObject response = parseObject(request(CURSEFORGE_API + "/mods/" + urlEncode(projectId)
                    + "/files/" + urlEncode(fileId) + "/download-url", "GET", null, curseHeaders(apiKey)));
            JsonElement data = response.get("data");
            if (data != null && data.isJsonPrimitive()) return data.getAsString();
        } catch (Throwable ignored) {}
        try {
            long id = Long.parseLong(fileId);
            return String.format(Locale.US, "https://edge.forgecdn.net/files/%d/%d/%s",
                    id / 1000, id % 1000, urlEncode(fileName));
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String getCurseforgeSha1(String projectId, String fileId, String apiKey) {
        try {
            JsonObject response = parseObject(request(CURSEFORGE_API + "/mods/" + urlEncode(projectId)
                    + "/files/" + urlEncode(fileId), "GET", null, curseHeaders(apiKey)));
            JsonObject data = response.has("data") && response.get("data").isJsonObject()
                    ? response.getAsJsonObject("data") : null;
            if (data == null) return null;
            JsonElement hashesElement = data.get("hashes");
            if (hashesElement == null || !hashesElement.isJsonArray()) return null;
            for (JsonElement element : hashesElement.getAsJsonArray()) {
                if (!element.isJsonObject()) continue;
                JsonObject hash = element.getAsJsonObject();
                JsonElement algo = hash.get("algo");
                if (algo != null && algo.isJsonPrimitive() && algo.getAsInt() == 1) return getString(hash, "value");
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static File safeChild(File root, String relativePath) throws IOException {
        String cleaned = relativePath.replace('\\', '/');
        while (cleaned.startsWith("/")) cleaned = cleaned.substring(1);
        File child = new File(root, cleaned);
        String rootPath = root.getCanonicalPath();
        String childPath = child.getCanonicalPath();
        if (!childPath.startsWith(rootPath + File.separator) && !childPath.equals(rootPath))
            throw new IOException("Unsafe path in modpack: " + relativePath);
        return child;
    }

    /**
     * Apply a pack update in place: replace pack files, apply overrides and keep user data
     * (saves, options, configs and mods not managed by the pack are untouched).
     */
    public static void applyPackUpdate(Context context, ModpackContext packContext, PackUpdateResult update,
                                       String curseforgeApiKey, ProgressListener listener) throws IOException {
        if (update.url == null) throw new IOException("No download URL for this update");
        File instanceDir = packContext.instanceDir;
        if (instanceDir == null) throw new IOException("Instance folder is not available");
        if (!instanceDir.exists() && !instanceDir.mkdirs())
            throw new IOException("Cannot create instance folder");

        File packFile = new File(Tools.DIR_CACHE, "pack_update_" + System.nanoTime()
                + (update.apiSource == Constants.SOURCE_MODRINTH ? ".mrpack" : ".cf"));
        try {
            progress(listener, 0, "Downloading modpack " + safeVersion(update.latestVersionName));
            DownloadUtils.downloadFileMonitored(update.url, packFile, new byte[32768], (current, max) -> {
                int percent = max > 0 ? (int) Math.min(35, (current * 35L) / max) : 5;
                progress(listener, percent, "Downloading modpack " + safeVersion(update.latestVersionName));
            });
            if (!fileMatchesSha1(packFile, update.sha1))
                throw new IOException("Downloaded modpack failed hash check");

            Set<String> newFiles = new HashSet<>();
            ModLoader loader;
            if (update.apiSource == Constants.SOURCE_MODRINTH) {
                loader = applyModrinthPack(packFile, instanceDir, newFiles, listener);
            } else if (update.apiSource == Constants.SOURCE_CURSEFORGE) {
                loader = applyCurseforgePack(packFile, instanceDir, newFiles, curseforgeApiKey, listener);
            } else {
                throw new IOException("Unknown modpack source");
            }

            // Update the stored metadata
            InstalledModpack metadata = packContext.metadata;
            metadata.apiSource = update.apiSource;
            metadata.projectId = update.projectId;
            metadata.versionId = update.versionId;
            metadata.versionName = update.latestVersionName;
            metadata.packFiles = newFiles.toArray(new String[0]);
            if (loader != null && loader.minecraftVersion != null) metadata.mcVersion = loader.minecraftVersion;
            if (loader != null) metadata.modLoaderVersionId = loader.getVersionId();
            metadata.title = packContext.getDisplayName();
            metadata.write(instanceDir);

            // Update the profile and install the mod loader if it changed
            if (packContext.profile != null) {
                String newVersionId = loader != null ? loader.getVersionId() : packContext.profile.lastVersionId;
                boolean changed = newVersionId != null && !newVersionId.equals(packContext.profile.lastVersionId);
                if (changed) {
                    packContext.profile.lastVersionId = newVersionId;
                    LauncherProfiles.write();
                }
                if (loader != null && changed) {
                    progress(listener, 85, "Installing mod loader");
                    installModLoader(context, loader);
                }
            }
            progress(listener, 100, "Modpack updated to " + safeVersion(update.latestVersionName));
        } finally {
            //noinspection ResultOfMethodCallIgnored
            packFile.delete();
        }
    }

    private static String safeVersion(String version) {
        return version == null || version.trim().isEmpty() ? "new version" : version.trim();
    }

    private static void progress(ProgressListener listener, int percent, String message) {
        if (listener != null) listener.onProgress(percent, message);
    }

    private static ModLoader applyModrinthPack(File packFile, File instanceDir, Set<String> newFiles,
                                                ProgressListener listener) throws IOException {
        try (ZipFile zip = new ZipFile(packFile)) {
            String indexText = Tools.read(ZipUtils.getEntryStream(zip, "modrinth.index.json"));
            ModrinthIndex index = Tools.GLOBAL_GSON.fromJson(indexText, ModrinthIndex.class);
            if (index == null || index.files == null) throw new IOException("Invalid modpack index");
            for (ModrinthIndex.ModrinthIndexFile indexFile : index.files) {
                newFiles.add(indexFile.path);
            }
            removeStalePackMods(instanceDir, newFiles);
            ModDownloader downloader = new ModDownloader(instanceDir);
            for (ModrinthIndex.ModrinthIndexFile indexFile : index.files) {
                safeChild(instanceDir, indexFile.path);
                if (indexFile.downloads == null || indexFile.downloads.length == 0) continue;
                String sha1 = indexFile.hashes == null ? null : indexFile.hashes.sha1;
                downloader.submitDownload(indexFile.fileSize, indexFile.path, sha1, indexFile.downloads);
            }
            progress(listener, 45, "Downloading pack mods");
            downloader.awaitFinish((current, max) -> {
                int percent = max > 0 ? 45 + (int) Math.min(30, (current * 30L) / max) : 60;
                progress(listener, percent, "Downloading pack mods");
            });
            progress(listener, 78, "Applying pack overrides");
            extractOverrides(zip, "overrides/", instanceDir);
            extractOverrides(zip, "client-overrides/", instanceDir);
            return createModrinthLoader(index.dependencies);
        }
    }

    private static ModLoader applyCurseforgePack(File packFile, File instanceDir, Set<String> newFiles,
                                                 String apiKey, ProgressListener listener) throws IOException {
        if (apiKey == null || apiKey.isEmpty() || "DUMMY".equals(apiKey))
            throw new IOException("CurseForge API key is not configured in this build");
        try (ZipFile zip = new ZipFile(packFile)) {
            String manifestText = Tools.read(ZipUtils.getEntryStream(zip, "manifest.json"));
            CurseManifest manifest = Tools.GLOBAL_GSON.fromJson(manifestText, CurseManifest.class);
            if (manifest == null || manifest.files == null || manifest.minecraft == null)
                throw new IOException("Invalid CurseForge manifest");
            List<String[]> downloads = new ArrayList<>();
            for (CurseManifest.CurseFile curseFile : manifest.files) {
                String projectId = String.valueOf(curseFile.projectID);
                String fileId = String.valueOf(curseFile.fileID);
                String fileName = null;
                try {
                    JsonObject fileResponse = parseObject(request(CURSEFORGE_API + "/mods/" + projectId
                            + "/files/" + fileId, "GET", null, curseHeaders(apiKey)));
                    if (fileResponse.has("data") && fileResponse.get("data").isJsonObject())
                        fileName = getString(fileResponse.getAsJsonObject("data"), "fileName");
                } catch (Throwable ignored) {}
                if (fileName == null || fileName.trim().isEmpty()) {
                    fileName = "mod_" + projectId + "_" + fileId + ".jar";
                }
                String url = resolveCurseforgeDownloadUrl(projectId, fileId, fileName, apiKey);
                if (url == null) {
                    if (curseFile.required) throw new IOException("Cannot resolve download for mod " + projectId);
                    continue;
                }
                String relativePath = "mods/" + fileName;
                newFiles.add(relativePath);
                downloads.add(new String[]{relativePath, fileId, projectId, url});
            }
            removeStalePackMods(instanceDir, newFiles);
            ModDownloader downloader = new ModDownloader(instanceDir, true);
            for (final String[] item : downloads) {
                final String relativePath = item[0];
                final String fileId = item[1];
                final String projectId = item[2];
                final String url = item[3];
                final String sha1 = getCurseforgeSha1(projectId, fileId, apiKey);
                downloader.submitDownload(1, relativePath, sha1, url);
            }
            progress(listener, 45, "Downloading pack mods");
            downloader.awaitFinish((current, max) -> {
                int percent = max > 0 ? 45 + (int) Math.min(30, (current * 30L) / max) : 60;
                progress(listener, percent, "Downloading pack mods");
            });
            progress(listener, 78, "Applying pack overrides");
            String overridesDir = manifest.overrides == null || manifest.overrides.isEmpty() ? "overrides" : manifest.overrides;
            while (overridesDir.endsWith("/")) overridesDir = overridesDir.substring(0, overridesDir.length() - 1);
            extractOverrides(zip, overridesDir + "/", instanceDir);
            return createCurseforgeLoader(manifest.minecraft);
        }
    }

    /**
     * Delete mods that were installed by the previous version of the pack but are
     * not part of the new version. User added mods are kept.
     */
    private static void removeStalePackMods(File instanceDir, Set<String> newFiles) {
        InstalledModpack metadata = InstalledModpack.read(instanceDir);
        if (metadata == null || metadata.packFiles == null) return;
        for (String oldPath : metadata.packFiles) {
            if (oldPath == null || newFiles.contains(oldPath)) continue;
            boolean isMod = oldPath.startsWith("mods/") || oldPath.endsWith(".jar") || oldPath.endsWith(".jar.disabled");
            if (!isMod) continue;
            try {
                File file = safeChild(instanceDir, oldPath);
                if (file.isFile()) {
                    //noinspection ResultOfMethodCallIgnored
                    file.delete();
                }
                String disabledName = file.getName() + ".disabled";
                File disabledFile = new File(file.getParentFile(), disabledName);
                if (disabledFile.isFile()) {
                    //noinspection ResultOfMethodCallIgnored
                    disabledFile.delete();
                }
            } catch (Throwable ignored) {}
        }
    }

    private static void extractOverrides(ZipFile zip, String prefix, File instanceDir) {
        try {
            ZipUtils.zipExtract(zip, prefix, instanceDir);
        } catch (Throwable ignored) {
            // Some packs have no overrides folder; this is normal.
        }
    }

    private static ModLoader createModrinthLoader(Map<String, String> dependencies) {
        if (dependencies == null) return null;
        String mcVersion = dependencies.get("minecraft");
        if (mcVersion == null) return null;
        String version;
        if ((version = dependencies.get("forge")) != null)
            return new ModLoader(ModLoader.MOD_LOADER_FORGE, version, mcVersion);
        if ((version = dependencies.get("fabric-loader")) != null)
            return new ModLoader(ModLoader.MOD_LOADER_FABRIC, version, mcVersion);
        if ((version = dependencies.get("quilt-loader")) != null)
            return new ModLoader(ModLoader.MOD_LOADER_QUILT, version, mcVersion);
        if ((version = dependencies.get("neoforge")) != null)
            return new ModLoader(ModLoader.MOD_LOADER_NEOFORGE, version, mcVersion);
        return null;
    }

    private static ModLoader createCurseforgeLoader(CurseManifest.CurseMinecraft minecraft) {
        if (minecraft == null || minecraft.modLoaders == null || minecraft.modLoaders.length == 0) return null;
        CurseManifest.CurseModLoader primary = null;
        for (CurseManifest.CurseModLoader modLoader : minecraft.modLoaders) {
            if (modLoader.primary) {
                primary = modLoader;
                break;
            }
        }
        if (primary == null) primary = minecraft.modLoaders[0];
        if (primary.id == null) return null;
        int dashIndex = primary.id.indexOf('-');
        if (dashIndex <= 0 || dashIndex >= primary.id.length() - 1) return null;
        String loaderName = primary.id.substring(0, dashIndex);
        String loaderVersion = primary.id.substring(dashIndex + 1);
        int loaderType;
        switch (loaderName) {
            case "forge":
                loaderType = ModLoader.MOD_LOADER_FORGE;
                break;
            case "fabric":
                loaderType = ModLoader.MOD_LOADER_FABRIC;
                break;
            case "neoforge":
                loaderType = ModLoader.MOD_LOADER_NEOFORGE;
                break;
            case "quilt":
                loaderType = ModLoader.MOD_LOADER_QUILT;
                break;
            default:
                return null;
        }
        return new ModLoader(loaderType, loaderVersion, minecraft.version);
    }

    private static void installModLoader(Context context, ModLoader loader) throws IOException {
        final Object lock = new Object();
        final File[] downloaded = new File[1];
        final Exception[] error = new Exception[1];
        final boolean[] finished = new boolean[1];
        ModloaderDownloadListener listener = new ModloaderDownloadListener() {
            @Override
            public void onDownloadFinished(File downloadedFile) {
                synchronized (lock) {
                    downloaded[0] = downloadedFile;
                    finished[0] = true;
                    lock.notifyAll();
                }
            }

            @Override
            public void onDataNotAvailable() {
                synchronized (lock) {
                    error[0] = new IOException("Failed to download mod loader information");
                    finished[0] = true;
                    lock.notifyAll();
                }
            }

            @Override
            public void onDownloadError(Exception e) {
                synchronized (lock) {
                    error[0] = e == null ? new IOException("Failed to download the mod loader") : e;
                    finished[0] = true;
                    lock.notifyAll();
                }
            }
        };
        Runnable task = loader.getDownloadTask(listener);
        if (task == null) return;
        task.run();
        synchronized (lock) {
            long deadline = System.currentTimeMillis() + 5 * 60 * 1000L;
            while (!finished[0] && error[0] == null && System.currentTimeMillis() < deadline) {
                try {
                    lock.wait(1000L);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new IOException("Mod loader installation was interrupted", e);
                }
            }
            if (error[0] != null) throw new IOException(error[0].getMessage() == null
                    ? "Mod loader install failed" : error[0].getMessage(), error[0]);
            if (downloaded[0] != null && context != null) {
                Intent intent = loader.getInstallationIntent(context, downloaded[0]);
                if (intent != null) {
                    if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(intent);
                }
            }
        }
    }
}
