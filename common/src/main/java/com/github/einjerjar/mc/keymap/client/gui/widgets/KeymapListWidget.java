package com.github.einjerjar.mc.keymap.client.gui.widgets;

import com.github.einjerjar.mc.keymap.Keymap;
import com.github.einjerjar.mc.keymap.config.KeymapConfig;
import com.github.einjerjar.mc.keymap.keys.KeyType;
import com.github.einjerjar.mc.keymap.keys.extrakeybind.KeyComboData;
import com.github.einjerjar.mc.keymap.keys.extrakeybind.KeymapRegistry;
import com.github.einjerjar.mc.keymap.keys.sources.KeymappingNotifier;
import com.github.einjerjar.mc.keymap.keys.wrappers.keys.KeyHolder;
import com.github.einjerjar.mc.keymap.keys.wrappers.keys.VanillaKeymap;
import com.github.einjerjar.mc.keymap.utils.Utils;
import com.github.einjerjar.mc.widgets.EList;
import com.github.einjerjar.mc.widgets.WidgetGraphics;
import com.github.einjerjar.mc.widgets.utils.Rect;
import com.github.einjerjar.mc.widgets.utils.Styles;
import com.mojang.blaze3d.platform.InputConstants;
import lombok.Getter;
import lombok.experimental.Accessors;
import net.minecraft.client.KeyMapping;
import com.github.einjerjar.mc.keymap.client.gui.KeyPromptCatalog;
import com.github.einjerjar.mc.keymap.client.gui.KeyPromptRegion;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

@Accessors(fluent = true)
public class KeymapListWidget extends EList<KeymapListWidget.KeymapListEntry> {

    protected final List<KeymapListEntry> filteredItemList = new ArrayList<>();

    @Getter
    protected String filterString = "";
    private String category;

    public KeymapListWidget(int itemHeight, int x, int y, int w, int h) {
        super(Math.max(18, itemHeight), x, y, w, h);
        updateFilteredList();
    }

    @Override
    protected List<KeymapListEntry> filteredItems() {
        return filteredItemList;
    }

    public KeymapListWidget filter(String s, String category) {
        this.category = category;
        this.filterString = s.trim().toLowerCase();
        updateFilteredList();
        return this;
    }

    @Override
    public void updateFilteredList() {
        filteredItemList.clear();
        List<String> segments = Arrays.stream(filterString.split(" "))
                .filter(s -> !s.isBlank()).toList();
        for (KeymapListEntry item : items) {
            if (category != null && !category.equals(item.map.getCategory())) continue;
            if (segments.isEmpty() || segments.stream().allMatch(item.map.getSearchString()::contains)) {
                filteredItemList.add(item);
            }
        }
        setScrollPos(0);
    }

    @Override
    protected void setSelected(KeymapListEntry i, boolean selected) {
        if (i != null) {
            i.selected(selected);
            KeymappingNotifier.notifySubscriber(KeymappingNotifier.index(i.map.getSingleCode(), i.map.isMouse()), selected);
        }
    }

    @Override
    public void setItemSelected(KeymapListEntry t) {
        setLastItemSelected(itemSelected);
        setSelected(itemSelected, false);
        itemSelected = t;
        setSelected(itemSelected, true);
    }

    @Override
    public void setLastItemSelected(KeymapListEntry t) {
        setSelected(lastItemSelected, false);
        lastItemSelected = t;
        setSelected(lastItemSelected, true);
    }

    public void resetKey() {
        KeymapListEntry ix = itemSelected != null ? itemSelected : lastItemSelected;
        if (ix == null) return;
        if (!(ix.map instanceof VanillaKeymap vk)) return;
        setKey(new KeyComboData(vk.map().getDefaultKey()));
    }

