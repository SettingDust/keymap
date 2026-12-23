package com.github.einjerjar.mc.widgets;

import com.github.einjerjar.mc.keymap.client.gui.KeyPromptRegion;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;

final class PromptBlit {
    static void draw(GuiGraphics graphics, KeyPromptRegion r, int x, int y, int width, int height) {
        graphics.blit(RenderType::guiTextured, PromptResources.TEXTURE, x, y, r.u(), r.v(),
                width, height, r.width(), r.height(), r.atlasWidth(), r.atlasHeight());
    }
}
