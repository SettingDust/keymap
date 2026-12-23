package com.github.einjerjar.mc.keymap.keys;

import com.mojang.blaze3d.platform.InputConstants;

import java.util.Arrays;

public final class KeyCodes {
    private KeyCodes() {}

    public static InputConstants.Key key(int code, boolean mouse) {
        if (code < 0) return InputConstants.UNKNOWN;
        return (mouse ? InputConstants.Type.MOUSE : InputConstants.Type.KEYBOARD).getOrCreate(code);
    }

    // Layouts and saved combos use GLFW codes. SDL keyboard codes are USB scancodes.
    private static final int[] TO_SDL = new int[349];
    private static final int[] TO_GLFW = new int[512];
    private static final int SDL_ONLY = 1000;

    static {
        Arrays.fill(TO_GLFW, -1);
        map(32, 44); // Space
        map(39, 52); // Apostrophe
        map(44, 54, 45, 55, 56); // Comma through slash
        map(48, 39, 30, 31, 32, 33, 34, 35, 36, 37, 38); // 0–9
        map(59, 51); // Semicolon
        map(61, 46); // Equals
        for (int i = 0; i < 26; i++) map(65 + i, InputConstants.KEY_A + i);
        map(91, 47, 49, 48); // Brackets and backslash
        map(96, 53); // Grave accent
        // Japanese layout: Kana, Ro, Henkan, Muhenkan, Yen.
        map(112, 136);
        map(115, 135);
        map(121, 138);
        map(123, 139);
        map(125, 137);
        map(161, 100, 50); // Non-US keys
        map(256, 41, 40, 43, 42, 73, 76, 79, 80, 81, 82, 75, 78, 74, 77); // Navigation
        map(280, 57, 71, 83, 70, 72); // Locks, Print Screen, Pause
        for (int i = 0; i < 12; i++) {
            map(290 + i, InputConstants.KEY_F1 + i);
            map(302 + i, InputConstants.KEY_F13 + i);
        }
        map(320, 98, 89, 90, 91, 92, 93, 94, 95, 96, 97); // Numpad 0–9
        map(330, 99, 84, 85, 86, 87, 88, 103); // Numpad decimal and operators
        map(340, 225, 224, 226, 227, 229, 228, 230, 231, 101); // Modifiers and menu
    }

    private static void map(int glfw, int... scancodes) {
        for (int scancode : scancodes) {
            TO_SDL[glfw] = scancode;
            TO_GLFW[scancode] = glfw++;
        }
    }

    public static int fromStored(int code, boolean mouse) {
        if (code < 0) return code;
        if (mouse) return switch (code) {
            case 1 -> 3;
            case 2 -> 2;
            default -> code + 1;
        };
        if (code >= SDL_ONLY) return code - SDL_ONLY;
        return code < TO_SDL.length && TO_SDL[code] != 0 ? TO_SDL[code] : -1;
    }

    public static int toStored(int code, boolean mouse) {
        if (code <= 0) return -1;
        if (mouse) return switch (code) {
            case 3 -> 1;
            case 2 -> 2;
            default -> code - 1;
        };
        // Reserve a disjoint range for SDL keys with no GLFW equivalent.
        return code < TO_GLFW.length && TO_GLFW[code] != -1 ? TO_GLFW[code] : SDL_ONLY + code;
    }
}
