package net.kdt.pojavlaunch.customcontrols.theme;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/** 12x12 pixel-art icon library for the Minecraft control theme. '.' = transparent. Generated; edit freely. */
public final class McIcons {
    private McIcons() {}
    static final int N = 12;
    /** Icon id meaning: show the text label, no icon. */
    public static final String NONE = "none";

    /** Palette letter -> ARGB. */
    static int color(char ch) {
        switch (ch) {
            case 'K': return 0xFF1C1C1C;
            case 'W': return 0xFFF4F4F4;
            case 'g': return 0xFFC6C6C6;
            case 'D': return 0xFF4A4A4A;
            case 'B': return 0xFF7A4B1E;
            case 'b': return 0xFFA97437;
            case 'C': return 0xFF4AEDD9;
            case 'c': return 0xFF1FA8A0;
            case 'G': return 0xFF5FA83A;
            case 'h': return 0xFF3E7A28;
            case 'd': return 0xFF866043;
            case 'e': return 0xFF6B4A31;
            case 'R': return 0xFFC02A1E;
            case 'Y': return 0xFFF3C623;
            case 'y': return 0xFFB58A10;
            case 'L': return 0xFF345EC3;
            case 'P': return 0xFFE2CF98;
            case 'p': return 0xFFB09A62;
            case 'l': return 0xFFCFE9F5;
            case 'S': return 0xFFC4CAD2;
            case 's': return 0xFF737B86;
            case 'O': return 0xFFE07B1A;
            case 'V': return 0xFF8A4FBF;
            case 'u': return 0xFF4F93E8;
            case 'r': return 0xFF7A1710;
            case 'N': return 0xFFF2A9B8;
            case 'z': return 0xFF6B9A52;
            case 'v': return 0xFFB488E0;
            default: return 0xFFFF00FF;
        }
    }

    private static final String[] PICK = {
        "...KKKKKK...",
        "..KcCCCCcK..",
        ".KCCKBbKCCK.",
        "KCCKKBbKKCCK",
        ".KK.KBbK.KK.",
        "....KBbK....",
        "....KBbK....",
        "....KBbK....",
        "....KBbK....",
        "....KBbK....",
        "....KBbK....",
        ".....KK.....",
    };

    private static final String[] AXE = {
        "...KKKKK....",
        "..KSSSBbK...",
        ".KSSSSBbK...",
        "KSSSSSBbK...",
        "KSSSSSBbK...",
        ".KSSSsBbK...",
        "..KssKBbK...",
        "...KKKBbK...",
        ".....KBbK...",
        ".....KBbK...",
        ".....KBbK...",
        "......KK....",
    };

    private static final String[] SHOVEL = {
        "....KKKK....",
        "...KSSSSK...",
        "..KSSSSSSK..",
        "..KSSSSSSK..",
        "..KSSSSsSK..",
        "...KSSssK...",
        "....KBbK....",
        "....KBbK....",
        "....KBbK....",
        "....KBbK....",
        "....KBbK....",
        ".....KK.....",
    };

    private static final String[] SWORD = {
        "..........K.",
        ".........KWK",
        "........KWgK",
        ".......KWgK.",
        "......KWgK..",
        "..KK.KWgK...",
        ".KyyKWgK....",
        "..KyygK.....",
        "...KyyK.....",
        ".KKBKyyK....",
        "KyBK.KK.....",
        ".KK.........",
    };

    private static final String[] BOW = {
        "....KK......",
        "...KBBK.....",
        "..KBKKWK....",
        ".KBK..KWK...",
        ".KBK...KWK..",
        "KBK....KWK..",
        "KBK....KWK..",
        ".KBK...KWK..",
        ".KBK..KWK...",
        "..KBKKWK....",
        "...KBBK.....",
        "....KK......",
    };

    private static final String[] HAMMER = {
        ".KKKKKKKKKK.",
        "KSSSSSSSSSSK",
        "KSSSSSSSSSSK",
        "KssssssssssK",
        "KssssssssssK",
        ".KKKKBbKKKK.",
        "....KBbK....",
        "....KBbK....",
        "....KBbK....",
        "....KBbK....",
        "....KBbK....",
        ".....KK.....",
    };

    private static final String[] WRENCH = {
        "......KKK...",
        ".....KSSSK..",
        ".....KSSK...",
        "....KSSKKKK.",
        ".....KSSSSSK",
        ".....KSsSSSK",
        "....KSsKSKK.",
        "...KSsK.K...",
        "..KSsK......",
        ".KSsK.......",
        "KSsK........",
        ".KK.........",
    };

    private static final String[] SCREWDRIVER = {
        "..........K.",
        ".........KsK",
        "........KSsK",
        ".......KSKK.",
        "......KSK...",
        "....KKSK....",
        "...KLSK.....",
        "..KLOOK.....",
        ".KLOOK......",
        "KLOOK.......",
        "KOOK........",
        ".KK.........",
    };

    private static final String[] CUTTERS = {
        ".K........K.",
        "KsK......KsK",
        "KSK......KSK",
        ".KSK....KSK.",
        "..KSK..KSK..",
        "...KSKKSK...",
        "....KDDK....",
        "....KRRK....",
        "...KRKKRK...",
        "..KRK..KRK..",
        ".KRK....KRK.",
        "..K......K..",
    };

    private static final String[] MALLET = {
        "............",
        ".KKKKKKKKKK.",
        "KDWWWWWWWWDK",
        "KDWWWWWWWWDK",
        "KDggggggggDK",
        "KDggggggggDK",
        ".KKKKBbKKKK.",
        "....KBbK....",
        "....KBbK....",
        "....KBbK....",
        "....KBbK....",
        ".....KK.....",
    };

    private static final String[] GEAR = {
        ".....KK.....",
        "..K.KSSK.K..",
        ".KSKKSSKKSK.",
        "..KSSsssSK..",
        ".KKSsKKSSsK.",
        "KSSsK..KSSSK",
        "KSSsK..KSSSK",
        ".KKsSKKSSKsK",
        "..KSSSSSSsK.",
        ".KSKsSSKsSK.",
        "..K.KSSsKK..",
        ".....KKK....",
    };

    private static final String[] BOLT = {
        ".......KK...",
        "......KYYK..",
        ".....KYYK...",
        "....KYYKKK..",
        "...KYYYYYYK.",
        "....KKKYYK..",
        ".....KYYK...",
        "....KYYK....",
        "...KYKK.....",
        "....K.......",
        "............",
        "............",
    };

    private static final String[] CHIP = {
        "..KKKKKKKK..",
        ".KGGGGGGGGK.",
        "KYGGGGGGGGYK",
        ".KGGKKKKGGK.",
        "KYGGKKKKGGYK",
        ".KGGKKKKGGK.",
        "KYGGKKKKGGYK",
        ".KGGGGGGGGK.",
        ".KhhhhhhhhK.",
        "..KKKKKKKK..",
        "............",
        "............",
    };

    private static final String[] INGOT = {
        "...KKKKKKKK.",
        "..KYYYYYYYYK",
        ".KYWWYYYYYyK",
        "KYYYYYYYYyyK",
        "KYYYYYYYyyyK",
        "KyyyyyyyyyyK",
        ".KKKKKKKKKK.",
        "............",
        "............",
        "............",
        "............",
        "............",
    };

    private static final String[] GEM = {
        "...KKKKKK...",
        "..KCCCCCCK..",
        ".KCWCCCCcCK.",
        "KCCCCCCCCccK",
        ".KCCCCCCccK.",
        "..KCCCCccK..",
        "...KCCccK...",
        "....KccK....",
        ".....KK.....",
        "............",
        "............",
        "............",
    };

    private static final String[] ANVIL = {
        "...KKKKKKKK.",
        ".KKSSSSSSSSK",
        "KSSSSSSSSSSK",
        ".KsSSSSSSsK.",
        "..KKssssKK..",
        "...KssssK...",
        "..KssssssK..",
        ".KssssssssK.",
        ".KDDDDDDDDK.",
        "..KKKKKKKK..",
        "............",
        "............",
    };

    private static final String[] FURNACE = {
        ".KKKKKKKKKK.",
        "KssssssssssK",
        "KsSSSSSSSSsK",
        "KsSSSSSSSSsK",
        "KssssssssssK",
        "KsSKKKKKKSsK",
        "KsSKKKKKKSsK",
        "KsSKOYYOKSsK",
        "KsSKOOYOKSsK",
        "KssssssssssK",
        ".KKKKKKKKKK.",
        "............",
    };

    private static final String[] CRAFTING = {
        ".KKKKKKKKKK.",
        "KBBBBBBBBBBK",
        "KBbbBbbBbbBK",
        "KBBBBBBBBBBK",
        "KBbbBbbBbbBK",
        "KBBBBBBBBBBK",
        "KBrrBSSBssBK",
        "KBrrBSSBssBK",
        "KBBBBBBBBBBK",
        ".KKKKKKKKKK.",
        "............",
        "............",
    };

    private static final String[] BUCKET = {
        "...KKKKKK...",
        "..KSSSSSSK..",
        ".KSKKKKKKSK.",
        "KSSSSSSSSSSK",
        ".KSuuuuuuSK.",
        ".KSSSSSSSSK.",
        "..KSSSSSSK..",
        "..KSssssSK..",
        "...KSSSSK...",
        "....KKKK....",
        "............",
        "............",
    };

    private static final String[] LEVER = {
        "...KK.......",
        "..KRRK......",
        "..KRRK......",
        "...KBBK.....",
        "....KBBK....",
        "....KBBK....",
        ".KKKKBBKKKK.",
        "KSSSSSBBSSSK",
        "KssssssssssK",
        "KDDDDDDDDDDK",
        ".KKKKKKKKKK.",
        "............",
    };

    private static final String[] FIRE = {
        ".....K......",
        "....KOK.K...",
        "...KOOKKOK..",
        "..KOOOOKOOK.",
        "..KOOYYOOOK.",
        ".KOOYYYYOOOK",
        ".KOOYYYYOOOK",
        "..KOOYYOOOK.",
        "...KOOOOOK..",
        "....KKKKK...",
        "............",
        "............",
    };

    private static final String[] WATER = {
        ".....K......",
        "....KuK.....",
        "...KuuK.....",
        "...KuuuK....",
        "..KuuuuuK...",
        ".KuuWuuuuK..",
        ".KuWuuuuuK..",
        ".KuuuuuLuK..",
        "..KuuLLuK...",
        "...KKKKK....",
        "............",
        "............",
    };

    private static final String[] CHEST = {
        "............",
        ".KKKKKKKKKK.",
        "KPPPPPPPPPPK",
        "KbbbbbbbbbbK",
        "KyyyyYYyyyyK",
        "KBBBBYYBBBBK",
        "KBBBBYYBBBBK",
        "KBBBBBBBBBBK",
        "KBBBBBBBBBBK",
        "KBBBBBBBBBBK",
        ".KKKKKKKKKK.",
        "............",
    };

    private static final String[] BACKPACK = {
        "...KKKKKK...",
        "..KBBBBBBK..",
        ".KBbbbbbbBK.",
        "KBbbbbbbbbBK",
        "KBbBBBBBBbBK",
        "KBbbbyybbbBK",
        "KBbBBBBBBbBK",
        "KBbbbbbbbbBK",
        ".KBBBBBBBBK.",
        "..KKKKKKKK..",
        "............",
        "............",
    };

    private static final String[] BOOK = {
        "..KKKKKKKK..",
        ".KBBBBBBBBK.",
        ".KBbbbbbbBPK",
        ".KBbYYYYbBPK",
        ".KBbbbbbbBPK",
        ".KBbYYYYbBPK",
        ".KBbbbbbbBPK",
        ".KBBBBBBBBPK",
        "..KPPPPPPPPK",
        "...KKKKKKKK.",
        "............",
        "............",
    };

    private static final String[] POTION = {
        ".....KK.....",
        "....KbbK....",
        "....KggK....",
        "....KggK....",
        "...KgVVgK...",
        "..KgVVVVgK..",
        ".KgVVVVVVgK.",
        ".KgVVWVVVgK.",
        ".KgVVVVVVgK.",
        "..KggggggK..",
        "...KKKKKK...",
        "............",
    };

    private static final String[] APPLE = {
        "......KK....",
        ".....KGGK...",
        "....KBGK....",
        "...KKBRKK...",
        "..KWWRRRRK..",
        "..KRRRRRRK..",
        ".KRRRRrRrRK.",
        ".KRRRrRRRrK.",
        "..KRRrRRRrK.",
        "..KRRRrRrK..",
        "...KKRRKK...",
        ".....KK.....",
    };

    private static final String[] TORCH = {
        ".....K......",
        "....KYK.....",
        "...KYOYK....",
        "...KOYOK....",
        "....KbbK....",
        "....KBbK....",
        "....KBbK....",
        "....KBbK....",
        "....KBbK....",
        "....KBbK....",
        "....KBbK....",
        ".....KK.....",
    };

    private static final String[] PEARL = {
        "............",
        "...KKKKKK...",
        "..KccccccK..",
        ".KcWWGGGccK.",
        ".KcWGCCGGcK.",
        ".KcGCCCCGcK.",
        ".KcGCCCCGcK.",
        ".KcGGCCGGcK.",
        ".KccGGGGccK.",
        "..KccccccK..",
        "...KKKKKK...",
        "............",
    };

    private static final String[] ARMOR = {
        ".KKK....KKK.",
        "KSSSK..KSSSK",
        "KSSSSKKSSSSK",
        "KSSSSSSSSSSK",
        ".KSSSSSSSSK.",
        ".KSSSSSSSSK.",
        ".KSSsSSsSSK.",
        ".KSSSSSSSSK.",
        ".KssSSSSssK.",
        "..KssssssK..",
        "...KKKKKK...",
        "............",
    };

    private static final String[] SHIELD = {
        "............",
        ".ssssssssss.",
        ".sLLLLYYLLs.",
        ".sLLLLYYLLs.",
        ".sYYYYYYYYs.",
        ".sYYYYYYYYs.",
        ".sLLLLYYLLs.",
        "..sLLLYYLs..",
        "...sLLYYs...",
        "....sLLs....",
        ".....ss.....",
        "............",
    };

