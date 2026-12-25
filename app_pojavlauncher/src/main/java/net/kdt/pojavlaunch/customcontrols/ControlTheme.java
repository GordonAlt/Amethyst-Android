package net.kdt.pojavlaunch.customcontrols;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.util.SparseArray;
import android.view.Gravity;

import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.prefs.LauncherPreferences;

import java.util.Locale;

/**
 * Minecraft (stone GUI) look for the on-screen controls: dark grey beveled square
 * buttons with a dark outer border, light top-left bevel, white pixel icons and a
 * darker pressed state. Icons are original pixel-art vector drawables shipped in res.
 */
public final class ControlTheme {
    public static final String PREF_MC_THEME = "mc_control_theme";
    public static final String PREF_SHOW_OFFHAND = "mc_show_offhand";

    public static final int ICON_NONE = 0;
    public static final int ICON_UP = 1;
    public static final int ICON_LEFT = 2;
    public static final int ICON_RIGHT = 3;
    public static final int ICON_DOWN = 4;
    public static final int ICON_JUMP = 5;
    public static final int ICON_SNEAK = 6;
    public static final int ICON_SPRINT = 7;
    public static final int ICON_INVENTORY = 8;
    public static final int ICON_ATTACK = 9;
    public static final int ICON_PLACE = 10;
    public static final int ICON_HOTBAR = 11;
    public static final int ICON_CHAT = 12;
    public static final int ICON_MENU = 13;
    public static final int ICON_OFFHAND = 14;
    public static final int ICON_DROP = 15;
    public static final int ICON_FLY = 16;
    public static final int ICON_SWIM = 17;
    public static final int ICON_SINK = 18;
    public static final int ICON_MOUNT = 19;
    public static final int ICON_DISMOUNT = 20;
    public static final int ICON_HEALTH = 21;
    public static final int ICON_HUNGER = 22;
    public static final int ICON_POTION = 23;
    public static final int ICON_JOYSTICK = 24;
    public static final int ICON_CUBE = 25;

    // Stone GUI palette
    private static final int COLOR_BORDER = 0xFF0E0E0E;
    private static final int COLOR_FACE = 0xE64D4D4D;
    private static final int COLOR_FACE_PRESSED = 0xF22B2B2B;
    private static final int COLOR_BEVEL_LIGHT = 0xFF9C9C9C;
    private static final int COLOR_BEVEL_LIGHT_PRESSED = 0xFF6A6A6A;
    private static final int COLOR_BEVEL_DARK = 0xFF1E1E1E;
    private static final int COLOR_BEVEL_DARK_PRESSED = 0xFF151515;
    private static final int COLOR_SLOT_FACE = 0xE62B2B2B;
    private static final int COLOR_SLOT_LINE = 0xFF7A7A7A;
    private static final int COLOR_SLOT_SELECTED = 0xFFE6E6E6;

    private static final SparseArray<Drawable> sGlyphCache = new SparseArray<>();
    private static final SparseArray<Drawable> sGlyphShadowCache = new SparseArray<>();

    private ControlTheme() {}

    public static boolean isThemed() {
        return LauncherPreferences.DEFAULT_PREF == null
                || LauncherPreferences.DEFAULT_PREF.getBoolean(PREF_MC_THEME, true);
    }

    public static void setThemed(boolean themed) {
        if (LauncherPreferences.DEFAULT_PREF != null)
            LauncherPreferences.DEFAULT_PREF.edit().putBoolean(PREF_MC_THEME, themed).apply();
    }

    public static boolean isOffhandShown() {
        return LauncherPreferences.DEFAULT_PREF == null
                || LauncherPreferences.DEFAULT_PREF.getBoolean(PREF_SHOW_OFFHAND, true);
    }

    public static void setOffhandShown(boolean shown) {
        if (LauncherPreferences.DEFAULT_PREF != null)
            LauncherPreferences.DEFAULT_PREF.edit().putBoolean(PREF_SHOW_OFFHAND, shown).apply();
    }

    public static Drawable createBackground(ControlData data, float layoutScale) {
        return new MinecraftControlDrawable(data, layoutScale);
    }

