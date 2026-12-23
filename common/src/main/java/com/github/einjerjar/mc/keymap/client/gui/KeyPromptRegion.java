package com.github.einjerjar.mc.keymap.client.gui;

public record KeyPromptRegion(int u, int v, int width, int height, int atlasWidth, int atlasHeight) {
    public boolean valid() {
        return width > 0 && height > 0 && atlasWidth > 0 && atlasHeight > 0
                && u >= 0 && v >= 0 && u <= atlasWidth - width && v <= atlasHeight - height;
    }
}