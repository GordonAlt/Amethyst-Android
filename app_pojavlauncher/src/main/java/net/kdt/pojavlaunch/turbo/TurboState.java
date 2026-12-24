package net.kdt.pojavlaunch.turbo;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Properties;

/**
 * Tiny crash-safety state kept in its own file. The launcher and the game run in different Android processes, and two
 * processes sharing one SharedPreferences file can overwrite each other, so Turbo does not use it.
 */
public final class TurboState {
    private TurboState() {}

    public static final long HEALTHY_MS = 60_000L, EARLY_CRASH_MS = 90_000L;

    private static synchronized Properties load(File f) {
        Properties p = new Properties();
        try (InputStream in = new FileInputStream(f)) { p.load(in); } catch (IOException ignored) { /* first run */ }
        return p;
    }

    private static synchronized void save(File f, Properties p) {
        File tmp = new File(f.getPath() + ".tmp");
        try (OutputStream out = new FileOutputStream(tmp)) {
            p.store(out, null);
        } catch (IOException e) { return; }
        if (!tmp.renameTo(f)) { f.delete(); tmp.renameTo(f); }
    }

    public static int strikes(File f) {
        try { return Integer.parseInt(load(f).getProperty("strikes", "0")); } catch (NumberFormatException e) { return 0; }
    }

    public static void recordLaunch(File f, boolean turbo, long now) {
        Properties p = load(f);
        p.setProperty("active", String.valueOf(turbo));
        p.setProperty("start", String.valueOf(now));
        save(f, p);
    }

    /** The game stayed up long enough to count as healthy: forget earlier strikes. */
    public static void markHealthy(File f) {
        Properties p = load(f);
        p.setProperty("strikes", "0");
        p.setProperty("active", "false");
        save(f, p);
    }

    /** An early crash while tuned counts as a strike. */
    public static void recordExit(File f, int code, boolean isSignal, long now) {
        Properties p = load(f);
        boolean active = Boolean.parseBoolean(p.getProperty("active", "false"));
        long start;
        try { start = Long.parseLong(p.getProperty("start", "0")); } catch (NumberFormatException e) { start = 0; }
        if (active && start > 0 && (isSignal || code != 0) && now - start < EARLY_CRASH_MS) {
            int s;
            try { s = Integer.parseInt(p.getProperty("strikes", "0")); } catch (NumberFormatException e) { s = 0; }
            p.setProperty("strikes", String.valueOf(s + 1));
        }
        p.setProperty("active", "false");
        save(f, p);
    }
}