    public static int getIconType(ControlData data) {
        if (data == null) return ICON_NONE;
        if (data.keycodes != null) {
            for (int keycode : data.keycodes) {
                switch (keycode) {
                    case 87: return ICON_UP;        // W
                    case 65: return ICON_LEFT;      // A
                    case 68: return ICON_RIGHT;     // D
                    case 83: return ICON_DOWN;      // S
                    case 32: return ICON_JUMP;      // Space
                    case 340: return ICON_SNEAK;    // Left Shift
                    case 341: return ICON_SPRINT;   // Left Control
                    case 69: return ICON_INVENTORY; // E
                    case 84: return ICON_CHAT;      // T
                    case 70: return ICON_OFFHAND;   // F
                    case 81: return ICON_DROP;      // Q
                    case 256: return ICON_MENU;     // Escape
                    case 49: case 50: case 51: case 52: case 53:
                    case 54: case 55: case 56: case 57: return ICON_HOTBAR; // 1-9
                    default:
                        if (keycode == ControlData.SPECIALBTN_MOUSEPRI) return ICON_ATTACK;
                        if (keycode == ControlData.SPECIALBTN_MOUSESEC) return ICON_PLACE;
                        if (keycode == ControlData.SPECIALBTN_MENU) return ICON_MENU;
                        if (keycode == ControlData.SPECIALBTN_VIRTUALMOUSE) return ICON_JOYSTICK;
                        if (keycode == ControlData.SPECIALBTN_TOGGLECTRL) return ICON_MENU;
                        if (keycode == ControlData.SPECIALBTN_KEYBOARD) return ICON_CHAT;
                        if (keycode == ControlData.SPECIALBTN_SCROLLUP || keycode == ControlData.SPECIALBTN_SCROLLDOWN)
                            return ICON_HOTBAR;
                        break;
                }
            }
        }
        String name = data.name == null ? "" : data.name.toLowerCase(Locale.ROOT);
        if (name.contains("joy") || name.contains("stick")) return ICON_JOYSTICK;
        if (name.contains("off") && name.contains("hand")) return ICON_OFFHAND;
        if (name.contains("offhand") || name.contains("swap") || name.contains("shield")) return ICON_OFFHAND;
        if (name.contains("drop")) return ICON_DROP;
        if (name.contains("fly")) return ICON_FLY;
        if (name.contains("swim")) return ICON_SWIM;
        if (name.contains("sink") || name.contains("dive")) return ICON_SINK;
        if (name.contains("dismount") || name.contains("unmount")) return ICON_DISMOUNT;
        if (name.contains("mount") || name.contains("ride") || name.contains("horse")) return ICON_MOUNT;
        if (name.contains("health") || name.contains("heart")) return ICON_HEALTH;
        if (name.contains("hunger") || name.contains("food")) return ICON_HUNGER;
        if (name.contains("potion") || name.contains("drink")) return ICON_POTION;
        if (name.contains("jump")) return ICON_JUMP;
        if (name.contains("sneak") || name.contains("crouch") || name.contains("shift")) return ICON_SNEAK;
        if (name.contains("sprint")) return ICON_SPRINT;
        if (name.contains("inv")) return ICON_INVENTORY;
        if (name.contains("attack") || name.contains("mine") || name.contains("sword") || name.contains("pick"))
            return ICON_ATTACK;
        if (name.contains("place") || name.contains("use") || name.contains("hand")) return ICON_PLACE;
        if (name.contains("hotbar") || name.contains("slot")) return ICON_HOTBAR;
        if (name.contains("chat") || name.contains("talk")) return ICON_CHAT;
        if (name.contains("menu") || name.contains("pause") || name.contains("esc") || name.contains("setting"))
            return ICON_MENU;
        if (name.contains("pri") || name.equals("lmb")) return ICON_ATTACK;
        if (name.contains("sec") || name.equals("rmb")) return ICON_PLACE;
        if (name.contains("▲") || name.equals("up") || name.equals("forward")) return ICON_UP;
        if (name.contains("▼") || name.equals("down") || name.equals("back")) return ICON_DOWN;
        if (name.contains("◀") || name.equals("left")) return ICON_LEFT;
        if (name.contains("▶") || name.equals("right")) return ICON_RIGHT;
        return ICON_CUBE;
    }

