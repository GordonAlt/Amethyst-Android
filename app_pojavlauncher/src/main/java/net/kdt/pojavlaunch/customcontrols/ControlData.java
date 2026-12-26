package net.kdt.pojavlaunch.customcontrols;

import static net.kdt.pojavlaunch.LwjglGlfwKeycode.GLFW_KEY_UNKNOWN;

import android.util.ArrayMap;

import androidx.annotation.Keep;

import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.customcontrols.buttons.ControlInterface;
import net.kdt.pojavlaunch.prefs.LauncherPreferences;
import net.kdt.pojavlaunch.utils.JSONUtils;
import net.objecthunter.exp4j.ExpressionBuilder;
import net.objecthunter.exp4j.function.Function;

import org.lwjgl.glfw.CallbackBridge;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Keep
public class ControlData {

    public static final int SPECIALBTN_KEYBOARD = -1;
    public static final int SPECIALBTN_TOGGLECTRL = -2;
    public static final int SPECIALBTN_MOUSEPRI = -3;
    public static final int SPECIALBTN_MOUSESEC = -4;
    public static final int SPECIALBTN_VIRTUALMOUSE = -5;
    public static final int SPECIALBTN_MOUSEMID = -6;
    public static final int SPECIALBTN_SCROLLUP = -7;
    public static final int SPECIALBTN_SCROLLDOWN = -8;
    public static final int SPECIALBTN_MENU = -9;
    public static final int SPECIALBTN_MOUSEBCK = -10;
    public static final int SPECIALBTN_MOUSEFWD = -11;

    private static ControlData[] SPECIAL_BUTTONS;
    private static List<String> SPECIAL_BUTTON_NAME_ARRAY;
    private static WeakReference<ExpressionBuilder> builder = new WeakReference<>(null);
    private static WeakReference<ArrayMap<String, String>> conversionMap = new WeakReference<>(null);

    static {
        buildExpressionBuilder();
        buildConversionMap();
    }

    // Internal usage only
    public transient boolean isHideable;
    /**
     * Both fields below are dynamic position data, auto updates
     * X and Y position, unlike the original one which uses fixed
     * position, so it does not provide auto-location when a control
     * is made on a small device, then import the control to a
     * bigger device or vice versa.
     */
    public String dynamicX, dynamicY;
    public boolean isToggle, passThruEnabled;
    public String name;
    // Per-button icon chosen by the user. Empty keeps the old look.
    public String icon = "";
    // Id of the keybind action this button drives, or null for a plain key button.
    public String keybindAction;
    public int[] keycodes;      //Should store up to 4 keys
    public float opacity;       //Alpha value from 0 to 1;
    public int bgColor;
    public int strokeColor;
    public float strokeWidth;     // Dp instead of % now
    public float cornerRadius;  //0-100%
    public boolean isSwipeable;
    public boolean displayInGame;
    public boolean displayInMenu;
    private float width;         //Dp instead of Px now
    private float height;        //Dp instead of Px now

    public ControlData() {
        this("button");
    }

    public ControlData(String name) {
        this(name, new int[]{});
    }

    public ControlData(String name, int[] keycodes) {
        this(name, keycodes, Tools.currentDisplayMetrics.widthPixels / 2f, Tools.currentDisplayMetrics.heightPixels / 2f);
    }

    public ControlData(String name, int[] keycodes, float x, float y) {
        this(name, keycodes, x, y, 50, 50);
    }

    public ControlData(android.content.Context ctx, int resId, int[] keycodes, float x, float y, boolean isSquare) {
        this(ctx.getResources().getString(resId), keycodes, x, y, isSquare);
    }

    public ControlData(String name, int[] keycodes, float x, float y, boolean isSquare) {
        this(name, keycodes, x, y, isSquare ? 50 : 80, isSquare ? 50 : 30);
    }

    public ControlData(String name, int[] keycodes, float x, float y, float width, float height) {
        this(name, keycodes, Float.toString(x), Float.toString(y), width, height, false);
    }

