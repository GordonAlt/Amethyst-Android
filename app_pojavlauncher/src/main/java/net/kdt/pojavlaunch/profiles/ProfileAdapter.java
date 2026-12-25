package net.kdt.pojavlaunch.profiles;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;

import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.prefs.LauncherPreferences;
import net.kdt.pojavlaunch.value.launcherprofiles.LauncherProfiles;
import net.kdt.pojavlaunch.value.launcherprofiles.MinecraftProfile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import fr.spse.extended_view.ExtendedTextView;

/*
 * Adapter for listing launcher profiles in a Spinner
 */
public class ProfileAdapter extends BaseAdapter {
    private Map<String, MinecraftProfile> mProfiles;
    private final MinecraftProfile dummy = new MinecraftProfile();
    private List<String> mProfileList;
    private ProfileAdapterExtra[] mExtraEntires;

    public ProfileAdapter(ProfileAdapterExtra[] extraEntries) {
        reloadProfiles(extraEntries);
    }
    /*
     * Gets how much profiles are loaded in the adapter right now
     * @returns loaded profile count
     */
    @Override
    public int getCount() {
        return mProfileList.size() + mExtraEntires.length;
    }
    /*
     * Gets the profile at a given index
     * @param position index to retreive
     * @returns MinecraftProfile name or null
     */
    @Override
    public Object getItem(int position) {
        int profileListSize = mProfileList.size();
        int extraPosition = position - profileListSize;
        if(position < profileListSize){
            String profileName = mProfileList.get(position);
            if(mProfiles.containsKey(profileName)) return profileName;
        }else if(extraPosition >= 0 && extraPosition < mExtraEntires.length) {
            return mExtraEntires[extraPosition];
        }
        return null;
    }



    public int resolveProfileIndex(String name) {
        return mProfileList.indexOf(name);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public int getViewTypeCount() {
        return 2;
    }

    @Override
    public int getItemViewType(int position) {
        return getItem(position) instanceof ProfileAdapterExtra ? 1 : 0;
    }

    @Override
    public void notifyDataSetChanged() {
        mProfiles = new HashMap<>(LauncherProfiles.mainProfileJson.profiles);
        mProfileList = new ArrayList<>(Arrays.asList(mProfiles.keySet().toArray(new String[0])));
        super.notifyDataSetChanged();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View v = convertView;
        if (v == null) v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_profile_dropdown, parent, false);
        bindDropdownRow(v, getItem(position));
        return v;
    }

    /** Bind one rounded row of the profile dropdown panel */
    private void bindDropdownRow(View v, Object object) {
        View root = v.findViewById(R.id.profile_item_root);
        View iconFrame = v.findViewById(R.id.profile_item_icon_frame);
        ImageView icon = v.findViewById(R.id.profile_item_icon);
        TextView name = v.findViewById(R.id.profile_item_name);
        TextView version = v.findViewById(R.id.profile_item_version);
        ImageView check = v.findViewById(R.id.profile_item_check);
        if (root == null || iconFrame == null || icon == null || name == null || version == null || check == null) return;

        Context context = v.getContext();
        if (object instanceof String) {
            String nm = (String) object;
            MinecraftProfile minecraftProfile = mProfiles.get(nm);
            if (minecraftProfile == null) minecraftProfile = dummy;
            Drawable profileIcon = ProfileIconCache.fetchIcon(context.getResources(), nm, minecraftProfile.icon);
            String profileName = resolveProfileName(minecraftProfile);
            String versionName = resolveVersionName(context, minecraftProfile);
            String loader = resolveLoader(minecraftProfile.lastVersionId);

            String title;
            String subtitle;
            if (profileName != null) {
                title = profileName;
                subtitle = versionName;
                if (subtitle == null) subtitle = loader;
                else if (loader != null) subtitle = subtitle + " \u2022 " + loader;
            } else {
                title = versionName != null ? versionName : nm;
                subtitle = loader;
            }

            String selectedProfile = LauncherPreferences.DEFAULT_PREF.getString(LauncherPreferences.PREF_KEY_CURRENT_PROFILE, "");
            boolean selected = selectedProfile.equals(nm);
            iconFrame.setBackgroundResource(R.drawable.launcher_dropdown_icon_bg);
            icon.setColorFilter(null);
            icon.setImageDrawable(profileIcon);
            name.setText(title);
            name.setTextColor(ContextCompat.getColor(context, selected ? R.color.mc_green_light : R.color.primary_text));
            if (subtitle != null && !subtitle.isEmpty()) {
                version.setText(subtitle);
                version.setVisibility(View.VISIBLE);
            } else {
                version.setVisibility(View.GONE);
            }
            check.setImageResource(R.drawable.ic_check_accent);
            check.setVisibility(selected ? View.VISIBLE : View.GONE);
            root.setActivated(selected);
        } else if (object instanceof ProfileAdapterExtra) {
            ProfileAdapterExtra extra = (ProfileAdapterExtra) object;
            iconFrame.setBackgroundResource(R.drawable.launcher_dropdown_plus_bg);
            icon.setImageDrawable(extra.icon);
            icon.setColorFilter(ContextCompat.getColor(context, R.color.mc_green_light));
            name.setText(extra.name);
            name.setTextColor(ContextCompat.getColor(context, R.color.primary_text));
            version.setVisibility(View.GONE);
            check.setVisibility(View.GONE);
            root.setActivated(false);
        }
    }

