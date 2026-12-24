package net.kdt.pojavlaunch.customcontrols;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.prefs.LauncherPreferences;

import java.util.Locale;

/**
 * Minecraft themed look for the on-screen controls: blocky beveled buttons with
 * clear pressed states and pixel-art icons for the common game actions.
 */
public final class ControlTheme {
    public static final String PREF_MC_THEME = "mc_control_theme";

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
    public static final int ICON_CUBE = 14;

    private static final String[] MASK_UP = {
            "...#....", "..###...", ".#####..", "#######.", "..###...", "..###...", "..###...", "........"
    };
    private static final String[] MASK_DOWN = {
            "........", "..###...", "..###...", "..###...", "#######.", ".#####..", "..###...", "...#...."
    };
    private static final String[] MASK_LEFT = {
            "...#....", "..##....", ".###....", "#######.", ".###....", "..##....", "...#....", "........"
    };
    private static final String[] MASK_RIGHT = {
            "....#...", "....##..", "....###.", "#######.", "....###.", "....##..", "....#...", "........"
    };
    private static final String[] MASK_JUMP = {
            "...#....", "..###...", ".#####..", "#######.", "..###...", "..###...", "........", "#######."
    };
    private static final String[] MASK_SNEAK = {
            "#######.", "........", "..###...", ".#####..", "#######.", "..###...", "..###...", "...#...."
    };
    private static final String[] MASK_SPRINT = {
            "..#..#..", ".##..##.", "###.###.", ".##..##.", "..#..#..", "........", "..#..#..", ".##..##."
    };
    private static final String[] MASK_INVENTORY = {
            ".######.", "#......#", "#..##..#", "#......#", "#..##..#", "#......#", "#..##..#", ".######."
    };
    private static final String[] MASK_ATTACK = {
            "......##", ".....##.", "....##..", "...##...", "..##....", ".##.#...", "##....#.", "#......."
    };
    private static final String[] MASK_PLACE = {
            "..####..", ".#....#.", "#..##..#", "#..##..#", "#......#", "#......#", ".#....#.", "..####.."
    };
    private static final String[] MASK_HOTBAR = {
            "########", "#.#.#.#.", "#.#.#.#.", "########", "#.#.#.#.", "#.#.#.#.", "########", "........"
    };
    private static final String[] MASK_CHAT = {
            ".######.", "#......#", "#.####.#", "#......#", ".######.", "..#.....", ".#......", "........"
    };
    private static final String[] MASK_MENU = {
            "........", "########", "........", "########", "........", "########", "........", "........"
    };
    private static final String[] MASK_CUBE = {
            "..####..", ".#....#.", "#......#", "#......#", "#......#", "#......#", ".#....#.", "..####.."
    };

    private static final Paint ICON_PAINT = new Paint();

    static {
        ICON_PAINT.setAntiAlias(false); // keep crisp pixel edges
        ICON_PAINT.setStyle(Paint.Style.FILL);
    }

    private ControlTheme() {}

    public static boolean isThemed() {
        return LauncherPreferences.DEFAULT_PREF == null
                || LauncherPreferences.DEFAULT_PREF.getBoolean(PREF_MC_THEME, true);
    }

