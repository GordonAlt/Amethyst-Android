package net.kdt.pojavlaunch.turbo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Summarises a JDK 9+ unified GC log (-Xlog:gc). */
public final class GcLog {
    private GcLog() {}

    public static final class Stats {
        public int pauses, fullGcs;
        public double totalMs, maxMs, avgMs, p95Ms;
        public int lastHeapUsedMb = -1, lastHeapTotalMb = -1;
    }

    private static final Pattern PAUSE = Pattern.compile("Pause (\\w+).*?([0-9]+(?:\\.[0-9]+)?)ms\\s*$");
    private static final Pattern HEAP = Pattern.compile("(\\d+)M->(\\d+)M\\((\\d+)M\\)");

    public static Stats parse(String text) {
        Stats s = new Stats();
        List<Double> times = new ArrayList<>();
        for (String line : text.split("\n")) {
            Matcher m = PAUSE.matcher(line.trim());
            if (!m.find()) continue;
            double ms = Double.parseDouble(m.group(2));
            s.pauses++;
            s.totalMs += ms;
            s.maxMs = Math.max(s.maxMs, ms);
            if (m.group(1).equals("Full")) s.fullGcs++;
            times.add(ms);
            Matcher h = HEAP.matcher(line);
            if (h.find()) { s.lastHeapUsedMb = Integer.parseInt(h.group(2)); s.lastHeapTotalMb = Integer.parseInt(h.group(3)); }
        }
        if (s.pauses > 0) {
            s.avgMs = s.totalMs / s.pauses;
            Collections.sort(times);
            s.p95Ms = times.get(Math.min(times.size() - 1, (int) Math.ceil(times.size() * 0.95) - 1));
        }
        return s;
    }
}
