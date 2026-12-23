package com.github.einjerjar.mc.keymapfabric;

import com.github.einjerjar.mc.keymap.Keymap;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;

public final class KeymapFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FabricKeys.register(Keymap.init(FabricLoader.getInstance().getConfigDir()));
        ClientTickEvents.END_CLIENT_TICK.register(client -> Keymap.endTick());
    }
}
