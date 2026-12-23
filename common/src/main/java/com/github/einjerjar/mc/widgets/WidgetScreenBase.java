package com.github.einjerjar.mc.widgets;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

abstract class WidgetScreenBase extends Screen implements WidgetCallbacks {
    protected boolean renderBg = true;

    protected WidgetScreenBase(Component title) {
        super(title);
    }

    protected final void openScreen(Screen target) {
        ScreenAccess.openScreen(target);
    }

    protected boolean nativeClick(double x, double y, int button) { return false; }
    protected boolean nativeKey(int key, int scan, int modifiers) { return false; }

    public boolean keyReleased(int key, int scanCode, int modifiers) {
        return getFocused() instanceof EWidget focused && focused.keyReleased(key, scanCode, modifiers);
    }

    @Override
    public abstract boolean keyPressed(int key, int scanCode, int modifiers);

    @Override
    public abstract boolean charTyped(int codePoint, int modifiers);

    @Override
    public abstract boolean mouseClicked(double x, double y, int button);

    @Override
    public abstract boolean mouseReleased(double x, double y, int button);

    @Override
    public abstract boolean mouseDragged(double x, double y, int button, double dx, double dy);

    @Override
    public abstract boolean mouseScrolled(double x, double y, double dx, double dy);
}