    public void resetAllKeys() {
        KeymapRegistry.resetAll();
        for (KeymapListEntry item : items) {
            item.resetKey();
        }
        KeyMapping.resetMapping();
        KeymappingNotifier.loadKeys();
        KeymappingNotifier.notifyAllSubscriber();
        updateAllEntryTooltips();
        // twice to flush both current and last selected
        setItemSelected(null);
        setItemSelected(null);
    }

    public boolean setKeyForItem(KeyComboData kd) {
        return setKeyForItem(kd, false);
    }

    public boolean setKeyForItem(KeyComboData kd, boolean removeKeybindReg) {
        KeymapListEntry item = itemSelected != null ? itemSelected : lastItemSelected;
        if (item == null) return false;
        if (!(item.map instanceof VanillaKeymap vk)) return false;

        int code = kd.keyCode();

        if (kd.keyType() == KeyType.KEYBOARD && code == InputConstants.KEY_ESCAPE) {
            code = -1;
        }

        Keymap.logger().warn(code);

        boolean mouse = kd.keyType() == KeyType.MOUSE;
        KeymappingNotifier.updateKey(
                KeymappingNotifier.index(vk.getSingleCode(), vk.isMouse()), KeymappingNotifier.index(code, mouse), vk);
        vk.setKey(List.of(code), mouse);
        item.updateTooltips();
        item.selected(false);

        if (removeKeybindReg) {
            KeymapRegistry.remove(vk.map());
        }

        return true;
    }

    public boolean setKey(KeyComboData kd) {
        KeymapListEntry item = itemSelected != null ? itemSelected : lastItemSelected;

        Keymap.logger().warn(kd);

        if (!(item != null && item.map instanceof VanillaKeymap vk)) return false;
        int lastIndex = KeymappingNotifier.index(vk.getSingleCode(), vk.isMouse());
        boolean mouse = kd.keyType() == KeyType.MOUSE;
        int newCode = !mouse && kd.keyCode() == InputConstants.KEY_ESCAPE ? -1 : kd.keyCode();
        int newIndex = KeymappingNotifier.index(newCode, mouse);

        int previousIndex = KeymappingNotifier.keyOf(vk);
        if (previousIndex == -99) previousIndex = lastIndex;
        KeyComboData previousCombo = KeymapRegistry.bindMap().get(vk.map());

        if (kd.onlyKey()) {
            KeymapRegistry.remove(vk.map());
            KeymappingNotifier.updateKey(previousIndex, newIndex, vk);
            vk.setKey(List.of(newCode), mouse);
        } else {
            setComplexKey(kd, vk, previousIndex);
        }

        KeymappingNotifier.notifySubscriber(previousIndex, false);
        if (previousCombo != null) {
            KeymappingNotifier.notifySubscriber(
                    KeymappingNotifier.index(previousCombo.keyCode(), previousCombo.keyType() == KeyType.MOUSE), false);
        }
        KeymappingNotifier.notifySubscriber(newIndex, false);

        item.updateTooltips();
        item.selected(false);

        // twice to flush both current and last selected
        setItemSelected(null);
        setItemSelected(null);
        return true;
    }

    private void setComplexKey(KeyComboData kd, VanillaKeymap vk, int previousIndex) {
        Keymap.logger().error(2);
        // FIXME: messy code
        KeyMapping vItem = null;
        if (KeymapRegistry.bindMap().inverse().containsKey(kd)) {
            vItem = KeymapRegistry.bindMap().inverse().get(kd);
        }
        KeymapRegistry.put(vk.map(), kd);

        KeymappingNotifier.updateKey(previousIndex, -1, vk);
        vk.setKey(List.of(-1), false);

        // when moving combo to another key, the last owner of the combo needs to get updated too
        if (vItem != null) {
            for (KeymapListEntry entry : items) {
                if (entry.map instanceof VanillaKeymap vvk && vvk.map() == vItem) {
                    entry.updateTooltips();
                    break;
                }
            }
        }
    }

    protected void updateAllEntryTooltips() {
        for (KeymapListEntry item : items) item.updateTooltips();
    }

