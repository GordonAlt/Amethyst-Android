package net.kdt.pojavlaunch.customcontrols;

import android.content.Context;
import android.util.Log;

import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.value.launcherprofiles.LauncherProfiles;

import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.util.HashSet;
import java.util.Set;

public class LauncherControlBridge {

    private static final Object LOCK = new Object();
    private static final Set<String> held = new HashSet<String>();
    private static volatile File heldFile = null;

    public static void setHeldFile(File f) {
        heldFile = f;
    }

    public static void init(Context context) {
        if (heldFile == null) {
            try {
                File gameDir = Tools.getGameDirPath(LauncherProfiles.getCurrentProfile());
                heldFile = new File(gameDir, "amethyst-held.txt");
                Log.i("LauncherControlBridge", "Held file (init): " + heldFile.getAbsolutePath());
            } catch (Throwable t) {
                Log.e("LauncherControlBridge", "init failed", t);
            }
        } else {
            Log.i("LauncherControlBridge", "Held file (preset): " + heldFile.getAbsolutePath());
        }
    }

    public static void hold(String actionId, boolean down) {
        if (actionId == null || actionId.trim().isEmpty()) return;
        actionId = actionId.trim();
        Log.i("LauncherControlBridge", "hold action=" + actionId + " down=" + down + " file=" + heldFile);
        synchronized (LOCK) {
            if (down) held.add(actionId);
            else held.remove(actionId);
            flush();
        }
    }

    private static void flush() {
        File f = heldFile;
        if (f == null) return;
        PrintWriter pw = null;
        try {
            pw = new PrintWriter(new FileOutputStream(f, false));
            for (String id : held) {
                pw.println(id);
            }
            pw.flush();
            Log.i("LauncherControlBridge", "flushed " + held.size() + " ids to " + f.getAbsolutePath());
        } catch (Throwable t) {
            Log.e("LauncherControlBridge", "flush failed (" + f.getAbsolutePath() + ")", t);
        } finally {
            if (pw != null) try { pw.close(); } catch (Throwable ignored) {}
        }
    }

    public static boolean isHeld(String actionId) {
        synchronized (LOCK) {
            return held.contains(actionId);
        }
    }
}
