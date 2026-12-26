package net.kdt.pojavlaunch.customcontrols.buttons;

import static net.kdt.pojavlaunch.LwjglGlfwKeycode.GLFW_KEY_UNKNOWN;
import static org.lwjgl.glfw.CallbackBridge.sendKeyPress;
import static org.lwjgl.glfw.CallbackBridge.sendMouseButton;

import android.annotation.SuppressLint;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.Paint;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import net.kdt.pojavlaunch.EfficientAndroidLWJGLKeycode;
import net.kdt.pojavlaunch.LwjglGlfwKeycode;
import net.kdt.pojavlaunch.MainActivity;
import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.customcontrols.ControlData;
import net.kdt.pojavlaunch.customcontrols.ControlLayout;
import net.kdt.pojavlaunch.MinecraftGLSurface;
import net.kdt.pojavlaunch.customcontrols.KeybindActionScanner;
import net.kdt.pojavlaunch.customcontrols.ControlTheme;
import net.kdt.pojavlaunch.customcontrols.handleview.EditControlSideDialog;
import net.kdt.pojavlaunch.prefs.LauncherPreferences;

import org.lwjgl.glfw.CallbackBridge;

@SuppressLint({"ViewConstructor", "AppCompatCustomView"})
public class ControlButton extends TextView implements ControlInterface {
    private final Paint mRectPaint = new Paint();
    protected ControlData mProperties;
    private Drawable mIconDrawable;
    private String mLoadedIcon = "";
    private final ControlLayout mControlLayout;

    /* Cache value from the ControlData radius for drawing purposes */
    private float mComputedRadius;

    protected boolean mIsToggled = false;
    protected boolean mIsPointerOutOfBounds = false;
    private int mActivePointerId = MotionEvent.INVALID_POINTER_ID;

    public ControlButton(ControlLayout layout, ControlData properties) {
        super(layout.getContext());
        mControlLayout = layout;
        setGravity(Gravity.CENTER);
        setAllCaps(LauncherPreferences.PREF_BUTTON_ALL_CAPS);
        setTextColor(Color.WHITE);
        setPadding(4, 4, 4, 4);
        setTextSize(14); // Nullify the default size setting
        setOutlineProvider(null); // Disable shadow casting, removing one drawing pass

        //setOnLongClickListener(this);

        //When a button is created, the width/height has yet to be processed to fit the scaling.
        setProperties(preProcessProperties(properties, layout));

        injectBehaviors();
    }

    @Override
    public View getControlView() {return this;}

    public ControlData getProperties() {
        return mProperties;
    }

    public void setProperties(ControlData properties, boolean changePos) {
        mProperties = properties;
        ControlInterface.super.setProperties(properties, changePos);
        updateIconDrawable();
        mComputedRadius = ControlInterface.super.computeCornerRadius(mProperties.cornerRadius);

        if (mProperties.isToggle) {
            //For the toggle layer
            final TypedValue value = new TypedValue();
            getContext().getTheme().resolveAttribute(R.attr.colorAccent, value, true);
            mRectPaint.setColor(value.data);
            mRectPaint.setAlpha(128);
        } else {
            mRectPaint.setColor(Color.WHITE);
            mRectPaint.setAlpha(60);
        }

        setText(properties.name);
        setContentDescription(properties.name);
        if (mIconDrawable != null) {
            // The whole button is the chosen icon: no label, no card behind it.
            setText("");
            setGravity(Gravity.CENTER);
            setPadding(0, 0, 0, 0);
            setMaxLines(1);
            setEllipsize(null);
            setBackground(null);
            if (mProperties.isToggle) {
                mRectPaint.setColor(0xFF2E7D32);
                mRectPaint.setAlpha(120);
            } else {
                mRectPaint.setColor(Color.WHITE);
                mRectPaint.setAlpha(70);
            }
        } else if (ControlTheme.isThemed()) {
            setGravity(Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM);
            setPadding(2, 2, 2, (int) Tools.dpToPx(4));
            setTextSize(TypedValue.COMPLEX_UNIT_PX, Tools.dpToPx(9));
            setMaxLines(1);
            setEllipsize(android.text.TextUtils.TruncateAt.END);
            if (mProperties.isToggle) {
                mRectPaint.setColor(0xFF2E7D32);
                mRectPaint.setAlpha(120);
            } else {
                mRectPaint.setColor(Color.WHITE);
                mRectPaint.setAlpha(70);
            }
        } else if (mIconDrawable != null) {
            setGravity(Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM);
            setPadding(2, 2, 2, (int) Tools.dpToPx(4));
            setMaxLines(1);
            setEllipsize(android.text.TextUtils.TruncateAt.END);
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        } else {
            setGravity(Gravity.CENTER);
            setPadding(4, 4, 4, 4);
            setMaxLines(Integer.MAX_VALUE);
            setEllipsize(null);
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        }
    }