    public ControlData(String name, int[] keycodes, String dynamicX, String dynamicY) {
        this(name, keycodes, dynamicX, dynamicY, 50, 50, false);
    }

    public ControlData(android.content.Context ctx, int resId, int[] keycodes, String dynamicX, String dynamicY, boolean isSquare) {
        this(ctx.getResources().getString(resId), keycodes, dynamicX, dynamicY, isSquare);
    }

    public ControlData(String name, int[] keycodes, String dynamicX, String dynamicY, boolean isSquare) {
        this(name, keycodes, dynamicX, dynamicY, isSquare ? 50 : 80, isSquare ? 50 : 30, false);
    }

    public ControlData(String name, int[] keycodes, String dynamicX, String dynamicY, float width, float height, boolean isToggle) {
        this(name, keycodes, dynamicX, dynamicY, width, height, isToggle, 1, 0x4D000000, 0xFFFFFFFF, 0, 0, true, true, false, false);
    }

    public ControlData(String name, int[] keycodes, String dynamicX, String dynamicY, float width, float height, boolean isToggle, float opacity, int bgColor, int strokeColor, float strokeWidth, float cornerRadius, boolean displayInGame, boolean displayInMenu, boolean isSwipable, boolean mousePassthrough) {
        this.name = name;
        this.keycodes = inflateKeycodeArray(keycodes);
        this.dynamicX = dynamicX;
        this.dynamicY = dynamicY;
        this.width = width;
        this.height = height;
        this.isToggle = isToggle;
        this.opacity = opacity;
        this.bgColor = bgColor;
        this.strokeColor = strokeColor;
        this.strokeWidth = strokeWidth;
        this.cornerRadius = cornerRadius;
        this.displayInGame = displayInGame;
        this.displayInMenu = displayInMenu;
        this.isSwipeable = isSwipable;
        this.passThruEnabled = mousePassthrough;
    }

    //Deep copy constructor
    public ControlData(ControlData controlData) {
        this(
                controlData.name,
                controlData.keycodes,
                controlData.dynamicX,
                controlData.dynamicY,
                controlData.width,
                controlData.height,
                controlData.isToggle,
                controlData.opacity,
                controlData.bgColor,
                controlData.strokeColor,
                controlData.strokeWidth,
                controlData.cornerRadius,
                controlData.displayInGame,
                controlData.displayInMenu,
                controlData.isSwipeable,
                controlData.passThruEnabled
        );
        this.icon = controlData.icon == null ? "" : controlData.icon;
        this.keybindAction = controlData.keybindAction;
    }

