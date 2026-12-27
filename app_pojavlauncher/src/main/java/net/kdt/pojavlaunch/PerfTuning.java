package net.kdt.pojavlaunch;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Process;
import android.preference.PreferenceManager;
import android.util.Log;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;

public final class PerfTuning {
    private static final String TAG = "PerfTuning";
    private static final String TUNING_PREFS = "amethyst_perf_tuning";
    private static volatile Boolean sRootAvailable;

    private PerfTuning() {}

    public static boolean isRootAvailable() {
        if (sRootAvailable != null) return sRootAvailable;
        synchronized (PerfTuning.class) {
            if (sRootAvailable != null) return sRootAvailable;
            boolean result = detectRoot();
            sRootAvailable = result;
            return result;
        }
    }

    private static boolean detectRoot() {
        java.lang.Process p = null;
        try {
            p = new ProcessBuilder("su", "-c", "id").start();
            final java.lang.Process process = p;
            StringBuffer output = new StringBuffer();
            Thread reader = new Thread(() -> {
                try (BufferedReader br = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        output.append(line).append('\n');
                    }
                } catch (Exception ignored) {}
            });
            reader.start();
            boolean finished = process.waitFor(3, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                reader.join(500);
                return false;
            }
            reader.join(500);
            return process.exitValue() == 0 && output.toString().contains("uid=0");
        } catch (Exception e) {
            Log.w(TAG, "Root detection failed", e);
            return false;
        } finally {
            if (p != null) p.destroy();
        }
    }

    private static SharedPreferences tuningPrefs(Context ctx) {
        return ctx.getSharedPreferences(TUNING_PREFS, Context.MODE_PRIVATE);
    }

    private static SharedPreferences defaultPrefs(Context ctx) {
        return PreferenceManager.getDefaultSharedPreferences(ctx);
    }

    private static boolean runRoot(String command) {
        if (!isRootAvailable()) return false;
        final String cmd = command;
        new Thread(() -> {
            java.lang.Process p2 = null;
            try {
                p2 = new ProcessBuilder("su", "-c", cmd).start();
                final java.lang.Process process = p2;
                Thread out = new Thread(() -> drain(process.getInputStream()));
                Thread err = new Thread(() -> drain(process.getErrorStream()));
                out.start();
                err.start();
                boolean finished = process.waitFor(10, TimeUnit.SECONDS);
                if (!finished) process.destroyForcibly();
                out.join(500);
                err.join(500);
            } catch (Exception e) {
                Log.w(TAG, "Root command failed: " + cmd, e);
            } finally {
                if (p2 != null) p2.destroy();
            }
        }, "PerfTuning-root").start();
        return true;
    }

    private static void drain(java.io.InputStream is) {
        try (java.io.InputStream s = is) {
            byte[] buf = new byte[256];
            while (s.read(buf) >= 0) {}
        } catch (Exception ignored) {}
    }

    private static void saveOriginal(Context ctx, String key, String value) {
        SharedPreferences sp = tuningPrefs(ctx);
        if (value == null) value = "";
        if (!sp.contains(key)) sp.edit().putString(key, value).apply();
    }

    private static String original(Context ctx, String key, String fallback) {
        return tuningPrefs(ctx).getString(key, fallback);
    }

    private static boolean validGovernor(String value) {
        return value != null && value.matches("[A-Za-z0-9_-]+");
    }

    public static void setCpuGovernorEnabled(Context ctx, boolean enabled) {
        if (!isRootAvailable()) return;
        if (enabled) {
            String current = readFirstLine("/sys/devices/system/cpu/cpu0/cpufreq/scaling_governor");
            if (!validGovernor(current)) current = "schedutil";
            saveOriginal(ctx, "orig_cpu_gov", current);
            runRoot("for f in /sys/devices/system/cpu/cpu*/cpufreq/scaling_governor; do [ -e \"$f\" ] && echo performance > \"$f\" 2>/dev/null; done");
        } else {
            String gov = original(ctx, "orig_cpu_gov", "schedutil");
            if (!validGovernor(gov)) gov = "schedutil";
            runRoot("for f in /sys/devices/system/cpu/cpu*/cpufreq/scaling_governor; do [ -e \"$f\" ] && echo " + gov + " > \"$f\" 2>/dev/null; done");
        }
    }

    public static void setCpuCoresOnlineEnabled(Context ctx, boolean enabled) {
        if (!isRootAvailable()) return;
        // Default state is online; turning the tweak off keeps cores online.
        runRoot("for f in /sys/devices/system/cpu/cpu*/online; do [ -e \"$f\" ] && echo 1 > \"$f\" 2>/dev/null; done");
    }

    public static void setGpuModeEnabled(Context ctx, boolean enabled) {
        if (!isRootAvailable()) return;
        if (enabled) {
            String gov = readFirstLine("/sys/class/kgsl/kgsl-3d0/devfreq/governor");
            if (!validGovernor(gov)) gov = "msm-adreno-tz";
            saveOriginal(ctx, "orig_gpu_gov", gov);
            String minFreq = readFirstLine("/sys/class/kgsl/kgsl-3d0/devfreq/min_freq");
            saveOriginal(ctx, "orig_gpu_min_freq", minFreq == null ? "" : minFreq.trim());
            String minPwr = readFirstLine("/sys/class/kgsl/kgsl-3d0/min_pwrlevel");
            saveOriginal(ctx, "orig_gpu_min_pwr", minPwr == null ? "" : minPwr.trim());
            String maxPwr = readFirstLine("/sys/class/kgsl/kgsl-3d0/max_pwrlevel");
            saveOriginal(ctx, "orig_gpu_max_pwr", maxPwr == null ? "" : maxPwr.trim());

            runRoot("f=/sys/class/kgsl/kgsl-3d0/devfreq/governor; [ -e \"$f\" ] && echo performance > \"$f\" 2>/dev/null || true");
            runRoot("f=/sys/class/kgsl/kgsl-3d0/force_clk_on; [ -e \"$f\" ] && echo 1 > \"$f\" 2>/dev/null || true");
            runRoot("f=/sys/class/kgsl/kgsl-3d0/force_bus_on; [ -e \"$f\" ] && echo 1 > \"$f\" 2>/dev/null || true");
            runRoot("f=/sys/class/kgsl/kgsl-3d0/force_rail_on; [ -e \"$f\" ] && echo 1 > \"$f\" 2>/dev/null || true");
            runRoot("f=/sys/class/kgsl/kgsl-3d0/bus_split; [ -e \"$f\" ] && echo 0 > \"$f\" 2>/dev/null || true");
            runRoot("f=/sys/class/kgsl/kgsl-3d0/min_pwrlevel; [ -e \"$f\" ] && echo 0 > \"$f\" 2>/dev/null || true");
            runRoot("f=/sys/class/kgsl/kgsl-3d0/max_pwrlevel; [ -e \"$f\" ] && echo 0 > \"$f\" 2>/dev/null || true");
        } else {
            String gov = original(ctx, "orig_gpu_gov", "msm-adreno-tz");
            if (!validGovernor(gov)) gov = "msm-adreno-tz";
            runRoot("f=/sys/class/kgsl/kgsl-3d0/devfreq/governor; [ -e \"$f\" ] && echo " + gov + " > \"$f\" 2>/dev/null || true");
            runRoot("for f in /sys/class/kgsl/kgsl-3d0/force_clk_on /sys/class/kgsl/kgsl-3d0/force_bus_on /sys/class/kgsl/kgsl-3d0/force_rail_on; do [ -e \"$f\" ] && echo 0 > \"$f\" 2>/dev/null; done");
            runRoot("f=/sys/class/kgsl/kgsl-3d0/bus_split; [ -e \"$f\" ] && echo 1 > \"$f\" 2>/dev/null || true");
            String minPwr = original(ctx, "orig_gpu_min_pwr", "");
            String maxPwr = original(ctx, "orig_gpu_max_pwr", "");
            if (minPwr.matches("[0-9]+")) runRoot("echo " + minPwr + " > /sys/class/kgsl/kgsl-3d0/min_pwrlevel 2>/dev/null || true");
            if (maxPwr.matches("[0-9]+")) runRoot("echo " + maxPwr + " > /sys/class/kgsl/kgsl-3d0/max_pwrlevel 2>/dev/null || true");
        }
    }

    public static void setGpuFreqLockEnabled(Context ctx, boolean enabled) {
        if (!isRootAvailable()) return;
        if (enabled) {
            String maxFreq = readFirstLine("/sys/class/kgsl/kgsl-3d0/devfreq/max_freq");
            if (maxFreq == null || !maxFreq.trim().matches("[0-9]+")) return;
            String minFreq = readFirstLine("/sys/class/kgsl/kgsl-3d0/devfreq/min_freq");
            saveOriginal(ctx, "orig_gpu_min_freq", minFreq == null ? "" : minFreq.trim());
            runRoot("echo " + maxFreq.trim() + " > /sys/class/kgsl/kgsl-3d0/devfreq/min_freq 2>/dev/null || true");
        } else {
            String minFreq = original(ctx, "orig_gpu_min_freq", "");
            if (minFreq.matches("[0-9]+")) {
                runRoot("echo " + minFreq + " > /sys/class/kgsl/kgsl-3d0/devfreq/min_freq 2>/dev/null || true");
            }
        }
    }

    public static void setProcessPriorityEnabled(Context ctx, boolean enabled) {
        if (enabled) {
            try {
                if (Process.getThreadPriority(Process.myTid()) > Process.THREAD_PRIORITY_DISPLAY) {
                    Process.setThreadPriority(Process.THREAD_PRIORITY_DISPLAY);
                }
            } catch (Exception e) {
                Log.w(TAG, "Could not raise thread priority", e);
            }
            if (isRootAvailable()) {
                runRoot("renice -n -10 -p " + Process.myPid() + " 2>/dev/null || true");
            }
        } else {
            try {
                Process.setThreadPriority(Process.THREAD_PRIORITY_DEFAULT);
            } catch (Exception e) {
                Log.w(TAG, "Could not reset thread priority", e);
            }
            if (isRootAvailable()) {
                runRoot("renice -n 0 -p " + Process.myPid() + " 2>/dev/null || true");
            }
        }
    }

    public static void setMasterEnabled(Context ctx, boolean enabled) {
        SharedPreferences def = defaultPrefs(ctx);
        def.edit().putBoolean("perf_master", enabled).apply();
        if (!enabled) {
            setCpuGovernorEnabled(ctx, false);
            setCpuCoresOnlineEnabled(ctx, false);
            setGpuModeEnabled(ctx, false);
            setGpuFreqLockEnabled(ctx, false);
            setProcessPriorityEnabled(ctx, false);
            // Keep sub-toggle values, but they are inactive until master is on.
        } else {
            if (def.getBoolean("perf_cpu_governor", false)) setCpuGovernorEnabled(ctx, true);
            if (def.getBoolean("perf_cpu_cores", false)) setCpuCoresOnlineEnabled(ctx, true);
            if (def.getBoolean("perf_gpu_mode", false)) setGpuModeEnabled(ctx, true);
            if (def.getBoolean("perf_gpu_freq_lock", false)) setGpuFreqLockEnabled(ctx, true);
            if (def.getBoolean("perf_process_priority", false)) setProcessPriorityEnabled(ctx, true);
        }
    }

    public static void setToggle(Context ctx, String key, boolean enabled) {
        SharedPreferences def = defaultPrefs(ctx);
        def.edit().putBoolean(key, enabled).apply();
        if (!def.getBoolean("perf_master", false)) return;
        if ("perf_cpu_governor".equals(key)) setCpuGovernorEnabled(ctx, enabled);
        else if ("perf_cpu_cores".equals(key)) setCpuCoresOnlineEnabled(ctx, enabled);
        else if ("perf_gpu_mode".equals(key)) setGpuModeEnabled(ctx, enabled);
        else if ("perf_gpu_freq_lock".equals(key)) setGpuFreqLockEnabled(ctx, enabled);
        else if ("perf_process_priority".equals(key)) setProcessPriorityEnabled(ctx, enabled);
    }

    public static void restoreDefaults(Context ctx) {
        SharedPreferences def = defaultPrefs(ctx);
        def.edit()
                .putBoolean("perf_master", false)
                .putBoolean("perf_cpu_governor", false)
                .putBoolean("perf_cpu_cores", false)
                .putBoolean("perf_gpu_mode", false)
                .putBoolean("perf_gpu_freq_lock", false)
                .putBoolean("perf_process_priority", false)
                .apply();
        setCpuGovernorEnabled(ctx, false);
        setCpuCoresOnlineEnabled(ctx, false);
        setGpuModeEnabled(ctx, false);
        setGpuFreqLockEnabled(ctx, false);
        setProcessPriorityEnabled(ctx, false);
    }

    public static void restoreSystemState(Context ctx) {
        if (!isRootAvailable()) return;
        SharedPreferences def = defaultPrefs(ctx);
        if (!def.getBoolean("perf_master", false)) return;
        if (def.getBoolean("perf_cpu_governor", false)) setCpuGovernorEnabled(ctx, false);
        if (def.getBoolean("perf_cpu_cores", false)) setCpuCoresOnlineEnabled(ctx, false);
        if (def.getBoolean("perf_gpu_mode", false)) setGpuModeEnabled(ctx, false);
        if (def.getBoolean("perf_gpu_freq_lock", false)) setGpuFreqLockEnabled(ctx, false);
        if (def.getBoolean("perf_process_priority", false)) setProcessPriorityEnabled(ctx, false);
    }

    public static void applyAtLaunch(Context ctx) {
        if (!isRootAvailable()) return;
        SharedPreferences def = defaultPrefs(ctx);
        if (!def.getBoolean("perf_master", false)) return;
        if (def.getBoolean("perf_cpu_governor", false)) setCpuGovernorEnabled(ctx, true);
        if (def.getBoolean("perf_cpu_cores", false)) setCpuCoresOnlineEnabled(ctx, true);
        if (def.getBoolean("perf_gpu_mode", false)) setGpuModeEnabled(ctx, true);
        if (def.getBoolean("perf_gpu_freq_lock", false)) setGpuFreqLockEnabled(ctx, true);
        if (def.getBoolean("perf_process_priority", false)) setProcessPriorityEnabled(ctx, true);
    }

    private static String readFirstLine(String path) {
        try (BufferedReader br = new BufferedReader(new java.io.FileReader(path))) {
            return br.readLine();
        } catch (Exception e) {
            return null;
        }
    }
}