    public static int getIconRes(int type) {
        switch (type) {
            case ICON_UP: return R.drawable.ic_ctrl_up;
            case ICON_LEFT: return R.drawable.ic_ctrl_left;
            case ICON_RIGHT: return R.drawable.ic_ctrl_right;
            case ICON_DOWN: return R.drawable.ic_ctrl_down;
            case ICON_JUMP: return R.drawable.ic_ctrl_jump;
            case ICON_SNEAK: return R.drawable.ic_ctrl_sneak;
            case ICON_SPRINT: return R.drawable.ic_ctrl_sprint;
            case ICON_INVENTORY: return R.drawable.ic_ctrl_inventory;
            case ICON_ATTACK: return R.drawable.ic_ctrl_attack;
            case ICON_PLACE: return R.drawable.ic_ctrl_place;
            case ICON_HOTBAR: return R.drawable.ic_ctrl_hotbar;
            case ICON_CHAT: return R.drawable.ic_ctrl_chat;
            case ICON_MENU: return R.drawable.ic_ctrl_menu;
            case ICON_OFFHAND: return R.drawable.ic_ctrl_offhand;
            case ICON_DROP: return R.drawable.ic_ctrl_drop;
            case ICON_FLY: return R.drawable.ic_ctrl_fly;
            case ICON_SWIM: return R.drawable.ic_ctrl_swim;
            case ICON_SINK: return R.drawable.ic_ctrl_sink;
            case ICON_MOUNT: return R.drawable.ic_ctrl_mount;
            case ICON_DISMOUNT: return R.drawable.ic_ctrl_dismount;
            case ICON_HEALTH: return R.drawable.ic_ctrl_health;
            case ICON_HUNGER: return R.drawable.ic_ctrl_hunger;
            case ICON_POTION: return R.drawable.ic_ctrl_potion;
            case ICON_JOYSTICK: return R.drawable.ic_ctrl_joystick;
            case ICON_CUBE: return R.drawable.ic_ctrl_cube;
            default: return 0;
        }
    }

    /**
     * Draw the pixel icon for a control in the upper part of the button.
     */
    public static void drawIcon(Canvas canvas, Context context, ControlData data, float width, float height) {
        int type = getIconType(data);
        int resId = getIconRes(type);
        if (resId == 0 || context == null || width <= 0 || height <= 0) return;
        float size = Math.min(width * 0.62f, height * 0.58f);
        float startX = (width - size) / 2f;
        float startY = Math.max(height * 0.05f, (height * 0.72f - size) / 2f);
        drawGlyph(canvas, context, resId, startX, startY, size, 0xF2FFFFFF, true);
    }

    /**
     * Draw one pixel glyph. Used by control buttons and by the hotbar overlay.
     */
    private static Drawable getCachedGlyph(Context context, int resId) {
        Drawable drawable = sGlyphCache.get(resId);
        if (drawable == null) {
            drawable = context.getResources().getDrawable(resId, context.getTheme());
            if (drawable == null) return null;
            drawable = drawable.mutate();
            sGlyphCache.put(resId, drawable);
        }
        return drawable;
    }

    private static Drawable getCachedGlyphShadow(Context context, int resId, Drawable source) {
        Drawable shadowDrawable = sGlyphShadowCache.get(resId);
        if (shadowDrawable == null) {
            Drawable.ConstantState state = source.getConstantState();
            if (state == null) return null;
            shadowDrawable = state.newDrawable(context.getResources()).mutate();
            shadowDrawable.setTint(0x99000000);
            sGlyphShadowCache.put(resId, shadowDrawable);
        }
        return shadowDrawable;
    }

    public static void drawGlyph(Canvas canvas, Context context, int resId, float left, float top,
                                 float size, int color, boolean shadow) {
        if (context == null || resId == 0 || size <= 0) return;
        try {
            Drawable drawable = getCachedGlyph(context, resId);
            if (drawable == null) return;
            if (shadow) {
                Drawable shadowDrawable = getCachedGlyphShadow(context, resId, drawable);
                if (shadowDrawable != null) {
                    float offset = Math.max(1f, size * 0.06f);
                    shadowDrawable.setBounds(Math.round(left + offset), Math.round(top + offset),
                            Math.round(left + size + offset), Math.round(top + size + offset));
                    shadowDrawable.draw(canvas);
                }
            }
            drawable.setBounds(Math.round(left), Math.round(top), Math.round(left + size), Math.round(top + size));
            drawable.setTint(color);
            drawable.draw(canvas);
        } catch (Throwable ignored) {
            // Never let a broken drawable crash the game controls.
        }
    }

