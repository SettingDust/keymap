package com.github.einjerjar.mc.keymap;

import net.minecraft.client.KeyMapping;

final class OpenKey {
    static KeyMapping create(String name, int key) {
        return new KeyMapping(name, key, "keymap.keyCat");
    }
}
