package com.github.einjerjar.mc.keymap.client.gui;

import com.github.einjerjar.mc.keymap.Keymap;
import com.github.einjerjar.mc.widgets.PromptResources;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public final class KeyPromptCatalog {
    private static volatile Map<String, KeyPromptRegion> regions = Map.of();
    private static ResourceManager installed;

    private KeyPromptCatalog() {}

    public static KeyPromptRegion get(String keyName) {
        return regions.get(keyName);
    }

    public static void initialize() {
        ResourceManager manager = Minecraft.getInstance().getResourceManager();
        if (manager == installed) return;
        if (manager instanceof ReloadableResourceManager reloadable) {
            reloadable.registerReloadListener((ResourceManagerReloadListener) KeyPromptCatalog::reload);
            installed = manager;
        }
        reload(manager);
    }

    private static void reload(ResourceManager manager) {
        try (var reader = manager.getResourceOrThrow(PromptResources.INDEX).openAsReader();
             var stream = manager.getResourceOrThrow(PromptResources.TEXTURE).open();
             var image = NativeImage.read(stream)) {
            var json = JsonParser.parseReader(reader).getAsJsonObject();
            int width = integer(json.get("atlas_width"));
            int height = integer(json.get("atlas_height"));
            if (width <= 0 || height <= 0 || (long) image.getWidth() * height != (long) image.getHeight() * width) {
                throw new IOException("Input prompt dimensions do not match the texture");
            }
            var keys = json.getAsJsonObject("keys");
            Map<String, KeyPromptRegion> next = new HashMap<>();
            for (var entry : keys.entrySet()) {
                try {
                    var uv = entry.getValue().getAsJsonArray();
                    if (uv.size() != 4) continue;
                    var region = new KeyPromptRegion(integer(uv.get(0)), integer(uv.get(1)),
                            integer(uv.get(2)), integer(uv.get(3)), width, height);
                    if (region.valid()) next.put(entry.getKey(), region);
                } catch (RuntimeException ignored) {
                    // Keep other keys usable when a pack supplies one malformed region.
                }
            }
            regions = Map.copyOf(next);
            if (next.size() != keys.size()) Keymap.logger().warn("Ignored {} invalid input prompts", keys.size() - next.size());
        } catch (IOException | RuntimeException failure) {
            regions = Map.of();
            Keymap.logger().warn("Cannot load input prompts, using layout labels", failure);
        }
    }

    private static int integer(JsonElement value) {
        if (!value.getAsJsonPrimitive().isNumber()) throw new IllegalArgumentException("Expected numeric coordinate");
        return value.getAsBigDecimal().intValueExact();
    }
}
