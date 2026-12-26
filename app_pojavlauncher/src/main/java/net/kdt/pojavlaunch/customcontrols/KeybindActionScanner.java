package net.kdt.pojavlaunch.customcontrols;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.preference.PreferenceManager;

import net.kdt.pojavlaunch.EfficientAndroidLWJGLKeycode;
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

    private static final int[] LWJGL2_TO_GLFW = new int[223];
    private static final int[] GLFW_TO_LWJGL2 = new int[349];
    static {
        for (int i = 0; i < LWJGL2_TO_GLFW.length; i++) LWJGL2_TO_GLFW[i] = 0;
        for (int i = 0; i < GLFW_TO_LWJGL2.length; i++) GLFW_TO_LWJGL2[i] = 0;
        // Helper lambda-like method via local class.
        class M { void put(int lw, int gl) { if (lw >= 0 && lw < LWJGL2_TO_GLFW.length && gl >= 0 && gl < GLFW_TO_LWJGL2.length) { LWJGL2_TO_GLFW[lw] = gl; GLFW_TO_LWJGL2[gl] = lw; } } }
        M m = new M();
        m.put(1, LwjglGlfwKeycode.GLFW_KEY_ESCAPE);
        for (int i = 2; i <= 11; i++) {
            // KEY_1..KEY_0
            int glfw;
            if (i == 11) glfw = LwjglGlfwKeycode.GLFW_KEY_0;
            else glfw = LwjglGlfwKeycode.GLFW_KEY_1 + (i - 2);
            m.put(i, glfw);
        }
        m.put(12, LwjglGlfwKeycode.GLFW_KEY_MINUS);
        m.put(13, LwjglGlfwKeycode.GLFW_KEY_EQUAL);
        m.put(14, LwjglGlfwKeycode.GLFW_KEY_BACKSPACE);
        m.put(15, LwjglGlfwKeycode.GLFW_KEY_TAB);
        int[] qwer = {LwjglGlfwKeycode.GLFW_KEY_Q, LwjglGlfwKeycode.GLFW_KEY_W, LwjglGlfwKeycode.GLFW_KEY_E, LwjglGlfwKeycode.GLFW_KEY_R, LwjglGlfwKeycode.GLFW_KEY_T, LwjglGlfwKeycode.GLFW_KEY_Y, LwjglGlfwKeycode.GLFW_KEY_U, LwjglGlfwKeycode.GLFW_KEY_I, LwjglGlfwKeycode.GLFW_KEY_O, LwjglGlfwKeycode.GLFW_KEY_P};
        for (int i = 0; i < 10; i++) m.put(16 + i, qwer[i]);
        m.put(26, LwjglGlfwKeycode.GLFW_KEY_LEFT_BRACKET);
        m.put(27, LwjglGlfwKeycode.GLFW_KEY_RIGHT_BRACKET);
        m.put(28, LwjglGlfwKeycode.GLFW_KEY_ENTER);
        m.put(29, LwjglGlfwKeycode.GLFW_KEY_LEFT_CONTROL);
        int[] asdf = {LwjglGlfwKeycode.GLFW_KEY_A, LwjglGlfwKeycode.GLFW_KEY_S, LwjglGlfwKeycode.GLFW_KEY_D, LwjglGlfwKeycode.GLFW_KEY_F, LwjglGlfwKeycode.GLFW_KEY_G, LwjglGlfwKeycode.GLFW_KEY_H, LwjglGlfwKeycode.GLFW_KEY_J, LwjglGlfwKeycode.GLFW_KEY_K, LwjglGlfwKeycode.GLFW_KEY_L};
        // LWJGL 30=A,31=S,32=D,33=F,34=G,35=H,36=J,37=K,38=L
        int[] asdfKeys = {LwjglGlfwKeycode.GLFW_KEY_A, LwjglGlfwKeycode.GLFW_KEY_S, LwjglGlfwKeycode.GLFW_KEY_D, LwjglGlfwKeycode.GLFW_KEY_F, LwjglGlfwKeycode.GLFW_KEY_G, LwjglGlfwKeycode.GLFW_KEY_H, LwjglGlfwKeycode.GLFW_KEY_J, LwjglGlfwKeycode.GLFW_KEY_K, LwjglGlfwKeycode.GLFW_KEY_L};
        for (int i = 0; i < 9; i++) m.put(30 + i, asdfKeys[i]);
        m.put(39, LwjglGlfwKeycode.GLFW_KEY_SEMICOLON);
        m.put(40, LwjglGlfwKeycode.GLFW_KEY_APOSTROPHE);
        m.put(41, LwjglGlfwKeycode.GLFW_KEY_GRAVE_ACCENT);
        m.put(42, LwjglGlfwKeycode.GLFW_KEY_LEFT_SHIFT);
        m.put(43, LwjglGlfwKeycode.GLFW_KEY_BACKSLASH);
        int[] zxcv = {LwjglGlfwKeycode.GLFW_KEY_Z, LwjglGlfwKeycode.GLFW_KEY_X, LwjglGlfwKeycode.GLFW_KEY_C, LwjglGlfwKeycode.GLFW_KEY_V, LwjglGlfwKeycode.GLFW_KEY_B, LwjglGlfwKeycode.GLFW_KEY_N, LwjglGlfwKeycode.GLFW_KEY_M};
        for (int i = 0; i < 7; i++) m.put(44 + i, zxcv[i]);
        m.put(51, LwjglGlfwKeycode.GLFW_KEY_COMMA);
        m.put(52, LwjglGlfwKeycode.GLFW_KEY_PERIOD);
        m.put(53, LwjglGlfwKeycode.GLFW_KEY_SLASH);
        m.put(54, LwjglGlfwKeycode.GLFW_KEY_RIGHT_SHIFT);
        m.put(55, LwjglGlfwKeycode.GLFW_KEY_KP_MULTIPLY);
        m.put(56, LwjglGlfwKeycode.GLFW_KEY_LEFT_ALT);
        m.put(57, LwjglGlfwKeycode.GLFW_KEY_SPACE);
        m.put(58, LwjglGlfwKeycode.GLFW_KEY_CAPS_LOCK);
        for (int i = 0; i < 10; i++) m.put(59 + i, LwjglGlfwKeycode.GLFW_KEY_F1 + i);
        m.put(69, LwjglGlfwKeycode.GLFW_KEY_NUM_LOCK);
        m.put(70, LwjglGlfwKeycode.GLFW_KEY_SCROLL_LOCK);
        m.put(71, LwjglGlfwKeycode.GLFW_KEY_KP_7);
        m.put(72, LwjglGlfwKeycode.GLFW_KEY_KP_8);
        m.put(73, LwjglGlfwKeycode.GLFW_KEY_KP_9);
        m.put(74, LwjglGlfwKeycode.GLFW_KEY_KP_SUBTRACT);
        m.put(75, LwjglGlfwKeycode.GLFW_KEY_KP_4);
        m.put(76, LwjglGlfwKeycode.GLFW_KEY_KP_5);
        m.put(77, LwjglGlfwKeycode.GLFW_KEY_KP_6);
        m.put(78, LwjglGlfwKeycode.GLFW_KEY_KP_ADD);
        m.put(79, LwjglGlfwKeycode.GLFW_KEY_KP_1);
        m.put(80, LwjglGlfwKeycode.GLFW_KEY_KP_2);
        m.put(81, LwjglGlfwKeycode.GLFW_KEY_KP_3);
        m.put(82, LwjglGlfwKeycode.GLFW_KEY_KP_0);
        m.put(83, LwjglGlfwKeycode.GLFW_KEY_KP_DECIMAL);
        m.put(87, LwjglGlfwKeycode.GLFW_KEY_F11);
        m.put(88, LwjglGlfwKeycode.GLFW_KEY_F12);
        for (int i = 0; i < 6; i++) m.put(100 + i, LwjglGlfwKeycode.GLFW_KEY_F13 + i);
        m.put(113, LwjglGlfwKeycode.GLFW_KEY_F19);
        m.put(141, LwjglGlfwKeycode.GLFW_KEY_KP_EQUAL);
        m.put(156, LwjglGlfwKeycode.GLFW_KEY_KP_ENTER);
        m.put(157, LwjglGlfwKeycode.GLFW_KEY_RIGHT_CONTROL);
        m.put(181, LwjglGlfwKeycode.GLFW_KEY_KP_DIVIDE);
        m.put(183, LwjglGlfwKeycode.GLFW_KEY_PRINT_SCREEN);
        m.put(184, LwjglGlfwKeycode.GLFW_KEY_RIGHT_ALT);
        m.put(197, LwjglGlfwKeycode.GLFW_KEY_PAUSE);
        m.put(199, LwjglGlfwKeycode.GLFW_KEY_HOME);
        m.put(200, LwjglGlfwKeycode.GLFW_KEY_UP);
        m.put(201, LwjglGlfwKeycode.GLFW_KEY_PAGE_UP);
        m.put(203, LwjglGlfwKeycode.GLFW_KEY_LEFT);
        m.put(205, LwjglGlfwKeycode.GLFW_KEY_RIGHT);
        m.put(207, LwjglGlfwKeycode.GLFW_KEY_END);
        m.put(208, LwjglGlfwKeycode.GLFW_KEY_DOWN);
        m.put(209, LwjglGlfwKeycode.GLFW_KEY_PAGE_DOWN);
        m.put(210, LwjglGlfwKeycode.GLFW_KEY_INSERT);
        m.put(211, LwjglGlfwKeycode.GLFW_KEY_DELETE);
        m.put(219, LwjglGlfwKeycode.GLFW_KEY_LEFT_SUPER);
        m.put(220, LwjglGlfwKeycode.GLFW_KEY_RIGHT_SUPER);
        m.put(221, LwjglGlfwKeycode.GLFW_KEY_MENU);
    }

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

    public static boolean isLwjgl3ifyProfile(File instanceDir) {
        if (instanceDir == null) return false;
        File modsDir = new File(instanceDir, "mods");
        File[] jars = modsDir.isDirectory() ? modsDir.listFiles(f -> f != null && f.isFile()
                && f.getName().toLowerCase().endsWith(".jar")) : null;
        if (jars != null) {
            for (File jar : jars) {
                if (jar.getName().toLowerCase().contains("lwjgl3ify")) return true;
            }
        }
        return false;
    }

    public static boolean isLwjgl3ifyProfile(Context context) {
        try {
            return isLwjgl3ifyProfile(resolveInstanceDir(context));
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static int resolveActionKey(String actionId, ControlData data, Context context) {
        return ensureActionBinding(actionId, data, context, false);
    }

    public static int ensureActionBinding(String actionId, ControlData data, Context context, boolean showToast) {
        if (actionId == null || actionId.trim().isEmpty()) return 0;
        File instanceDir = resolveInstanceDir(context);
        lastInstanceDir = instanceDir;
        boolean lwjgl3ify = isLwjgl3ifyProfile(instanceDir);
        Log.i("KeybindActionScanner", "ensureBinding action=" + actionId + " ctx=" + (context == null ? "null" : context.getClass().getName()) + " instanceDir=" + instanceDir + " profile=" + (lwjgl3ify ? "lwjgl3ify" : "plain"));
        File optFile = new File(instanceDir, "options.txt");
        Map<String, String> opts = readOptions(optFile);
        String keyName = "key_key." + actionId;
        String rawValue = opts.get(keyName);
        int code = parseOptionKeyValue(rawValue);
        Log.i("KeybindActionScanner", "Read raw '" + rawValue + "' for action=" + actionId + " control=" + (data == null ? "?" : data.name) + " -> converted " + code + " sendable=" + isSupportedSendableKey(code, lwjgl3ify));
        if (!isSupportedSendableKey(code, lwjgl3ify)) {
            // Build the set of keys already used by other actions.
            Set<Integer> used = new TreeSet<>();
            for (Map.Entry<String, String> e : opts.entrySet()) {
                if (e.getKey().startsWith("key_key.")) {
                    used.add(parseOptionKeyValue(e.getValue()));
                }
            }
            int[] candidates = spareKeyCandidates(lwjgl3ify);
            int chosen = -1;
            for (int c : candidates) {
                if (!used.contains(c)) {
                    chosen = c;
                    break;
                }
            }
            if (chosen == -1) chosen = (candidates.length > 0) ? candidates[0] : LwjglGlfwKeycode.GLFW_KEY_F6;
            boolean numeric = optionsUseNumeric(opts);
            String toWrite;
            if (numeric) {
                int lwjgl = glfwToLwjgl2(chosen);
                toWrite = String.valueOf(lwjgl > 0 ? lwjgl : chosen);
            } else {
                String name = glfwToKeyName(chosen);
                toWrite = (name == null) ? String.valueOf(chosen) : ("key.keyboard." + name.replace(' ', '.'));
            }
            opts.put(keyName, toWrite);
            writeOptions(optFile, opts);
            try {
                MCOptionUtils.load(instanceDir.getAbsolutePath());
                MCOptionUtils.set(keyName, toWrite);
                MCOptionUtils.save();
                MCOptionUtils.load(instanceDir.getAbsolutePath());
            } catch (Throwable ignored) {
            }
            code = chosen;
            Log.i("KeybindActionScanner", "Assigned spare key " + chosen + " to action=" + actionId + " control=" + (data == null ? "?" : data.name));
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
        Log.i("KeybindAction", "Resolved action=" + actionId + " control=" + (data == null ? "?" : data.name) + " -> key " + code);
        return code;
    }

    public static boolean isSupportedSendableKey(int code) {
        return isSupportedSendableKey(code, false);
    }

    public static boolean isSupportedSendableKey(int code, boolean lwjgl3ify) {
        if (code <= 0 || code > LwjglGlfwKeycode.GLFW_KEY_LAST) return false;
        if (lwjgl3ify) return EfficientAndroidLWJGLKeycode.isSendableViaSdl(code);
        return true;
    }

    public static int[] spareKeyCandidates() {
        return spareKeyCandidates(false);
    }

    public static int[] spareKeyCandidates(boolean lwjgl3ify) {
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
        if (lwjgl3ify) {
            java.util.Iterator<Integer> it = set.iterator();
            while (it.hasNext()) {
                if (!EfficientAndroidLWJGLKeycode.isSendableViaSdl(it.next())) it.remove();
            }
        }
        int[] out = new int[set.size()];
        int i = 0;
        for (int v : set) out[i++] = v;
        if (out.length == 0) return new int[]{LwjglGlfwKeycode.GLFW_KEY_F6};
        return out;
    }

    public static int parseOptionKeyValue(String raw) {
        if (raw == null) return 0;
        String s = raw.trim();
        if (s.isEmpty()) return 0;
        // Numeric values in options.txt are LWJGL 2 key codes. Convert them to GLFW.
        try {
            int lwjgl = Integer.parseInt(s);
            if (lwjgl < 0 || lwjgl > 222) return 0;
            return lwjgl2ToGlfw(lwjgl);
        } catch (Throwable ignored) {
        }
        String lower = s.toLowerCase();
        if (lower.startsWith("key.keyboard.") || lower.startsWith("key.mouse.")) {
            if (lower.startsWith("key.mouse.")) return -1;
            String name = lower.substring("key.keyboard.".length()).replace('.', ' ');
            return keyNameToGlfw(name);
        }
        // Some files store just the key name without the key.keyboard prefix.
        return keyNameToGlfw(lower);
    }

    private static int lwjgl2ToGlfw(int code) {
        if (code < 0 || code >= LWJGL2_TO_GLFW.length) return 0;
        return LWJGL2_TO_GLFW[code];
    }

    private static int glfwToLwjgl2(int code) {
        if (code < 0 || code >= GLFW_TO_LWJGL2.length) return 0;
        return GLFW_TO_LWJGL2[code];
    }

    private static String glfwToKeyName(int code) {
        if (code >= 'A' && code <= 'Z') return String.valueOf((char) (code - 'A' + 'a'));
        if (code >= '0' && code <= '9') return String.valueOf((char) code);
        if (code >= LwjglGlfwKeycode.GLFW_KEY_F1 && code <= LwjglGlfwKeycode.GLFW_KEY_F24)
            return "f" + (code - LwjglGlfwKeycode.GLFW_KEY_F1 + 1);
        switch (code) {
            case LwjglGlfwKeycode.GLFW_KEY_LEFT: return "left";
            case LwjglGlfwKeycode.GLFW_KEY_RIGHT: return "right";
            case LwjglGlfwKeycode.GLFW_KEY_UP: return "up";
            case LwjglGlfwKeycode.GLFW_KEY_DOWN: return "down";
            case LwjglGlfwKeycode.GLFW_KEY_TAB: return "tab";
            case LwjglGlfwKeycode.GLFW_KEY_ENTER: return "enter";
            case LwjglGlfwKeycode.GLFW_KEY_SPACE: return "space";
            case LwjglGlfwKeycode.GLFW_KEY_BACKSPACE: return "backspace";
            case LwjglGlfwKeycode.GLFW_KEY_ESCAPE: return "escape";
            case LwjglGlfwKeycode.GLFW_KEY_LEFT_SHIFT: return "left shift";
            case LwjglGlfwKeycode.GLFW_KEY_RIGHT_SHIFT: return "right shift";
            case LwjglGlfwKeycode.GLFW_KEY_LEFT_CONTROL: return "left control";
            case LwjglGlfwKeycode.GLFW_KEY_RIGHT_CONTROL: return "right control";
            case LwjglGlfwKeycode.GLFW_KEY_LEFT_ALT: return "left alt";
            case LwjglGlfwKeycode.GLFW_KEY_RIGHT_ALT: return "right alt";
            case LwjglGlfwKeycode.GLFW_KEY_HOME: return "home";
            case LwjglGlfwKeycode.GLFW_KEY_END: return "end";
            case LwjglGlfwKeycode.GLFW_KEY_PAGE_UP: return "page up";
            case LwjglGlfwKeycode.GLFW_KEY_PAGE_DOWN: return "page down";
            case LwjglGlfwKeycode.GLFW_KEY_INSERT: return "insert";
            case LwjglGlfwKeycode.GLFW_KEY_DELETE: return "delete";
            case LwjglGlfwKeycode.GLFW_KEY_COMMA: return "comma";
            case LwjglGlfwKeycode.GLFW_KEY_PERIOD: return "period";
            case LwjglGlfwKeycode.GLFW_KEY_SLASH: return "slash";
            case LwjglGlfwKeycode.GLFW_KEY_SEMICOLON: return "semicolon";
            case LwjglGlfwKeycode.GLFW_KEY_APOSTROPHE: return "apostrophe";
            case LwjglGlfwKeycode.GLFW_KEY_LEFT_BRACKET: return "left bracket";
            case LwjglGlfwKeycode.GLFW_KEY_RIGHT_BRACKET: return "right bracket";
            case LwjglGlfwKeycode.GLFW_KEY_BACKSLASH: return "backslash";
            case LwjglGlfwKeycode.GLFW_KEY_MINUS: return "minus";
            case LwjglGlfwKeycode.GLFW_KEY_EQUAL: return "equal";
            case LwjglGlfwKeycode.GLFW_KEY_GRAVE_ACCENT: return "grave accent";
            case LwjglGlfwKeycode.GLFW_KEY_LEFT_SUPER: return "left super";
            case LwjglGlfwKeycode.GLFW_KEY_RIGHT_SUPER: return "right super";
            case LwjglGlfwKeycode.GLFW_KEY_MENU: return "menu";
            case LwjglGlfwKeycode.GLFW_KEY_CAPS_LOCK: return "caps lock";
            case LwjglGlfwKeycode.GLFW_KEY_PRINT_SCREEN: return "print screen";
            case LwjglGlfwKeycode.GLFW_KEY_PAUSE: return "pause";
            case LwjglGlfwKeycode.GLFW_KEY_NUM_LOCK: return "num lock";
            case LwjglGlfwKeycode.GLFW_KEY_SCROLL_LOCK: return "scroll lock";
            case LwjglGlfwKeycode.GLFW_KEY_KP_0: return "numpad 0";
            case LwjglGlfwKeycode.GLFW_KEY_KP_1: return "numpad 1";
            case LwjglGlfwKeycode.GLFW_KEY_KP_2: return "numpad 2";
            case LwjglGlfwKeycode.GLFW_KEY_KP_3: return "numpad 3";
            case LwjglGlfwKeycode.GLFW_KEY_KP_4: return "numpad 4";
            case LwjglGlfwKeycode.GLFW_KEY_KP_5: return "numpad 5";
            case LwjglGlfwKeycode.GLFW_KEY_KP_6: return "numpad 6";
            case LwjglGlfwKeycode.GLFW_KEY_KP_7: return "numpad 7";
            case LwjglGlfwKeycode.GLFW_KEY_KP_8: return "numpad 8";
            case LwjglGlfwKeycode.GLFW_KEY_KP_9: return "numpad 9";
            case LwjglGlfwKeycode.GLFW_KEY_KP_DECIMAL: return "numpad decimal";
            case LwjglGlfwKeycode.GLFW_KEY_KP_DIVIDE: return "numpad divide";
            case LwjglGlfwKeycode.GLFW_KEY_KP_MULTIPLY: return "numpad multiply";
            case LwjglGlfwKeycode.GLFW_KEY_KP_SUBTRACT: return "numpad subtract";
            case LwjglGlfwKeycode.GLFW_KEY_KP_ADD: return "numpad add";
            case LwjglGlfwKeycode.GLFW_KEY_KP_ENTER: return "numpad enter";
            case LwjglGlfwKeycode.GLFW_KEY_KP_EQUAL: return "numpad equal";
            default: return null;
        }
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
        // Unwrap themed/wrapped contexts so the active MainActivity can be detected.
        Context baseCtx = context;
        while (baseCtx instanceof android.content.ContextWrapper && !(baseCtx instanceof net.kdt.pojavlaunch.MainActivity)) {
            baseCtx = ((android.content.ContextWrapper) baseCtx).getBaseContext();
        }
        // Prefer the active in-game profile when the picker is opened over a running game.
        try {
            if (baseCtx != null && baseCtx.getClass().getName().equals("net.kdt.pojavlaunch.MainActivity")) {
                java.lang.reflect.Field f = baseCtx.getClass().getDeclaredField("minecraftProfile");
                f.setAccessible(true);
                Object profile = f.get(baseCtx);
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

    private static boolean optionsUseNumeric(Map<String, String> opts) {
        if (opts == null) return true;
        for (String v : opts.values()) {
            if (v != null && v.trim().matches("-?\\d+")) return true;
        }
        return false;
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

    public static void showDebugDialog(Context context) {
        try {
            File instanceDir = resolveInstanceDir(context);
            File f = new File(instanceDir, "keybind-debug.log");
            StringBuilder sb = new StringBuilder();
            if (f.exists()) {
                try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line).append('\n');
                }
            } else {
                sb.append("(no debug log yet)");
            }
            final String text = sb.toString();
            android.app.AlertDialog.Builder b = new android.app.AlertDialog.Builder(context);
            b.setTitle("Keybind debug log");
            android.widget.ScrollView sv = new android.widget.ScrollView(context);
            android.widget.TextView tv = new android.widget.TextView(context);
            tv.setText(text);
            tv.setTextIsSelectable(true);
            sv.addView(tv);
            b.setView(sv);
            b.setPositiveButton("Copy", (d, w) -> {
                android.content.ClipboardManager cm = (android.content.ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) cm.setPrimaryClip(android.content.ClipData.newPlainText("keybind-debug", text));
            });
            b.setNegativeButton(android.R.string.ok, null);
            b.show();
        } catch (Throwable t) {
            android.util.Log.w("KeybindActionScanner", "showDebugDialog failed", t);
        }
    }

    public static void appendDebug(Context context, String line) {
        try {
            File instanceDir = resolveInstanceDir(context);
            File f = new File(instanceDir, "keybind-debug.log");
            android.util.Log.i("KeybindActionScanner", "appendDebug file=" + f.getAbsolutePath() + " line=" + line);
            java.io.FileWriter fw = new java.io.FileWriter(f, true);
            fw.write(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date()));
            fw.write(" ");
            fw.write(line == null ? "" : line);
            fw.write("\n");
            fw.close();
        } catch (Throwable ignored) {
        }
    }
}
