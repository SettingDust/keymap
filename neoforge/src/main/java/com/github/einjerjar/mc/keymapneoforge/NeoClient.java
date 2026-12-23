package com.github.einjerjar.mc.keymapneoforge;

import com.github.einjerjar.mc.keymap.Keymap;
import com.github.einjerjar.mc.keymap.client.gui.screen.ConfigScreen;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

public final class NeoClient {
    public NeoClient(IEventBus bus, ModContainer container) {
        bus.addListener((RegisterKeyMappingsEvent event) ->
                event.register(Keymap.init(FMLPaths.CONFIGDIR.get())));
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (mod, parent) -> new ConfigScreen(parent));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> Keymap.endTick());
    }
}
