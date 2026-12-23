package com.github.einjerjar.mc.keymap;

import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

final class OpenKey {
    static KeyMapping create(String name, int key) {
        var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("keymap", "main"));
        return new KeyMapping(name, key, category);
    }
}