    @Override
    public void sort() {
        this.items().sort(Comparator.comparing(o -> o.map.getTranslatedName().getString()));
        this.filteredItemList.sort(
                Comparator.comparing(o -> o.map.getTranslatedName().getString()));
    }

    @Accessors(fluent = true, chain = true)
    public static class KeymapListEntry extends EListEntry<KeymapListEntry> {
        protected static final String CHAR_UNASSIGNED = "⬜ ";

        @Getter
        protected KeyHolder map;

        @Getter
        protected Component keyString;

        public KeymapListEntry(KeyHolder map, KeymapListWidget container) {
            super(container);
            this.map = map;
            this.keyString = map.getTranslatedName();
            updateTooltips();
        }

        protected void updateDebugTooltips() {
            if (KeymapConfig.instance().debug()) {
                tooltips.add(Component.literal(Utils.SEPARATOR).withStyle(Styles.muted()));
                tooltips.add(Component.literal(String.format("Search: %s", map.getSearchString()))
                        .withStyle(Styles.yellow()));
            }
        }

        @Override
        public void updateTooltips() {
            tooltips.clear();
            tooltips.add(Component.literal(this.keyString.getString()).withStyle(Styles.headerBold()));
            tooltips.add(Component.literal(String.format(
                            "[@%s #%s]",
                            Language.getInstance().getOrDefault(this.map().getCategory()),
                            Language.getInstance().getOrDefault(this.map().getModName())))
                    .withStyle(Styles.muted2()));
            tooltips.add(map.isAssigned() ? map.getTranslatedKey() : Component.translatable("key.keyboard.unknown"));
            updateDebugTooltips();
        }

        @Override
        public String toString() {
            return "KeymapListEntryWidget{" + "keyString=" + keyString.getString() + '}';
        }

        public void resetKey() {
            map.resetKey();
        }

        @Override
        public void renderWidget(@NotNull WidgetGraphics guiGraphics, Rect r, float partialTick) {
            var combo = map.getComplexCode();
            String key = combo == null ? map.getTranslatableKey() : combo.toKey().getName();
            KeyPromptRegion icon = map.isAssigned() && key != null ? KeyPromptCatalog.get(key) : null;
            int y = r.midY() - font.lineHeight / 2;
            int slot = Math.min(48, r.w() / 4);
            int x = r.x() + slot / 2;
            if (icon != null) {
                double scale = Math.min(1.0, Math.min((double) slot / icon.width(), (double) r.h() / icon.height()));
                int w = Math.max(1, (int) (icon.width() * scale));
                int h = Math.max(1, (int) (icon.height() * scale));
                guiGraphics.drawPrompt(icon, x - w / 2, r.midY() - h / 2, w, h);
            } else if (map.isAssigned()) {
                String label = font.plainSubstrByWidth(map.getTranslatedKey().getString(), slot);
                guiGraphics.drawString(font, label, x - font.width(label) / 2, y, getVariant().text());
            } else {
                guiGraphics.drawString(font, CHAR_UNASSIGNED, x - font.width(CHAR_UNASSIGNED.trim()) / 2, y, color.normal().text());
            }
            if (combo != null) guiGraphics.drawString(font, "+", r.x() + slot, y, 0xffffff00);
            int offset = slot + 8;
            int available = Math.max(0, r.w() - offset - 2);
            String trimmed = keyString.getString();
            if (font.width(trimmed) > available) {
                // Keep numbered hotbar slots distinct even in the narrowest column.
                int end = trimmed.length();
                while (end > 0 && Character.isDigit(trimmed.charAt(end - 1))) end--;
                String tail = "…" + trimmed.substring(end);
                trimmed = font.plainSubstrByWidth(trimmed, Math.max(0, available - font.width(tail))) + tail;
            }
            guiGraphics.drawString(font, trimmed, r.x() + offset, y, getVariant().text());
        }
    }
}
