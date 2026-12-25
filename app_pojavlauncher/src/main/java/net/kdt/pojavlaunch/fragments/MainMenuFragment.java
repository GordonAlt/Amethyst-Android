package net.kdt.pojavlaunch.fragments;

import static net.kdt.pojavlaunch.Tools.hasMods;
import static net.kdt.pojavlaunch.Tools.hasNoOnlineProfileDialog;
import static net.kdt.pojavlaunch.Tools.hasOnlineProfile;
import static net.kdt.pojavlaunch.Tools.openPath;
import static net.kdt.pojavlaunch.Tools.runOnUiThread;
import static net.kdt.pojavlaunch.Tools.shareLog;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;

import com.kdt.mcgui.mcVersionSpinner;

import net.kdt.pojavlaunch.CustomControlsActivity;
import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.extra.ExtraConstants;
import net.kdt.pojavlaunch.extra.ExtraCore;
import net.kdt.pojavlaunch.prefs.LauncherPreferences;
import net.kdt.pojavlaunch.progresskeeper.ProgressKeeper;
import net.kdt.pojavlaunch.utils.AnimUtils;
import net.kdt.pojavlaunch.value.launcherprofiles.LauncherProfiles;
import net.kdt.pojavlaunch.value.launcherprofiles.MinecraftProfile;

import java.io.File;

public class MainMenuFragment extends Fragment {
    public static final String TAG = "MainMenuFragment";

    private mcVersionSpinner mVersionSpinner;