    /**
     * Draw a recessed Minecraft inventory slot (dark square with grey border).
     */
    public static void drawSlot(Canvas canvas, Paint paint, float left, float top, float size, boolean selected) {
        if (size <= 0) return;
        float border = Math.max(2f, size * 0.07f);
        // Outer dark frame
        paint.setColor(0xFF0E0E0E);
        canvas.drawRect(left, top, left + size, top + size, paint);
        // Grey slot border
        paint.setColor(selected ? COLOR_SLOT_SELECTED : COLOR_SLOT_LINE);
        canvas.drawRect(left + border * 0.5f, top + border * 0.5f,
                left + size - border * 0.5f, top + size - border * 0.5f, paint);
        // Recessed dark face
        paint.setColor(COLOR_SLOT_FACE);
        canvas.drawRect(left + border, top + border, left + size - border, top + size - border, paint);
        // Top/left inner shadow
        paint.setColor(0xFF161616);
        canvas.drawRect(left + border, top + border, left + size - border, top + border + border * 0.6f, paint);
        canvas.drawRect(left + border, top + border, left + border + border * 0.6f, top + size - border, paint);
        // Bottom/right inner highlight
        paint.setColor(0xFF444444);
        canvas.drawRect(left + border + border * 0.6f, top + size - border - border * 0.45f,
                left + size - border, top + size - border, paint);
        canvas.drawRect(left + size - border - border * 0.45f, top + border + border * 0.6f,
                left + size - border, top + size - border, paint);
    }

    /**
     * Drawable used as themed control background. It reacts to the activated/pressed
     * state of the control view, giving a clear visual press feedback.
     */
    private static class MinecraftControlDrawable extends Drawable {
        private final ControlData mData;
        private final float mScale;
        private final Paint mPaint = new Paint(); // no anti-alias: crisp blocky edges
        private boolean mPressed = false;

        MinecraftControlDrawable(ControlData data, float scale) {
            mData = data;
            mScale = scale <= 0f ? 1f : scale;
        }

        @Override
        public boolean isStateful() {
            return true;
        }

        @Override
        protected boolean onStateChange(int[] state) {
            boolean pressed = false;
            for (int s : state) {
                boolean match = s == android.R.attr.state_activated || s == android.R.attr.state_pressed;
                if (!match) {
                    // state arrays hold resource ids; compare directly to the attr ids
                    match = s == android.R.attr.state_activated || s == android.R.attr.state_pressed;
                }
                if (match) {
                    pressed = true;
                    break;
                }
            }
            if (pressed != mPressed) {
                mPressed = pressed;
                invalidateSelf();
                return true;
            }
            return false;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            float w = bounds.width();
            float h = bounds.height();
            if (w <= 0 || h <= 0) return;
            float density = Tools.currentDisplayMetrics == null ? 2f : Tools.currentDisplayMetrics.density;
            float min = Math.min(w, h);
            float border = Math.max(2f, Math.min(4f * density, min * 0.055f));
            float bevel = Math.max(2f, Math.min(5f * density, min * 0.08f));
            boolean pressed = mPressed;

            mPaint.setStyle(Paint.Style.FILL);
            mPaint.setAlpha(255);

            // Dark outer border (full square)
            mPaint.setColor(COLOR_BORDER);
            canvas.drawRect(0, 0, w, h, mPaint);

            // Face base (also forms the dark bottom/right bevel)
            mPaint.setColor(pressed ? COLOR_BEVEL_DARK_PRESSED : COLOR_BEVEL_DARK);
            canvas.drawRect(border, border, w - border, h - border, mPaint);

            // Main face
            float faceTop = border + bevel;
            float faceLeft = border + bevel;
            float faceRight = w - border - bevel;
            float faceBottom = h - border - bevel;
            mPaint.setColor(pressed ? COLOR_FACE_PRESSED : COLOR_FACE);
            canvas.drawRect(faceLeft, faceTop, faceRight, faceBottom, mPaint);

            // Light top-left bevel
            int light = pressed ? COLOR_BEVEL_LIGHT_PRESSED : COLOR_BEVEL_LIGHT;
            mPaint.setColor(light);
            canvas.drawRect(border, border, w - border, border + bevel, mPaint);        // top
            canvas.drawRect(border, border + bevel, border + bevel, h - border, mPaint); // left
            // Subtle inner top highlight
            mPaint.setColor(pressed ? 0x33FFFFFF : 0x44FFFFFF);
            canvas.drawRect(faceLeft, faceTop, faceRight, faceTop + Math.max(1f, bevel * 0.45f), mPaint);

            // Dark bottom-right bevel
            int dark = pressed ? COLOR_BEVEL_DARK_PRESSED : COLOR_BEVEL_DARK;
            mPaint.setColor(dark);
            canvas.drawRect(border, h - border - bevel, w - border, h - border, mPaint);  // bottom
            canvas.drawRect(w - border - bevel, border + bevel, w - border, h - border, mPaint); // right

            // Extra dark overlay when pressed
            if (pressed) {
                mPaint.setColor(0x22000000);
                canvas.drawRect(border, border, w - border, h - border, mPaint);
            }
        }

        @Override
        public void setAlpha(int alpha) {
            mPaint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            mPaint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
