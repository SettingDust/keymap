package com.github.einjerjar.mc.widgets;

import com.github.einjerjar.mc.keymap.client.gui.KeyPromptRegion;
import net.minecraft.client.gui.GuiGraphics;

final class PromptBlit {
    static void draw(GuiGraphics graphics, KeyPromptRegion r, int x, int y, int width, int height) {
        graphics.blit(PromptResources.TEXTURE, x, y, width, height,
                (float) r.u(), (float) r.v(), r.width(), r.height(), r.atlasWidth(), r.atlasHeight());
    }
}