    /**
     * The 393 button icons that can be chosen for a control, in picker order.
     * They are loaded by name with getIdentifier("ic_btn_" + name, "drawable", packageName).
     */
    public static final String[] BUTTON_ICON_NAMES = new String[] {
        "ok", "arrow_up", "arrow_down", "arrow_left", "arrow_right", "arrow_up_line", "arrow_down_line", "arrow_up_line_top", "cross_move", "cross_move_alt", "more", "sword", "axe", "pickaxe", "shovel", "hoe", "bow", "arrow", "hand", "sneak", "sprint", "arrow_down_small", "arrow_up_small", "bookshelf", "furnace", "enchanting_table", "slime", "shield", "pause_bars", "gear", "cross", "check", "question", "exclamation", "chest", "stone", "plus", "eye", "paper", "compass", "pin", "book", "armor", "bed", "door", "sign", "bucket", "water_bucket", "lava_bucket", "barrier", "star_yellow", "check_green", "cross_red", "arrow_up_green", "arrow_down_red", "check_green_square", "star_yellow_filled", "star_grey", "gold_ingot", "emerald", "diamond", "iron_ingot", "gold_bar", "cross_red_square", "chat", "mic_off", "mic", "mic_off_alt", "video", "players", "key", "speaker", "speaker_low", "speaker_high", "speaker_high_alt", "speaker_mute", "chat_alt", "chat_alt2", "mic_alt", "battery", "folder", "document", "monitor", "sliders", "upload", "download", "share", "refresh", "power", "power_red", "paperclip", "trash", "moon", "cloud", "apple", "potion_red", "potion_purple", "lantern", "sun", "potion_green", "snowflake", "campfire", "drop", "barrier_red", "face_steve", "face_creeper", "face_enderman", "face_pig", "face_cow", "face_sheep", "face_wolf", "face_cat", "face_villager", "face_witch", "face_golem", "pumpkin", "spawn_egg", "play", "fast_forward", "flag", "enter", "rewind", "diamond_shape", "arrow_up_thick", "arrow_down_thick", "arrow_left_thick", "rotate", "loop", "pause", "stop", "record", "agent", "agent_alt", "attack", "backward", "backward_alt", "box_exit", "box_ride", "chat_bubble", "chat_bubble_alt", "dismount", "corner_down_left", "corner_down_right", "dpad", "emote", "emote_alt", "fly", "fly_down", "fly_up", "ascend", "descend", "px_pick", "px_axe", "px_shovel", "px_sword", "px_bow", "px_hammer", "px_wrench", "px_screwdriver", "px_cutters", "px_mallet", "px_gear", "px_bolt", "px_chip", "px_ingot", "px_gem", "px_anvil", "px_furnace", "px_crafting", "px_bucket", "px_lever", "px_fire", "px_water", "px_chest", "px_backpack", "px_book", "px_potion", "px_apple", "px_torch", "px_pearl", "px_armor", "px_shield", "px_heart", "px_clock", "px_key", "px_lock", "px_jump", "px_sneak", "px_drop", "px_swap", "px_feather", "px_boot", "px_camera", "px_grass", "px_pick_down", "px_up", "px_down", "px_left", "px_right", "px_search", "px_map", "px_compass", "px_pin", "px_let_r", "px_let_u", "px_quest", "px_eye", "px_target", "px_home", "px_pause", "px_menu", "px_keyboard", "px_chat", "px_tab", "px_f3", "px_chev", "px_plus", "px_minus", "px_check", "px_cross", "px_star", "px_skull", "px_hud", "px_gsm", "px_copy", "px_paste", "px_cut", "px_print", "px_undo", "px_redo", "px_save", "px_folder", "px_trash", "px_document", "px_select_all", "px_fullscreen", "px_bug", "px_reload", "px_person", "px_power", "px_terminal", "px_slash", "px_question", "px_mic", "px_speaker", "px_mute", "px_zoom_in", "px_zoom_out", "px_sun", "px_moon", "px_bell", "px_wand", "px_rocket", "px_tank", "px_battery", "px_redstone", "px_rod", "px_minecart", "px_bed", "px_portal", "px_globe", "px_sapling", "px_tnt", "px_creeper", "px_scroll", "px_coin", "px_trophy", "px_flag", "px_drumstick", "px_key_a", "px_key_b", "px_key_c", "px_key_d", "px_key_e", "px_key_f", "px_key_g", "px_key_h", "px_key_i", "px_key_j", "px_key_k", "px_key_l", "px_key_m", "px_key_n", "px_key_o", "px_key_p", "px_key_q", "px_key_r", "px_key_s", "px_key_t", "px_key_u", "px_key_v", "px_key_w", "px_key_x", "px_key_y", "px_key_z", "px_key_0", "px_key_1", "px_key_2", "px_key_3", "px_key_4", "px_key_5", "px_key_6", "px_key_7", "px_key_8", "px_key_9", "px_mouse", "px_mouse_l", "px_mouse_r", "px_mouse_m", "px_cursor", "px_hand", "px_shift", "px_enter", "px_space", "px_backspace", "px_esc", "px_del", "px_alt", "px_ctrl", "px_f1", "px_f2", "px_f4", "px_f5", "px_f6", "px_f7", "px_f8", "px_f9", "px_f10", "px_f11", "px_f12", "px_zombie", "px_bone", "px_pistol", "px_bullet", "px_medkit", "px_syringe", "px_knife", "px_bat", "px_flashlight", "px_grenade", "px_warning", "px_biohazard", "px_campfire", "px_tent", "px_can", "px_bottle", "px_staff", "px_spellbook", "px_crystal", "px_orb", "px_rune", "px_mana", "px_wizhat", "px_cauldron", "px_ring", "px_amulet", "px_pentagram", "px_hourglass", "px_candle", "px_lantern", "px_wings", "px_mushroom", "px_snowflake", "px_atom", "px_satellite", "px_planet", "px_ufo", "px_magnet", "px_solar", "px_pipe", "px_drill", "px_jetpack", "px_testtube", "px_radar", "px_lamp", "px_wheat", "px_carrot", "px_hoe", "px_fish", "px_cow", "px_pig", "px_bee", "px_egg", "px_flower", "px_tree", "px_bomb", "px_arrow", "px_boat", "px_car", "px_crown", "px_dice", "px_helmet", "px_trident"
    };

