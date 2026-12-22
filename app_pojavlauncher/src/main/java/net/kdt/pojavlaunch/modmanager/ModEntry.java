package net.kdt.pojavlaunch.modmanager;

import java.io.File;

/** One mod jar in a game directory's mods folder. */
public final class ModEntry {
    public File file;
    /** Path relative to the mods folder, without the ".disabled" suffix. Stable across enable/disable. */
    public String key;
    public boolean enabled;
    public long size;
    public long mtime;
    public String name;
    public String version;
    /** Changed since the last "mark as seen" snapshot. */
    public boolean added, edited;
    public String sha1;

    /** Result of the Modrinth update check. */
    public boolean checkedOnline, knownOnline, hasUpdate;
    public String updateVersion, updateUrl, updateFileName, updateSha1;

    public String fileName() { return file.getName(); }

    public String displayName() { return name != null && !name.isEmpty() ? name : key; }
}
