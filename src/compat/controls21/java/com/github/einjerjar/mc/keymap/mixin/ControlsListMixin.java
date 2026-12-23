package com.github.einjerjar.mc.keymap.mixin;

import com.github.einjerjar.mc.keymap.client.gui.screen.KeymapScreen;
import com.github.einjerjar.mc.keymap.client.gui.screen.LayoutSelectionScreen;
import com.github.einjerjar.mc.keymap.config.KeymapConfig;
import com.github.einjerjar.mc.widgets.ScreenAccess;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(ControlsScreen.class)
public abstract class ControlsListMixin {
    @ModifyArgs(
            method = "addOptions()V",
            slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=controls.keybinds")),
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/Button;builder("
                    + "Lnet/minecraft/network/chat/Component;Lnet/minecraft/client/gui/components/Button$OnPress;)"
                    + "Lnet/minecraft/client/gui/components/Button$Builder;", ordinal = 0),
            require = 1, allow = 1
    )
    private void keymap$replaceKeybindButton(Args args) {
        if (!KeymapConfig.instance().replaceKeybindScreen()) return;

        Screen parent = (Screen) (Object) this;
        args.set(0, Component.translatable("keymap.keyCat"));
        args.set(1, (Button.OnPress) button -> ScreenAccess.openScreen(KeymapConfig.instance().firstOpenDone()
                ? new KeymapScreen(parent) : new LayoutSelectionScreen(parent)));
    }
}
