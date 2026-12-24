package net.kdt.pojavlaunch.customcontrols.theme;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Selectable looks for the joystick pad. Every look is a pixel painter in normalised coordinates
 * (x, y in [-1, 1], y pointing down), rendered on a coarse grid and scaled up so it keeps the blocky Minecraft style.
 * The moving stick itself is drawn by the joystick library on top of the look.
 */
public final class McJoystickLooks {
    private McJoystickLooks() {}

    interface Painter { int c(float x, float y, int gx, int gy); }

    public static final class Look {
        public final String id, label, category;
        final float scale;
        final Painter painter;
        Look(String id, String label, String category, float scale, Painter painter) {
            this.id = id; this.label = label; this.category = category; this.scale = scale; this.painter = painter;
        }
    }

    private static final int GRID = 48;
    private static final Map<String, Look> BY_ID = new LinkedHashMap<>();

    public static Collection<Look> all() { return BY_ID.values(); }

    public static String labelOf(String id) {
        Look l = id == null ? null : BY_ID.get(id);
        return l == null ? null : l.label;
    }

    /** Pixels (ARGB) for a look. A null or unknown id gives the default Bedrock-style frame. */
    static int[] render(String id, int w, int h) {
        Look l = id == null ? null : BY_ID.get(id);
        if (l == null) return McRaster.joystick(w, h);
        int s = Math.min(w, h);
        int ox = (w - s) / 2, oy = (h - s) / 2;
        int[] cells = new int[GRID * GRID];
        for (int gy = 0; gy < GRID; gy++) {
            for (int gx = 0; gx < GRID; gx++) {
                float x = ((gx + 0.5f) / GRID * 2f - 1f) / l.scale;
                float y = ((gy + 0.5f) / GRID * 2f - 1f) / l.scale;
                if (Math.abs(x) > 1f || Math.abs(y) > 1f) continue;
                cells[gy * GRID + gx] = l.painter.c(x, y, gx, gy);
            }
        }
        int[] out = new int[w * h];
        for (int py = 0; py < s; py++) {
            int row = (py * GRID / s) * GRID;
            int base = (oy + py) * w + ox;
            for (int px = 0; px < s; px++) out[base + px] = cells[row + px * GRID / s];
        }
        return out;
    }

    // ---------------------------------------------------------------- helpers

    private static int W(int a) { return (a << 24) | 0xFFFFFF; }
    private static int C(int a, int rgb) { return (a << 24) | (rgb & 0xFFFFFF); }
    private static float len(float x, float y) { return (float) Math.sqrt(x * x + y * y); }
    private static boolean in(float v, float a, float b) { return v >= a && v <= b; }
    private static float ang(float x, float y) {
        double a = Math.toDegrees(Math.atan2(-y, x));
        if (a < 0) a += 360;
        return (float) a;
    }
    private static int hash(int gx, int gy) {
        int h = gx * 73856093 ^ gy * 19349663;
        h ^= h >>> 13;
        return h & 0xFF;
    }
    private static boolean triE(float x, float y, float x0, float x1) { return x > x0 && x < x1 && Math.abs(y) < (x1 - x) * 0.8f; }
    private static boolean arrows(float x, float y, float x0, float x1) {
        return triE(x, y, x0, x1) || triE(-x, y, x0, x1) || triE(y, x, x0, x1) || triE(-y, x, x0, x1);
    }
    private static boolean plus(float x, float y, float half, float ext) {
        float ax = Math.abs(x), ay = Math.abs(y);
        return (ax <= half && ay <= ext) || (ay <= half && ax <= ext);
    }
    private static float nearest(float a, float step) {
        float m = ((a % step) + step) % step;
        return Math.min(m, step - m);
    }
    private static int stoneRgb(int gx, int gy) {
        int h = hash(gx, gy);
        return h < 20 ? 0x9C9C9C : h < 40 ? 0x7B7B7B : 0x8B8B8B;
    }
    private static int stone(float x, float y, int gx, int gy) {
        float ax = Math.abs(x), ay = Math.abs(y), m = Math.max(ax, ay);
        if (m > 0.98f) return 0;
        if (ax > 0.86f && ay > 0.86f) return 0;
        if (m > 0.88f) return C(0xE0, 0x101010);
        if (x < -0.74f || y < -0.74f) return C(0xC8, 0xC9C9C9);
        if (x > 0.74f || y > 0.74f) return C(0xC8, 0x4F4F4F);
        return C(0xB4, stoneRgb(gx, gy));
    }

