package net.kdt.pojavlaunch.modloaders.modpacks;

import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.modloaders.modpacks.models.Constants;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

/**
 * Metadata stored inside a modpack instance folder so the launcher can later
 * find the pack source and check for updates.
 */
public class InstalledModpack {
    public static final String META_FILE = ".amethyst_modpack.json";

    public int apiSource = -1;
    public String projectId;
    public String versionId;
    public String versionName;
    public String title;
    public String mcVersion;
    public String modLoaderVersionId;
    public String[] packFiles;
    public long updatedAt;

    public boolean hasUpdateSource() {
        return projectId != null && !projectId.trim().isEmpty()
                && (apiSource == Constants.SOURCE_MODRINTH || apiSource == Constants.SOURCE_CURSEFORGE);
    }

    public static InstalledModpack read(File instanceDir) {
        if (instanceDir == null) return null;
        File metaFile = new File(instanceDir, META_FILE);
        if (!metaFile.isFile()) return null;
        try (FileInputStream inputStream = new FileInputStream(metaFile)) {
            String json = Tools.read(inputStream);
            if (json == null || json.trim().isEmpty()) return null;
            InstalledModpack metadata = Tools.GLOBAL_GSON.fromJson(json, InstalledModpack.class);
            if (metadata == null) return null;
            return metadata;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public void write(File instanceDir) throws IOException {
        if (instanceDir == null) return;
        if (!instanceDir.exists() && !instanceDir.mkdirs())
            throw new IOException("Cannot create instance directory: " + instanceDir.getAbsolutePath());
        updatedAt = System.currentTimeMillis();
        Tools.write(new File(instanceDir, META_FILE).getAbsolutePath(), Tools.GLOBAL_GSON.toJson(this));
    }
}