    private static final String[] HEART = {
        "..KKK..KKK..",
        ".KRRRKKRRRK.",
        "KRWRRRRRRRRK",
        "KRWRRRRRRRRK",
        "KRRRRRRRRRRK",
        ".KRRRRRRRrK.",
        "..KRRRRrrK..",
        "...KRRrrK...",
        "....KrrK....",
        ".....KK.....",
        "............",
        "............",
    };

    private static final String[] CLOCK = {
        "............",
        "...KKKKKK...",
        "..KyyyyyyK..",
        ".KyyPKPPyyK.",
        ".KyPPKPPPyK.",
        ".KyPPKKKKyK.",
        ".KyPPPPPPyK.",
        ".KyPPPPPPyK.",
        ".KyyPPPPyyK.",
        "..KyyyyyyK..",
        "...KKKKKK...",
        "............",
    };

    private static final String[] KEY = {
        "...KK.......",
        "..KYYK......",
        ".KYYYYK.....",
        "KYYKKYYK....",
        "KYYKKYYK....",
        ".KYYYYYK....",
        "..KYYKYYKK..",
        "...KK.KYYyK.",
        ".......KYYK.",
        ".......KYYYK",
        "......KYKKYK",
        ".......K..K.",
    };

    private static final String[] LOCK = {
        "...KKKKKK...",
        "..KSSSSSSK..",
        "..KSKKKKSK..",
        ".KKSKKKKSKK.",
        "KYYYYYYYYYYK",
        "KYYYYKKYYYYK",
        "KYYYYKKYYyyK",
        "KYYYYKKYYyyK",
        "KyyyyyyyyyyK",
        ".KKKKKKKKKK.",
        "............",
        "............",
    };

    private static final String[] JUMP = {
        "............",
        ".....KK.....",
        "....KKKK....",
        "...KKKKKK...",
        "..KKKKKKKK..",
        "....KKKK....",
        "....KKKK....",
        "....KKKK....",
        "....KKKK....",
        "............",
        "..KKKKKKKK..",
        "............",
    };

    private static final String[] SNEAK = {
        "............",
        "....KKKK....",
        "....KKKK....",
        "....KKKK....",
        "....KKKK....",
        "....KKKK....",
        "..KKKKKKKK..",
        "...KKKKKK...",
        "....KKKK....",
        ".....KK.....",
        "............",
        "............",
    };

    private static final String[] DROP = {
        "............",
        "....RRRR....",
        "....RRRR....",
        "....RRRR....",
        "....RRRR....",
        "....RRRR....",
        "..RRRRRRRR..",
        "...RRRRRR...",
        "....RRRR....",
        ".....RR.....",
        "..KKKKKKKK..",
        "............",
    };

    private static final String[] SWAP = {
        "............",
        ".......K....",
        "........K...",
        ".KKKKKKKKK..",
        "........K...",
        ".......K....",
        "....K.......",
        "...K........",
        "..KKKKKKKKK.",
        "...K........",
        "....K.......",
        "............",
    };

    private static final String[] FEATHER = {
        "........KKK.",
        ".......KWWWK",
        "......KWWgWK",
        ".....KWWgWWK",
        "....KWWgWWK.",
        "...KWWgWWK..",
        "..KWWgWWK...",
        ".KWWgWWK....",
        "KWWgWWK.....",
        "KWgWWK......",
        "KWWWK.......",
        ".KKK........",
    };

    private static final String[] BOOT = {
        ".KK.........",
        "KggKKKK.....",
        ".KKBBBBK....",
        ".KKBbbBK....",
        "KggKBbbBK...",
        ".KKBbbBKKK..",
        "KggKBbbBBBK.",
        ".KKBbbbbbBK.",
        ".KBBBBBBBBBK",
        ".KDDDDDDDDDK",
        "..KKKKKKKKK.",
        "............",
    };

    private static final String[] CAMERA = {
        "............",
        "............",
        "...KKK......",
        ".KKDDDKKKKK.",
        "KDDDDDDDDDDK",
        "KDDDggggDYDK",
        "KDDDgKlgDDDK",
        "KDDDgllgDDDK",
        "KDDDggggDDDK",
        "KDDDDDDDDDDK",
        ".KKKKKKKKKK.",
        "............",
    };

    private static final String[] GRASS = {
        "............",
        ".KKKKKKKKKK.",
        "KGGhGGGGGhGK",
        "KGGGGGGhGGGK",
        "KGGGGhGGGGGK",
        "KdGddGddGddK",
        "KddedddddddK",
        "KedddddedddK",
        "KdddeddddddK",
        "KdddddeddedK",
        "KddddddddddK",
        ".KKKKKKKKKK.",
    };

    private static final String[] PICK_DOWN = {
        "...KKKKKK...",
        "..KcCCCCcK..",
        ".KCCKBbKCCK.",
        "KCCKKBbKKCCK",
        ".KK.KBbK.KK.",
        "....KBbK.K..",
        "....KBbKKLK.",
        "....KBbKKLK.",
        "....KBbKLLLK",
        "....KBbKKLK.",
        "....KBbK.K..",
        ".....KK.....",
    };

    private static final String[] UP = {
        "............",
        "............",
        "............",
        ".....KK.....",
        "....KKKK....",
        "...KKKKKK...",
        "..KKKKKKKK..",
        "............",
        "............",
        "............",
        "............",
        "............",
    };

    private static final String[] DOWN = {
        "............",
        "............",
        "............",
        "..KKKKKKKK..",
        "...KKKKKK...",
        "....KKKK....",
        ".....KK.....",
        "............",
        "............",
        "............",
        "............",
        "............",
    };

    private static final String[] LEFT = {
        "............",
        "............",
        "........K...",
        "......KKK...",
        ".....KKKK...",
        "....KKKKK...",
        "....KKKKK...",
        ".....KKKK...",
        "......KKK...",
        "........K...",
        "............",
        "............",
    };

    private static final String[] RIGHT = {
        "............",
        "............",
        "...K........",
        "...KKK......",
        "...KKKK.....",
        "...KKKKK....",
        "...KKKKK....",
        "...KKKK.....",
        "...KKK......",
        "...K........",
        "............",
        "............",
    };

    private static final String[] SEARCH = {
        "............",
        "...KKKK.....",
        "..KDDDDK....",
        ".KDWlllDK...",
        ".KDllllDK...",
        ".KDllllDK...",
        ".KDllllDK...",
        "..KDDDDBBK..",
        "...KKKKKBBK.",
        "........KBBK",
        ".........KBK",
        "..........K.",
    };

    private static final String[] MAP = {
        "............",
        "..KKKKKKKK..",
        ".KPPpPPpPPK.",
        ".KPPpPPpPPK.",
        ".KPPpPPpPPK.",
        ".KPPpRRpPPK.",
        ".KPPpRRpPPK.",
        ".KPPpPPpPPK.",
        ".KPPpPPpPPK.",
        ".KPPpPPpPPK.",
        "..KKKKKKKK..",
        "............",
    };

    private static final String[] COMPASS = {
        ".....KK.....",
        "...KKDDKK...",
        "..KDDDDDDK..",
        ".KDDgRRgDDK.",
        ".KDggRRggDK.",
        "KDDggggggDDK",
        "KDDggggggDDK",
        ".KDggWWggDK.",
        ".KDDgWWgDDK.",
        "..KDDDDDDK..",
        "...KKDDKK...",
        ".....KK.....",
    };

    private static final String[] PIN = {
        "....KKKK....",
        "...KRRRRK...",
        "..KRRRRRRK..",
        ".KRRRWWRRRK.",
        ".KRRRWWRRRK.",
        "..KRRRRRRK..",
        "...KRRRRK...",
        "....KRRK....",
        ".....KRK....",
        "......K.....",
        "............",
        "............",
    };

    private static final String[] LET_R = {
        "............",
        "...KKKK.....",
        "...KKKK.....",
        "...KK..KK...",
        "...KK..KK...",
        "...KKKK.....",
        "...KKKK.....",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "............",
    };

    private static final String[] LET_U = {
        "............",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KKKKKK...",
        "...KKKKKK...",
        "............",
    };

    private static final String[] QUEST = {
        ".....KK.....",
        "....KYYK....",
        "....KYYK....",
        "....KYYK....",
        "....KYYK....",
        "....KYYK....",
        "....KYYK....",
        ".....KK.....",
        "....KYYK....",
        "....KYYK....",
        ".....KK.....",
        "............",
    };

    private static final String[] EYE = {
        "............",
        "............",
        "............",
        "....KKKK....",
        "...KWWWWK...",
        "..KWWLLWWK..",
        ".KWWLKKLWWK.",
        "..KWWLLWWK..",
        "...KWWWWK...",
        "....KKKK....",
        "............",
        "............",
    };

    private static final String[] TARGET = {
        "............",
        ".....KK.....",
        "...KKKKKK...",
        "..KK.KK.KK..",
        "..K......K..",
        ".KKK.RR.KKK.",
        ".KKK.RR.KKK.",
        "..K......K..",
        "..KK.KK.KK..",
        "...KKKKKK...",
        ".....KK.....",
        "............",
    };

    private static final String[] HOME = {
        ".....KK.....",
        "....KRRK....",
        "...KRRRRK...",
        "..KRRRRRRK..",
        ".KRRRRRRRRK.",
        "KRRRRRRRRRRK",
        ".KPPPPPPPPK.",
        ".KPPPBBPPPK.",
        ".KPPPBBPPPK.",
        ".KPPPBBPPPK.",
        "..KKKKKKKK..",
        "............",
    };

    private static final String[] PAUSE = {
        "............",
        "............",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "............",
        "............",
    };

    private static final String[] MENU = {
        "............",
        "............",
        "..KKKKKKKK..",
        "..KKKKKKKK..",
        "............",
        "..KKKKKKKK..",
        "..KKKKKKKK..",
        "............",
        "..KKKKKKKK..",
        "..KKKKKKKK..",
        "............",
        "............",
    };

    private static final String[] KEYBOARD = {
        "............",
        ".KKKKKKKKKK.",
        "KDDDDDDDDDDK",
        "KDgDgDgDgDDK",
        "KDDDDDDDDDDK",
        "KDgDgDgDgDDK",
        "KDDDDDDDDDDK",
        "KDDggggggDDK",
        "KDDDDDDDDDDK",
        "KDDDDDDDDDDK",
        ".KKKKKKKKKK.",
        "............",
    };

    private static final String[] CHAT = {
        "............",
        ".KKKKKKKKKK.",
        "KWWWWWWWWWWK",
        "KWWWWWWWWWWK",
        "KWWDWDWDWWWK",
        "KWWWWWWWWWWK",
        "KWWWWWWWWWWK",
        "KWWWWWWWWWWK",
        ".KKWKKKKKKK.",
        ".KWK........",
        "..K.........",
        "............",
    };

    private static final String[] TAB = {
        "............",
        "............",
        ".........KK.",
        ".....K...KK.",
        "......K..KK.",
        ".KKKKKKK.KK.",
        "......K..KK.",
        ".....K...KK.",
        ".........KK.",
        ".........KK.",
        "............",
        "............",
    };

    private static final String[] F3 = {
        "............",
        "............",
        "............",
        "..KKK.KKK...",
        "..K.....K...",
        "..KK..KKK...",
        "..K.....K...",
        "..K...KKK...",
        "............",
        "............",
        "............",
        "............",
    };

    private static final String[] CHEV = {
        "............",
        ".KK..KK.....",
        "..KK..KK....",
        "...KK..KK...",
        "....KK..KK..",
        ".....KK..KK.",
        "....KK..KK..",
        "...KK..KK...",
        "..KK..KK....",
        ".KK..KK.....",
        "............",
        "............",
    };

    private static final String[] PLUS = {
        "............",
        "............",
        ".....KK.....",
        ".....KK.....",
        ".....KK.....",
        "..KKKKKKKK..",
        "..KKKKKKKK..",
        ".....KK.....",
        ".....KK.....",
        ".....KK.....",
        "............",
        "............",
    };

    private static final String[] MINUS = {
        "............",
        "............",
        "............",
        "............",
        "............",
        "..KKKKKKKK..",
        "..KKKKKKKK..",
        "............",
        "............",
        "............",
        "............",
        "............",
    };

    private static final String[] CHECK = {
        "............",
        "..........K.",
        ".........KGK",
        "........KGGK",
        ".......KGGK.",
        "..KK..KGGK..",
        ".KGGK.KGGK..",
        "..KGGKGGK...",
        "..KGGGGK....",
        "...KGGK.....",
        "....KK......",
        "............",
    };

    private static final String[] CROSS = {
        "............",
        "..KK.....KK.",
        ".KRRK...KRRK",
        "..KRRK.KRRK.",
        "...KRRKRRK..",
        "....KRRRK...",
        "...KRRRRK...",
        "..KRRKKRRK..",
        ".KRRK..KRRK.",
        "KRRK....KRRK",
        ".KK......KK.",
        "............",
    };

    private static final String[] STAR = {
        ".....KK.....",
        "....KYYK....",
        ".KKKKYYKKKK.",
        "KYYYYYYYYYYK",
        ".KYYYYYYYYK.",
        "..KYYYYYYK..",
        "..KYYYYYYK..",
        ".KYYYYKYYYK.",
        ".KYYKK.KYYK.",
        "KYKK....KKYK",
        ".K........K.",
        "............",
    };

    private static final String[] SKULL = {
        "...KKKKKK...",
        "..KWWWWWWK..",
        ".KWWWWWWWWK.",
        "KWWWWWWWWWWK",
        "KWKKWWWWKKWK",
        "KWKKWWWWKKWK",
        "KWWWWKKWWWWK",
        ".KWWWWWWWWK.",
        ".KWWKWWKWWK.",
        "..KWWWWWWK..",
        "...KKKKKK...",
        "............",
    };

    private static final String[] HUD = {
        "............",
        ".DDDDDDDDDD.",
        ".DuuuuuuuuD.",
        ".DuuuuuuuuD.",
        ".DuuuuuuuuD.",
        ".DuRRuuuYuD.",
        ".DSSSSSSSSD.",
        ".DSKSKSKSKD.",
        ".DDDDDDDDDD.",
        ".....DD.....",
        "....DDDD....",
        "............",
    };

