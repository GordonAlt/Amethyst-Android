package net.kdt.pojavlaunch.turbo;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Pure decisions of the Turbo engine (heap size, JVM flags). No Android classes, so it can be unit tested anywhere. */
public final class TurboPlan {
    private TurboPlan() {}

    private static final Pattern USER_COLLECTOR = Pattern.compile("-XX:\\+Use(Serial|Parallel|ConcMarkSweep|Z|Shenandoah|G1)GC|MaxGCPauseMillis|G1[A-Z]|-Xmn|-XX:NewSize|-XX:NewRatio");

    /**
     * Heap (MB) for a modpack. Small packs and small phones keep the stock value; big packs on big phones get a heap that
     * fits the pack, never more than 55% of the phone's RAM so Android and the GL driver keep room to breathe.
     */
    public static int heapMb(int deviceRamMb, int modCount, int defaultMb) {
        if (deviceRamMb < 5500 || modCount < 20) return defaultMb;
        int want = 1536 + 14 * modCount;
        int cap = (int) (deviceRamMb * 0.55);
        int heap = Math.min(Math.min(want, cap), 8192);
        heap = (heap / 256) * 256;
        return Math.max(heap, defaultMb);
    }

    /** Number of "performance" cores: those within 70% of the fastest core's max frequency, clamped to 2..6. */
    public static int perfCores(int[] maxFreqKhz, int totalCores) {
        int top = 0;
        if (maxFreqKhz != null) for (int f : maxFreqKhz) top = Math.max(top, f);
        int n = 0;
        if (top > 0) for (int f : maxFreqKhz) if (f >= top * 0.7) n++;
        if (n == 0) n = Math.max(2, totalCores / 2);
        return Math.max(2, Math.min(6, Math.min(n, Math.max(2, totalCores))));
    }

    public static boolean userChoseCollector(String userArgs) {
        return userArgs != null && USER_COLLECTOR.matcher(userArgs).find();
    }

    /** JVM flags for the tuned mode. Placed before the user's own arguments, so anything the user sets still wins. */
    public static List<String> jvmFlags(int javaVersion, int perfCores, String userArgs, String gcLogPath) {
        List<String> f = new ArrayList<>();
        f.add("-XX:+IgnoreUnrecognizedVMOptions");          // an unknown flag on an older JRE is skipped instead of killing the launch
        f.add("-XX:+UnlockDiagnosticVMOptions");             // BytecodeVerificationRemote is a diagnostic flag on newer JDKs
        f.add("-XX:+UnlockExperimentalVMOptions");           // the G1 young-generation sizing flags are experimental
        f.add("-XX:-UsePerfData");                           // no hsperfdata file writes
        f.add("-XX:-BytecodeVerificationRemote");            // mods are trusted: skip re-verifying thousands of classes at startup
        if (!userChoseCollector(userArgs)) {
            int par = Math.max(2, Math.min(6, perfCores));
            int conc = Math.max(1, par / 2);
            f.add("-XX:+UseG1GC");
            f.add("-XX:MaxGCPauseMillis=50");
            f.add("-XX:G1NewSizePercent=30");
            f.add("-XX:G1MaxNewSizePercent=45");
            f.add("-XX:G1HeapRegionSize=8M");
            f.add("-XX:G1ReservePercent=20");
            f.add("-XX:InitiatingHeapOccupancyPercent=15");
            f.add("-XX:G1MixedGCCountTarget=4");
            f.add("-XX:G1MixedGCLiveThresholdPercent=90");
            f.add("-XX:G1HeapWastePercent=5");
            f.add("-XX:SurvivorRatio=32");
            f.add("-XX:MaxTenuringThreshold=1");
            f.add("-XX:+ParallelRefProcEnabled");
            f.add("-XX:+DisableExplicitGC");
            f.add("-XX:+UseStringDeduplication");
            f.add("-XX:ParallelGCThreads=" + par);
            f.add("-XX:ConcGCThreads=" + conc);
        }
        if (javaVersion >= 9 && gcLogPath != null) f.add("-Xlog:gc:file=" + gcLogPath + ":uptime:filecount=2,filesize=4m");
        return f;
    }
}
