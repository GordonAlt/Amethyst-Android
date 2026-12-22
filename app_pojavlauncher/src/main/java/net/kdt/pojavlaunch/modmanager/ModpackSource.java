package net.kdt.pojavlaunch.modmanager;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.Map;

/** Remembers where a modpack instance came from so updates can be found later (.modpack_source.json). */
public final class ModpackSource {
    public int apiSource;        // 0 = Modrinth, 1 = CurseForge (same numbers as the launcher's Constants)
    public String projectId, versionId, versionName, title, sha1;

    private static File file(File gameDir) { return new File(gameDir, ".modpack_source.json"); }

    /** Never throws: a failure here must not break a modpack install. */
    public static void write(File gameDir, int apiSource, String projectId, String versionId,
                             String versionName, String title, String sha1) {
        try {
            if (!gameDir.isDirectory() && !gameDir.mkdirs()) return;
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("apiSource", apiSource);
            if (projectId != null) m.put("projectId", projectId);
            if (versionId != null) m.put("versionId", versionId);
            if (versionName != null) m.put("versionName", versionName);
            if (title != null) m.put("title", title);
            if (sha1 != null) m.put("sha1", sha1);
            Files.write(file(gameDir).toPath(), Json.stringify(m).getBytes(StandardCharsets.UTF_8));
        } catch (Exception ignored) { /* best effort */ }
    }

    public static ModpackSource read(File gameDir) {
        try {
            File f = file(gameDir);
            if (!f.isFile()) return null;
            Map<String, Object> m = Json.map(Json.parse(new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8)));
            if (m == null) return null;
            ModpackSource s = new ModpackSource();
            Object a = m.get("apiSource");
            s.apiSource = a instanceof Number ? ((Number) a).intValue() : 0;
            s.projectId = Json.str(m, "projectId");
            s.versionId = Json.str(m, "versionId");
            s.versionName = Json.str(m, "versionName");
            s.title = Json.str(m, "title");
            s.sha1 = Json.str(m, "sha1");
            return s;
        } catch (Exception e) {
            return null;
        }
    }
}
