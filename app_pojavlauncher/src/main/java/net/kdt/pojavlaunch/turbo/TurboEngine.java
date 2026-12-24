package net.kdt.pojavlaunch.turbo;

import android.app.ActivityManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Process;

import java.io.File;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Turbo: launch-time performance engine. Sizes the heap for the modpack, tunes the JVM, warms the file cache,
 * raises the game's thread priority, and backs itself off if a tuned launch ever crashes.
 * Add -Dturbo=off to the Java arguments to disable it, or -Dturbo=force to override the safety net.
 */
public final class TurboEngine {
    private TurboEngine() {}

    private static File stateFile(Context ctx) { return new File(ctx.getFilesDir(), "turbo_state.properties"); }

    public static boolean enabled(Context ctx, String userArgs) {
        if (userArgs != null) {
            if (userArgs.contains("-Dturbo=off")) return false;
            if (userArgs.contains("-Dturbo=force")) return true;
        }
        return TurboState.strikes(stateFile(ctx)) < 2;
    }

    public static int totalRamMb(Context ctx) {
        ActivityManager am = (ActivityManager) ctx.getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(mi);
        return (int) (mi.totalMem / 1048576L);
    }

    public static int countMods(File gameDir) { return Prewarm.modJars(gameDir).size(); }

    /** The heap to use. Only changes the stock value when the user never picked an allocation themselves. */
    public static int heapMb(Context ctx, SharedPreferences launcherPrefs, File gameDir, int configuredMb, String userArgs) {
        if (gameDir == null || !enabled(ctx, userArgs) || launcherPrefs.contains("allocation")) return configuredMb;
        return TurboPlan.heapMb(totalRamMb(ctx), countMods(gameDir), configuredMb);
    }

    public static List<String> jvmFlags(Context ctx, File gameDir, int javaVersion, String userArgs) {
        if (gameDir == null || !enabled(ctx, userArgs)) return new ArrayList<>();
        String log = javaVersion >= 9 ? new File(gameDir, "turbo_gc.log").getAbsolutePath() : null;
        return TurboPlan.jvmFlags(javaVersion, TurboDevice.perfCores(), userArgs, log);
    }