    /** Readable name of a button icon, for the icon picker. */
    public static String getButtonIconLabel(String name) {
        if (name == null) return "";
        if (name.startsWith("px_")) return name.substring(3).replace('_', ' ');
        return name;
    }

    public static ControlData[] getSpecialButtons() {
        if (SPECIAL_BUTTONS == null) {
            SPECIAL_BUTTONS = new ControlData[]{
                    new ControlData("Keyboard", new int[]{SPECIALBTN_KEYBOARD}, "${margin} * 3 + ${width} * 2", "${margin}", false),
                    new ControlData("GUI", new int[]{SPECIALBTN_TOGGLECTRL}, "${margin}", "${bottom} - ${margin}"),
                    new ControlData("PRI", new int[]{SPECIALBTN_MOUSEPRI}, "${margin}", "${screen_height} - ${margin} * 3 - ${height} * 3"),
                    new ControlData("SEC", new int[]{SPECIALBTN_MOUSESEC}, "${margin} * 3 + ${width} * 2", "${screen_height} - ${margin} * 3 - ${height} * 3"),
                    new ControlData("Mouse", new int[]{SPECIALBTN_VIRTUALMOUSE}, "${right}", "${margin}", false),

                    new ControlData("MID", new int[]{SPECIALBTN_MOUSEMID}, "${margin}", "${margin}"),
                    new ControlData("SCROLLUP", new int[]{SPECIALBTN_SCROLLUP}, "${margin}", "${margin}"),
                    new ControlData("SCROLLDOWN", new int[]{SPECIALBTN_SCROLLDOWN}, "${margin}", "${margin}"),
                    new ControlData("MENU", new int[]{SPECIALBTN_MENU}, "${margin}", "${margin}"),

                    new ControlData("BCK", new int[]{SPECIALBTN_MOUSEBCK}, "${margin}", "${margin}"),
                    new ControlData("FWD", new int[]{SPECIALBTN_MOUSEFWD}, "${margin}", "${margin}"),
            };
        }

        return SPECIAL_BUTTONS;
    }

    public static List<String> buildSpecialButtonArray() {
        if (SPECIAL_BUTTON_NAME_ARRAY == null) {
            List<String> nameList = new ArrayList<>();
            for (ControlData btn : getSpecialButtons()) {
                nameList.add("SPECIAL_" + btn.name);
            }
            SPECIAL_BUTTON_NAME_ARRAY = nameList;
            Collections.reverse(SPECIAL_BUTTON_NAME_ARRAY);
        }

        return SPECIAL_BUTTON_NAME_ARRAY;
    }

    private static float calculate(String math) {
        setExpression(math);
        return (float) builder.get().build().evaluate();
    }