    private static String resolveProfileName(MinecraftProfile minecraftProfile) {
        // Historically, the profile name "New" was hardcoded as the default profile name
        // We consider "New" the same as putting no name at all
        return (Tools.isValidString(minecraftProfile.name) && !"New".equalsIgnoreCase(minecraftProfile.name))
                ? minecraftProfile.name : null;
    }

    private static String resolveVersionName(Context context, MinecraftProfile minecraftProfile) {
        String versionName = minecraftProfile.lastVersionId;
        if (MinecraftProfile.LATEST_RELEASE.equalsIgnoreCase(versionName))
            return context.getString(R.string.profiles_latest_release);
        if (MinecraftProfile.LATEST_SNAPSHOT.equalsIgnoreCase(versionName))
            return context.getString(R.string.profiles_latest_snapshot);
        return versionName;
    }

    private static String resolveLoader(String versionName) {
        if (versionName == null) return null;
        String lower = versionName.toLowerCase();
        if (lower.contains("fabric")) return "Fabric";
        if (lower.contains("quilt")) return "Quilt";
        if (lower.contains("neoforge")) return "NeoForge";
        if (lower.contains("forge")) return "Forge";
        return null;
    }

    /** Bind the compact collapsed view (the profile card itself), kept on an ExtendedTextView */
    public void setViewProfile(View v, String nm, boolean displaySelection) {
        MinecraftProfile minecraftProfile = mProfiles.get(nm);
        if(minecraftProfile == null) minecraftProfile = dummy;
        Drawable cachedIcon = ProfileIconCache.fetchIcon(v.getResources(), nm, minecraftProfile.icon);

        String profileName = resolveProfileName(minecraftProfile);
        String versionName = resolveVersionName(v.getContext(), minecraftProfile);
        String text;
        if (versionName == null && profileName != null)
            text = profileName;
        else if (versionName != null && profileName == null)
            text = versionName;
        else text = String.format("%s - %s", profileName, versionName);

        if (v instanceof ExtendedTextView) {
            ExtendedTextView extendedTextView = (ExtendedTextView) v;
            extendedTextView.setCompoundDrawablesRelative(cachedIcon, null, extendedTextView.getCompoundsDrawables()[2], null);
            extendedTextView.setText(text);
            // Only tint the row when asked; the collapsed profile card keeps its XML background
            if(displaySelection){
                String selectedProfile = LauncherPreferences.DEFAULT_PREF.getString(LauncherPreferences.PREF_KEY_CURRENT_PROFILE,"");
                extendedTextView.setBackgroundColor(selectedProfile.equals(nm) ? ColorUtils.setAlphaComponent(Color.WHITE,60) : Color.TRANSPARENT);
            }
        }
    }

    public void setViewExtra(View v, ProfileAdapterExtra extra) {
        if (v instanceof ExtendedTextView) {
            ExtendedTextView extendedTextView = (ExtendedTextView) v;
            extendedTextView.setCompoundDrawablesRelative(extra.icon, null, extendedTextView.getCompoundsDrawables()[2], null);
            extendedTextView.setText(extra.name);
            extendedTextView.setBackgroundColor(Color.TRANSPARENT);
        }
    }

    public void setView(View v, Object object, boolean displaySelection) {
        if(object instanceof String) {
            setViewProfile(v, (String) object, displaySelection);
        }else if(object instanceof ProfileAdapterExtra) {
            setViewExtra(v, (ProfileAdapterExtra) object);
        }
    }

    /** Reload profiles from the file */
    public void reloadProfiles(){
        LauncherProfiles.load();
        mProfiles = new HashMap<>(LauncherProfiles.mainProfileJson.profiles);
        mProfileList = new ArrayList<>(Arrays.asList(mProfiles.keySet().toArray(new String[0])));
        notifyDataSetChanged();
    }

    /** Reload profiles from the file, with additional extra entries */
    public void reloadProfiles(ProfileAdapterExtra[] extraEntries) {
        if(extraEntries == null) mExtraEntires = new ProfileAdapterExtra[0];
        else mExtraEntires = extraEntries;
        this.reloadProfiles();
    }
}
