package com.github.einjerjar.mc.keymap.client.gui.widgets;

import com.github.einjerjar.mc.keymap.config.KeymapConfig;
import com.github.einjerjar.mc.keymap.keys.KeyCodes;
import com.github.einjerjar.mc.keymap.client.gui.KeyPromptCatalog;
import com.github.einjerjar.mc.keymap.client.gui.KeyPromptRegion;
import com.github.einjerjar.mc.keymap.keys.extrakeybind.KeymapRegistry;
import com.github.einjerjar.mc.keymap.keys.layout.KeyData;
import com.github.einjerjar.mc.keymap.keys.sources.KeymappingNotifier;
import com.github.einjerjar.mc.keymap.keys.wrappers.keys.KeyHolder;
import com.github.einjerjar.mc.keymap.utils.Utils;
import com.github.einjerjar.mc.widgets.EWidget;
import com.github.einjerjar.mc.widgets.WidgetGraphics;
import com.github.einjerjar.mc.widgets.utils.ColorGroups;
import com.github.einjerjar.mc.widgets.utils.ColorSet;
import com.github.einjerjar.mc.widgets.utils.Styles;
import com.mojang.blaze3d.platform.InputConstants;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

@Accessors(fluent = true, chain = true)
public class KeyWidget extends EWidget implements KeymappingNotifier.KeybindingRegistrySubscriber {
    // Button numbering starts at zero on GLFW and one on SDL.
    private static final int FIRST_EXTRA_BUTTON = InputConstants.MOUSE_BUTTON_LEFT + 3;
    private static final int LAST_EXTRA_BUTTON = InputConstants.MOUSE_BUTTON_LEFT + 7;

    @Getter
    protected KeyData key;

    @Getter
    protected InputConstants.Key mcKey;
    private String promptName;

    @Setter
    protected SimpleWidgetAction<KeyWidget> onClick;

    @Setter
    protected SpecialKeyWidgetAction onSpecialClick;

    @Getter
    @Setter
    protected boolean selected = false;

    protected Component text;
    protected boolean hasComplex = false;

    public KeyWidget(KeyData key, int x, int y, int w, int h) {
        super(x, y, w, h);
        _init(key);
    }

    protected void _init(KeyData key) {
        this.key = key;
        this.text = Component.literal(key.name());
        this.mcKey = isNormal() ? getMCKey(key) : InputConstants.UNKNOWN;
        promptName = isNormal() ? mcKey.getName() : null;
        // Printable keycaps use US legends. Never replace a different layout legend.
        int stored = KeyCodes.toStored(key.code(), key.mouse());
        if (!key.mouse() && stored > 32 && stored <= 96
                && !String.valueOf((char) stored).equalsIgnoreCase(key.name())) {
            promptName = null;
        }
        KeyPromptRegion region = promptName == null ? null : KeyPromptCatalog.get(promptName);
        if (region != null) {
            rect.w(region.width());
            rect.h(region.height());
        }
        this.tooltips = new ArrayList<>();
        this.tooltips.add(mcKey.getDisplayName());
        if (key.code() == -2) {
            this.allowRightClick = true;
            for (int i = FIRST_EXTRA_BUTTON; i <= LAST_EXTRA_BUTTON; i++) {
                KeymappingNotifier.subscribe(KeymappingNotifier.index(i, true), this);
            }
        } else {
            KeymappingNotifier.subscribe(notificationIndex(), this);
        }
        updateTooltips();
    }

    public void destroy() {
        if (key.code() == -2) {
            for (int i = FIRST_EXTRA_BUTTON; i <= LAST_EXTRA_BUTTON; i++) {
                KeymappingNotifier.unsubscribe(KeymappingNotifier.index(i, true), this);
            }
        } else {
            KeymappingNotifier.unsubscribe(notificationIndex(), this);
        }
    }

    private int notificationIndex() {
        return KeymappingNotifier.index(key.code(), key.mouse());
    }

    public boolean isNormal() {
        return key.code() != -2;
    }

    public boolean updateTooltipForOtherMouseKeys() {
        tooltips.add(Component.literal(text.getString()).withStyle(Styles.header()));
        List<Component> boundKeys = new ArrayList<>();
        var bindings = KeymappingNotifier.keys();
        for (int i = FIRST_EXTRA_BUTTON; i <= LAST_EXTRA_BUTTON; i++) {
            for (KeyHolder k : bindings.get(KeymappingNotifier.index(i, true))) {
                boundKeys.add(Component.literal(String.format("[%s] %s", i, k.getTranslatedName().getString())));
            }
        }
        int size = boundKeys.size();

        this.color(ColorGroups.WHITE);
        if (size > 0) {
            this.color(ColorGroups.GREEN);
            tooltips.add(Component.literal(Utils.SEPARATOR).withStyle(Styles.muted()));
            tooltips.addAll(boundKeys);
        }
        if (selected) this.color(ColorGroups.YELLOW);
        return true;
    }