    public static void setThemed(boolean themed) {
        if (LauncherPreferences.DEFAULT_PREF != null)
            LauncherPreferences.DEFAULT_PREF.edit().putBoolean(PREF_MC_THEME, themed).apply();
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
                    case 49: case 50: case 51: case 52: case 53:
                    case 54: case 55: case 56: case 57: return ICON_HOTBAR; // 1-9
                    default:
                        if (keycode == ControlData.SPECIALBTN_MOUSEPRI) return ICON_ATTACK;
                        if (keycode == ControlData.SPECIALBTN_MOUSESEC) return ICON_PLACE;
                        if (keycode == ControlData.SPECIALBTN_MENU) return ICON_MENU;
                        break;
                }
            }
        }
        String name = data.name == null ? "" : data.name.toLowerCase(Locale.ROOT);
        if (name.contains("jump")) return ICON_JUMP;
        if (name.contains("sneak") || name.contains("shift")) return ICON_SNEAK;
        if (name.contains("sprint")) return ICON_SPRINT;
        if (name.contains("inv")) return ICON_INVENTORY;
        if (name.contains("attack") || name.contains("pri") || name.equals("mine")) return ICON_ATTACK;
        if (name.contains("place") || name.contains("sec") || name.contains("use")) return ICON_PLACE;
        if (name.contains("chat")) return ICON_CHAT;
        if (name.contains("menu") || name.contains("setting")) return ICON_MENU;
        if (name.contains("▲") || name.equals("up")) return ICON_UP;
        if (name.contains("▼") || name.equals("down")) return ICON_DOWN;
        if (name.contains("◀") || name.equals("left")) return ICON_LEFT;
        if (name.contains("▶") || name.equals("right")) return ICON_RIGHT;
        return ICON_CUBE;
    }

    private static String[] maskFor(int type) {
        switch (type) {
            case ICON_UP: return MASK_UP;
            case ICON_LEFT: return MASK_LEFT;
            case ICON_RIGHT: return MASK_RIGHT;
            case ICON_DOWN: return MASK_DOWN;
            case ICON_JUMP: return MASK_JUMP;
            case ICON_SNEAK: return MASK_SNEAK;
            case ICON_SPRINT: return MASK_SPRINT;
            case ICON_INVENTORY: return MASK_INVENTORY;
            case ICON_ATTACK: return MASK_ATTACK;
            case ICON_PLACE: return MASK_PLACE;
            case ICON_HOTBAR: return MASK_HOTBAR;
            case ICON_CHAT: return MASK_CHAT;
            case ICON_MENU: return MASK_MENU;
            case ICON_CUBE: return MASK_CUBE;
            default: return null;
        }
    }

    /**
     * Draw the pixel icon for a control in the upper part of the button.
     */
    public static void drawIcon(Canvas canvas, ControlData data, float width, float height) {
        int type = getIconType(data);
        String[] mask = maskFor(type);
        if (mask == null || width <= 0 || height <= 0) return;
        float size = Math.min(width * 0.52f, height * 0.48f);
        float unit = size / 8f;
        float startX = (width - size) / 2f;
        float startY = Math.max(height * 0.08f, height * 0.5f - size / 2f - height * 0.08f);
        // Dark pixel outline/shadow
        ICON_PAINT.setColor(0x99000000);
        drawMask(canvas, mask, startX + unit * 0.55f, startY + unit * 0.55f, unit, ICON_PAINT);
        // Main icon color
        ICON_PAINT.setColor(0xF2FFFFFF);
        drawMask(canvas, mask, startX, startY, unit, ICON_PAINT);
    }

    private static void drawMask(Canvas canvas, String[] mask, float startX, float startY, float unit, Paint paint) {
        for (int row = 0; row < mask.length; row++) {
            String line = mask[row];
            for (int col = 0; col < line.length(); col++) {
                if (line.charAt(col) == '#') {
                    float left = startX + col * unit;
                    float top = startY + row * unit;
                    canvas.drawRect(left, top, left + unit + 0.5f, top + unit + 0.5f, paint);
                }
            }
        }
    }

    private static int blend(int color, int overlay, float amount) {
        float inv = 1f - amount;
        int a = Color.alpha(color);
        int r = Math.round(Color.red(color) * inv + Color.red(overlay) * amount);
        int g = Math.round(Color.green(color) * inv + Color.green(overlay) * amount);
        int b = Math.round(Color.blue(color) * inv + Color.blue(overlay) * amount);
        return Color.argb(a, Math.min(255, r), Math.min(255, g), Math.min(255, b));
    }

    /**
     * Drawable used as themed control background. It reacts to the activated/pressed
     * state of the control view, giving a clear visual press feedback.
     */
    private static class MinecraftControlDrawable extends Drawable {
        private final ControlData mData;
        private final float mScale;
        private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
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
                if (s == android.R.attr.state_activated || s == android.R.attr.state_pressed) {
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
            float bevel = Math.max(2f, Math.min(Math.min(w, h) * 0.08f, 4f * density));
            float radius = Math.min(Math.min(w, h) * 0.10f, 6f * density);

            int base = mData.bgColor;
            if (mPressed) base = blend(base, Color.WHITE, 0.22f);
            int shadow = blend(base, Color.BLACK, 0.55f);
            int bodyShadow = blend(base, Color.BLACK, 0.32f);
            int bodyHighlight = blend(base, Color.WHITE, 0.34f);

            float bodyW = w - bevel * 0.7f;
            float bodyH = h - bevel;
            mPaint.setStyle(Paint.Style.FILL);
            // Bottom/right block shadow
            mPaint.setColor(shadow);
            canvas.drawRoundRect(0, bevel, w, h, radius, radius, mPaint);
            // Main body
            mPaint.setColor(base);
            canvas.drawRoundRect(0, 0, bodyW, bodyH, radius, radius, mPaint);
            // Top highlight
            mPaint.setColor(bodyHighlight);
            canvas.drawRect(bevel, bevel * 0.55f, bodyW - bevel * 1.4f, bevel * 1.15f, mPaint);
            canvas.drawRect(bevel * 0.55f, bevel, bevel * 1.05f, bodyH - bevel * 1.4f, mPaint);
            // Bottom shadow band
            mPaint.setColor(bodyShadow);
            canvas.drawRect(bevel * 1.3f, bodyH - bevel * 0.75f, bodyW - bevel, bodyH, mPaint);

            // Border
            float strokeWidth = Tools.dpToPx(mData.strokeWidth * mScale);
            mPaint.setStyle(Paint.Style.STROKE);
            mPaint.setStrokeWidth(Math.max(strokeWidth, Math.max(1.5f, density)));
            mPaint.setColor(strokeWidth > 0f ? mData.strokeColor : 0xFF141414);
            canvas.drawRoundRect(0, 0, bodyW, bodyH, radius, radius, mPaint);

            if (mPressed) {
                mPaint.setStyle(Paint.Style.FILL);
                mPaint.setColor(0x40FFFFFF);
                canvas.drawRoundRect(0, 0, bodyW, bodyH, radius, radius, mPaint);
            }
            mPaint.setStyle(Paint.Style.FILL);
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
