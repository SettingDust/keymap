package com.github.einjerjar.mc.widgets;

import net.minecraft.client.gui.components.events.GuiEventListener;

public interface WidgetCallbacks extends GuiEventListener {
    default boolean keyReleased(int key, int scanCode, int modifiers) {
        return false;
    }

    boolean keyPressed(int key, int scanCode, int modifiers);

    boolean charTyped(int codePoint, int modifiers);

    boolean mouseClicked(double x, double y, int button);

    boolean mouseReleased(double x, double y, int button);

    boolean mouseDragged(double x, double y, int button, double dx, double dy);

    boolean mouseScrolled(double x, double y, double dx, double dy);

    void render(WidgetGraphics graphics, int mouseX, int mouseY, float partialTick);
}
