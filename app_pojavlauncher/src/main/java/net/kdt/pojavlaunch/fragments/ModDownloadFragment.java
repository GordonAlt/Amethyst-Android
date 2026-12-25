package net.kdt.pojavlaunch.fragments;

import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.LruCache;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.kdt.SimpleArrayAdapter;
import com.kdt.mcgui.MineButton;

import net.kdt.pojavlaunch.PojavApplication;
import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.modloaders.modpacks.ModpackContext;
import net.kdt.pojavlaunch.utils.AnimUtils;
import net.kdt.pojavlaunch.widget.AnimatedBottomSheet;
import net.kdt.pojavlaunch.widget.PixelProgressView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class ModDownloadFragment extends Fragment {
    public static final String TAG = "ModDownloadFragment";

    private static final String MODRINTH_API = "https://api.modrinth.com/v2";
    private static final String CURSEFORGE_API = "https://api.curseforge.com/v1";
    private static final String SOURCE_MODRINTH = "modrinth";
    private static final String SOURCE_CURSEFORGE = "curseforge";

    private ModpackContext mContext;
    private String mCurseForgeKey;
    private RecyclerView mRecyclerView;
    private ModDownloadAdapter mAdapter;
    private EditText mSearchEdit;
    private View mProgress;
    private TextView mEmptyView;
    private TextView mProfileNameView;

    private Button mModrinthButton;
    private Button mCurseForgeButton;
    private Spinner mLoaderSpinner;
    private Spinner mVersionSpinner;
    private SimpleArrayAdapter<String> mLoaderAdapter;
    private SimpleArrayAdapter<String> mVersionAdapter;

    private String mSource = SOURCE_MODRINTH;
    private String mSelectedLoader;
    private String mSelectedVersion;
    private boolean mIgnoreVersionCallback = false;
    private View mDependencySheetView;
    private List<Dependency> mDependencySheetDeps;
    private boolean mDependencyLookupFailed = false;
    private final List<AnimatedBottomSheet> mSheets = new ArrayList<>();

    public ModDownloadFragment() {
        super(R.layout.fragment_mod_download);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mContext = ModpackContext.fromCurrentProfile();
        mCurseForgeKey = getString(R.string.curseforge_api_key);

        mProfileNameView = view.findViewById(R.id.mod_download_profile_name);
        mRecyclerView = view.findViewById(R.id.mod_download_list);
        mSearchEdit = view.findViewById(R.id.mod_download_search);
        mProgress = view.findViewById(R.id.mod_download_progress);
        mEmptyView = view.findViewById(R.id.mod_download_empty);

        mModrinthButton = view.findViewById(R.id.mod_download_platform_modrinth);
        mCurseForgeButton = view.findViewById(R.id.mod_download_platform_curseforge);
        mLoaderSpinner = view.findViewById(R.id.mod_download_loader_spinner);
        mVersionSpinner = view.findViewById(R.id.mod_download_version_spinner);

        String profileText = mContext.getDisplayName();
        if (mContext.getLoaderDisplayName() != null) profileText += " · " + mContext.getLoaderDisplayName();
        if (mContext.getMcVersion() != null) profileText += " · " + mContext.getMcVersion();
        mProfileNameView.setText(profileText);

        mAdapter = new ModDownloadAdapter(requireContext(), this::openVersionSheet);
        mRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        mRecyclerView.setAdapter(mAdapter);

        View backButton = view.findViewById(R.id.mod_download_back);
        backButton.setOnClickListener(v -> {
            if (getParentFragmentManager().getBackStackEntryCount() > 0)
                getParentFragmentManager().popBackStack();
        });

        // Default loader: profile loader when detected, otherwise All.
        mSelectedLoader = getString(R.string.mods_download_filter_all);
        String profileLoader = mContext.getLoaderType();
        List<String> loaderItems = Arrays.asList(
                getString(R.string.mods_download_filter_all),
                getString(R.string.mods_download_loader_fabric),
                getString(R.string.mods_download_loader_forge),
                getString(R.string.mods_download_loader_neoforge),
                getString(R.string.mods_download_loader_quilt));
        if (profileLoader != null) {
            for (String item : loaderItems) {
                if (item.equalsIgnoreCase(profileLoader)) {
                    mSelectedLoader = item;
                    break;
                }
            }
        }

        String anyVersionLabel = getString(R.string.mods_download_filter_any_version);
        mSelectedVersion = mContext.getMcVersion();
        if (mSelectedVersion == null || mSelectedVersion.trim().isEmpty()) mSelectedVersion = anyVersionLabel;

        mLoaderAdapter = new SimpleArrayAdapter<String>(new ArrayList<>(loaderItems)) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                if (view instanceof TextView) {
                    TextView text = (TextView) view;
                    text.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary_text));
                    text.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                            getResources().getDimension(R.dimen._10ssp));
                    text.setSingleLine(true);
                    text.setEllipsize(TextUtils.TruncateAt.END);
                }
                return view;
            }
        };
        mLoaderSpinner.setAdapter(mLoaderAdapter);
        setSpinnerSelection(mLoaderSpinner, mSelectedLoader);

        List<String> initialVersions = new ArrayList<>();
        initialVersions.add(anyVersionLabel);
        if (!mSelectedVersion.equals(anyVersionLabel) && !initialVersions.contains(mSelectedVersion))
            initialVersions.add(mSelectedVersion);
        mVersionAdapter = new SimpleArrayAdapter<String>(initialVersions) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                if (view instanceof TextView) {
                    TextView text = (TextView) view;
                    text.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary_text));
                    text.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                            getResources().getDimension(R.dimen._10ssp));
                    text.setSingleLine(true);
                    text.setEllipsize(TextUtils.TruncateAt.END);
                }
                return view;
            }
        };
        mVersionSpinner.setAdapter(mVersionAdapter);
        setSpinnerSelection(mVersionSpinner, mSelectedVersion);

        updatePlatformButtons();

        mModrinthButton.setOnClickListener(v -> {
            if (!mSource.equals(SOURCE_MODRINTH)) {
                mSource = SOURCE_MODRINTH;
                updatePlatformButtons();
                search(mSearchEdit.getText().toString());
            }
        });
        mCurseForgeButton.setOnClickListener(v -> {
            if (!mSource.equals(SOURCE_CURSEFORGE)) {
                mSource = SOURCE_CURSEFORGE;
                updatePlatformButtons();
                search(mSearchEdit.getText().toString());
            }
        });

        mLoaderSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                String selected = (String) parent.getItemAtPosition(position);
                if (selected == null) return;
                if (!selected.equals(mSelectedLoader)) {
                    mSelectedLoader = selected;
                    search(mSearchEdit.getText().toString());
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        mVersionSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                if (mIgnoreVersionCallback) return;
                String selected = (String) parent.getItemAtPosition(position);
                if (selected == null) return;
                if (!selected.equals(mSelectedVersion)) {
                    mSelectedVersion = selected;
                    search(mSearchEdit.getText().toString());
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        mSearchEdit.setOnEditorActionListener((v, actionId, event) -> {
            search(mSearchEdit.getText().toString());
            mSearchEdit.clearFocus();
            return true;
        });

        loadGameVersions();

        AnimUtils.fadeSlideIn(view.findViewById(R.id.mod_download_topbar), 0);
        search("");
    }

    private void setSpinnerSelection(Spinner spinner, String value) {
        if (spinner == null || value == null) return;
        for (int i = 0; i < spinner.getCount(); i++) {
            Object item = spinner.getItemAtPosition(i);
            if (value.equals(String.valueOf(item))) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    private void updatePlatformButtons() {
        int selectedColor = ContextCompat.getColor(requireContext(), R.color.mc_green_light);
        int normalColor = ContextCompat.getColor(requireContext(), R.color.primary_text);
        boolean modrinth = mSource.equals(SOURCE_MODRINTH);
        mModrinthButton.setTextColor(modrinth ? selectedColor : normalColor);
        mCurseForgeButton.setTextColor(modrinth ? normalColor : selectedColor);
    }

    private void loadGameVersions() {
        PojavApplication.sExecutorService.execute(() -> {
            String anyVersionLabel = getString(R.string.mods_download_filter_any_version);
            List<String> loaded = new ArrayList<>();
            loaded.add(anyVersionLabel);
            try {
                String json = get(MODRINTH_API + "/tag/game_version");
                JSONArray arr = new JSONArray(json);
                int count = 0;
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.optJSONObject(i);
                    if (o == null) continue;
                    String type = o.optString("version_type");
                    if (!"release".equals(type) && !"beta".equals(type)) continue;
                    String v = o.optString("version");
                    if (v == null || v.trim().isEmpty()) continue;
                    if (loaded.contains(v)) continue;
                    loaded.add(v);
                    count++;
                    if (count >= 40) break;
                }
            } catch (Throwable ignored) {
            }
            String profileVersion = mContext.getMcVersion();
            if (profileVersion != null && !profileVersion.trim().isEmpty() && !loaded.contains(profileVersion)) {
                loaded.add(1, profileVersion);
            }
            final List<String> finalLoaded = loaded;
            final String previous = mSelectedVersion;
            runOnUi(() -> {
                if (!isAdded() || mVersionSpinner == null) return;
                mIgnoreVersionCallback = true;
                mVersionAdapter.setObjects(finalLoaded);
                int idx = finalLoaded.indexOf(previous);
                if (idx < 0) idx = finalLoaded.indexOf(anyVersionLabel);
                if (idx >= 0) mVersionSpinner.setSelection(idx);
                if (idx >= 0 && idx < finalLoaded.size() && finalLoaded.get(idx).equals(anyVersionLabel)
                        && (previous == null || !finalLoaded.contains(previous))) {
                    mSelectedVersion = anyVersionLabel;
                }
                mIgnoreVersionCallback = false;
            });
        });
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

    void search(String query) {
        mProgress.setVisibility(View.VISIBLE);
        mEmptyView.setVisibility(View.GONE);
        mAdapter.clear();
        final String q = query == null ? "" : query.trim();
        final String source = mSource;
        final String mcVersion = selectedVersionValue();
        final String loaderLabel = mSelectedLoader;
        final String loaderKey = (loaderLabel == null || loaderLabel.equalsIgnoreCase(getString(R.string.mods_download_filter_all)))
                ? null : loaderLabel.toLowerCase(Locale.ROOT);
        PojavApplication.sExecutorService.execute(() -> {
            List<ModHit> hits = null;
            String error = null;
            try {
                hits = searchMods(source, q, mcVersion, loaderKey, mCurseForgeKey);
            } catch (Throwable t) {
                error = t.getMessage();
            }
            final List<ModHit> result = hits;
            final String finalError = error;
            runOnUi(() -> {
                if (!isAdded()) return;
                mProgress.setVisibility(View.GONE);
                if (finalError != null) {
                    mEmptyView.setVisibility(View.VISIBLE);
                    mEmptyView.setText(getString(R.string.mods_download_error, finalError));
                    return;
                }
                if (result == null || result.isEmpty()) {
                    mEmptyView.setVisibility(View.VISIBLE);
                    mEmptyView.setText(R.string.mods_download_empty);
                    return;
                }
                mAdapter.setItems(result);
            });
        });
    }

    private String selectedVersionValue() {
        if (mSelectedVersion == null || mSelectedVersion.equals(getString(R.string.mods_download_filter_any_version)))
            return null;
        return mSelectedVersion;
    }

    void openVersionSheet(ModHit hit) {
        if (!isAdded() || getContext() == null) return;
        View content = LayoutInflater.from(requireContext()).inflate(R.layout.sheet_mod_download, null);
        TextView title = content.findViewById(R.id.sheet_mod_download_title);
        TextView body = content.findViewById(R.id.sheet_mod_download_body);
        Spinner spinner = content.findViewById(R.id.sheet_mod_download_version);
        PixelProgressView progress = content.findViewById(R.id.sheet_mod_download_progress);
        TextView progressText = content.findViewById(R.id.sheet_mod_download_progress_text);
        MineButton cancelButton = content.findViewById(R.id.sheet_mod_download_cancel);
        MineButton confirmButton = content.findViewById(R.id.sheet_mod_download_confirm);

        title.setText(hit.title);
        body.setText(hit.description == null ? "" : hit.description);
        progress.setVisibility(View.GONE);
        progressText.setVisibility(View.GONE);
        confirmButton.setEnabled(false);

        SimpleArrayAdapter<ModVersion> adapter = new SimpleArrayAdapter<>(Collections.singletonList(
                new ModVersion("…", "loading", null)));
        spinner.setAdapter(adapter);

        final AnimatedBottomSheet[] sheetRef = new AnimatedBottomSheet[1];
        cancelButton.setOnClickListener(v -> {
            if (sheetRef[0] != null) sheetRef[0].dismiss();
        });

        final String mcVersion = selectedVersionValue();
        final String loaderLabel = mSelectedLoader;
        final String loaderKey = (loaderLabel == null || loaderLabel.equalsIgnoreCase(getString(R.string.mods_download_filter_all)))
                ? null : loaderLabel.toLowerCase(Locale.ROOT);

        PojavApplication.sExecutorService.execute(() -> {
            List<ModVersion> versions = null;
            String error = null;
            try {
                versions = fetchVersions(mSource, hit.projectId, mcVersion, loaderKey, mCurseForgeKey);
            } catch (Throwable t) {
                error = t.getMessage();
            }
            final List<ModVersion> finalVersions = versions;
            final String finalError = error;
            runOnUi(() -> {
                if (finalError != null) {
                    adapter.setObjects(Collections.singletonList(new ModVersion(finalError, "error", null)));
                    progressText.setVisibility(View.VISIBLE);
                    progressText.setText(getString(R.string.mods_download_error, finalError));
                    return;
                }
                if (finalVersions == null || finalVersions.isEmpty()) {
                    adapter.setObjects(Collections.singletonList(new ModVersion(
                            getString(R.string.mods_download_no_versions), "none", null)));
                    return;
                }
                adapter.setObjects(finalVersions);
                spinner.setSelection(0);
                confirmButton.setEnabled(true);
            });
        });

        confirmButton.setOnClickListener(v -> {
            int pos = spinner.getSelectedItemPosition();
            List<ModVersion> current = new ArrayList<>();
            for (int i = 0; i < adapter.getCount(); i++) current.add(adapter.getItem(i));
            if (pos < 0 || pos >= current.size()) return;
            ModVersion chosen = current.get(pos);
            if (chosen.files == null || chosen.files.isEmpty()) return;

            ModFile file = pickFile(chosen);
            if (file == null) return;
            String filename = file.filename;
            if (filename == null || filename.trim().isEmpty()) filename = hit.title + ".jar";
            if (!filename.toLowerCase().endsWith(".jar")) filename = filename + ".jar";
            final String finalName = new File(filename).getName();
            final ModFile finalFile = file;

            File target = new File(mContext.modsDir, finalName);
            if (target.exists()) {
                new AlertDialog.Builder(requireContext())
                        .setTitle(R.string.mods_download_exists_title)
                        .setMessage(getString(R.string.mods_download_exists_body, finalName))
                        .setNegativeButton(android.R.string.cancel, null)
                        .setPositiveButton(R.string.mods_download_overwrite, (d, w) -> beginDownloadAfterDependencies(hit, finalFile, finalName, chosen, progress, progressText, confirmButton, cancelButton, sheetRef))
                        .show();
            } else {
                beginDownloadAfterDependencies(hit, finalFile, finalName, chosen, progress, progressText, confirmButton, cancelButton, sheetRef);
            }
        });

        sheetRef[0] = trackSheet(AnimatedBottomSheet.show(requireContext(), content));
    }

    private void doDownload(String url, String filename, PixelProgressView progress, TextView progressText,
                            MineButton confirmButton, MineButton cancelButton, AnimatedBottomSheet[] sheetRef) {
        confirmButton.setEnabled(false);
        cancelButton.setEnabled(false);
        progress.setVisibility(View.VISIBLE);
        progress.setIndeterminate(true);
        progressText.setVisibility(View.VISIBLE);
        progressText.setText(R.string.mods_download_downloading);

        PojavApplication.sExecutorService.execute(() -> {
            String err = null;
            try {
                downloadFile(url, filename, mContext.modsDir, (percent, message) -> runOnUi(() -> {
                    if (percent >= 0) progress.setProgress(percent);
                    else progress.setIndeterminate(true);
                    progressText.setText(percent >= 0
                            ? getString(R.string.mods_downloading_percent, percent)
                            : getString(R.string.mods_download_downloading));
                }));
            } catch (Throwable t) {
                err = t.getMessage() == null ? "Download failed" : t.getMessage();
            }
            final String finalError = err;
            runOnUi(() -> {
                if (finalError == null) {
                    if (sheetRef[0] != null) sheetRef[0].dismiss();
                    Toast.makeText(requireContext(), R.string.mods_download_done, Toast.LENGTH_SHORT).show();
                    if (getParentFragmentManager().getBackStackEntryCount() > 0)
                        getParentFragmentManager().popBackStack();
                } else {
                    confirmButton.setEnabled(true);
                    cancelButton.setEnabled(true);
                    progress.setVisibility(View.GONE);
                    progressText.setText(getString(R.string.mods_download_failed, finalError));
                }
            });
        });
    }

    private void beginDownloadAfterDependencies(ModHit hit, ModFile mainFile, String mainFileName,
                                               ModVersion chosen, PixelProgressView progress, TextView progressText,
                                               MineButton confirmButton, MineButton cancelButton,
                                               AnimatedBottomSheet[] sheetRef) {
        List<Dependency> dependencies = chosen.dependencies == null ? new ArrayList<>()
                : new ArrayList<>(chosen.dependencies);
        if (dependencies.isEmpty()) {
            doDownload(mainFile.url, mainFileName, progress, progressText, confirmButton, cancelButton, sheetRef);
            return;
        }

        confirmButton.setEnabled(false);
        cancelButton.setEnabled(false);
        progress.setVisibility(View.VISIBLE);
        progress.setIndeterminate(true);
        progressText.setVisibility(View.VISIBLE);
        progressText.setText(R.string.mods_download_versions_loading);

        final String mcVersion = selectedVersionValue();
        final String loaderLabel = mSelectedLoader;
        final String loaderKey = (loaderLabel == null || loaderLabel.equalsIgnoreCase(getString(R.string.mods_download_filter_all)))
                ? null : loaderLabel.toLowerCase(Locale.ROOT);

        PojavApplication.sExecutorService.execute(() -> {
            String lookupError = null;
            try {
                resolveDependencies(mSource, dependencies, mcVersion, loaderKey, mCurseForgeKey);
            } catch (Throwable t) {
                lookupError = t.getMessage() == null ? "Dependency lookup failed" : t.getMessage();
            }
            for (Dependency dep : dependencies) {
                if (dep.filename != null && !dep.filename.trim().isEmpty()
                        && new File(mContext.modsDir, new File(dep.filename).getName()).exists()) {
                    dep.installed = true;
                }
            }
            final String finalError = lookupError;
            final List<Dependency> finalDependencies = dependencies;
            runOnUi(() -> {
                if (sheetRef[0] != null) sheetRef[0].dismiss();
                showDependencySheet(hit, mainFileName, mainFile, finalDependencies, finalError);
            });
        });
    }

    private void resolveDependencies(String source, List<Dependency> dependencies, String mcVersion,
                                     String loaderKey, String curseforgeKey) throws Exception {
        if (dependencies.isEmpty()) return;

        if (SOURCE_MODRINTH.equals(source)) {
            JSONArray ids = new JSONArray();
            for (Dependency dep : dependencies) ids.put(dep.projectId);
            String json = get(MODRINTH_API + "/projects?ids=" + urlEncode(ids.toString()));
            JSONArray projects = new JSONArray(json);
            java.util.Map<String, String> titles = new java.util.HashMap<>();
            java.util.Map<String, String> icons = new java.util.HashMap<>();
            for (int i = 0; i < projects.length(); i++) {
                JSONObject p = projects.optJSONObject(i);
                if (p == null) continue;
                titles.put(p.optString("id"), p.optString("title"));
                icons.put(p.optString("id"), p.optString("icon_url"));
            }
            for (Dependency dep : dependencies) {
                dep.title = titles.containsKey(dep.projectId) ? titles.get(dep.projectId) : dep.projectId;
                dep.iconUrl = icons.containsKey(dep.projectId) ? icons.get(dep.projectId) : "";
            }
        } else {
            JSONArray ids = new JSONArray();
            for (Dependency dep : dependencies) {
                try {
                    ids.put(Long.parseLong(dep.projectId));
                } catch (NumberFormatException ignored) {
                }
            }
            String body = "{\"modIds\":" + ids.toString() + "}";
            String json = post(CURSEFORGE_API + "/mods", body, curseforgeKey);
            JSONObject obj = new JSONObject(json);
            JSONArray data = obj.optJSONArray("data");
            java.util.Map<String, String> titles = new java.util.HashMap<>();
            java.util.Map<String, String> icons = new java.util.HashMap<>();
            if (data != null) {
                for (int i = 0; i < data.length(); i++) {
                    JSONObject m = data.optJSONObject(i);
                    if (m == null) continue;
                    titles.put(String.valueOf(m.optLong("id")), m.optString("name"));
                    JSONObject logo = m.optJSONObject("logo");
                    icons.put(String.valueOf(m.optLong("id")), logo == null ? "" : logo.optString("thumbnailUrl"));
                }
            }
            for (Dependency dep : dependencies) {
                dep.title = titles.containsKey(dep.projectId) ? titles.get(dep.projectId) : dep.projectId;
                dep.iconUrl = icons.containsKey(dep.projectId) ? icons.get(dep.projectId) : "";
            }
        }

        for (Dependency dep : dependencies) {
            try {
                if (SOURCE_MODRINTH.equals(source)) {
                    ModFile file = null;
                    if (dep.versionId != null && !dep.versionId.trim().isEmpty()) {
                        String json = get(MODRINTH_API + "/version/" + urlEncode(dep.versionId));
                        JSONObject v = new JSONObject(json);
                        file = pickModrinthFile(v);
                    } else {
                        List<ModVersion> versions = fetchVersions(SOURCE_MODRINTH, dep.projectId, mcVersion, loaderKey, null);
                        if (versions == null || versions.isEmpty()) throw new Exception("No compatible version");
                        file = pickFile(versions.get(0));
                    }
                    if (file == null || file.url == null || file.url.trim().isEmpty())
                        throw new Exception("No download URL");
                    dep.filename = file.filename;
                    dep.url = file.url;
                    dep.size = file.size;
                } else {
                    List<ModVersion> versions = fetchVersions(SOURCE_CURSEFORGE, dep.projectId, mcVersion, loaderKey, curseforgeKey);
                    if (versions == null || versions.isEmpty()) throw new Exception("No compatible version");
                    ModFile file = pickFile(versions.get(0));
                    if (file == null || file.url == null || file.url.trim().isEmpty())
                        throw new Exception("No download URL");
                    dep.filename = file.filename;
                    dep.url = file.url;
                    dep.size = file.size;
                }
            } catch (Throwable t) {
                dep.error = t.getMessage() == null ? "Dependency lookup failed" : t.getMessage();
            }
        }
    }

    private static ModFile pickModrinthFile(JSONObject version) {
        JSONArray files = version.optJSONArray("files");
        if (files == null) return null;
        for (int i = 0; i < files.length(); i++) {
            JSONObject fo = files.optJSONObject(i);
            if (fo == null) continue;
            if (fo.optBoolean("primary")) {
                String fn = fo.optString("filename");
                if (fn.toLowerCase().endsWith(".jar")) {
                    ModFile mf = new ModFile();
                    mf.url = fo.optString("url");
                    mf.filename = fn;
                    mf.size = fo.optLong("size");
                    mf.primary = true;
                    return mf;
                }
            }
        }
        for (int i = 0; i < files.length(); i++) {
            JSONObject fo = files.optJSONObject(i);
            if (fo == null) continue;
            String fn = fo.optString("filename");
            if (fn.toLowerCase().endsWith(".jar")) {
                ModFile mf = new ModFile();
                mf.url = fo.optString("url");
                mf.filename = fn;
                mf.size = fo.optLong("size");
                mf.primary = fo.optBoolean("primary");
                return mf;
            }
        }
        return null;
    }

    private void showDependencySheet(ModHit hit, String mainFileName, ModFile mainFile,
                                     List<Dependency> dependencies, String lookupError) {
        if (!isAdded() || getContext() == null) return;
        View content = LayoutInflater.from(requireContext()).inflate(R.layout.sheet_mod_dependencies, null);
        TextView title = content.findViewById(R.id.sheet_mod_deps_title);
        TextView message = content.findViewById(R.id.sheet_mod_deps_message);
        TextView errorView = content.findViewById(R.id.sheet_mod_deps_error);
        MineButton downloadAllButton = content.findViewById(R.id.sheet_mod_deps_download_all);
        LinearLayout list = content.findViewById(R.id.sheet_mod_deps_list);
        TextView hint = content.findViewById(R.id.sheet_mod_deps_hint);
        PixelProgressView progress = content.findViewById(R.id.sheet_mod_deps_progress);
        TextView progressText = content.findViewById(R.id.sheet_mod_deps_progress_text);
        MineButton cancelButton = content.findViewById(R.id.sheet_mod_deps_cancel);
        MineButton confirmButton = content.findViewById(R.id.sheet_mod_deps_confirm);

        title.setText(hit.title);
        message.setText(R.string.mods_dependency_needs);
        if (lookupError != null && !lookupError.trim().isEmpty()) {
            errorView.setVisibility(View.VISIBLE);
            errorView.setText(getString(R.string.mods_download_error, lookupError));
        } else {
            errorView.setVisibility(View.GONE);
        }

        mDependencySheetView = content;
        mDependencySheetDeps = dependencies;
        mDependencyLookupFailed = lookupError != null && !lookupError.trim().isEmpty();

        final AnimatedBottomSheet[] sheetRef = new AnimatedBottomSheet[1];
        cancelButton.setOnClickListener(v -> {
            if (sheetRef[0] != null) sheetRef[0].dismiss();
        });

        if (dependencies.isEmpty()) {
            downloadAllButton.setVisibility(View.GONE);
        } else {
            downloadAllButton.setVisibility(View.VISIBLE);
            downloadAllButton.setOnClickListener(v -> {
                for (Dependency dep : dependencies) {
                    downloadDependency(dep);
                }
            });
        }

        int green = ContextCompat.getColor(requireContext(), R.color.mc_green_light);
        int normal = ContextCompat.getColor(requireContext(), R.color.primary_text);
        int grey = ContextCompat.getColor(requireContext(), R.color.secondary_text);

        for (Dependency dep : dependencies) {
            View row = LayoutInflater.from(requireContext()).inflate(R.layout.item_mod_dependency, list, false);
            ImageView icon = row.findViewById(R.id.item_dep_icon);
            TextView name = row.findViewById(R.id.item_dep_name);
            TextView size = row.findViewById(R.id.item_dep_size);
            PixelProgressView rowProgress = row.findViewById(R.id.item_dep_progress);
            TextView rowProgressText = row.findViewById(R.id.item_dep_progress_text);
            MineButton button = row.findViewById(R.id.item_dep_download);

            dep.rowView = row;
            dep.iconView = icon;
            dep.nameView = name;
            dep.sizeView = size;
            dep.progressView = rowProgress;
            dep.progressTextView = rowProgressText;
            dep.buttonView = button;

            name.setText(dep.title == null ? dep.projectId : dep.title);
            size.setText(formatSize(dep.size));
            icon.setTag(dep.iconUrl);
            IconLoader.load(dep.iconUrl, icon);

            button.setOnClickListener(v -> downloadDependency(dep));
            list.addView(row);
        }

        for (Dependency dep : dependencies) {
            updateDependencyRow(dep, green, normal, grey);
        }

        updateDependencyMainState();

        confirmButton.setOnClickListener(v -> {
            File target = new File(mContext.modsDir, new File(mainFileName).getName());
            if (target.exists()) {
                new AlertDialog.Builder(requireContext())
                        .setTitle(R.string.mods_download_exists_title)
                        .setMessage(getString(R.string.mods_download_exists_body, new File(mainFileName).getName()))
                        .setNegativeButton(android.R.string.cancel, null)
                        .setPositiveButton(R.string.mods_download_overwrite, (d, w) ->
                                doDownload(mainFile.url, mainFileName, progress, progressText, confirmButton, cancelButton, sheetRef))
                        .show();
            } else {
                doDownload(mainFile.url, mainFileName, progress, progressText, confirmButton, cancelButton, sheetRef);
            }
        });

        progress.setVisibility(View.GONE);
        progressText.setVisibility(View.GONE);
        sheetRef[0] = trackSheet(AnimatedBottomSheet.show(requireContext(), content));
    }

    private void updateDependencyMainState() {
        if (mDependencySheetView == null) return;
        MineButton confirmButton = mDependencySheetView.findViewById(R.id.sheet_mod_deps_confirm);
        TextView hint = mDependencySheetView.findViewById(R.id.sheet_mod_deps_hint);
        if (confirmButton == null) return;
        int normal = ContextCompat.getColor(requireContext(), R.color.primary_text);
        int grey = ContextCompat.getColor(requireContext(), R.color.secondary_text);
        List<Dependency> deps = mDependencySheetDeps == null ? new ArrayList<>() : mDependencySheetDeps;
        boolean allInstalled = mDependencyLookupFailed || deps.isEmpty();
        if (!allInstalled) {
            allInstalled = true;
            for (Dependency d : deps) {
                if (!d.installed) {
                    allInstalled = false;
                    break;
                }
            }
        }
        confirmButton.setEnabled(allInstalled);
        confirmButton.setTextColor(allInstalled ? normal : grey);
        if (hint != null) hint.setVisibility(allInstalled ? View.GONE : View.VISIBLE);
    }

    private void downloadDependency(Dependency dep) {
        if (dep == null || dep.installed || dep.downloading || dep.url == null) return;
        dep.downloading = true;
        int green = ContextCompat.getColor(requireContext(), R.color.mc_green_light);
        int normal = ContextCompat.getColor(requireContext(), R.color.primary_text);
        int grey = ContextCompat.getColor(requireContext(), R.color.secondary_text);
        updateDependencyRow(dep, green, normal, grey);
        if (dep.progressView != null) {
            dep.progressView.setVisibility(View.VISIBLE);
            dep.progressView.setIndeterminate(true);
        }
        if (dep.progressTextView != null) {
            dep.progressTextView.setVisibility(View.VISIBLE);
            dep.progressTextView.setText(R.string.mods_download_downloading);
        }
        if (dep.buttonView != null) dep.buttonView.setEnabled(false);

        PojavApplication.sExecutorService.execute(() -> {
            String err = null;
            try {
                downloadFile(dep.url, dep.filename, mContext.modsDir, (percent, message) -> runOnUi(() -> {
                    if (dep.progressView == null) return;
                    if (percent >= 0) dep.progressView.setProgress(percent);
                    else dep.progressView.setIndeterminate(true);
                    if (dep.progressTextView != null) {
                        dep.progressTextView.setText(percent >= 0
                                ? getString(R.string.mods_downloading_percent, percent)
                                : getString(R.string.mods_download_downloading));
                    }
                }));
            } catch (Throwable t) {
                err = t.getMessage() == null ? "Download failed" : t.getMessage();
            }
            final String finalError = err;
            runOnUi(() -> {
                dep.downloading = false;
                if (finalError == null) {
                    dep.installed = true;
                    if (dep.progressView != null) dep.progressView.setVisibility(View.GONE);
                    if (dep.progressTextView != null) dep.progressTextView.setVisibility(View.GONE);
                } else {
                    if (dep.progressView != null) dep.progressView.setVisibility(View.GONE);
                    if (dep.progressTextView != null) {
                        dep.progressTextView.setVisibility(View.VISIBLE);
                        dep.progressTextView.setText(getString(R.string.mods_download_failed, finalError));
                    }
                }
                updateDependencyRow(dep, green, normal, grey);
                updateDependencyMainState();
            });
        });
    }

    private void updateDependencyRow(Dependency dep, int green, int normal, int grey) {
        if (dep.buttonView == null) return;
        if (dep.installed) {
            dep.buttonView.setText(R.string.mods_dependency_installed);
            dep.buttonView.setEnabled(false);
            dep.buttonView.setTextColor(green);
            dep.buttonView.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_check_accent, 0);
        } else if (dep.downloading) {
            dep.buttonView.setText(R.string.mods_download_downloading);
            dep.buttonView.setEnabled(false);
            dep.buttonView.setTextColor(grey);
            dep.buttonView.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
        } else if (dep.url == null) {
            dep.buttonView.setText(R.string.mods_download_failed);
            dep.buttonView.setEnabled(false);
            dep.buttonView.setTextColor(grey);
            dep.buttonView.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
        } else {
            dep.buttonView.setText(R.string.mods_dependency_download);
            dep.buttonView.setEnabled(true);
            dep.buttonView.setTextColor(normal);
            dep.buttonView.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
        }
    }

    private String formatSize(long size) {
        if (size <= 0) return "";
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return String.format(Locale.US, "%.1f KB", size / 1024.0);
        return String.format(Locale.US, "%.1f MB", size / (1024.0 * 1024.0));
    }

    private static String post(String url, String body, String apiKey) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setRequestMethod("POST");
        c.setConnectTimeout(20000);
        c.setReadTimeout(20000);
        c.setDoOutput(true);
        c.setRequestProperty("User-Agent", userAgent());
        c.setRequestProperty("Accept", "application/json");
        c.setRequestProperty("Content-Type", "application/json");
        if (apiKey != null && !apiKey.isEmpty()) c.setRequestProperty("x-api-key", apiKey);
        try (java.io.OutputStream os = c.getOutputStream()) {
            os.write(body.getBytes("UTF-8"));
        }
        int code = c.getResponseCode();
        InputStream s = (code >= 200 && code < 300) ? c.getInputStream() : c.getErrorStream();
        StringBuilder sb = new StringBuilder();
        byte[] buf = new byte[8192];
        int r;
        if (s != null) while ((r = s.read(buf)) != -1) sb.append(new String(buf, 0, r, "UTF-8"));
        c.disconnect();
        if (code < 200 || code >= 300) throw new Exception("HTTP " + code);
        return sb.toString();
    }


    // ---------------------------------------------------------------- network helpers

    private static String userAgent() {
        return "Amethyst-Android/" + Tools.APP_NAME;
    }

    private static HttpURLConnection openConnection(String url) throws Exception {
        return openConnection(url, null);
    }

    private static HttpURLConnection openConnection(String url, String apiKey) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setRequestMethod("GET");
        c.setConnectTimeout(20000);
        c.setReadTimeout(20000);
        c.setRequestProperty("User-Agent", userAgent());
        c.setRequestProperty("Accept", "application/json");
        if (apiKey != null && !apiKey.isEmpty()) c.setRequestProperty("x-api-key", apiKey);
        return c;
    }

    private static String get(String url) throws Exception {
        return get(url, null);
    }

    private static String get(String url, String apiKey) throws Exception {
        HttpURLConnection c = openConnection(url, apiKey);
        int code = c.getResponseCode();
        InputStream s = (code >= 200 && code < 300) ? c.getInputStream() : c.getErrorStream();
        StringBuilder sb = new StringBuilder();
        byte[] buf = new byte[8192];
        int r;
        if (s != null) while ((r = s.read(buf)) != -1) sb.append(new String(buf, 0, r, "UTF-8"));
        c.disconnect();
        if (code < 200 || code >= 300) throw new Exception("HTTP " + code);
        return sb.toString();
    }

    private static String urlEncode(String v) {
        try {
            return URLEncoder.encode(v, "UTF-8");
        } catch (Exception e) {
            return v;
        }
    }

    static List<ModHit> searchMods(String source, String query, String mcVersion, String loader, String curseforgeKey) throws Exception {
        if (SOURCE_CURSEFORGE.equals(source)) {
            StringBuilder url = new StringBuilder(CURSEFORGE_API + "/mods/search?gameId=432&classId=6&pageSize=20&sortField=2&sortOrder=desc");
            if (query != null && !query.trim().isEmpty())
                url.append("&searchFilter=").append(urlEncode(query.trim()));
            if (mcVersion != null && !mcVersion.trim().isEmpty())
                url.append("&gameVersion=").append(urlEncode(mcVersion.trim()));
            if (loader != null && !loader.trim().isEmpty()) {
                int id = curseLoaderId(loader);
                if (id > 0) url.append("&modLoaderType=").append(id);
            }
            String json = get(url.toString(), curseforgeKey);
            JSONObject obj = new JSONObject(json);
            JSONArray data = obj.optJSONArray("data");
            List<ModHit> result = new ArrayList<>();
            if (data != null) {
                for (int i = 0; i < data.length(); i++) {
                    JSONObject h = data.optJSONObject(i);
                    if (h == null) continue;
                    ModHit m = new ModHit();
                    m.projectId = String.valueOf(h.optLong("id"));
                    m.title = h.optString("name");
                    m.description = h.optString("summary");
                    JSONObject logo = h.optJSONObject("logo");
                    m.iconUrl = logo == null ? "" : logo.optString("thumbnailUrl");
                    JSONArray authors = h.optJSONArray("authors");
                    if (authors != null && authors.length() > 0) {
                        JSONObject a = authors.optJSONObject(0);
                        if (a != null) m.author = a.optString("name");
                    }
                    m.downloads = h.optLong("downloadCount");
                    result.add(m);
                }
            }
            return result;
        }

        StringBuilder url = new StringBuilder(MODRINTH_API + "/search?limit=20&index=relevance");
        if (query != null && !query.trim().isEmpty()) url.append("&query=").append(urlEncode(query.trim()));
        JSONArray facets = new JSONArray();
        facets.put(new JSONArray().put("project_type:mod"));
        if (mcVersion != null && !mcVersion.trim().isEmpty())
            facets.put(new JSONArray().put("versions:" + mcVersion.trim()));
        if (loader != null && !loader.trim().isEmpty())
            facets.put(new JSONArray().put("categories:" + loader.trim().toLowerCase(Locale.ROOT)));
        url.append("&facets=").append(urlEncode(facets.toString()));
        String json = get(url.toString());
        JSONObject obj = new JSONObject(json);
        JSONArray hits = obj.optJSONArray("hits");
        List<ModHit> result = new ArrayList<>();
        if (hits != null) {
            for (int i = 0; i < hits.length(); i++) {
                JSONObject h = hits.optJSONObject(i);
                if (h == null) continue;
                ModHit m = new ModHit();
                m.projectId = h.optString("project_id");
                m.title = h.optString("title");
                m.description = h.optString("description");
                m.iconUrl = h.optString("icon_url");
                m.author = h.optString("author");
                m.downloads = h.optLong("downloads");
                result.add(m);
            }
        }
        return result;
    }

    static List<ModVersion> fetchVersions(String source, String projectId, String mcVersion, String loader, String curseforgeKey) throws Exception {
        if (SOURCE_CURSEFORGE.equals(source)) {
            StringBuilder url = new StringBuilder(CURSEFORGE_API + "/mods/" + urlEncode(projectId) + "/files?pageSize=50");
            if (mcVersion != null && !mcVersion.trim().isEmpty())
                url.append("&gameVersion=").append(urlEncode(mcVersion.trim()));
            if (loader != null && !loader.trim().isEmpty()) {
                int id = curseLoaderId(loader);
                if (id > 0) url.append("&modLoaderType=").append(id);
            }
            String json = get(url.toString(), curseforgeKey);
            JSONObject obj = new JSONObject(json);
            JSONArray data = obj.optJSONArray("data");
            List<ModVersion> result = new ArrayList<>();
            if (data != null) {
                for (int i = 0; i < data.length(); i++) {
                    JSONObject f = data.optJSONObject(i);
                    if (f == null) continue;
                    String fileName = f.optString("fileName");
                    if (fileName == null || !fileName.toLowerCase().endsWith(".jar")) continue;
                    int releaseType = f.optInt("releaseType", 1);
                    String typeLabel = releaseType == 2 ? "beta" : releaseType == 3 ? "alpha" : "release";
                    String fileId = f.has("id") ? String.valueOf(f.optLong("id")) : f.optString("id");
                    String downloadUrl = f.optString("downloadUrl");
                    if (downloadUrl == null || downloadUrl.trim().isEmpty() || "null".equalsIgnoreCase(downloadUrl.trim())) {
                        downloadUrl = resolveCurseforgeDownloadUrl(projectId, fileId, fileName, curseforgeKey);
                    }
                    if (downloadUrl == null || downloadUrl.trim().isEmpty()) continue;
                    ModFile mf = new ModFile();
                    mf.url = downloadUrl;
                    mf.filename = fileName;
                    long size = f.optLong("fileLength", 0);
                    if (size <= 0) size = f.optLong("fileSize", 0);
                    mf.size = size;
                    mf.primary = false;
                    String displayName = f.optString("displayName");
                    if (displayName == null || displayName.trim().isEmpty()) displayName = fileName;
                    ModVersion mv = new ModVersion(displayName, typeLabel, Collections.singletonList(mf));
                    mv.dependencies = new ArrayList<>();
                    JSONArray cfDeps = f.optJSONArray("dependencies");
                    if (cfDeps != null) {
                        for (int d = 0; d < cfDeps.length(); d++) {
                            JSONObject depObj = cfDeps.optJSONObject(d);
                            if (depObj == null) continue;
                            if (depObj.optInt("relationType", -1) != 3) continue;
                            long modId = depObj.optLong("modId", -1);
                            if (modId <= 0) continue;
                            Dependency dep = new Dependency();
                            dep.projectId = String.valueOf(modId);
                            dep.versionId = null;
                            mv.dependencies.add(dep);
                        }
                    }
                    result.add(mv);
                }
            }
            Collections.sort(result, (a, b) -> typeRank(a.versionType) - typeRank(b.versionType));
            return result;
        }

        String json = get(MODRINTH_API + "/project/" + urlEncode(projectId) + "/version");
        JSONArray arr = new JSONArray(json);
        List<ModVersion> result = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject v = arr.optJSONObject(i);
            if (v == null) continue;
            if (!matchesGame(v, mcVersion)) continue;
            if (!matchesLoader(v, loader)) continue;
            ModVersion mv = new ModVersion();
            String name = v.optString("name");
            mv.versionNumber = (name != null && !name.isEmpty()) ? name : v.optString("version_number");
            mv.versionType = v.optString("version_type");
            mv.files = new ArrayList<>();
            mv.dependencies = new ArrayList<>();
            JSONArray files = v.optJSONArray("files");
            if (files != null) {
                for (int f = 0; f < files.length(); f++) {
                    JSONObject fo = files.optJSONObject(f);
                    if (fo == null) continue;
                    ModFile mf = new ModFile();
                    mf.url = fo.optString("url");
                    mf.filename = fo.optString("filename");
                    mf.size = fo.optLong("size");
                    mf.primary = fo.optBoolean("primary");
                    mv.files.add(mf);
                }
            }
            JSONArray mrDeps = v.optJSONArray("dependencies");
            if (mrDeps != null) {
                for (int d = 0; d < mrDeps.length(); d++) {
                    JSONObject depObj = mrDeps.optJSONObject(d);
                    if (depObj == null) continue;
                    if (!"required".equals(depObj.optString("dependency_type"))) continue;
                    String depProjectId = depObj.optString("project_id");
                    if (depProjectId == null || depProjectId.trim().isEmpty()) continue;
                    Dependency dep = new Dependency();
                    dep.projectId = depProjectId;
                    String versionId = depObj.optString("version_id");
                    if (versionId == null || versionId.trim().isEmpty() || "null".equalsIgnoreCase(versionId.trim())) {
                        dep.versionId = null;
                    } else {
                        dep.versionId = versionId;
                    }
                    mv.dependencies.add(dep);
                }
            }
            result.add(mv);
        }
        Collections.sort(result, (a, b) -> typeRank(a.versionType) - typeRank(b.versionType));
        return result;
    }

    private static String resolveCurseforgeDownloadUrl(String projectId, String fileId, String fileName, String apiKey) {
        try {
            String json = get(CURSEFORGE_API + "/mods/" + urlEncode(projectId) + "/files/" + urlEncode(fileId) + "/download-url", apiKey);
            JSONObject obj = new JSONObject(json);
            String data = obj.optString("data");
            if (data != null && !data.trim().isEmpty() && !"null".equalsIgnoreCase(data.trim())) return data.trim();
        } catch (Throwable ignored) {
        }
        try {
            long id = Long.parseLong(fileId);
            return String.format(Locale.US, "https://edge.forgecdn.net/files/%d/%d/%s",
                    id / 1000, id % 1000, urlEncode(fileName));
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int curseLoaderId(String loader) {
        if (loader == null) return -1;
        String l = loader.trim().toLowerCase(Locale.ROOT);
        if ("forge".equals(l)) return 1;
        if ("fabric".equals(l)) return 4;
        if ("quilt".equals(l)) return 5;
        if ("neoforge".equals(l)) return 6;
        return -1;
    }

    private static int typeRank(String t) {
        if (t == null) return 3;
        String l = t.toLowerCase(Locale.ROOT);
        if (l.equals("release")) return 0;
        if (l.equals("beta")) return 1;
        if (l.equals("alpha")) return 2;
        return 3;
    }

    private static boolean matchesGame(JSONObject v, String mcVersion) {
        if (mcVersion == null || mcVersion.trim().isEmpty()) return true;
        JSONArray g = v.optJSONArray("game_versions");
        if (g == null) return false;
        for (int i = 0; i < g.length(); i++) {
            if (mcVersion.equals(g.optString(i))) return true;
        }
        return false;
    }

    private static boolean matchesLoader(JSONObject v, String loader) {
        if (loader == null || loader.trim().isEmpty()) return true;
        JSONArray l = v.optJSONArray("loaders");
        if (l == null) return false;
        for (int i = 0; i < l.length(); i++) {
            if (loader.equalsIgnoreCase(l.optString(i))) return true;
        }
        return false;
    }

    private static ModFile pickFile(ModVersion v) {
        if (v.files == null || v.files.isEmpty()) return null;
        for (ModFile f : v.files) {
            if (f.primary) {
                if (f.filename != null && f.filename.toLowerCase().endsWith(".jar")) return f;
            }
        }
        for (ModFile f : v.files) {
            if (f.filename != null && f.filename.toLowerCase().endsWith(".jar")) return f;
        }
        return v.files.get(0);
    }

    static void downloadFile(String url, String filename, File modsDir, ProgressListener listener) throws Exception {
        if (modsDir == null) throw new Exception("Mods folder not available");
        if (!modsDir.exists() && !modsDir.mkdirs()) throw new Exception("Cannot create mods folder");
        String safeName = new File(filename).getName();
        if (safeName.trim().isEmpty()) safeName = "mod.jar";
        if (!safeName.toLowerCase().endsWith(".jar")) safeName = safeName + ".jar";
        File target = new File(modsDir, safeName);
        if (target.exists()) target.delete();
        File temp = new File(modsDir, ".download_" + System.nanoTime() + ".tmp");
        try {
            HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
            c.setRequestMethod("GET");
            c.setConnectTimeout(20000);
            c.setReadTimeout(60000);
            c.setRequestProperty("User-Agent", userAgent());
            int code = c.getResponseCode();
            if (code < 200 || code >= 300) throw new Exception("HTTP " + code);
            long total = c.getContentLengthLong();
            InputStream in = c.getInputStream();
            FileOutputStream out = new FileOutputStream(temp);
            byte[] buf = new byte[32768];
            long done = 0;
            int r;
            while ((r = in.read(buf)) != -1) {
                out.write(buf, 0, r);
                done += r;
                if (listener != null) {
                    int pct = total > 0 ? (int) Math.min(99, (done * 100L) / total) : -1;
                    listener.onProgress(pct, "Downloading");
                }
            }
            out.close();
            in.close();
            c.disconnect();
            if (!temp.renameTo(target)) {
                java.io.FileInputStream fi = new java.io.FileInputStream(temp);
                FileOutputStream fo = new FileOutputStream(target);
                byte[] cb = new byte[32768];
                int cp;
                while ((cp = fi.read(cb)) != -1) fo.write(cb, 0, cp);
                fi.close();
                fo.close();
                temp.delete();
            }
            if (listener != null) listener.onProgress(100, "Done");
        } catch (Exception e) {
            temp.delete();
            throw e;
        }
    }

    interface ProgressListener {
        void onProgress(int percent, String message);
    }

    // ---------------------------------------------------------------- data classes

    static class ModHit {
        String projectId;
        String title;
        String description;
        String iconUrl;
        String author;
        long downloads;
    }

    static class ModFile {
        String url;
        String filename;
        long size;
        boolean primary;
    }

    static class ModVersion {
        String versionNumber;
        String versionType;
        List<ModFile> files;
        List<Dependency> dependencies;

        ModVersion() {
        }

        ModVersion(String number, String type, List<ModFile> files) {
            this.versionNumber = number;
            this.versionType = type;
            this.files = files;
        }

        @Override
        public String toString() {
            String type = versionType == null ? "" : versionType;
            if (type.isEmpty()) return versionNumber == null ? "" : versionNumber;
            return (versionNumber == null ? "" : versionNumber) + "  (" + type + ")";
        }
    }

    // ---------------------------------------------------------------- dependency data

    static class Dependency {
        String projectId;
        String versionId;
        String title;
        String iconUrl;
        String filename;
        String url;
        long size;
        boolean installed;
        boolean downloading;
        String error;

        View rowView;
        ImageView iconView;
        TextView nameView;
        TextView sizeView;
        PixelProgressView progressView;
        TextView progressTextView;
        MineButton buttonView;
    }

    // ---------------------------------------------------------------- adapter

    /**
     * Small URL-keyed icon loader: keeps decoded icons in an in-memory LRU cache,
     * downsamples them to display size and merges duplicate in-flight requests.
     */
    static final class IconLoader {
        private static final int MAX_ICON_PIXELS = 256;
        private static final LruCache<String, Bitmap> sCache = new LruCache<String, Bitmap>(8 * 1024 * 1024) {
            @Override
            protected int sizeOf(String key, Bitmap value) {
                return value.getByteCount();
            }
        };
        private static final HashMap<String, List<WeakReference<ImageView>>> sPending = new HashMap<>();

        private IconLoader() {}

        static void load(final String url, final ImageView view) {
            if (view == null) return;
            if (url == null || url.isEmpty()) {
                view.setImageResource(R.drawable.ic_menu_mods);
                return;
            }
            Bitmap cached = sCache.get(url);
            if (cached != null) {
                view.setImageBitmap(cached);
                return;
            }
            view.setImageResource(R.drawable.ic_menu_mods);
            synchronized (sPending) {
                List<WeakReference<ImageView>> waiters = sPending.get(url);
                if (waiters != null) {
                    waiters.add(new WeakReference<>(view));
                    return;
                }
                waiters = new ArrayList<>();
                waiters.add(new WeakReference<>(view));
                sPending.put(url, waiters);
            }
            PojavApplication.sExecutorService.execute(() -> {
                Bitmap bmp = null;
                try {
                    bmp = decode(url);
                } catch (Throwable ignored) {
                }
                final Bitmap result = bmp;
                if (result != null) sCache.put(url, result);
                Tools.runOnUiThread(() -> {
                    List<WeakReference<ImageView>> waiters;
                    synchronized (sPending) {
                        waiters = sPending.remove(url);
                    }
                    if (waiters == null) return;
                    for (WeakReference<ImageView> ref : waiters) {
                        ImageView v = ref.get();
                        if (v != null && url.equals(v.getTag())) v.setImageBitmap(result);
                    }
                });
            });
        }

        private static Bitmap decode(String url) throws Exception {
            HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
            try {
                c.setConnectTimeout(15000);
                c.setReadTimeout(15000);
                byte[] data;
                try (InputStream in = c.getInputStream()) {
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    byte[] buffer = new byte[8192];
                    int read;
                    while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
                    data = out.toByteArray();
                }
                BitmapFactory.Options bounds = new BitmapFactory.Options();
                bounds.inJustDecodeBounds = true;
                BitmapFactory.decodeByteArray(data, 0, data.length, bounds);
                int sampleSize = 1;
                while (bounds.outWidth / (sampleSize * 2) >= MAX_ICON_PIXELS
                        || bounds.outHeight / (sampleSize * 2) >= MAX_ICON_PIXELS) {
                    sampleSize *= 2;
                }
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inSampleSize = sampleSize;
                return BitmapFactory.decodeByteArray(data, 0, data.length, options);
            } finally {
                c.disconnect();
            }
        }
    }

    static class ModDownloadAdapter extends RecyclerView.Adapter<ModDownloadAdapter.VH> {
        interface ClickListener {
            void onClick(ModHit hit);
        }

        private final Context context;
        private final ClickListener listener;
        private final List<ModHit> items = new ArrayList<>();

        ModDownloadAdapter(Context context, ClickListener listener) {
            this.context = context;
            this.listener = listener;
        }

        void setItems(List<ModHit> list) {
            items.clear();
            if (list != null) items.addAll(list);
            notifyDataSetChanged();
        }

        void clear() {
            items.clear();
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull android.view.ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_mod_download, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            ModHit hit = items.get(position);
            holder.title.setText(hit.title == null ? "" : hit.title);
            holder.author.setText(hit.author == null ? "" : hit.author);
            holder.description.setText(hit.description == null ? "" : hit.description);
            holder.downloads.setText(context.getString(R.string.mods_download_downloads, hit.downloads));
            holder.icon.setTag(hit.iconUrl);
            IconLoader.load(hit.iconUrl, holder.icon);
            holder.itemView.setOnClickListener(v -> listener.onClick(hit));
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            ImageView icon;
            TextView title, author, description, downloads;

            VH(View v) {
                super(v);
                icon = v.findViewById(R.id.item_mod_icon);
                title = v.findViewById(R.id.item_mod_title);
                author = v.findViewById(R.id.item_mod_author);
                description = v.findViewById(R.id.item_mod_description);
                downloads = v.findViewById(R.id.item_mod_downloads);
            }
        }
    }

    static class IOExceptionWrapper {
        String error;
    }
}