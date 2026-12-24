package net.kdt.pojavlaunch.customcontrols.theme;

import android.app.AlertDialog;
import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Grid dialog for choosing how the joystick pad looks. */
public final class McJoystickPicker {
    public interface Listener {
        /** lookId is null for the default frame, otherwise an id from McJoystickLooks. */
        void onPicked(String lookId);
    }

    private McJoystickPicker() {}

    public static void show(Context ctx, String currentId, Listener listener) {
        final float d = ctx.getResources().getDisplayMetrics().density;
        final int cell = Math.round(76 * d), gap = Math.round(4 * d), pad = Math.round(12 * d);
        int cols = (int) ((ctx.getResources().getDisplayMetrics().widthPixels * 0.55f) / (cell + 2 * gap));
        cols = Math.max(3, Math.min(7, cols));

        ScrollView scroll = new ScrollView(ctx);
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);
        scroll.addView(root);
        final AlertDialog dialog = new AlertDialog.Builder(ctx)
                .setTitle("Joystick look")
                .setView(scroll)
                .setNegativeButton("Cancel", null)
                .create();

        TextView defHeader = header(ctx, "Default", pad, gap);
        root.addView(defHeader);
        GridLayout defGrid = new GridLayout(ctx);
        defGrid.setColumnCount(cols);
        defGrid.addView(cellFor(ctx, null, "Bedrock frame", cell, gap, currentId == null, v -> {
            listener.onPicked(null);
            dialog.dismiss();
        }));
        root.addView(defGrid);

        String last = null;
        GridLayout grid = null;
        for (final McJoystickLooks.Look l : McJoystickLooks.all()) {
            if (!l.category.equals(last)) {
                last = l.category;
                root.addView(header(ctx, l.category, pad, gap));
                grid = new GridLayout(ctx);
                grid.setColumnCount(cols);
                root.addView(grid);
            }
            grid.addView(cellFor(ctx, l.id, l.label, cell, gap, l.id.equals(currentId), v -> {
                listener.onPicked(l.id);
                dialog.dismiss();
            }));
        }
        dialog.show();
    }

    private static TextView header(Context ctx, String text, int pad, int gap) {
        TextView t = new TextView(ctx);
        t.setText(text);
        t.setTextSize(15);
        t.setPadding(0, pad, 0, gap);
        return t;
    }

    private static View cellFor(Context ctx, String id, String label, int cell, int gap, boolean selected, View.OnClickListener l) {
        LinearLayout wrap = new LinearLayout(ctx);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setGravity(Gravity.CENTER_HORIZONTAL);
        wrap.setPadding(gap, gap, gap, gap);
        if (selected) wrap.setBackgroundColor(0x66FFD54F);
        wrap.setOnClickListener(l);

        FrameLayout sky = new FrameLayout(ctx);          // game-like backdrop so translucent looks are visible
        sky.setBackgroundColor(0xFF4A6FA5);
        View pad = new View(ctx);
        pad.setBackground(new McJoystickDrawable(id));
        sky.addView(pad, new FrameLayout.LayoutParams(cell, cell));
        wrap.addView(sky, new LinearLayout.LayoutParams(cell, cell));

        TextView t = new TextView(ctx);
        t.setText(label);
        t.setTextSize(10);
        t.setGravity(Gravity.CENTER);
        t.setSingleLine(true);
        t.setEllipsize(TextUtils.TruncateAt.END);
        wrap.addView(t, new LinearLayout.LayoutParams(cell, LinearLayout.LayoutParams.WRAP_CONTENT));

        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.setMargins(gap, gap, gap, gap);
        wrap.setLayoutParams(lp);
        return wrap;
    }
}
