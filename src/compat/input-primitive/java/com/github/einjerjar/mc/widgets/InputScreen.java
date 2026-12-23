package com.github.einjerjar.mc.widgets;

import net.minecraft.network.chat.Component;

abstract class InputScreen extends WidgetScreenBase {
    protected InputScreen(Component title) {
        super(title);
    }

    @Override
    public boolean charTyped(char value, int modifiers) {
        if (getFocused() instanceof net.minecraft.client.gui.components.AbstractWidget widget) return widget.charTyped(value, modifiers);
        return charTyped((int) value, modifiers);
    }

    @Override
    protected boolean nativeClick(double x, double y, int button) {
        for (var child : children()) {
            if (child instanceof net.minecraft.client.gui.components.AbstractWidget widget && widget.isMouseOver(x, y)) {
                setFocused(widget);
                return widget.mouseClicked(x, y, button);
            }
        }
        return false;
    }

    @Override
    protected boolean nativeKey(int key, int scan, int modifiers) {
        return getFocused() instanceof net.minecraft.client.gui.components.AbstractWidget widget && widget.keyPressed(key, scan, modifiers);
    }
}