    private static void add(String id, String label, String cat, float scale, Painter p) {
        BY_ID.put(id, new Look(id, label, cat, scale, p));
    }

    static {
        final String MIN = "Minimal", MC = "Minecraft", PAD = "Gamepad", GEM = "Gems & glow";
        // ---- minimal
        add("none", "None (stick only)", MIN, 1f, (x, y, gx, gy) -> 0);
        add("ring", "Ring", MIN, 1f, (x, y, gx, gy) -> in(len(x, y), 0.86f, 0.95f) ? W(0xCC) : 0);
        add("ring_s", "Ring \u00b7 small", MIN, 0.6f, (x, y, gx, gy) -> in(len(x, y), 0.86f, 0.95f) ? W(0xCC) : 0);
        add("dot", "Dot", MIN, 1f, (x, y, gx, gy) -> {
            float d = len(x, y);
            if (d < 0.14f) return W(0xCC);
            return in(d, 0.38f, 0.44f) ? W(0x77) : 0;
        });
        Painter cross = (x, y, gx, gy) -> {
            float ax = Math.abs(x), ay = Math.abs(y);
            boolean v = ax < 0.035f && ay < 0.9f && ay > 0.16f, h = ay < 0.035f && ax < 0.9f && ax > 0.16f;
            return v || h ? W(0xCC) : 0;
        };
        add("cross", "Crosshair", MIN, 1f, cross);
        add("cross_s", "Crosshair \u00b7 small", MIN, 0.6f, cross);
        add("dashed", "Dashed ring", MIN, 1f, (x, y, gx, gy) -> in(len(x, y), 0.86f, 0.94f) && ((int) (ang(x, y) / 12f)) % 2 == 0 ? W(0xCC) : 0);
        add("corners", "Corners", MIN, 1f, (x, y, gx, gy) -> {
            float ax = Math.abs(x), ay = Math.abs(y);
            boolean a = ax > 0.62f && ax < 0.95f && ay > 0.88f && ay < 0.95f, b = ay > 0.62f && ay < 0.95f && ax > 0.88f && ax < 0.95f;
            return a || b ? W(0xCC) : 0;
        });
        add("square", "Square", MIN, 1f, (x, y, gx, gy) -> in(Math.max(Math.abs(x), Math.abs(y)), 0.86f, 0.94f) ? W(0xCC) : 0);
        add("diamond", "Diamond", MIN, 1f, (x, y, gx, gy) -> in(Math.abs(x) + Math.abs(y), 0.84f, 0.94f) ? W(0xCC) : 0);
        add("octagon", "Octagon", MIN, 1f, (x, y, gx, gy) -> {
            float ax = Math.abs(x), ay = Math.abs(y);
            return in(Math.max(Math.max(ax, ay), (ax + ay) * 0.7071f), 0.86f, 0.94f) ? W(0xCC) : 0;
        });
        add("hexagon", "Hexagon", MIN, 1f, (x, y, gx, gy) -> {
            float ax = Math.abs(x), ay = Math.abs(y);
            return in(Math.max(ax * 0.866f + ay * 0.5f, ay), 0.84f, 0.92f) ? W(0xCC) : 0;
        });
        // ---- minecraft
        add("stone", "Stone pad", MC, 1f, McJoystickLooks::stone);
        add("stone_s", "Stone pad \u00b7 small", MC, 0.6f, McJoystickLooks::stone);
        add("stone_ring", "Stone ring", MC, 1f, (x, y, gx, gy) -> {
            float m = Math.max(Math.abs(x), Math.abs(y));
            if (m < 0.50f) return 0;
            if (m < 0.58f) return C(0xE0, 0x101010);
            return stone(x, y, gx, gy);
        });
        Painter stoneDpad = (x, y, gx, gy) -> {
            if (!plus(x, y, 0.36f, 0.97f)) return 0;
            if (!plus(x, y, 0.29f, 0.90f)) return C(0xE0, 0x101010);
            if (arrows(x, y, 0.52f, 0.84f)) return C(0xE0, 0x1C1C1C);
            return C(0xB4, stoneRgb(gx, gy));
        };
        add("stone_dpad", "Stone D-pad", MC, 1f, stoneDpad);
        add("stone_dpad_s", "Stone D-pad \u00b7 small", MC, 0.65f, stoneDpad);
        add("grass", "Grass block", MC, 1f, (x, y, gx, gy) -> {
            float m = Math.max(Math.abs(x), Math.abs(y));
            if (m > 0.97f) return 0;
            int h = hash(gx, gy);
            if (m > 0.84f) return C(0xCC, h < 60 ? 0x6B4A31 : 0x866043);
            return C(0xAA, h < 50 ? 0x3E7A28 : 0x5FA83A);
        });
        add("obsidian", "Obsidian", MC, 1f, (x, y, gx, gy) -> {
            float m = Math.max(Math.abs(x), Math.abs(y));
            if (m > 0.95f) return 0;
            if (m > 0.86f) return (gx + gy) % 2 == 0 ? C(0xDD, 0xA67BE0) : C(0xDD, 0x8A4FBF);
            return C(0x99, 0x1B1030);
        });
        add("redstone", "Redstone ring", MC, 1f, (x, y, gx, gy) -> {
            float d = len(x, y);
            if (in(d, 0.30f, 0.34f)) return C(0x44, 0xC02A1E);
            float a = ang(x, y);
            for (int k = 0; k < 16; k++) {
                double r = Math.toRadians(k * 22.5);
                float dx = x - 0.85f * (float) Math.cos(r), dy = y + 0.85f * (float) Math.sin(r);
                if (len(dx, dy) < 0.09f) return k % 2 == 0 ? C(0xDD, 0xC02A1E) : C(0xFF, 0xE04040);
            }
            return 0;
        });
        // ---- gamepad
        Painter dpad = (x, y, gx, gy) -> {
            if (!plus(x, y, 0.34f, 0.95f)) return 0;
            if (!plus(x, y, 0.28f, 0.89f)) return W(0xDD);
            if (arrows(x, y, 0.5f, 0.84f)) return W(0xF0);
            return W(0x44);
        };
        add("dpad", "D-pad", PAD, 1f, dpad);
        add("dpad_s", "D-pad \u00b7 small", PAD, 0.6f, dpad);
        add("arrows", "Arrows", PAD, 1f, (x, y, gx, gy) -> arrows(x, y, 0.42f, 0.95f) ? W(0xDD) : 0);
        add("wells", "Stick well", PAD, 1f, (x, y, gx, gy) -> {
            float d = len(x, y);
            if (in(d, 0.9f, 0.96f)) return W(0xCC);
            if (in(d, 0.52f, 0.57f)) return W(0x88);
            return d < 0.2f ? W(0x44) : 0;
        });
        add("radar", "Radar", PAD, 1f, (x, y, gx, gy) -> {
            float d = len(x, y);
            if (d > 0.96f) return 0;
            if (in(d, 0.31f, 0.35f) || in(d, 0.64f, 0.68f) || in(d, 0.93f, 0.96f)) return C(0xAA, 0x33FF66);
            if (Math.abs(x) < 0.018f || Math.abs(y) < 0.018f) return C(0x77, 0x33FF66);
            float a = ang(x, y);
            return a > 40 && a < 80 ? C(0x44, 0x33FF66) : 0;
        });
        add("target", "Target", PAD, 1f, (x, y, gx, gy) -> {
            float d = len(x, y);
            if (d > 0.96f) return 0;
            if (in(d, 0.93f, 0.96f)) return C(0xDD, 0x101010);
            return ((int) (d / 0.192f)) % 2 == 0 ? C(0xAA, 0xE03030) : W(0xAA);
        });
        add("compass", "Compass", PAD, 1f, (x, y, gx, gy) -> {
            float d = len(x, y), a = ang(x, y);
            if (in(d, 0.9f, 0.95f)) return W(0xCC);
            boolean major = nearest(a, 90f) < 2.5f;
            if (nearest(a, 30f) < 2.5f && in(d, major ? 0.62f : 0.74f, 0.88f)) return in(a, 87.5f, 92.5f) ? C(0xFF, 0xE03030) : W(0xDD);
            return 0;
        });
        // ---- gems & glow
        add("amethyst", "Amethyst", GEM, 1f, (x, y, gx, gy) -> {
            float d = len(x, y), a = ang(x, y), ax = Math.abs(x), ay = Math.abs(y);
            if (len(ax - 0.84f, ay) < 0.08f || len(ax, ay - 0.84f) < 0.08f) return C(0xF0, 0xEADFFF);
            if (!in(d, 0.74f, 0.95f)) return 0;
            if (in(d, 0.74f, 0.77f) || in(d, 0.92f, 0.95f)) return C(0xEE, 0x3B1F73);
            int f = ((int) (a / 30f)) % 3;
            return f == 0 ? C(0xDD, 0xC9A8FF) : f == 1 ? C(0xDD, 0x9B6BE8) : C(0xDD, 0x6B3FB8);
        });
        add("neon", "Neon", GEM, 1f, (x, y, gx, gy) -> {
            float d = len(x, y);
            if (in(d, 0.86f, 0.90f)) return C(0xFF, 0x40F0FF);
            if (in(d, 0.80f, 0.86f) || in(d, 0.90f, 0.95f)) return C(0x55, 0x40F0FF);
            return in(d, 0.76f, 0.80f) || in(d, 0.95f, 0.99f) ? C(0x22, 0x40F0FF) : 0;
        });
        add("ember", "Ember", GEM, 1f, (x, y, gx, gy) -> {
            float d = len(x, y), a = ang(x, y);
            if (in(d, 0.70f, 0.82f)) return C(0xCC, 0xFF8A2A);
            if (in(d, 0.82f, 0.98f) && nearest(a, 30f) < (0.98f - d) / 0.16f * 8f) return C(0xCC, 0xFFC53D);
            return 0;
        });
        add("frost", "Frost", GEM, 1f, (x, y, gx, gy) -> {
            float d = len(x, y), a = ang(x, y);
            if (d > 0.97f) return 0;
            if (in(d, 0.93f, 0.96f)) return C(0x66, 0xBFE6FF);
            float da = nearest(a, 60f);
            if (d < 0.92f && d * (float) Math.sin(Math.toRadians(da)) < 0.035f && da < 30f) return C(0xDD, 0xBFE6FF);
            float db = nearest(a + 30f, 60f);
            if (in(d, 0.42f, 0.68f) && d * (float) Math.sin(Math.toRadians(db)) < 0.03f && db < 30f) return C(0xAA, 0xBFE6FF);
            return 0;
        });
        add("emerald", "Emerald", GEM, 1f, (x, y, gx, gy) -> {
            float m = Math.abs(x) + Math.abs(y);
            if (m > 0.95f) return 0;
            if (m > 0.86f) return C(0xDD, 0x40E080);
            if (in(m, 0.50f, 0.56f)) return C(0x99, 0x40E080);
            if (Math.abs(x) < 0.02f || Math.abs(y) < 0.02f) return C(0x66, 0x40E080);
            return C(0x22, 0x40E080);
        });
        add("gear", "Gold gear", GEM, 1f, (x, y, gx, gy) -> {
            float d = len(x, y), a = ang(x, y);
            if (in(d, 0.62f, 0.65f)) return C(0xEE, 0xB58A10);
            if (in(d, 0.65f, 0.78f)) return C(0xDD, 0xF2C94C);
            return in(d, 0.78f, 0.95f) && nearest(a, 30f) < 9f ? C(0xDD, 0xF2C94C) : 0;
        });
    }
}
