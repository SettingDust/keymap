package com.github.einjerjar.mc.keymap.hooks;

import com.github.einjerjar.mc.keymap.keys.extrakeybind.KeyComboData;
import com.github.einjerjar.mc.keymap.keys.extrakeybind.KeymapRegistry;
import com.github.einjerjar.mc.keymap.mixin.KeyMappingAccessor;
import com.github.einjerjar.mc.widgets.ScreenAccess;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

import java.util.HashMap;
import java.util.Map;

public final class ComboInput {
    // Releases must reach the original mapping even if a modifier was released first.
    private final Map<Integer, KeyMapping> pressed = new HashMap<>();

    public boolean handle(int key, int action, boolean alt, boolean shift, boolean control) {
        if (action == InputConstants.RELEASE) {
            KeyMapping mapping = pressed.remove(key);
            if (mapping == null) return false;
            mapping.setDown(false);
            return ScreenAccess.currentScreen() == null;
        }
        if (ScreenAccess.currentScreen() != null) return false;

        // GLFW and SDL use different repeat codes. Only a fresh press starts a combo.
        KeyMapping mapping;
        if (action == InputConstants.PRESS) {
            KeyMapping previous = pressed.remove(key);
            if (previous != null) previous.setDown(false);
            if (!alt && !shift && !control) return false;
            KeyComboData combo = new KeyComboData(key, alt, shift, control);
            if (combo.onlyKey()) return false;
            mapping = KeymapRegistry.bindMap().inverse().get(combo);
            if (mapping == null) return false;
            pressed.put(key, mapping);
        } else {
            mapping = pressed.get(key);
            if (mapping == null) return false;
        }

        mapping.setDown(true);
        KeyMappingAccessor accessor = (KeyMappingAccessor) mapping;
        accessor.keymap$setClickCount(accessor.keymap$getClickCount() + 1);
        return true;
    }
}
