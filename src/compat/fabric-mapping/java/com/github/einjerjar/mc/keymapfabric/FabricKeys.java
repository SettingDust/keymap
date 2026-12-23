package com.github.einjerjar.mc.keymapfabric;

import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;

final class FabricKeys {
    static void register(KeyMapping key) {
        KeyMappingHelper.registerKeyMapping(key);
    }
}