    private void updateIconDrawable() {
        mIconDrawable = null;
        mLoadedIcon = mProperties == null || mProperties.icon == null ? "" : mProperties.icon;
        if (mLoadedIcon.isEmpty()) return;
        int resId = getResources().getIdentifier("ic_btn_" + mLoadedIcon, "drawable", getContext().getPackageName());
        if (resId == 0) return;
        try {
            mIconDrawable = getResources().getDrawable(resId, getContext().getTheme()).mutate();
        } catch (Throwable ignored) {
            mIconDrawable = null;
        }
    }

    private void drawChosenIcon(Canvas canvas) {
        if (mIconDrawable == null || getWidth() <= 0 || getHeight() <= 0) return;
        int intrinsicWidth = mIconDrawable.getIntrinsicWidth();
        int intrinsicHeight = mIconDrawable.getIntrinsicHeight();
        if (intrinsicWidth <= 0) intrinsicWidth = 1;
        if (intrinsicHeight <= 0) intrinsicHeight = 1;
        // Keep the icon's own shape: fit it inside the button and center it.
        float scale = Math.min(getWidth() / (float) intrinsicWidth, getHeight() / (float) intrinsicHeight);
        int drawWidth = Math.max(1, Math.round(intrinsicWidth * scale));
        int drawHeight = Math.max(1, Math.round(intrinsicHeight * scale));
        int left = (getWidth() - drawWidth) / 2;
        int top = (getHeight() - drawHeight) / 2;
        mIconDrawable.setBounds(left, top, left + drawWidth, top + drawHeight);
        mIconDrawable.draw(canvas);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (mIconDrawable != null) {
            drawChosenIcon(canvas);
        } else {
            if (ControlTheme.isThemed()) {
                ControlTheme.drawIcon(canvas, getContext(), mProperties, getWidth(), getHeight());
            }
            super.onDraw(canvas);
        }
        if (mIsToggled || (!mProperties.isToggle && isActivated())) {
            if (ControlTheme.isThemed()) {
                float border = Math.max(2f, Math.min(4f * getResources().getDisplayMetrics().density,
                        Math.min(getWidth(), getHeight()) * 0.06f));
                canvas.drawRect(border, border, getWidth() - border, getHeight() - border, mRectPaint);
            } else {
                canvas.drawRoundRect(0, 0, getWidth(), getHeight(), mComputedRadius, mComputedRadius, mRectPaint);
            }
        }
    }


    public void loadEditValues(EditControlSideDialog editControlPopup){
        editControlPopup.loadValues(getProperties());
    }

    /** Add another instance of the ControlButton to the parent layout */
    public void cloneButton(){
        ControlData cloneData = new ControlData(getProperties());
        cloneData.dynamicX = "0.5 * ${screen_width}";
        cloneData.dynamicY = "0.5 * ${screen_height}";
        ((ControlLayout) getParent()).addControlButton(cloneData);
    }

    /** Remove any trace of this button from the layout */
    public void removeButton() {
        getControlLayoutParent().getLayout().mControlDataList.remove(getProperties());
        getControlLayoutParent().removeView(this);
    }


    private void releaseButton(MotionEvent event) {
        mActivePointerId = MotionEvent.INVALID_POINTER_ID;
        if (getProperties().passThruEnabled) {
            View gameSurface = getControlLayoutParent().getGameSurface();
            if (gameSurface != null) gameSurface.dispatchTouchEvent(event);
        }
        if (mIsPointerOutOfBounds) getControlLayoutParent().onTouch(this, event);
        mIsPointerOutOfBounds = false;
        if (!triggerToggle()) {
            sendKeyPresses(false);
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_MOVE: {
                int pointerIndex = mActivePointerId == MotionEvent.INVALID_POINTER_ID
                        ? -1 : event.findPointerIndex(mActivePointerId);
                float x = pointerIndex >= 0 ? event.getX(pointerIndex) : event.getX();
                float y = pointerIndex >= 0 ? event.getY(pointerIndex) : event.getY();
                // Send the event to be taken as a mouse action
                if (getProperties().passThruEnabled && CallbackBridge.isGrabbing()) {
                    View gameSurface = getControlLayoutParent().getGameSurface();
                    if (gameSurface != null) gameSurface.dispatchTouchEvent(event);
                }

                // If the active pointer left the button bounds (local coordinates)
                boolean outOfBounds = x < 0 || x > getWidth() || y < 0 || y > getHeight();
                if (outOfBounds) {
                    if (getProperties().isSwipeable && !mIsPointerOutOfBounds) {
                        // Remove keys
                        if (!triggerToggle()) {
                            sendKeyPresses(false);
                        }
                    }
                    mIsPointerOutOfBounds = true;
                    getControlLayoutParent().onTouch(this, event);
                    break;
                }

                // Else if we now are in bounds again
                if (mIsPointerOutOfBounds) {
                    getControlLayoutParent().onTouch(this, event);
                    // Re-press the button
                    if (getProperties().isSwipeable && !getProperties().isToggle) {
                        sendKeyPresses(true);
                    }
                }
                mIsPointerOutOfBounds = false;
                break;
            }

            case MotionEvent.ACTION_DOWN: // 0
                // Only the first finger owns the key press of this button.
                mActivePointerId = event.getPointerId(0);
                if (!getProperties().isToggle) {
                    sendKeyPresses(true);
                }
                break;

            case MotionEvent.ACTION_POINTER_DOWN: // 5
                // Extra fingers on the same button must not re-trigger or release the key.
                break;

            case MotionEvent.ACTION_POINTER_UP: { // 6
                int actionIndex = event.getActionIndex();
                if (event.getPointerId(actionIndex) != mActivePointerId) break;
                releaseButton(event);
                break;
            }

            case MotionEvent.ACTION_UP: // 1
            case MotionEvent.ACTION_CANCEL: // 3
                releaseButton(event);
                break;

            default:
                return false;
        }

        return super.onTouchEvent(event);
    }



    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public boolean triggerToggle(){
        //returns true a the toggle system is triggered
        if(mProperties.isToggle){
            mIsToggled = !mIsToggled;
            invalidate();
            sendKeyPresses(mIsToggled);
            return true;
        }
        return false;
    }

