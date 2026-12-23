package com.github.einjerjar.mc.keymap.mixin;

import com.github.einjerjar.mc.keymap.hooks.ComboInput;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardEventMixin {
    @Unique
    private final ComboInput keymap$input = new ComboInput();

    @Inject(method = "keyPress(JILnet/minecraft/client/input/KeyEvent;)V", at = @At("HEAD"),
            cancellable = true, require = 1, allow = 1)
    private void keymap$onKeyPress(long window, int action, KeyEvent event, CallbackInfo ci) {
        if (window == 0 || window != Minecraft.getInstance().getWindow().handle()) return;
        if (keymap$input.handle(event.key(), action, event.hasAltDown(), event.hasShiftDown(), event.hasControlDown())) {
            ci.cancel();
        }
    }
}
