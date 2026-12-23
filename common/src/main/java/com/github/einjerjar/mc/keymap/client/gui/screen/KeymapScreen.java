package com.github.einjerjar.mc.keymap.client.gui.screen;

import com.github.einjerjar.mc.keymap.client.gui.widgets.CategoryListWidget;
import com.github.einjerjar.mc.keymap.client.gui.widgets.KeyWidget;
import com.github.einjerjar.mc.keymap.client.gui.widgets.KeymapListWidget;
import com.github.einjerjar.mc.keymap.client.gui.widgets.VirtualKeyboardWidget;
import com.github.einjerjar.mc.keymap.config.KeymapConfig;
import com.github.einjerjar.mc.keymap.keys.KeyType;
import com.github.einjerjar.mc.keymap.keys.extrakeybind.KeyComboData;
import com.github.einjerjar.mc.keymap.keys.extrakeybind.KeymapRegistry;
import com.github.einjerjar.mc.keymap.keys.layout.KeyLayout;
import com.github.einjerjar.mc.keymap.keys.sources.KeymappingNotifier;
import com.github.einjerjar.mc.keymap.keys.sources.category.CategorySource;
import com.github.einjerjar.mc.keymap.keys.sources.category.CategorySources;
import com.github.einjerjar.mc.keymap.keys.sources.keymap.KeymapSource;
import com.github.einjerjar.mc.keymap.keys.sources.keymap.KeymapSources;
import com.github.einjerjar.mc.keymap.keys.wrappers.categories.CategoryHolder;
import com.github.einjerjar.mc.keymap.keys.wrappers.keys.KeyHolder;
import com.github.einjerjar.mc.keymap.keys.KeyCodes;
import com.github.einjerjar.mc.keymap.keys.layout.KeyData;
import com.github.einjerjar.mc.keymap.keys.layout.KeyRow;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import com.github.einjerjar.mc.widgets.EScreen;
import com.github.einjerjar.mc.widgets.EWidget;
import com.github.einjerjar.mc.widgets.WidgetGraphics;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

public class KeymapScreen extends EScreen {
    protected int lastKeyCode;
    protected KeyComboData lastKeyComboData;
    protected KeymapListWidget listKm;
    protected CategoryListWidget listCat;
    private Button categoryButton;
    private CategoryHolder category;
    private boolean categoriesOpen;
    private EditBox inpSearch;
    private int trayTop, trayBottom, padLeft, mouseLeft;

    public KeymapScreen(Screen parent) {
        super(parent, Component.translatable("keymap.scrMain"));
    }

    @Override
    protected void onInit() {
        String query = inpSearch == null ? "" : inpSearch.getValue();
        lastKeyComboData = null;
        KeyLayout layout = KeyLayout.getLayoutWithCode(KeymapConfig.instance().customLayout());
        KeymappingNotifier.load();

        scr = scrFromWidth(Math.min(620, width));
        int left = scr.x();
        int span = scr.w();
        int top = height >= 260 ? 22 : 5;
        int bottom = height - 6;
        int rightWidth = Math.max(122, Math.min(span * 37 / 100, span - 295));
        int right = left + span - rightWidth;
        int keyboardWidth = right - left - 7;
        int column = (keyboardWidth + 4) / 4;
        categoriesOpen = false;
        String[] actions = {"OpenSettings", "OpenLayouts", "OpenCredits", "OpenHelp"};
        Runnable[] handlers = {
                () -> openScreen(new ConfigScreen(this)), () -> openScreen(new LayoutSelectionScreen(this)),
                () -> openScreen(new CreditsScreen(this)), () -> openScreen(new HelpScreen(this))
        };
        for (int i = 0; i < actions.length; i++) {
            button(actions[i], left + i * column, top, column - 4, handlers[i]);
        }

        int listTop = top + 24;
        int listHeight = bottom - listTop - 24;
        int categoryWidth = Math.max(64, rightWidth * 2 / 5);
        listKm = new KeymapListWidget(20, right, listTop, rightWidth, listHeight);
        listCat = new CategoryListWidget(font.lineHeight + 7, right, listTop, rightWidth, listHeight) {
            @Override
            protected void renderWidget(@NotNull WidgetGraphics g, int mx, int my, float tick) {
                drawBg(g, 0xff24211f);
                super.renderWidget(g, mx, my, tick);
            }
        };
        listCat.onItemSelected(this::onListCatSelected);
        categoryButton = addRenderableWidget(Button.builder(Component.empty(), ignored -> {
            categoriesOpen = !categoriesOpen;
            lastKeyComboData = null;
        }).bounds(right, top, categoryWidth, 20).build());
        Component hint = Component.translatable("keymap.inpSearchPlaceholder");
        inpSearch = new EditBox(font, right + categoryWidth + 5, top + 1, rightWidth - categoryWidth - 6, 18, hint);
        inpSearch.setHint(hint);
        inpSearch.setMaxLength(256);
        addRenderableWidget(inpSearch);
        int resetWidth = (rightWidth - 4) / 2;
        button("Reset", right, bottom - 20, resetWidth, this::onBtnResetClicked);
        button("ResetAll", right + resetWidth + 4, bottom - 20, rightWidth - resetWidth - 4, this::onBtnResetAllClicked);
        initVks(layout, left, listTop, keyboardWidth, bottom);

        for (KeymapSource source : KeymapSources.sources()) {
            if (!source.canUseSource()) continue;
            for (KeyHolder kh : source.getKeyHolders()) {
                listKm.addItem(new KeymapListWidget.KeymapListEntry(kh, listKm));
            }
        }

        for (CategorySource source : CategorySources.sources()) {
            if (!source.canUseSource()) continue;
            for (CategoryHolder categoryHolder : source.getCategoryHolders()) {
                listCat.addItem(new CategoryListWidget.CategoryListEntry(categoryHolder, listCat));
            }
        }

        listKm.sort();
        inpSearch.setValue(query);
        applyFilters();
        inpSearch.setResponder(this::onSearchChanged);
        addRenderableWidget(listKm);
    }