    public boolean updateSpecialTooltip() {
        // redundant check, but unlike isSpecial, actually tracks whatever makes it different
        if (key.code() == -2) {
            return updateTooltipForOtherMouseKeys();
        }
        return false;
    }

    protected void updateDebugTooltips() {
        if (KeymapConfig.instance().debug()) {
            tooltips.add(Component.literal(Utils.SEPARATOR).withStyle(Styles.muted()));
            tooltips.add(
                    Component.literal(String.format("Code: %d", key.code())).withStyle(Styles.yellow()));
            tooltips.add(
                    Component.literal(String.format("Mouse?: %b", key.mouse())).withStyle(Styles.yellow()));
            tooltips.add(
                    Component.literal(String.format("Name: %s", key.name())).withStyle(Styles.yellow()));
        }
    }

    // TODO: Intellij/Sonarlint complaining about cognitive complexity
    public void updateNormalTooltip() {
        tooltips.add(Component.literal(String.format("(%s) ", text.getString()))
                .withStyle(Styles.yellow())
                .append(Component.literal(mcKey.getDisplayName().getString()).withStyle(Styles.headerBold())));

        hasComplex = KeymapRegistry.containsKey(key.code(), key.mouse());
        var holders = KeymappingNotifier.keys().get(notificationIndex());
        color(switch (holders.size()) {
            case 0 -> ColorGroups.WHITE;
            case 1 -> ColorGroups.GREEN;
            default -> ColorGroups.RED;
        });
        if (!holders.isEmpty()) {
            tooltips.add(Component.literal(Utils.SEPARATOR).withStyle(Styles.muted()));
            for (KeyHolder holder : holders) {
                tooltips.add(holder.getTranslatedName());
            }
        }

        if (hasComplex) {
            List<KeyMapping> m = KeymapRegistry.getMappings(key.code(), key.mouse());
            if (m.isEmpty() && tooltips.size() == 1)
                tooltips.add(Component.literal(Utils.SEPARATOR).withStyle(Styles.muted()));
            for (KeyMapping km : m) {
                tooltips.add(Component.translatable(km.getName()));
            }
        }
        if (selected) color(ColorGroups.YELLOW);
    }

    @Override
    public void updateTooltips() {
        tooltips.clear();
        if (!updateSpecialTooltip()) {
            updateNormalTooltip();
        }
        updateDebugTooltips();
    }

    protected InputConstants.Key getMCKey(KeyData key) {
        return KeyCodes.key(key.code(), key.mouse());
    }

    @Override
    public boolean onMouseReleased(boolean inside, double mouseX, double mouseY, int button) {
        if (isNormal()) {
            if (onClick != null) {
                onClick.run(this);
                return true;
            }
        } else {
            if (onSpecialClick != null) {
                onSpecialClick.run(this, button);
                return true;
            }
        }
        return false;
    }

    @Override
    protected void renderWidget(@NotNull WidgetGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        ColorSet colors = colorVariant();
        KeyPromptRegion prompt = promptName == null ? null : KeyPromptCatalog.get(promptName);
        int w = right() - left();
        int h = bottom() - top();
        if (w <= 0 || h <= 0) return;
        if (prompt == null) {
            drawBg(guiGraphics, colors.bg());
            guiGraphics.drawCenteredString(font, text, midX(), midY() - font.lineHeight / 2 + 1, colors.text());
            drawOutline(guiGraphics, colors.border());
        } else {
            guiGraphics.drawPrompt(prompt, left(), top(), w, h);
            if (color != ColorGroups.WHITE || hovered || active || !enabled()) {
                int mark = enabled() ? 0xff000000 | colors.border() : 0xff555555;
                int half = Math.min(6, w / 2);
                guiGraphics.fill(midX() - half, bottom() - 1, midX() + half, bottom(), mark);
            }
        }
        if (hasComplex) {
            guiGraphics.fill(right() - 6, bottom() - 6, right() - 1, bottom() - 1, 0xFF_ffff00);
        }
    }

    @Override
    public void keybindingRegistryUpdated(boolean selected) {
        this.selected = selected;
        updateTooltips();
    }

    public interface SpecialKeyWidgetAction {
        void run(KeyWidget source, int button);
    }
}
