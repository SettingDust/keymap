package com.github.einjerjar.mc.bootstrap;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(value = "keymap", dist = Dist.CLIENT)
public final class KeymapNeoForge {
    public KeymapNeoForge(IEventBus bus, ModContainer mod) throws ReflectiveOperationException {
        String name = VersionGate.prefix() + "keymapneoforge.NeoClient";
        Class.forName(name).getConstructor(IEventBus.class, ModContainer.class).newInstance(bus, mod);
    }
}
