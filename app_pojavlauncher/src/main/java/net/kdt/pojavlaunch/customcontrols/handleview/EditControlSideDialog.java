package net.kdt.pojavlaunch.customcontrols.handleview;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import static net.kdt.pojavlaunch.Tools.currentDisplayMetrics;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.kdt.SideDialogView;

import net.kdt.pojavlaunch.EfficientAndroidLWJGLKeycode;
import net.kdt.pojavlaunch.LwjglGlfwKeycode;
import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.PojavApplication;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.colorselector.ColorSelector;
import net.kdt.pojavlaunch.customcontrols.ControlData;
import net.kdt.pojavlaunch.customcontrols.KeybindActionScanner;
import net.kdt.pojavlaunch.utils.MCOptionUtils;
import net.kdt.pojavlaunch.customcontrols.ControlDrawerData;
import net.kdt.pojavlaunch.customcontrols.ControlJoystickData;
import net.kdt.pojavlaunch.customcontrols.buttons.ControlDrawer;
import net.kdt.pojavlaunch.customcontrols.buttons.ControlInterface;
import net.kdt.pojavlaunch.utils.interfaces.SimpleItemSelectedListener;
import net.kdt.pojavlaunch.utils.interfaces.SimpleSeekBarListener;
import net.kdt.pojavlaunch.utils.interfaces.SimpleTextWatcher;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class EditControlSideDialog extends SideDialogView {

    private final Spinner[] mKeycodeSpinners = new Spinner[4];
    public boolean internalChanges = false; // True when we programmatically change stuff.
    private final View.OnLayoutChangeListener mLayoutChangedListener = new View.OnLayoutChangeListener() {
        @Override
        public void onLayoutChange(View v, int left, int top, int right, int bottom, int oldLeft, int oldTop, int oldRight, int oldBottom) {
            if (internalChanges) return;

            internalChanges = true;
            int width = (int) (safeParseFloat(mWidthEditText.getText().toString()));

            if (width >= 0 && Math.abs(right - width) > 1) {
                mWidthEditText.setText(String.valueOf(right - left));
            }
            int height = (int) (safeParseFloat(mHeightEditText.getText().toString()));
            if (height >= 0 && Math.abs(bottom - height) > 1) {
                mHeightEditText.setText(String.valueOf(bottom - top));
            }

            internalChanges = false;
        }
    };
    private EditText mNameEditText, mWidthEditText, mHeightEditText;
    @SuppressLint("UseSwitchCompatOrMaterialCode")
    private Switch mToggleSwitch, mPassthroughSwitch, mSwipeableSwitch, mForwardLockSwitch, mAbsoluteTrackingSwitch;
    private Spinner mOrientationSpinner;
    private final TextView[] mKeycodeTextviews = new TextView[4];
    private SeekBar mStrokeWidthSeekbar, mCornerRadiusSeekbar, mAlphaSeekbar;
    private TextView mStrokePercentTextView, mCornerRadiusPercentTextView, mAlphaPercentTextView;
    private TextView mSelectBackgroundColor, mSelectStrokeColor;
    private ArrayAdapter<String> mAdapter;
    private List<String> mSpecialArray;
    private CheckBox mDisplayInGameCheckbox, mDisplayInMenuCheckbox;
    private View mIconPickerButton;
    private ImageView mIconPreview;
    private View mKeybindActionButton;
    private ControlInterface mCurrentlyEditedButton;
    // Decorative textviews
    private TextView mOrientationTextView, mMappingTextView, mNameTextView,
            mCornerRadiusTextView, mVisibilityTextView, mSizeTextview, mSizeXTextView;

    // Color selector related stuff
    private ColorSelector mColorSelector;
    private final ViewGroup mParent;

    public EditControlSideDialog(Context context, ViewGroup parent) {
        super(context, parent, R.layout.dialog_control_button_setting);
        mParent = parent;
    }

    @Override
    protected void onInflate() {
        bindLayout();
        applyTheme(mDialogContent);
        buildColorSelector();
        loadAdapter();
        setupRealTimeListeners();
    }

    @Override
    protected void onDestroy() {
        mColorSelector.disappear(true);
    }

    private void buildColorSelector() {
        mColorSelector = new ColorSelector(mParent.getContext(), mParent, null);
    }

    /**
     * Slide the layout into the visible screen area
     */
    public void appearColor(boolean fromRight, int color) {
        mColorSelector.show(fromRight, color == -1 ? Color.WHITE : color);
    }

    /**
     * Slide out the layout
     */
    public void disappearColor() {
        mColorSelector.disappear(false);
    }

    /**
     * Slide out the first visible layer.
     *
     * @return True if the last layer is disappearing
     */
    public boolean disappearLayer() {
        if (mColorSelector.isDisplaying()) {
            disappearColor();
            return false;
        } else {
            disappear(false);
            return true;
        }
    }

    /**
     * Switch the panels position if needed
     */
    public void adaptPanelPosition() {
        if (mDisplaying) {
            boolean isAtRight = mCurrentlyEditedButton.getControlView().getX() + mCurrentlyEditedButton.getControlView().getWidth() / 2f < currentDisplayMetrics.widthPixels / 2f;
            appear(isAtRight);
            if (mColorSelector.isDisplaying()) {
                Tools.runOnUiThread(() -> appearColor(isAtRight, mCurrentlyEditedButton.getProperties().bgColor));
            }
        }
    }

    public static void setPercentageText(TextView textView, int progress) {
        textView.setText(textView.getContext().getString(R.string.percent_format, progress));
    }

    /* LOADING VALUES */

    private void updateKeybindActionButton(String label, String actionId, int boundKey) {
        if (mKeybindActionButton == null) return;
        android.view.ViewGroup vg = (mKeybindActionButton instanceof android.view.ViewGroup) ? (android.view.ViewGroup) mKeybindActionButton : null;
        if (vg == null) return;
        // Find the inner TextView of the button row and update its label.
        for (int i = 0; i < vg.getChildCount(); i++) {
            android.view.View c = vg.getChildAt(i);
            if (c instanceof android.widget.TextView) {
                String text = (label == null || label.trim().isEmpty()) ? "Pick keybind action" : label;
                if (actionId != null && !actionId.trim().isEmpty()) {
                    text = text + " (" + actionId + ")";
                }
                if (boundKey > 0) {
                    text = text + "  Bound key: " + boundKey;
                }
                ((android.widget.TextView) c).setText(text);
            }
        }
    }

    /**
     * Load values for basic control data
     */
    public void loadValues(ControlData data) {
        setDefaultVisibilitySetting();
        mOrientationTextView.setVisibility(GONE);
        mOrientationSpinner.setVisibility(GONE);
        mForwardLockSwitch.setVisibility(GONE);
        mAbsoluteTrackingSwitch.setVisibility(GONE);

        mNameEditText.setText(data.name);
        mWidthEditText.setText(String.valueOf(data.getWidth()));
        mHeightEditText.setText(String.valueOf(data.getHeight()));

        mAlphaSeekbar.setProgress((int) (data.opacity * 100));
        mStrokeWidthSeekbar.setProgress((int) data.strokeWidth * 10);
        mCornerRadiusSeekbar.setProgress((int) data.cornerRadius);

        setPercentageText(mAlphaPercentTextView, (int) (data.opacity * 100));
        setPercentageText(mStrokePercentTextView, (int) data.strokeWidth * 10);
        setPercentageText(mCornerRadiusPercentTextView, (int) data.cornerRadius);

        mToggleSwitch.setChecked(data.isToggle);
        mPassthroughSwitch.setChecked(data.passThruEnabled);
        mSwipeableSwitch.setChecked(data.isSwipeable);

        mDisplayInGameCheckbox.setChecked(data.displayInGame);
        mDisplayInMenuCheckbox.setChecked(data.displayInMenu);

        updateIconPreview(data.icon);

        if (data.keycodes == null || data.keycodes.length < 4) {
            int[] inflated = new int[]{LwjglGlfwKeycode.GLFW_KEY_UNKNOWN, LwjglGlfwKeycode.GLFW_KEY_UNKNOWN, LwjglGlfwKeycode.GLFW_KEY_UNKNOWN, LwjglGlfwKeycode.GLFW_KEY_UNKNOWN};
            if (data.keycodes != null) System.arraycopy(data.keycodes, 0, inflated, 0, Math.min(data.keycodes.length, 4));
            data.keycodes = inflated;
        }
        for (int i = 0; i < data.keycodes.length; i++) {
            if (data.keycodes[i] < 0) {
                mKeycodeSpinners[i].setSelection(data.keycodes[i] + mSpecialArray.size());
            } else {
                mKeycodeSpinners[i].setSelection(EfficientAndroidLWJGLKeycode.getIndexByValue(data.keycodes[i]) + mSpecialArray.size());
            }
        }
        if (data.keybindAction != null && !data.keybindAction.trim().isEmpty()) {
            updateKeybindActionButton(data.name, data.keybindAction, 0);
        } else {
            updateKeybindActionButton("Pick keybind action", null, 0);
        }
    }

    /**
     * Load values for extended control data
     */
    public void loadValues(ControlDrawerData data) {
        loadValues(data.properties);

        mOrientationSpinner.setSelection(
                ControlDrawerData.orientationToInt(data.orientation));

        mMappingTextView.setVisibility(GONE);
        for (int i = 0; i < mKeycodeSpinners.length; i++) {
            mKeycodeSpinners[i].setVisibility(GONE);
            mKeycodeTextviews[i].setVisibility(GONE);
        }

        mOrientationTextView.setVisibility(VISIBLE);
        mOrientationSpinner.setVisibility(VISIBLE);

        mSwipeableSwitch.setVisibility(View.GONE);
        mPassthroughSwitch.setVisibility(View.GONE);
        mToggleSwitch.setVisibility(View.GONE);
    }

    /**
     * Load values for the joystick
     */
    public void loadJoystickValues(ControlJoystickData data) {
        loadValues(data);

        mMappingTextView.setVisibility(GONE);
        for (int i = 0; i < mKeycodeSpinners.length; i++) {
            mKeycodeSpinners[i].setVisibility(GONE);
            mKeycodeTextviews[i].setVisibility(GONE);
        }

        mNameTextView.setVisibility(GONE);
        mNameEditText.setVisibility(GONE);

        mCornerRadiusTextView.setVisibility(GONE);
        mCornerRadiusSeekbar.setVisibility(GONE);
        mCornerRadiusPercentTextView.setVisibility(GONE);

        mSwipeableSwitch.setVisibility(View.GONE);
        mPassthroughSwitch.setVisibility(View.GONE);
        mToggleSwitch.setVisibility(View.GONE);

        mForwardLockSwitch.setVisibility(VISIBLE);
        mForwardLockSwitch.setChecked(data.forwardLock);

        mAbsoluteTrackingSwitch.setVisibility(VISIBLE);
        mAbsoluteTrackingSwitch.setChecked(data.absolute);
    }

    /**
     * Load values for sub buttons
     */
    public void loadSubButtonValues(ControlData data, ControlDrawerData.Orientation drawerOrientation) {
        loadValues(data);

        // Size linked to the parent drawer depending on the drawer settings
        if(drawerOrientation != ControlDrawerData.Orientation.FREE){
            mSizeTextview.setVisibility(GONE);
            mSizeXTextView.setVisibility(GONE);
            mWidthEditText.setVisibility(GONE);
            mHeightEditText.setVisibility(GONE);
        }

        // No conditional, already depends on the parent drawer visibility
        mVisibilityTextView.setVisibility(GONE);
        mDisplayInMenuCheckbox.setVisibility(GONE);
        mDisplayInGameCheckbox.setVisibility(GONE);
    }

    private void loadAdapter() {
        //Initialize adapter for keycodes
        mAdapter = new ArrayAdapter<>(mDialogContent.getContext(), R.layout.item_centered_textview);
        mSpecialArray = ControlData.buildSpecialButtonArray();

        mAdapter.addAll(mSpecialArray);
        mAdapter.addAll(EfficientAndroidLWJGLKeycode.generateKeyName());
        mAdapter.setDropDownViewResource(android.R.layout.simple_list_item_single_choice);

        for (Spinner spinner : mKeycodeSpinners) {
            spinner.setAdapter(mAdapter);
        }

        // Orientation spinner
        ArrayAdapter<ControlDrawerData.Orientation> adapter = new ArrayAdapter<>(mDialogContent.getContext(), android.R.layout.simple_spinner_item);
        adapter.addAll(ControlDrawerData.getOrientations());
        adapter.setDropDownViewResource(android.R.layout.simple_list_item_single_choice);

        mOrientationSpinner.setAdapter(adapter);
    }

    private void setDefaultVisibilitySetting() {
        for (int i = 0; i < ((ViewGroup)mDialogContent).getChildCount(); ++i) {
            ((ViewGroup)mDialogContent).getChildAt(i).setVisibility(VISIBLE);
        }
        for(Spinner s : mKeycodeSpinners) {
            s.setVisibility(View.INVISIBLE);
        }
    }

    private void bindLayout() {
        mNameEditText = mDialogContent.findViewById(R.id.editName_editText);
        mWidthEditText = mDialogContent.findViewById(R.id.editSize_editTextX);
        mHeightEditText = mDialogContent.findViewById(R.id.editSize_editTextY);
        mToggleSwitch = mDialogContent.findViewById(R.id.checkboxToggle);
        mPassthroughSwitch = mDialogContent.findViewById(R.id.checkboxPassThrough);
        mSwipeableSwitch = mDialogContent.findViewById(R.id.checkboxSwipeable);
        mForwardLockSwitch = mDialogContent.findViewById(R.id.checkboxForwardLock);
        mAbsoluteTrackingSwitch = mDialogContent.findViewById(R.id.checkboxAbsoluteFingerTracking);
        mKeycodeSpinners[0] = mDialogContent.findViewById(R.id.editMapping_spinner_1);
        mKeycodeSpinners[1] = mDialogContent.findViewById(R.id.editMapping_spinner_2);
        mKeycodeSpinners[2] = mDialogContent.findViewById(R.id.editMapping_spinner_3);
        mKeycodeSpinners[3] = mDialogContent.findViewById(R.id.editMapping_spinner_4);
        mKeycodeTextviews[0] = mDialogContent.findViewById(R.id.mapping_1_textview);
        mKeycodeTextviews[1] = mDialogContent.findViewById(R.id.mapping_2_textview);
        mKeycodeTextviews[2] = mDialogContent.findViewById(R.id.mapping_3_textview);
        mKeycodeTextviews[3] = mDialogContent.findViewById(R.id.mapping_4_textview);
        mOrientationSpinner = mDialogContent.findViewById(R.id.editOrientation_spinner);
        mStrokeWidthSeekbar = mDialogContent.findViewById(R.id.editStrokeWidth_seekbar);
        mCornerRadiusSeekbar = mDialogContent.findViewById(R.id.editCornerRadius_seekbar);
        mAlphaSeekbar = mDialogContent.findViewById(R.id.editButtonOpacity_seekbar);
        mSelectBackgroundColor = mDialogContent.findViewById(R.id.editBackgroundColor_textView);
        mSelectStrokeColor = mDialogContent.findViewById(R.id.editStrokeColor_textView);
        mStrokePercentTextView = mDialogContent.findViewById(R.id.editStrokeWidth_textView_percent);
        mAlphaPercentTextView = mDialogContent.findViewById(R.id.editButtonOpacity_textView_percent);
        mCornerRadiusPercentTextView = mDialogContent.findViewById(R.id.editCornerRadius_textView_percent);
        mDisplayInGameCheckbox = mDialogContent.findViewById(R.id.visibility_game_checkbox);
        mDisplayInMenuCheckbox = mDialogContent.findViewById(R.id.visibility_menu_checkbox);
        mIconPickerButton = mDialogContent.findViewById(R.id.editIcon_button);
        mIconPreview = mDialogContent.findViewById(R.id.editIcon_preview);
        if (mIconPickerButton != null) mIconPickerButton.setOnClickListener(v -> showIconPicker());
        mKeybindActionButton = mDialogContent.findViewById(R.id.editKeybindAction_button);
        if (mKeybindActionButton != null) mKeybindActionButton.setOnClickListener(v -> showKeybindActionPicker());
        android.view.View debugBtn = mDialogContent.findViewById(R.id.editKeybindDebug_button);
        if (debugBtn != null) debugBtn.setOnClickListener(v -> KeybindActionScanner.showDebugDialog(mDialogContent.getContext()));

        //Decorative stuff
        mMappingTextView = mDialogContent.findViewById(R.id.editMapping_textView);
        mOrientationTextView = mDialogContent.findViewById(R.id.editOrientation_textView);
        mNameTextView = mDialogContent.findViewById(R.id.editName_textView);
        mCornerRadiusTextView = mDialogContent.findViewById(R.id.editCornerRadius_textView);
        mVisibilityTextView = mDialogContent.findViewById(R.id.visibility_textview);
        mSizeTextview = mDialogContent.findViewById(R.id.editSize_textView);
        mSizeXTextView = mDialogContent.findViewById(R.id.editSize_x_textView);
    }

    /**
     * A long function linking all the displayed data on the popup and,
     * the currently edited mCurrentlyEditedButton
     * @noinspection SuspiciousNameCombination
     */
    private void setupRealTimeListeners() {
        mNameEditText.addTextChangedListener((SimpleTextWatcher) s -> {
            if (internalChanges) return;

            mCurrentlyEditedButton.getProperties().name = s.toString();

            // Cheap and unoptimized, doesn't break the abstraction layer
            mCurrentlyEditedButton.setProperties(mCurrentlyEditedButton.getProperties(), false);
        });

        mWidthEditText.addTextChangedListener((SimpleTextWatcher) s -> {
            if (internalChanges) return;

            float width = safeParseFloat(s.toString());
            if (width >= 0) {
                mCurrentlyEditedButton.getProperties().setWidth(width);
                if (mCurrentlyEditedButton.getProperties() instanceof ControlJoystickData) {
                    // Joysticks are square
                     mCurrentlyEditedButton.getProperties().setHeight(width);
                }
                mCurrentlyEditedButton.updateProperties();
            }
        });

        mHeightEditText.addTextChangedListener((SimpleTextWatcher) s -> {
            if (internalChanges) return;

            float height = safeParseFloat(s.toString());
            if (height >= 0) {
                mCurrentlyEditedButton.getProperties().setHeight(height);
                if (mCurrentlyEditedButton.getProperties() instanceof ControlJoystickData) {
                    // Joysticks are square
                    mCurrentlyEditedButton.getProperties().setWidth(height);
                }
                mCurrentlyEditedButton.updateProperties();
            }
        });

        mSwipeableSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (internalChanges) return;
            mCurrentlyEditedButton.getProperties().isSwipeable = isChecked;
        });
        mToggleSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (internalChanges) return;
            mCurrentlyEditedButton.getProperties().isToggle = isChecked;
        });
        mPassthroughSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (internalChanges) return;
            mCurrentlyEditedButton.getProperties().passThruEnabled = isChecked;
        });
        mForwardLockSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (internalChanges) return;
            if(mCurrentlyEditedButton.getProperties() instanceof ControlJoystickData){
                ((ControlJoystickData) mCurrentlyEditedButton.getProperties()).forwardLock = isChecked;
            }
        });
        mAbsoluteTrackingSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (internalChanges) return;
            if(mCurrentlyEditedButton.getProperties() instanceof ControlJoystickData){
                ((ControlJoystickData) mCurrentlyEditedButton.getProperties()).absolute = isChecked;
            }
        });

        mAlphaSeekbar.setOnSeekBarChangeListener((SimpleSeekBarListener) (seekBar, progress, fromUser) -> {
            if (internalChanges) return;
            mCurrentlyEditedButton.getProperties().opacity = mAlphaSeekbar.getProgress() / 100f;
            mCurrentlyEditedButton.getControlView().setAlpha(mAlphaSeekbar.getProgress() / 100f);
            setPercentageText(mAlphaPercentTextView, progress);
        });

        mStrokeWidthSeekbar.setOnSeekBarChangeListener((SimpleSeekBarListener) (seekBar, progress, fromUser) -> {
            if (internalChanges) return;
            mCurrentlyEditedButton.getProperties().strokeWidth = mStrokeWidthSeekbar.getProgress() / 10F;
            mCurrentlyEditedButton.setBackground();
            setPercentageText(mStrokePercentTextView, progress);
        });

        mCornerRadiusSeekbar.setOnSeekBarChangeListener((SimpleSeekBarListener) (seekBar, progress, fromUser) -> {
            if (internalChanges) return;
            mCurrentlyEditedButton.getProperties().cornerRadius = mCornerRadiusSeekbar.getProgress();
            mCurrentlyEditedButton.setBackground();
            setPercentageText(mCornerRadiusPercentTextView, progress);
        });


        for (int i = 0; i < mKeycodeSpinners.length; ++i) {
            int finalI = i;
            mKeycodeTextviews[i].setOnClickListener(v -> mKeycodeSpinners[finalI].performClick());

            mKeycodeSpinners[i].setOnItemSelectedListener((SimpleItemSelectedListener) (parent, view, position, id) -> {
                // Side note, spinner listeners are fired later than all the other ones.
                // Meaning the internalChanges bool is useless here.
                if (mCurrentlyEditedButton == null) return;
                ControlData props = mCurrentlyEditedButton.getProperties();
                if (props == null) return;
                if (props.keycodes == null || props.keycodes.length <= finalI) {
                    int[] inflated = new int[]{LwjglGlfwKeycode.GLFW_KEY_UNKNOWN, LwjglGlfwKeycode.GLFW_KEY_UNKNOWN, LwjglGlfwKeycode.GLFW_KEY_UNKNOWN, LwjglGlfwKeycode.GLFW_KEY_UNKNOWN};
                    if (props.keycodes != null) System.arraycopy(props.keycodes, 0, inflated, 0, Math.min(props.keycodes.length, 4));
                    props.keycodes = inflated;
                }
                int specialSize = (mSpecialArray == null) ? 0 : mSpecialArray.size();
                int selectedPos = mKeycodeSpinners[finalI].getSelectedItemPosition();
                if (selectedPos < 0) return;
                if (selectedPos < specialSize) {
                    props.keycodes[finalI] = selectedPos - specialSize;
                } else {
                    int idx = selectedPos - specialSize;
                    try {
                        props.keycodes[finalI] = EfficientAndroidLWJGLKeycode.getValueByIndex(idx);
                    } catch (Throwable ignored) {
                        props.keycodes[finalI] = 0;
                    }
                }
                Object sel = mKeycodeSpinners[finalI].getSelectedItem();
                if (mKeycodeTextviews[finalI] != null) {
                    mKeycodeTextviews[finalI].setText(sel == null ? "" : String.valueOf(sel));
                }
            });
        }


        mOrientationSpinner.setOnItemSelectedListener((SimpleItemSelectedListener) (parent, view, position, id) -> {
            // Side note, spinner listeners are fired later than all the other ones.
            // Meaning the internalChanges bool is useless here.

            if (mCurrentlyEditedButton instanceof ControlDrawer) {
                ((ControlDrawer) mCurrentlyEditedButton).drawerData.orientation = ControlDrawerData.intToOrientation(mOrientationSpinner.getSelectedItemPosition());
                ((ControlDrawer) mCurrentlyEditedButton).syncButtons();
            }
        });

        mDisplayInGameCheckbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (internalChanges) return;
            mCurrentlyEditedButton.getProperties().displayInGame = isChecked;
        });

        mDisplayInMenuCheckbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (internalChanges) return;
            mCurrentlyEditedButton.getProperties().displayInMenu = isChecked;
        });

        mSelectStrokeColor.setOnClickListener(v -> {
            mColorSelector.setAlphaEnabled(false);
            mColorSelector.setColorSelectionListener(color -> {
                mCurrentlyEditedButton.getProperties().strokeColor = color;
                mCurrentlyEditedButton.setBackground();
            });
            appearColor(isAtRight(), mCurrentlyEditedButton.getProperties().strokeColor);
        });

        mSelectBackgroundColor.setOnClickListener(v -> {
            mColorSelector.setAlphaEnabled(true);
            mColorSelector.setColorSelectionListener(color -> {
                mCurrentlyEditedButton.getProperties().bgColor = color;
                mCurrentlyEditedButton.setBackground();
            });
            appearColor(isAtRight(), mCurrentlyEditedButton.getProperties().bgColor);
        });
    }

    private void updateIconPreview(String icon) {
        if (mIconPreview == null) return;
        if (icon == null || icon.isEmpty()) {
            mIconPreview.setImageDrawable(null);
            return;
        }
        int resId = mIconPreview.getContext().getResources().getIdentifier("ic_btn_" + icon, "drawable", mIconPreview.getContext().getPackageName());
        if (resId != 0) {
            try {
                mIconPreview.setImageResource(resId);
            } catch (Throwable ignored) {
            }
        }
    }

    private void showIconPicker() {
        Context context = mDialogContent.getContext();
        String current = "";
        if (mCurrentlyEditedButton != null && mCurrentlyEditedButton.getProperties().icon != null) {
            current = mCurrentlyEditedButton.getProperties().icon;
        }
        final List<String> allNames = new ArrayList<>(Arrays.asList(ControlData.BUTTON_ICON_NAMES));
        final List<String> filtered = new ArrayList<>(allNames);
        final String currentIcon = current;

        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) Tools.dpToPx(8);
        container.setPadding(pad, pad, pad, pad);

        EditText search = new EditText(context);
        search.setHint("Search icons");
        container.addView(search, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        GridView grid = new GridView(context);
        grid.setNumColumns(4);
        grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
        grid.setVerticalSpacing((int) Tools.dpToPx(8));
        grid.setHorizontalSpacing((int) Tools.dpToPx(8));
        container.addView(grid, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, (int) Tools.dpToPx(360)));

        BaseAdapter adapter = new BaseAdapter() {
            @Override
            public int getCount() {
                return filtered.size() + 1;
            }

            @Override
            public Object getItem(int position) {
                return position == 0 ? "" : filtered.get(position - 1);
            }

            @Override
            public long getItemId(int position) {
                return position;
            }

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                LinearLayout tile = new LinearLayout(context);
                tile.setOrientation(LinearLayout.VERTICAL);
                tile.setGravity(android.view.Gravity.CENTER);
                int tilePad = (int) Tools.dpToPx(4);
                tile.setPadding(tilePad, tilePad, tilePad, tilePad);

                ImageView imageView = new ImageView(context);
                int iconSize = (int) Tools.dpToPx(40);
                LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(iconSize, iconSize);
                imageView.setLayoutParams(imageParams);
                imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);

                TextView label = new TextView(context);
                label.setTextSize(9f);
                label.setGravity(android.view.Gravity.CENTER);

                if (position == 0) {
                    imageView.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
                    label.setText("No icon");
                } else {
                    String name = filtered.get(position - 1);
                    int resId = context.getResources().getIdentifier("ic_btn_" + name, "drawable", context.getPackageName());
                    if (resId != 0) {
                        try {
                            Drawable drawable = context.getResources().getDrawable(resId, context.getTheme());
                            imageView.setImageDrawable(drawable);
                        } catch (Throwable ignored) {
                        }
                    }
                    label.setText(ControlData.getButtonIconLabel(name));
                }

                String tileName = position == 0 ? "" : filtered.get(position - 1);
                if (tileName.equals(currentIcon)) {
                    tile.setBackgroundColor(0x663DDC84);
                }

                tile.addView(imageView);
                tile.addView(label);
                return tile;
            }
        };
        grid.setAdapter(adapter);

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle("Button icon")
                .setView(container)
                .setNegativeButton(android.R.string.cancel, null)
                .create();

        grid.setOnItemClickListener((parent, view, position, id) -> {
            String selected = position == 0 ? "" : filtered.get(position - 1);
            if (mCurrentlyEditedButton != null) {
                mCurrentlyEditedButton.getProperties().icon = selected;
                updateIconPreview(selected);
                mCurrentlyEditedButton.getControlView().invalidate();
                mCurrentlyEditedButton.setProperties(mCurrentlyEditedButton.getProperties(), false);
            }
            dialog.dismiss();
        });

        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
                String query = s.toString().toLowerCase();
                filtered.clear();
                for (String name : allNames) {
                    String searchName = name.toLowerCase();
                    String searchLabel = ControlData.getButtonIconLabel(name).toLowerCase();
                    if (query.isEmpty() || searchName.contains(query) || searchLabel.contains(query)) {
                        filtered.add(name);
                    }
                }
                adapter.notifyDataSetChanged();
            }
        });

        dialog.show();
    }

    private void applyTheme(View view) {
        if (view instanceof TextView && !(view instanceof EditText)) {
            ((TextView) view).setTextColor(0xFFFFFFFF);
        } else if (view instanceof EditText) {
            EditText et = (EditText) view;
            et.setTextColor(0xFFFFFFFF);
            et.setHintTextColor(0xFFB2B2B2);
            et.setBackgroundResource(R.drawable.launcher_pref_card);
        } else if (view instanceof Switch) {
            Switch sw = (Switch) view;
            sw.setTextColor(0xFFFFFFFF);
            sw.setThumbTintList(android.content.res.ColorStateList.valueOf(0xFF62C13C));
            sw.setTrackTintList(android.content.res.ColorStateList.valueOf(0xFF4D4D4D));
        } else if (view instanceof CheckBox) {
            CheckBox cb = (CheckBox) view;
            cb.setTextColor(0xFFFFFFFF);
            cb.setButtonTintList(android.content.res.ColorStateList.valueOf(0xFF62C13C));
        } else if (view instanceof SeekBar) {
            SeekBar sb = (SeekBar) view;
            sb.setThumbTintList(android.content.res.ColorStateList.valueOf(0xFF62C13C));
            sb.setProgressTintList(android.content.res.ColorStateList.valueOf(0xFF62C13C));
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                applyTheme(vg.getChildAt(i));
            }
        }
    }

    private float safeParseFloat(String string) {
        float out = -1; // -1
        try {
            out = Float.parseFloat(string);
        } catch (NumberFormatException e) {
            Log.e("EditControlPopup", e.toString());
        }
        return out;
    }

    private void showKeybindActionPicker() {
        if (mCurrentlyEditedButton == null) return;
        android.content.Context context = mDialogContent.getContext();
        android.widget.LinearLayout container = new android.widget.LinearLayout(context);
        container.setOrientation(android.widget.LinearLayout.VERTICAL);
        int pad = (int) Tools.dpToPx(10);
        container.setPadding(pad, pad, pad, pad);

        final android.widget.TextView statusText = new android.widget.TextView(context);
        statusText.setText("Scanning mods...");
        statusText.setTextColor(0xFFB2B2B2);
        statusText.setTextSize(12f);
        container.addView(statusText);

        final EditText search = new EditText(context);
        search.setHint("Search actions or categories");
        search.setTextColor(0xFFFFFFFF);
        search.setHintTextColor(0xFFB2B2B2);
        search.setBackgroundResource(R.drawable.launcher_pref_card);
        int sp = (int) Tools.dpToPx(8);
        search.setPadding(sp, sp, sp, sp);
        container.addView(search, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        final android.widget.ListView listView = new android.widget.ListView(context);
        listView.setDivider(null);
        listView.setDividerHeight((int) Tools.dpToPx(4));
        int rowPad = (int) Tools.dpToPx(4);
        listView.setPadding(0, rowPad, 0, rowPad);
        listView.setClipToPadding(false);
        int listHeight = Math.max((int) Tools.dpToPx(240),
                Math.min((int) Tools.dpToPx(620), (int) (Tools.currentDisplayMetrics.heightPixels * 0.50f)));
        container.addView(listView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, listHeight));

        final java.util.List<KeybindActionScanner.Action> actions = new java.util.ArrayList<>();
        final java.util.List<Object> rows = new java.util.ArrayList<>();

        android.widget.BaseAdapter adapter = new android.widget.BaseAdapter() {
            private static final int TYPE_HEADER = 0;
            private static final int TYPE_ACTION = 1;

            @Override public int getViewTypeCount() { return 2; }
            @Override public int getItemViewType(int position) {
                return rows.get(position) instanceof String ? TYPE_HEADER : TYPE_ACTION;
            }
            @Override public int getCount() { return rows.size(); }
            @Override public Object getItem(int position) { return rows.get(position); }
            @Override public long getItemId(int position) { return position; }

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                Object item = rows.get(position);
                if (item instanceof String) {
                    TextView tv;
                    if (convertView == null) {
                        tv = (TextView) android.view.LayoutInflater.from(context).inflate(R.layout.item_keybind_section, parent, false);
                    } else {
                        tv = (TextView) convertView;
                    }
                    tv.setText((String) item);
                    return tv;
                }
                KeybindActionScanner.Action a = (KeybindActionScanner.Action) item;
                View view = convertView;
                if (view == null) {
                    view = android.view.LayoutInflater.from(context).inflate(R.layout.item_keybind_action, parent, false);
                }
                TextView avatar = view.findViewById(R.id.keybind_avatar);
                TextView label = view.findViewById(R.id.keybind_label);
                TextView subtitle = view.findViewById(R.id.keybind_subtitle);
                TextView bound = view.findViewById(R.id.keybind_bound);
                label.setText(a.label == null ? a.id : a.label);
                String sub = (a.source == null || a.source.trim().isEmpty()) ? "Mod" : a.source;
                if (a.boundKey > 0) sub = sub + "  •  Bound key: " + a.boundKey;
                subtitle.setText(sub);
                String first = (a.label == null || a.label.isEmpty()) ? "?" : String.valueOf(Character.toUpperCase(a.label.charAt(0)));
                avatar.setText(first);
                bound.setText(a.boundKey > 0 ? String.valueOf(a.boundKey) : "");
                return view;
            }
        };
        listView.setAdapter(adapter);

        final Runnable[] rebuildHolder = new Runnable[1];
        rebuildHolder[0] = () -> {
            String q = search.getText().toString().trim().toLowerCase();
            rows.clear();
            java.util.Map<String, java.util.List<KeybindActionScanner.Action>> groups = new java.util.LinkedHashMap<>();
            for (KeybindActionScanner.Action a : actions) {
                String label = a.label == null ? "" : a.label.toLowerCase();
                String cat = a.category == null ? "" : a.category.toLowerCase();
                String id = a.id == null ? "" : a.id.toLowerCase();
                String src = a.source == null ? "" : a.source.toLowerCase();
                if (!q.isEmpty() && !label.contains(q) && !cat.contains(q) && !id.contains(q) && !src.contains(q)) {
                    continue;
                }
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
                rows.add(cat);
                rows.addAll(list);
            }
            adapter.notifyDataSetChanged();
        };

        search.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(android.text.Editable s) { rebuildHolder[0].run(); }
        });

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle("Pick keybind action")
                .setView(container)
                .setNegativeButton(android.R.string.cancel, null)
                .create();

        listView.setOnItemClickListener((parent, view, position, id) -> {
            if (position < 0 || position >= rows.size()) return;
            Object item = rows.get(position);
            if (!(item instanceof KeybindActionScanner.Action)) return;
            KeybindActionScanner.Action action = (KeybindActionScanner.Action) item;
            android.content.Context ctx = mDialogContent.getContext();
            int key = KeybindActionScanner.ensureActionBinding(action.id, mCurrentlyEditedButton == null ? null : mCurrentlyEditedButton.getProperties(), ctx, true);
            if (mCurrentlyEditedButton != null) {
                mCurrentlyEditedButton.getProperties().name = action.label;
                mCurrentlyEditedButton.getProperties().keybindAction = action.id;
                mCurrentlyEditedButton.getProperties().keycodes = new int[]{LwjglGlfwKeycode.GLFW_KEY_UNKNOWN, LwjglGlfwKeycode.GLFW_KEY_UNKNOWN, LwjglGlfwKeycode.GLFW_KEY_UNKNOWN, LwjglGlfwKeycode.GLFW_KEY_UNKNOWN};
                action.boundKey = key;
                if (mNameEditText != null) mNameEditText.setText(action.label);
                updateKeybindActionButton(action.label, action.id, key);
                mCurrentlyEditedButton.setProperties(mCurrentlyEditedButton.getProperties(), false);
                mCurrentlyEditedButton.getControlView().invalidate();
            }
            dialog.dismiss();
        });

        dialog.show();

        // Keep the picker tall enough to browse many actions, but never full-screen.
        android.view.Window window = dialog.getWindow();
        if (window != null) {
            int width = Math.min((int) (Tools.currentDisplayMetrics.widthPixels * 0.92f),
                    (int) Tools.dpToPx(560));
            int height = Math.min((int) (Tools.currentDisplayMetrics.heightPixels * 0.72f),
                    (int) Tools.dpToPx(760));
            height = Math.max(height, (int) Tools.dpToPx(420));
            window.setLayout(width, height);
        }

        // Scan on a background thread so big jars do not block the UI.
        PojavApplication.sExecutorService.execute(() -> {
            final java.util.List<KeybindActionScanner.Action> result = KeybindActionScanner.scanActions(context);
            final int jars = KeybindActionScanner.lastJarsScanned;
            final int mods = KeybindActionScanner.lastModsWithActions;
            Tools.runOnUiThread(() -> {
                if (!dialog.isShowing()) return;
                actions.clear();
                actions.addAll(result);
                rebuildHolder[0].run();
                statusText.setText(result.size() + " actions from " + mods + " mods (" + jars + " jars scanned)");
                if (result.isEmpty()) statusText.setText("No actions found");
            });
        });
    }

    public void setCurrentlyEditedButton(ControlInterface button) {
        if (mCurrentlyEditedButton != null)
            mCurrentlyEditedButton.getControlView().removeOnLayoutChangeListener(mLayoutChangedListener);
        mCurrentlyEditedButton = button;
        mCurrentlyEditedButton.getControlView().addOnLayoutChangeListener(mLayoutChangedListener);
    }

}
