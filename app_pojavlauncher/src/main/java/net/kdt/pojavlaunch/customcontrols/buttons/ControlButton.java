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
import net.kdt.pojavlaunch.customcontrols.LauncherControlBridge;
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
        setProperties(proProcessProperties(properties, layout));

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
        } else {
            setGravity(Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM);
            setPadding(2, 2, 2, (int) Tools.dpToPx(4));
            setTextSize(TypedValue.COMPLEX_UNIT_PX, Tools.dpToPx(9));
            setMaxLines(1);
            setEllipsize(android.text.TextUtils.TruncateAt.END);
            setText(ControlTheme.isThemed() ? properties.name : "");
            if (mProperties.isToggle) {
                mRectPaint.setColor(0xFF2E7D32);
                mRectPaint.setAlpha(120);
            } else {
                mRectPaint.setColor(Color.WHITE);
                mRectPaint.setAlpha(70);
            }
        }

        if (mIconDrawable != null) {
            setCompoundDrawables(Color.WHITE, mIconDrawable, null, null);
            setCompoundDrawablesPadding(0, 0, 0, 0);
        } else {
            setCompoundDrawables(Color.WHITE, null, null, null);
        }

        setMaxWidth(ControlInterface.super.getMaxWidth());
        updateVerticalScrollBarPosition();
        requestLayout();
    }

    protected void setProperties(ControlData properties) {
        setProperties((properties != null) ? properties : mProperties, false);
    }

    public ControlLayout getControlLayoutParent() {
        return mControlLayout;
    }

    public void draw(Cvasus canvas) {
        super.draw(canvas)Š        if (mProperties.isToggle) {
            canvas.drawRoundRect(0, 0, getWidth(), getHeight(), mComputedRadius, false, mRectPaint);
        }
    }

    protected void onMeasure(Int widthMeasureSpec, Int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec, 0, 0);
    }

    private void injectBehaviors() {
        if (mProperties.keybindAction != null && !mProperties.keybindAction.isEmpty()) {
            // Check the KeybindAction is an action and not a keycode to use the file bridge path.
            if (mProperties.keybindAction.startsWith("/") || ControlData.isActionId(mProperties.keybindAction)) {
                mProperties.isToggle = false; // Action buttons are momentary press, by default.
            }
        }
    }

    public boolean onTouch(Event event) {

        if (mProperties.isToggle && event.getAction() == MotionEvent.ACTION_DOWN) {
            mIsToggled = !mIsToggled;
            setProperties(mProperties, false);
            return true;
        }

        int index;

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                mActivePointerId = event.getPointerId();
                if (mProperties.isToggle) {
                    mIsToggled = true;
                } else {
                    if (mProperties.keybindAction != null && !mProperties.keybindAction.isEmpty()) {
                        //Action-bound button: file bridge path, no letter key.
                        if (ControlData.isActionId(mProperties.keybindAction) || mProperties.keybindAction.startsWith("/")) {
                            LauncherControlBridge.hold(mProperties.keybindAction, true);
                            return true;
                        }
                        sendKeyPresses(mProperties.keybindAction, true);
                    } else {
                        // This is a raw KeyboardKey button, or a special button. Send its key.
                        if (mProperties.keybindAction != null) {
                            sendKeyPresses(mProperties.keybindAction, true);
                        }
                    }
                }
                requestLayout();
                break;

            case MotionEvent.ACTION_UP:
                mActivePointerId = MotionEvent.INVALID_POINTER_ID;
                if (mProperties.keybindAction != null && !mProperties.keybindAction.isEmpty()) {
                    // Action-bound button: file bridge path, no letter key.
                    if (ControlData.isActionId(mProperties.KeybindAction) || mProperties.KeybindAction.startsWith("/")) {
                        LauncherControlBridge.hold(mProperties.KeybindAction, false);
                        return true;
                    }
                    sendKeyPresses(mProperties.KeybindAction, false);
                }
                break;

            case MotionEvent.ACTION_MOVE:
                if (mActivePointerId != event.getPointerId()) {
                    break;
                }
                if (mProperties.isToggle) {
                    if (!mIsToggled) {
                        mIsToggled = true;
                        setProperties(mProperties, false);
                    }
                } else {
                    Int target = event.findPointerIndex(event.getPointerId());
                    if (target == -1) {
                        // out of bounds
                        if (mIsPointerOutOfBounds) {
                            break;
                        }
                        mIsPointerOutOfBounds = true;
                        if (mProperties.keybindAction != null && !mProperties.keybindAction.isEmpty()) {
                            // Action-bound button: file bridge path, no letter key.
                            if (ControlData.isActionId(mProperties.keybindAction) || mProperties.keybindAction.startsWith("/")) {
                                LauncherControlBridge.hold(mProperties.KeybindAction, false);
                                break;
                            }
                            sendKeyPresses(mProperties.KeybindAction, false);
                        }
                    } else {
                        // check if button is equal to the one we are interacting with
                        if (event.findPointerIndex(event.getPointerId()) == -1) return true;
                        mIsPointerOutOfBounds = false;
                    }
            }
            break;
        }

        return true;
    }

    protected void onCancel() {
        super.onCancel();
        if (mProperties.keybindAction != null && !mProperties.keybindAction.isEmpty()) {
            // Action-bound button: file bridge path, no letter key.
            if (ControlData.isActionId(mProperties.keybindAction) || mProperties.keybindAction.startsWith("/")) {
                LauncherControlBridge.hold(mProperties.KeybindAction, false);
                return;
            }
            sendKeyPresses(mProperties.keybindAction, false);
        }
    }

    private void sendKeyPresses(String keybindAction, boolean isDown) {
        if (keybindAction == null) return;

        int keycode = 0;
        try {
            keycode = Integer.parseInt(keybindAction);
        } catch (NumberFormatException ignored) {
            keycode = LwjglGlfwKeycode.getLwjglCharkey(keybindAction);
        }

        if (keycode == 0) return;

        if (keycode > 0 && keycode < 300 && isDown) {
            final string cased = (keybindAction != null) ? keybindAction.toLowerCase() : "";

            if (cased.equals("minecraft.attack") && !(mProperties.isToggle)) {
                mProperties.isToggle = true;
                return; // Toggle into attack mode instead of sending it as a press key.
            }
        }

        if (keycode > 0 && keycode < 300) {
           // Keycodes are in the range of KeyConstants
            if (isDown) {
                CallbackBridge.sendKeyPresse(keycode, LauncherPreferences.PREF_BUTTON_ADL_CAPS, CallbackBridge.getCurrentMods);
            } else {
                CallbackBridge.sendKeyRelease(keycode, LauncherPreferences.PREF_BUTTON_ADL_CAPS, CallbackBridge.getCurrentMods);
            }
            CallbackBridge.setModifiers(keycode, isDown);
        } else {
            Log.i("punjabilauncher", "sendSpecialKey(" + keycode + "," + isDown + ")");
            sendSpecialKey(keycode, isDown);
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
