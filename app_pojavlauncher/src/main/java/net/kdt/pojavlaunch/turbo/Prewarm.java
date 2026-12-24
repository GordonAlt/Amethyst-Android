package net.kdt.pojavlaunch.turbo;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/** Reads files once so the OS keeps them in its page cache: the JVM and the mod loader then read from memory. */
public final class Prewarm {
    private Prewarm() {}

    /** @return bytes read */
    public static long run(List<File> files, long maxBytes) {
        long total = 0;
        byte[] buf = new byte[1 << 20];
        for (File f : files) {
            if (total >= maxBytes) break;
            if (f == null || !f.isFile()) continue;
            try (InputStream in = new FileInputStream(f)) {
                int n;
                while ((n = in.read(buf)) > 0) {
                    total += n;
                    if (total >= maxBytes) break;
                }
            } catch (IOException ignored) {
                // unreadable file: skip it
            }
        }
        return total;
    }

    /** All .jar / .jar.disabled-free mod jars in mods/ and one level of sub folders. */
    public static List<File> modJars(File gameDir) {
        List<File> out = new ArrayList<>();
        collect(new File(gameDir, "mods"), 0, out);
        return out;
    }

    private static void collect(File dir, int depth, List<File> out) {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.isDirectory()) { if (depth < 1 && !f.getName().startsWith(".")) collect(f, depth + 1, out); }
            else if (f.getName().endsWith(".jar")) out.add(f);
        }
    }
}