    private Button button(String action, int x, int y, int w, Runnable handler) {
        String label = "keymap.btn" + action;
        Button button = Button.builder(Component.translatable(label), ignored -> handler.run())
                .bounds(x, y, w, 20).build();
        if (KeymapConfig.instance().showHelpTooltips()) {
            button.setTooltip(Tooltip.create(Component.translatable(label + "Tip")));
        }
        return addRenderableWidget(button);
    }

    private void initVks(KeyLayout layout, int left, int top, int span, int bottom) {
        var keys = layout.keys();
        var main = new VirtualKeyboardWidget(keys.basic(), 0, 0, 0, 0);
        main.onKeyClicked(this::onVKKeyClicked);
        int available = bottom - top;
        int footer = available >= 205 ? 15 : 0;
        // Fit the entire keyboard in whole GUI pixels per 16px key. Reserve three
        // equal columns wide enough for the navigation row and its dividers.
        int naturalWidth = Math.max(main.rect().w(), 3 * (3 * 32 + 2));
        int naturalHeight = main.rect().h() + 14 + 5 * 16;
        int pitch = Math.max(1, Math.min(span * 16 / naturalWidth, (available - footer) * 16 / naturalHeight));
        float scale = pitch / 16f;
        int gap = Math.round(14 * scale);
        int boardWidth = Math.round(main.rect().w() * scale);
        int boardHeight = Math.round(main.rect().h() * scale);
        int keyboardHeight = boardHeight + gap + 5 * pitch;
        int keyboardTop = top + (available - footer - keyboardHeight) / 2;
        trayBottom = keyboardTop + keyboardHeight;
        trayTop = trayBottom - 5 * pitch;
        padLeft = left + span / 3;
        mouseLeft = left + span * 2 / 3;

        // Keep the layout’s letter offsets. Only the function row gets extra group spacing.
        if (!keys.basic().isEmpty()) {
            var functions = main.childKeys().subList(0, keys.basic().get(0).row().size());
            if (!functions.isEmpty()) {
                int spare = main.rect().w() - functions.get(functions.size() - 1).right();
                for (int i = 1; i < functions.size(); i++) {
                    KeyWidget key = functions.get(i);
                    key.rect().left(key.left() + Math.min(3, 1 + (i - 1) / 4) * spare / 3);
                }
            }
        }
        place(main, left + (span - boardWidth) / 2, keyboardTop, boardWidth, boardHeight);

        var navigation = new ArrayList<>(keys.extra());
        navigation.add(new KeyRow(List.of(new KeyData(283, "Print", true, false, 10, 0),
                new KeyData(281, "Scroll", true, false, 14, 0), new KeyData(284, "Pause", true, false, 12, 0))));
        // Stored codes keep the physical positions identical under GLFW and SDL.
        grid(navigation, left, padLeft, pitch, 32, new int[][] {
                {283, 281, 284}, {260, 268, 266}, {261, 269, 267}, {265}, {263, 264, 262}});
        grid(keys.numpad(), padLeft, mouseLeft, pitch, 22, new int[][] {
                {282, 331, 332, 333}, {327, 328, 329, 334}, {324, 325, 326, -1},
                {321, 322, 323, -1}, {320, 330, 335, -1}});
        grid(keys.mouse(), mouseLeft, left + span, pitch, 29, new int[][] {
                {0, 2, 1}, {3, 4}, {5, 6, 7}});
    }

