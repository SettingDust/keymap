package com.github.einjerjar.mc.keymap.mixin;

import com.github.einjerjar.mc.keymap.hooks.ComboInput;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
    @Unique
    private final ComboInput keymap$input = new ComboInput();

    @Inject(method = "keyPress(JIIII)V", at = @At("HEAD"),
            cancellable = true, require = 1, allow = 1)
    private void keymap$onKeyPress(long window, int key, int scanCode, int action, int modifiers, CallbackInfo ci) {
        if (window == 0 || window != Minecraft.getInstance().getWindow().getWindow()) return;
        if (keymap$input.handle(key, action, Screen.hasAltDown(), Screen.hasShiftDown(), Screen.hasControlDown())) {
            ci.cancel();
        }
    }
}