    public MainMenuFragment(){
        super(R.layout.fragment_launcher);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        Button mNewsButton = view.findViewById(R.id.news_button);
        Button mModsButton = view.findViewById(R.id.mods_button);
        Button mDiscordButton = view.findViewById(R.id.discord_button);
        Button mCustomControlButton = view.findViewById(R.id.custom_control_button);
        Button mInstallJarButton = view.findViewById(R.id.install_jar_button);
        Button mShareLogsButton = view.findViewById(R.id.share_logs_button);
        Button mOpenDirectoryButton = view.findViewById(R.id.open_files_button);

        ImageButton mEditProfileButton = view.findViewById(R.id.edit_profile_button);
        Button mPlayButton = view.findViewById(R.id.play_button);
        mVersionSpinner = view.findViewById(R.id.mc_version_spinner);

        TextView mNavHome = view.findViewById(R.id.nav_home);
        TextView mNavJava = view.findViewById(R.id.nav_java);
        TextView mNavBedrock = view.findViewById(R.id.nav_bedrock);
        TextView mNavDungeons = view.findViewById(R.id.nav_dungeons);
        TextView mNavLegends = view.findViewById(R.id.nav_legends);
        final TextView mHeroEntryRelease = view.findViewById(R.id.hero_entry_release);
        final TextView mHeroEntrySnapshot = view.findViewById(R.id.hero_entry_snapshot);
        final TextView mHeroEntryModded = view.findViewById(R.id.hero_entry_modded);
        final TextView[] heroEntries = {mHeroEntryRelease, mHeroEntrySnapshot, mHeroEntryModded};
        final TextView mHeroTitle = view.findViewById(R.id.hero_title);
        final TextView mLogoText = view.findViewById(R.id.launcher_logo_text);
        final TextView mPlayStatus = view.findViewById(R.id.play_status);

        // Blocky pixel font for the main title and PLAY button when the font is available
        try {
            Typeface pixel = ResourcesCompat.getFont(requireContext(), R.font.minecraft_ten);
            if (pixel != null) {
                mHeroTitle.setTypeface(pixel);
                mPlayButton.setTypeface(pixel);
                mLogoText.setTypeface(pixel);
            }
        } catch (Throwable ignored) {
            // Fall back to the default bold font.
        }

        // Sidebar: Minecraft: Java Edition is the selected entry
        mNavJava.setActivated(true);
        View.OnClickListener navListener = v -> {
            if (v == mNavHome) {
                mNavHome.setActivated(true);
                mNavJava.setActivated(false);
                AnimUtils.pop(mNavHome);
                mPlayStatus.setText(R.string.launcher_play_hint);
            } else if (v == mNavJava) {
                mNavHome.setActivated(false);
                mNavJava.setActivated(true);
                AnimUtils.pop(mNavJava);
                mPlayStatus.setText(R.string.launcher_play_hint);
            } else {
                mNavHome.setActivated(false);
                mNavJava.setActivated(true);
                AnimUtils.pop(v);
                Toast.makeText(requireContext(), R.string.launcher_not_installed, Toast.LENGTH_SHORT).show();
            }
        };
        mNavHome.setOnClickListener(navListener);
        mNavJava.setOnClickListener(navListener);
        mNavBedrock.setOnClickListener(navListener);
        mNavDungeons.setOnClickListener(navListener);
        mNavLegends.setOnClickListener(navListener);

        // Hero entries: one selected entry highlighted in green
        mHeroEntryRelease.setActivated(true);
        for (final TextView entry : heroEntries) {
            entry.setOnClickListener(v -> {
                for (TextView other : heroEntries) other.setActivated(other == v);
                AnimUtils.pop(v);
                mPlayStatus.setText(((TextView) v).getText());
            });
        }

        mNewsButton.setOnClickListener(v -> Tools.openURL(requireActivity(), Tools.URL_HOME));
        mDiscordButton.setOnClickListener(v -> Tools.openURL(requireActivity(), getString(R.string.discord_invite)));
        mCustomControlButton.setOnClickListener(v -> startActivity(new Intent(requireContext(), CustomControlsActivity.class)));
        mModsButton.setOnClickListener(v -> Tools.swapFragment(requireActivity(), ModMenuFragment.class, ModMenuFragment.TAG, null));

        // Springy press feedback and staggered entrance for the launcher
        AnimUtils.applySpringPress(mNewsButton, mModsButton, mDiscordButton, mCustomControlButton,
                mInstallJarButton, mShareLogsButton, mOpenDirectoryButton, mEditProfileButton, mPlayButton);
        AnimUtils.applySpringPress(mNavHome, mNavJava, mNavBedrock, mNavDungeons, mNavLegends);
        AnimUtils.applySpringPress(mHeroEntryRelease, mHeroEntrySnapshot, mHeroEntryModded);

        AnimUtils.fadeSlideIn(mLogoText, 0);
        AnimUtils.fadeSlideIn(mNavHome, 1);
        AnimUtils.fadeSlideIn(mNavJava, 2);
        AnimUtils.fadeSlideIn(mNavBedrock, 3);
        AnimUtils.fadeSlideIn(mNavDungeons, 4);
        AnimUtils.fadeSlideIn(mNavLegends, 5);
        AnimUtils.fadeSlideIn(mHeroTitle, 1);
        AnimUtils.fadeSlideIn(mHeroEntryRelease, 2);
        AnimUtils.fadeSlideIn(mHeroEntrySnapshot, 3);
        AnimUtils.fadeSlideIn(mHeroEntryModded, 4);
        AnimUtils.fadeSlideIn(mModsButton, 0);
        AnimUtils.fadeSlideIn(mCustomControlButton, 1);
        AnimUtils.fadeSlideIn(mInstallJarButton, 2);
        AnimUtils.fadeSlideIn(mShareLogsButton, 3);
        AnimUtils.fadeSlideIn(mOpenDirectoryButton, 4);
        AnimUtils.fadeSlideIn(mNewsButton, 5);
        AnimUtils.fadeSlideIn(mDiscordButton, 6);
        AnimUtils.fadeSlideIn(mVersionSpinner, 2);
        AnimUtils.fadeSlideIn(mEditProfileButton, 3);
        AnimUtils.fadeSlideIn(mPlayButton, 2);
        AnimUtils.fadeSlideIn(mPlayStatus, 3);

        if (hasOnlineProfile()) {
            mInstallJarButton.setOnClickListener(v -> runInstallerWithConfirmation(false));
            mInstallJarButton.setOnLongClickListener(v -> {
                runInstallerWithConfirmation(true);
                return true;
            });
        } else mInstallJarButton.setOnClickListener(v -> hasNoOnlineProfileDialog(requireActivity()));
        mEditProfileButton.setOnClickListener(v -> mVersionSpinner.openProfileEditor(requireActivity()));

        mPlayButton.setOnClickListener(v -> {
            if (hasMods("sodium") && !(LauncherPreferences.DEFAULT_PREF.getBoolean("sodium_override", false))) {
                AlertDialog sodiumWarningDialog = new AlertDialog.Builder(requireContext())
                        .setTitle(R.string.sodium_warning_title)
                        .setMessage(R.string.sodium_warning_message)
                        .setNeutralButton(R.string.delete_sodium, (d,w)-> {
                            Tools.deleteSodiumMods();
                            ExtraCore.setValue(ExtraConstants.LAUNCH_GAME, true);
                        })
                        .create();
                sodiumWarningDialog.show();
            } else ExtraCore.setValue(ExtraConstants.LAUNCH_GAME, true);
        });

        mShareLogsButton.setOnClickListener((v) -> shareLog(requireContext()));

        mOpenDirectoryButton.setOnClickListener((v)-> {
            if (Tools.isDemoProfile(v.getContext())){ // Say a different message when on demo profile since they might see the hidden demo folder
                hasNoOnlineProfileDialog(getActivity(), getString(R.string.demo_unsupported), getString(R.string.change_account));
            } else if (!hasOnlineProfile()) { // Otherwise display the generic pop-up to log in
                hasNoOnlineProfileDialog(requireActivity());
            } else openPath(v.getContext(), getCurrentProfileDirectory(), false);

        });

        mNewsButton.setOnLongClickListener((v)->{
            Tools.swapFragment(requireActivity(), GamepadMapperFragment.class, GamepadMapperFragment.TAG, null);
            return true;
        });
    }

    private File getCurrentProfileDirectory() {
        String currentProfile = LauncherPreferences.DEFAULT_PREF.getString(LauncherPreferences.PREF_KEY_CURRENT_PROFILE, null);
        if(!Tools.isValidString(currentProfile)) return new File(Tools.DIR_GAME_NEW);
        LauncherProfiles.load();
        MinecraftProfile profileObject = LauncherProfiles.mainProfileJson.profiles.get(currentProfile);
        if(profileObject == null) return new File(Tools.DIR_GAME_NEW);
        return Tools.getGameDirPath(profileObject);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mVersionSpinner != null) mVersionSpinner.reloadProfiles();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mVersionSpinner = null;
    }

    private void runInstallerWithConfirmation(boolean isCustomArgs) {
        if (ProgressKeeper.getTaskCount() == 0)
            Tools.installMod(requireActivity(), isCustomArgs);
        else
            Toast.makeText(requireContext(), R.string.tasks_ongoing, Toast.LENGTH_LONG).show();
    }
}
