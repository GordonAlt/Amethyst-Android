package net.kdt.pojavlaunch.customcontrols.theme;

/** 12x12 pixel-art icons for the Minecraft control theme. '.' = transparent. Generated; edit freely. */
final class McIcons {
    private McIcons() {}
    static final int N = 12;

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
            default: return 0xFFFF00FF;
        }
    }

    static final String[] PICK = {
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

    static final String[] PICK_DOWN = {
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

    static final String[] GRASS = {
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

    static final String[] CHEST = {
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

    static final String[] JUMP = {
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

    static final String[] DROP = {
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

    static final String[] SEARCH = {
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

    static final String[] SWAP = {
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

    static final String[] TAB = {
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

    static final String[] UP = {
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

    static final String[] DOWN = {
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

    static final String[] PAUSE = {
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

    static final String[] F3 = {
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

    static final String[] MAP = {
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

    static final String[] COMPASS = {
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

    static final String[] CHEV = {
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

    static final String[] EYE = {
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

    static final String[] KEYBOARD = {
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

    static final String[] MENU = {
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

    static final String[] CHAT = {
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

    static final String[] SNEAK = {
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
            case 340: return SNEAK;
            case 258: return TAB;
            case 292: return F3;
            default: return null;
        }
    }
}
