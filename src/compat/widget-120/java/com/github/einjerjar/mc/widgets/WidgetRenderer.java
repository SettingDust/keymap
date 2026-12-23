package com.github.einjerjar.mc.widgets;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

public interface WidgetRenderer extends WidgetCallbacks, Renderable, NarratableEntry {
    @Override
    default void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        render(new WidgetGraphics(graphics), mouseX, mouseY, partialTick);
    }

    @Override
    default boolean mouseScrolled(double x, double y, double amount) {
        return mouseScrolled(x, y, 0, amount);
    }

    default void playClick() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1f, 0.25f));
    }
}
