package net.kdt.pojavlaunch.modmanager;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import net.kdt.pojavlaunch.PojavApplication;
import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.modloaders.modpacks.api.CommonApi;
import net.kdt.pojavlaunch.modloaders.modpacks.models.ModDetail;
import net.kdt.pojavlaunch.modloaders.modpacks.models.ModItem;
import net.kdt.pojavlaunch.value.launcherprofiles.LauncherProfiles;
import net.kdt.pojavlaunch.value.launcherprofiles.MinecraftProfile;

import java.io.File;
import java.io.IOException;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Per-profile mod manager: list, search, enable/disable, change filters, Modrinth updates and modpack update check. */
public class ModManagerFragment extends Fragment {
    public static final String TAG = "ModManagerFragment";
    public static final String ARG_PROFILE = "profileKey";

    private static final int BG = 0xF0202024, PANEL = 0xFF2E2E34, CHIP = 0xFF3A3A42, CHIP_ON = 0xFF3E7C3E;
    private static final int TEXT = 0xFFFFFFFF, DIM = 0xFFB4B4BC, ORANGE = 0xFFFFB74D, GREEN = 0xFF81C784, BLUE = 0xFF64B5F6, RED = 0xFFE57373;
    private static final long RECENT_MS = 7L * 24 * 60 * 60 * 1000;
    private static final String[][] FILTERS = {{"all", "All"}, {"enabled", "Enabled"}, {"disabled", "Disabled"}, {"added", "Added"},
            {"edited", "Edited"}, {"recent", "Recent"}, {"updates", "Updates"}};

