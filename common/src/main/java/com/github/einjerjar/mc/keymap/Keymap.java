package com.github.einjerjar.mc.keymap;

import com.github.einjerjar.mc.keymap.client.gui.screen.KeymapScreen;
import com.github.einjerjar.mc.keymap.config.KeymapConfig;
import com.github.einjerjar.mc.keymap.keys.layout.KeyLayout;
import com.github.einjerjar.mc.keymap.keys.sources.category.CategorySources;
import com.github.einjerjar.mc.keymap.keys.sources.keymap.KeymapSources;
import com.mojang.blaze3d.platform.InputConstants;
import lombok.Getter;
import lombok.experimental.Accessors;
import net.minecraft.client.KeyMapping;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.github.einjerjar.mc.keymap.cross.Services;
import com.github.einjerjar.mc.widgets.ScreenAccess;
import java.nio.file.Path;

@Accessors(fluent = true, chain = true)
public class Keymap {
    public static final String MOD_ID = "keymap";

    @Getter
    protected static final String MOD_NAME = "keymap";

    @Getter
    protected static final Logger logger = LogManager.getLogger();

    @Getter
    protected static KeyMapping kmOpenMapper;

    private Keymap() {}

    /**
     * General mod setup
     */
    public static KeyMapping init(Path configDir) {
        Services.initialize(configDir);
        KeymapConfig.load();
        kmOpenMapper = OpenKey.create("keymap.keyOpenKeymap", InputConstants.KEY_GRAVE);

        for (KeyLayout keyLayout : KeyLayout.layouts().values()) {
            logger.debug(
                    "Layout for {} @ {}",
                    keyLayout.meta().code(),
                    keyLayout.meta().name());
        }

        KeymapSources.collect();
        CategorySources.collect();

        return kmOpenMapper;
    }

    public static void endTick() {
        while (kmOpenMapper.consumeClick()) {
            ScreenAccess.openScreen(new KeymapScreen(null));
        }

    }
}
