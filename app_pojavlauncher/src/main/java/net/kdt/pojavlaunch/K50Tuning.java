package net.kdt.pojavlaunch;

import android.os.Build;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.Locale;

/**
 * Device gate for the Redmi K50 Gaming Edition tuning.
 *
 * Target phone: Redmi K50 Gaming Edition (codename "rubens"), Snapdragon 8 Gen 1
 * (SM8450, "taro"), Adreno 730, 8 CPU cores: cpu0-3 = Cortex-A510 little,
 * cpu4-6 = Cortex-A710 performance, cpu7 = Cortex-X2 prime.
 *
 * Every tuning change in this build checks {@link #isK50Gaming()}. If the check is
 * false, the launcher behaves exactly as before.
 */
public final class K50Tuning {
    /** Suggested heap size on this phone: 4 GB gives shorter GC pauses than 6 GB. */
    public static final int DEFAULT_HEAP_MB = 4096;
    /** The 4 big (performance) cores on Snapdragon 8 Gen 1 are cpu4, cpu5, cpu6 and cpu7. */
    public static final int BIG_CORE_FIRST = 4;
    public static final int BIG_CORE_LAST = 7;
    public static final int BIG_CORE_COUNT = 4;

    private static Boolean sIsK50Gaming;

    private K50Tuning() {}

    public static synchronized boolean isK50Gaming() {
        if (sIsK50Gaming == null) sIsK50Gaming = detect();
        return sIsK50Gaming;
    }

    private static boolean detect() {
        String model = lower(Build.MODEL);
        String hardware = lower(Build.HARDWARE);
        String device = lower(Build.DEVICE);
        String board = lower(Build.BOARD);
        String product = lower(Build.PRODUCT);

        // Redmi K50 Gaming Edition and POCO F4 GT are the same phone (codename "rubens").
        // Model numbers: 21021213G, 21121210C (Redmi K50 Gaming), 21121210G (POCO F4 GT).
        if (containsAny(hardware, "rubens") || containsAny(device, "rubens")
                || containsAny(board, "rubens") || containsAny(product, "rubens")
                || containsAny(model, "rubens")) {
            return true;
        }
        if (containsAny(model, "21021213") || containsAny(model, "21121210")
                || containsAny(model, "k50 gaming") || containsAny(model, "k50g")
                || containsAny(model, "poco f4 gt")) {
            return true;
        }

        // Fallback when the model name is different: Snapdragon 8 Gen 1 (SM8450) plus Adreno 730.
        String socModel = "";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) socModel = lower(Build.SOC_MODEL);
        String cpuHardware = lower(readCpuInfoHardware());
        boolean isSnapdragon8Gen1 = containsAny(socModel, "sm8450") || containsAny(socModel, "8 gen 1")
                || containsAny(hardware, "taro") || containsAny(hardware, "sm8450")
                || containsAny(cpuHardware, "taro") || containsAny(cpuHardware, "sm8450");
        if (!isSnapdragon8Gen1) return false;
        // SM8450 always has Adreno 730. Check the GPU model when the sysfs file is readable.
        String gpuModel = lower(readFirstLine("/sys/class/kgsl/kgsl-3d0/gpu_model"));
        return gpuModel.isEmpty() || gpuModel.contains("730");
    }

    private static boolean containsAny(String value, String part) {
        return value != null && value.contains(part);
    }

    private static String lower(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }

    private static String readCpuInfoHardware() {
        try (BufferedReader br = new BufferedReader(new FileReader("/proc/cpuinfo"))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.toLowerCase(Locale.ROOT).startsWith("hardware")) return line;
            }
        } catch (Exception ignored) {}
        return "";
    }

    private static String readFirstLine(String path) {
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line = br.readLine();
            return line == null ? "" : line;
        } catch (Exception ignored) {
            return "";
        }
    }
}