    private File mGameDir;
    private String mProfileName = "";
    private String mVersionId = "";
    private final List<ModEntry> mAll = new ArrayList<>();
    private final List<ModEntry> mShown = new ArrayList<>();
    private ModAdapter mAdapter;
    private TextView mStatus, mBanner;
    private Button mBtnPackInstall, mBtnPackPage, mBtnSort;
    private final List<Button> mChips = new ArrayList<>();
    private String mFilter = "all";
    private String mQuery = "";
    private boolean mSortNewest;
    private volatile boolean mBusy;
    private ModpackUpdates.Info mPackInfo;
    private ModpackSource mPackSource;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Bundle args = getArguments();
        String key = args == null ? "" : args.getString(ARG_PROFILE, "");
        MinecraftProfile profile = LauncherProfiles.mainProfileJson.profiles.get(key);
        if (profile != null) {
            mGameDir = Tools.getGameDirPath(profile);
            mProfileName = profile.name != null && !profile.name.isEmpty() ? profile.name : key;
            mVersionId = profile.lastVersionId == null ? "" : profile.lastVersionId;
        } else {
            mGameDir = new File(Tools.DIR_GAME_NEW);
            mProfileName = "Default";
        }
        return buildUi(requireContext());
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        loadMods();
        checkModpack();
    }

    // ------------------------------------------------------------------ UI

    private int dp(int v) { return Math.round(v * requireContext().getResources().getDisplayMetrics().density); }

    private Button button(Context c, String text, View.OnClickListener l) {
        Button b = new Button(c);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(TEXT);
        b.setTextSize(13);
        b.setBackgroundColor(CHIP);
        b.setPadding(dp(12), dp(4), dp(12), dp(4));
        b.setMinHeight(0);
        b.setMinimumHeight(dp(34));
        b.setOnClickListener(l);
        return b;
    }

    private LinearLayout.LayoutParams margins(int l, int t, int r, int b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.setMargins(dp(l), dp(t), dp(r), dp(b));
        return p;
    }

    private View buildUi(Context c) {
        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(12), dp(10), dp(12), dp(10));
        root.setClickable(true);

        LinearLayout top = new LinearLayout(c);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new TextView(c);
        title.setText("Mod manager \u00b7 " + mProfileName);
        title.setTextColor(TEXT);
        title.setTextSize(18);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        top.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(button(c, "Close", v -> Tools.removeCurrentFragment(requireActivity())));
        root.addView(top);

        mBanner = new TextView(c);
        mBanner.setTextColor(DIM);
        mBanner.setTextSize(13);
        mBanner.setPadding(dp(8), dp(6), dp(8), dp(6));
        mBanner.setBackgroundColor(PANEL);
        mBanner.setText("Checking modpack\u2026");
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bp.topMargin = dp(8);
        root.addView(mBanner, bp);

        LinearLayout packRow = new LinearLayout(c);
        packRow.setOrientation(LinearLayout.HORIZONTAL);
        mBtnPackInstall = button(c, "Install update", v -> confirmInstallPackUpdate());
        mBtnPackPage = button(c, "Open page", v -> { if (mPackInfo != null && mPackInfo.pageUrl != null) Tools.openURL(requireActivity(), mPackInfo.pageUrl); });
        mBtnPackInstall.setVisibility(View.GONE);
        mBtnPackPage.setVisibility(View.GONE);
        packRow.addView(mBtnPackInstall, margins(0, 4, 6, 0));
        packRow.addView(mBtnPackPage, margins(0, 4, 0, 0));
        root.addView(packRow);

        EditText search = new EditText(c);
        search.setHint("Search mods\u2026");
        search.setHintTextColor(DIM);
        search.setTextColor(TEXT);
        search.setSingleLine(true);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int d) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int d) { mQuery = s.toString().trim().toLowerCase(Locale.ROOT); applyFilter(); }
            @Override public void afterTextChanged(Editable s) {}
        });
        root.addView(search, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        HorizontalScrollView chipScroll = new HorizontalScrollView(c);
        chipScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout chipRow = new LinearLayout(c);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        for (String[] f : FILTERS) {
            final String id = f[0];
            Button chip = button(c, f[1], v -> { mFilter = id; applyFilter(); });
            chip.setTag(id);
            mChips.add(chip);
            chipRow.addView(chip, margins(0, 0, 6, 0));
        }
        chipScroll.addView(chipRow);
        root.addView(chipScroll);

        HorizontalScrollView actScroll = new HorizontalScrollView(c);
        actScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout actRow = new LinearLayout(c);
        actRow.setOrientation(LinearLayout.HORIZONTAL);
        actRow.addView(button(c, "Check mod updates", v -> checkUpdates()), margins(0, 6, 6, 0));
        actRow.addView(button(c, "Update all", v -> updateAll()), margins(0, 6, 6, 0));
        actRow.addView(button(c, "Mark all as seen", v -> {
            ModScanner.markSeen(mGameDir, mAll);
            applyFilter();
        }), margins(0, 6, 6, 0));
        mBtnSort = button(c, "Sort: Name", v -> {
            mSortNewest = !mSortNewest;
            applyFilter();
        });
        actRow.addView(mBtnSort, margins(0, 6, 0, 0));
        actScroll.addView(actRow);
        root.addView(actScroll);

        mStatus = new TextView(c);
        mStatus.setTextColor(DIM);
        mStatus.setTextSize(12);
        mStatus.setPadding(0, dp(6), 0, dp(4));
        root.addView(mStatus);

        ListView list = new ListView(c);
        mAdapter = new ModAdapter();
        list.setAdapter(mAdapter);
        list.setDividerHeight(1);
        root.addView(list, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return root;
    }

    // ------------------------------------------------------------------ helpers

    private void ui(Runnable r) {
        Activity a = getActivity();
        if (a != null && isAdded()) a.runOnUiThread(r);
    }

    private void bg(Runnable r) { PojavApplication.sExecutorService.execute(r); }

    private void toast(String m) { ui(() -> Toast.makeText(requireContext(), m, Toast.LENGTH_SHORT).show()); }

    private void setStatus(String s) { if (mStatus != null) mStatus.setText(s); }

    private static String size(long b) {
        if (b < 1024 * 1024) return Math.max(1, b / 1024) + " KB";
        return String.format(Locale.US, "%.1f MB", b / (1024.0 * 1024.0));
    }

    private boolean matches(ModEntry e) {
        if (!mQuery.isEmpty() && !(e.displayName().toLowerCase(Locale.ROOT).contains(mQuery) || e.key.toLowerCase(Locale.ROOT).contains(mQuery))) return false;
        switch (mFilter) {
            case "enabled": return e.enabled;
            case "disabled": return !e.enabled;
            case "added": return e.added;
            case "edited": return e.edited;
            case "recent": return System.currentTimeMillis() - e.mtime < RECENT_MS;
            case "updates": return e.hasUpdate;
            default: return true;
        }
    }

    private void applyFilter() {
        mShown.clear();
        for (ModEntry e : mAll) if (matches(e)) mShown.add(e);
        if (mSortNewest) {
            Collections.sort(mShown, new Comparator<ModEntry>() {
                @Override public int compare(ModEntry a, ModEntry b) { return Long.compare(b.mtime, a.mtime); }
            });
        } else {
            Collections.sort(mShown, new Comparator<ModEntry>() {
                @Override public int compare(ModEntry a, ModEntry b) { return a.displayName().compareToIgnoreCase(b.displayName()); }
            });
        }
        for (Button chip : mChips) chip.setBackgroundColor(chip.getTag().equals(mFilter) ? CHIP_ON : CHIP);
        mBtnSort.setText(mSortNewest ? "Sort: Newest" : "Sort: Name");
        int disabled = 0, added = 0, edited = 0, updates = 0;
        for (ModEntry e : mAll) {
            if (!e.enabled) disabled++;
            if (e.added) added++;
            if (e.edited) edited++;
            if (e.hasUpdate) updates++;
        }
        setStatus(mShown.size() + " shown \u00b7 " + mAll.size() + " mods \u00b7 " + disabled + " disabled \u00b7 " + added + " added \u00b7 " + edited + " edited"
                + (updates > 0 ? " \u00b7 " + updates + " updates" : ""));
        mAdapter.notifyDataSetChanged();
    }

    // ------------------------------------------------------------------ loading

    private void loadMods() {
        setStatus("Reading mods\u2026");
        bg(() -> {
            List<ModEntry> found = ModScanner.scan(mGameDir);
            ModScanner.applyState(mGameDir, found);
            ui(() -> {
                mAll.clear();
                mAll.addAll(found);
                applyFilter();
                if (found.isEmpty()) setStatus("No mods found in " + new File(mGameDir, "mods").getPath());
            });
        });
    }

    private void checkModpack() {
        final String cfKey = getString(R.string.curseforge_api_key);
        bg(() -> {
            mPackSource = ModpackSource.read(mGameDir);
            if (mPackSource == null) {
                ui(() -> mBanner.setText("Modpack updates: no source recorded for this profile. Packs installed from the launcher (or .mrpack files imported from Modrinth) from now on are tracked."));
                return;
            }
            final ModpackSource src = mPackSource;
            final String label = (src.title == null ? mProfileName : src.title) + (src.versionName == null ? "" : " " + src.versionName);
            ui(() -> mBanner.setText("Modpack: " + label + "\nChecking for updates\u2026"));
            try {
                final ModpackUpdates.Info info = ModpackUpdates.check(src, cfKey);
                mPackInfo = info;
                ui(() -> {
                    if (info.updateAvailable) {
                        mBanner.setTextColor(ORANGE);
                        mBanner.setText("Modpack: " + label + "\nUpdate available: " + (info.currentName == null ? "current" : info.currentName) + "  \u2192  " + info.latestName);
                        mBtnPackInstall.setVisibility(View.VISIBLE);
                    } else {
                        mBanner.setTextColor(info.known ? GREEN : DIM);
                        mBanner.setText("Modpack: " + label + "\n" + (info.message == null ? "" : info.message));
                    }
                    if (info.pageUrl != null) mBtnPackPage.setVisibility(View.VISIBLE);
                });
            } catch (IOException e) {
                ui(() -> mBanner.setText("Modpack: " + label + "\nCouldn't check for updates (" + e.getMessage() + ")."));
            }
        });
    }

    // ------------------------------------------------------------------ mod updates

    private void checkUpdates() {
        if (mBusy) return;
        mBusy = true;
        final List<ModEntry> snapshot = new ArrayList<>(mAll);
        setStatus("Checking Modrinth\u2026");
        bg(() -> {
            try {
                ModUpdates.Summary s = ModUpdates.check(snapshot, ModUpdates.guessLoaders(mVersionId), ModUpdates.guessGameVersions(mVersionId),
                        (m, d, t) -> ui(() -> setStatus(m + " " + d + "/" + t)));
                ui(() -> {
                    mBusy = false;
                    applyFilter();
                    setStatus(s.updates + " updates \u00b7 " + s.onModrinth + " of " + s.total + " mods are on Modrinth (the rest can't be checked here)");
                });
            } catch (IOException e) {
                ui(() -> { mBusy = false; setStatus("Update check failed: " + e.getMessage()); });
            }
        });
    }

    private void updateOne(final ModEntry e) {
        if (mBusy) return;
        mBusy = true;
        setStatus("Updating " + e.displayName() + "\u2026");
        bg(() -> {
            try {
                ModUpdates.install(mGameDir, e);
                ui(() -> { mBusy = false; applyFilter(); toast("Updated " + e.displayName() + " (old file kept in mod_manager_backup)"); });
            } catch (IOException ex) {
                ui(() -> { mBusy = false; applyFilter(); toast("Update failed: " + ex.getMessage()); });
            }
        });
    }

    private void updateAll() {
        if (mBusy) return;
        final List<ModEntry> todo = new ArrayList<>();
        for (ModEntry e : mAll) if (e.hasUpdate) todo.add(e);
        if (todo.isEmpty()) { toast("No updates. Run \"Check mod updates\" first."); return; }
        mBusy = true;
        bg(() -> {
            int ok = 0, failed = 0;
            for (int i = 0; i < todo.size(); i++) {
                final int n = i + 1;
                ui(() -> setStatus("Updating " + n + "/" + todo.size() + "\u2026"));
                try { ModUpdates.install(mGameDir, todo.get(i)); ok++; } catch (IOException ex) { failed++; }
            }
            final int fok = ok, ffail = failed;
            ui(() -> { mBusy = false; applyFilter(); toast(fok + " updated" + (ffail > 0 ? ", " + ffail + " failed" : "")); });
        });
    }

    // ------------------------------------------------------------------ modpack update

    private void confirmInstallPackUpdate() {
        final ModpackUpdates.Info info = mPackInfo;
        if (info == null || !info.updateAvailable) return;
        new AlertDialog.Builder(requireContext())
                .setTitle("Install modpack update?")
                .setMessage("This installs " + info.latestName + " as a new profile. Your current profile and its worlds are not touched.")
                .setPositiveButton("Install", (d, w) -> installPackUpdate())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void installPackUpdate() {
        final ModpackUpdates.Info info = mPackInfo;
        final ModpackSource src = mPackSource;
        if (info == null || src == null || info.projectId == null) return;
        final String cfKey = getString(R.string.curseforge_api_key);
        toast("Preparing update\u2026");
        bg(() -> {
            try {
                CommonApi api = new CommonApi(cfKey);
                ModItem item = new ModItem(src.apiSource, true, info.projectId, src.title == null ? mProfileName : src.title, "", null);
                ModDetail detail = api.getModDetails(item);
                int idx = -1;
                if (detail != null && detail.versionIds != null && info.latestId != null) {
                    for (int i = 0; i < detail.versionIds.length; i++) if (info.latestId.equals(detail.versionIds[i])) { idx = i; break; }
                }
                if (idx < 0) {
                    toast("Couldn't find that version in the pack's list, opening its page instead");
                    ui(() -> { if (info.pageUrl != null) Tools.openURL(requireActivity(), info.pageUrl); });
                    return;
                }
                final ModDetail d = detail;
                final int sel = idx;
                ui(() -> {
                    api.handleInstallation(requireActivity(), d, sel);
                    toast("Installing update as a new profile\u2026");
                });
            } catch (RuntimeException ex) {
                toast("Couldn't start the update: " + ex.getMessage());
            }
        });
    }

    // ------------------------------------------------------------------ list

    private void rowMenu(final ModEntry e) {
        final List<String> labels = new ArrayList<>();
        if (e.hasUpdate) labels.add("Update to " + e.updateVersion);
        labels.add(e.enabled ? "Disable" : "Enable");
        labels.add("Remove (moves to mod_manager_backup)");
        new AlertDialog.Builder(requireContext())
                .setTitle(e.displayName())
                .setItems(labels.toArray(new CharSequence[0]), (d, which) -> {
                    String l = labels.get(which);
                    if (l.startsWith("Update")) updateOne(e);
                    else if (l.equals("Disable") || l.equals("Enable")) { ModScanner.setEnabled(e, !e.enabled); applyFilter(); }
                    else if (ModScanner.remove(mGameDir, e)) { mAll.remove(e); applyFilter(); }
                    else toast("Couldn't remove " + e.fileName());
                })
                .show();
    }

    private final class ModAdapter extends BaseAdapter {
        @Override public int getCount() { return mShown.size(); }
        @Override public Object getItem(int i) { return mShown.get(i); }
        @Override public long getItemId(int i) { return i; }

        @Override
        public View getView(int position, View convert, ViewGroup parent) {
            Context c = parent.getContext();
            final Holder h;
            if (convert == null) {
                LinearLayout row = new LinearLayout(c);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(6), dp(8), dp(6), dp(8));
                h = new Holder();
                h.sw = new Switch(c);
                row.addView(h.sw);
                LinearLayout col = new LinearLayout(c);
                col.setOrientation(LinearLayout.VERTICAL);
                col.setPadding(dp(10), 0, dp(6), 0);
                h.title = new TextView(c);
                h.title.setTextColor(TEXT);
                h.title.setTextSize(15);
                h.title.setTypeface(Typeface.DEFAULT_BOLD);
                h.sub = new TextView(c);
                h.sub.setTextColor(DIM);
                h.sub.setTextSize(12);
                h.badge = new TextView(c);
                h.badge.setTextSize(11);
                col.addView(h.title);
                col.addView(h.sub);
                col.addView(h.badge);
                row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                h.update = button(c, "Update", null);
                row.addView(h.update);
                row.setTag(h);
                convert = row;
            } else {
                h = (Holder) convert.getTag();
            }
            final ModEntry e = mShown.get(position);
            h.title.setText(e.displayName());
            h.title.setAlpha(e.enabled ? 1f : 0.5f);
            String sub = (e.version == null ? "" : "v" + e.version + " \u00b7 ") + e.fileName() + " \u00b7 " + size(e.size)
                    + " \u00b7 " + DateFormat.getDateInstance(DateFormat.MEDIUM).format(new Date(e.mtime));
            h.sub.setText(sub);
            StringBuilder badges = new StringBuilder();
            if (e.added) badges.append("NEW  ");
            if (e.edited) badges.append("EDITED  ");
            if (e.hasUpdate) badges.append("UPDATE ").append(e.updateVersion);
            else if (e.checkedOnline && !e.knownOnline) badges.append("not on Modrinth");
            h.badge.setText(badges.toString().trim());
            h.badge.setTextColor(e.hasUpdate ? ORANGE : (e.added || e.edited ? BLUE : DIM));
            h.badge.setVisibility(badges.length() == 0 ? View.GONE : View.VISIBLE);
            h.sw.setOnCheckedChangeListener(null);
            h.sw.setChecked(e.enabled);
            h.sw.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                if (!ModScanner.setEnabled(e, on)) { toast("Couldn't rename " + e.fileName()); b.setChecked(e.enabled); return; }
                h.title.setAlpha(on ? 1f : 0.5f);
                if (mFilter.equals("enabled") || mFilter.equals("disabled")) applyFilter(); else setStatusCounts();
            });
            h.update.setVisibility(e.hasUpdate ? View.VISIBLE : View.GONE);
            h.update.setOnClickListener(v -> updateOne(e));
            convert.setOnLongClickListener(v -> { rowMenu(e); return true; });
            return convert;
        }
    }

    private void setStatusCounts() {
        int disabled = 0;
        for (ModEntry e : mAll) if (!e.enabled) disabled++;
        setStatus(mShown.size() + " shown \u00b7 " + mAll.size() + " mods \u00b7 " + disabled + " disabled");
    }

    private static final class Holder {
        Switch sw;
        TextView title, sub, badge;
        Button update;
    }
}
