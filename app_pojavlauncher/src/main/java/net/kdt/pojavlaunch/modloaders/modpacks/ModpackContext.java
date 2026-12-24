package net.kdt.pojavlaunch.modloaders.modpacks;

import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.prefs.LauncherPreferences;
import net.kdt.pojavlaunch.value.launcherprofiles.LauncherProfiles;
import net.kdt.pojavlaunch.value.launcherprofiles.MinecraftProfile;

import java.io.File;
import java.util.Locale;

/**
 * Describes the currently selected profile / modpack instance and where its files live.
 */
public class ModpackContext {
    public final String profileKey;
    public final MinecraftProfile profile;
    public final File instanceDir;
    public final File modsDir;
    public final InstalledModpack metadata;

    private ModpackContext(String profileKey, MinecraftProfile profile) {
        this.profileKey = profileKey;
        this.profile = profile;
        if (profile == null) {
            this.instanceDir = new File(Tools.DIR_GAME_NEW);
        } else {
            this.instanceDir = Tools.getGameDirPath(profile);
        }
        this.modsDir = new File(instanceDir, "mods");
        this.metadata = InstalledModpack.read(instanceDir);
    }

    public static ModpackContext fromCurrentProfile() {
        LauncherProfiles.load();
        String currentProfile = LauncherPreferences.DEFAULT_PREF == null ? null
                : LauncherPreferences.DEFAULT_PREF.getString(LauncherPreferences.PREF_KEY_CURRENT_PROFILE, null);
        MinecraftProfile profile = null;
        String key = null;
        if (Tools.isValidString(currentProfile) && LauncherProfiles.mainProfileJson != null
                && LauncherProfiles.mainProfileJson.profiles != null) {
            profile = LauncherProfiles.mainProfileJson.profiles.get(currentProfile);
            key = currentProfile;
        }
        return new ModpackContext(key, profile);
    }

    public String getDisplayName() {
        if (profile != null && Tools.isValidString(profile.name)) return profile.name;
        if (metadata != null && Tools.isValidString(metadata.title)) return metadata.title;
        if (profileKey != null) return profileKey;
        return instanceDir.getName();
    }

    public String getVersionId() {
        if (profile != null && Tools.isValidString(profile.lastVersionId)) return profile.lastVersionId;
        if (metadata != null && Tools.isValidString(metadata.modLoaderVersionId)) return metadata.modLoaderVersionId;
        return null;
    }

    public String getMcVersion() {
        if (metadata != null && Tools.isValidString(metadata.mcVersion)) return metadata.mcVersion;
        String versionId = getVersionId();
        if (versionId == null) return null;
        // Common version ids: 1.20.1-forge-47.2.0, fabric-loader-0.15.11-1.20.1, neoforge-21.1.66
        String[] parts = versionId.split("-");
        String matched = null;
        for (String part : parts) {
            if (part.matches("1\\.[0-9]+(\\.[0-9]+)?")) matched = part;
        }
        return matched;
    }

    public String getLoaderType() {
        String versionId = getVersionId();
        if (versionId == null) return null;
        String lower = versionId.toLowerCase(Locale.ROOT);
        if (lower.contains("neoforge")) return "neoforge";
        if (lower.contains("quilt")) return "quilt";
        if (lower.contains("fabric")) return "fabric";
        if (lower.contains("forge")) return "forge";
        return null;
    }

    public String getLoaderDisplayName() {
        String loader = getLoaderType();
        if (loader == null) return null;
        return Character.toUpperCase(loader.charAt(0)) + loader.substring(1);
    }
}