    private static int[] inflateKeycodeArray(int[] keycodes) {
        int[] inflatedArray = new int[]{GLFW_KEY_UNKNOWN, GLFW_KEY_UNKNOWN, GLFW_KEY_UNKNOWN, GLFW_KEY_UNKNOWN};
        System.arraycopy(keycodes, 0, inflatedArray, 0, keycodes.length);
        return inflatedArray;
    }

    /**
     * Create a builder, keep a weak reference to it to use it with all views on first inflation
     */
    private static void buildExpressionBuilder() {
        ExpressionBuilder expressionBuilder = new ExpressionBuilder("1 + 1")
                .function(new Function("dp", 1) {
                    @Override
                    public double apply(double... args) {
                        return Tools.pxToDp((float) args[0]);
                    }
                })
                .function(new Function("px", 1) {
                    @Override
                    public double apply(double... args) {
                        return Tools.dpToPx((float) args[0]);
                    }
                });
        builder = new WeakReference<>(expressionBuilder);
    }

    /**
     * wrapper for the WeakReference to the expressionField.
     *
     * @param stringExpression the expression to set.
     */
    private static void setExpression(String stringExpression) {
        if (builder.get() == null) buildExpressionBuilder();
        builder.get().expression(stringExpression);
    }

    /**
     * Build a shared conversion map without the ControlData dependent values
     * You need to set the view dependent values before using it.
     */
    private static void buildConversionMap() {
        // Values in the map below may be always changed
        ArrayMap<String, String> keyValueMap = new ArrayMap<>(10);
        keyValueMap.put("top", "0");
        keyValueMap.put("left", "0");
        keyValueMap.put("right", "DUMMY_RIGHT");
        keyValueMap.put("bottom", "DUMMY_BOTTOM");
        keyValueMap.put("width", "DUMMY_WIDTH");
        keyValueMap.put("height", "DUMMY_HEIGHT");
        keyValueMap.put("screen_width", "DUMMY_DATA");
        keyValueMap.put("screen_height", "DUMMY_DATA");
        keyValueMap.put("preferred_scale", "DUMMY_DATA");

        conversionMap = new WeakReference<>(keyValueMap);
    }

    public float insertDynamicPos(String dynamicPos) {
        // Insert value to ${variable}
        String insertedPos = JSONUtils.insertSingleJSONValue(dynamicPos, fillConversionMap());

        // Calculate, because the dynamic position contains some math equations
        return calculate(insertedPos);
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public boolean containsKeycode(int keycodeToCheck) {
        for (int keycode : keycodes)
            if (keycodeToCheck == keycode)
                return true;

        return false;
    }

    //Getters || setters (with conversion for ease of use)
    public float getWidth() {
        return Tools.dpToPx(width);
    }

    public void setWidth(float widthInPx) {
        width = Tools.pxToDp(widthInPx);
    }

    public float getHeight() {
        return Tools.dpToPx(height);
    }

    public void setHeight(float heightInPx) {
        height = Tools.pxToDp(heightInPx);
    }

    /**
     * Fill the conversionMap with controlData dependent values.
     * The returned valueMap should NOT be kept in memory.
     *
     * @return the valueMap to use.
     */
    private Map<String, String> fillConversionMap() {
        ArrayMap<String, String> valueMap = conversionMap.get();
        if (valueMap == null) {
            buildConversionMap();
            valueMap = conversionMap.get();
        }

        valueMap.put("right", Float.toString(CallbackBridge.physicalWidth - getWidth()));
        valueMap.put("bottom", Float.toString(CallbackBridge.physicalHeight - getHeight()));
        valueMap.put("width", Float.toString(getWidth()));
        valueMap.put("height", Float.toString(getHeight()));
        valueMap.put("screen_width", Integer.toString(CallbackBridge.physicalWidth));
        valueMap.put("screen_height", Integer.toString(CallbackBridge.physicalHeight));
        valueMap.put("preferred_scale", Float.toString(LauncherPreferences.PREF_BUTTONSIZE));
        valueMap.put("margin", Integer.toString((int) ControlInterface.getMarginDistance()));

        return valueMap;
    }

}
