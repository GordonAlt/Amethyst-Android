package net.kdt.pojavlaunch.customcontrols.theme;

import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.TextView;

import net.kdt.pojavlaunch.customcontrols.ControlData;

import java.util.Arrays;

/** Entry point of the Minecraft control theme. Set ENABLED to false to get the stock look back. */
public final class McTheme {
    public static final boolean ENABLED = true;
    /** The stone look needs to be readable, so buttons are never fainter than this. */
    private static final float MIN_ALPHA = 0.7f;

    private McTheme() {}

    public static float alpha(float opacity) {
        return ENABLED ? Math.max(opacity, MIN_ALPHA) : opacity;
    }

    /** Icon for this button, or null when it should keep showing its text. */
    static String[] iconFor(ControlData d, boolean isDrawer) {
        if (d.icon != null && !d.icon.isEmpty()) {
            if (McIcons.NONE.equals(d.icon)) return null;          // user wants the text label
            String[] chosen = McIcons.byId(d.icon);
            if (chosen != null) return chosen;                      // unknown id falls back to automatic
        }
        String name = d.name == null ? "" : d.name;
        int nl = name.indexOf('\n');
        String first = nl >= 0 ? name.substring(0, nl) : name;
        if (first.codePointCount(0, first.length()) > 2) return null;   // real text label, keep it
        return McIcons.forKeys(d.keycodes, isDrawer);
    }

    /** Text to show on the button: empty when an icon replaces it. */
    public static String labelFor(ControlData d, boolean isDrawer) {
        String name = d.name == null ? "" : d.name;
        if (!ENABLED) return name;
        return iconFor(d, isDrawer) != null ? "" : name;
    }

    /** Text for the "Icon" button in the button editor. */
    public static String iconButtonLabel(ControlData d) {
        if (d.icon == null || d.icon.isEmpty()) return "Icon: Auto";
        if (McIcons.NONE.equals(d.icon)) return "Icon: None (text label)";
        String label = McIcons.labelOf(d.icon);
        return label != null ? "Icon: " + label : "Icon: Auto";
    }

    public static void styleText(TextView tv) {
        tv.setShadowLayer(1f, 3f, 3f, 0xFF3F3F3F);   // Minecraft-style dark text shadow
    }

    public static void applyButton(View v, ControlData d, boolean isDrawer) {
        Drawable cur = v.getBackground();
        McButtonDrawable dr = cur instanceof McButtonDrawable ? (McButtonDrawable) cur : new McButtonDrawable();
        String name = d.name == null ? "" : d.name;
        dr.configure(iconFor(d, isDrawer), Arrays.hashCode(d.keycodes) * 31L + name.hashCode());
        if (dr != cur) v.setBackground(dr);
    }

    public static void applyJoystick(View v, ControlData d) {
        Drawable cur = v.getBackground();
        McJoystickDrawable dr = cur instanceof McJoystickDrawable ? (McJoystickDrawable) cur : new McJoystickDrawable();
        dr.setLook(d.icon);
        if (dr != cur) v.setBackground(dr);
    }

    /** Text for the "Look" button in the joystick editor. */
    public static String joystickButtonLabel(ControlData d) {
        String label = McJoystickLooks.labelOf(d.icon);
        return "Look: " + (label != null ? label : "Bedrock frame (default)");
    }
}
