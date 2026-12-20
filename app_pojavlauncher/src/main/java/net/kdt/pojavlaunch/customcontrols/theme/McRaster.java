package net.kdt.pojavlaunch.customcontrols.theme;

import java.util.Random;

/**
 * Pure-Java pixel renderer for the Minecraft control theme.
 * Uses no Android classes on purpose, so it can be previewed on a plain JVM.
 * All methods return ARGB (non-premultiplied) pixel arrays of size w*h.
 */
final class McRaster {
    static final int OUTLINE = 0xFF101010;
    static final int HI = 0xFFC9C9C9;
    static final int SH = 0xFF4F4F4F;
    static final int BODY = 0xFF8B8B8B;
    private static final int[] SPECKLE = {0xFF9C9C9C, 0xFF7B7B7B, 0xFFA6A6A6, 0xFF757575};

    private McRaster() {}

    /** One "Minecraft pixel" in screen pixels. */
    static int unit(int w, int h) {
        return Math.max(2, Math.round(Math.min(w, h) / 20f));
    }

    static void fill(int[] px, int w, int h, int x0, int y0, int x1, int y1, int argb) {
        if (x0 < 0) x0 = 0;
        if (y0 < 0) y0 = 0;
        if (x1 > w) x1 = w;
        if (y1 > h) y1 = h;
        for (int y = y0; y < y1; y++) {
            int row = y * w;
            for (int x = x0; x < x1; x++) px[row + x] = argb;
        }
    }