    private void grid(List<KeyRow> rows, int start, int end, int pitch, int cellWidth, int[][] codes) {
        var group = new VirtualKeyboardWidget(rows, 0, 0, 0, 0);
        group.onKeyClicked(this::onVKKeyClicked);
        var byCode = new java.util.HashMap<Integer, KeyWidget>();
        for (KeyWidget key : group.childKeys()) {
            byCode.put(KeyCodes.toStored(key.key().code(), key.key().mouse()), key);
        }
        int gridTop = trayTop + (trayBottom - trayTop - codes.length * pitch) / 2;
        for (int row = 0; row < codes.length; row++) {
            int columns = codes[row].length;
            int width = codes[row][0] == 263 ? 18 : cellWidth;
            int cell = Math.min(Math.round(width * pitch / 16f), (end - start - 2) / columns);
            int origin = start + (end - start - columns * cell) / 2;
            for (int col = 0; col < columns; col++) {
                int code = codes[row][col];
                KeyWidget key = byCode.get(code);
                if (key == null) continue;
                // Numpad Enter occupies the two remaining cells beside the decimal key.
                int room = code == 335 ? 2 * cell : cell;
                int w = Math.min(room, Math.round(key.rect().w() * pitch / 16f));
                int h = Math.min(pitch, Math.round(key.rect().h() * pitch / 16f));
                key.rect().w(w);
                key.rect().h(h);
                key.rect().left(origin + col * cell + (room - w) / 2);
                key.rect().top(gridTop + row * pitch + (pitch - h) / 2);
                addRenderableWidget(key);
            }
        }
    }

    // Map both edges so the rendered key and its hit box stay together at small GUI sizes.
    private void place(VirtualKeyboardWidget group, int x, int y, int w, int h) {
        double sx = (double) w / Math.max(1, group.rect().w());
        double sy = (double) h / Math.max(1, group.rect().h());
        for (KeyWidget key : group.childKeys()) {
            int l = (int) Math.round(key.left() * sx);
            int t = (int) Math.round(key.top() * sy);
            key.rect().w((int) Math.round(key.right() * sx) - l);
            key.rect().h((int) Math.round(key.bottom() * sy) - t);
            key.rect().left(x + l);
            key.rect().top(y + t);
            addRenderableWidget(key);
        }
    }

    @Override
    public List<EWidget> widgets() {
        if (!categoriesOpen) return super.widgets();
        var visible = new ArrayList<>(super.widgets());
        visible.remove(listKm);
        visible.add(listCat);
        return visible;
    }

    @Override
    public void onClose() {
        KeymappingNotifier.clearSubscribers();
        super.onClose();
    }

    private void onListCatSelected(EWidget source) {
        var choice = listCat.itemSelected().category();
        category = choice.getFilterSlug().isEmpty() ? null : choice;
        categoriesOpen = false;
        setFocused(null);
        applyFilters();
    }

    private void onSearchChanged(String text) {
        categoriesOpen = false;
        applyFilters();
    }

    private void applyFilters() {
        var label = category == null ? Component.translatable("keymap.listCatAll") : category.getTranslatedName();
        categoryButton.setMessage(Component.literal(font.plainSubstrByWidth(label.getString(), categoryButton.getWidth() - 15) + " ▼"));
        categoryButton.setTooltip(Tooltip.create(label));
        listKm.setItemSelected(null);
        listKm.setLastItemSelected(null);
        listKm.filter(inpSearch.getValue(), category == null ? null : category.getTranslatableName());
    }

