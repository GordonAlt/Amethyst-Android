package net.kdt.pojavlaunch.fragments;

import static net.kdt.pojavlaunch.Tools.hasMods;
import static net.kdt.pojavlaunch.Tools.hasNoOnlineProfileDialog;
import static net.kdt.pojavlaunch.Tools.hasOnlineProfile;
import static net.kdt.pojavlaunch.Tools.openPath;
import static net.kdt.pojavlaunch.Tools.runOnUiThread;
import static net.kdt.pojavlaunch.Tools.shareLog;

import android.content.Intent;
import android.graphics.SurfaceTexture;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.graphics.Typeface;
import android.media.MediaPlayer;
import android.view.TextureView;
import android.view.ViewGroup;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.view.animation.AccelerateDecelerateInterpolator;

import android.view.Surface;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;

import com.kdt.mcgui.mcVersionSpinner;

import net.kdt.pojavlaunch.CustomControlsActivity;
import net.kdt.pojavlaunch.LauncherActivity;
import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.extra.ExtraConstants;
import net.kdt.pojavlaunch.extra.ExtraCore;
import net.kdt.pojavlaunch.prefs.LauncherPreferences;
import net.kdt.pojavlaunch.prefs.screens.LauncherPreferenceFragment;
import net.kdt.pojavlaunch.progresskeeper.ProgressKeeper;
import net.kdt.pojavlaunch.utils.AnimUtils;
import net.kdt.pojavlaunch.value.launcherprofiles.LauncherProfiles;
import net.kdt.pojavlaunch.value.launcherprofiles.MinecraftProfile;

import android.content.res.AssetFileDescriptor;
import java.io.File;
import java.io.IOException;

public class MainMenuFragment extends Fragment {
    public static final String TAG = "MainMenuFragment";

    private mcVersionSpinner mVersionSpinner;
    private TextureView mBackgroundVideo;
    private FrameLayout mHeroContainer;
    private MediaPlayer mMediaPlayer;
    private ObjectAnimator mBgPan;