    private static final String[] GSM = {
        ".KKKK.KKKK..",
        "KGGGGKRRRRK.",
        "KGGGGKRRRRK.",
        "KGGGGKRRRRK.",
        "KGGGGKRRRRK.",
        ".KKKK.KKKK..",
        "KuuuuKVVVVK.",
        "KuuuuKVVVVK.",
        "KuuuuKVVVVK.",
        "KuuuuKVVVVK.",
        ".KKKK.KKKK..",
        "............",
    };

    private static final String[] COPY = {
        ".KKKKKK.....",
        "KggggggK....",
        "KggggggK....",
        "KggggggKKK..",
        "KgggWWWWWWK.",
        "KgggWWWWWWK.",
        "KgggWDDDDWK.",
        "KgggWWWWWWK.",
        ".KKKWDDDDWK.",
        "...KWWWWWWK.",
        "...KWWWWWWK.",
        "....KKKKKK..",
    };

    private static final String[] PASTE = {
        "....KKKK....",
        "..KKSSSSKK..",
        ".KbbSKKSbbK.",
        ".KbbbbbbbbK.",
        ".KbWWWWWWbK.",
        ".KbWDDDDWbK.",
        ".KbWWWWWWbK.",
        ".KbWDDDDWbK.",
        ".KbWWWWWWbK.",
        ".KbbbbbbbbK.",
        "..KKKKKKKK..",
        "............",
    };

    private static final String[] CUT = {
        "...K....K...",
        "..KSK..KSK..",
        "...KSKKSK...",
        "...KSKKSK...",
        "....KSSK....",
        "....KSSK....",
        "...KKSSKKK..",
        "..KRRKKSRRK.",
        ".KRKRRKRKRRK",
        ".KRKRRKRKRRK",
        ".KRRRKKRRRK.",
        "..KKK..KKK..",
    };

    private static final String[] PRINT = {
        "...KKKKKK...",
        "..KWWWWWWK..",
        ".KKWWWWWWKK.",
        "KDDDDDDDDDDK",
        "KDsssssGssDK",
        "KDDDDDDDDDDK",
        ".KKWWWWWWKK.",
        "..KWDDDDWK..",
        "..KWWWWWWK..",
        "...KKKKKK...",
        "............",
        "............",
    };

    private static final String[] UNDO = {
        "............",
        "............",
        "...K........",
        "..KKKKKK....",
        ".KKKKKKK....",
        "..KK....K...",
        "...K.....K..",
        ".........K..",
        "........K...",
        ".....KKK....",
        "............",
        "............",
    };

    private static final String[] REDO = {
        "............",
        "............",
        "........K...",
        "....KKKKKK..",
        "....KKKKKKK.",
        "...K....KK..",
        "..K.....K...",
        "..K.........",
        "...K........",
        "....KKK.....",
        "............",
        "............",
    };

    private static final String[] SAVE = {
        "............",
        ".LLLLLLLLLL.",
        ".LSSSSSSLLL.",
        ".LSSKSSSLLL.",
        ".LSSSSSSLLL.",
        ".LLLLLLLLLL.",
        ".LWWWWWWWWL.",
        ".LWDDDDDDWL.",
        ".LWWWWWWWWL.",
        ".LWDDDDWWWL.",
        ".LLLLLLLLLL.",
        "............",
    };

    private static final String[] FOLDER = {
        ".KKKK.......",
        "KYYYYKKKKKK.",
        "KYYYYYYYYYYK",
        "KYWWWWWWWWYK",
        "KYYYYYYYYYYK",
        "KYYYYYYYYYYK",
        "KYYYYYYYYYYK",
        "KyyyyyyyyyyK",
        "KyyyyyyyyyyK",
        ".KKKKKKKKKK.",
        "............",
        "............",
    };

    private static final String[] TRASH = {
        "....KKKK....",
        ".KKKSSSSKKK.",
        "KSSSSSSSSSSK",
        ".KSSSSSSSSK.",
        ".KSsSSsSSsK.",
        ".KSsSSsSSsK.",
        ".KSsSSsSSsK.",
        ".KSsSSsSSsK.",
        ".KSSSSSSSSK.",
        "..KssssssK..",
        "...KKKKKK...",
        "............",
    };

    private static final String[] DOCUMENT = {
        "..KKKKKK....",
        ".KWWWWWWK...",
        ".KWWWWWgWK..",
        ".KWWWWWggWK.",
        ".KWDDDDDDWK.",
        ".KWWWWWWWWK.",
        ".KWDDDDDDWK.",
        ".KWWWWWWWWK.",
        ".KWDDDDWWWK.",
        ".KWWWWWWWWK.",
        ".KWWWWWWWWK.",
        "..KKKKKKKK..",
    };

    private static final String[] SELECT_ALL = {
        "............",
        ".KK.KK.KK.K.",
        ".K........K.",
        "............",
        ".K........K.",
        ".K........K.",
        "............",
        ".K........K.",
        ".K........K.",
        "............",
        ".KK.KK.KK.K.",
        "............",
    };

    private static final String[] FULLSCREEN = {
        "............",
        ".KKKK..KKKK.",
        ".KKKK..KKKK.",
        ".KK......KK.",
        ".KK......KK.",
        "............",
        "............",
        ".KK......KK.",
        ".KK......KK.",
        ".KKKK..KKKK.",
        ".KKKK..KKKK.",
        "............",
    };

    private static final String[] BUG = {
        "..K......K..",
        ".KKK....KKK.",
        "..KKKKKKKK..",
        ".K.KGGGGK.K.",
        "KKKGGGGGGKKK",
        ".KKGGKKGGKK.",
        "KKKGGGGGGKKK",
        ".KKGGKKGGKK.",
        "..KGGGGGGK..",
        "...KGGGGK...",
        "....KKKK....",
        "............",
    };

    private static final String[] RELOAD = {
        "............",
        ".......KKK..",
        "...KKKK.KK..",
        "..KK.....K..",
        "..K.........",
        "..K......K..",
        "..K......K..",
        "..K......K..",
        "..KK....KK..",
        "...KKKKKK...",
        "............",
        "............",
    };

    private static final String[] PERSON = {
        "...KKKKKK...",
        "..KBBBBBBK..",
        "..KBPPPPBK..",
        "..KPPPPPPK..",
        "..KPKPPKPK..",
        "..KKPPPPKK..",
        ".KuuuuuuuuK.",
        ".KuuuuuuuuK.",
        ".KuuKKKKuuK.",
        "..KBBKKBBK..",
        "...KK..KK...",
        "............",
    };

    private static final String[] POWER = {
        "............",
        ".....RR.....",
        ".....RR.....",
        "...R.RR.R...",
        "..RR.RR.RR..",
        "..R..RR..R..",
        "..R......R..",
        "..R......R..",
        "..RR....RR..",
        "...RR..RR...",
        "....RRRR....",
        "............",
    };

    private static final String[] TERMINAL = {
        ".KKKKKKKKKK.",
        "KDDDDDDDDDDK",
        "KDDDDDDDDDDK",
        "KDGDDDDDDDDK",
        "KDDGDDDDDDDK",
        "KDGDDGGGDDDK",
        "KDDDDDDDDDDK",
        "KDDDDDDDDDDK",
        ".KKKKKKKKKK.",
        "............",
        "............",
        "............",
    };

    private static final String[] SLASH = {
        "............",
        "........KK..",
        ".......KK...",
        ".......KK...",
        "......KK....",
        "......KK....",
        ".....KK.....",
        ".....KK.....",
        "....KK......",
        "....KK......",
        "...KK.......",
        "............",
    };

    private static final String[] QUESTION = {
        "............",
        "...KKKKKK...",
        "...KKKKKK...",
        ".......KK...",
        ".......KK...",
        ".....KKKK...",
        ".....KKKK...",
        "............",
        "............",
        ".....KK.....",
        ".....KK.....",
        "............",
    };

    private static final String[] MIC = {
        "............",
        "....DDDD....",
        "...DSSSsD...",
        "...DSSSsD...",
        "...DSSSsD...",
        ".D.DSSSsD.D.",
        ".D..DDDD..D.",
        "..D......D..",
        "...DDDDDD...",
        ".....DD.....",
        "....DDDD....",
        "............",
    };

    private static final String[] SPEAKER = {
        ".....KK.....",
        ".KKKKSSKK...",
        "KSSSSSSKKK..",
        "KSSSSSSKKKK.",
        "KSSSSSSKKKK.",
        "KSSSSSSKKK..",
        ".KKKKSSKK...",
        ".....KK.....",
        "............",
        "............",
        "............",
        "............",
    };

    private static final String[] MUTE = {
        ".....KK.....",
        ".KKKKSSKK.K.",
        "KSSSSSSRKKRK",
        "KSSSSSSKRRK.",
        "KSSSSSSKRRK.",
        "KSSSSSSKRRK.",
        ".KKKKSSKRRK.",
        ".....KKRKKRK",
        ".......K..K.",
        "............",
        "............",
        "............",
    };

    private static final String[] ZOOM_IN = {
        "............",
        "...KKKK.....",
        "..KDDDDK....",
        ".KDlDDlDK...",
        ".KDDDDDDK...",
        ".KDDDDDDK...",
        ".KDlDDlDK...",
        "..KDDDDBBK..",
        "...KKKKKBBK.",
        "........KBBK",
        ".........KBK",
        "..........K.",
    };

    private static final String[] ZOOM_OUT = {
        "............",
        "...KKKK.....",
        "..KDDDDK....",
        ".KDllllDK...",
        ".KDDDDDDK...",
        ".KDDDDDDK...",
        ".KDllllDK...",
        "..KDDDDBBK..",
        "...KKKKKBBK.",
        "........KBBK",
        ".........KBK",
        "..........K.",
    };

    private static final String[] SUN = {
        "............",
        ".....OO.....",
        "..OO....OO..",
        "..O.YYYY.O..",
        "...YYYYYY...",
        ".O.YYYYYY.O.",
        ".O.YYYYYY.O.",
        "...YYYYYY...",
        "..O.YYYY.O..",
        "..OO....OO..",
        ".....OO.....",
        "............",
    };

    private static final String[] MOON = {
        "............",
        "....KK......",
        "...KYYK.....",
        "..KYYK......",
        ".KYYYK......",
        ".KYYYK......",
        ".KYYYK......",
        ".KYYYYKKK...",
        "..KYYYYYYK..",
        "...KYYYYK...",
        "....KKKK....",
        "............",
    };

    private static final String[] BELL = {
        ".....KK.....",
        "....KYYK....",
        "...KYYYYK...",
        "..KYYYYYYK..",
        "..KYYYYYYK..",
        ".KYYYYYYYYK.",
        ".KYYYYYYYYK.",
        "KYYYYYYYYYYK",
        ".KKKKKKKKKK.",
        "....KyyK....",
        ".....KK.....",
        "............",
    };

    private static final String[] WAND = {
        "........K...",
        ".......KYK..",
        "......KYWYK.",
        ".......KYK..",
        "......KBBK..",
        ".....KBBK...",
        "....KBBK....",
        "...KBBK.....",
        "..KBBK......",
        ".KBBK.......",
        "KBBK........",
        ".KK.........",
    };

    private static final String[] ROCKET = {
        ".....KK.....",
        "....KRRK....",
        "...KRRRRK...",
        "...KWWWWK...",
        "...KWuuWK...",
        "...KWuuWK...",
        "..KRWWWWRK..",
        ".KRRWWWWRRK.",
        "..KKOOOOKK..",
        "....KYYK....",
        "....KYYK....",
        ".....KK.....",
    };

    private static final String[] TANK = {
        "............",
        ".SSSSSSSSSS.",
        ".SllllllllS.",
        ".SllllllllS.",
        ".SuuuuuuuuS.",
        ".SuuWuuuuuS.",
        ".SuuuuuuuuS.",
        ".SuuuuuuuuS.",
        ".SSSSSSSSSS.",
        "............",
        "............",
        "............",
    };

    private static final String[] BATTERY = {
        "....KKKK....",
        "...KSSSSK...",
        "..KDDDDDDK..",
        "..KDGGGGDK..",
        "..KDGGGGDK..",
        "..KDGGGGDK..",
        "..KDDDDDDK..",
        "..KDDDDDDK..",
        "..KDDDDDDK..",
        "..KDDDDDDK..",
        "...KKKKKK...",
        "............",
    };

    private static final String[] REDSTONE = {
        ".....K......",
        "....KRK.....",
        "...KRRRK....",
        "..KRRrRRK...",
        ".KRRRRRRRK..",
        "KRRrRRrRRRK.",
        "KRRRRRRRRRRK",
        ".KKKKKKKKKK.",
        "............",
        "............",
        "............",
        "............",
    };

    private static final String[] ROD = {
        "............",
        ".........K..",
        "........KWK.",
        ".......KBKWK",
        "......KBKKWK",
        ".....KBK.KWK",
        "....KBK..KRK",
        "...KBK...KWK",
        "..KBK.....K.",
        ".KBK........",
        "KBK.........",
        ".K..........",
    };

    private static final String[] MINECART = {
        ".K........K.",
        "KSK......KSK",
        "KSSKKKKKKSSK",
        "KSSSSSSSSSSK",
        "KSssssssssSK",
        "KSSSSSSSSSSK",
        ".KDDKKKKDDK.",
        ".KDDK..KDDK.",
        "..KK....KK..",
        "............",
        "............",
        "............",
    };

    private static final String[] BED = {
        ".K........K.",
        "KBKKKKKKKKBK",
        "KBWWRRRRRRBK",
        "KBWWRRRRRRBK",
        "KBBBBBBBBBBK",
        "KBKKKKKKKKBK",
        "KBK......KBK",
        ".K........K.",
        "............",
        "............",
        "............",
        "............",
    };

    private static final String[] PORTAL = {
        "...KKKKKK...",
        "..KDDDDDDK..",
        "..KDVVVVDK..",
        "..KDVuuVDK..",
        "..KDVuVVDK..",
        "..KDVVuVDK..",
        "..KDVuuVDK..",
        "..KDVVVVDK..",
        "..KDDDDDDK..",
        "...KKKKKK...",
        "............",
        "............",
    };

