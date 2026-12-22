package net.kdt.pojavlaunch.modmanager;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/** Finds out whether a newer version of the installed modpack exists (Modrinth, or CurseForge with an API key). */
public final class ModpackUpdates {
    private ModpackUpdates() {}

    public static final class Info {
        public boolean known;            // we could look the pack up
        public boolean updateAvailable;
        public String currentName, latestId, latestName, pageUrl, message;
        public String projectId;         // resolved project id (needed to install the update)
    }

    public static Info check(ModpackSource s, String curseforgeKey) throws IOException {
        Info info = new Info();
        info.currentName = s.versionName;
        if (s.apiSource == 1) return checkCurseforge(s, curseforgeKey, info);
        return checkModrinth(s, info);
    }

    private static Info checkModrinth(ModpackSource s, Info info) throws IOException {
        String projectId = s.projectId, currentId = s.versionId;
        if (projectId == null || projectId.isEmpty()) {
            if (s.sha1 == null) { info.message = "Unknown source: this pack was installed before update tracking."; return info; }
            try {
                Map<String, Object> v = Json.map(Json.parse(Http.get(Http.MODRINTH + "/version_file/" + s.sha1 + "?algorithm=sha1", null)));
                projectId = Json.str(v, "project_id");
                currentId = Json.str(v, "id");
                if (info.currentName == null) info.currentName = Json.str(v, "version_number");
            } catch (Http.HttpException e) {
                if (e.code == 404) { info.message = "This file is not on Modrinth, so updates can't be tracked."; return info; }
                throw e;
            }
        }
        if (projectId == null || projectId.isEmpty()) { info.message = "Unknown source."; return info; }
        info.projectId = projectId;
        info.known = true;
        info.pageUrl = "https://modrinth.com/project/" + projectId;
        List<Object> versions = Json.list(Json.parse(Http.get(Http.MODRINTH + "/project/" + projectId + "/version", null)));
        Map<String, Object> newest = null;
        int newestPos = -1, currentPos = -1;
        if (versions != null) {
            for (int i = 0; i < versions.size(); i++) {
                Map<String, Object> v = Json.map(versions.get(i));
                if (v == null) continue;
                String id = Json.str(v, "id");
                if (id != null && id.equals(currentId)) currentPos = i;
                String date = Json.str(v, "date_published");
                if (newest == null || (date != null && date.compareTo(Json.str(newest, "date_published") == null ? "" : Json.str(newest, "date_published")) > 0)) {
                    newest = v;
                    newestPos = i;
                }
            }
        }
        if (newest == null) { info.message = "No versions found."; return info; }
        info.latestId = Json.str(newest, "id");
        info.latestName = Json.str(newest, "version_number");
        if (info.currentName == null && currentPos >= 0) info.currentName = Json.str(Json.map(versions.get(currentPos)), "version_number");
        if (currentId != null && currentId.equals(info.latestId)) {
            info.message = "Up to date.";
        } else if (currentPos >= 0 && currentPos != newestPos) {
            String curDate = Json.str(Json.map(versions.get(currentPos)), "date_published");
            String newDate = Json.str(newest, "date_published");
            info.updateAvailable = curDate == null || newDate == null || newDate.compareTo(curDate) > 0;
            info.message = info.updateAvailable ? "Update available." : "Up to date.";
        } else {
            info.message = "Latest version is " + info.latestName + " (couldn't match your installed version).";
        }
        return info;
    }

    private static Info checkCurseforge(ModpackSource s, String key, Info info) throws IOException {
        if (s.projectId == null || s.projectId.isEmpty()) { info.message = "Unknown source: CurseForge zip imports can't be tracked."; return info; }
        info.projectId = s.projectId;
        info.pageUrl = "https://www.curseforge.com/projects/" + s.projectId;
        if (key == null || key.isEmpty() || key.equals("DUMMY")) { info.message = "Needs a CurseForge API key in the build to check updates."; return info; }
        info.known = true;
        Map<String, Object> root = Json.map(Json.parse(Http.get(Http.CURSEFORGE + "/mods/" + s.projectId + "/files?pageSize=50", key)));
        List<Object> data = root == null ? null : Json.list(root.get("data"));
        Map<String, Object> newest = null;
        if (data != null) {
            for (Object o : data) {
                Map<String, Object> f = Json.map(o);
                if (f == null || Boolean.TRUE.equals(f.get("isServerPack"))) continue;
                String date = Json.str(f, "fileDate");
                if (newest == null || (date != null && date.compareTo(Json.str(newest, "fileDate") == null ? "" : Json.str(newest, "fileDate")) > 0)) newest = f;
            }
        }
        if (newest == null) { info.message = "No files found."; return info; }
        info.latestId = Json.str(newest, "id");
        info.latestName = Json.str(newest, "displayName");
        if (s.versionId != null && s.versionId.equals(info.latestId)) {
            info.message = "Up to date.";
        } else if (s.versionId != null) {
            info.updateAvailable = true;
            info.message = "Update available.";
        } else {
            info.message = "Latest file is " + info.latestName + ".";
        }
        return info;
    }
}
