package net.kdt.pojavlaunch.customcontrols.theme;

import android.app.AlertDialog;
import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Grid dialog that lets the user pick one of the built-in pixel icons for a control button. */
public final class McIconPicker {
    public interface Listener {
        /** iconId is null for "Auto", McIcons.NONE for "text label only", otherwise an icon id. */
        void onPicked(String iconId);
    }

    private McIconPicker() {}

    public static void show(Context ctx, String currentId, Listener listener) {
        final float d = ctx.getResources().getDisplayMetrics().density;
        final int cell = Math.round(60 * d);
        final int gap = Math.round(4 * d);
        final int pad = Math.round(12 * d);
        int cols = (int) ((ctx.getResources().getDisplayMetrics().widthPixels * 0.55f) / (cell + 2 * gap));
        cols = Math.max(3, Math.min(8, cols));

        ScrollView scroll = new ScrollView(ctx);
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);
        scroll.addView(root);

        final AlertDialog dialog = new AlertDialog.Builder(ctx)
                .setTitle("Choose icon")
                .setView(scroll)
                .setNegativeButton("Cancel", null)
                .create();

        LinearLayout top = new LinearLayout(ctx);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.addView(choice(ctx, "Auto", currentId == null || currentId.isEmpty(), v -> {
            listener.onPicked(null);
            dialog.dismiss();
        }), new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(choice(ctx, "No icon (text)", McIcons.NONE.equals(currentId), v -> {
            listener.onPicked(McIcons.NONE);
            dialog.dismiss();
        }), new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(top);

        String lastCategory = null;
        GridLayout grid = null;
        for (final McIcons.Entry e : McIcons.all()) {
            if (!e.category.equals(lastCategory)) {
                lastCategory = e.category;
                TextView header = new TextView(ctx);
                header.setText(e.category);
                header.setTextSize(15);
                header.setPadding(0, pad, 0, gap);
                root.addView(header);
                grid = new GridLayout(ctx);
                grid.setColumnCount(cols);
                root.addView(grid);
            }
            grid.addView(cellFor(ctx, e, cell, gap, e.id.equals(currentId), v -> {
                listener.onPicked(e.id);
                dialog.dismiss();
            }));
        }
        dialog.show();
    }

    private static Button choice(Context ctx, String text, boolean selected, View.OnClickListener l) {
        Button b = new Button(ctx);
        b.setText(selected ? text + "  \u2713" : text);
        b.setAllCaps(false);
        b.setOnClickListener(l);
        return b;
    }

    private static View cellFor(Context ctx, McIcons.Entry e, int cell, int gap, boolean selected, View.OnClickListener l) {
        LinearLayout wrap = new LinearLayout(ctx);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setGravity(Gravity.CENTER_HORIZONTAL);
        wrap.setPadding(gap, gap, gap, gap);
        if (selected) wrap.setBackgroundColor(0x66FFD54F);
        wrap.setOnClickListener(l);

        View icon = new View(ctx);
        McButtonDrawable drawable = new McButtonDrawable();
        drawable.configure(e.art, e.id.hashCode());
        icon.setBackground(drawable);
        wrap.addView(icon, new LinearLayout.LayoutParams(cell, cell));

        TextView label = new TextView(ctx);
        label.setText(e.label);
        label.setTextSize(10);
        label.setGravity(Gravity.CENTER);
        label.setSingleLine(true);
        label.setEllipsize(TextUtils.TruncateAt.END);
        wrap.addView(label, new LinearLayout.LayoutParams(cell, LinearLayout.LayoutParams.WRAP_CONTENT));

        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.setMargins(gap, gap, gap, gap);
        wrap.setLayoutParams(lp);
        return wrap;
    }
}
