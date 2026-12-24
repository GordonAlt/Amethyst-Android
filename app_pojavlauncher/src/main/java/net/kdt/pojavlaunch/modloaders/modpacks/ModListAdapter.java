package net.kdt.pojavlaunch.modloaders.modpacks;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.utils.AnimUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * RecyclerView adapter that shows the mods of the selected instance.
 */
public class ModListAdapter extends RecyclerView.Adapter<ModListAdapter.ViewHolder> {
    public interface Callback {
        void onModClick(ModEntry mod);
        void onModToggle(ModEntry mod, boolean enable);
        void onModUpdate(ModEntry mod);
        void onModDelete(ModEntry mod);
    }

    private final List<ModEntry> mItems = new ArrayList<>();
    private final Set<ModEntry> mBusy = new HashSet<>();
    private final Set<String> mAnimatedFiles = new HashSet<>();
    private final Callback mCallback;

    public ModListAdapter(Callback callback) {
        mCallback = callback;
        setHasStableIds(true);
    }

    public void submitList(List<ModEntry> entries) {
        mItems.clear();
        mAnimatedFiles.clear();
        if (entries != null) mItems.addAll(entries);
        notifyDataSetChanged();
    }

    public List<ModEntry> getItems() {
        return mItems;
    }

    public void setBusy(ModEntry mod, boolean busy) {
        if (busy) mBusy.add(mod);
        else mBusy.remove(mod);
        int index = mItems.indexOf(mod);
        if (index >= 0) notifyItemChanged(index);
    }

    public void notifyModChanged(ModEntry mod) {
        int index = mItems.indexOf(mod);
        if (index >= 0) notifyItemChanged(index);
        else notifyDataSetChanged();
    }

    @Override
    public long getItemId(int position) {
        ModEntry mod = mItems.get(position);
        return mod.fileName == null ? position : mod.fileName.hashCode();
    }

    @Override
    public int getItemCount() {
        return mItems.size();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_mod, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ModEntry mod = mItems.get(position);
        holder.bind(mod, position);
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private final ImageView mIcon;
        private final TextView mName;
        private final TextView mVersion;
        private final TextView mFile;
        private final Switch mSwitch;
        private final ImageButton mUpdateButton;
        private final ImageButton mMoreButton;
        private final ProgressBar mProgress;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            mIcon = itemView.findViewById(R.id.mod_item_icon);
            mName = itemView.findViewById(R.id.mod_item_name);
            mVersion = itemView.findViewById(R.id.mod_item_version);
            mFile = itemView.findViewById(R.id.mod_item_file);
            mSwitch = itemView.findViewById(R.id.mod_item_switch);
            mUpdateButton = itemView.findViewById(R.id.mod_item_update);
            mMoreButton = itemView.findViewById(R.id.mod_item_more);
            mProgress = itemView.findViewById(R.id.mod_item_progress);
        }

        public void bind(final ModEntry mod, int position) {
            if (mod.icon != null) {
                mIcon.setImageBitmap(mod.icon);
                mIcon.setAlpha(mod.enabled ? 1f : 0.5f);
            } else {
                mIcon.setImageResource(mod.broken ? R.drawable.ic_file : R.drawable.ic_menu_mods);
                mIcon.setAlpha(mod.enabled ? 0.85f : 0.4f);
            }
            mName.setText(mod.displayName);
            String versionLine = "v" + (mod.version == null ? "Unknown" : mod.version);
            if (mod.loader != null && !mod.loader.isEmpty()) versionLine += " · " + mod.loader;
            if (mod.broken) versionLine += " · " + itemView.getContext().getString(R.string.mods_broken_label);
            if (!mod.enabled) versionLine += " · " + itemView.getContext().getString(R.string.mods_disabled_label);
            mVersion.setText(versionLine);
            mFile.setText(mod.fileName + " · " + mod.getReadableSize());

            mSwitch.setOnCheckedChangeListener(null);
            mSwitch.setChecked(mod.enabled);
            mSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked != mod.enabled) mCallback.onModToggle(mod, isChecked);
            });
            mSwitch.setContentDescription(itemView.getContext().getString(R.string.mods_toggle_description, mod.displayName));

            boolean busy = mBusy.contains(mod);
            mProgress.setVisibility(busy ? View.VISIBLE : View.GONE);
            mUpdateButton.setEnabled(!busy);
            mMoreButton.setEnabled(!busy);

            itemView.setOnClickListener(v -> mCallback.onModClick(mod));
            mMoreButton.setOnClickListener(v -> mCallback.onModClick(mod));
            mUpdateButton.setOnClickListener(v -> mCallback.onModUpdate(mod));

            float targetAlpha = mod.enabled ? 1f : 0.55f;
            if (itemView.getAlpha() != targetAlpha) {
                itemView.animate().cancel();
                itemView.animate().alpha(targetAlpha).setDuration(AnimUtils.DURATION_MEDIUM).start();
            }
            if (mAnimatedFiles.add(mod.fileName)) {
                AnimUtils.fadeSlideIn(itemView, position);
            }
        }
    }
}
