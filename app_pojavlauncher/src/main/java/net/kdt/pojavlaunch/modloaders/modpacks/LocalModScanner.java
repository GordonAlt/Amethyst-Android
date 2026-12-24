package net.kdt.pojavlaunch.modloaders.modpacks;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.kdt.pojavlaunch.Tools;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Reads mod jars from a mods folder, including disabled ".jar.disabled" files.
 * Everything here is synchronous and must be called from a background thread.
 */
public final class LocalModScanner {
    private static final Pattern TOML_STRING = Pattern.compile(
            "(?m)^\\s*(modId|version|displayName|logoFile|description)\\s*=\\s*\"([^\"]*)\"");
    private static final String[] ICON_CANDIDATES = new String[]{
            "icon.png", "logo.png", "pack.png"
    };

    private LocalModScanner() {}

    public static List<ModEntry> scan(File modsDir) {
        List<ModEntry> entries = new ArrayList<>();
        if (modsDir == null || !modsDir.isDirectory()) return entries;
        File[] files = modsDir.listFiles();
        if (files == null) return entries;
        for (File file : files) {
            if (!file.isFile()) continue;
            String name = file.getName();
            if (!name.endsWith(".jar") && !name.endsWith(".jar.disabled")) continue;
            entries.add(readEntry(file));
        }
        Collections.sort(entries, new Comparator<ModEntry>() {
            @Override
            public int compare(ModEntry a, ModEntry b) {
                String an = a.displayName == null ? "" : a.displayName.toLowerCase(Locale.ROOT);
                String bn = b.displayName == null ? "" : b.displayName.toLowerCase(Locale.ROOT);
                return an.compareTo(bn);
            }
        });
        return entries;
    }

    private static ModEntry readEntry(File file) {
        ModEntry entry = new ModEntry();
        entry.file = file;
        entry.fileName = file.getName();
        entry.enabled = entry.fileName.endsWith(".jar");
        entry.baseName = entry.enabled ? entry.fileName.substring(0, entry.fileName.length() - 4)
                : entry.fileName.substring(0, entry.fileName.length() - ".jar.disabled".length()) + ".jar";
        entry.displayName = stripExtension(entry.baseName);
        entry.version = "Unknown";
        entry.size = file.length();
        entry.sha1 = sha1(file);
        try (ZipFile zip = new ZipFile(file)) {
            boolean parsed = parseFabricLike(zip, "fabric.mod.json", entry)
                    || parseQuilt(zip, entry)
                    || parseForgeToml(zip, entry)
                    || parseMcmodInfo(zip, entry);
            if (!parsed) entry.broken = true;
            loadIcon(zip, entry, findIconPath(zip, entry));
        } catch (Throwable ignored) {
            // Broken or unreadable jar: keep the entry so the user can still delete or toggle it.
            entry.broken = true;
        }
        return entry;
    }

    private static String stripExtension(String name) {
        if (name == null) return "";
        if (name.toLowerCase(Locale.ROOT).endsWith(".jar")) return name.substring(0, name.length() - 4);
        return name;
    }

    private static String readEntryText(ZipFile zip, String path) throws IOException {
        ZipEntry zipEntry = zip.getEntry(path);
        if (zipEntry == null) return null;
        try (InputStream stream = zip.getInputStream(zipEntry)) {
            return Tools.read(stream);
        }
    }