    private static final String[] GLOBE = {
        "............",
        "...KKKKKK...",
        "..KuuuuuuK..",
        ".KuuGGuuuuK.",
        ".KuGGGuuGuK.",
        ".KuuGuuuGuK.",
        ".KuuuuuGGuK.",
        ".KuuuuuGGuK.",
        ".KuuuuuuuuK.",
        "..KuuuuuuK..",
        "...KKKKKK...",
        "............",
    };

    private static final String[] SAPLING = {
        ".....KK.....",
        "...KKGGKK...",
        "..KGGGGGGK..",
        ".KGGGhGGGGK.",
        "..KGGGGGGK..",
        "...KGGGGK...",
        "....KBBK....",
        "....KBBK....",
        "...KBBBBK...",
        "..KddddddK..",
        "...KKKKKK...",
        "............",
    };

    private static final String[] TNT = {
        "..KKKKKKKK..",
        ".KRRRRRRRRK.",
        ".KRRRRRRRRK.",
        ".KWWWWWWWWK.",
        ".KWKWKWKWWK.",
        ".KWWWWWWWWK.",
        ".KRRRRRRRRK.",
        ".KRRRRRRRRK.",
        "..KKKKKKKK..",
        "............",
        "............",
        "............",
    };

    private static final String[] CREEPER = {
        "............",
        ".GGGGGGGGGG.",
        ".GhGGGGGhGG.",
        ".GKKGGGGKKG.",
        ".GKKGGGGKKG.",
        ".GGGKKKKGGG.",
        ".GGKKKKKKGG.",
        ".GGKKKKKKGG.",
        ".GGKKGGKKGG.",
        ".GhGGGGGGhG.",
        "............",
        "............",
    };

    private static final String[] SCROLL = {
        ".KKKKKKKKKK.",
        "KpPPPPPPPPpK",
        ".KPPDDDDPPK.",
        ".KPPPPPPPPK.",
        ".KPPDDDDPPK.",
        ".KPPPPPPPPK.",
        "KpPPPPPPPPpK",
        ".KKKKKKKKKK.",
        "............",
        "............",
        "............",
        "............",
    };

    private static final String[] COIN = {
        "............",
        "...KKKKKK...",
        "..KyyyyyyK..",
        ".KyWWYYYyyK.",
        ".KyYYyyYYyK.",
        ".KyYYyyYYyK.",
        ".KyYYyyYYyK.",
        ".KyYYyyYYyK.",
        ".KyyYYYYyyK.",
        "..KyyyyyyK..",
        "...KKKKKK...",
        "............",
    };

    private static final String[] TROPHY = {
        "..KKKKKKKK..",
        ".KYYYYYYYYK.",
        "KYYYYYYYYYYK",
        "KYKYYYYYYKYK",
        "KYKYWYYYYKYK",
        ".KYYWYYYYYK.",
        "..KYYYYYYK..",
        "...KKYYKK...",
        "...KKyyKK...",
        "..KyyyyyyK..",
        "..KyyyyyyK..",
        "...KKKKKK...",
    };

    private static final String[] FLAG = {
        ".KKKKKKK....",
        "KBRRRRRRK...",
        "KBRRRRrRRK..",
        "KBRRRRRRK...",
        "KBrrRRRK....",
        "KBKKKKK.....",
        "KBK.........",
        "KBK.........",
        "KBK.........",
        "KBBK........",
        ".KK.........",
        "............",
    };

    private static final String[] DRUMSTICK = {
        "............",
        "......KKK...",
        ".....KOOOK..",
        "....KOOOOOK.",
        "...KOOOBBOOK",
        "...KOOOBOBOK",
        "....KWOBOBK.",
        "...KWKOBBK..",
        ".KKWK.KKK...",
        "KWWK........",
        "KWWK........",
        ".KK.........",
    };

    private static final String[] KEY_A = {
        "............",
        ".....KK.....",
        ".....KK.....",
        "...KK..KK...",
        "...KK..KK...",
        "...KKKKKK...",
        "...KKKKKK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "............",
    };

    private static final String[] KEY_B = {
        "............",
        "...KKKK.....",
        "...KKKK.....",
        "...KK..KK...",
        "...KK..KK...",
        "...KKKK.....",
        "...KKKK.....",
        "...KK..KK...",
        "...KK..KK...",
        "...KKKK.....",
        "...KKKK.....",
        "............",
    };

    private static final String[] KEY_C = {
        "............",
        "...KKKKKK...",
        "...KKKKKK...",
        "...KK.......",
        "...KK.......",
        "...KK.......",
        "...KK.......",
        "...KK.......",
        "...KK.......",
        "...KKKKKK...",
        "...KKKKKK...",
        "............",
    };

    private static final String[] KEY_D = {
        "............",
        "...KKKK.....",
        "...KKKK.....",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KKKK.....",
        "...KKKK.....",
        "............",
    };

    private static final String[] KEY_E = {
        "............",
        "...KKKKKK...",
        "...KKKKKK...",
        "...KK.......",
        "...KK.......",
        "...KKKK.....",
        "...KKKK.....",
        "...KK.......",
        "...KK.......",
        "...KKKKKK...",
        "...KKKKKK...",
        "............",
    };

    private static final String[] KEY_F = {
        "............",
        "...KKKKKK...",
        "...KKKKKK...",
        "...KK.......",
        "...KK.......",
        "...KKKK.....",
        "...KKKK.....",
        "...KK.......",
        "...KK.......",
        "...KK.......",
        "...KK.......",
        "............",
    };

    private static final String[] KEY_G = {
        "............",
        "...KKKKKK...",
        "...KKKKKK...",
        "...KK.......",
        "...KK.......",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KKKKKK...",
        "...KKKKKK...",
        "............",
    };

    private static final String[] KEY_H = {
        "............",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KKKKKK...",
        "...KKKKKK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "............",
    };

    private static final String[] KEY_I = {
        "............",
        "...KKKKKK...",
        "...KKKKKK...",
        ".....KK.....",
        ".....KK.....",
        ".....KK.....",
        ".....KK.....",
        ".....KK.....",
        ".....KK.....",
        "...KKKKKK...",
        "...KKKKKK...",
        "............",
    };

    private static final String[] KEY_J = {
        "............",
        ".......KK...",
        ".......KK...",
        ".......KK...",
        ".......KK...",
        ".......KK...",
        ".......KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KKKKKK...",
        "...KKKKKK...",
        "............",
    };

    private static final String[] KEY_K = {
        "............",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KKKK.....",
        "...KKKK.....",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "............",
    };

    private static final String[] KEY_L = {
        "............",
        "...KK.......",
        "...KK.......",
        "...KK.......",
        "...KK.......",
        "...KK.......",
        "...KK.......",
        "...KK.......",
        "...KK.......",
        "...KKKKKK...",
        "...KKKKKK...",
        "............",
    };

    private static final String[] KEY_M = {
        "............",
        "...KK..KK...",
        "...KK..KK...",
        "...KKKKKK...",
        "...KKKKKK...",
        "...KKKKKK...",
        "...KKKKKK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "............",
    };

    private static final String[] KEY_N = {
        "............",
        "...KKKK.....",
        "...KKKK.....",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "............",
    };

    private static final String[] KEY_O = {
        "............",
        "...KKKKKK...",
        "...KKKKKK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KKKKKK...",
        "...KKKKKK...",
        "............",
    };

    private static final String[] KEY_P = {
        "............",
        "...KKKKKK...",
        "...KKKKKK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KKKKKK...",
        "...KKKKKK...",
        "...KK.......",
        "...KK.......",
        "...KK.......",
        "...KK.......",
        "............",
    };

    private static final String[] KEY_Q = {
        "............",
        "...KKKKKK...",
        "...KKKKKK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KKKKKK...",
        "...KKKKKK...",
        ".......KK...",
        ".......KK...",
        "............",
    };

    private static final String[] KEY_R = {
        "............",
        "...KKKK.....",
        "...KKKK.....",
        "...KK..KK...",
        "...KK..KK...",
        "...KKKK.....",
        "...KKKK.....",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "............",
    };

    private static final String[] KEY_S = {
        "............",
        "...KKKKKK...",
        "...KKKKKK...",
        "...KK.......",
        "...KK.......",
        "...KKKKKK...",
        "...KKKKKK...",
        ".......KK...",
        ".......KK...",
        "...KKKKKK...",
        "...KKKKKK...",
        "............",
    };

    private static final String[] KEY_T = {
        "............",
        "...KKKKKK...",
        "...KKKKKK...",
        ".....KK.....",
        ".....KK.....",
        ".....KK.....",
        ".....KK.....",
        ".....KK.....",
        ".....KK.....",
        ".....KK.....",
        ".....KK.....",
        "............",
    };

    private static final String[] KEY_U = {
        "............",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KKKKKK...",
        "...KKKKKK...",
        "............",
    };

    private static final String[] KEY_V = {
        "............",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        ".....KK.....",
        ".....KK.....",
        "............",
    };

    private static final String[] KEY_W = {
        "............",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KKKKKK...",
        "...KKKKKK...",
        "...KKKKKK...",
        "...KKKKKK...",
        "...KK..KK...",
        "...KK..KK...",
        "............",
    };

    private static final String[] KEY_X = {
        "............",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        ".....KK.....",
        ".....KK.....",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "............",
    };

    private static final String[] KEY_Y = {
        "............",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        ".....KK.....",
        ".....KK.....",
        ".....KK.....",
        ".....KK.....",
        ".....KK.....",
        ".....KK.....",
        "............",
    };

    private static final String[] KEY_Z = {
        "............",
        "...KKKKKK...",
        "...KKKKKK...",
        ".......KK...",
        ".......KK...",
        ".....KK.....",
        ".....KK.....",
        "...KK.......",
        "...KK.......",
        "...KKKKKK...",
        "...KKKKKK...",
        "............",
    };

    private static final String[] KEY_0 = {
        "............",
        "...KKKKKK...",
        "...KKKKKK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KKKKKK...",
        "...KKKKKK...",
        "............",
    };

    private static final String[] KEY_1 = {
        "............",
        ".....KK.....",
        ".....KK.....",
        "...KKKK.....",
        "...KKKK.....",
        ".....KK.....",
        ".....KK.....",
        ".....KK.....",
        ".....KK.....",
        "...KKKKKK...",
        "...KKKKKK...",
        "............",
    };

    private static final String[] KEY_2 = {
        "............",
        "...KKKKKK...",
        "...KKKKKK...",
        ".......KK...",
        ".......KK...",
        "...KKKKKK...",
        "...KKKKKK...",
        "...KK.......",
        "...KK.......",
        "...KKKKKK...",
        "...KKKKKK...",
        "............",
    };

    private static final String[] KEY_3 = {
        "............",
        "...KKKKKK...",
        "...KKKKKK...",
        ".......KK...",
        ".......KK...",
        "...KKKKKK...",
        "...KKKKKK...",
        ".......KK...",
        ".......KK...",
        "...KKKKKK...",
        "...KKKKKK...",
        "............",
    };

    private static final String[] KEY_4 = {
        "............",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KKKKKK...",
        "...KKKKKK...",
        ".......KK...",
        ".......KK...",
        ".......KK...",
        ".......KK...",
        "............",
    };

    private static final String[] KEY_5 = {
        "............",
        "...KKKKKK...",
        "...KKKKKK...",
        "...KK.......",
        "...KK.......",
        "...KKKKKK...",
        "...KKKKKK...",
        ".......KK...",
        ".......KK...",
        "...KKKKKK...",
        "...KKKKKK...",
        "............",
    };

    private static final String[] KEY_6 = {
        "............",
        "...KKKKKK...",
        "...KKKKKK...",
        "...KK.......",
        "...KK.......",
        "...KKKKKK...",
        "...KKKKKK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KKKKKK...",
        "...KKKKKK...",
        "............",
    };

    private static final String[] KEY_7 = {
        "............",
        "...KKKKKK...",
        "...KKKKKK...",
        ".......KK...",
        ".......KK...",
        ".......KK...",
        ".......KK...",
        ".....KK.....",
        ".....KK.....",
        ".....KK.....",
        ".....KK.....",
        "............",
    };

    private static final String[] KEY_8 = {
        "............",
        "...KKKKKK...",
        "...KKKKKK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KKKKKK...",
        "...KKKKKK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KKKKKK...",
        "...KKKKKK...",
        "............",
    };

    private static final String[] KEY_9 = {
        "............",
        "...KKKKKK...",
        "...KKKKKK...",
        "...KK..KK...",
        "...KK..KK...",
        "...KKKKKK...",
        "...KKKKKK...",
        ".......KK...",
        ".......KK...",
        "...KKKKKK...",
        "...KKKKKK...",
        "............",
    };

    private static final String[] MOUSE = {
        "..KKKKKKKK..",
        ".KWWWDDWWWK.",
        "KWWWWDDWWWWK",
        "KWWWWDDWWWWK",
        "KWDDDDDDDDWK",
        "KWWWWWWWWWWK",
        "KWWWWWWWWWWK",
        "KWWWWWWWWWWK",
        ".KWWWWWWWWK.",
        "..KggggggK..",
        "...KKKKKK...",
        "............",
    };

    private static final String[] MOUSE_L = {
        ".KKKKKKKKK..",
        "KRRRRDDWWWK.",
        "KRRRRDDWWWWK",
        "KRRRRDDWWWWK",
        "KWDDDDDDDDWK",
        "KWWWWWWWWWWK",
        "KWWWWWWWWWWK",
        "KWWWWWWWWWWK",
        ".KWWWWWWWWK.",
        "..KggggggK..",
        "...KKKKKK...",
        "............",
    };

    private static final String[] MOUSE_R = {
        "..KKKKKKKKK.",
        ".KWWWDDRRRRK",
        "KWWWWDDRRRRK",
        "KWWWWDDRRRRK",
        "KWDDDDDDDDWK",
        "KWWWWWWWWWWK",
        "KWWWWWWWWWWK",
        "KWWWWWWWWWWK",
        ".KWWWWWWWWK.",
        "..KggggggK..",
        "...KKKKKK...",
        "............",
    };