    public void sendKeyPresses(boolean isDown){
        setActivated(isDown);
        // Keybind actions are resolved fresh from the profile's options.txt so a
        // rebind in game still works, and an unbound action gets a spare key.
        // The resolved spare key is then sent as a normal key press, which
        // Minecraft reads as the bound keybinding and triggers the real action.
        boolean lwjgl3ify = KeybindActionScanner.isLwjgl3ifyProfile(getContext());
        if (mProperties.keybindAction != null && !mProperties.keybindAction.trim().isEmpty()) {
            int resolved = KeybindActionScanner.resolveActionKey(mProperties.keybindAction, mProperties, getContext());
            Log.i("KeybindAction", "Resolved action=" + mProperties.keybindAction + " control=" + mProperties.name
                    + " profile=" + (lwjgl3ify ? "lwjgl3ify" : "plain") + " sdlEnabled=" + MinecraftGLSurface.sdlEnabled
                    + " -> key " + resolved + ", sending " + (isDown ? "down" : "up"));
            if (resolved > 0) {
                mProperties.keycodes[0] = resolved;
            }
        }
        Log.i("KeybindAction", "Press control=" + mProperties.name + " action=" + mProperties.keybindAction
                + " profile=" + (lwjgl3ify ? "lwjgl3ify" : "plain") + " sdlEnabled=" + MinecraftGLSurface.sdlEnabled
                + " codes=" + java.util.Arrays.toString(mProperties.keycodes) + " isDown=" + isDown);
        for(int keycode : mProperties.keycodes){
            if(keycode >= GLFW_KEY_UNKNOWN){
                Log.i("KeybindAction", "sendKeyPress control=" + mProperties.name + " action=" + mProperties.keybindAction + " keycode=" + keycode + " isDown=" + isDown);
                sendKeyPress(keycode, EfficientAndroidLWJGLKeycode.getLwjglChar(keycode), CallbackBridge.getCurrentMods(), isDown);
                CallbackBridge.setModifiers(keycode, isDown);
            }else{
                Log.i("punjabilauncher", "sendSpecialKey("+keycode+","+isDown+")");
                sendSpecialKey(keycode, isDown);
            }
        }
    }

    private void sendSpecialKey(int keycode, boolean isDown){
        switch (keycode) {
            case ControlData.SPECIALBTN_KEYBOARD:
                if(isDown) MainActivity.switchKeyboardState();
                break;

            case ControlData.SPECIALBTN_TOGGLECTRL:
                if(isDown)getControlLayoutParent().toggleControlVisible();
                break;

            case ControlData.SPECIALBTN_VIRTUALMOUSE:
                if(isDown) MainActivity.toggleMouse(getContext());
                break;

            case ControlData.SPECIALBTN_MOUSEPRI:
                sendMouseButton(LwjglGlfwKeycode.GLFW_MOUSE_BUTTON_LEFT, isDown);
                break;

            case ControlData.SPECIALBTN_MOUSEMID:
                sendMouseButton(LwjglGlfwKeycode.GLFW_MOUSE_BUTTON_MIDDLE, isDown);
                break;

            case ControlData.SPECIALBTN_MOUSESEC:
                sendMouseButton(LwjglGlfwKeycode.GLFW_MOUSE_BUTTON_RIGHT, isDown);
                break;

            case ControlData.SPECIALBTN_SCROLLDOWN:
                if (!isDown) CallbackBridge.sendScroll(0, 1f);
                break;

            case ControlData.SPECIALBTN_SCROLLUP:
                if (!isDown) CallbackBridge.sendScroll(0, -1f);
                break;

            case ControlData.SPECIALBTN_MENU:
                mControlLayout.notifyAppMenu();
                break;

            case ControlData.SPECIALBTN_MOUSEBCK:
                sendMouseButton(LwjglGlfwKeycode.GLFW_MOUSE_BUTTON_4, isDown);
                break;

            case ControlData.SPECIALBTN_MOUSEFWD:
                sendMouseButton(LwjglGlfwKeycode.GLFW_MOUSE_BUTTON_5, isDown);
                break;

            default:
                Toast.makeText(getContext(), R.string.error_key_unsupported, Toast.LENGTH_LONG).show();
                break;
        }
    }

    @Override
    public boolean hasOverlappingRendering() {
        return false;
    }
}