    public MainMenuFragment(){
        super(R.layout.fragment_launcher);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        final View navHome = view.findViewById(R.id.nav_home);
        final View navMods = view.findViewById(R.id.nav_mods);
        final View navControls = view.findViewById(R.id.nav_controls);
        final View navInstall = view.findViewById(R.id.nav_install);
        final View navShare = view.findViewById(R.id.nav_share);
        final View navFolder = view.findViewById(R.id.nav_folder);
        final View navSettings = view.findViewById(R.id.nav_settings);

        final View newsButton = view.findViewById(R.id.news_button);
        final View discordButton = view.findViewById(R.id.discord_button);
        final ImageButton editProfileButton = view.findViewById(R.id.edit_profile_button);
        final View playButton = view.findViewById(R.id.play_button);
        mVersionSpinner = view.findViewById(R.id.mc_version_spinner);
        mHeroContainer = view.findViewById(R.id.hero_container);
        if (mHeroContainer != null) {
            mBackgroundVideo = new TextureView(requireContext());
            mBackgroundVideo.setAlpha(0f);
            // Above the static hero picture, below the scrim and the title.
            mHeroContainer.addView(mBackgroundVideo, Math.min(1, mHeroContainer.getChildCount()),
                    new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            mHeroContainer.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                if (mMediaPlayer != null) {
                    updateBackgroundVideoSize(mMediaPlayer.getVideoWidth(), mMediaPlayer.getVideoHeight());
                }
            });
            mBackgroundVideo.setSurfaceTextureListener(new TextureView.SurfaceTextureListener() {
                @Override
                public void onSurfaceTextureAvailable(SurfaceTexture surface, int width, int height) {
                    try {
                        MediaPlayer player = new MediaPlayer();
                        AssetFileDescriptor afd = requireContext().getResources().openRawResourceFd(R.raw.bg_loop);
                        player.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
                        afd.close();
                        player.setSurface(new Surface(surface));
                        player.setLooping(true);
                        player.setVolume(0f, 0f);
                        player.setOnPreparedListener(prepared -> {
                            prepared.start();
                            mBackgroundVideo.post(() -> updateBackgroundVideoSize(prepared.getVideoWidth(), prepared.getVideoHeight()));
                            mBackgroundVideo.animate().alpha(1f).setDuration(400).start();
                            // Surprise: gentle parallax pan on the hero background.
                            float density = getResources().getDisplayMetrics().density;
                            mBgPan = ObjectAnimator.ofFloat(mBackgroundVideo, "translationX", -12f * density, 12f * density);
                            mBgPan.setDuration(9000);
                            mBgPan.setRepeatMode(ValueAnimator.REVERSE);
                            mBgPan.setRepeatCount(ValueAnimator.INFINITE);
                            mBgPan.setInterpolator(new AccelerateDecelerateInterpolator());
                            mBgPan.start();
                        });
                        player.prepareAsync();
                        mMediaPlayer = player;
                    } catch (Throwable ignored) {
                    }
                }

                @Override
                public void onSurfaceTextureSizeChanged(SurfaceTexture surface, int width, int height) {
                    if (mMediaPlayer != null) {
                        mBackgroundVideo.post(() -> updateBackgroundVideoSize(mMediaPlayer.getVideoWidth(), mMediaPlayer.getVideoHeight()));
                    }
                }

                @Override
                public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) {
                    if (mMediaPlayer != null) {
                        mMediaPlayer.release();
                        mMediaPlayer = null;
                    }
                    return true;
                }

                @Override
                public void onSurfaceTextureUpdated(SurfaceTexture surface) {
                }
            });
        }
        final TextView heroTitle = view.findViewById(R.id.hero_title);
        final TextView playStatus = view.findViewById(R.id.play_status);

        // Blocky pixel font for the large title, brand and PLAY button.
        // The XML uses app:fontFamily too; this is a fallback for older devices.
        try {
            Typeface pixel = ResourcesCompat.getFont(requireContext(), R.font.minecraft_ten);
            if (pixel != null) {
                if (heroTitle != null) heroTitle.setTypeface(pixel);
                if (playButton instanceof TextView) ((TextView) playButton).setTypeface(pixel);
            }
        } catch (Throwable ignored) {
            // Fall back to the default bold font.
        }

        // Rail entries: only real actions.
        if (navHome != null) {
            navHome.setActivated(true);
            navHome.setOnClickListener(v -> {
                if (playStatus != null) playStatus.setText(R.string.launcher_play_hint);
                AnimUtils.pop(v);
            });
        }
        if (navMods != null) navMods.setOnClickListener(v -> {
            if (isAdded() && getActivity() != null)
                Tools.swapFragment(requireActivity(), ModMenuFragment.class, ModMenuFragment.TAG, null);
        });

        View quickModpacks = view.findViewById(R.id.quick_modpacks);
        if (quickModpacks != null) quickModpacks.setOnClickListener(v -> {
            if (isAdded() && getActivity() != null)
                Tools.swapFragment(requireActivity(), SearchModFragment.class, SearchModFragment.TAG, null);
        });
        View quickAddMods = view.findViewById(R.id.quick_add_mods);
        if (quickAddMods != null) quickAddMods.setOnClickListener(v -> {
            if (isAdded() && getActivity() != null)
                Tools.swapFragment(requireActivity(), ModMenuFragment.class, ModMenuFragment.TAG, null);
        });
        if (navControls != null) navControls.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), CustomControlsActivity.class)));
        View.OnClickListener openSettings = v -> {
            if (isAdded() && getActivity() != null)
                Tools.swapFragment(requireActivity(), LauncherPreferenceFragment.class,
                        LauncherActivity.SETTING_FRAGMENT_TAG, null);
        };
        if (navSettings != null) navSettings.setOnClickListener(openSettings);

        View.OnClickListener shareLogs = v -> {
            if (isAdded() && getContext() != null) shareLog(requireContext());
        };
        if (navShare != null) navShare.setOnClickListener(shareLogs);

        View.OnClickListener openFolder = v -> {
            if (!isAdded() || getActivity() == null) return;
            if (Tools.isDemoProfile(v.getContext())) {
                hasNoOnlineProfileDialog(getActivity(), getString(R.string.demo_unsupported), getString(R.string.change_account));
            } else if (!hasOnlineProfile()) {
                hasNoOnlineProfileDialog(requireActivity());
            } else openPath(v.getContext(), getCurrentProfileDirectory(), false);
        };
        if (navFolder != null) navFolder.setOnClickListener(openFolder);

        View.OnClickListener install = hasOnlineProfile()
                ? v -> runInstallerWithConfirmation(false)
                : v -> {
                    if (isAdded() && getActivity() != null) hasNoOnlineProfileDialog(requireActivity());
                };
        View.OnLongClickListener installLong = v -> {
            runInstallerWithConfirmation(true);
            return true;
        };
        if (navInstall != null) {
            navInstall.setOnClickListener(install);
            if (hasOnlineProfile()) navInstall.setOnLongClickListener(installLong);
        }

        if (newsButton != null) {
            newsButton.setOnClickListener(v -> Tools.openURL(requireActivity(), Tools.URL_HOME));
            newsButton.setOnLongClickListener(v -> {
                Tools.swapFragment(requireActivity(), GamepadMapperFragment.class, GamepadMapperFragment.TAG, null);
                return true;
            });
        }
        if (discordButton != null) discordButton.setOnClickListener(v ->
                Tools.openURL(requireActivity(), getString(R.string.discord_invite)));

        if (editProfileButton != null) editProfileButton.setOnClickListener(v -> {
            if (mVersionSpinner != null && isAdded() && getActivity() != null)
                mVersionSpinner.openProfileEditor(requireActivity());
        });

        if (playButton != null) playButton.setOnClickListener(v -> {
            if (!isAdded() || getContext() == null) return;
            if (hasMods("sodium") && !(LauncherPreferences.DEFAULT_PREF.getBoolean("sodium_override", false))) {
                AlertDialog sodiumWarningDialog = new AlertDialog.Builder(requireContext())
                        .setTitle(R.string.sodium_warning_title)
                        .setMessage(R.string.sodium_warning_message)
                        .setNeutralButton(R.string.delete_sodium, (d, w) -> {
                            Tools.deleteSodiumMods();
                            ExtraCore.setValue(ExtraConstants.LAUNCH_GAME, true);
                        })
                        .create();
                sodiumWarningDialog.show();
            } else ExtraCore.setValue(ExtraConstants.LAUNCH_GAME, true);
        });

        // Springy press feedback and staggered entrance.
        AnimUtils.applySpringPress(navHome, navMods, navControls, navInstall, navShare, navFolder,
                navSettings, newsButton, discordButton, editProfileButton);
        AnimUtils.applySpringPress(playButton, 0.98f);

        AnimUtils.fadeSlideIn(navHome, 0);
        AnimUtils.fadeSlideIn(navMods, 1);
        AnimUtils.fadeSlideIn(navControls, 2);
        AnimUtils.fadeSlideIn(navInstall, 3);
        AnimUtils.fadeSlideIn(navShare, 4);
        AnimUtils.fadeSlideIn(navFolder, 5);
        AnimUtils.fadeSlideIn(navSettings, 6);
        AnimUtils.fadeSlideIn(heroTitle, 1);
        AnimUtils.fadeSlideIn(mVersionSpinner, 2);
        AnimUtils.fadeSlideIn(editProfileButton, 3);
        AnimUtils.fadeSlideIn(playButton, 2);
        AnimUtils.fadeSlideIn(playStatus, 3);
        AnimUtils.fadeSlideIn(newsButton, 4);
        AnimUtils.fadeSlideIn(discordButton, 5);
    }

    private void updateBackgroundVideoSize(int videoWidth, int videoHeight) {
        if (mBackgroundVideo == null || mHeroContainer == null) return;
        int heroWidth = mHeroContainer.getWidth();
        int heroHeight = mHeroContainer.getHeight();
        if (videoWidth <= 0 || videoHeight <= 0) return;
        if (heroWidth <= 0 || heroHeight <= 0) {
            mHeroContainer.post(() -> updateBackgroundVideoSize(videoWidth, videoHeight));
            return;
        }
        float scale = Math.max(heroWidth / (float) videoWidth, heroHeight / (float) videoHeight);
        // Overscan so the slow horizontal parallax pan never exposes an uncovered edge.
        // Keep at least ~12dp of margin on each side for the pan amplitude.
        float panPx = 12f * getResources().getDisplayMetrics().density;
        float minScaleForPan = (heroWidth + 2f * panPx) / (float) videoWidth;
        scale = Math.max(scale, minScaleForPan);
        scale *= 1.06f;
        int width = Math.round(videoWidth * scale);
        int height = Math.round(videoHeight * scale);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(width, height, Gravity.CENTER);
        mBackgroundVideo.setLayoutParams(params);
    }

    @Override
    public void onStop() {
        super.onStop();
        if (mMediaPlayer != null) {
            try {
                if (mMediaPlayer.isPlaying()) mMediaPlayer.pause();
            } catch (Throwable ignored) {
            }
        }
    }

    @Override
    public void onDestroyView() {
        if (mMediaPlayer != null) {
            try {
                mMediaPlayer.release();
            } catch (Throwable ignored) {
            }
            mMediaPlayer = null;
        }
        if (mBgPan != null) { mBgPan.cancel(); mBgPan = null; }
        mBackgroundVideo = null;
        mHeroContainer = null;
        mVersionSpinner = null;
        super.onDestroyView();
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

    private void runInstallerWithConfirmation(boolean isCustomArgs) {
        if (!isAdded() || getActivity() == null) return;
        if (ProgressKeeper.getTaskCount() == 0)
            Tools.installMod(requireActivity(), isCustomArgs);
        else
            Toast.makeText(requireActivity(), R.string.tasks_ongoing, Toast.LENGTH_LONG).show();
    }
}
