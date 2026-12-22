package net.kdt.pojavlaunch.modmanager;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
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
import android.widget.FrameLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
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

    // Amethyst palette
    private static final int BG = 0xF2150F24, PANEL = 0xFF211833, CARD = 0xFF2A1F42, CARD_OFF = 0xFF221A33;
    private static final int CHIP = 0xFF352859, CHIP_ON = 0xFF9B6BE8, PRIMARY = 0xFF8A55E0, ACCENT = 0xFFC3A1FF;
    private static final int TEXT = 0xFFF4EEFF, DIM = 0xFFB9A9D9;
    private static final int GREEN = 0xFF8BE0AA, ORANGE = 0xFFFFC46B, BLUE = 0xFF8FB8FF, VIOLET = 0xFFD2B8FF;
    private static final long RECENT_MS = 7L * 24 * 60 * 60 * 1000;
    private static final String[][] FILTERS = {{"all", "All"}, {"enabled", "Enabled"}, {"disabled", "Disabled"}, {"added", "Added"},
            {"edited", "Edited"}, {"recent", "Recent"}, {"updates", "Updates"}};

    private File mGameDir;
    private String mProfileName = "";
    private String mVersionId = "";
    private final List<ModEntry> mAll = new ArrayList<>();
    private final List<ModEntry> mShown = new ArrayList<>();
    private ModAdapter mAdapter;
    private TextView mStatus, mBanner, mEmpty;
    private View mBannerBar;
    private ProgressBar mProgress;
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

    private GradientDrawable shape(int fill, int radiusDp, int stroke, int strokeDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(radiusDp));
        if (stroke != 0) g.setStroke(dp(strokeDp), stroke);
        return g;
    }

    private Button button(Context c, String text, boolean primary, View.OnClickListener l) {
        Button b = new Button(c);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(TEXT);
        b.setTextSize(13);
        b.setBackground(shape(primary ? PRIMARY : CHIP, 18, 0, 0));
        b.setPadding(dp(14), dp(4), dp(14), dp(4));
        b.setMinHeight(0);
        b.setMinimumHeight(dp(36));
        b.setStateListAnimator(null);
        b.setOnClickListener(l);
        return b;
    }

    private LinearLayout.LayoutParams margins(int l, int t, int r, int b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.setMargins(dp(l), dp(t), dp(r), dp(b));
        return p;
    }

    private void tintSwitch(Switch s) {
        if (Build.VERSION.SDK_INT >= 23) {
            int[][] st = {{android.R.attr.state_checked}, {}};
            s.setThumbTintList(new ColorStateList(st, new int[]{ACCENT, 0xFF8A80A0}));
            s.setTrackTintList(new ColorStateList(st, new int[]{0x668A55E0, 0x44FFFFFF}));
        }
    }

    private TextView pill(Context c, String text, int fg) {
        TextView t = new TextView(c);
        t.setText(text);
        t.setTextColor(fg);
        t.setTextSize(10.5f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(dp(8), dp(2), dp(8), dp(2));
        t.setBackground(shape((fg & 0x00FFFFFF) | 0x33000000, 10, 0, 0));
        return t;
    }

    private void setBanner(String text, int color) {
        mBanner.setText(text);
        mBannerBar.setBackgroundColor(color);
    }

    private View buildUi(Context c) {
        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(14), dp(12), dp(14), dp(10));
        root.setClickable(true);

        // header
        LinearLayout top = new LinearLayout(c);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout titles = new LinearLayout(c);
        titles.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(c);
        title.setText("\u25c6  Mod manager");
        title.setTextColor(ACCENT);
        title.setTextSize(20);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        TextView sub = new TextView(c);
        List<String> mc = ModUpdates.guessGameVersions(mVersionId);
        sub.setText(mProfileName + (mc.isEmpty() ? "" : "  \u00b7  Minecraft " + mc.get(0)));
        sub.setTextColor(DIM);
        sub.setTextSize(12.5f);
        sub.setSingleLine(true);
        sub.setEllipsize(TextUtils.TruncateAt.END);
        titles.addView(title);
        titles.addView(sub);
        top.addView(titles, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(button(c, "Close", false, v -> Tools.removeCurrentFragment(requireActivity())));
        root.addView(top);

        // modpack card
        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setBackground(shape(PANEL, 12, 0, 0));
        mBannerBar = new View(c);
        mBannerBar.setBackgroundColor(CHIP);
        card.addView(mBannerBar, new LinearLayout.LayoutParams(dp(4), ViewGroup.LayoutParams.MATCH_PARENT));
        mBanner = new TextView(c);
        mBanner.setTextColor(TEXT);
        mBanner.setTextSize(13);
        mBanner.setPadding(dp(12), dp(10), dp(12), dp(10));
        mBanner.setText("Checking modpack\u2026");
        card.addView(mBanner, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams cardP = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardP.topMargin = dp(10);
        root.addView(card, cardP);

        LinearLayout packRow = new LinearLayout(c);
        packRow.setOrientation(LinearLayout.HORIZONTAL);
        mBtnPackInstall = button(c, "Install update", true, v -> confirmInstallPackUpdate());
        mBtnPackPage = button(c, "Open page", false, v -> { if (mPackInfo != null && mPackInfo.pageUrl != null) Tools.openURL(requireActivity(), mPackInfo.pageUrl); });
        mBtnPackInstall.setVisibility(View.GONE);
        mBtnPackPage.setVisibility(View.GONE);
        packRow.addView(mBtnPackInstall, margins(0, 6, 8, 0));
        packRow.addView(mBtnPackPage, margins(0, 6, 0, 0));
        root.addView(packRow);

        // search
        EditText search = new EditText(c);
        search.setHint("Search mods\u2026");
        search.setHintTextColor(DIM);
        search.setTextColor(TEXT);
        search.setTextSize(14);
        search.setSingleLine(true);
        search.setBackground(shape(PANEL, 12, 0, 0));
        search.setPadding(dp(14), dp(10), dp(14), dp(10));
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int d) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int d) { mQuery = s.toString().trim().toLowerCase(Locale.ROOT); applyFilter(); }
            @Override public void afterTextChanged(Editable s) {}
        });
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sp.topMargin = dp(10);
        root.addView(search, sp);

        // filter chips
        HorizontalScrollView chipScroll = new HorizontalScrollView(c);
        chipScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout chipRow = new LinearLayout(c);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        for (String[] f : FILTERS) {
            final String id = f[0];
            Button chip = button(c, f[1], false, v -> { mFilter = id; applyFilter(); });
            chip.setTag(id);
            mChips.add(chip);
            chipRow.addView(chip, margins(0, 0, 6, 0));
        }
        chipScroll.addView(chipRow);
        LinearLayout.LayoutParams chipP = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chipP.topMargin = dp(8);
        root.addView(chipScroll, chipP);

        // actions
        HorizontalScrollView actScroll = new HorizontalScrollView(c);
        actScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout actRow = new LinearLayout(c);
        actRow.setOrientation(LinearLayout.HORIZONTAL);
        actRow.addView(button(c, "Check mod updates", true, v -> checkUpdates()), margins(0, 0, 6, 0));
        actRow.addView(button(c, "Update all", false, v -> updateAll()), margins(0, 0, 6, 0));
        actRow.addView(button(c, "Mark all as seen", false, v -> { ModScanner.markSeen(mGameDir, mAll); applyFilter(); }), margins(0, 0, 6, 0));
        mBtnSort = button(c, "Sort: Name", false, v -> { mSortNewest = !mSortNewest; applyFilter(); });
        actRow.addView(mBtnSort, margins(0, 0, 0, 0));
        actScroll.addView(actRow);
        LinearLayout.LayoutParams actP = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actP.topMargin = dp(8);
        root.addView(actScroll, actP);

        mStatus = new TextView(c);
        mStatus.setTextColor(DIM);
        mStatus.setTextSize(12);
        mStatus.setPadding(dp(2), dp(8), 0, dp(2));
        root.addView(mStatus);

        mProgress = new ProgressBar(c, null, android.R.attr.progressBarStyleHorizontal);
        mProgress.setIndeterminate(true);
        if (Build.VERSION.SDK_INT >= 21) mProgress.setIndeterminateTintList(ColorStateList.valueOf(ACCENT));
        mProgress.setVisibility(View.INVISIBLE);
        root.addView(mProgress, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(4)));

        // list + empty state
        FrameLayout listBox = new FrameLayout(c);
        ListView list = new ListView(c);
        mAdapter = new ModAdapter();
        list.setAdapter(mAdapter);
        list.setDivider(null);
        list.setSelector(new ColorDrawable(Color.TRANSPARENT));
        list.setClipToPadding(false);
        list.setPadding(0, dp(6), 0, dp(6));
        mEmpty = new TextView(c);
        mEmpty.setTextColor(DIM);
        mEmpty.setTextSize(14);
        mEmpty.setGravity(Gravity.CENTER);
        mEmpty.setText("No mods to show");
        listBox.addView(list, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        listBox.addView(mEmpty, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        list.setEmptyView(mEmpty);
        root.addView(listBox, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return root;
    }

    private void setBusy(boolean busy) {
        mBusy = busy;
        ui(() -> { if (mProgress != null) mProgress.setVisibility(busy ? View.VISIBLE : View.INVISIBLE); });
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
        mBtnSort.setText(mSortNewest ? "Sort: Newest" : "Sort: Name");
        int disabled = 0, added = 0, edited = 0, updates = 0;
        for (ModEntry e : mAll) {
            if (!e.enabled) disabled++;
            if (e.added) added++;
            if (e.edited) edited++;
            if (e.hasUpdate) updates++;
        }
        for (Button chip : mChips) {
            String id = (String) chip.getTag();
            int n = id.equals("disabled") ? disabled : id.equals("added") ? added : id.equals("edited") ? edited : id.equals("updates") ? updates : 0;
            String label = "";
            for (String[] f : FILTERS) if (f[0].equals(id)) label = f[1];
            chip.setText(n > 0 ? label + "  " + n : label);
            boolean on = id.equals(mFilter);
            chip.setBackground(shape(on ? CHIP_ON : CHIP, 18, 0, 0));
            chip.setTextColor(on ? 0xFFFFFFFF : DIM);
        }
        mEmpty.setText(mAll.isEmpty() ? "No mods found in this profile's mods folder" : "No mods match this filter");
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
                ui(() -> setBanner("No modpack source recorded for this profile.\nPacks installed from the launcher (or .mrpack files imported from Modrinth) from now on can be checked for updates.", CHIP));
                return;
            }
            final ModpackSource src = mPackSource;
            final String label = (src.title == null ? mProfileName : src.title) + (src.versionName == null ? "" : " " + src.versionName);
            ui(() -> setBanner("Modpack: " + label + "\nChecking for updates\u2026", CHIP));
            try {
                final ModpackUpdates.Info info = ModpackUpdates.check(src, cfKey);
                mPackInfo = info;
                ui(() -> {
                    if (info.updateAvailable) {
                        setBanner("Modpack: " + label + "\nUpdate available: " + (info.currentName == null ? "current" : info.currentName) + "  \u2192  " + info.latestName, ORANGE);
                        mBtnPackInstall.setVisibility(View.VISIBLE);
                    } else {
                        setBanner("Modpack: " + label + "\n" + (info.message == null ? "" : info.message), info.known ? GREEN : CHIP);
                    }
                    if (info.pageUrl != null) mBtnPackPage.setVisibility(View.VISIBLE);
                });
            } catch (IOException e) {
                ui(() -> setBanner("Modpack: " + label + "\nCouldn't check for updates (" + e.getMessage() + ").", CHIP));
            }
        });
    }

    // ------------------------------------------------------------------ mod updates

    private void checkUpdates() {
        if (mBusy) return;
        setBusy(true);
        final List<ModEntry> snapshot = new ArrayList<>(mAll);
        setStatus("Checking Modrinth\u2026");
        bg(() -> {
            try {
                ModUpdates.Summary s = ModUpdates.check(snapshot, ModUpdates.guessLoaders(mVersionId), ModUpdates.guessGameVersions(mVersionId),
                        (m, d, t) -> ui(() -> setStatus(m + " " + d + "/" + t)));
                ui(() -> {
                    setBusy(false);
                    applyFilter();
                    setStatus(s.updates + " updates \u00b7 " + s.onModrinth + " of " + s.total + " mods are on Modrinth (the rest can't be checked here)");
                });
            } catch (IOException e) {
                ui(() -> { setBusy(false); setStatus("Update check failed: " + e.getMessage()); });
            }
        });
    }

    private void updateOne(final ModEntry e) {
        if (mBusy) return;
        setBusy(true);
        setStatus("Updating " + e.displayName() + "\u2026");
        bg(() -> {
            try {
                ModUpdates.install(mGameDir, e);
                ui(() -> { setBusy(false); applyFilter(); toast("Updated " + e.displayName() + " (old file kept in mod_manager_backup)"); });
            } catch (IOException ex) {
                ui(() -> { setBusy(false); applyFilter(); toast("Update failed: " + ex.getMessage()); });
            }
        });
    }

    private void updateAll() {
        if (mBusy) return;
        final List<ModEntry> todo = new ArrayList<>();
        for (ModEntry e : mAll) if (e.hasUpdate) todo.add(e);
        if (todo.isEmpty()) { toast("No updates. Run \"Check mod updates\" first."); return; }
        setBusy(true);
        bg(() -> {
            int ok = 0, failed = 0;
            for (int i = 0; i < todo.size(); i++) {
                final int n = i + 1;
                ui(() -> setStatus("Updating " + n + "/" + todo.size() + "\u2026"));
                try { ModUpdates.install(mGameDir, todo.get(i)); ok++; } catch (IOException ex) { failed++; }
            }
            final int fok = ok, ffail = failed;
            ui(() -> { setBusy(false); applyFilter(); toast(fok + " updated" + (ffail > 0 ? ", " + ffail + " failed" : "")); });
        });
    }

    // ------------------------------------------------------------------ modpack update

    private void confirmInstallPackUpdate() {
        final ModpackUpdates.Info info = mPackInfo;
        if (info == null || !info.updateAvailable) return;
        new AlertDialog.Builder(requireContext(), android.R.style.Theme_DeviceDefault_Dialog_Alert)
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
        new AlertDialog.Builder(requireContext(), android.R.style.Theme_DeviceDefault_Dialog_Alert)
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
                LinearLayout outer = new LinearLayout(c);
                outer.setPadding(0, dp(3), 0, dp(3));
                LinearLayout row = new LinearLayout(c);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(10), dp(10), dp(10), dp(10));
                outer.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                h = new Holder();
                h.card = row;
                h.tile = new TextView(c);
                h.tile.setGravity(Gravity.CENTER);
                h.tile.setTextSize(17);
                h.tile.setTypeface(Typeface.DEFAULT_BOLD);
                row.addView(h.tile, new LinearLayout.LayoutParams(dp(42), dp(42)));
                LinearLayout col = new LinearLayout(c);
                col.setOrientation(LinearLayout.VERTICAL);
                col.setPadding(dp(12), 0, dp(8), 0);
                h.title = new TextView(c);
                h.title.setTextSize(15);
                h.title.setTypeface(Typeface.DEFAULT_BOLD);
                h.title.setSingleLine(true);
                h.title.setEllipsize(TextUtils.TruncateAt.END);
                h.sub = new TextView(c);
                h.sub.setTextColor(DIM);
                h.sub.setTextSize(11.5f);
                h.sub.setSingleLine(true);
                h.sub.setEllipsize(TextUtils.TruncateAt.END);
                h.pills = new LinearLayout(c);
                h.pills.setOrientation(LinearLayout.HORIZONTAL);
                col.addView(h.title);
                col.addView(h.sub);
                col.addView(h.pills, margins(0, 4, 0, 0));
                row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                h.update = button(c, "Update", true, null);
                row.addView(h.update, margins(0, 0, 8, 0));
                h.sw = new Switch(c);
                tintSwitch(h.sw);
                row.addView(h.sw);
                outer.setTag(h);
                convert = outer;
            } else {
                h = (Holder) convert.getTag();
            }
            final ModEntry e = mShown.get(position);
            bind(h, e);
            h.sw.setOnCheckedChangeListener(null);
            h.sw.setChecked(e.enabled);
            h.sw.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                if (!ModScanner.setEnabled(e, on)) { toast("Couldn't rename " + e.fileName()); b.setChecked(e.enabled); return; }
                bind(h, e);
                if (mFilter.equals("enabled") || mFilter.equals("disabled")) applyFilter(); else setStatusCounts();
            });
            h.update.setOnClickListener(v -> updateOne(e));
            convert.setOnLongClickListener(v -> { rowMenu(e); return true; });
            return convert;
        }

        private void bind(Holder h, ModEntry e) {
            Context c = h.card.getContext();
            h.card.setBackground(shape(e.enabled ? CARD : CARD_OFF, 14, e.hasUpdate ? ORANGE & 0x88FFFFFF : 0, 1));
            String n = e.displayName();
            String letter = "?";
            for (int i = 0; i < n.length(); i++) if (Character.isLetterOrDigit(n.charAt(i))) { letter = String.valueOf(Character.toUpperCase(n.charAt(i))); break; }
            h.tile.setText(letter);
            h.tile.setTextColor(e.enabled ? 0xFFFFFFFF : 0xFF8A80A0);
            h.tile.setBackground(shape(e.enabled ? PRIMARY : 0xFF3A3150, 11, 0, 0));
            h.title.setText(n);
            h.title.setTextColor(e.enabled ? TEXT : 0xFF8F86A6);
            h.sub.setText((e.version == null ? "" : "v" + e.version + "  \u00b7  ") + e.fileName() + "  \u00b7  " + size(e.size)
                    + "  \u00b7  " + DateFormat.getDateInstance(DateFormat.MEDIUM).format(new Date(e.mtime)));
            h.pills.removeAllViews();
            if (!e.enabled) h.pills.addView(pill(c, "DISABLED", 0xFF9C93B3), margins(0, 0, 6, 0));
            if (e.added) h.pills.addView(pill(c, "NEW", BLUE), margins(0, 0, 6, 0));
            if (e.edited) h.pills.addView(pill(c, "EDITED", VIOLET), margins(0, 0, 6, 0));
            if (e.hasUpdate) h.pills.addView(pill(c, "UPDATE " + e.updateVersion, ORANGE), margins(0, 0, 6, 0));
            else if (e.checkedOnline && e.knownOnline) h.pills.addView(pill(c, "UP TO DATE", GREEN), margins(0, 0, 6, 0));
            else if (e.checkedOnline) h.pills.addView(pill(c, "NOT ON MODRINTH", 0xFF9C93B3), margins(0, 0, 6, 0));
            h.pills.setVisibility(h.pills.getChildCount() == 0 ? View.GONE : View.VISIBLE);
            h.update.setVisibility(e.hasUpdate ? View.VISIBLE : View.GONE);
        }
    }

    private void setStatusCounts() {
        int disabled = 0;
        for (ModEntry e : mAll) if (!e.enabled) disabled++;
        setStatus(mShown.size() + " shown \u00b7 " + mAll.size() + " mods \u00b7 " + disabled + " disabled");
    }

    private static final class Holder {
        LinearLayout card, pills;
        TextView tile, title, sub;
        Switch sw;
        Button update;
    }
}
