package net.kdt.pojavlaunch.fragments;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.kdt.mcgui.MineButton;

import net.kdt.pojavlaunch.PojavApplication;
import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.modloaders.modpacks.LocalModScanner;
import net.kdt.pojavlaunch.modloaders.modpacks.ModEntry;
import net.kdt.pojavlaunch.modloaders.modpacks.ModListAdapter;
import net.kdt.pojavlaunch.modloaders.modpacks.ModUpdateChecker;
import net.kdt.pojavlaunch.modloaders.modpacks.ModpackContext;
import net.kdt.pojavlaunch.utils.AnimUtils;
import net.kdt.pojavlaunch.widget.AnimatedBottomSheet;
import net.kdt.pojavlaunch.widget.PixelProgressView;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Mod manager + modpack update checker for the currently selected profile.
 */
public class ModMenuFragment extends Fragment implements ModListAdapter.Callback {
    public static final String TAG = "ModMenuFragment";

    private ModpackContext mContext;
    private String mCurseForgeKey;
    private ModListAdapter mAdapter;
    private final List<ModEntry> mMods = new ArrayList<>();

    private TextView mProfileNameView;
    private TextView mPackStatusView;
    private TextView mPackProgressText;
    private TextView mEmptyView;
    private PixelProgressView mPackProgress;
    private MineButton mCheckButton;
    private MineButton mUpdateButton;
    private MineButton mAddModsButton;
    private RecyclerView mRecyclerView;
    private EditText mSearchEdit;
    private View mPackCard;

    private ModUpdateChecker.PackUpdateResult mPackUpdate;
    private boolean mPackBusy = false;
    private final List<AnimatedBottomSheet> mSheets = new ArrayList<>();

