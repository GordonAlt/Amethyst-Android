package net.kdt.pojavlaunch.modmanager;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** Reads a human friendly name and version out of a mod jar (Fabric, Forge/NeoForge, legacy mcmod.info). */
final class ModMetadata {
    private ModMetadata() {}

    private static final Pattern JSON_NAME = Pattern.compile("\"name\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern JSON_VERSION = Pattern.compile("\"version\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern TOML_NAME = Pattern.compile("(?m)^\\s*displayName\\s*=\\s*\"([^\"]+)\"");
    private static final Pattern TOML_VERSION = Pattern.compile("(?m)^\\s*version\\s*=\\s*\"([^\"]+)\"");
    private static final Pattern MF_TITLE = Pattern.compile("(?m)^Implementation-Title:\\s*(.+)$");
    private static final Pattern MF_VERSION = Pattern.compile("(?m)^Implementation-Version:\\s*(.+)$");

    /** @return {name, version}, either may be null. Never throws. */
    static String[] read(java.io.File jar) {
        String name = null, version = null;
        try (ZipFile zf = new ZipFile(jar)) {
            String fabric = text(zf, "fabric.mod.json");
            if (fabric != null) {
                try {
                    Map<String, Object> m = Json.map(Json.parse(fabric));
                    if (m != null) { name = Json.str(m, "name"); version = Json.str(m, "version"); }
                } catch (RuntimeException e) {
                    name = first(JSON_NAME, fabric); version = first(JSON_VERSION, fabric);
                }
            }
            if (name == null) {
                String toml = text(zf, "META-INF/mods.toml");
                if (toml == null) toml = text(zf, "META-INF/neoforge.mods.toml");
                if (toml != null) { name = first(TOML_NAME, toml); version = first(TOML_VERSION, toml); }
            }
            if (name == null) {
                String info = text(zf, "mcmod.info");
                if (info != null) { name = first(JSON_NAME, info); version = first(JSON_VERSION, info); }
            }
            String mf = null;
            if (name == null || version == null || version.startsWith("${")) {
                mf = text(zf, "META-INF/MANIFEST.MF");
                if (mf != null) {
                    if (name == null) name = first(MF_TITLE, mf);
                    if (version == null || version.startsWith("${")) version = first(MF_VERSION, mf);
                }
            }
        } catch (Exception ignored) {
            // corrupt or unreadable jar: fall back to the file name
        }
        if (version != null && version.startsWith("${")) version = null;
        return new String[]{name == null ? null : name.trim(), version == null ? null : version.trim()};
    }

    private static String first(Pattern p, String s) {
        Matcher m = p.matcher(s);
        return m.find() ? m.group(1).trim() : null;
    }

    private static String text(ZipFile zf, String entryName) throws Exception {
        ZipEntry e = zf.getEntry(entryName);
        if (e == null || e.getSize() > 512 * 1024) return null;
        try (InputStream in = zf.getInputStream(e)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0 && out.size() < 512 * 1024) out.write(buf, 0, n);
            return out.toString("UTF-8");
        }
    }
}
