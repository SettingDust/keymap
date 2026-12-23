package com.github.einjerjar.mc.widgets;

import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

abstract class InputScreen extends WidgetScreenBase {
    protected InputScreen(Component title) {
        super(title);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (getFocused() instanceof net.minecraft.client.gui.components.AbstractWidget widget
                && widget.charTyped(event)) return true;
        return charTyped(event.codepoint(), 0);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (getFocused() instanceof net.minecraft.client.gui.components.AbstractWidget widget
                && widget.keyPressed(event)) return true;
        return keyPressed(event.key(), event.scancode(), event.modifiers());
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        if (getFocused() instanceof net.minecraft.client.gui.components.AbstractWidget widget
                && widget.keyReleased(event)) return true;
        return keyReleased(event.key(), event.scancode(), event.modifiers());
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (var child : children()) {
            if (child instanceof net.minecraft.client.gui.components.AbstractWidget widget && widget.isMouseOver(event.x(), event.y())) {
                setFocused(widget);
                return widget.mouseClicked(event, doubleClick);
            }
        }
        return mouseClicked(event.x(), event.y(), event.button());
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (getFocused() instanceof net.minecraft.client.gui.components.AbstractWidget widget
                && widget.mouseReleased(event)) return true;
        return mouseReleased(event.x(), event.y(), event.button());
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (getFocused() instanceof net.minecraft.client.gui.components.AbstractWidget widget
                && widget.mouseDragged(event, dx, dy)) return true;
        return mouseDragged(event.x(), event.y(), event.button(), dx, dy);
    }
}