    /** Start reading the JRE and mod jars into the page cache on a background thread. */
    public static void prewarm(final File gameDir, final String runtimeHome) {
        if (gameDir == null) return;
        Thread t = new Thread(() -> {
            try {
                Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND);
                List<File> files = new ArrayList<>();
                files.add(new File(runtimeHome, "lib/modules"));
                files.add(new File(runtimeHome, "lib/rt.jar"));
                files.add(new File(runtimeHome, "lib/server/libjvm.so"));
                files.addAll(Prewarm.modJars(gameDir));
                Prewarm.run(files, 3L * 1024 * 1024 * 1024);
            } catch (Throwable ignored) { /* best effort */ }
        }, "TurboPrewarm");
        t.setDaemon(true);
        t.start();
    }

    /** Threads created by the JVM launcher inherit this priority, so game, GC and JIT threads all get it. */
    public static void boostCurrentThread() {
        try {
            Process.setThreadPriority(Process.THREAD_PRIORITY_DISPLAY);
        } catch (Throwable ignored) { /* not allowed on this device: no harm */ }
    }

    public static void onLaunch(final Context ctx, final File gameDir, final int javaVersion,
                                final int heapMb, final boolean turboOn, final List<String> flags) {
        if (gameDir == null) return;
        final long start = System.currentTimeMillis();
        final File state = stateFile(ctx);
        TurboState.recordLaunch(state, turboOn, start);
        final int mods = countMods(gameDir);
        final int ram = totalRamMb(ctx);
        Thread t = new Thread(() -> {
            try {
                Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND);
                Thread.sleep(45_000L);
                boolean healthy = false;
                while (true) {
                    long up = System.currentTimeMillis() - start;
                    if (!healthy && up >= TurboState.HEALTHY_MS) {
                        TurboState.markHealthy(state);
                        healthy = true;
                    }
                    writeReport(gameDir, ram, mods, javaVersion, heapMb, turboOn, flags, up, TurboState.strikes(state));
                    Thread.sleep(30_000L);
                }
            } catch (InterruptedException ignored) {
                // stop
            } catch (Throwable ignored) {
                // reporting must never hurt the game
            }
        }, "TurboReport");
        t.setDaemon(true);
        t.start();
    }

    /** Called when the game ends. An early crash while tuned counts as a strike; two strikes switch the tuning off. */
    public static void onGameExit(Context ctx, int code, boolean isSignal) {
        TurboState.recordExit(stateFile(ctx), code, isSignal, System.currentTimeMillis());
    }

    static String report(String device, int mods, int javaVersion, int heapMb, boolean turboOn, List<String> flags, long uptimeMs,
                         GcLog.Stats gc, int strikes) {
        StringBuilder sb = new StringBuilder();
        sb.append("Amethyst Turbo report \u00b7 updated ").append(new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date())).append('\n');
        sb.append("Device: ").append(device).append('\n');
        sb.append("Pack:   ").append(mods).append(" mods \u00b7 Java ").append(javaVersion).append(" \u00b7 heap ").append(heapMb).append(" MB\n");
        sb.append("Turbo:  ").append(turboOn ? "ON" : "OFF" + (strikes >= 2 ? " (switched off after 2 early crashes; add -Dturbo=force to retry)" : ""))
                .append(" \u00b7 ").append(flags.size()).append(" JVM flags\n");
        sb.append("Uptime: ").append(uptimeMs / 60000).append("m ").append((uptimeMs / 1000) % 60).append("s\n");
        if (gc == null) {
            sb.append("GC:     no log (Java 8 or not started yet)\n");
        } else if (gc.pauses == 0) {
            sb.append("GC:     no pauses recorded yet\n");
        } else {
            sb.append(String.format(Locale.US, "GC:     %d pauses \u00b7 total %.2f s (%.2f%% of runtime) \u00b7 avg %.1f ms \u00b7 p95 %.1f ms \u00b7 max %.1f ms \u00b7 full GCs %d\n",
                    gc.pauses, gc.totalMs / 1000.0, uptimeMs > 0 ? gc.totalMs * 100.0 / uptimeMs : 0.0, gc.avgMs, gc.p95Ms, gc.maxMs, gc.fullGcs));
            if (gc.lastHeapTotalMb > 0) sb.append("Heap:   ").append(gc.lastHeapUsedMb).append(" / ").append(gc.lastHeapTotalMb).append(" MB after last GC\n");
        }
        sb.append("Lower GC time and fewer full GCs = smoother game. Compare against a run with -Dturbo=off.\n");
        return sb.toString();
    }

    private static void writeReport(File gameDir, int ram, int mods, int javaVersion, int heapMb, boolean turboOn, List<String> flags,
                                    long uptimeMs, int strikes) {
        GcLog.Stats gc = null;
        try {
            File log = new File(gameDir, "turbo_gc.log");
            if (log.isFile()) {
                StringBuilder all = new StringBuilder();
                File old = new File(gameDir, "turbo_gc.log.0");
                if (old.isFile() && old.length() < 8L * 1024 * 1024) all.append(new String(Files.readAllBytes(old.toPath()), StandardCharsets.UTF_8)).append('\n');
                if (log.length() < 8L * 1024 * 1024) all.append(new String(Files.readAllBytes(log.toPath()), StandardCharsets.UTF_8));
                gc = GcLog.parse(all.toString());
            }
        } catch (Exception ignored) { /* report without GC numbers */ }
        try (FileWriter w = new FileWriter(new File(gameDir, "turbo_report.txt"))) {
            w.write(report(TurboDevice.describe(ram), mods, javaVersion, heapMb, turboOn, flags, uptimeMs, gc, strikes));
        } catch (Exception ignored) { /* not fatal */ }
    }
}
