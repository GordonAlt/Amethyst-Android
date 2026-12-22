package net.kdt.pojavlaunch.modmanager;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Checks mods against Modrinth by file hash and installs newer versions (the old file is kept in a backup folder). */
public final class ModUpdates {
    private ModUpdates() {}

    public interface Progress { void onProgress(String message, int done, int total); }

    public static final class Summary {
        public int total, onModrinth, updates;
    }

    private static final Pattern MC_VERSION = Pattern.compile("(?<![\\d.])1\\.\\d{1,2}(?:\\.\\d{1,2})?(?![\\d])");

    /** Loaders to ask Modrinth about, guessed from the profile's version id. */
    public static List<String> guessLoaders(String versionId) {
        List<String> l = new ArrayList<>();
        String v = versionId == null ? "" : versionId.toLowerCase(Locale.ROOT);
        if (v.contains("neoforge")) l.add("neoforge");
        else if (v.contains("forge")) l.add("forge");
        else if (v.contains("quilt")) { l.add("quilt"); l.add("fabric"); }
        else if (v.contains("fabric")) l.add("fabric");
        else { l.add("forge"); l.add("fabric"); l.add("quilt"); l.add("neoforge"); }
        return l;
    }

    /** Minecraft versions mentioned in the profile's version id (e.g. 1.7.10 from "1.7.10-Forge10.13.4.1614-1.7.10"). */
    public static List<String> guessGameVersions(String versionId) {
        List<String> l = new ArrayList<>();
        if (versionId == null) return l;
        Matcher m = MC_VERSION.matcher(versionId);
        while (m.find()) if (!l.contains(m.group())) l.add(m.group());
        return l;
    }

    public static Summary check(List<ModEntry> mods, List<String> loaders, List<String> gameVersions, Progress p) throws IOException {
        int total = mods.size(), done = 0;
        Map<String, List<ModEntry>> bySha = new LinkedHashMap<>();
        for (ModEntry e : mods) {
            if (e.sha1 == null) e.sha1 = Http.sha1(e.file);
            List<ModEntry> l = bySha.get(e.sha1);
            if (l == null) { l = new ArrayList<>(); bySha.put(e.sha1, l); }
            l.add(e);
            if (p != null) p.onProgress("Reading mods", ++done, total);
        }
        Summary s = new Summary();
        s.total = total;
        List<String> hashes = new ArrayList<>(bySha.keySet());
        for (int from = 0; from < hashes.size(); from += 100) {
            List<String> batch = hashes.subList(from, Math.min(hashes.size(), from + 100));
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("hashes", new ArrayList<Object>(batch));
            body.put("algorithm", "sha1");
            if (!loaders.isEmpty()) body.put("loaders", new ArrayList<Object>(loaders));
            if (!gameVersions.isEmpty()) body.put("game_versions", new ArrayList<Object>(gameVersions));
            if (p != null) p.onProgress("Asking Modrinth", Math.min(from + 100, hashes.size()), hashes.size());
            Map<String, Object> resp = Json.map(Json.parse(Http.post(Http.MODRINTH + "/version_files/update?algorithm=sha1", Json.stringify(body))));
            if (resp == null) resp = new LinkedHashMap<>();
            for (String h : batch) apply(bySha.get(h), Json.map(resp.get(h)));
        }
        for (ModEntry e : mods) {
            if (e.knownOnline) s.onModrinth++;
            if (e.hasUpdate) s.updates++;
        }
        return s;
    }

    /** Applies one Modrinth "latest version" answer (null = file not on Modrinth) to the entries sharing that hash. */
    static void apply(List<ModEntry> entries, Map<String, Object> version) {
        for (ModEntry e : entries) {
            e.checkedOnline = true;
            e.knownOnline = version != null;
            e.hasUpdate = false;
            e.updateVersion = e.updateUrl = e.updateFileName = e.updateSha1 = null;
            if (version == null) continue;
            List<Object> files = Json.list(version.get("files"));
            Map<String, Object> pick = null;
            if (files != null) {
                for (Object o : files) {
                    Map<String, Object> f = Json.map(o);
                    if (f == null) continue;
                    if (pick == null) pick = f;
                    if (Boolean.TRUE.equals(f.get("primary"))) { pick = f; break; }
                }
            }
            if (pick == null) continue;
            String newSha = Json.str(pick.get("hashes"), "sha1");
            String url = Json.str(pick, "url");
            if (newSha == null || url == null || newSha.equalsIgnoreCase(e.sha1)) continue;
            e.hasUpdate = true;
            e.updateSha1 = newSha;
            e.updateUrl = url;
            e.updateFileName = Json.str(pick, "filename");
            e.updateVersion = Json.str(version, "version_number");
        }
    }

    /** Downloads and installs the update. Verifies the hash, then moves the old jar to mod_manager_backup. */
    public static void install(File gameDir, ModEntry e) throws IOException {
        if (!e.hasUpdate || e.updateUrl == null) throw new IOException("No update available");
        String name = e.updateFileName == null || e.updateFileName.isEmpty() ? e.file.getName() : e.updateFileName;
        name = name.replaceAll("[\\\\/:*?\"<>|]", "_");
        if (!name.toLowerCase(Locale.ROOT).endsWith(".jar")) name += ".jar";
        File dir = e.file.getParentFile();
        File tmp = new File(dir, name + ".mm_tmp");
        try {
            Http.download(e.updateUrl, tmp);
            String got = Http.sha1(tmp);
            if (e.updateSha1 != null && !e.updateSha1.equalsIgnoreCase(got)) throw new IOException("Downloaded file failed its hash check");
            File backups = new File(gameDir, "mod_manager_backup");
            if (!backups.isDirectory() && !backups.mkdirs()) throw new IOException("Cannot create backup folder");
            File backup = new File(backups, e.file.getName() + "." + System.currentTimeMillis());
            if (!e.file.renameTo(backup)) throw new IOException("Cannot back up the old file");
            File target = new File(dir, name + (e.enabled ? "" : ModScanner.DISABLED_SUFFIX));
            if (target.exists() && !target.delete()) { backup.renameTo(e.file); throw new IOException("Cannot replace " + target.getName()); }
            if (!tmp.renameTo(target)) { backup.renameTo(e.file); throw new IOException("Cannot place the new file"); }
            e.file = target;
            e.size = target.length();
            e.mtime = target.lastModified();
            e.sha1 = got;
            String[] meta = ModMetadata.read(target);
            if (meta[0] != null) e.name = meta[0];
            e.version = meta[1] != null ? meta[1] : e.updateVersion;
            e.hasUpdate = false;
            e.edited = true;
        } finally {
            if (tmp.exists()) tmp.delete();
        }
    }
}
