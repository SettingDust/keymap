package com.github.einjerjar.mc.keymap.client.gui.screen;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.system.Platform;

final class KeyModifiers {
    static final int SHORTCUT = Platform.get() == Platform.MACOSX ? GLFW.GLFW_MOD_SUPER : GLFW.GLFW_MOD_CONTROL;
    static final int SHIFT = GLFW.GLFW_MOD_SHIFT;
    static final int ALT = GLFW.GLFW_MOD_ALT;

    private KeyModifiers() {}
}
