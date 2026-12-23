package com.github.einjerjar.mc.keymap.client.gui.screen;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.InputQuirks;

final class KeyModifiers {
    static final int SHORTCUT = InputQuirks.EDIT_SHORTCUT_KEY_MODIFIER;
    static final int SHIFT = InputConstants.MOD_SHIFT;
    static final int ALT = InputConstants.MOD_ALT;

    private KeyModifiers() {}
}
