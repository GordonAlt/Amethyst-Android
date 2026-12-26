package net.kdt.pojavlaunch.customcontrols;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import net.kdt.pojavlaunch.R;

/** Modern icon + label adapter for the in-game gear menu. */
public class IngameMenuAdapter extends ArrayAdapter<String> {
    private final int[] icons;

    public IngameMenuAdapter(@NonNull Context context, int resource, @NonNull String[] items, int[] icons) {
        super(context, resource, items);
        this.icons = icons;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = LayoutInflater.from(getContext()).inflate(R.layout.item_ingame_menu, parent, false);
        }
        TextView label = view.findViewById(R.id.ingame_menu_label);
        ImageView icon = view.findViewById(R.id.ingame_menu_icon);
        String item = getItem(position);
        if (label != null) label.setText(item == null ? "" : item);
        if (icon != null && icons != null && position < icons.length) {
            icon.setImageResource(icons[position]);
        }
        return view;
    }
}