    private void onBtnResetClicked() {
        listKm.resetKey();
        setFocused(null);
    }

    private void onBtnResetAllClicked() {
        listKm.resetAllKeys();
        setFocused(null);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (categoriesOpen && keyCode == InputConstants.KEY_ESCAPE) {
            categoriesOpen = false;
            return true;
        }
        if (nativeKey(keyCode, scanCode, modifiers)) return true;
        var focus = getFocused();
        boolean shortcut = (modifiers & KeyModifiers.SHORTCUT) != 0;
        if (focus == null && keyCode == InputConstants.KEY_F && shortcut) {
            setFocused(inpSearch);
            return true;
        }
        if (focus instanceof EWidget widget && widget.keyPressed(keyCode, scanCode, modifiers)) return true;
        if (focus != null && keyCode == InputConstants.KEY_ESCAPE && focus != listKm) {
            setFocused(null);
            return true;
        }
        if (keyCode == InputConstants.KEY_ESCAPE && focus == null) {
            onClose();
            return true;
        }
        if (focus != listKm) return false;
        KeyComboData kd = new KeyComboData(
                keyCode,
                KeyType.KEYBOARD,
                (modifiers & KeyModifiers.ALT) != 0,
                (modifiers & KeyModifiers.SHIFT) != 0,
                shortcut);
        lastKeyCode = keyCode;
        lastKeyComboData = kd;

        return !KeymapRegistry.MODIFIER_KEYS().contains(keyCode);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (getFocused() != listKm) {
            return super.keyReleased(keyCode, scanCode, modifiers);
        }
        if (lastKeyComboData == null) return false;

        // if last released is a modifier, even tho the last pressed was not, then ignore
        if (KeymapRegistry.MODIFIER_KEYS().contains(keyCode) && lastKeyCode != keyCode) return false;

        listKm.setKey(lastKeyComboData);
        lastKeyComboData = null;
        setFocused(null);
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean onMouseClicked(double mouseX, double mouseY, int button) {
        if (hoveredWidget != listCat) categoriesOpen = false;
        if (getFocused() == listKm && hoveredWidget != listKm) {
            listKm.setItemSelected(null);
        }
        return false;
    }

    private void onVKKeyClicked(VirtualKeyboardWidget source) {
        if (source.lastActionFrom() == null) return;
        KeyComboData kd = new KeyComboData(
                source.lastActionFrom().key().code(),
                source.lastActionFrom().key().mouse() ? KeyType.MOUSE : KeyType.KEYBOARD,
                false,
                false,
                false);
        if (!listKm.setKey(kd)) {
            inpSearch.setValue(String.format(
                    "[%s]",
                    source.lastActionFrom().mcKey().getDisplayName().getString().toLowerCase()));
        }
    }

    @Override
    protected void preRenderScreen(@NotNull WidgetGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.fill(0, 0, width, height, 0x55000000);
        if (getFocused() == inpSearch) categoriesOpen = false;
        if (height >= 260) guiGraphics.drawCenteredString(font, getTitle(), width / 2, 6, 0xffffffff);
        int x = scr.x();
        int end = listKm.left() - 7;
        int y = height - 6;
        guiGraphics.fill(x, listKm.top(), end, y, 0x44000000);
        int divider = trayTop - Math.round(7 * (trayBottom - trayTop) / 80f);
        guiGraphics.fill(x, divider, end, divider + 1, 0x66999999);
        guiGraphics.fill(mouseLeft, trayTop, mouseLeft + 1, trayBottom, 0x66999999);
        guiGraphics.fill(padLeft, trayTop, padLeft + 1, trayBottom, 0x66999999);
        guiGraphics.fill(listKm.left(), listKm.top(), listKm.right(), listKm.bottom(), 0x99000000);
        if (y - listKm.top() >= 205) {
            legend(guiGraphics, x, y - 10, "bound", 0xff87e75a);
            legend(guiGraphics, x + (end - x) / 3, y - 10, "selected", 0xffffdf78);
            legend(guiGraphics, x + (end - x) * 2 / 3, y - 10, "conflict", 0xffff6861);
        }
    }

    private void legend(WidgetGraphics g, int x, int y, String label, int color) {
        g.fill(x + 3, y + 3, x + 12, y + 5, color);
        g.drawString(font, Component.translatable("keymap." + label).getString(), x + 16, y, -1);
    }
}