    private static boolean parseFabricLike(ZipFile zip, String path, ModEntry entry) {
        try {
            String text = readEntryText(zip, path);
            if (text == null) return false;
            JsonObject root = JsonParser.parseString(text).getAsJsonObject();
            entry.modId = getString(root, "id");
            String name = getString(root, "name");
            if (name != null) entry.displayName = name;
            String version = getString(root, "version");
            if (version != null) entry.version = version;
            entry.description = getString(root, "description");
            entry.loader = "Fabric";
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean parseQuilt(ZipFile zip, ModEntry entry) {
        try {
            String text = readEntryText(zip, "quilt.mod.json");
            if (text == null) return false;
            JsonObject root = JsonParser.parseString(text).getAsJsonObject();
            JsonObject loader = root.getAsJsonObject("quilt_loader");
            if (loader == null) return false;
            entry.modId = getString(loader, "id");
            String version = getString(loader, "version");
            if (version != null) entry.version = version;
            JsonObject metadata = loader.getAsJsonObject("metadata");
            if (metadata != null) {
                String name = getString(metadata, "name");
                if (name != null) entry.displayName = name;
                entry.description = getString(metadata, "description");
            }
            entry.loader = "Quilt";
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean parseForgeToml(ZipFile zip, ModEntry entry) {
        try {
            String text = readEntryText(zip, "META-INF/mods.toml");
            if (text == null) text = readEntryText(zip, "META-INF/neoforge.mods.toml");
            if (text == null) return false;
            Matcher matcher = TOML_STRING.matcher(text);
            boolean found = false;
            while (matcher.find()) {
                String key = matcher.group(1);
                String value = matcher.group(2);
                if ("modId".equals(key) && entry.modId == null) {
                    entry.modId = value;
                    found = true;
                } else if ("version".equals(key) && "Unknown".equals(entry.version)) {
                    entry.version = value;
                } else if ("displayName".equals(key)) {
                    entry.displayName = value;
                } else if ("description".equals(key) && entry.description == null) {
                    entry.description = value;
                }
            }
            if (entry.loader == null) entry.loader = "Forge";
            return found;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean parseMcmodInfo(ZipFile zip, ModEntry entry) {
        try {
            String text = readEntryText(zip, "mcmod.info");
            if (text == null) return false;
            JsonElement root = JsonParser.parseString(text);
            JsonObject mod = null;
            if (root.isJsonArray()) {
                JsonArray array = root.getAsJsonArray();
                if (array.size() > 0 && array.get(0).isJsonObject()) mod = array.get(0).getAsJsonObject();
            } else if (root.isJsonObject()) {
                JsonObject obj = root.getAsJsonObject();
                if (obj.has("modList") && obj.get("modList").isJsonArray()) {
                    JsonArray array = obj.getAsJsonArray("modList");
                    if (array.size() > 0 && array.get(0).isJsonObject()) mod = array.get(0).getAsJsonObject();
                } else {
                    mod = obj;
                }
            }
            if (mod == null) return false;
            entry.modId = getString(mod, "modid");
            String name = getString(mod, "name");
            if (name != null) entry.displayName = name;
            String version = getString(mod, "version");
            if (version != null) entry.version = version;
            entry.description = getString(mod, "description");
            entry.loader = "Forge";
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String findIconPath(ZipFile zip, ModEntry entry) {
        List<String> candidates = new ArrayList<>();
        try {
            String modJson = readEntryText(zip, "fabric.mod.json");
            if (modJson != null) {
                JsonElement iconElement = JsonParser.parseString(modJson).getAsJsonObject().get("icon");
                if (iconElement != null) {
                    if (iconElement.isJsonPrimitive()) {
                        candidates.add(iconElement.getAsString());
                    } else if (iconElement.isJsonObject()) {
                        for (String key : iconElement.getAsJsonObject().keySet()) {
                            JsonElement value = iconElement.getAsJsonObject().get(key);
                            if (value != null && value.isJsonPrimitive()) candidates.add(value.getAsString());
                        }
                    }
                }
            }
            String quiltJson = readEntryText(zip, "quilt.mod.json");
            if (quiltJson != null) {
                JsonObject root = JsonParser.parseString(quiltJson).getAsJsonObject();
                JsonObject loader = root.getAsJsonObject("quilt_loader");
                if (loader != null) {
                    JsonObject metadata = loader.getAsJsonObject("metadata");
                    if (metadata != null) {
                        JsonElement icon = metadata.get("icon");
                        if (icon != null && icon.isJsonPrimitive()) candidates.add(icon.getAsString());
                    }
                }
            }
            String toml = readEntryText(zip, "META-INF/mods.toml");
            if (toml == null) toml = readEntryText(zip, "META-INF/neoforge.mods.toml");
            if (toml != null) {
                Matcher matcher = Pattern.compile("(?m)^\\s*logoFile\\s*=\\s*\"([^\"]+)\"").matcher(toml);
                if (matcher.find()) candidates.add(matcher.group(1));
            }
            String mcmodInfo = readEntryText(zip, "mcmod.info");
            if (mcmodInfo != null) {
                Matcher matcher = Pattern.compile("\"logoFile\"\\s*:\\s*\"([^\"]+)\"").matcher(mcmodInfo);
                if (matcher.find()) candidates.add(matcher.group(1));
            }
        } catch (Throwable ignored) {}
        if (entry.modId != null && !entry.modId.isEmpty()) {
            candidates.add("assets/" + entry.modId + "/icon.png");
            candidates.add("assets/" + entry.modId + "/logo.png");
        }
        for (String candidate : ICON_CANDIDATES) candidates.add(candidate);
        for (String path : candidates) {
            if (path == null) continue;
            String cleaned = path.startsWith("/") ? path.substring(1) : path;
            if (zip.getEntry(cleaned) != null) return cleaned;
        }
        return null;
    }

    private static void loadIcon(ZipFile zip, ModEntry entry, String iconPath) {
        if (iconPath == null) return;
        try {
            ZipEntry zipEntry = zip.getEntry(iconPath);
            if (zipEntry == null) return;
            try (InputStream stream = zip.getInputStream(zipEntry)) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                int read;
                int total = 0;
                while ((read = stream.read(buffer)) != -1 && total < 2 * 1024 * 1024) {
                    out.write(buffer, 0, read);
                    total += read;
                }
                byte[] bytes = out.toByteArray();
                Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                if (bitmap == null) return;
                if (bitmap.getWidth() > 128 || bitmap.getHeight() > 128) {
                    int max = Math.max(bitmap.getWidth(), bitmap.getHeight());
                    float scale = 128f / max;
                    Bitmap scaled = Bitmap.createScaledBitmap(bitmap,
                            Math.max(1, Math.round(bitmap.getWidth() * scale)),
                            Math.max(1, Math.round(bitmap.getHeight() * scale)), true);
                    if (scaled != bitmap) bitmap.recycle();
                    bitmap = scaled;
                }
                entry.icon = bitmap;
            }
        } catch (Throwable ignored) {}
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

    public static String sha1(File file) {
        try (FileInputStream input = new FileInputStream(file)) {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            byte[] buffer = new byte[32768];
            int read;
            while ((read = input.read(buffer)) != -1) digest.update(buffer, 0, read);
            byte[] bytes = digest.digest();
            StringBuilder sb = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) sb.append(String.format(Locale.US, "%02x", b));
            return sb.toString();
        } catch (Throwable ignored) {
            return null;
        }
    }
}