    private static final String[] MOUSE_M = {
        "..KKKKKKKK..",
        ".KWWWRRWWWK.",
        "KWWWWRRWWWWK",
        "KWWWWRRWWWWK",
        "KWDDDDDDDDWK",
        "KWWWWWWWWWWK",
        "KWWWWWWWWWWK",
        "KWWWWWWWWWWK",
        ".KWWWWWWWWK.",
        "..KggggggK..",
        "...KKKKKK...",
        "............",
    };

    private static final String[] CURSOR = {
        "............",
        ".K..........",
        ".KK.........",
        ".KWK........",
        ".KWWK.......",
        ".KWWWK......",
        ".KWWWWK.....",
        ".KWWWWWK....",
        ".KWWKWK.....",
        ".KWK.KWK....",
        ".KK...KK....",
        "............",
    };

    private static final String[] HAND = {
        "...K.K.K....",
        "..KPKPKPK...",
        "..KPPPPPPK..",
        ".KPPPPPPPPK.",
        "KPPPPPPPPPK.",
        "KPPPPPPPPPK.",
        ".KPPPPPPPPK.",
        "..KPPPPPPK..",
        "...KPPPPK...",
        "....KKKK....",
        "............",
        "............",
    };

    private static final String[] SHIFT = {
        "............",
        ".....KK.....",
        "....KKKK....",
        "...KK..KK...",
        "..KK....KK..",
        ".KKKK..KKKK.",
        "....K..K....",
        "....K..K....",
        "....KKKK....",
        "............",
        "............",
        "............",
    };

    private static final String[] ENTER = {
        "............",
        "............",
        "........KK..",
        "........KK..",
        "........KK..",
        "...K....KK..",
        "..K.....KK..",
        ".KKKKKKKKK..",
        "..K.........",
        "...K........",
        "............",
        "............",
    };

    private static final String[] SPACE = {
        "............",
        "............",
        "............",
        "............",
        "............",
        ".K........K.",
        ".K........K.",
        ".K........K.",
        ".KKKKKKKKKK.",
        "............",
        "............",
        "............",
    };

    private static final String[] BACKSPACE = {
        "............",
        "....KKKKKK..",
        "...K......K.",
        "..K.K..K..K.",
        ".K...KK...K.",
        ".K...KK...K.",
        "..K.K..K..K.",
        "...K......K.",
        "....KKKKKK..",
        "............",
        "............",
        "............",
    };

    private static final String[] ESC = {
        "............",
        "............",
        "............",
        "KKK.KKK.KKK.",
        "K...K...K...",
        "KK..KKK.K...",
        "K.....K.K...",
        "KKK.KKK.KKK.",
        "............",
        "............",
        "............",
        "............",
    };

    private static final String[] DEL = {
        "............",
        "............",
        "............",
        "KK..KKK.K...",
        "K.K.K...K...",
        "K.K.KK..K...",
        "K.K.K...K...",
        "KK..KKK.KKK.",
        "............",
        "............",
        "............",
        "............",
    };

    private static final String[] ALT = {
        "............",
        "............",
        "............",
        ".K..K...KKK.",
        "K.K.K....K..",
        "KKK.K....K..",
        "K.K.K....K..",
        "K.K.KKK..K..",
        "............",
        "............",
        "............",
        "............",
    };

    private static final String[] CTRL = {
        "............",
        "............",
        "............",
        "KKK.KKK.K...",
        "K....K..K...",
        "K....K..K...",
        "K....K..K...",
        "KKK..K..KKK.",
        "............",
        "............",
        "............",
        "............",
    };

    private static final String[] F1 = {
        "............",
        "............",
        "............",
        "..KKK..K....",
        "..K...KK....",
        "..KK...K....",
        "..K....K....",
        "..K...KKK...",
        "............",
        "............",
        "............",
        "............",
    };

    private static final String[] F2 = {
        "............",
        "............",
        "............",
        "..KKK.KKK...",
        "..K.....K...",
        "..KK..KKK...",
        "..K...K.....",
        "..K...KKK...",
        "............",
        "............",
        "............",
        "............",
    };

    private static final String[] F4 = {
        "............",
        "............",
        "............",
        "..KKK.K.K...",
        "..K...K.K...",
        "..KK..KKK...",
        "..K.....K...",
        "..K.....K...",
        "............",
        "............",
        "............",
        "............",
    };

    private static final String[] F5 = {
        "............",
        "............",
        "............",
        "..KKK.KKK...",
        "..K...K.....",
        "..KK..KKK...",
        "..K.....K...",
        "..K...KKK...",
        "............",
        "............",
        "............",
        "............",
    };

    private static final String[] F6 = {
        "............",
        "............",
        "............",
        "..KKK.KKK...",
        "..K...K.....",
        "..KK..KKK...",
        "..K...K.K...",
        "..K...KKK...",
        "............",
        "............",
        "............",
        "............",
    };

    private static final String[] F7 = {
        "............",
        "............",
        "............",
        "..KKK.KKK...",
        "..K.....K...",
        "..KK....K...",
        "..K....K....",
        "..K....K....",
        "............",
        "............",
        "............",
        "............",
    };

    private static final String[] F8 = {
        "............",
        "............",
        "............",
        "..KKK.KKK...",
        "..K...K.K...",
        "..KK..KKK...",
        "..K...K.K...",
        "..K...KKK...",
        "............",
        "............",
        "............",
        "............",
    };

    private static final String[] F9 = {
        "............",
        "............",
        "............",
        "..KKK.KKK...",
        "..K...K.K...",
        "..KK..KKK...",
        "..K.....K...",
        "..K...KKK...",
        "............",
        "............",
        "............",
        "............",
    };

    private static final String[] F10 = {
        "............",
        "............",
        "............",
        "KKK..K..KKK.",
        "K...KK..K.K.",
        "KK...K..K.K.",
        "K....K..K.K.",
        "K...KKK.KKK.",
        "............",
        "............",
        "............",
        "............",
    };

    private static final String[] F11 = {
        "............",
        "............",
        "............",
        "KKK..K...K..",
        "K...KK..KK..",
        "KK...K...K..",
        "K....K...K..",
        "K...KKK.KKK.",
        "............",
        "............",
        "............",
        "............",
    };

    private static final String[] F12 = {
        "............",
        "............",
        "............",
        "KKK..K..KKK.",
        "K...KK....K.",
        "KK...K..KKK.",
        "K....K..K...",
        "K...KKK.KKK.",
        "............",
        "............",
        "............",
        "............",
    };

    private static final String[] ZOMBIE = {
        ".KKKKKKKKKK.",
        "KzzzzzzzzzzK",
        "KzhzzzzzzhzK",
        "KzKKzzzzKKzK",
        "KzKKzzzzKKzK",
        "KzzzzKKzzzzK",
        "KzzzKKKKzzzK",
        "KzzKzKKzKzzK",
        "KzzzzzzzzzzK",
        ".KKKKKKKKKK.",
        "............",
        "............",
    };

    private static final String[] BONE = {
        ".........KK.",
        "........KWWK",
        "........KWWK",
        ".......KWWK.",
        "......KWWK..",
        ".....KWWK...",
        "....KWWK....",
        "...KWWK.....",
        ".KKWWK......",
        "KWWWK.......",
        "KWWK........",
        ".KK.........",
    };

    private static final String[] PISTOL = {
        ".KKKKKKKKK..",
        "KSSSSSSSSSK.",
        "KSssssssssSK",
        "KSSSSSSSSSK.",
        ".KKDDDKKKK..",
        "..KDDDK.....",
        "..KDDDK.....",
        "..KDDDK.....",
        "...KKK......",
        "............",
        "............",
        "............",
    };

    private static final String[] BULLET = {
        ".....KK.....",
        "....KOOK....",
        "...KOOOOK...",
        "...KYYYYK...",
        "...KYYYYK...",
        "...KYYYYK...",
        "...KYyyYK...",
        "...KyyyyK...",
        "..KyyyyyyK..",
        "..KSSSSSSK..",
        "...KKKKKK...",
        "............",
    };

    private static final String[] MEDKIT = {
        "....KKKK....",
        ".KKKSSSSKKK.",
        "KWWWWWWWWWWK",
        "KWWWWRRWWWWK",
        "KWWRRRRRRWWK",
        "KWWRRRRRRWWK",
        "KWWWWRRWWWWK",
        "KWWWWWWWWWWK",
        ".KKKKKKKKKK.",
        "............",
        "............",
        "............",
    };

    private static final String[] SYRINGE = {
        "..........K.",
        ".........KDK",
        "........KDK.",
        ".......KDK..",
        ".....KKgDK..",
        "....KRggK...",
        "...KRggK....",
        "..KRggK.....",
        "..KggK......",
        ".KSKK.......",
        "KSK.........",
        ".K..........",
    };

    private static final String[] KNIFE = {
        "..........K.",
        ".........KSK",
        "........KSSK",
        ".......KSSK.",
        "......KSSK..",
        ".....KSSK...",
        "...KKSSK....",
        "..KDSSK.....",
        "..KBDK......",
        ".KBBK.......",
        "KBBK........",
        ".KK.........",
    };

    private static final String[] BAT = {
        "............",
        ".........KK.",
        "........KBbK",
        ".......KBbbK",
        "......KBbbK.",
        ".....KBbbK..",
        "....KBbbK...",
        "...KBbbK....",
        "..KBbbK.....",
        ".KBbbK......",
        "KBbbK.......",
        ".KKK........",
    };

    private static final String[] FLASHLIGHT = {
        "..K..K..K...",
        ".KYKKYKKYK..",
        "..KKSSSSK...",
        "..KSYYYYSK..",
        "...KDDDDK...",
        "...KDssDK...",
        "...KDDDDK...",
        "...KDssDK...",
        "...KDDDDK...",
        "...KDDDDK...",
        "....KKKK....",
        "............",
    };

    private static final String[] GRENADE = {
        ".......KK...",
        "......KYYK..",
        ".....KKYK...",
        "....KSSK....",
        "...KKSSKK...",
        "..KGGGGGGK..",
        "..KGWGhGGK..",
        "..KGhGGhGK..",
        "..KGGhhGGK..",
        "..KGGhGGGK..",
        "...KKGGKK...",
        ".....KK.....",
    };

    private static final String[] WARNING = {
        ".....KK.....",
        "....KYYK....",
        "...KYYYYK...",
        "...KYKKYK...",
        "..KYYKKYYK..",
        "..KYYKKYYK..",
        ".KYYYYYYYYK.",
        ".KYYYKKYYYK.",
        "KYYYYKKYYYYK",
        "KYYYYYYYYYYK",
        ".KKKKKKKKKK.",
        "............",
    };

    private static final String[] BIOHAZARD = {
        "............",
        "...KKKKKK...",
        "..KKKKKKKK..",
        ".KKKYKKYKKK.",
        ".KKYYKKYYKK.",
        ".KKYYKKYYKK.",
        ".KKYYKKYYKK.",
        ".KKKKYYKKKK.",
        ".KKKKYYKKKK.",
        "..KKKKKKKK..",
        "...KKKKKK...",
        "............",
    };

    private static final String[] CAMPFIRE = {
        ".....K......",
        "....KOK.....",
        "...KOOOK....",
        "..KOOYOOK...",
        "..KOYYYOK...",
        "..KKOOOKKK..",
        ".KBBBBBBBBK.",
        "KBBbBBBBbBBK",
        "KBKKKKKKKKBK",
        ".K........K.",
        "............",
        "............",
    };

    private static final String[] TENT = {
        ".....KK.....",
        "....KRRK....",
        "...KRRRRK...",
        "..KRRWWRRK..",
        ".KRRRWWRRRK.",
        "KRRRRWWRRRRK",
        "KRRRRWWRRRRK",
        "KddddddddddK",
        ".KKKKKKKKKK.",
        "............",
        "............",
        "............",
    };

    private static final String[] CAN = {
        "..KKKKKKKK..",
        ".KSSSSSSSSK.",
        "KSSSSSSSSSSK",
        "KRRRRRRRRRRK",
        "KRWWRRWWRRRK",
        "KRRRRRRRRRRK",
        "KRRRRRRRRRRK",
        "KSSSSSSSSSSK",
        ".KssssssssK.",
        "..KKKKKKKK..",
        "............",
        "............",
    };

    private static final String[] BOTTLE = {
        "....KKKK....",
        "...KLLLLK...",
        "....KggK....",
        "...KgllgK...",
        "..KgllllgK..",
        "..KguuuugK..",
        "..KguuuugK..",
        "..KguuuugK..",
        "..KguuuugK..",
        "...KggggK...",
        "....KKKK....",
        "............",
    };

    private static final String[] STAFF = {
        ".........K..",
        ".......KKYK.",
        "......KvWvvK",
        "......KvvvvK",
        "......KvvvYK",
        "......KBBKK.",
        ".....KBBK...",
        "....KBBK....",
        "...KBBK.....",
        "..KBBK......",
        ".KBBK.......",
        "..KK........",
    };

    private static final String[] SPELLBOOK = {
        "..KKKKKKKK..",
        ".KVVVVVVVVK.",
        ".KVvvvvvvVPK",
        ".KVvvYYvvVPK",
        ".KVvYYYYvVPK",
        ".KVvvYYvvVPK",
        ".KVvvvvvvVPK",
        ".KVVVVVVVVPK",
        "..KPPPPPPPPK",
        "...KKKKKKKK.",
        "............",
        "............",
    };

    private static final String[] CRYSTAL = {
        ".....KK.....",
        "....KCCK....",
        "...KCCCCK...",
        "..KCWCCcCK..",
        "..KCCCCcCK..",
        "..KCCCCcCK..",
        "..KCCCccCK..",
        "...KCCcCK...",
        "....KcCK....",
        ".....KK.....",
        "............",
        "............",
    };

    private static final String[] ORB = {
        "............",
        "....KKKK....",
        "...KvvvvK...",
        "..KvWWvvvK..",
        ".KvvWvvvvvK.",
        ".KvvvvvvvvK.",
        ".KvvvvvvvvK.",
        "..KvvvvvvK..",
        "..KBBBBBBK..",
        ".KBBBBBBBBK.",
        ".KBBBBBBBBK.",
        "..KKKKKKKK..",
    };

