package net.kdt.pojavlaunch.turbo;

import android.os.Build;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;

/** What kind of phone we are on. */
public final class TurboDevice {
    private TurboDevice() {}

    public static int cores() { return Runtime.getRuntime().availableProcessors(); }

    /** Performance core count from the cpufreq tables (falls back to half the cores when sysfs is unreadable). */
    public static int perfCores() {
        int n = cores();
        int[] freqs = new int[n];
        for (int i = 0; i < n; i++) {
            File f = new File("/sys/devices/system/cpu/cpu" + i + "/cpufreq/cpuinfo_max_freq");
            try (BufferedReader r = new BufferedReader(new FileReader(f))) {
                freqs[i] = Integer.parseInt(r.readLine().trim());
            } catch (Exception e) {
                freqs[i] = 0;
            }
        }
        return TurboPlan.perfCores(freqs, n);
    }

    public static String describe(int ramMb) {
        String soc = Build.HARDWARE;
        return Build.MANUFACTURER + " " + Build.MODEL + " \u00b7 " + soc + " \u00b7 " + Math.round(ramMb / 1024f) + " GB \u00b7 "
                + cores() + " cores (" + perfCores() + " fast) \u00b7 Android " + Build.VERSION.RELEASE;
    }
}
