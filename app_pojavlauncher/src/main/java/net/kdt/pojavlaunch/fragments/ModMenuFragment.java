package net.kdt.pojavlaunch.fragments;

import android.content.Context;
import android.net.Uri;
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

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.kdt.mcgui.MineButton;
import com.kdt.mcgui.ProgressLayout;

import net.kdt.pojavlaunch.PojavApplication;
import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.contracts.OpenDocumentWithExtension;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.modloaders.modpacks.LocalModScanner;
import net.kdt.pojavlaunch.modloaders.modpacks.ModEntry;
import net.kdt.pojavlaunch.modloaders.modpacks.ModListAdapter;
import net.kdt.pojavlaunch.modloaders.modpacks.ModUpdateChecker;
import net.kdt.pojavlaunch.modloaders.modpacks.ModpackContext;
import net.kdt.pojavlaunch.modloaders.modpacks.api.ModrinthApi;
import net.kdt.pojavlaunch.utils.AnimUtils;
import net.kdt.pojavlaunch.widget.AnimatedBottomSheet;
import net.kdt.pojavlaunch.widget.PixelProgressView;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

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
    private MineButton mUploadModButton;
    private RecyclerView mRecyclerView;
    private EditText mSearchEdit;
    private View mPackCard;
    private MineButton mGtnhButton;
    private TextView mGtnhStatus;
    private PixelProgressView mGtnhProgress;
    private TextView mGtnhProgressText;

    private ModUpdateChecker.PackUpdateResult mPackUpdate;
    private boolean mPackBusy = false;
    private final List<AnimatedBottomSheet> mSheets = new ArrayList<>();

    private final ActivityResultLauncher<Object> mUploadModLauncher =
            registerForActivityResult(new OpenDocumentWithExtension("jar"), uri -> {
                if (uri == null) return;
                uploadMod(uri);
            });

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
        mUploadModButton = view.findViewById(R.id.upload_mod_button);
        mRecyclerView = view.findViewById(R.id.mod_menu_list);
        mSearchEdit = view.findViewById(R.id.mod_menu_search);
        mPackCard = view.findViewById(R.id.mod_menu_pack_card);
        mGtnhButton = view.findViewById(R.id.gtnh_update_button);
        mGtnhStatus = view.findViewById(R.id.gtnh_status);
        mGtnhProgress = view.findViewById(R.id.gtnh_progress);
        mGtnhProgressText = view.findViewById(R.id.gtnh_progress_text);

        ImageButton backButton = view.findViewById(R.id.mod_menu_back);
        AnimUtils.applySpringPress(backButton, mCheckButton, mUpdateButton, mAddModsButton, mUploadModButton);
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
        if (mUploadModButton != null) mUploadModButton.setOnClickListener(v -> mUploadModLauncher.launch(null));

        setupGtnh();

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

    private static String compact(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = Character.toLowerCase(s.charAt(i));
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')) sb.append(c);
        }
        return sb.toString();
    }

    private static boolean matchesGtnh(String compact) {
        return compact.contains("gtnh") || compact.contains("gregtech") || compact.contains("newhorizons");
    }

    private boolean isGtnhProfile() {
        try {
            String[] candidates = new String[] {
                mContext == null ? null : mContext.getDisplayName(),
                (mContext != null && mContext.metadata != null) ? mContext.metadata.title : null,
                (mContext != null && mContext.profile != null) ? mContext.profile.name : null
            };
            for (String c : candidates) {
                if (matchesGtnh(compact(c))) return true;
            }
        } catch (Throwable ignored) {}
        // content fallback: scan instance mods folder for a GTNH jar
        try {
            if (mContext != null && mContext.instanceDir != null) {
                File modsDir = new File(mContext.instanceDir, "mods");
                File[] files = modsDir.listFiles();
                if (files != null) {
                    for (File f : files) {
                        if (f == null || !f.isFile()) continue;
                        String n = f.getName().toLowerCase(Locale.ROOT);
                        if (!n.endsWith(".jar")) continue;
                        if (n.startsWith("gt5-unofficial") || n.contains("gregtech")) return true;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private String getInstalledGtnhVersion() {
        try {
            if (mContext != null && mContext.metadata != null && Tools.isValidString(mContext.metadata.versionName))
                return mContext.metadata.versionName;
            if (mContext != null && mContext.profile != null && Tools.isValidString(mContext.profile.name)) {
                java.util.regex.Matcher m = java.util.regex.Pattern.compile("([0-9]+\\.[0-9]+(?:\\.[0-9]+)?)").matcher(mContext.profile.name);
                if (m.find()) return m.group(1);
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static String modBaseName(String fileName) {
        if (fileName == null) return "";
        String name = fileName;
        int dot = name.toLowerCase().lastIndexOf(".jar");
        if (dot >= 0) name = name.substring(0, dot);
        // strip known loader/modpack suffixes
        name = name.replaceAll("(?i)(-gtnh|-forge|-fabric|-neoforge|-quilt)$", "");
        // strip trailing version tokens repeatedly
        boolean changed = true;
        while (changed && !name.isEmpty()) {
            changed = false;
            String next = name.replaceAll("([_ \\-]?v?\\d[\\w.+\\-]*)$", "");
            if (!next.equals(name) && !next.trim().isEmpty()) {
                name = next;
                changed = true;
            }
        }
        // strip suffixes again after version removal
        name = name.replaceAll("(?i)(-gtnh|-forge|-fabric|-neoforge|-quilt)$", "");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < name.length(); i++) {
            char c = Character.toLowerCase(name.charAt(i));
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')) sb.append(c);
        }
        return sb.toString();
    }

    private static java.util.Set<String> collectExpectedJarNamesFromZip(java.util.zip.ZipFile zf) {
        java.util.Set<String> result = new java.util.LinkedHashSet<>();
        try {
            java.util.Enumeration<? extends java.util.zip.ZipEntry> entries = zf.entries();
            while (entries.hasMoreElements()) {
                java.util.zip.ZipEntry e = entries.nextElement();
                if (e.isDirectory()) continue;
                String path = e.getName().replace('\\', '/');
                if (!path.toLowerCase().endsWith(".jar")) continue;
                if (path.startsWith("overrides/mods/") || path.startsWith("client-overrides/mods/")) {
                    result.add(path.substring(path.lastIndexOf('/') + 1));
                }
            }
            if (result.isEmpty() && zf.getEntry("modrinth.index.json") != null) {
                net.kdt.pojavlaunch.modloaders.modpacks.models.ModrinthIndex idx =
                    net.kdt.pojavlaunch.Tools.GLOBAL_GSON.fromJson(
                        net.kdt.pojavlaunch.Tools.read(net.kdt.pojavlaunch.utils.ZipUtils.getEntryStream(zf, "modrinth.index.json")),
                        net.kdt.pojavlaunch.modloaders.modpacks.models.ModrinthIndex.class);
                if (idx != null && idx.files != null) {
                    for (net.kdt.pojavlaunch.modloaders.modpacks.models.ModrinthIndex.ModrinthIndexFile f : idx.files) {
                        if (f == null || f.path == null) continue;
                        String pl = f.path.replace('\\', '/');
                        if (!pl.toLowerCase().endsWith(".jar")) continue;
                        if (pl.startsWith("mods/")) result.add(pl.substring(pl.lastIndexOf('/') + 1));
                    }
                }
            }
        } catch (Throwable ignored) {}
        return result;
    }

    private java.util.Set<String> getGtnhExpectedJarNames() {
        java.util.Set<String> result = new java.util.LinkedHashSet<>();
        try {
            if (mContext != null && mContext.metadata != null && mContext.metadata.packFiles != null) {
                for (String p : mContext.metadata.packFiles) {
                    if (p == null) continue;
                    String pl = p.replace('\\', '/');
                    String name = pl.substring(pl.lastIndexOf('/') + 1);
                    if (name.toLowerCase().endsWith(".jar")) result.add(name);
                }
            }
            if (result.isEmpty()) {
                String ver = getInstalledGtnhVersion();
                if (ver != null) {
                    File cached = new File(net.kdt.pojavlaunch.Tools.DIR_CACHE, "gtnh_mobile_" + ver + ".mrpack");
                    if (cached.isFile()) {
                        try (java.util.zip.ZipFile zf = new java.util.zip.ZipFile(cached)) {
                            result.addAll(collectExpectedJarNamesFromZip(zf));
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
        return result;
    }

    private static String packKey(String fileName) {
        if (fileName == null) return "";
        String name = fileName;
        int dot = name.toLowerCase().lastIndexOf(".jar");
        if (dot >= 0) name = name.substring(0, dot);
        int cut = name.length();
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (c == '-' || c == '_' || c == '[' || c == ' ') { cut = i; break; }
        }
        name = name.substring(0, cut);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < name.length(); i++) {
            char c = Character.toLowerCase(name.charAt(i));
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')) sb.append(c);
        }
        return sb.toString();
    }

    private void cleanDuplicateGtnhMods() {
        if (!isGtnhProfile()) return;
        net.kdt.pojavlaunch.PojavApplication.sExecutorService.execute(() -> {
            try {
                if (mContext == null || mContext.instanceDir == null) return;
                File modsDir = new File(mContext.instanceDir, "mods");
                File[] files = modsDir.listFiles();
                if (files == null) return;
                java.util.Set<String> expected = getGtnhExpectedJarNames();
                if (expected.isEmpty()) return;
                java.util.Set<String> expectedKeys = new java.util.HashSet<>();
                for (String name : expected) expectedKeys.add(packKey(name));
                for (File f : files) {
                    if (f == null || !f.isFile()) continue;
                    String name = f.getName();
                    if (!name.toLowerCase().endsWith(".jar")) continue;
                    if (expected.contains(name)) continue;
                    String key = packKey(name);
                    if (key.isEmpty() || !expectedKeys.contains(key)) continue;
                    try {
                        boolean ok = f.delete();
                        System.out.println("Removed stale duplicate mod: " + name + " (deleted=" + ok + ")");
                        File disabled = new File(f.getParentFile(), name + ".disabled");
                        if (disabled.isFile()) disabled.delete();
                    } catch (Throwable ignored) {}
                }
                runOnUi(() -> loadMods());
            } catch (Throwable ignored) {}
        });
    }

    private void setupGtnh() {
        if (!isGtnhProfile()) {
            if (mGtnhButton != null) mGtnhButton.setVisibility(View.GONE);
            if (mGtnhStatus != null) mGtnhStatus.setVisibility(View.GONE);
            if (mGtnhProgress != null) mGtnhProgress.setVisibility(View.GONE);
            if (mGtnhProgressText != null) mGtnhProgressText.setVisibility(View.GONE);
            return;
        }
        if (mGtnhButton != null) {
            mGtnhButton.setVisibility(View.VISIBLE);
            mGtnhButton.setOnClickListener(v -> runGtnhUpdate());
        }
        if (mGtnhStatus != null) {
            mGtnhStatus.setVisibility(View.VISIBLE);
            String installedVer = getInstalledGtnhVersion();
            if (installedVer != null) mGtnhStatus.setText(getString(R.string.gtnh_status_installed, installedVer));
            else mGtnhStatus.setText(R.string.gtnh_status_checking);
        }
        cleanDuplicateGtnhMods();
    }

    private void setGtnhState(String text, int progress, boolean showProgress) {
        runOnUi(() -> {
            if (mGtnhStatus != null) {
                mGtnhStatus.setVisibility(View.VISIBLE);
                mGtnhStatus.setText(text);
            }
            if (mGtnhProgress != null) mGtnhProgress.setVisibility(showProgress ? View.VISIBLE : View.GONE);
            if (mGtnhProgressText != null) mGtnhProgressText.setVisibility(showProgress ? View.VISIBLE : View.GONE);
            if (showProgress && mGtnhProgress != null) mGtnhProgress.setProgress(progress);
            if (showProgress && mGtnhProgressText != null) mGtnhProgressText.setText(progress + "%");
        });
    }

    private void runGtnhUpdate() {
        if (mContext == null || mContext.instanceDir == null) return;
        if (mGtnhButton != null) runOnUi(() -> mGtnhButton.setEnabled(false));
        PojavApplication.sExecutorService.execute(() -> {
            final String oldVersion = getInstalledGtnhVersion();
            ProgressLayout.clearProgress(ProgressLayout.INSTALL_MODPACK);
            try {
                setGtnhState(getStringSafe(R.string.gtnh_status_checking), 0, true);
                String json = null;
                try {
                    json = net.kdt.pojavlaunch.utils.DownloadUtils.downloadString("https://downloads.gtnewhorizons.com/versions.json");
                } catch (Throwable t) {
                    json = null;
                }
                String latestVersion = null;
                String mobileUrl = null;
                String changelogUrl = null;
                if (json != null) {
                    com.google.gson.JsonObject root = com.google.gson.JsonParser.parseString(json).getAsJsonObject();
                    long bestDate = -1;
                    for (java.util.Map.Entry<String, com.google.gson.JsonElement> e : root.entrySet()) {
                        if (!e.getValue().isJsonObject()) continue;
                        com.google.gson.JsonObject entry = e.getValue().getAsJsonObject();
                        if (!entry.has("mobileUrl") || entry.get("mobileUrl").isJsonNull()) continue;
                        String mu = entry.get("mobileUrl").getAsString();
                        if (mu == null || mu.trim().isEmpty()) continue;
                        String rd = entry.has("releaseDate") ? entry.get("releaseDate").getAsString() : "";
                        long dateVal = 0;
                        try { dateVal = Long.parseLong(rd.replace("/", "")); } catch (Throwable ignored) {}
                        if (dateVal >= bestDate) {
                            bestDate = dateVal;
                            latestVersion = e.getKey();
                            mobileUrl = mu;
                            if (entry.has("description")) {
                                String desc = entry.get("description").getAsString();
                                java.util.regex.Matcher m = java.util.regex.Pattern.compile("href=\"([^\"]+)\"").matcher(desc);
                                if (m.find()) changelogUrl = m.group(1);
                            }
                        }
                    }
                }
                if (latestVersion == null || mobileUrl == null) {
                    try {
                        String listing = net.kdt.pojavlaunch.utils.DownloadUtils.downloadString("https://files.gtnewhorizons.com/?path=Mobile/");
                        java.util.regex.Matcher m = java.util.regex.Pattern.compile("GT_New_Horizons_([0-9][0-9A-Za-z\\.\\-]*?)\\.mrpack").matcher(listing);
                        while (m.find()) {
                            String v = m.group(1).replace("_", ".");
                            if (latestVersion == null || v.compareTo(latestVersion) > 0) {
                                latestVersion = v;
                                mobileUrl = "https://downloads.gtnewhorizons.com/Mobile/GT_New_Horizons_" + m.group(1) + ".mrpack";
                            }
                        }
                    } catch (Throwable ignored) {}
                }
                if (latestVersion == null || mobileUrl == null) {
                    setGtnhState(getStringSafe(R.string.gtnh_status_failed, "Could not check for updates"), 0, false);
                    if (mGtnhButton != null) runOnUi(() -> mGtnhButton.setEnabled(true));
                    return;
                }

                String installed = null;
                if (mContext.metadata != null && mContext.metadata.versionName != null) installed = mContext.metadata.versionName;
                else if (mContext.profile != null && mContext.profile.name != null) installed = mContext.profile.name;

                boolean upToDate = installed != null && installed.contains(latestVersion);
                if (upToDate) {
                    String msg = getStringSafe(R.string.gtnh_status_up_to_date);
                    if (changelogUrl != null) msg = msg + "\n" + changelogUrl;
                    setGtnhState(msg, 100, false);
                    if (mGtnhButton != null) runOnUi(() -> mGtnhButton.setEnabled(true));
                    return;
                }
                String availMsg = getStringSafe(R.string.gtnh_status_available, latestVersion);
                if (changelogUrl != null) availMsg = availMsg + "\n" + changelogUrl;
                setGtnhState(availMsg, 0, true);

                // backup
                File backupDir = new File(requireContext().getFilesDir(), "backups");
                backupDir.mkdirs();
                String ts = new java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.US).format(new java.util.Date());
                File backupFile = new File(backupDir, "gtnh_backup_" + ts + ".zip");
                zipFolder(mContext.instanceDir, backupFile);
                long sizeKb = backupFile.length() / 1024;
                String sizeStr = sizeKb >= 1024 ? String.format(java.util.Locale.US, "%.1f MB", backupFile.length() / (1024.0 * 1024.0)) : (sizeKb + " KB");
                setGtnhState(getStringSafe(R.string.gtnh_status_backup, backupFile.getName(), sizeStr), 0, true);

                setGtnhState(getStringSafe(R.string.gtnh_status_reimport), 0, true);

                File mrpackFile = new File(net.kdt.pojavlaunch.Tools.DIR_CACHE, "gtnh_mobile_" + latestVersion + ".mrpack");
                net.kdt.pojavlaunch.utils.FileUtils.ensureParentDirectory(mrpackFile);
                net.kdt.pojavlaunch.utils.DownloadUtils.downloadFileMonitored(mobileUrl, mrpackFile, null, new net.kdt.pojavlaunch.Tools.DownloaderFeedback() {
                    @Override
                    public void updateProgress(int curr, int max) {
                        int pct = max > 0 ? (int) ((curr * 100L) / max) : 0;
                        setGtnhState(getStringSafe(R.string.gtnh_status_downloading, pct), pct, true);
                    }
                });

                setGtnhState(getStringSafe(R.string.gtnh_status_installing), 100, true);
                java.util.Set<String> expectedJarNames = new java.util.LinkedHashSet<>();
                java.util.Set<String> newPackFiles = new java.util.HashSet<>();
                try (java.util.zip.ZipFile zf = new java.util.zip.ZipFile(mrpackFile)) {
                    expectedJarNames.addAll(collectExpectedJarNamesFromZip(zf));
                    for (String name : expectedJarNames) newPackFiles.add("mods/" + name);
                } catch (Throwable ignored) {}
                try {
                    net.kdt.pojavlaunch.modloaders.modpacks.ModUpdateChecker.removeStalePackMods(mContext.instanceDir, newPackFiles);
                } catch (Throwable ignored) {}
                net.kdt.pojavlaunch.modloaders.modpacks.api.ModrinthApi api = new net.kdt.pojavlaunch.modloaders.modpacks.api.ModrinthApi();
                api.installMrpack(mrpackFile, mContext.instanceDir);
                if (mContext.metadata != null) {
                    mContext.metadata.versionName = latestVersion;
                    mContext.metadata.updatedAt = System.currentTimeMillis();
                    if (!newPackFiles.isEmpty()) mContext.metadata.packFiles = newPackFiles.toArray(new String[0]);
                    if (mContext.metadata.title != null && oldVersion != null && mContext.metadata.title.contains(oldVersion)) {
                        mContext.metadata.title = mContext.metadata.title.replace(oldVersion, latestVersion);
                    }
                    try { mContext.metadata.write(mContext.instanceDir); } catch (Throwable ignored) {}
                }
                if (mContext.profile != null && mContext.profile.name != null) {
                    String name = mContext.profile.name;
                    if (oldVersion != null && name.contains(oldVersion)) {
                        name = name.replace(oldVersion, latestVersion);
                    } else if (!name.matches(".*\\d.*")) {
                        name = name + " " + latestVersion;
                    }
                    mContext.profile.name = name;
                    try { net.kdt.pojavlaunch.value.launcherprofiles.LauncherProfiles.write(); } catch (Throwable ignored) {}
                }
                runOnUi(() -> {
                    if (mProfileNameView != null) {
                        String profileText = mContext.getDisplayName();
                        if (mContext.getLoaderDisplayName() != null) profileText += " · " + mContext.getLoaderDisplayName();
                        if (mContext.getMcVersion() != null) profileText += " · " + mContext.getMcVersion();
                        mProfileNameView.setText(profileText);
                    }
                });
                cleanDuplicateGtnhMods();
                setGtnhState(getStringSafe(R.string.gtnh_status_done), 100, false);
            } catch (Throwable t) {
                String msg = t.getMessage() == null ? "Unknown error" : t.getMessage();
                setGtnhState(getStringSafe(R.string.gtnh_status_failed, msg), 0, false);
            } finally {
                if (mGtnhButton != null) runOnUi(() -> mGtnhButton.setEnabled(true));
                runOnUi(() -> ProgressLayout.clearProgress(ProgressLayout.INSTALL_MODPACK));
            }
        });
    }

    private void zipFolder(File source, File zipFile) throws Exception {
        try (ZipOutputStream zos = new ZipOutputStream(new java.io.FileOutputStream(zipFile))) {
            zipFolderRecursive(source, source, zos);
        }
    }

    private void zipFolderRecursive(File root, File current, ZipOutputStream zos) throws Exception {
        File[] children = current.listFiles();
        if (children == null) return;
        for (File f : children) {
            if (f.isDirectory()) {
                zipFolderRecursive(root, f, zos);
            } else {
                String entryName = root.toURI().relativize(f.toURI()).getPath();
                ZipEntry entry = new ZipEntry(entryName);
                zos.putNextEntry(entry);
                java.io.FileInputStream fis = new java.io.FileInputStream(f);
                byte[] buf = new byte[8192];
                int n;
                while ((n = fis.read(buf)) > 0) zos.write(buf, 0, n);
                fis.close();
                zos.closeEntry();
            }
        }
    }

    private String getStringSafe(int resId, Object... args) {
        try {
            if (args == null || args.length == 0) return getString(resId);
            return getString(resId, args);
        } catch (Throwable t) {
            return "";
        }
    }

    // ---------------------------------------------------------------- upload mod

    private void uploadMod(Uri uri) {
        if (uri == null || !isAdded() || getContext() == null) return;
        if (mContext == null || mContext.modsDir == null) return;
        PojavApplication.sExecutorService.execute(() -> {
            String name = null;
            try (android.database.Cursor c = requireContext().getContentResolver().query(
                    uri, new String[]{android.provider.OpenableColumns.DISPLAY_NAME}, null, null, null)) {
                if (c != null && c.moveToFirst()) name = c.getString(0);
            } catch (Throwable ignored) {}
            if (name == null || name.trim().isEmpty()) name = "uploaded.jar";
            if (!name.toLowerCase(Locale.ROOT).endsWith(".jar")) {
                final String msg = getString(R.string.mods_upload_not_jar);
                runOnUi(() -> Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show());
                return;
            }
            File modsDir = mContext.modsDir;
            try { modsDir.mkdirs(); } catch (Throwable ignored) {}
            final File target = new File(modsDir, name);
            final String finalName = name;
            if (target.exists()) {
                runOnUi(() -> showReplaceModDialog(uri, finalName, target));
                return;
            }
            try {
                copyUriToFile(uri, target);
                runOnUi(() -> {
                    Toast.makeText(requireContext(), getString(R.string.mods_upload_done, finalName), Toast.LENGTH_SHORT).show();
                    loadMods();
                });
            } catch (Throwable t) {
                final String err = t.getMessage() == null ? "" : t.getMessage();
                runOnUi(() -> Toast.makeText(requireContext(), getString(R.string.mods_upload_failed, err), Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void showReplaceModDialog(Uri uri, String name, File target) {
        if (!isAdded() || getContext() == null) return;
        new android.app.AlertDialog.Builder(requireContext())
                .setTitle(R.string.mods_upload_replace_title)
                .setMessage(getString(R.string.mods_upload_replace_body, name))
                .setPositiveButton("Replace", (d, w) -> {
                    PojavApplication.sExecutorService.execute(() -> {
                        try {
                            if (target.exists()) target.delete();
                            copyUriToFile(uri, target);
                            runOnUi(() -> {
                                Toast.makeText(requireContext(), getString(R.string.mods_upload_done, name), Toast.LENGTH_SHORT).show();
                                loadMods();
                            });
                        } catch (Throwable t) {
                            final String err = t.getMessage() == null ? "" : t.getMessage();
                            runOnUi(() -> Toast.makeText(requireContext(), getString(R.string.mods_upload_failed, err), Toast.LENGTH_SHORT).show());
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void copyUriToFile(Uri uri, File target) throws Exception {
        InputStream in = null;
        java.io.FileOutputStream out = null;
        try {
            in = requireContext().getContentResolver().openInputStream(uri);
            if (in == null) throw new IOException("Cannot open file");
            out = new java.io.FileOutputStream(target);
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) >= 0) out.write(buf, 0, n);
            out.flush();
        } finally {
            if (in != null) try { in.close(); } catch (Throwable ignored) {}
            if (out != null) try { out.close(); } catch (Throwable ignored) {}
        }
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
