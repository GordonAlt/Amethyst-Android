package net.kdt.pojavlaunch.fragments;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.core.math.MathUtils;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.modloaders.modpacks.ModItemAdapter;
import net.kdt.pojavlaunch.modloaders.modpacks.api.CurseforgeApi;
import net.kdt.pojavlaunch.modloaders.modpacks.api.ModpackApi;
import net.kdt.pojavlaunch.modloaders.modpacks.api.ModrinthApi;
import net.kdt.pojavlaunch.modloaders.modpacks.models.SearchFilters;
import net.kdt.pojavlaunch.profiles.VersionSelectorDialog;
import net.kdt.pojavlaunch.progresskeeper.ProgressKeeper;

public class SearchModFragment extends Fragment implements ModItemAdapter.SearchResultCallback {

    public static final String TAG = "SearchModFragment";
    private View mOverlay;
    private float mOverlayTopCache; // Padding cache reduce resource lookup

    private final RecyclerView.OnScrollListener mOverlayPositionListener = new RecyclerView.OnScrollListener() {
        @Override
        public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
            mOverlay.setY(MathUtils.clamp(mOverlay.getY() - dy, -mOverlay.getHeight(), mOverlayTopCache));
        }
    };

    private EditText mSearchEditText;
    private ImageButton mFilterButton;
    private Button mModrinthButton;
    private Button mCurseForgeButton;
    private ImageButton mRefreshButton;
    private RecyclerView mRecyclerview;
    private ModItemAdapter mModItemAdapter;
    private ProgressBar mSearchProgressBar;
    private TextView mStatusTextView;
    private ColorStateList mDefaultTextColor;

    private ModrinthApi mModrinthApi;
    private CurseforgeApi mCurseforgeApi;
    private ModpackApi mModpackApi;
    private boolean mUseCurseForge = false;
    private String mSavedSearchQuery = "";

    private final SearchFilters mSearchFilters;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            mUseCurseForge = savedInstanceState.getBoolean("use_curseforge", false);
        }
        mModpackApi = mUseCurseForge ? mCurseforgeApi : mModrinthApi;
    }

    public SearchModFragment(){
        super(R.layout.fragment_mod_search);
        mSearchFilters = new SearchFilters();
        mSearchFilters.isModpack = true;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        String curseforgeKey = context.getString(R.string.curseforge_api_key);
        mModrinthApi = new ModrinthApi();
        mCurseforgeApi = new CurseforgeApi(curseforgeKey);
        SharedPreferences prefs = context.getSharedPreferences("amethyst_pack_browser", Context.MODE_PRIVATE);
        mUseCurseForge = prefs.getBoolean("use_curseforge", false);
        mSavedSearchQuery = prefs.getString("last_query", "");
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean("use_curseforge", mUseCurseForge);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        // You can only access resources after attaching to current context
        mModItemAdapter = new ModItemAdapter(getResources(), mModpackApi, this);
        ProgressKeeper.addTaskCountListener(mModItemAdapter);
        mOverlayTopCache = getResources().getDimension(R.dimen.fragment_padding_medium);

        mOverlay = view.findViewById(R.id.search_mod_overlay);
        mSearchEditText = view.findViewById(R.id.search_mod_edittext);
        mSearchProgressBar = view.findViewById(R.id.search_mod_progressbar);
        mRecyclerview = view.findViewById(R.id.search_mod_list);
        mStatusTextView = view.findViewById(R.id.search_mod_status_text);
        mFilterButton = view.findViewById(R.id.search_mod_filter);
        mModrinthButton = view.findViewById(R.id.search_mod_source_modrinth);
        mCurseForgeButton = view.findViewById(R.id.search_mod_source_curseforge);
        mRefreshButton = view.findViewById(R.id.search_mod_refresh);

        int iconSize = (int) getResources().getDimension(R.dimen._18sdp);
        Drawable modrinthIcon = ContextCompat.getDrawable(requireContext(), R.drawable.ic_modrinth);
        if (modrinthIcon != null) {
            modrinthIcon.setBounds(0, 0, iconSize, iconSize);
            if (mModrinthButton != null) mModrinthButton.setCompoundDrawables(modrinthIcon, null, null, null);
        }
        Drawable curseforgeIcon = ContextCompat.getDrawable(requireContext(), R.drawable.ic_curseforge);
        if (curseforgeIcon != null) {
            curseforgeIcon.setBounds(0, 0, iconSize, iconSize);
            if (mCurseForgeButton != null) mCurseForgeButton.setCompoundDrawables(curseforgeIcon, null, null, null);
        }

        mDefaultTextColor = mStatusTextView.getTextColors();

        mRecyclerview.setLayoutManager(new LinearLayoutManager(getContext()));
        mRecyclerview.setAdapter(mModItemAdapter);

        mRecyclerview.addOnScrollListener(mOverlayPositionListener);

        mSearchEditText.setOnEditorActionListener((v, actionId, event) -> {
            searchMods(mSearchEditText.getText().toString());
            mSearchEditText.clearFocus();
            return false;
        });

        mOverlay.post(()->{
           int overlayHeight = mOverlay.getHeight();
           mRecyclerview.setPadding(mRecyclerview.getPaddingLeft(),
                   mRecyclerview.getPaddingTop() + overlayHeight,
                   mRecyclerview.getPaddingRight(),
                   mRecyclerview.getPaddingBottom());
        });
        mFilterButton.setOnClickListener(v -> displayFilterDialog());

        if (mRefreshButton != null) {
            mRefreshButton.setOnClickListener(v -> searchMods(mSearchEditText.getText().toString()));
        }
        updateSourceButtons();
        if (mModrinthButton != null) {
            mModrinthButton.setOnClickListener(v -> {
                if (mUseCurseForge) {
                    mUseCurseForge = false;
                    mModpackApi = mModrinthApi;
                    mModItemAdapter.setModpackApi(mModpackApi);
                    mModItemAdapter.clearCurrentResult();
                    updateSourceButtons();
                    saveBrowserState();
                    searchMods(mSearchEditText.getText().toString());
                }
            });
        }
        if (mCurseForgeButton != null) {
            mCurseForgeButton.setOnClickListener(v -> {
                if (!mUseCurseForge) {
                    mUseCurseForge = true;
                    mModpackApi = mCurseforgeApi;
                    mModItemAdapter.setModpackApi(mModpackApi);
                    mModItemAdapter.clearCurrentResult();
                    updateSourceButtons();
                    saveBrowserState();
                    searchMods(mSearchEditText.getText().toString());
                }
            });
        }

        if (mSavedSearchQuery != null && !mSavedSearchQuery.trim().isEmpty()) {
            mSearchEditText.setText(mSavedSearchQuery);
            searchMods(mSavedSearchQuery);
        } else {
            searchMods(null);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        ProgressKeeper.removeTaskCountListener(mModItemAdapter);
        mRecyclerview.removeOnScrollListener(mOverlayPositionListener);
    }

    @Override
    public void onSearchFinished() {
        if (!isAdded() || getView() == null) return;
        mSearchProgressBar.setVisibility(View.GONE);
        mStatusTextView.setVisibility(View.GONE);
    }

    @Override
    public void onSearchError(int error) {
        if (!isAdded() || getView() == null) return;
        mSearchProgressBar.setVisibility(View.GONE);
        mStatusTextView.setVisibility(View.VISIBLE);
        switch (error) {
            case ERROR_INTERNAL:
                mStatusTextView.setTextColor(Color.RED);
                if (mUseCurseForge) {
                    mStatusTextView.setText(R.string.search_modpack_error_curseforge);
                } else {
                    mStatusTextView.setText(R.string.search_modpack_error);
                }
                break;
            case ERROR_NO_RESULTS:
                mStatusTextView.setTextColor(mDefaultTextColor);
                mStatusTextView.setText(R.string.search_modpack_no_result);
                break;
        }
    }

    private void updateSourceButtons() {
        if (mModrinthButton == null || mCurseForgeButton == null) return;
        int activeColor = ContextCompat.getColor(requireContext(), R.color.mc_green_light);
        int inactiveColor = ContextCompat.getColor(requireContext(), R.color.primary_text);
        tintButton(mModrinthButton, mUseCurseForge ? inactiveColor : activeColor);
        tintButton(mCurseForgeButton, mUseCurseForge ? activeColor : inactiveColor);
    }

    private void tintButton(Button btn, int color) {
        btn.setTextColor(color);
        for (Drawable d : btn.getCompoundDrawables()) {
            if (d != null) DrawableCompat.setTint(d, color);
        }
    }

    private void searchMods(String name) {
        mSearchProgressBar.setVisibility(View.VISIBLE);
        mSearchFilters.name = name == null ? "" : name;
        saveBrowserState();
        mModItemAdapter.performSearchQuery(mSearchFilters);
    }

    private void saveBrowserState() {
        if (!isAdded()) return;
        SharedPreferences prefs = requireContext().getSharedPreferences("amethyst_pack_browser", Context.MODE_PRIVATE);
        prefs.edit()
                .putBoolean("use_curseforge", mUseCurseForge)
                .putString("last_query", mSearchFilters.name == null ? "" : mSearchFilters.name)
                .apply();
    }

    private void displayFilterDialog() {
        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(R.layout.dialog_mod_filters)
                .create();

        // setup the view behavior
        dialog.setOnShowListener(dialogInterface -> {
            TextView mSelectedVersion = dialog.findViewById(R.id.search_mod_selected_mc_version_textview);
            Button mSelectVersionButton = dialog.findViewById(R.id.search_mod_mc_version_button);
            Button mApplyButton = dialog.findViewById(R.id.search_mod_apply_filters);

            assert mSelectVersionButton != null;
            assert mSelectedVersion != null;
            assert mApplyButton != null;

            // Setup the expendable list behavior
            mSelectVersionButton.setOnClickListener(v -> VersionSelectorDialog.open(v.getContext(), true, (id, snapshot)-> mSelectedVersion.setText(id)));

            // Apply visually all the current settings
            mSelectedVersion.setText(mSearchFilters.mcVersion);

            // Apply the new settings
            mApplyButton.setOnClickListener(v -> {
                mSearchFilters.mcVersion = mSelectedVersion.getText().toString();
                searchMods(mSearchEditText.getText().toString());
                dialogInterface.dismiss();
            });
        });


        dialog.show();
    }
}