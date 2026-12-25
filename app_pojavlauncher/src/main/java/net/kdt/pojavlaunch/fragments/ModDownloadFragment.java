package net.kdt.pojavlaunch.fragments;

import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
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

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class ModDownloadFragment extends Fragment implements ModDownloadAdapter.ClickListener {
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

        mAdapter = new ModDownloadAdapter(requireContext(), this);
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

        mLoaderAdapter = new SimpleArrayAdapter<>(new ArrayList<>(loaderItems));
        mLoaderSpinner.setAdapter(mLoaderAdapter);
        setSpinnerSelection(mLoaderSpinner, mSelectedLoader);

        List<String> initialVersions = new ArrayList<>();
        initialVersions.add(anyVersionLabel);
        if (!mSelectedVersion.equals(anyVersionLabel) && !initialVersions.contains(mSelectedVersion))
            initialVersions.add(mSelectedVersion);
        mVersionAdapter = new SimpleArrayAdapter<>(initialVersions);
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
                        .setPositiveButton(R.string.mods_download_overwrite, (d, w) -> doDownload(finalFile.url, finalName, progress, progressText, confirmButton, cancelButton, sheetRef))
                        .show();
            } else {
                doDownload(finalFile.url, finalName, progress, progressText, confirmButton, cancelButton, sheetRef);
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

    @Override
    public void onClick(ModHit hit) {
        openVersionSheet(hit);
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

    // ---------------------------------------------------------------- adapter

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
            holder.icon.setImageResource(R.drawable.ic_menu_mods);
            if (hit.iconUrl != null && !hit.iconUrl.isEmpty()) {
                final String url = hit.iconUrl;
                PojavApplication.sExecutorService.execute(() -> {
                    try {
                        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
                        c.setConnectTimeout(15000);
                        c.setReadTimeout(15000);
                        InputStream in = c.getInputStream();
                        Bitmap bmp = BitmapFactory.decodeStream(in);
                        in.close();
                        c.disconnect();
                        if (bmp != null) {
                            Tools.runOnUiThread(() -> {
                                if (url.equals(holder.icon.getTag())) holder.icon.setImageBitmap(bmp);
                            });
                        }
                    } catch (Throwable ignored) {
                    }
                });
            }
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