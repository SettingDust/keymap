package com.github.einjerjar.mc.widgets;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public abstract class WidgetScreen extends InputScreen {
    protected WidgetScreen(Component title) {
        super(title);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (!WidgetGraphics.AUTOMATIC_BACKGROUND) renderBackground(graphics, mouseX, mouseY, partialTick);
        render(new WidgetGraphics(graphics), mouseX, mouseY, partialTick);
        for (var child : children()) {
            if (child instanceof net.minecraft.client.gui.components.AbstractWidget widget) {
                widget.render(graphics, mouseX, mouseY, partialTick);
            }
        }
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (renderBg) super.renderBackground(graphics, mouseX, mouseY, partialTick);
    }
}