    public ModMenuFragment() {
        super(R.layout.fragment_mod_menu);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mCurseForgeKey = getString(R.string.curseforge_api_key);
        mContext = ModpackContext.fromCurrentProfile();

        mProfileNameView = view.findViewById(R.id.mod_menu_profile_name);
        mPackStatusView = view.findViewById(R.id.pack_update_status);
        mPackProgressText = view.findViewById(R.id.pack_update_progress_text);
        mEmptyView = view.findViewById(R.id.mod_menu_empty);
        mPackProgress = view.findViewById(R.id.pack_update_progress);
        mCheckButton = view.findViewById(R.id.pack_check_button);
        mUpdateButton = view.findViewById(R.id.pack_update_button);
        mAddModsButton = view.findViewById(R.id.add_mods_button);
        mRecyclerView = view.findViewById(R.id.mod_menu_list);
        mSearchEdit = view.findViewById(R.id.mod_menu_search);
        mPackCard = view.findViewById(R.id.mod_menu_pack_card);

        ImageButton backButton = view.findViewById(R.id.mod_menu_back);
        AnimUtils.applySpringPress(backButton, mCheckButton, mUpdateButton, mAddModsButton);
        backButton.setOnClickListener(v -> {
            if (getParentFragmentManager().getBackStackEntryCount() > 0)
                getParentFragmentManager().popBackStack();
        });

        String profileText = mContext.getDisplayName();
        if (mContext.getLoaderDisplayName() != null) profileText += " · " + mContext.getLoaderDisplayName();
        if (mContext.getMcVersion() != null) profileText += " · " + mContext.getMcVersion();
        mProfileNameView.setText(profileText);

        mAdapter = new ModListAdapter(this);
        mRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        mRecyclerView.setItemAnimator(new DefaultItemAnimator());
        mRecyclerView.setAdapter(mAdapter);

        mSearchEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                applyFilter();
            }
        });

        mUpdateButton.setVisibility(View.GONE);
        mPackProgress.setVisibility(View.GONE);
        mPackProgressText.setVisibility(View.GONE);

        if (mContext.metadata != null && mContext.metadata.hasUpdateSource()) {
            mPackStatusView.setText(R.string.mods_pack_check_hint);
            mCheckButton.setEnabled(true);
        } else {
            mPackStatusView.setText(R.string.mods_pack_no_source);
            mCheckButton.setEnabled(false);
        }

        mCheckButton.setOnClickListener(v -> checkPackUpdate());
        mUpdateButton.setOnClickListener(v -> showPackUpdateSheet(mPackUpdate));
        mAddModsButton.setOnClickListener(v -> Tools.swapFragment(requireActivity(),
                ModDownloadFragment.class, ModDownloadFragment.TAG, null));

        AnimUtils.fadeSlideIn(mPackCard, 0);
        loadMods();
    }

    @Override
    public void onDestroyView() {
        for (AnimatedBottomSheet sheet : new ArrayList<>(mSheets)) {
            if (sheet != null) sheet.dismissNow();
        }
        mSheets.clear();
        super.onDestroyView();
    }

    private AnimatedBottomSheet trackSheet(AnimatedBottomSheet sheet) {
        if (sheet != null) {
            mSheets.add(sheet);
            sheet.setOnDismissListener(d -> mSheets.remove(sheet));
        }
        return sheet;
    }

    private void runOnUi(Runnable runnable) {
        Tools.runOnUiThread(() -> {
            if (isAdded() && getContext() != null && getView() != null) runnable.run();
        });
    }

    private void loadMods() {
        PojavApplication.sExecutorService.execute(() -> {
            List<ModEntry> entries;
            try {
                entries = LocalModScanner.scan(mContext.modsDir);
            } catch (Throwable ignored) {
                entries = new ArrayList<>();
            }
            final List<ModEntry> result = entries;
            runOnUi(() -> {
                mMods.clear();
                mMods.addAll(result);
                applyFilter();
            });
        });
    }

    private void applyFilter() {
        String query = mSearchEdit == null ? "" : mSearchEdit.getText().toString().trim().toLowerCase(Locale.ROOT);
        List<ModEntry> filtered = new ArrayList<>();
        for (ModEntry mod : mMods) {
            String name = mod.displayName == null ? "" : mod.displayName.toLowerCase(Locale.ROOT);
            String file = mod.fileName == null ? "" : mod.fileName.toLowerCase(Locale.ROOT);
            if (query.isEmpty() || name.contains(query) || file.contains(query)) {
                filtered.add(mod);
            }
        }
        mAdapter.submitList(new ArrayList<>(filtered));
        updateEmptyState(filtered, query.isEmpty());
    }

    private void updateEmptyState(List<ModEntry> displayed, boolean showOriginalEmpty) {
        if (displayed.isEmpty()) {
            mRecyclerView.setVisibility(View.GONE);
            mEmptyView.setVisibility(View.VISIBLE);
            if (showOriginalEmpty) {
                mEmptyView.setText(mContext.modsDir.isDirectory() ? R.string.mods_empty_none : R.string.mods_empty_folder);
            } else {
                mEmptyView.setText(R.string.mods_empty_none);
            }
            AnimUtils.fadeSlideIn(mEmptyView, 1);
        } else {
            mEmptyView.setVisibility(View.GONE);
            mRecyclerView.setVisibility(View.VISIBLE);
        }
    }

    // ---------------------------------------------------------------- mod actions

    @Override
    public void onModClick(ModEntry mod) {
        showModDetailsSheet(mod);
    }

    @Override
    public void onModToggle(ModEntry mod, boolean enable) {
        toggleMod(mod, enable);
    }

    @Override
    public void onModUpdate(ModEntry mod) {
        checkModUpdate(mod);
    }

    @Override
    public void onModDelete(ModEntry mod) {
        showDeleteSheet(mod);
    }

    private void toggleMod(final ModEntry mod, final boolean enable) {
        mAdapter.setBusy(mod, true);
        final String toggleFailed = getString(R.string.mods_toggle_failed);
        PojavApplication.sExecutorService.execute(() -> {
            boolean success = false;
            String error = null;
            try {
                String newName = enable ? mod.baseName : mod.baseName + ".disabled";
                File newFile;
                if (mod.file != null && mod.file.getParentFile() != null) {
                    newFile = new File(mod.file.getParentFile(), newName);
                } else {
                    newFile = new File(mContext.modsDir, newName);
                }
                success = mod.file.renameTo(newFile);
                if (success) {
                    mod.file = newFile;
                    mod.fileName = newFile.getName();
                    mod.enabled = enable;
                } else {
                    error = toggleFailed;
                }
            } catch (Throwable t) {
                error = t.getMessage() == null ? toggleFailed : t.getMessage();
            }
            final boolean ok = success;
            final String message = error;
            runOnUi(() -> {
                mAdapter.setBusy(mod, false);
                if (ok) {
                    mAdapter.notifyModChanged(mod);
                } else {
                    mAdapter.notifyModChanged(mod);
                    showInfoSheet(getString(R.string.mods_action_failed_title), message);
                }
            });
        });
    }

    private void checkModUpdate(final ModEntry mod) {
        mAdapter.setBusy(mod, true);
        PojavApplication.sExecutorService.execute(() -> {
            ModUpdateChecker.ModUpdateResult result = null;
            IOException error = null;
            try {
                result = ModUpdateChecker.checkModUpdate(mod, mContext.getLoaderType(), mContext.getMcVersion());
            } catch (IOException e) {
                error = e;
            } catch (Throwable t) {
                error = new IOException(t.getMessage() == null ? "Update check failed" : t.getMessage());
            }
            final ModUpdateChecker.ModUpdateResult finalResult = result;
            final IOException finalError = error;
            runOnUi(() -> {
                mAdapter.setBusy(mod, false);
                if (finalError != null) {
                    showInfoSheet(mod.displayName,
                            getString(R.string.mods_update_check_failed, finalError.getMessage()));
                    return;
                }
                if (finalResult == null) {
                    showInfoSheet(mod.displayName, getString(R.string.mods_update_check_failed, ""));
                    return;
                }
                switch (finalResult.status) {
                    case ModUpdateChecker.ModUpdateResult.STATUS_UPDATE_AVAILABLE:
                        showModUpdateSheet(mod, finalResult);
                        break;
                    case ModUpdateChecker.ModUpdateResult.STATUS_UP_TO_DATE:
                        showInfoSheet(mod.displayName,
                                getString(R.string.mods_up_to_date, finalResult.currentVersionName));
                        break;
                    case ModUpdateChecker.ModUpdateResult.STATUS_NO_COMPATIBLE:
                        showInfoSheet(mod.displayName, getString(R.string.mods_no_compatible,
                                mContext.getLoaderDisplayName() == null ? "this mod loader" : mContext.getLoaderDisplayName(),
                                mContext.getMcVersion() == null ? "this game version" : mContext.getMcVersion()));
                        break;
                    case ModUpdateChecker.ModUpdateResult.STATUS_NO_SOURCE:
                    default:
                        showInfoSheet(mod.displayName, getString(R.string.mods_no_update_source));
                        break;
                }
            });
        });
    }

    private AnimatedBottomSheet showModDetailsSheet(final ModEntry mod) {
        if (!isAdded() || getContext() == null) return null;
        View content = LayoutInflater.from(requireContext()).inflate(R.layout.sheet_mod_details, null);
        ImageView icon = content.findViewById(R.id.sheet_mod_icon);
        TextView title = content.findViewById(R.id.sheet_mod_title);
        TextView version = content.findViewById(R.id.sheet_mod_version);
        TextView file = content.findViewById(R.id.sheet_mod_file);
        TextView description = content.findViewById(R.id.sheet_mod_description);
        MineButton updateButton = content.findViewById(R.id.sheet_mod_update_button);
        MineButton toggleButton = content.findViewById(R.id.sheet_mod_toggle_button);
        MineButton deleteButton = content.findViewById(R.id.sheet_mod_delete_button);
        MineButton closeButton = content.findViewById(R.id.sheet_mod_close_button);

        if (mod.icon != null) icon.setImageBitmap(mod.icon);
        else icon.setImageResource(mod.broken ? R.drawable.ic_file : R.drawable.ic_menu_mods);
        title.setText(mod.displayName);
        String versionText = "v" + (mod.version == null ? "Unknown" : mod.version);
        if (mod.loader != null && !mod.loader.isEmpty()) versionText += " · " + mod.loader;
        if (mod.broken) versionText += " · " + getString(R.string.mods_broken_label);
        version.setText(versionText);
        file.setText(mod.fileName + " · " + mod.getReadableSize());
        if (mod.description != null && !mod.description.trim().isEmpty()) {
            description.setText(mod.description.trim());
            description.setVisibility(View.VISIBLE);
        } else {
            description.setVisibility(View.GONE);
        }
        toggleButton.setText(mod.enabled ? R.string.mods_disable : R.string.mods_enable);

        AnimUtils.applySpringPress(updateButton, toggleButton, deleteButton, closeButton);
        final AnimatedBottomSheet[] sheetRef = new AnimatedBottomSheet[1];
        updateButton.setOnClickListener(v -> {
            if (sheetRef[0] != null) sheetRef[0].dismiss();
            checkModUpdate(mod);
        });
        toggleButton.setOnClickListener(v -> {
            if (sheetRef[0] != null) sheetRef[0].dismiss();
            toggleMod(mod, !mod.enabled);
        });
        deleteButton.setOnClickListener(v -> {
            if (sheetRef[0] != null) sheetRef[0].dismiss();
            showDeleteSheet(mod);
        });
        closeButton.setOnClickListener(v -> {
            if (sheetRef[0] != null) sheetRef[0].dismiss();
        });
        sheetRef[0] = trackSheet(AnimatedBottomSheet.show(requireContext(), content));
        return sheetRef[0];
    }

    private void showModUpdateSheet(final ModEntry mod, final ModUpdateChecker.ModUpdateResult update) {
        View content = LayoutInflater.from(requireContext()).inflate(R.layout.sheet_mod_update, null);
        TextView title = content.findViewById(R.id.sheet_update_title);
        TextView body = content.findViewById(R.id.sheet_update_body);
        final PixelProgressView progress = content.findViewById(R.id.sheet_update_progress);
        final TextView progressText = content.findViewById(R.id.sheet_update_progress_text);
        final MineButton applyButton = content.findViewById(R.id.sheet_update_apply_button);
        final MineButton cancelButton = content.findViewById(R.id.sheet_update_cancel_button);

        title.setText(R.string.mods_update_available_title);
        body.setText(getString(R.string.mods_update_available_body, mod.displayName,
                update.currentVersionName == null ? "current" : update.currentVersionName,
                update.latestVersionName == null ? "new" : update.latestVersionName));
        progress.setVisibility(View.GONE);
        progressText.setVisibility(View.GONE);
        applyButton.setText(R.string.mods_update_now);
        AnimUtils.applySpringPress(applyButton, cancelButton);

        final AnimatedBottomSheet[] sheetRef = new AnimatedBottomSheet[1];
        cancelButton.setOnClickListener(v -> {
            if (sheetRef[0] != null) sheetRef[0].dismiss();
        });
        applyButton.setOnClickListener(v -> {
            applyButton.setEnabled(false);
            cancelButton.setEnabled(false);
            progress.setVisibility(View.VISIBLE);
            progress.setIndeterminate(true);
            progressText.setVisibility(View.VISIBLE);
            progressText.setText(R.string.mods_downloading);
            PojavApplication.sExecutorService.execute(() -> {
                IOException error = null;
                try {
                    ModUpdateChecker.downloadModUpdate(mod, update, mContext.modsDir, (percent, message) -> runOnUi(() -> {
                        if (percent >= 0) progress.setProgress(percent);
                        else progress.setIndeterminate(true);
                        progressText.setText(percent >= 0
                                ? getString(R.string.mods_downloading_percent, percent) : getString(R.string.mods_downloading));
                    }));
                } catch (IOException e) {
                    error = e;
                } catch (Throwable t) {
                    error = new IOException(t.getMessage() == null ? "Update failed" : t.getMessage());
                }
                final IOException finalError = error;
                runOnUi(() -> {
                    if (finalError == null) {
                        if (sheetRef[0] != null) sheetRef[0].dismiss();
                        Toast.makeText(requireContext(), R.string.mods_update_done, Toast.LENGTH_SHORT).show();
                        loadMods();
                    } else {
                        applyButton.setEnabled(true);
                        cancelButton.setEnabled(true);
                        progress.setVisibility(View.GONE);
                        progressText.setText(getString(R.string.mods_update_failed, finalError.getMessage()));
                    }
                });
            });
        });
        sheetRef[0] = trackSheet(AnimatedBottomSheet.show(requireContext(), content));
    }

    private void showDeleteSheet(final ModEntry mod) {
        View content = LayoutInflater.from(requireContext()).inflate(R.layout.sheet_info, null);
        ((TextView) content.findViewById(R.id.sheet_info_title)).setText(R.string.mods_delete_title);
        ((TextView) content.findViewById(R.id.sheet_info_body)).setText(getString(R.string.mods_delete_body, mod.displayName, mod.fileName));
        final MineButton closeButton = content.findViewById(R.id.sheet_info_close);
        final MineButton deleteButton = content.findViewById(R.id.sheet_info_confirm);
        deleteButton.setVisibility(View.VISIBLE);
        deleteButton.setText(R.string.global_delete);
        closeButton.setText(R.string.global_cancel);
        AnimUtils.applySpringPress(closeButton, deleteButton);
        final AnimatedBottomSheet[] sheetRef = new AnimatedBottomSheet[1];
        closeButton.setOnClickListener(v -> {
            if (sheetRef[0] != null) sheetRef[0].dismiss();
        });
        deleteButton.setOnClickListener(v -> {
            deleteButton.setEnabled(false);
            PojavApplication.sExecutorService.execute(() -> {
                boolean deleted = false;
                try {
                    deleted = mod.file != null && mod.file.delete();
                    if (!deleted && mod.file != null && mod.file.exists()) deleted = false;
                } catch (Throwable ignored) {}
                final boolean ok = deleted;
                runOnUi(() -> {
                    if (sheetRef[0] != null) sheetRef[0].dismiss();
                    if (ok) {
                        Toast.makeText(requireContext(), R.string.mods_delete_done, Toast.LENGTH_SHORT).show();
                        loadMods();
                    } else {
                        showInfoSheet(getString(R.string.mods_action_failed_title), getString(R.string.mods_delete_failed));
                    }
                });
            });
        });
        sheetRef[0] = trackSheet(AnimatedBottomSheet.show(requireContext(), content));
    }

    private AnimatedBottomSheet showInfoSheet(String titleText, String bodyText) {
        if (!isAdded() || getContext() == null) return null;
        View content = LayoutInflater.from(requireContext()).inflate(R.layout.sheet_info, null);
        ((TextView) content.findViewById(R.id.sheet_info_title)).setText(titleText);
        ((TextView) content.findViewById(R.id.sheet_info_body)).setText(bodyText);
        final MineButton closeButton = content.findViewById(R.id.sheet_info_close);
        final MineButton confirmButton = content.findViewById(R.id.sheet_info_confirm);
        confirmButton.setVisibility(View.GONE);
        closeButton.setText(R.string.global_close);
        AnimUtils.applySpringPress(closeButton);
        final AnimatedBottomSheet[] sheetRef = new AnimatedBottomSheet[1];
        closeButton.setOnClickListener(v -> {
            if (sheetRef[0] != null) sheetRef[0].dismiss();
        });
        sheetRef[0] = trackSheet(AnimatedBottomSheet.show(requireContext(), content));
        return sheetRef[0];
    }

    // ---------------------------------------------------------------- pack update

    private void checkPackUpdate() {
        if (mPackBusy) return;
        if (mContext.metadata == null || !mContext.metadata.hasUpdateSource()) {
            mPackStatusView.setText(R.string.mods_pack_no_source);
            return;
        }
        mPackBusy = true;
        mCheckButton.setEnabled(false);
        mUpdateButton.setVisibility(View.GONE);
        mPackProgress.setVisibility(View.VISIBLE);
        mPackProgress.setIndeterminate(true);
        mPackProgressText.setVisibility(View.VISIBLE);
        mPackProgressText.setText(R.string.mods_pack_checking);
        mPackStatusView.setText(R.string.mods_pack_checking);

        PojavApplication.sExecutorService.execute(() -> {
            ModUpdateChecker.PackUpdateResult result = null;
            IOException error = null;
            try {
                result = ModUpdateChecker.checkPackUpdate(mContext, mCurseForgeKey);
            } catch (IOException e) {
                error = e;
            } catch (Throwable t) {
                error = new IOException(t.getMessage() == null ? "Update check failed" : t.getMessage());
            }
            final ModUpdateChecker.PackUpdateResult finalResult = result;
            final IOException finalError = error;
            runOnUi(() -> {
                mPackBusy = false;
                mCheckButton.setEnabled(true);
                mPackProgress.setVisibility(View.GONE);
                mPackProgressText.setVisibility(View.GONE);
                if (finalError != null) {
                    mPackStatusView.setText(getString(R.string.mods_pack_check_failed, finalError.getMessage()));
                    return;
                }
                if (finalResult == null) {
                    mPackStatusView.setText(getString(R.string.mods_pack_check_failed, ""));
                    return;
                }
                switch (finalResult.status) {
                    case ModUpdateChecker.PackUpdateResult.STATUS_UPDATE_AVAILABLE:
                        mPackUpdate = finalResult;
                        mPackStatusView.setText(getString(R.string.mods_pack_update_available,
                                finalResult.currentVersionName == null ? "current" : finalResult.currentVersionName,
                                finalResult.latestVersionName == null ? "new version" : finalResult.latestVersionName));
                        mUpdateButton.setVisibility(View.VISIBLE);
                        AnimUtils.fadeSlideIn(mUpdateButton, 2);
                        showPackUpdateSheet(finalResult);
                        break;
                    case ModUpdateChecker.PackUpdateResult.STATUS_NO_SOURCE:
                        mPackStatusView.setText(R.string.mods_pack_no_source);
                        break;
                    case ModUpdateChecker.PackUpdateResult.STATUS_UP_TO_DATE:
                    default:
                        mPackUpdate = null;
                        mPackStatusView.setText(getString(R.string.mods_pack_up_to_date,
                                finalResult.currentVersionName == null ? "" : finalResult.currentVersionName));
                        break;
                }
            });
        });
    }

    private void showPackUpdateSheet(final ModUpdateChecker.PackUpdateResult update) {
        if (update == null || !isAdded() || getContext() == null) return;
        View content = LayoutInflater.from(requireContext()).inflate(R.layout.sheet_pack_update, null);
        TextView title = content.findViewById(R.id.sheet_pack_title);
        TextView body = content.findViewById(R.id.sheet_pack_body);
        final PixelProgressView progress = content.findViewById(R.id.sheet_pack_progress);
        final TextView progressText = content.findViewById(R.id.sheet_pack_progress_text);
        final MineButton applyButton = content.findViewById(R.id.sheet_pack_apply_button);
        final MineButton cancelButton = content.findViewById(R.id.sheet_pack_cancel_button);
        title.setText(R.string.mods_pack_update_prompt_title);
        body.setText(getString(R.string.mods_pack_update_prompt_body,
                mContext.getDisplayName(),
                update.currentVersionName == null ? "current" : update.currentVersionName,
                update.latestVersionName == null ? "new version" : update.latestVersionName));
        progress.setVisibility(View.GONE);
        progressText.setVisibility(View.GONE);
        AnimUtils.applySpringPress(applyButton, cancelButton);
        final AnimatedBottomSheet[] sheetRef = new AnimatedBottomSheet[1];
        cancelButton.setOnClickListener(v -> {
            if (sheetRef[0] != null) sheetRef[0].dismiss();
        });
        applyButton.setOnClickListener(v -> {
            if (sheetRef[0] != null) sheetRef[0].dismiss();
            applyPackUpdate(update);
        });
        sheetRef[0] = trackSheet(AnimatedBottomSheet.show(requireContext(), content));
    }

    private void applyPackUpdate(final ModUpdateChecker.PackUpdateResult update) {
        if (mPackBusy) return;
        mPackBusy = true;
        mCheckButton.setEnabled(false);
        mUpdateButton.setEnabled(false);
        mPackProgress.setVisibility(View.VISIBLE);
        mPackProgress.setProgress(0);
        mPackProgressText.setVisibility(View.VISIBLE);
        mPackProgressText.setText(R.string.mods_pack_applying);

        final Context appContext = requireContext().getApplicationContext();
        PojavApplication.sExecutorService.execute(() -> {
            IOException error = null;
            try {
                ModUpdateChecker.applyPackUpdate(appContext, mContext, update,
                        mCurseForgeKey, (percent, message) -> runOnUi(() -> {
                            if (percent >= 0) mPackProgress.setProgress(percent);
                            mPackProgressText.setText(message);
                        }));
            } catch (IOException e) {
                error = e;
            } catch (Throwable t) {
                error = new IOException(t.getMessage() == null ? "Update failed" : t.getMessage());
            }
            final IOException finalError = error;
            runOnUi(() -> {
                mPackBusy = false;
                mCheckButton.setEnabled(true);
                mUpdateButton.setEnabled(true);
                mPackProgress.setVisibility(View.GONE);
                mPackProgressText.setVisibility(View.GONE);
                if (finalError != null) {
                    mPackStatusView.setText(getString(R.string.mods_pack_update_failed, finalError.getMessage()));
                    showInfoSheet(getString(R.string.mods_pack_update_failed_title),
                            getString(R.string.mods_pack_update_failed, finalError.getMessage()));
                } else {
                    mPackUpdate = null;
                    mUpdateButton.setVisibility(View.GONE);
                    mPackStatusView.setText(getString(R.string.mods_pack_updated,
                            update.latestVersionName == null ? "new version" : update.latestVersionName));
                    loadMods();
                }
            });
        });
    }
}
