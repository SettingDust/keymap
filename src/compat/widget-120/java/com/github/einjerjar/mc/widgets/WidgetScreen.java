package com.github.einjerjar.mc.widgets;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public abstract class WidgetScreen extends InputScreen {
    protected WidgetScreen(Component title) {
        super(title);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (renderBg) renderBackground(graphics);
        render(new WidgetGraphics(graphics), mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double amount) {
        return mouseScrolled(x, y, 0, amount);
    }
}
