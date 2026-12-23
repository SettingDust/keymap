package com.github.einjerjar.mc.keymap.keys;

import com.github.einjerjar.mc.keymap.mixin.KeyMappingAccessor;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

public final class KeyMappingCompat {
    private KeyMappingCompat() {}

    public static InputConstants.Key key(KeyMapping mapping) {
        return ((KeyMappingAccessor) mapping).keymap$getKey();
    }

    public static String category(KeyMapping mapping) {
        return MappingCategory.translationKey(mapping);
    }
}
