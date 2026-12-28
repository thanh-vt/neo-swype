package com.swype.android.inputmethod;

/* JADX INFO: loaded from: classes.dex */
public class VirtualKeyCode {
    static int[] KEYCODE_TABLE = {-1, 0, -1, 8, -1, 9, -1, 13, -1, 16, 57, 17, 57, 18, -1, 19, -1, 20, -1, 27, -1, 32, -1, 33, -1, 34, -1, 35, -1, 36, 21, 37, 19, 38, 22, 39, 20, 40, -1, 44, -1, 45, -1, 46, -1, 47, -1, 91, -1, 93, -1, 112, -1, 113, -1, 114, -1, 115, -1, 116, -1, 117, -1, 118, -1, 119, -1, 120, -1, 121, -1, 122, -1, 123, -1, 145, -1, 146, -1, 193, -1, 194, -1, 195, -1, 196, -1, 197, -1, 198, -1, 199, -1, 200, -1, 201, -1, 202, -1, 203, -1, 204, -1, 205, -1, 206, -1, 207, -1, 208, -1, 209, -1, 210, -1, 211, -1, 212, -1, 213, -1, 214, -1, 215, -1, 216, -1, 217, -1, 218, -1, 224, -1, 225, -1, 226, -1, 227, -1, 228, -1, 229, -1, 230, -1, 232, -1, 233, -1, 234, -1, 235, -1, 236, -1, 237, -1, 238, -1, 239, -1, 240, -1, 241, -1, 242, -1, 243, -1, 244, -1, 245, -1, 246, -1, 247, -1, 248, -1, 249, -1, 250, -1, 251, -1, 252, -1, 253, -1, 254};

    static int getKeyEventCodeFromVKC(int vkc) {
        for (int i = 0; i < KEYCODE_TABLE.length; i += 2) {
            int table_entry_vkc = KEYCODE_TABLE[i + 1];
            if (vkc == table_entry_vkc) {
                return KEYCODE_TABLE[i];
            }
        }
        return -1;
    }

    static int getVkcFromKeyEventCode(int keyEventCode) {
        for (int i = 0; i < KEYCODE_TABLE.length; i += 2) {
            int table_entry_key = KEYCODE_TABLE[i];
            if (keyEventCode == table_entry_key) {
                return KEYCODE_TABLE[i + 1];
            }
        }
        return -1;
    }

    public static boolean isBackKey(int vkc) {
        return vkc == 8;
    }

    public static boolean isDeleteKey(int vkc) {
        return vkc == 46;
    }

    public static boolean isDeleteBackKey(int vkc) {
        return vkc == 47;
    }

    public static boolean isSpace(int vkc) {
        return vkc == 32;
    }

    public static boolean isTab(int vkc) {
        return vkc == 9;
    }

    public static boolean isReturn(int vkc) {
        return vkc == 13;
    }

    public static boolean isCtrlBackspace(int vkc) {
        return vkc == 244;
    }

    public static boolean isCtrlDelete(int vkc) {
        return vkc == 253;
    }

    public static boolean isPageUp(int vkc) {
        return vkc == 33;
    }

    public static boolean isPageDown(int vkc) {
        return vkc == 34;
    }

    public static boolean isHome(int vkc) {
        return vkc == 36;
    }

    public static boolean isEnd(int vkc) {
        return vkc == 35;
    }

    public static boolean isShift(int vkc) {
        return vkc == 16;
    }

    public static boolean isCapsLock(int vkc) {
        return vkc == 20;
    }

    public static boolean isMicrophone(int vkc) {
        return vkc == 198;
    }

    public static boolean isPrimarySecondaryLangSwitch(int vkc) {
        return vkc == 201;
    }

    public static boolean isToggleKeyboardDisplay(int vkc) {
        return vkc == 251;
    }

    public static boolean isHideKeyboard(int vkc) {
        return vkc == 204;
    }

    public static boolean isCycleLanguage(int vkc) {
        return vkc == 205;
    }

    public static boolean isLaunchMaps(int vkc) {
        return vkc == 203;
    }

    public static boolean isChangeInputMethod(int vkc) {
        return vkc == 202;
    }

    public static boolean isLaunchFacebook(int vkc) {
        return vkc == 227;
    }

    public static boolean isLaunchTwitter(int vkc) {
        return vkc == 228;
    }

    public static boolean isLaunchDragonGo(int vkc) {
        return vkc == 229;
    }

    public static boolean isLaunchAmazon(int vkc) {
        return vkc == 230;
    }

    public static boolean isMove(int vkc) {
        return vkc == 146;
    }
}
