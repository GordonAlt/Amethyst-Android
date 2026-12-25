package net.kdt.pojavlaunch.prefs.screens;

import android.os.Bundle;

import androidx.preference.SwitchPreferenceCompat;

import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.prefs.LauncherPreferences;

public class LauncherPreferenceExperimentalFragment extends LauncherPreferenceFragment {

    @Override
    public void onCreatePreferences(Bundle b, String str) {
        addPreferencesFromResource(R.xml.pref_experimental);

        // Sync both switches with the loaded preferences so their state is correct.
        requirePreference("sodium_mixin_workaround", SwitchPreferenceCompat.class)
                .setChecked(LauncherPreferences.PREF_SODIUM_MIXIN_WORKAROUND);
        requirePreference("bigCoreAffinity", SwitchPreferenceCompat.class)
                .setChecked(LauncherPreferences.PREF_BIG_CORE_AFFINITY);
    }
}