    private static final String[] RUNE = {
        "..KKKKKKKK..",
        ".KSSSSSSSSK.",
        "KSSSSSSSSSSK",
        "KSSSSCCSSSSK",
        "KSSSCSSCSSSK",
        "KSSSSCCSSSSK",
        "KSSSCSSSSSSK",
        "KSSSSSCCSSSK",
        "KSSSSSSSSSSK",
        ".KssssssssK.",
        "..KKKKKKKK..",
        "............",
    };

    private static final String[] MANA = {
        ".....K......",
        "....KVK.....",
        "...KVVK.....",
        "...KVVVK....",
        "..KVVVVVK...",
        ".KVVWVVVVK..",
        ".KVWVVVVVK..",
        ".KVVVVVvVK..",
        "..KVVvvVK...",
        "...KKKKK....",
        "............",
        "............",
    };

    private static final String[] WIZHAT = {
        ".....K......",
        "....KVK.....",
        "...KVVK.....",
        "...KVVVK....",
        "..KVVVVVK...",
        "..KVYYYVK...",
        "..KVVVVVKK..",
        ".KDDDDDDDDK.",
        "KDDDDDDDDDDK",
        ".KKKKKKKKKK.",
        "............",
        "............",
    };

    private static final String[] CAULDRON = {
        "..K....K....",
        ".KGKKKKGK...",
        "..KGGGGGGK..",
        ".KDGGGGGGDK.",
        "KDDDDDDDDDDK",
        "KDDDDDDDDDDK",
        ".KDDDDDDDDK.",
        "..KDDDDDDK..",
        ".KDKKKKKKDK.",
        "..K......K..",
        "............",
        "............",
    };

    private static final String[] RING = {
        ".....KK.....",
        "....KCCK....",
        "....KCCK....",
        "...KKCCKK...",
        "..KYYYYYYK..",
        "..KYKKKKYK..",
        ".KYYK..KYYK.",
        ".KYYK..KYYK.",
        "..KYKKKKYK..",
        "..KYYYYYYK..",
        "...KKYYKK...",
        ".....KK.....",
    };

    private static final String[] AMULET = {
        "..K......K..",
        ".KSK....KSK.",
        "..KSK..KSK..",
        "..KSK..KSK..",
        "...KSKKSK...",
        "...KSKKSK...",
        "....KYYK....",
        "...KYYYYK...",
        "...KYVVYK...",
        "...KYYYYK...",
        "....KYYK....",
        ".....KK.....",
    };

    private static final String[] PENTAGRAM = {
        ".....KK.....",
        "....KRRK....",
        ".KKKKRRKKKK.",
        "KRRRRRRRRRRK",
        ".KRRRRRRRRK.",
        "..KRRRRRRK..",
        "..KRRRRRRK..",
        ".KRRRRKRRRK.",
        ".KRRKK.KRRK.",
        "KRKK....KKRK",
        ".K........K.",
        "............",
    };

    private static final String[] HOURGLASS = {
        ".KKKKKKKKKK.",
        "KDDDDDDDDDDK",
        ".KggggggggK.",
        "..KgYYYYgK..",
        "...KgYYgK...",
        "....KggK....",
        "...KgYYgK...",
        "..KgYYYYgK..",
        ".KgYYYYYYgK.",
        "KDDDDDDDDDDK",
        ".KKKKKKKKKK.",
        "............",
    };

    private static final String[] CANDLE = {
        ".....K......",
        "....KYK.....",
        "...KYOYK....",
        "....KOKK....",
        "...KWWWWK...",
        "...KWWWWK...",
        "...KWWWWK...",
        "...KWWWWK...",
        "..KDDDDDDK..",
        "...KKKKKK...",
        "............",
        "............",
    };

    private static final String[] LANTERN = {
        "....KKKK....",
        "...KDDDDK...",
        "..KDKKKKDK..",
        ".KDDDDDDDDK.",
        ".KDYYYYYYDK.",
        ".KDYYWWYYDK.",
        ".KDYYWWYYDK.",
        ".KDYYYYYYDK.",
        ".KDDDDDDDDK.",
        "..KKDDDDKK..",
        "....KKKK....",
        "............",
    };

    private static final String[] WINGS = {
        ".KK......KK.",
        "KWWK....KWWK",
        "KWWWK..KWWWK",
        "KgWWWKKWWWgK",
        "KgWWWWWWWWgK",
        ".KgWWWWWWgK.",
        "..KgWWWWgK..",
        "...KgWWgK...",
        "....KKKK....",
        "............",
        "............",
        "............",
    };

    private static final String[] MUSHROOM = {
        "....KKKK....",
        "..KKRRRRKK..",
        ".KRRWRRRRRK.",
        "KRRRRRWRRRRK",
        "KRRWRRRRWRRK",
        "KRRRRRRRRRRK",
        ".KKPPPPPPKK.",
        "...KPPPPK...",
        "...KPPPPK...",
        "....KKKK....",
        "............",
        "............",
    };

    private static final String[] SNOWFLAKE = {
        "............",
        ".u...CC...u.",
        "..u..CC..u..",
        "...u.CC.u...",
        "....uCCu....",
        ".CCCCWWCCCC.",
        ".CCCCWWCCCC.",
        "....uCCu....",
        "...u.CC.u...",
        "..u..CC..u..",
        ".u...CC...u.",
        "............",
    };

    private static final String[] ATOM = {
        "............",
        "............",
        "..CCC..CCC..",
        "..C.CCCC.C..",
        "..CC.CC.CC..",
        "...CCRRCC...",
        "...CCRRCC...",
        "..CC.CC.CC..",
        "..C.CCCC.C..",
        "..CCC..CCC..",
        "............",
        "............",
    };

    private static final String[] SATELLITE = {
        "............",
        ".KKK.KK.KKK.",
        "KLLLKSSKLLLK",
        "KLLLLSSLLLLK",
        "KLLLLSSLLLLK",
        "KLLLKSSKLLLK",
        ".KKKKSSKKKK.",
        "...KSKKSK...",
        "....K..K....",
        "............",
        "............",
        "............",
    };

    private static final String[] PLANET = {
        "............",
        "............",
        "....KKKK..K.",
        "...KOOOOKKyK",
        "..KOYYOOOyyK",
        "..KOYOOOOKK.",
        "..KOOOOOOK..",
        ".KyOOOOOOK..",
        "KyyKOOOOK...",
        ".KK.KKKK....",
        "............",
        "............",
    };

    private static final String[] UFO = {
        "....KKKK....",
        "...KllllK...",
        ".KKllllllKK.",
        "KSSSSSSSSSSK",
        "KSYSYSYSYSSK",
        ".KssssssssK.",
        "..KYKKKKYK..",
        "...K....K...",
        "............",
        "............",
        "............",
        "............",
    };

    private static final String[] MAGNET = {
        ".KK......KK.",
        "KSSK....KSSK",
        "KSSK....KSSK",
        "KRRK....KRRK",
        "KRRK....KRRK",
        "KRRK....KRRK",
        "KRRRKKKKRRRK",
        ".KRRRRRRRRK.",
        "..KRRRRRRK..",
        "...KKKKKK...",
        "............",
        "............",
    };

    private static final String[] SOLAR = {
        ".KKKKKKKKKK.",
        "KSSSSSSSSSSK",
        "KSLLSLLSLLSK",
        "KSLLSLLSLLSK",
        "KSSSSSSSSSSK",
        "KSLLSLLSLLSK",
        "KSLLSLLSLLSK",
        "KSSSSSSSSSSK",
        ".KKKKSSKKKK.",
        "..KSSSSSSK..",
        "...KKKKKK...",
        "............",
    };

    private static final String[] PIPE = {
        ".KKKK.......",
        "KDSSDK......",
        ".KSSsK......",
        ".KSSsK......",
        ".KSSsKKKKKK.",
        ".KSSSSSSSSDK",
        ".KSSSSSSSsDK",
        ".KSSSSSSSSDK",
        "..KKKKKKKKK.",
        "............",
        "............",
        "............",
    };

    private static final String[] DRILL = {
        "...KKKKKK...",
        "..KYYYYYYK..",
        "..KYDDDDYK..",
        "...KSSSSK...",
        "...KSsSSK...",
        "....KSSK....",
        "....KsSK....",
        "....KSSK....",
        "....KssK....",
        ".....KSK....",
        "......K.....",
        "............",
    };

    private static final String[] JETPACK = {
        "...KK..KK...",
        "..KSSKKSSK..",
        ".KSRRSSRRSK.",
        ".KSRrSSRrSK.",
        ".KSDDDDDDSK.",
        ".KSRRSSRRSK.",
        ".KSRrSSRrSK.",
        "..KSSSSSSK..",
        "..KOKOOKOK..",
        "..KYKYYKYK..",
        "...K.KK.K...",
        "............",
    };

    private static final String[] TESTTUBE = {
        "....KKKK....",
        "...KbbbbK...",
        "...KgllgK...",
        "...KgllgK...",
        "...KgllgK...",
        "...KgGGgK...",
        "...KgGGgK...",
        "...KgGGgK...",
        "....KggK....",
        ".....KK.....",
        "............",
        "............",
    };

    private static final String[] RADAR = {
        "............",
        "............",
        "...DDDDDG...",
        "..DDGGGYDD..",
        "..DGDDGDGD..",
        "..DGDGDDGD..",
        "..DGDDDDGD..",
        "..DGYDDDGD..",
        "..DDGGGGDD..",
        "...DDDDDD...",
        "............",
        "............",
    };

    private static final String[] LAMP = {
        "............",
        "....KKKK....",
        "...KYYYYK...",
        "..KYWWYYYK..",
        "..KYYYYYYK..",
        "..KYYYYYYK..",
        "..KYYYYYYK..",
        "...KYYYYK...",
        "...KSSSSK...",
        "....KssK....",
        "....KssK....",
        ".....KK.....",
    };

    private static final String[] WHEAT = {
        ".....K......",
        "...KKYKK....",
        "..KYKyKYK...",
        "..KYYyYYK...",
        "...KYyYK....",
        "..KYYyYYK...",
        "...KYyYK....",
        "....KyK.....",
        "....KyK.....",
        "....KyK.....",
        ".....K......",
        "............",
    };

    private static final String[] CARROT = {
        "...K.KK.K...",
        "..KGKGGKGK..",
        "...KGGGGK...",
        "..KOOOOOOK..",
        "..KOROOOOK..",
        "...KOOOOK...",
        "...KOOROK...",
        "....KOOK....",
        "....KOOK....",
        ".....KOK....",
        "......K.....",
        "............",
    };

    private static final String[] HOE = {
        "....KKKKKK..",
        "...KSSSSSSK.",
        "...KSSssSsK.",
        "....KBbKKK..",
        "....KBbK....",
        "....KBbK....",
        "....KBbK....",
        "....KBbK....",
        "....KBbK....",
        ".....KK.....",
        "............",
        "............",
    };

    private static final String[] FISH = {
        "....KKKK....",
        "...KuuuuK.K.",
        "..KuuuuuuKLK",
        ".KuuKuuuuLLK",
        "..KuuuuuuKLK",
        "...KWWWWK.K.",
        "....KKKK....",
        "............",
        "............",
        "............",
        "............",
        "............",
    };

    private static final String[] COW = {
        ".K........K.",
        "KgKKKKKKKKgK",
        "KWBBBBBBBBWK",
        "KWBKBBBBKBWK",
        "KBBBBBBBBBBK",
        "KBBPPPPPPBBK",
        "KBBPKPPKPBBK",
        ".KBPPPPPPBK.",
        "..KKKKKKKK..",
        "............",
        "............",
        "............",
    };

    private static final String[] PIG = {
        ".K........K.",
        "KNKKKKKKKKNK",
        "KNNNNNNNNNNK",
        "KNNKNNNNKNNK",
        "KNNNNNNNNNNK",
        "KNNNRRRRNNNK",
        "KNNNRKKRNNNK",
        "KNNNRRRRNNNK",
        ".KNNNNNNNNK.",
        "..KKKKKKKK..",
        "............",
        "............",
    };

    private static final String[] BEE = {
        "...KK..KK...",
        "..KWWKKWWK..",
        ".KWWWWWWWWK.",
        "..KWWWWWWK..",
        "..KYKYYKYK..",
        ".KYYKYYKYYK.",
        ".KYYKYYKYYK.",
        "..KYKYYKYK..",
        "...KYYYYKK..",
        "....KKKKKKK.",
        ".........K..",
        "............",
    };

    private static final String[] EGG = {
        ".....KK.....",
        "....KWWK....",
        "...KWWWWK...",
        "..KWWWWWWK..",
        "..KWWWWWgK..",
        ".KWWWWWWggK.",
        ".KWWWWWWggK.",
        "..KWWWWggK..",
        "...KggggK...",
        "....KKKK....",
        "............",
        "............",
    };

    private static final String[] FLOWER = {
        "...KK..KK...",
        "..KNNKKNNK..",
        ".KNNNNNNNNK.",
        ".KNNNYYNNNK.",
        ".KNNNYYNNNK.",
        ".KNNNNNNNNK.",
        "..KNNKKNNK..",
        "...KKGGKK...",
        "..KGKGGK....",
        "..KGGGGK....",
        "...KKKK.....",
        "............",
    };

    private static final String[] TREE = {
        "...KKKKKK...",
        "..KGGGGGGK..",
        ".KGGGhGGGGK.",
        "KGGGGGGGGGGK",
        "KGGhGGGGhGGK",
        ".KGGGGGGGGK.",
        "..KKKBBKKK..",
        "....KBBK....",
        "....KBBK....",
        "....KBBK....",
        ".....KK.....",
        "............",
    };

    private static final String[] BOMB = {
        ".........KK.",
        "........KOYK",
        "........KBOK",
        "....KKKKBKK.",
        "...KDDDBK...",
        "..KDDDDDDK..",
        "..KDWWDDDK..",
        ".KDDDDDDDDK.",
        "..KDDDDDDK..",
        "..KDDDDDDK..",
        "...KDDDDK...",
        "....KKKK....",
    };

