package com.github.einjerjar.mc.keymap.keys;

import net.minecraft.client.KeyMapping;

final class MappingCategory {
    private MappingCategory() {}

    static String translationKey(KeyMapping mapping) {
        return mapping.getCategory().id().toLanguageKey("key.category");
    }
}
