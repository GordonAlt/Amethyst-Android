package net.kdt.pojavlaunch.customcontrols;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.preference.PreferenceManager;

import net.kdt.pojavlaunch.LwjglGlfwKeycode;
import net.kdt.pojavlaunch.prefs.LauncherPreferences;
import net.kdt.pojavlaunch.value.launcherprofiles.LauncherProfiles;
import net.kdt.pojavlaunch.value.launcherprofiles.MinecraftProfile;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.modloaders.modpacks.ModpackContext;
import net.kdt.pojavlaunch.utils.MCOptionUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class KeybindActionScanner {

    public static class Action {
        public String id;
        public String label;
        public String category;
        public String source;
        public int boundKey;
    }

    // Last scan statistics, for the picker count line.
    public static volatile int lastJarsScanned = 0;
    public static volatile int lastModsWithActions = 0;
    public static volatile int lastActionsFound = 0;
    public static volatile File lastInstanceDir = null;

    public static List<Action> scanActions() {
        return scanActions(null);
    }

    public static List<Action> scanActions(Context context) {
        Map<String, Action> byId = new LinkedHashMap<>();
        addBuiltin(byId);

        // Resolve the instance dir for the selected/active profile, not the global default.
        File instanceDir = resolveInstanceDir(context);
        lastInstanceDir = instanceDir;
        File modsDir = new File(instanceDir, "mods");

        int jarsScanned = 0;
        int modsWithActions = 0;
        File[] jars = modsDir.isDirectory() ? modsDir.listFiles(f -> f != null && f.isFile()
                && f.getName().toLowerCase().endsWith(".jar")) : null;
        Log.i("KeybindActionScanner", "Scanning mods in " + modsDir + " (" + (jars == null ? 0 : jars.length) + " jars)");
        if (jars != null) {
            for (File jar : jars) {
                jarsScanned++;
                boolean contributed = false;
                try (ZipFile zf = new ZipFile(jar)) {
                    java.util.Enumeration<? extends ZipEntry> entries = zf.entries();
                    while (entries.hasMoreElements()) {
                        ZipEntry e = entries.nextElement();
                        if (e.isDirectory()) continue;
                        String path = e.getName().replace('\\', '/');
                        String lower = path.toLowerCase();
                        int langIdx = lower.indexOf("/lang/");
                        if (langIdx < 0) continue;
                        String afterLang = path.substring(langIdx + "/lang/".length());
                        if (afterLang.isEmpty() || afterLang.contains("/")) continue; // no extra nesting
                        String baseName = afterLang.toLowerCase();
                        boolean isLang = baseName.equals("en_us.lang") || baseName.equals("en.lang");
                        boolean isJson = baseName.equals("en_us.json") || baseName.equals("en.json");
                        if (!isLang && !isJson) continue;

                        Map<String, String> categoryMap = new HashMap<>();
                        Map<String, String> labels = new LinkedHashMap<>();
                        if (isJson) {
                            StringBuilder sb = new StringBuilder();
                            try (BufferedReader br = new BufferedReader(new InputStreamReader(zf.getInputStream(e), StandardCharsets.UTF_8))) {
                                String line;
                                while ((line = br.readLine()) != null) sb.append(line).append('\n');
                            } catch (Throwable ignored) {
                            }
                            try {
                                org.json.JSONObject obj = new org.json.JSONObject(sb.toString());
                                java.util.Iterator<String> it = obj.keys();
                                while (it.hasNext()) {
                                    String key = it.next();
                                    String val = obj.optString(key, "");
                                    if (key.startsWith("key.categories.")) {
                                        categoryMap.put(key.substring("key.categories.".length()), val);
                                    } else if (key.startsWith("key.")) {
                                        labels.put(key.substring(4), val);
                                    }
                                }
                            } catch (Throwable ignored) {
                            }
                        } else {
                            try (BufferedReader br = new BufferedReader(new InputStreamReader(zf.getInputStream(e), StandardCharsets.UTF_8))) {
                                String line;
                                while ((line = br.readLine()) != null) {
                                    int eq = line.indexOf('=');
                                    if (eq < 0) continue;
                                    String key = line.substring(0, eq).trim();
                                    String val = line.substring(eq + 1).trim();
                                    if (key.startsWith("key.categories.")) {
                                        categoryMap.put(key.substring("key.categories.".length()), val);
                                    } else if (key.startsWith("key.")) {
                                        labels.put(key.substring(4), val);
                                    }
                                }
                            } catch (Throwable ignored) {
                            }
                        }

                        String modId = extractModId(path);
                        String category = modId;
                        if (categoryMap.containsKey(modId)) category = categoryMap.get(modId);
                        else if (!categoryMap.isEmpty()) category = categoryMap.values().iterator().next();

                        for (Map.Entry<String, String> ae : labels.entrySet()) {
                            String id = ae.getKey();
                            if (byId.containsKey(id)) continue;
                            Action a = new Action();
                            a.id = id;
                            a.label = ae.getValue();
                            if (a.label == null || a.label.trim().isEmpty()) a.label = id;
                            a.category = (category == null || category.isEmpty()) ? "Mods" : category;
                            a.source = modId;
                            byId.put(id, a);
                            contributed = true;
                        }
                    }
                } catch (Throwable t) {
                    Log.w("KeybindActionScanner", "Failed to scan jar: " + jar.getName() + " : " + t);
                }
                if (contributed) modsWithActions++;
            }
        }

        // bound keys from options.txt of the selected profile
        try {
            MCOptionUtils.load(instanceDir.getAbsolutePath());
        } catch (Throwable ignored) {
        }
        for (Action a : byId.values()) {
            String v = null;
            try {
                v = MCOptionUtils.get("key_key." + a.id);
            } catch (Throwable ignored) {
            }
            int code = 0;
            if (v != null) {
                try {
                    code = parseOptionKeyValue(v);
                } catch (Throwable ignored) {
                }
            }
            a.boundKey = code;
        }

        // Include any keybind present in options.txt that has no lang label,
        // falling back to the keybind id as the label so nothing is hidden.
        try {
            java.io.File optFile = new java.io.File(instanceDir, "options.txt");
            Map<String, String> opts = readOptions(optFile);
            for (Map.Entry<String, String> e : opts.entrySet()) {
                if (!e.getKey().startsWith("key_key.")) continue;
                String id = e.getKey().substring("key_key.".length());
                if (byId.containsKey(id)) continue;
                Action a = new Action();
                a.id = id;
                a.label = id;
                a.category = "Mods";
                a.source = "options.txt";
                try {
                    a.boundKey = parseOptionKeyValue(e.getValue());
                } catch (Throwable ignored) {
                    a.boundKey = 0;
                }
                byId.put(id, a);
            }
        } catch (Throwable ignored) {
        }

        lastJarsScanned = jarsScanned;
        lastModsWithActions = modsWithActions;
        lastActionsFound = byId.size();
        Log.i("KeybindActionScanner", "Scanned " + jarsScanned + " jars, found " + lastActionsFound
                + " actions from " + modsWithActions + " mods (instanceDir=" + instanceDir + ")");

        return new ArrayList<>(byId.values());
    }

    private static void addBuiltin(Map<String, Action> byId) {
        String[][] builtins = {
                {"sneak", "Sneak", "Vanilla"},
                {"sprint", "Sprint", "Vanilla"},
                {"jump", "Jump", "Vanilla"},
                {"inventory", "Inventory", "Vanilla"},
                {"chat", "Chat", "Vanilla"},
                {"playerlist", "Player List", "Vanilla"},
                {"drop", "Drop Item", "Vanilla"},
                {"attack", "Attack", "Vanilla"},
                {"use", "Use Item", "Vanilla"},
                {"pickBlock", "Pick Block", "Vanilla"},
                {"hotbar1", "Hotbar 1", "Vanilla"},
                {"hotbar2", "Hotbar 2", "Vanilla"},
                {"hotbar3", "Hotbar 3", "Vanilla"},
                {"hotbar4", "Hotbar 4", "Vanilla"},
                {"hotbar5", "Hotbar 5", "Vanilla"},
                {"hotbar6", "Hotbar 6", "Vanilla"},
                {"hotbar7", "Hotbar 7", "Vanilla"},
                {"hotbar8", "Hotbar 8", "Vanilla"},
                {"hotbar9", "Hotbar 9", "Vanilla"},
                {"fullscreen", "Fullscreen", "Vanilla"},
                {"screenshot", "Screenshot", "Vanilla"},
                {"smoothCamera", "Smooth Camera", "Vanilla"},
                {"togglePerspective", "Toggle Perspective", "Vanilla"}
        };
        for (String[] b : builtins) {
            if (byId.containsKey(b[0])) continue;
            Action a = new Action();
            a.id = b[0];
            a.label = b[1];
            a.category = b[2];
            a.source = "Vanilla";
            byId.put(a.id, a);
        }
    }

    private static String extractModId(String path) {
        String p = path;
        int assets = p.indexOf("assets/");
        if (assets >= 0) {
            String rest = p.substring(assets + "assets/".length());
            int slash = rest.indexOf('/');
            if (slash > 0) return rest.substring(0, slash);
        }
        return "mod";
    }

    public static int bindAction(Action action) {
        if (action == null) return 0;
        return ensureBinding(action, null, false);
    }

    public static int ensureBinding(Action action, Context context, boolean showToast) {
        if (action == null) return 0;
        int code = ensureActionBinding(action.id, null, context, showToast);
        action.boundKey = code;
        return code;
    }

    public static int resolveActionKey(String actionId, ControlData data, Context context) {
        return ensureActionBinding(actionId, data, context, false);
    }

    public static int ensureActionBinding(String actionId, ControlData data, Context context, boolean showToast) {
        if (actionId == null || actionId.trim().isEmpty()) return 0;
        File instanceDir = resolveInstanceDir(context);
        lastInstanceDir = instanceDir;
        File optFile = new File(instanceDir, "options.txt");
        Map<String, String> opts = readOptions(optFile);
        String keyName = "key_key." + actionId;
        int code = parseOptionKeyValue(opts.get(keyName));
        if (!isSupportedSendableKey(code)) {
            // Build the set of keys already used by other actions.
            Set<Integer> used = new TreeSet<>();
            for (Map.Entry<String, String> e : opts.entrySet()) {
                if (e.getKey().startsWith("key_key.")) {
                    used.add(parseOptionKeyValue(e.getValue()));
                }
            }
            int[] candidates = spareKeyCandidates();
            int chosen = -1;
            for (int c : candidates) {
                if (!used.contains(c)) {
                    chosen = c;
                    break;
                }
            }
            if (chosen == -1) chosen = (candidates.length > 0) ? candidates[0] : LwjglGlfwKeycode.GLFW_KEY_F6;
            opts.put(keyName, String.valueOf(chosen));
            writeOptions(optFile, opts);
            try {
                MCOptionUtils.load(instanceDir.getAbsolutePath());
                MCOptionUtils.set(keyName, String.valueOf(chosen));
                MCOptionUtils.save();
                MCOptionUtils.load(instanceDir.getAbsolutePath());
            } catch (Throwable ignored) {
            }
            code = chosen;
            Log.i("KeybindActionScanner", "Assigned spare key " + chosen + " to action " + actionId);
            if (showToast) {
                try {
                    android.widget.Toast.makeText(
                            context == null ? null : context,
                            "Binding set for " + actionId + ": key " + chosen,
                            android.widget.Toast.LENGTH_SHORT).show();
                } catch (Throwable ignored) {
                }
            }
        }
        if (data != null) {
            if (data.keycodes == null || data.keycodes.length < 1) {
                data.keycodes = new int[]{code, LwjglGlfwKeycode.GLFW_KEY_UNKNOWN, LwjglGlfwKeycode.GLFW_KEY_UNKNOWN, LwjglGlfwKeycode.GLFW_KEY_UNKNOWN};
            } else {
                data.keycodes[0] = code;
            }
        }
        Log.i("KeybindAction", "Resolved action " + actionId + " -> key " + code);
        return code;
    }

    public static boolean isSupportedSendableKey(int code) {
        return code > 0 && code <= LwjglGlfwKeycode.GLFW_KEY_LAST;
    }

    public static int[] spareKeyCandidates() {
        java.util.List<Integer> list = new java.util.ArrayList<>();
        for (char c = 'A'; c <= 'Z'; c++) list.add((int) c);
        for (char c = '0'; c <= '9'; c++) list.add((int) c);
        for (int i = 0; i < 12; i++) list.add(LwjglGlfwKeycode.GLFW_KEY_F1 + i);
        int[] extras = new int[] {
                LwjglGlfwKeycode.GLFW_KEY_TAB, LwjglGlfwKeycode.GLFW_KEY_ENTER, LwjglGlfwKeycode.GLFW_KEY_SPACE,
                LwjglGlfwKeycode.GLFW_KEY_BACKSPACE, LwjglGlfwKeycode.GLFW_KEY_INSERT, LwjglGlfwKeycode.GLFW_KEY_DELETE,
                LwjglGlfwKeycode.GLFW_KEY_HOME, LwjglGlfwKeycode.GLFW_KEY_END, LwjglGlfwKeycode.GLFW_KEY_PAGE_UP,
                LwjglGlfwKeycode.GLFW_KEY_PAGE_DOWN, LwjglGlfwKeycode.GLFW_KEY_LEFT, LwjglGlfwKeycode.GLFW_KEY_RIGHT,
                LwjglGlfwKeycode.GLFW_KEY_UP, LwjglGlfwKeycode.GLFW_KEY_DOWN, LwjglGlfwKeycode.GLFW_KEY_LEFT_SHIFT,
                LwjglGlfwKeycode.GLFW_KEY_RIGHT_SHIFT, LwjglGlfwKeycode.GLFW_KEY_LEFT_CONTROL, LwjglGlfwKeycode.GLFW_KEY_RIGHT_CONTROL,
                LwjglGlfwKeycode.GLFW_KEY_LEFT_ALT, LwjglGlfwKeycode.GLFW_KEY_RIGHT_ALT, LwjglGlfwKeycode.GLFW_KEY_COMMA,
                LwjglGlfwKeycode.GLFW_KEY_PERIOD, LwjglGlfwKeycode.GLFW_KEY_SLASH, LwjglGlfwKeycode.GLFW_KEY_SEMICOLON,
                LwjglGlfwKeycode.GLFW_KEY_APOSTROPHE, LwjglGlfwKeycode.GLFW_KEY_LEFT_BRACKET, LwjglGlfwKeycode.GLFW_KEY_RIGHT_BRACKET,
                LwjglGlfwKeycode.GLFW_KEY_BACKSLASH, LwjglGlfwKeycode.GLFW_KEY_MINUS, LwjglGlfwKeycode.GLFW_KEY_EQUAL,
                LwjglGlfwKeycode.GLFW_KEY_GRAVE_ACCENT
        };
        for (int e : extras) list.add(e);
        // De-duplicate while preserving order.
        java.util.LinkedHashSet<Integer> set = new java.util.LinkedHashSet<>(list);
        int[] out = new int[set.size()];
        int i = 0;
        for (int v : set) out[i++] = v;
        return out;
    }

    public static int parseOptionKeyValue(String raw) {
        if (raw == null) return 0;
        String s = raw.trim();
        if (s.isEmpty()) return 0;
        try {
            return Integer.parseInt(s);
        } catch (Throwable ignored) {
        }
        String lower = s.toLowerCase();
        if (lower.startsWith("key.keyboard.") || lower.startsWith("key.mouse.")) {
            if (lower.startsWith("key.mouse.")) return -1;
            String name = lower.substring(lower.lastIndexOf('.') + 1);
            return keyNameToGlfw(name);
        }
        // Some files store just the key name without the key.keyboard prefix.
        return keyNameToGlfw(lower);
    }

    private static int keyNameToGlfw(String name) {
        if (name == null) return 0;
        name = name.trim().toLowerCase();
        if (name.isEmpty()) return 0;
        if (name.length() == 1) {
            char c = name.charAt(0);
            if (c >= 'a' && c <= 'z') return 'A' + (c - 'a');
            if (c >= '0' && c <= '9') return '0' + (c - '0');
        }
        if (name.startsWith("f")) {
            try {
                int n = Integer.parseInt(name.substring(1));
                if (n >= 1 && n <= 24) return LwjglGlfwKeycode.GLFW_KEY_F1 + (n - 1);
            } catch (Throwable ignored) {
            }
        }
        switch (name) {
            case "left": case "left arrow": return LwjglGlfwKeycode.GLFW_KEY_LEFT;
            case "right": case "right arrow": return LwjglGlfwKeycode.GLFW_KEY_RIGHT;
            case "up": case "up arrow": return LwjglGlfwKeycode.GLFW_KEY_UP;
            case "down": case "down arrow": return LwjglGlfwKeycode.GLFW_KEY_DOWN;
            case "tab": return LwjglGlfwKeycode.GLFW_KEY_TAB;
            case "enter": case "return": return LwjglGlfwKeycode.GLFW_KEY_ENTER;
            case "space": case "spacebar": return LwjglGlfwKeycode.GLFW_KEY_SPACE;
            case "backspace": return LwjglGlfwKeycode.GLFW_KEY_BACKSPACE;
            case "escape": case "esc": return LwjglGlfwKeycode.GLFW_KEY_ESCAPE;
            case "shift": case "left shift": return LwjglGlfwKeycode.GLFW_KEY_LEFT_SHIFT;
            case "right shift": return LwjglGlfwKeycode.GLFW_KEY_RIGHT_SHIFT;
            case "control": case "ctrl": case "left control": case "left ctrl": return LwjglGlfwKeycode.GLFW_KEY_LEFT_CONTROL;
            case "right control": case "right ctrl": return LwjglGlfwKeycode.GLFW_KEY_RIGHT_CONTROL;
            case "alt": case "left alt": return LwjglGlfwKeycode.GLFW_KEY_LEFT_ALT;
            case "right alt": return LwjglGlfwKeycode.GLFW_KEY_RIGHT_ALT;
            case "home": return LwjglGlfwKeycode.GLFW_KEY_HOME;
            case "end": return LwjglGlfwKeycode.GLFW_KEY_END;
            case "pageup": case "page up": return LwjglGlfwKeycode.GLFW_KEY_PAGE_UP;
            case "pagedown": case "page down": return LwjglGlfwKeycode.GLFW_KEY_PAGE_DOWN;
            case "insert": return LwjglGlfwKeycode.GLFW_KEY_INSERT;
            case "delete": case "del": return LwjglGlfwKeycode.GLFW_KEY_DELETE;
            default: return 0;
        }
    }

    public static File resolveInstanceDir(Context context) {
        // Prefer the active in-game profile when the picker is opened over a running game.
        try {
            if (context != null && context.getClass().getName().equals("net.kdt.pojavlaunch.MainActivity")) {
                java.lang.reflect.Field f = context.getClass().getDeclaredField("minecraftProfile");
                f.setAccessible(true);
                Object profile = f.get(context);
                if (profile instanceof MinecraftProfile) {
                    File d = Tools.getGameDirPath((MinecraftProfile) profile);
                    if (d != null) return d;
                }
            }
        } catch (Throwable ignored) {
        }
        // Fall back to the launcher's selected profile.
        if (LauncherPreferences.DEFAULT_PREF == null && context != null) {
            try {
                LauncherPreferences.DEFAULT_PREF = PreferenceManager.getDefaultSharedPreferences(context);
            } catch (Throwable ignored) {
            }
        }
        if (LauncherProfiles.mainProfileJson == null) {
            try {
                LauncherProfiles.load();
            } catch (Throwable ignored) {
            }
        }
        try {
            ModpackContext ctx = ModpackContext.fromCurrentProfile();
            if (ctx != null && ctx.instanceDir != null) return ctx.instanceDir;
        } catch (Throwable ignored) {
        }
        try {
            MinecraftProfile p = LauncherProfiles.getCurrentProfile();
            if (p != null) {
                File d = Tools.getGameDirPath(p);
                if (d != null) return d;
            }
        } catch (Throwable ignored) {
        }
        return new File(Tools.DIR_GAME_NEW);
    }

    private static void writeOptions(File f, Map<String, String> map) {
        if (f == null || map == null) return;
        try (java.io.PrintWriter pw = new java.io.PrintWriter(new java.io.OutputStreamWriter(new java.io.FileOutputStream(f), StandardCharsets.UTF_8))) {
            for (Map.Entry<String, String> e : map.entrySet()) {
                pw.println(e.getKey() + ":" + e.getValue());
            }
        } catch (Throwable ignored) {
        }
    }

    private static Map<String, String> readOptions(File f) {
        Map<String, String> map = new HashMap<>();
        if (f == null || !f.isFile()) return map;
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                int colon = line.indexOf(':');
                int eq = line.indexOf('=');
                int sep = -1;
                if (colon >= 0 && eq >= 0) sep = Math.min(colon, eq);
                else if (colon >= 0) sep = colon;
                else if (eq >= 0) sep = eq;
                if (sep < 0) continue;
                map.put(line.substring(0, sep).trim(), line.substring(sep + 1).trim());
            }
        } catch (Throwable ignored) {
        }
        return map;
    }
}