    private static final String[] ARROW = {
        "........KKK.",
        ".......KSSSK",
        "........KBSK",
        ".......KBKSK",
        "......KBK.K.",
        ".....KBK....",
        "....KBK.....",
        "...KBK......",
        ".KKBK.......",
        "KWWK........",
        "KWWK........",
        ".KK.........",
    };

    private static final String[] BOAT = {
        ".K........K.",
        "KBKK....KKBK",
        "KBBbKKKKbBBK",
        "KBbbbbbbbbBK",
        "KBBBBBBBBBBK",
        ".KBBBBBBBBK.",
        "KuuuuuuuuuuK",
        ".KKKKKKKKKK.",
        "............",
        "............",
        "............",
        "............",
    };

    private static final String[] CAR = {
        "....KKKK....",
        "...KRRRRK...",
        ".KKRllllRKK.",
        "KRRRRRRRRRRK",
        "KRRRRRRRRRRK",
        ".KDDKKKKDDK.",
        ".KDDK..KDDK.",
        "..KK....KK..",
        "............",
        "............",
        "............",
        "............",
    };

    private static final String[] CROWN = {
        ".K...KK...K.",
        "KYK.KYYK.KYK",
        "KYYKKYYKKYYK",
        "KYYYYYYYYYYK",
        "KYYRYYCYYRYK",
        "KYYYYYYYYYYK",
        "KyyyyyyyyyyK",
        ".KKKKKKKKKK.",
        "............",
        "............",
        "............",
        "............",
    };

    private static final String[] DICE = {
        ".KKKKKKKKKK.",
        "KWWWWWWWWWWK",
        "KWKKWWWWKKWK",
        "KWKKWWWWKKWK",
        "KWWWWKKWWWWK",
        "KWWWWKKWWWWK",
        "KWKKWWWWKKWK",
        "KWKKWWWWKKWK",
        "KWWWWWWWWWWK",
        ".KKKKKKKKKK.",
        "............",
        "............",
    };

    private static final String[] HELMET = {
        "...KKKKKK...",
        "..KSSSSSSK..",
        ".KSSSSSSSSK.",
        "KSSsSSSSsSSK",
        "KSSDDDDDDSSK",
        "KSSDDDDDDSSK",
        "KSSSSSSSSSSK",
        "KSSSKKKKSSSK",
        ".KKK....KKK.",
        "............",
        "............",
        "............",
    };

    private static final String[] TRIDENT = {
        ".K...KK...K.",
        "KCK.KCCK.KCK",
        "KCK.KCCK.KCK",
        "KCCKKCCKKCCK",
        ".KCCCCCCCCK.",
        "..KKKCCKKK..",
        "....KCCK....",
        "....KBBK....",
        "....KBBK....",
        "....KBBK....",
        "....KBBK....",
        ".....KK.....",
    };

    public static final class Entry {
        public final String id, label, category;
        final String[] art;
        Entry(String id, String label, String category, String[] art) { this.id = id; this.label = label; this.category = category; this.art = art; }
    }

