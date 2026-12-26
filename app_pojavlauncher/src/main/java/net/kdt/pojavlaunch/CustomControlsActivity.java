package net.kdt.pojavlaunch;

import android.content.Intent;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.provider.DocumentsContract;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.drawerlayout.widget.DrawerLayout;

import net.kdt.pojavlaunch.PojavApplication;
import net.kdt.pojavlaunch.customcontrols.ControlData;
import net.kdt.pojavlaunch.customcontrols.ControlDrawerData;
import net.kdt.pojavlaunch.customcontrols.KeybindActionScanner;
import net.kdt.pojavlaunch.customcontrols.buttons.ControlInterface;
import net.kdt.pojavlaunch.customcontrols.ControlJoystickData;
import net.kdt.pojavlaunch.customcontrols.ControlLayout;
import net.kdt.pojavlaunch.customcontrols.ControlPresets;
import net.kdt.pojavlaunch.customcontrols.ControlTheme;
import net.kdt.pojavlaunch.customcontrols.EditorExitable;
import net.kdt.pojavlaunch.prefs.LauncherPreferences;
import net.kdt.pojavlaunch.utils.AnimUtils;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public class CustomControlsActivity extends BaseActivity implements EditorExitable {
	private DrawerLayout mDrawerLayout;
	private ListView mDrawerNavigationView;
	private ControlLayout mControlLayout;
	private ArrayAdapter<String> mDrawerAdapter;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		setContentView(R.layout.activity_custom_controls);
		Tools.updateWindowSize(this);

		mControlLayout = findViewById(R.id.customctrl_controllayout);
		mDrawerLayout = findViewById(R.id.customctrl_drawerlayout);
		mDrawerNavigationView = findViewById(R.id.customctrl_navigation_view);
		View backButton = findViewById(R.id.editor_back_button);
		if (backButton != null) backButton.setOnClickListener(v -> finish());
		TextView titleView = findViewById(R.id.editor_title);
		if (titleView != null) titleView.setText("Control Editor");
		View mPullDrawerButton = findViewById(R.id.drawer_button);

		AnimUtils.applySpringPress(mPullDrawerButton);
		mPullDrawerButton.setOnClickListener(v -> mDrawerLayout.openDrawer(mDrawerNavigationView));
		mDrawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);

		mDrawerAdapter = new ArrayAdapter<>(this, R.layout.item_drawer, R.id.drawer_item_text, buildMenuItems());
		mDrawerNavigationView.setAdapter(mDrawerAdapter);
		mDrawerNavigationView.setOnItemClickListener((parent, view, position, id) -> {
			switch(position) {
				case 0: mControlLayout.addControlButton(new ControlData("New")); break;
				case 1: mControlLayout.addDrawer(new ControlDrawerData()); break;
				case 2: mControlLayout.addJoystickButton(new ControlJoystickData()); break;
				case 3: mControlLayout.openLoadDialog(); break;
				case 4: mControlLayout.openSaveDialog(this); break;
				case 5: mControlLayout.openSetDefaultDialog(); break;
				case 6: // Saving the currently shown control
					try {
						Uri contentUri = DocumentsContract.buildDocumentUri(getString(R.string.storageProviderAuthorities), mControlLayout.saveToDirectory(mControlLayout.mLayoutFileName));

						Intent shareIntent = new Intent();
						shareIntent.setAction(Intent.ACTION_SEND);
						shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
						shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
						shareIntent.setType("application/json");
						startActivity(shareIntent);

						Intent sendIntent = Intent.createChooser(shareIntent, mControlLayout.mLayoutFileName);
						startActivity(sendIntent);
					}catch (Exception e) {
						Tools.showError(this, e);
					}
					break;
				case 7: // Minecraft theme toggle
					ControlTheme.setThemed(!ControlTheme.isThemed());
					refreshDrawerMenu();
					reloadCurrentLayout();
					Toast.makeText(this, ControlTheme.isThemed()
							? R.string.customctrl_theme_enabled : R.string.customctrl_theme_disabled, Toast.LENGTH_SHORT).show();
					break;
				case 8: showSavePresetDialog(); break;
				case 9: showLoadPresetDialog(); break;
				case 10: applyLayoutToProfile(); break;
				case 11: resetToDefaultLayout(); break;
				case 12: showSpacingDialog(); break;
				case 13:
					ControlTheme.setOffhandShown(!ControlTheme.isOffhandShown());
					refreshDrawerMenu();
					mControlLayout.invalidate();
					Toast.makeText(this, ControlTheme.isOffhandShown()
							? R.string.customctrl_offhand_enabled : R.string.customctrl_offhand_disabled, Toast.LENGTH_SHORT).show();
					break;
			}
			mDrawerLayout.closeDrawers();
		});
		mControlLayout.setModifiable(true);

		// Tabbed editor (Round 19): Layout / Widgets / Presets.
		final View panelLayout = findViewById(R.id.panel_layout);
		final View panelWidgets = findViewById(R.id.panel_widgets);
		final View panelPresets = findViewById(R.id.panel_presets);
		Button tabLayout = findViewById(R.id.tab_layout);
		Button tabWidgets = findViewById(R.id.tab_widgets);
		Button tabPresets = findViewById(R.id.tab_presets);
		View.OnClickListener tabClick = v -> {
			if (panelLayout != null) panelLayout.setVisibility(View.GONE);
			if (panelWidgets != null) panelWidgets.setVisibility(View.GONE);
			if (panelPresets != null) panelPresets.setVisibility(View.GONE);
			if (v == tabLayout && panelLayout != null) panelLayout.setVisibility(View.VISIBLE);
			if (v == tabWidgets && panelWidgets != null) panelWidgets.setVisibility(View.VISIBLE);
			if (v == tabPresets && panelPresets != null) panelPresets.setVisibility(View.VISIBLE);
		};
		if (tabLayout != null) tabLayout.setOnClickListener(tabClick);
		if (tabWidgets != null) tabWidgets.setOnClickListener(tabClick);
		if (tabPresets != null) tabPresets.setOnClickListener(tabClick);

		// Widgets tab: grouped keybind actions with search.
		final EditText widgetSearch = findViewById(R.id.widget_search);
		final ListView widgetList = findViewById(R.id.widget_list);
		final List<KeybindActionScanner.Action> widgetActions = new ArrayList<>();
		final List<Object> widgetRows = new ArrayList<>();
		android.widget.BaseAdapter widgetAdapter = new android.widget.BaseAdapter() {
			private static final int TYPE_HEADER = 0;
			private static final int TYPE_ACTION = 1;
			@Override public int getViewTypeCount() { return 2; }
			@Override public int getItemViewType(int position) { return widgetRows.get(position) instanceof String ? TYPE_HEADER : TYPE_ACTION; }
			@Override public int getCount() { return widgetRows.size(); }
			@Override public Object getItem(int position) { return widgetRows.get(position); }
			@Override public long getItemId(int position) { return position; }
			@Override
			public View getView(int position, View convertView, ViewGroup parent) {
				Object item = widgetRows.get(position);
				if (item instanceof String) {
					TextView tv;
					if (convertView == null) tv = new TextView(CustomControlsActivity.this);
					else tv = (TextView) convertView;
					tv.setText((String) item);
					tv.setTextColor(0xFF62C13C);
					tv.setTextSize(12f);
					tv.setPadding((int) Tools.dpToPx(4), (int) Tools.dpToPx(8), (int) Tools.dpToPx(4), (int) Tools.dpToPx(4));
					return tv;
				}
				KeybindActionScanner.Action a = (KeybindActionScanner.Action) item;
				View view = convertView;
				if (view == null) view = getLayoutInflater().inflate(R.layout.item_keybind_action, parent, false);
				TextView label = view.findViewById(R.id.keybind_label);
				TextView subtitle = view.findViewById(R.id.keybind_subtitle);
				TextView bound = view.findViewById(R.id.keybind_bound);
				if (label != null) label.setText(a.label == null ? a.id : a.label);
				if (subtitle != null) subtitle.setText("Key: " + a.boundKey);
				if (bound != null) bound.setText(a.boundKey > 0 ? "Bound" : "");
				return view;
			}
		};
		if (widgetList != null) widgetList.setAdapter(widgetAdapter);

		Runnable rebuildWidgets = () -> {
			String q = widgetSearch == null ? "" : widgetSearch.getText().toString().trim().toLowerCase();
			widgetRows.clear();
			java.util.Map<String, java.util.List<KeybindActionScanner.Action>> groups = new java.util.LinkedHashMap<>();
			for (KeybindActionScanner.Action a : widgetActions) {
				String label = a.label == null ? "" : a.label.toLowerCase();
				String cat = a.category == null ? "" : a.category.toLowerCase();
				String id = a.id == null ? "" : a.id.toLowerCase();
				if (!q.isEmpty() && !label.contains(q) && !cat.contains(q) && !id.contains(q)) continue;
				String category = (a.category == null || a.category.trim().isEmpty()) ? "Other" : a.category.trim();
				groups.computeIfAbsent(category, k -> new java.util.ArrayList<>()).add(a);
			}
			java.util.List<String> cats = new java.util.ArrayList<>(groups.keySet());
			cats.sort((x, y) -> {
				boolean xv = x.equalsIgnoreCase("Vanilla");
				boolean yv = y.equalsIgnoreCase("Vanilla");
				if (xv && !yv) return -1;
				if (yv && !xv) return 1;
				return x.compareToIgnoreCase(y);
			});
			for (String cat : cats) {
				java.util.List<KeybindActionScanner.Action> list = groups.get(cat);
				list.sort((a, b) -> {
					String la = a.label == null ? "" : a.label;
					String lb = b.label == null ? "" : b.label;
					return la.compareToIgnoreCase(lb);
				});
				widgetRows.add(cat);
				widgetRows.addAll(list);
			}
			widgetAdapter.notifyDataSetChanged();
		};
		if (widgetSearch != null) widgetSearch.addTextChangedListener(new android.text.TextWatcher() {
			@Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
			@Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
			@Override public void afterTextChanged(android.text.Editable s) { rebuildWidgets.run(); }
		});
		if (widgetList != null) widgetList.setOnItemClickListener((parent, view, position, id) -> {
			if (position < 0 || position >= widgetRows.size()) return;
			Object item = widgetRows.get(position);
			if (!(item instanceof KeybindActionScanner.Action)) return;
			KeybindActionScanner.Action action = (KeybindActionScanner.Action) item;
			ControlInterface selected = mControlLayout.currentlyEditedButton;
			if (selected == null) {
				Toast.makeText(CustomControlsActivity.this, "Select a control first", Toast.LENGTH_SHORT).show();
				return;
			}
			int key = KeybindActionScanner.ensureActionBinding(action.id, selected.getProperties(), CustomControlsActivity.this, true);
			selected.getProperties().name = action.label;
			selected.getProperties().keybindAction = action.id;
			selected.getProperties().keycodes = new int[]{key, net.kdt.pojavlaunch.LwjglGlfwKeycode.GLFW_KEY_UNKNOWN, net.kdt.pojavlaunch.LwjglGlfwKeycode.GLFW_KEY_UNKNOWN, net.kdt.pojavlaunch.LwjglGlfwKeycode.GLFW_KEY_UNKNOWN};
			action.boundKey = key;
			selected.setProperties(selected.getProperties(), false);
			selected.getControlView().invalidate();
			Toast.makeText(CustomControlsActivity.this, "Action set: " + action.label, Toast.LENGTH_SHORT).show();
			rebuildWidgets.run();
		});

		// Load widget actions on a background thread.
		PojavApplication.sExecutorService.execute(() -> {
			final java.util.List<KeybindActionScanner.Action> result = KeybindActionScanner.scanActions(CustomControlsActivity.this);
			Tools.runOnUiThread(() -> {
				widgetActions.clear();
				widgetActions.addAll(result);
				rebuildWidgets.run();
			});
		});

		// Presets tab.
		Button savePreset = findViewById(R.id.preset_save_button);
		Button loadPreset = findViewById(R.id.preset_load_button);
		if (savePreset != null) savePreset.setOnClickListener(v -> showSavePresetDialog());
		if (loadPreset != null) loadPreset.setOnClickListener(v -> showLoadPresetDialog());

		try {
			mControlLayout.loadLayout(LauncherPreferences.PREF_DEFAULTCTRL_PATH);
		}catch (IOException e) {
			Tools.showError(this, e);
		}
	}

	private List<String> buildMenuItems() {
		List<String> items = new ArrayList<>(Arrays.asList(
				getResources().getStringArray(R.array.menu_customcontrol_customactivity)));
		items.add(getString(ControlTheme.isThemed() ? R.string.customctrl_theme_on : R.string.customctrl_theme_off));
		items.add(getString(R.string.customctrl_preset_save));
		items.add(getString(R.string.customctrl_preset_load));
		items.add(getString(R.string.customctrl_apply_profile));
		items.add(getString(R.string.customctrl_reset_default));
		items.add(getString(R.string.customctrl_spacing));
		items.add(getString(ControlTheme.isOffhandShown() ? R.string.customctrl_offhand_on : R.string.customctrl_offhand_off));
		return items;
	}

	private void refreshDrawerMenu() {
		if (mDrawerAdapter == null) return;
		mDrawerAdapter.clear();
		mDrawerAdapter.addAll(buildMenuItems());
		mDrawerAdapter.notifyDataSetChanged();
	}

	private void reloadCurrentLayout() {
		String fileName = mControlLayout.mLayoutFileName;
		String path = fileName == null ? LauncherPreferences.PREF_DEFAULTCTRL_PATH
				: Tools.CTRLMAP_PATH + "/" + fileName + ".json";
		try {
			mControlLayout.loadLayout(path);
		} catch (Throwable e) {
			try {
				mControlLayout.loadLayout(LauncherPreferences.PREF_DEFAULTCTRL_PATH);
			} catch (Throwable e2) {
				Tools.showError(this, e2);
			}
		}
		// Re-apply theme to every control (backgrounds are rebuilt by the layout pass)
		mControlLayout.requestLayout();
	}

	private void showSavePresetDialog() {
		final EditText editText = new EditText(this);
		editText.setSingleLine(true);
		String currentName = mControlLayout.mLayoutFileName == null ? "preset" : mControlLayout.mLayoutFileName;
		currentName = currentName.replace("./", "").replace("/", "_");
		if (currentName.endsWith(".")) currentName = currentName.substring(0, currentName.length() - 1);
		if (currentName.endsWith(".json")) currentName = currentName.substring(0, currentName.length() - 5);
		editText.setText(currentName);
		int padding = (int) Tools.dpToPx(16);
		editText.setPadding(padding, padding, padding, padding);

		AlertDialog dialog = new AlertDialog.Builder(this)
				.setTitle(R.string.customctrl_preset_save)
				.setView(editText)
				.setPositiveButton(R.string.global_save, null)
				.setNegativeButton(R.string.global_cancel, null)
				.create();
		dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
			String name = editText.getText().toString().trim();
			if (name.isEmpty()) {
				editText.setError(getString(R.string.global_error_field_empty));
				return;
			}
			try {
				ControlPresets.savePreset(mControlLayout, name);
				Toast.makeText(this, getString(R.string.customctrl_preset_saved, name), Toast.LENGTH_SHORT).show();
				dialog.dismiss();
			} catch (Throwable t) {
				Tools.showError(this, t);
			}
		}));
		dialog.show();
	}

	private void showLoadPresetDialog() {
		final List<File> presets = ControlPresets.listPresets();
		if (presets.isEmpty()) {
			Toast.makeText(this, R.string.customctrl_preset_none, Toast.LENGTH_SHORT).show();
			return;
		}
		final String[] names = new String[presets.size()];
		for (int i = 0; i < presets.size(); i++) {
			String name = presets.get(i).getName();
			names[i] = name.toLowerCase(java.util.Locale.ROOT).endsWith(".json")
					? name.substring(0, name.length() - 5) : name;
		}
		new AlertDialog.Builder(this)
				.setTitle(R.string.customctrl_preset_load)
				.setItems(names, (dialog, which) -> {
					try {
						mControlLayout.loadLayout(presets.get(which).getAbsolutePath());
						Toast.makeText(this, getString(R.string.customctrl_preset_loaded, names[which]), Toast.LENGTH_SHORT).show();
					} catch (Throwable t) {
						Tools.showError(this, t);
					}
				})
				.setNegativeButton(R.string.global_cancel, null)
				.show();
	}

	private void applyLayoutToProfile() {
		try {
			String savedPath = mControlLayout.saveToDirectory(mControlLayout.mLayoutFileName);
			boolean applied = ControlPresets.applyToCurrentProfile(savedPath);
			Toast.makeText(this, applied ? R.string.customctrl_applied_profile : R.string.customctrl_apply_profile_failed,
					Toast.LENGTH_SHORT).show();
		} catch (Throwable t) {
			Tools.showError(this, t);
		}
	}

	private void resetToDefaultLayout() {
		try {
			ControlPresets.resetToDefault(this, mControlLayout);
			Toast.makeText(this, R.string.customctrl_reset_done, Toast.LENGTH_SHORT).show();
		} catch (Throwable t) {
			Tools.showError(this, t);
		}
	}

	private void showSpacingDialog() {
		LinearLayout container = new LinearLayout(this);
		container.setOrientation(LinearLayout.VERTICAL);
		int padding = (int) Tools.dpToPx(16);
		container.setPadding(padding, padding, padding, padding);
		final TextView label = new TextView(this);
		final SeekBar seekBar = new SeekBar(this);
		seekBar.setMax(24);
		final int initial = ControlPresets.getSpacing();
		seekBar.setProgress(initial);
		label.setText(getString(R.string.customctrl_spacing_value, initial));
		container.addView(label);
		container.addView(seekBar, new LinearLayout.LayoutParams(
				LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
		seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
			@Override
			public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
				label.setText(getString(R.string.customctrl_spacing_value, progress));
				ControlPresets.setSpacing(progress);
				mControlLayout.post(() -> {
					mControlLayout.refreshControlButtonPositions();
					AnimUtils.pop(mControlLayout);
				});
			}

			@Override
			public void onStartTrackingTouch(SeekBar seekBar) {}

			@Override
			public void onStopTrackingTouch(SeekBar seekBar) {}
		});
		new AlertDialog.Builder(this)
				.setTitle(R.string.customctrl_spacing)
				.setView(container)
				.setPositiveButton(android.R.string.ok, null)
				.show();
	}

	@Override
	public void onConfigurationChanged(Configuration newConfig) {
		super.onConfigurationChanged(newConfig);
		Tools.updateWindowSize(this);
		if (mControlLayout != null) mControlLayout.post(() -> mControlLayout.refreshControlButtonPositions());
	}

	@Override
	public void onBackPressed() {
		mControlLayout.askToExit(this);
	}

	@Override
	public void exitEditor() {
		super.onBackPressed();
	}
}
