package com.github.einjerjar.mc.widgets;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationTrigger;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

public interface WidgetRenderer extends WidgetCallbacks, Renderable, NarratableEntry {
    @Override
    default void extractRenderState(GuiGraphicsExtractor graphics) {
        render(new WidgetGraphics(graphics), graphics.mouseX(), graphics.mouseY(), graphics.partialTicks());
    }

    NarrationPriority narrationPriority();

    @Override
    default NarrationPriority narrationPriority(NarrationTrigger trigger) {
        return narrationPriority();
    }

    default void playClick() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1f, 0.25f));
    }
}
