package com.github.einjerjar.mc.keymapfabric;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;

final class FabricKeys {
    static void register(KeyMapping key) {
        KeyBindingHelper.registerKeyBinding(key);
    }
}
