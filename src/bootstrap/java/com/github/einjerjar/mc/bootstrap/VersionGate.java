package com.github.einjerjar.mc.bootstrap;

import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class VersionGate implements IMixinConfigPlugin {
    private static String version() {
        try {
            Class<?> fml = Class.forName("net.neoforged.fml.loading.FMLLoader");
            Object info;
            try {
                info = fml.getMethod("versionInfo").invoke(null);
            } catch (NoSuchMethodException changedApi) {
                Object loader = fml.getMethod("getCurrent").invoke(null);
                info = fml.getMethod("getVersionInfo").invoke(loader);
            }
            return (String) info.getClass().getMethod("mcVersion").invoke(info);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot determine NeoForge Minecraft version", error);
        }
    }

    static String prefix() {
        String game = version();
        String id = "mc" + game.replace('.', '_');
        if (VersionGate.class.getResource("/keymap.neoforge." + id + ".json") == null) {
            throw new IllegalStateException("Keymap has no NeoForge implementation for Minecraft " + game);
        }
        return "com.github.einjerjar.mc." + id + ".";
    }

    @Override public boolean shouldApplyMixin(String target, String mixin) {
        return mixin.startsWith(prefix());
    }
    @Override public void onLoad(String pkg) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> targets, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String name, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String name, ClassNode node, String mixin, IMixinInfo info) {}
}