    static int shade(int argb, float f) {
        int a = argb >>> 24;
        int r = Math.min(255, Math.round(((argb >> 16) & 255) * f));
        int g = Math.min(255, Math.round(((argb >> 8) & 255) * f));
        int b = Math.min(255, Math.round((argb & 255) * f));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    /** A stone button: chamfered black outline, light top/left edge, dark bottom/right edge, speckled body, icon. */
    static int[] button(int w, int h, String[] icon, long seed, boolean pressed) {
        int[] px = new int[w * h];
        int p = unit(w, h);
        int body = pressed ? 0xFF767676 : BODY;
        int hi = pressed ? SH : HI;
        int sh = pressed ? 0xFFB4B4B4 : SH;

        // outline, corners left out so the button looks chamfered like Minecraft's
        fill(px, w, h, p, 0, w - p, p, OUTLINE);
        fill(px, w, h, p, h - p, w - p, h, OUTLINE);
        fill(px, w, h, 0, p, p, h - p, OUTLINE);
        fill(px, w, h, w - p, p, w, h - p, OUTLINE);

        // face and bevel
        fill(px, w, h, p, p, w - p, h - p, body);
        fill(px, w, h, p, p, w - 2 * p, 2 * p, hi);
        fill(px, w, h, p, p, 2 * p, h - 2 * p, hi);
        fill(px, w, h, p, h - 2 * p, w - p, h - p, sh);
        fill(px, w, h, w - 2 * p, p, w - p, h - p, sh);

        // stone speckles
        int bx0 = 2 * p, by0 = 2 * p, bx1 = w - 2 * p, by1 = h - 2 * p;
        int bw = bx1 - bx0, bh = by1 - by0;
        if (bw > 2 * p && bh > 2 * p) {
            Random rnd = new Random(seed);
            int count = Math.max(3, (bw * bh) / (p * p * 10));
            for (int i = 0; i < count; i++) {
                int sw = p * (1 + rnd.nextInt(2));
                int sx = bx0 + rnd.nextInt(Math.max(1, bw - sw + 1));
                int sy = by0 + rnd.nextInt(Math.max(1, bh - p + 1));
                sx -= (sx - bx0) % p;
                sy -= (sy - by0) % p;
                int c = SPECKLE[rnd.nextInt(SPECKLE.length)];
                fill(px, w, h, sx, sy, sx + sw, sy + p, pressed ? shade(c, 0.9f) : c);
            }
        }

        // icon, nudged down when pressed
        if (icon != null && bw > 0 && bh > 0) {
            int n = McIcons.N;
            float s = Math.min(bw, bh) / (float) n;
            float ox = bx0 + (bw - s * n) / 2f;
            float oy = by0 + (bh - s * n) / 2f + (pressed ? p / 2f : 0f);
            for (int r = 0; r < n && r < icon.length; r++) {
                String row = icon[r];
                for (int c = 0; c < n && c < row.length(); c++) {
                    char ch = row.charAt(c);
                    if (ch == '.') continue;
                    fill(px, w, h,
                            Math.round(ox + c * s), Math.round(oy + r * s),
                            Math.round(ox + (c + 1) * s), Math.round(oy + (r + 1) * s),
                            McIcons.color(ch));
                }
            }
        }
        return px;
    }

    private static void triangle(int[] px, int w, int h, int cx, int cy, int dir, int u, int argb) {
        // dir: 0 up, 1 down, 2 left, 3 right. Three rows of 1, 3 and 5 cells.
        for (int r = 0; r < 3; r++) {
            int span = 1 + 2 * r;
            int a = (r - 1) * u - u / 2;           // row offset along the arrow axis
            int half = span * u / 2;
            switch (dir) {
                case 0: fill(px, w, h, cx - half, cy + a, cx + half + (span * u % 2), cy + a + u, argb); break;
                case 1: fill(px, w, h, cx - half, cy - a - u, cx + half + (span * u % 2), cy - a, argb); break;
                case 2: fill(px, w, h, cx + a, cy - half, cx + a + u, cy + half + (span * u % 2), argb); break;
                default: fill(px, w, h, cx - a - u, cy - half, cx - a, cy + half + (span * u % 2), argb); break;
            }
        }
    }

    /** Translucent blue-grey frame with a bevel and direction arrows, drawn behind the joystick. */
    static int[] joystick(int w, int h) {
        int[] px = new int[w * h];
        int p = Math.max(3, Math.round(Math.min(w, h) / 48f));
        int outline = 0xD0141C2E, hi = 0xE6F2F7FF, sh = 0xD03B4A6B;
        int band = 0x66C3D2EE, pad = 0x44688ACB;

        fill(px, w, h, p, 0, w - p, p, outline);
        fill(px, w, h, p, h - p, w - p, h, outline);
        fill(px, w, h, 0, p, p, h - p, outline);
        fill(px, w, h, w - p, p, w, h - p, outline);

        fill(px, w, h, p, p, w - p, h - p, band);
        fill(px, w, h, p, p, w - 2 * p, 2 * p, hi);
        fill(px, w, h, p, p, 2 * p, h - 2 * p, hi);
        fill(px, w, h, p, h - 2 * p, w - p, h - p, sh);
        fill(px, w, h, w - 2 * p, p, w - p, h - p, sh);

        // inner pad, like the second square in Bedrock's d-pad
        int q = Math.round(Math.min(w, h) * 0.16f);
        fill(px, w, h, q, q, w - q, h - q, outline);
        fill(px, w, h, q + p, q + p, w - q - p, h - q - p, pad);
        fill(px, w, h, q + p, q + p, w - q - 2 * p, q + 2 * p, sh);
        fill(px, w, h, q + p, q + p, q + 2 * p, h - q - 2 * p, sh);
        fill(px, w, h, q + p, h - q - 2 * p, w - q - p, h - q - p, hi);
        fill(px, w, h, w - q - 2 * p, q + p, w - q - p, h - q - p, hi);

        // arrows centred in the frame band
        int u = Math.max(2, Math.round(q / 9f));
        int arrow = 0xFF2F3E5F;
        int mid = q / 2;
        triangle(px, w, h, w / 2, mid, 0, u, arrow);
        triangle(px, w, h, w / 2, h - mid, 1, u, arrow);
        triangle(px, w, h, mid, h / 2, 2, u, arrow);
        triangle(px, w, h, w - mid, h / 2, 3, u, arrow);
        return px;
    }
}
