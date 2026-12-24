package net.kdt.pojavlaunch.customcontrols;

import android.content.Context;

import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.prefs.LauncherPreferences;
import net.kdt.pojavlaunch.value.launcherprofiles.LauncherProfiles;
import net.kdt.pojavlaunch.value.launcherprofiles.MinecraftProfile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Helpers for control layout presets, profile assignment, spacing and default reset.
 */
public final class ControlPresets {
    private static final String PREF_CONTROL_SPACING = "control_spacing";

    private ControlPresets() {}

    public static List<File> listPresets() {
        List<File> presets = new ArrayList<>();
        File dir = new File(Tools.CTRLMAP_PATH);
        File[] files = dir.listFiles();
        if (files == null) return presets;
        for (File file : files) {
            if (file.isFile() && file.getName().toLowerCase(Locale.ROOT).endsWith(".json")) presets.add(file);
        }
        java.util.Collections.sort(presets, new Comparator<File>() {
            @Override
            public int compare(File a, File b) {
                return a.getName().compareToIgnoreCase(b.getName());
            }
        });
        return presets;
    }

    public static File getPresetFile(String name) {
        String cleaned = name == null ? "" : name.trim();
        cleaned = cleaned.replaceAll("[\\\\/:*?\"<>|\\s]+", "_");
        if (cleaned.toLowerCase(Locale.ROOT).endsWith(".json"))
            cleaned = cleaned.substring(0, cleaned.length() - 5);
        if (cleaned.isEmpty()) cleaned = "preset";
        return new File(Tools.CTRLMAP_PATH, cleaned + ".json");
    }

    public static void savePreset(ControlLayout layout, String name) throws Exception {
        File file = getPresetFile(name);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs())
            throw new IOException("Cannot create control map folder");
        layout.saveLayout(file.getAbsolutePath());
    }

    /**
     * Assign a control layout file to the currently selected profile so the game
     * loads it automatically for that profile.
     */
    public static boolean applyToCurrentProfile(String layoutAbsolutePath) {
        if (layoutAbsolutePath == null || LauncherPreferences.DEFAULT_PREF == null) return false;
        String key = LauncherPreferences.DEFAULT_PREF.getString(LauncherPreferences.PREF_KEY_CURRENT_PROFILE, null);
        if (!Tools.isValidString(key)) return false;
        LauncherProfiles.load();
        if (LauncherProfiles.mainProfileJson == null || LauncherProfiles.mainProfileJson.profiles == null) return false;
        MinecraftProfile profile = LauncherProfiles.mainProfileJson.profiles.get(key);
        if (profile == null) return false;
        profile.controlFile = new File(layoutAbsolutePath).getName();
        LauncherProfiles.write();
        return true;
    }

    public static void resetToDefault(Context context, ControlLayout layout) throws IOException {
        ensureDefaultFile(context);
        layout.loadLayout(Tools.CTRLDEF_FILE);
    }

    private static void ensureDefaultFile(Context context) throws IOException {
        File defaultFile = new File(Tools.CTRLDEF_FILE);
        if (defaultFile.isFile() && defaultFile.length() > 0) return;
        File parent = defaultFile.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs())
            throw new IOException("Cannot create control map folder");
        try (InputStream stream = context.getAssets().open("default.json")) {
            Tools.write(defaultFile.getAbsolutePath(), Tools.read(stream));
        }
    }

    public static int getSpacing() {
        if (LauncherPreferences.DEFAULT_PREF == null) return 2;
        return Math.max(0, Math.min(24, LauncherPreferences.DEFAULT_PREF.getInt(PREF_CONTROL_SPACING, 2)));
    }

    public static void setSpacing(int spacingDp) {
        if (LauncherPreferences.DEFAULT_PREF == null) return;
        int clamped = Math.max(0, Math.min(24, spacingDp));
        LauncherPreferences.DEFAULT_PREF.edit().putInt(PREF_CONTROL_SPACING, clamped).apply();
    }
}