    private static final Map<String, Entry> BY_ID = new LinkedHashMap<>();
    static {
        BY_ID.put("pick", new Entry("pick", "Pickaxe", "Tools", PICK));
        BY_ID.put("axe", new Entry("axe", "Axe", "Tools", AXE));
        BY_ID.put("shovel", new Entry("shovel", "Shovel", "Tools", SHOVEL));
        BY_ID.put("sword", new Entry("sword", "Sword", "Tools", SWORD));
        BY_ID.put("bow", new Entry("bow", "Bow", "Tools", BOW));
        BY_ID.put("hammer", new Entry("hammer", "Hammer", "Tools", HAMMER));
        BY_ID.put("wrench", new Entry("wrench", "Wrench", "Tools", WRENCH));
        BY_ID.put("screwdriver", new Entry("screwdriver", "Screwdriver", "Tools", SCREWDRIVER));
        BY_ID.put("cutters", new Entry("cutters", "Wire cutters", "Tools", CUTTERS));
        BY_ID.put("mallet", new Entry("mallet", "Soft mallet", "Tools", MALLET));
        BY_ID.put("gear", new Entry("gear", "Gear", "Machines & energy", GEAR));
        BY_ID.put("bolt", new Entry("bolt", "Energy", "Machines & energy", BOLT));
        BY_ID.put("chip", new Entry("chip", "Circuit", "Machines & energy", CHIP));
        BY_ID.put("ingot", new Entry("ingot", "Ingot", "Machines & energy", INGOT));
        BY_ID.put("gem", new Entry("gem", "Gem", "Machines & energy", GEM));
        BY_ID.put("anvil", new Entry("anvil", "Anvil", "Machines & energy", ANVIL));
        BY_ID.put("furnace", new Entry("furnace", "Furnace", "Machines & energy", FURNACE));
        BY_ID.put("crafting", new Entry("crafting", "Crafting", "Machines & energy", CRAFTING));
        BY_ID.put("bucket", new Entry("bucket", "Bucket", "Machines & energy", BUCKET));
        BY_ID.put("lever", new Entry("lever", "Lever", "Machines & energy", LEVER));
        BY_ID.put("fire", new Entry("fire", "Fire", "Machines & energy", FIRE));
        BY_ID.put("water", new Entry("water", "Water", "Machines & energy", WATER));
        BY_ID.put("chest", new Entry("chest", "Inventory", "Items", CHEST));
        BY_ID.put("backpack", new Entry("backpack", "Backpack", "Items", BACKPACK));
        BY_ID.put("book", new Entry("book", "Book", "Items", BOOK));
        BY_ID.put("potion", new Entry("potion", "Potion", "Items", POTION));
        BY_ID.put("apple", new Entry("apple", "Food", "Items", APPLE));
        BY_ID.put("torch", new Entry("torch", "Torch", "Items", TORCH));
        BY_ID.put("pearl", new Entry("pearl", "Ender pearl", "Items", PEARL));
        BY_ID.put("armor", new Entry("armor", "Armor", "Items", ARMOR));
        BY_ID.put("shield", new Entry("shield", "Shield", "Items", SHIELD));
        BY_ID.put("heart", new Entry("heart", "Health", "Items", HEART));
        BY_ID.put("clock", new Entry("clock", "Clock", "Items", CLOCK));
        BY_ID.put("key", new Entry("key", "Key", "Items", KEY));
        BY_ID.put("lock", new Entry("lock", "Lock", "Items", LOCK));
        BY_ID.put("jump", new Entry("jump", "Jump", "Movement & actions", JUMP));
        BY_ID.put("sneak", new Entry("sneak", "Sneak", "Movement & actions", SNEAK));
        BY_ID.put("drop", new Entry("drop", "Drop", "Movement & actions", DROP));
        BY_ID.put("swap", new Entry("swap", "Swap hands", "Movement & actions", SWAP));
        BY_ID.put("feather", new Entry("feather", "Fly", "Movement & actions", FEATHER));
        BY_ID.put("boot", new Entry("boot", "Sprint", "Movement & actions", BOOT));
        BY_ID.put("camera", new Entry("camera", "Screenshot", "Movement & actions", CAMERA));
        BY_ID.put("grass", new Entry("grass", "Place block", "Movement & actions", GRASS));
        BY_ID.put("pick_down", new Entry("pick_down", "Mine + sneak", "Movement & actions", PICK_DOWN));
        BY_ID.put("up", new Entry("up", "Up", "Movement & actions", UP));
        BY_ID.put("down", new Entry("down", "Down", "Movement & actions", DOWN));
        BY_ID.put("left", new Entry("left", "Left", "Movement & actions", LEFT));
        BY_ID.put("right", new Entry("right", "Right", "Movement & actions", RIGHT));
        BY_ID.put("search", new Entry("search", "Search", "Mods, maps & NEI", SEARCH));
        BY_ID.put("map", new Entry("map", "Map", "Mods, maps & NEI", MAP));
        BY_ID.put("compass", new Entry("compass", "Compass", "Mods, maps & NEI", COMPASS));
        BY_ID.put("pin", new Entry("pin", "Waypoint", "Mods, maps & NEI", PIN));
        BY_ID.put("let_r", new Entry("let_r", "R (recipe)", "Mods, maps & NEI", LET_R));
        BY_ID.put("let_u", new Entry("let_u", "U (usage)", "Mods, maps & NEI", LET_U));
        BY_ID.put("quest", new Entry("quest", "Quest !", "Mods, maps & NEI", QUEST));
        BY_ID.put("eye", new Entry("eye", "Eye / GUI", "Mods, maps & NEI", EYE));
        BY_ID.put("target", new Entry("target", "Target", "Mods, maps & NEI", TARGET));
        BY_ID.put("home", new Entry("home", "Home", "Mods, maps & NEI", HOME));
        BY_ID.put("pause", new Entry("pause", "Pause", "Interface", PAUSE));
        BY_ID.put("menu", new Entry("menu", "Menu", "Interface", MENU));
        BY_ID.put("keyboard", new Entry("keyboard", "Keyboard", "Interface", KEYBOARD));
        BY_ID.put("chat", new Entry("chat", "Chat", "Interface", CHAT));
        BY_ID.put("tab", new Entry("tab", "Tab", "Interface", TAB));
        BY_ID.put("f3", new Entry("f3", "F3", "Interface", F3));
        BY_ID.put("chev", new Entry("chev", "Fast forward", "Interface", CHEV));
        BY_ID.put("plus", new Entry("plus", "Plus", "Interface", PLUS));
        BY_ID.put("minus", new Entry("minus", "Minus", "Interface", MINUS));
        BY_ID.put("check", new Entry("check", "Yes", "Interface", CHECK));
        BY_ID.put("cross", new Entry("cross", "No", "Interface", CROSS));
        BY_ID.put("star", new Entry("star", "Star", "Interface", STAR));
        BY_ID.put("skull", new Entry("skull", "Skull", "Interface", SKULL));
        BY_ID.put("hud", new Entry("hud", "HUD (F1)", "System & editing", HUD));
        BY_ID.put("gsm", new Entry("gsm", "Game mode", "System & editing", GSM));
        BY_ID.put("copy", new Entry("copy", "Copy", "System & editing", COPY));
        BY_ID.put("paste", new Entry("paste", "Paste", "System & editing", PASTE));
        BY_ID.put("cut", new Entry("cut", "Cut", "System & editing", CUT));
        BY_ID.put("print", new Entry("print", "Print", "System & editing", PRINT));
        BY_ID.put("undo", new Entry("undo", "Undo", "System & editing", UNDO));
        BY_ID.put("redo", new Entry("redo", "Redo", "System & editing", REDO));
        BY_ID.put("save", new Entry("save", "Save", "System & editing", SAVE));
        BY_ID.put("folder", new Entry("folder", "Folder", "System & editing", FOLDER));
        BY_ID.put("trash", new Entry("trash", "Delete", "System & editing", TRASH));
        BY_ID.put("document", new Entry("document", "File", "System & editing", DOCUMENT));
        BY_ID.put("select_all", new Entry("select_all", "Select all", "System & editing", SELECT_ALL));
        BY_ID.put("fullscreen", new Entry("fullscreen", "Fullscreen", "System & editing", FULLSCREEN));
        BY_ID.put("bug", new Entry("bug", "Debug", "System & editing", BUG));
        BY_ID.put("reload", new Entry("reload", "Reload", "System & editing", RELOAD));
        BY_ID.put("person", new Entry("person", "3rd person", "System & editing", PERSON));
        BY_ID.put("power", new Entry("power", "Power", "System & editing", POWER));
        BY_ID.put("terminal", new Entry("terminal", "Terminal", "System & editing", TERMINAL));
        BY_ID.put("slash", new Entry("slash", "Command /", "System & editing", SLASH));
        BY_ID.put("question", new Entry("question", "Help ?", "System & editing", QUESTION));
        BY_ID.put("mic", new Entry("mic", "Microphone", "Audio, view & time", MIC));
        BY_ID.put("speaker", new Entry("speaker", "Sound", "Audio, view & time", SPEAKER));
        BY_ID.put("mute", new Entry("mute", "Mute", "Audio, view & time", MUTE));
        BY_ID.put("zoom_in", new Entry("zoom_in", "Zoom in", "Audio, view & time", ZOOM_IN));
        BY_ID.put("zoom_out", new Entry("zoom_out", "Zoom out", "Audio, view & time", ZOOM_OUT));
        BY_ID.put("sun", new Entry("sun", "Day", "Audio, view & time", SUN));
        BY_ID.put("moon", new Entry("moon", "Night", "Audio, view & time", MOON));
        BY_ID.put("bell", new Entry("bell", "Alert", "Audio, view & time", BELL));
        BY_ID.put("wand", new Entry("wand", "Wand", "Modded & world", WAND));
        BY_ID.put("rocket", new Entry("rocket", "Rocket", "Modded & world", ROCKET));
        BY_ID.put("tank", new Entry("tank", "Tank", "Modded & world", TANK));
        BY_ID.put("battery", new Entry("battery", "Battery", "Modded & world", BATTERY));
        BY_ID.put("redstone", new Entry("redstone", "Redstone", "Modded & world", REDSTONE));
        BY_ID.put("rod", new Entry("rod", "Fishing rod", "Modded & world", ROD));
        BY_ID.put("minecart", new Entry("minecart", "Minecart", "Modded & world", MINECART));
        BY_ID.put("bed", new Entry("bed", "Bed", "Modded & world", BED));
        BY_ID.put("portal", new Entry("portal", "Portal", "Modded & world", PORTAL));
        BY_ID.put("globe", new Entry("globe", "Dimension", "Modded & world", GLOBE));
        BY_ID.put("sapling", new Entry("sapling", "Sapling", "Modded & world", SAPLING));
        BY_ID.put("tnt", new Entry("tnt", "TNT", "Modded & world", TNT));
        BY_ID.put("creeper", new Entry("creeper", "Creeper", "Modded & world", CREEPER));
        BY_ID.put("scroll", new Entry("scroll", "Scroll", "Modded & world", SCROLL));
        BY_ID.put("coin", new Entry("coin", "Coin", "Modded & world", COIN));
        BY_ID.put("trophy", new Entry("trophy", "Trophy", "Modded & world", TROPHY));
        BY_ID.put("flag", new Entry("flag", "Flag", "Modded & world", FLAG));
        BY_ID.put("drumstick", new Entry("drumstick", "Meat", "Modded & world", DRUMSTICK));
        BY_ID.put("key_a", new Entry("key_a", "A", "Letters & numbers", KEY_A));
        BY_ID.put("key_b", new Entry("key_b", "B", "Letters & numbers", KEY_B));
        BY_ID.put("key_c", new Entry("key_c", "C", "Letters & numbers", KEY_C));
        BY_ID.put("key_d", new Entry("key_d", "D", "Letters & numbers", KEY_D));
        BY_ID.put("key_e", new Entry("key_e", "E", "Letters & numbers", KEY_E));
        BY_ID.put("key_f", new Entry("key_f", "F", "Letters & numbers", KEY_F));
        BY_ID.put("key_g", new Entry("key_g", "G", "Letters & numbers", KEY_G));
        BY_ID.put("key_h", new Entry("key_h", "H", "Letters & numbers", KEY_H));
        BY_ID.put("key_i", new Entry("key_i", "I", "Letters & numbers", KEY_I));
        BY_ID.put("key_j", new Entry("key_j", "J", "Letters & numbers", KEY_J));
        BY_ID.put("key_k", new Entry("key_k", "K", "Letters & numbers", KEY_K));
        BY_ID.put("key_l", new Entry("key_l", "L", "Letters & numbers", KEY_L));
        BY_ID.put("key_m", new Entry("key_m", "M", "Letters & numbers", KEY_M));
        BY_ID.put("key_n", new Entry("key_n", "N", "Letters & numbers", KEY_N));
        BY_ID.put("key_o", new Entry("key_o", "O", "Letters & numbers", KEY_O));
        BY_ID.put("key_p", new Entry("key_p", "P", "Letters & numbers", KEY_P));
        BY_ID.put("key_q", new Entry("key_q", "Q", "Letters & numbers", KEY_Q));
        BY_ID.put("key_r", new Entry("key_r", "R", "Letters & numbers", KEY_R));
        BY_ID.put("key_s", new Entry("key_s", "S", "Letters & numbers", KEY_S));
        BY_ID.put("key_t", new Entry("key_t", "T", "Letters & numbers", KEY_T));
        BY_ID.put("key_u", new Entry("key_u", "U", "Letters & numbers", KEY_U));
        BY_ID.put("key_v", new Entry("key_v", "V", "Letters & numbers", KEY_V));
        BY_ID.put("key_w", new Entry("key_w", "W", "Letters & numbers", KEY_W));
        BY_ID.put("key_x", new Entry("key_x", "X", "Letters & numbers", KEY_X));
        BY_ID.put("key_y", new Entry("key_y", "Y", "Letters & numbers", KEY_Y));
        BY_ID.put("key_z", new Entry("key_z", "Z", "Letters & numbers", KEY_Z));
        BY_ID.put("key_0", new Entry("key_0", "0", "Letters & numbers", KEY_0));
        BY_ID.put("key_1", new Entry("key_1", "1", "Letters & numbers", KEY_1));
        BY_ID.put("key_2", new Entry("key_2", "2", "Letters & numbers", KEY_2));
        BY_ID.put("key_3", new Entry("key_3", "3", "Letters & numbers", KEY_3));
        BY_ID.put("key_4", new Entry("key_4", "4", "Letters & numbers", KEY_4));
        BY_ID.put("key_5", new Entry("key_5", "5", "Letters & numbers", KEY_5));
        BY_ID.put("key_6", new Entry("key_6", "6", "Letters & numbers", KEY_6));
        BY_ID.put("key_7", new Entry("key_7", "7", "Letters & numbers", KEY_7));
        BY_ID.put("key_8", new Entry("key_8", "8", "Letters & numbers", KEY_8));
        BY_ID.put("key_9", new Entry("key_9", "9", "Letters & numbers", KEY_9));
        BY_ID.put("mouse", new Entry("mouse", "Mouse", "Mouse & keys", MOUSE));
        BY_ID.put("mouse_l", new Entry("mouse_l", "Left click", "Mouse & keys", MOUSE_L));
        BY_ID.put("mouse_r", new Entry("mouse_r", "Right click", "Mouse & keys", MOUSE_R));
        BY_ID.put("mouse_m", new Entry("mouse_m", "Scroll / middle", "Mouse & keys", MOUSE_M));
        BY_ID.put("cursor", new Entry("cursor", "Cursor", "Mouse & keys", CURSOR));
        BY_ID.put("hand", new Entry("hand", "Hand", "Mouse & keys", HAND));
        BY_ID.put("shift", new Entry("shift", "Shift", "Mouse & keys", SHIFT));
        BY_ID.put("enter", new Entry("enter", "Enter", "Mouse & keys", ENTER));
        BY_ID.put("space", new Entry("space", "Space", "Mouse & keys", SPACE));
        BY_ID.put("backspace", new Entry("backspace", "Backspace", "Mouse & keys", BACKSPACE));
        BY_ID.put("esc", new Entry("esc", "Esc", "Mouse & keys", ESC));
        BY_ID.put("del", new Entry("del", "Del", "Mouse & keys", DEL));
        BY_ID.put("alt", new Entry("alt", "Alt", "Mouse & keys", ALT));
        BY_ID.put("ctrl", new Entry("ctrl", "Ctrl", "Mouse & keys", CTRL));
        BY_ID.put("f1", new Entry("f1", "F1", "Mouse & keys", F1));
        BY_ID.put("f2", new Entry("f2", "F2", "Mouse & keys", F2));
        BY_ID.put("f4", new Entry("f4", "F4", "Mouse & keys", F4));
        BY_ID.put("f5", new Entry("f5", "F5", "Mouse & keys", F5));
        BY_ID.put("f6", new Entry("f6", "F6", "Mouse & keys", F6));
        BY_ID.put("f7", new Entry("f7", "F7", "Mouse & keys", F7));
        BY_ID.put("f8", new Entry("f8", "F8", "Mouse & keys", F8));
        BY_ID.put("f9", new Entry("f9", "F9", "Mouse & keys", F9));
        BY_ID.put("f10", new Entry("f10", "F10", "Mouse & keys", F10));
        BY_ID.put("f11", new Entry("f11", "F11", "Mouse & keys", F11));
        BY_ID.put("f12", new Entry("f12", "F12", "Mouse & keys", F12));
        BY_ID.put("zombie", new Entry("zombie", "Zombie", "Zombie & survival", ZOMBIE));
        BY_ID.put("bone", new Entry("bone", "Bone", "Zombie & survival", BONE));
        BY_ID.put("pistol", new Entry("pistol", "Pistol", "Zombie & survival", PISTOL));
        BY_ID.put("bullet", new Entry("bullet", "Bullet", "Zombie & survival", BULLET));
        BY_ID.put("medkit", new Entry("medkit", "Medkit", "Zombie & survival", MEDKIT));
        BY_ID.put("syringe", new Entry("syringe", "Syringe", "Zombie & survival", SYRINGE));
        BY_ID.put("knife", new Entry("knife", "Knife", "Zombie & survival", KNIFE));
        BY_ID.put("bat", new Entry("bat", "Bat", "Zombie & survival", BAT));
        BY_ID.put("flashlight", new Entry("flashlight", "Flashlight", "Zombie & survival", FLASHLIGHT));
        BY_ID.put("grenade", new Entry("grenade", "Grenade", "Zombie & survival", GRENADE));
        BY_ID.put("warning", new Entry("warning", "Warning", "Zombie & survival", WARNING));
        BY_ID.put("biohazard", new Entry("biohazard", "Radiation", "Zombie & survival", BIOHAZARD));
        BY_ID.put("campfire", new Entry("campfire", "Campfire", "Zombie & survival", CAMPFIRE));
        BY_ID.put("tent", new Entry("tent", "Tent", "Zombie & survival", TENT));
        BY_ID.put("can", new Entry("can", "Canned food", "Zombie & survival", CAN));
        BY_ID.put("bottle", new Entry("bottle", "Water bottle", "Zombie & survival", BOTTLE));
        BY_ID.put("staff", new Entry("staff", "Staff", "Magic", STAFF));
        BY_ID.put("spellbook", new Entry("spellbook", "Spell book", "Magic", SPELLBOOK));
        BY_ID.put("crystal", new Entry("crystal", "Crystal", "Magic", CRYSTAL));
        BY_ID.put("orb", new Entry("orb", "Orb", "Magic", ORB));
        BY_ID.put("rune", new Entry("rune", "Rune", "Magic", RUNE));
        BY_ID.put("mana", new Entry("mana", "Mana", "Magic", MANA));
        BY_ID.put("wizhat", new Entry("wizhat", "Wizard hat", "Magic", WIZHAT));
        BY_ID.put("cauldron", new Entry("cauldron", "Cauldron", "Magic", CAULDRON));
        BY_ID.put("ring", new Entry("ring", "Ring", "Magic", RING));
        BY_ID.put("amulet", new Entry("amulet", "Amulet", "Magic", AMULET));
        BY_ID.put("pentagram", new Entry("pentagram", "Pentagram", "Magic", PENTAGRAM));
        BY_ID.put("hourglass", new Entry("hourglass", "Hourglass", "Magic", HOURGLASS));
        BY_ID.put("candle", new Entry("candle", "Candle", "Magic", CANDLE));
        BY_ID.put("lantern", new Entry("lantern", "Lantern", "Magic", LANTERN));
        BY_ID.put("wings", new Entry("wings", "Wings", "Magic", WINGS));
        BY_ID.put("mushroom", new Entry("mushroom", "Mushroom", "Magic", MUSHROOM));
        BY_ID.put("snowflake", new Entry("snowflake", "Ice", "Magic", SNOWFLAKE));
        BY_ID.put("atom", new Entry("atom", "Atom", "Tech & space", ATOM));
        BY_ID.put("satellite", new Entry("satellite", "Satellite", "Tech & space", SATELLITE));
        BY_ID.put("planet", new Entry("planet", "Planet", "Tech & space", PLANET));
        BY_ID.put("ufo", new Entry("ufo", "UFO", "Tech & space", UFO));
        BY_ID.put("magnet", new Entry("magnet", "Magnet", "Tech & space", MAGNET));
        BY_ID.put("solar", new Entry("solar", "Solar panel", "Tech & space", SOLAR));
        BY_ID.put("pipe", new Entry("pipe", "Pipe", "Tech & space", PIPE));
        BY_ID.put("drill", new Entry("drill", "Drill", "Tech & space", DRILL));
        BY_ID.put("jetpack", new Entry("jetpack", "Jetpack", "Tech & space", JETPACK));
        BY_ID.put("testtube", new Entry("testtube", "Test tube", "Tech & space", TESTTUBE));
        BY_ID.put("radar", new Entry("radar", "Radar", "Tech & space", RADAR));
        BY_ID.put("lamp", new Entry("lamp", "Light bulb", "Tech & space", LAMP));
        BY_ID.put("wheat", new Entry("wheat", "Wheat", "Farming & animals", WHEAT));
        BY_ID.put("carrot", new Entry("carrot", "Carrot", "Farming & animals", CARROT));
        BY_ID.put("hoe", new Entry("hoe", "Hoe", "Farming & animals", HOE));
        BY_ID.put("fish", new Entry("fish", "Fish", "Farming & animals", FISH));
        BY_ID.put("cow", new Entry("cow", "Cow", "Farming & animals", COW));
        BY_ID.put("pig", new Entry("pig", "Pig", "Farming & animals", PIG));
        BY_ID.put("bee", new Entry("bee", "Bee", "Farming & animals", BEE));
        BY_ID.put("egg", new Entry("egg", "Egg", "Farming & animals", EGG));
        BY_ID.put("flower", new Entry("flower", "Flower", "Farming & animals", FLOWER));
        BY_ID.put("tree", new Entry("tree", "Tree", "Farming & animals", TREE));
        BY_ID.put("bomb", new Entry("bomb", "Bomb", "Adventure", BOMB));
        BY_ID.put("arrow", new Entry("arrow", "Arrow", "Adventure", ARROW));
        BY_ID.put("boat", new Entry("boat", "Boat", "Adventure", BOAT));
        BY_ID.put("car", new Entry("car", "Car", "Adventure", CAR));
        BY_ID.put("crown", new Entry("crown", "Crown", "Adventure", CROWN));
        BY_ID.put("dice", new Entry("dice", "Dice", "Adventure", DICE));
        BY_ID.put("helmet", new Entry("helmet", "Helmet", "Adventure", HELMET));
        BY_ID.put("trident", new Entry("trident", "Trident", "Adventure", TRIDENT));
    }

    /** All icons in display order. */
    public static Collection<Entry> all() { return BY_ID.values(); }

    /** Pixel art for an icon id, or null when the id is unknown. */
    static String[] byId(String id) {
        Entry e = id == null ? null : BY_ID.get(id);
        return e == null ? null : e.art;
    }

    /** Human readable name of an icon id, or null when unknown. */
    public static String labelOf(String id) {
        Entry e = id == null ? null : BY_ID.get(id);
        return e == null ? null : e.label;
    }

    /** Icon for a set of keycodes, or null if the button should keep its text label. */
    static String[] forKeys(int[] k, boolean isDrawer) {
        if (isDrawer) return CHEV;
        if (k == null || k.length == 0) return null;
        int k0 = k[0];
        int k1 = k.length > 1 ? k[1] : 0;
        if (k0 == -3 && k1 == 340) {
            for (int i = 2; i < k.length; i++) if (k[i] > 0) return null;
            return PICK_DOWN;
        }
        for (int i = 1; i < k.length; i++) if (k[i] > 0 || k[i] < -1) return null;
        switch (k0) {
            case -3: return PICK;
            case -4: return GRASS;
            case -2: return EYE;
            case -1: return KEYBOARD;
            case -9: return MENU;
            case -7: return UP;
            case -8: return DOWN;
            case 32: return JUMP;
            case 67: return SEARCH;
            case 69: return CHEST;
            case 70: return SWAP;
            case 77: return MAP;
            case 81: return DROP;
            case 84: return CHAT;
            case 96: return COMPASS;
            case 256: return PAUSE;
            case 258: return TAB;
            case 292: return F3;
            case 340: return SNEAK;
            default: return null;
        }
    }
}
