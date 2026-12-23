package com.github.einjerjar.mc.widgets;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import com.github.einjerjar.mc.keymap.client.gui.KeyPromptRegion;

import java.util.List;

public record WidgetGraphics(GuiGraphics graphics) {
    static final boolean AUTOMATIC_BACKGROUND = false;

    public void fill(int left, int top, int right, int bottom, int color) {
        graphics.fill(left, top, right, bottom, color);
    }

    public void hLine(int left, int right, int y, int color) {
        graphics.hLine(left, right, y, color);
    }

    public void vLine(int x, int top, int bottom, int color) {
        graphics.vLine(x, top, bottom, color);
    }

    public void drawString(Font font, String text, int x, int y, int color) {
        graphics.drawString(font, text, x, y, color);
    }

    public void drawCenteredString(Font font, String text, int x, int y, int color) {
        graphics.drawCenteredString(font, text, x, y, color);
    }

    public void drawString(Font font, Component text, int x, int y, int color) {
        graphics.drawString(font, text, x, y, color);
    }

    public void drawCenteredString(Font font, Component text, int x, int y, int color) {
        graphics.drawCenteredString(font, text, x, y, color);
    }

    public void drawPrompt(KeyPromptRegion region, int x, int y, int width, int height) {
        PromptBlit.draw(graphics, region, x, y, width, height);
    }

    public void renderTooltip(Font font, List<Component> lines, int x, int y) {
        graphics.renderComponentTooltip(font, lines, x, y);
    }
}
