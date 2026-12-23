package com.github.einjerjar.mc.keymap.keys;

import com.mojang.blaze3d.platform.InputConstants;

public final class KeyCodes {
    private KeyCodes() {}

    public static InputConstants.Key key(int code, boolean mouse) {
        if (code < 0) return InputConstants.UNKNOWN;
        return (mouse ? InputConstants.Type.MOUSE : InputConstants.Type.KEYSYM).getOrCreate(code);
    }

    public static int fromStored(int code, boolean mouse) {
        return code;
    }

    public static int toStored(int code, boolean mouse) {
        return code;
    }
}
