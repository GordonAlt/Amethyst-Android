package net.kdt.pojavlaunch.modloaders.modpacks;

import android.graphics.Bitmap;

import java.io.File;

/**
 * A mod file found inside an instance "mods" folder.
 */
public class ModEntry {
    public File file;
    public String fileName;
    public String baseName;
    public String displayName;
    public String version;
    public String modId;
    public String description;
    public String loader;
    public boolean enabled;
    public boolean broken;
    public Bitmap icon;
    public String sha1;
    public long size;

    public String getReadableSize() {
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return String.format(java.util.Locale.US, "%.1f KB", size / 1024f);
        return String.format(java.util.Locale.US, "%.2f MB", size / (1024f * 1024f));
    }
}
