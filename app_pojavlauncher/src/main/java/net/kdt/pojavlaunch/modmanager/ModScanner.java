package net.kdt.pojavlaunch.modmanager;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Finds the mods of a game directory, flips them on/off and tracks what changed since the last look. */
public final class ModScanner {
    private ModScanner() {}

    public static final String DISABLED_SUFFIX = ".disabled";
    private static final String STATE_FILE = "mod_manager_state.json";
    private static final String BACKUP_DIR = "mod_manager_backup";

    public static File modsDir(File gameDir) { return new File(gameDir, "mods"); }

    /** Lists every .jar / .jar.disabled in mods/ (and one level of sub folders such as mods/1.7.10). */
    public static List<ModEntry> scan(File gameDir) {
        List<ModEntry> out = new ArrayList<>();
        File root = modsDir(gameDir);
        collect(root, root, 0, out);
        Collections.sort(out, new Comparator<ModEntry>() {
            @Override public int compare(ModEntry a, ModEntry b) {
                return a.displayName().compareToIgnoreCase(b.displayName());
            }
        });
        return out;
    }

    private static void collect(File root, File dir, int depth, List<ModEntry> out) {
        File[] files = dir.listFiles();
        if (files == null) return;
        Arrays.sort(files);
        for (File f : files) {
            String n = f.getName();
            if (f.isDirectory()) {
                if (depth < 1 && !n.startsWith(".")) collect(root, f, depth + 1, out);
                continue;
            }
            String lower = n.toLowerCase(Locale.ROOT);
            boolean disabled = lower.endsWith(".jar" + DISABLED_SUFFIX);
            if (!disabled && !lower.endsWith(".jar")) continue;
            ModEntry e = new ModEntry();
            e.file = f;
            e.enabled = !disabled;
            e.size = f.length();
            e.mtime = f.lastModified();
            String base = disabled ? n.substring(0, n.length() - DISABLED_SUFFIX.length()) : n;
            String rel = relative(root, f.getParentFile());
            e.key = rel.isEmpty() ? base : rel + "/" + base;
            String[] meta = ModMetadata.read(f);
            e.name = meta[0] != null ? meta[0] : (base.toLowerCase(Locale.ROOT).endsWith(".jar") ? base.substring(0, base.length() - 4) : base);
            e.version = meta[1];
            out.add(e);
        }
    }

    private static String relative(File root, File dir) {
        String r = root.getAbsolutePath(), d = dir.getAbsolutePath();
        if (d.length() <= r.length()) return "";
        return d.substring(r.length() + 1).replace(File.separatorChar, '/');
    }

    /** Enable or disable a mod by renaming it. Forge/Fabric/NeoForge ignore files that don't end in .jar. */
    public static boolean setEnabled(ModEntry e, boolean enable) {
        if (e.enabled == enable) return true;
        String n = e.file.getName();
        String target = enable ? n.substring(0, n.length() - DISABLED_SUFFIX.length()) : n + DISABLED_SUFFIX;
        File dest = new File(e.file.getParentFile(), target);
        if (dest.exists() || !e.file.renameTo(dest)) return false;
        e.file = dest;
        e.enabled = enable;
        return true;
    }

    /** Moves a mod into mod_manager_backup instead of deleting it for good. */
    public static boolean remove(File gameDir, ModEntry e) {
        File dir = new File(gameDir, BACKUP_DIR);
        if (!dir.isDirectory() && !dir.mkdirs()) return false;
        File dest = new File(dir, e.file.getName() + "." + System.currentTimeMillis());
        return e.file.renameTo(dest);
    }

    /** Flags added/edited mods against the last snapshot. The first ever run just records a baseline. */
    public static void applyState(File gameDir, List<ModEntry> mods) {
        File state = new File(gameDir, STATE_FILE);
        Map<String, Object> files = null;
        if (state.isFile()) {
            try {
                Map<String, Object> root = Json.map(Json.parse(new String(Files.readAllBytes(state.toPath()), StandardCharsets.UTF_8)));
                files = root == null ? null : Json.map(root.get("files"));
            } catch (Exception ignored) { /* treat as no snapshot */ }
        }
        if (files == null) {
            writeState(gameDir, mods);
            return;
        }
        for (ModEntry e : mods) {
            Map<String, Object> old = Json.map(files.get(e.key));
            if (old == null) { e.added = true; continue; }
            long oldSize = num(old.get("size")), oldTime = num(old.get("mtime"));
            if (oldSize != e.size || Math.abs(oldTime - e.mtime) > 2000) e.edited = true;
        }
    }

    /** Remembers the current state as "seen" so added/edited flags reset. */
    public static void markSeen(File gameDir, List<ModEntry> mods) {
        writeState(gameDir, mods);
        for (ModEntry e : mods) { e.added = false; e.edited = false; }
    }

    private static long num(Object o) { return o instanceof Number ? ((Number) o).longValue() : -1; }

    private static void writeState(File gameDir, List<ModEntry> mods) {
        Map<String, Object> files = new LinkedHashMap<>();
        for (ModEntry e : mods) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("size", e.size);
            m.put("mtime", e.mtime);
            files.put(e.key, m);
        }
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("files", files);
        try {
            Files.write(new File(gameDir, STATE_FILE).toPath(), Json.stringify(root).getBytes(StandardCharsets.UTF_8));
        } catch (IOException ignored) { /* not fatal */ }
    }
}
