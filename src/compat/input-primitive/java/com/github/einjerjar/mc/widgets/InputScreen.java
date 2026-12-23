package com.github.einjerjar.mc.widgets;

import net.minecraft.network.chat.Component;

abstract class InputScreen extends WidgetScreenBase {
    protected InputScreen(Component title) {
        super(title);
    }

    @Override
    public boolean charTyped(char value, int modifiers) {
        return charTyped((int) value, modifiers);
    }
}
