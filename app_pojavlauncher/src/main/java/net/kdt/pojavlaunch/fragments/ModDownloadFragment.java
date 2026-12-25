package net.kdt.pojavlaunch.fragments;

import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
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
import java.util.Collections;
import java.util.List;

public class ModDownloadFragment extends Fragment {
    public static final String TAG = "ModDownloadFragment";

    private static final String MODRINTH_API = "https://api.modrinth.com/v2";

    private ModpackContext mContext;
    private RecyclerView mRecyclerView;
    private ModDownloadAdapter mAdapter;
    private EditText mSearchEdit;
    private View mProgress;
    private TextView mEmptyView;
    private TextView mProfileNameView;
    private final List<AnimatedBottomSheet> mSheets = new ArrayList<>();

    public ModDownloadFragment() {
        super(R.layout.fragment_mod_download);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mContext = ModpackContext.fromCurrentProfile();

        mProfileNameView = view.findViewById(R.id.mod_download_profile_name);
        mRecyclerView = view.findViewById(R.id.mod_download_list);
        mSearchEdit = view.findViewById(R.id.mod_download_search);
        mProgress = view.findViewById(R.id.mod_download_progress);
        mEmptyView = view.findViewById(R.id.mod_download_empty);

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

        mSearchEdit.setOnEditorActionListener((v, actionId, event) -> {
            search(mSearchEdit.getText().toString());
            mSearchEdit.clearFocus();
            return true;
        });

        AnimUtils.fadeSlideIn(view.findViewById(R.id.mod_download_topbar), 0);
        search("");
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
        PojavApplication.sExecutorService.execute(() -> {
            List<ModHit> hits = null;
            String error = null;
            try {
                hits = searchMods(q, mContext.getMcVersion(), mContext.getLoaderType());
            } catch (Throwable t) {
                error = t.getMessage();
            }
            final List<ModHit> result = hits;
            final String finalError = error;
            runOnUi(() -> {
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

        // load versions
        PojavApplication.sExecutorService.execute(() -> {
            List<ModVersion> versions = null;
            String error = null;
            try {
                versions = fetchVersions(hit.projectId, mContext.getMcVersion(), mContext.getLoaderType());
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

            // pick file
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
            IOExceptionWrapper err = new IOExceptionWrapper();
            try {
                downloadFile(url, filename, mContext.modsDir, (percent, message) -> runOnUi(() -> {
                    if (percent >= 0) progress.setProgress(percent);
                    else progress.setIndeterminate(true);
                    progressText.setText(percent >= 0
                            ? getString(R.string.mods_downloading_percent, percent)
                            : getString(R.string.mods_download_downloading));
                }));
            } catch (Throwable t) {
                err.error = t.getMessage() == null ? "Download failed" : t.getMessage();
            }
            final String finalError = err.error;
            runOnUi(() -> {
                if (finalError == null) {
                    if (sheetRef[0] != null) sheetRef[0].dismiss();
                    Toast.makeText(requireContext(), R.string.mods_download_done, Toast.LENGTH_SHORT).show();
                    // return to mod list so it refreshes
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

    // ---------------------------------------------------------------- network helpers

    private static String userAgent() {
        return "Amethyst-Android/" + Tools.APP_NAME;
    }

    private static HttpURLConnection openConnection(String url) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setRequestMethod("GET");
        c.setConnectTimeout(20000);
        c.setReadTimeout(20000);
        c.setRequestProperty("User-Agent", userAgent());
        c.setRequestProperty("Accept", "application/json");
        return c;
    }

    private static String get(String url) throws Exception {
        HttpURLConnection c = openConnection(url);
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
        try { return URLEncoder.encode(v, "UTF-8"); } catch (Exception e) { return v; }
    }

    static List<ModHit> searchMods(String query, String mcVersion, String loader) throws Exception {
        StringBuilder url = new StringBuilder(MODRINTH_API + "/search?limit=20&index=relevance");
        if (!query.isEmpty()) url.append("&query=").append(urlEncode(query));
        JSONArray facets = new JSONArray();
        facets.put(new JSONArray().put("project_type:mod"));
        if (mcVersion != null && !mcVersion.isEmpty())
            facets.put(new JSONArray().put("versions:" + mcVersion));
        if (loader != null && !loader.isEmpty())
            facets.put(new JSONArray().put("categories:" + loader));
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

    static List<ModVersion> fetchVersions(String projectId, String mcVersion, String loader) throws Exception {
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
        // prefer release first, stable sort
        Collections.sort(result, (a, b) -> typeRank(a.versionType) - typeRank(b.versionType));
        return result;
    }

    private static int typeRank(String t) {
        if (t == null) return 3;
        String l = t.toLowerCase();
        if (l.equals("release")) return 0;
        if (l.equals("beta")) return 1;
        if (l.equals("alpha")) return 2;
        return 3;
    }

    private static boolean matchesGame(JSONObject v, String mcVersion) {
        if (mcVersion == null || mcVersion.isEmpty()) return true;
        JSONArray g = v.optJSONArray("game_versions");
        if (g == null) return false;
        for (int i = 0; i < g.length(); i++) {
            if (mcVersion.equals(g.optString(i))) return true;
        }
        return false;
    }

    private static boolean matchesLoader(JSONObject v, String loader) {
        if (loader == null || loader.isEmpty()) return true;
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
            long total = (long) c.getContentLength();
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
            // rename
            if (!temp.renameTo(target)) {
                // fallback copy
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

        ModVersion() {}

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
        interface ClickListener { void onClick(ModHit hit); }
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
            // icon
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
                    } catch (Throwable ignored) {}
                });
            }
            holder.itemView.setOnClickListener(v -> listener.onClick(hit));
        }

        @Override
        public int getItemCount() { return items.size(); }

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

    static class IOExceptionWrapper { String error; }
}
