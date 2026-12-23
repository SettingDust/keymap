package com.github.einjerjar.mc.widgets;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public abstract class WidgetScreen extends InputScreen {
    protected WidgetScreen(Component title) {
        super(title);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        render(new WidgetGraphics(graphics), graphics.mouseX(), graphics.mouseY(), graphics.partialTicks());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        if (renderBg) super.extractBackground(graphics);
    }
}
