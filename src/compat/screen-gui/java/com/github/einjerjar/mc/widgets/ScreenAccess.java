package com.github.einjerjar.mc.widgets;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class ScreenAccess {
    private ScreenAccess() {}

    public static Screen currentScreen() {
        return Minecraft.getInstance().gui.screen();
    }

    public static void openScreen(Screen target) {
        Minecraft.getInstance().gui.setScreen(target);
    }
}
