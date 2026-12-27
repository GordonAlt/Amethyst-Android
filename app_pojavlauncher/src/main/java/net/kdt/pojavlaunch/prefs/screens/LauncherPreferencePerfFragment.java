package net.kdt.pojavlaunch.prefs.screens;

import android.content.Context;
import android.os.Bundle;

import androidx.preference.SwitchPreferenceCompat;

import net.kdt.pojavlaunch.PerfTuning;
import net.kdt.pojavlaunch.R;
import android.preference.PreferenceManager;

public class LauncherPreferencePerfFragment extends LauncherPreferenceFragment {

    private static final String[] TOGGLE_KEYS = new String[] {
            "perf_master",
            "perf_cpu_governor",
            "perf_cpu_cores",
            "perf_gpu_mode",
            "perf_gpu_freq_lock",
            "perf_process_priority"
    };

    @Override
    public void onCreatePreferences(Bundle b, String str) {
        addPreferencesFromResource(R.xml.pref_perf);

        Context ctx = getContext();
        boolean root = PerfTuning.isRootAvailable();

        if (findPreference("perf_no_root") != null) {
            findPreference("perf_no_root").setVisible(!root);
        }

        for (String key : TOGGLE_KEYS) {
            if (findPreference(key) != null) {
                findPreference(key).setEnabled(root);
            }
        }
        if (findPreference("perf_restore_defaults") != null) {
            findPreference("perf_restore_defaults").setEnabled(root);
        }

        if (!root) return;

        syncFromPrefs();
        setupListeners(ctx);
    }

    private void syncFromPrefs() {
        if (findPreference("perf_master") instanceof SwitchPreferenceCompat) {
            ((SwitchPreferenceCompat) findPreference("perf_master"))
                    .setChecked(PreferenceManager.getDefaultSharedPreferences(getContext()) != null
                            && PreferenceManager.getDefaultSharedPreferences(getContext()).getBoolean("perf_master", false));
        }
        for (String key : TOGGLE_KEYS) {
            if (key.equals("perf_master")) continue;
            if (findPreference(key) instanceof SwitchPreferenceCompat) {
                boolean value = PreferenceManager.getDefaultSharedPreferences(getContext()).getBoolean(key, false);
                ((SwitchPreferenceCompat) findPreference(key)).setChecked(value);
            }
        }
    }

    private void setupListeners(Context ctx) {
        SwitchPreferenceCompat master = (SwitchPreferenceCompat) findPreference("perf_master");
        if (master != null) {
            master.setOnPreferenceChangeListener((preference, newValue) -> {
                boolean enabled = Boolean.TRUE.equals(newValue);
                PerfTuning.setMasterEnabled(ctx, enabled);
                for (String key : TOGGLE_KEYS) {
                    if (key.equals("perf_master")) continue;
                    if (findPreference(key) != null) findPreference(key).setEnabled(enabled && PerfTuning.isRootAvailable());
                }
                return true;
            });
        }

        for (String key : TOGGLE_KEYS) {
            if (key.equals("perf_master")) continue;
            SwitchPreferenceCompat sw = (SwitchPreferenceCompat) findPreference(key);
            if (sw == null) continue;
            sw.setOnPreferenceChangeListener((preference, newValue) -> {
                PerfTuning.setToggle(ctx, key, Boolean.TRUE.equals(newValue));
                return true;
            });
        }

        if (findPreference("perf_restore_defaults") != null) {
            findPreference("perf_restore_defaults").setOnPreferenceClickListener(preference -> {
                PerfTuning.restoreDefaults(ctx);
                syncFromPrefs();
                return true;
            });
        }
    }
}
