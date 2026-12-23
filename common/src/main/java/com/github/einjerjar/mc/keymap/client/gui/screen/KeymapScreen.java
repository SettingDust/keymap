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
import com.github.einjerjar.mc.keymap.utils.VKUtil;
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
    private Button btnClearSearch;
    private EditBox inpSearch;
    private boolean showAuxiliary;

    public KeymapScreen(Screen parent) {
        super(parent, Component.translatable("keymap.scrMain"));
    }

    @Override
    protected void onInit() {
        String query = inpSearch == null ? "" : inpSearch.getValue();
        lastKeyComboData = null;
        KeyLayout layout = KeyLayout.getLayoutWithCode(KeymapConfig.instance().customLayout());
        KeymappingNotifier.load();

        scr = scrFromWidth(Math.min(540, width));
        int left = scr.x() + 4;
        int top = scr.y() + 4;
        int span = scr.w() - 8;
        int column = (span + 4) / 4;
        String[] actions = {"OpenSettings", "OpenLayouts", "OpenCredits", "OpenHelp"};
        Runnable[] handlers = {
                () -> openScreen(new ConfigScreen(this)), () -> openScreen(new LayoutSelectionScreen(this)),
                () -> openScreen(new CreditsScreen(this)), () -> openScreen(new HelpScreen(this))
        };
        for (int i = 0; i < actions.length; i++) {
            button(actions[i], left + i * column, top, column - 4, handlers[i]);
        }

        int keyboardTop = top + 25;
        int bar = Math.max(height / 2 - 22, keyboardTop + 110);
        int searchX = initVks(layout, left, keyboardTop, span, bar);
        int listTop = bar + 25;
        int listHeight = Math.max(20, height - listTop - 10);
        int categories = span / 3;
        listCat = new CategoryListWidget(font.lineHeight + 5, left, listTop, categories, listHeight);
        listKm = new KeymapListWidget(font.lineHeight, left + categories + 6, listTop,
                span - categories - 6, listHeight);
        listCat.onItemSelected(this::onListCatSelected);

        int resetWidth = Math.min(92, span / 5);
        int resetX = left + span - resetWidth * 2 - 4;
        Component hint = Component.translatable("keymap.inpSearchPlaceholder");
        inpSearch = new EditBox(font, searchX + 1, bar + 1, resetX - searchX - 30, 18, hint);
        inpSearch.setHint(hint);
        inpSearch.setMaxLength(256);
        addRenderableWidget(inpSearch);
        btnClearSearch = button("ClearSearch", resetX - 24, bar, 20, this::onBtnClearSearchClicked);
        inpSearch.setResponder(this::onSearchChanged);
        button("Reset", resetX, bar, resetWidth, this::onBtnResetClicked);
        button("ResetAll", resetX + resetWidth + 4, bar, resetWidth, this::onBtnResetAllClicked);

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

        listKm.updateFilteredList();
        listKm.sort();
        if (!query.isEmpty()) inpSearch.setValue(query);

        addRenderableWidget(listKm);
        addRenderableWidget(listCat);
    }

    private Button button(String action, int x, int y, int w, Runnable handler) {
        String label = "keymap.btn" + action;
        Button button = Button.builder(Component.translatable(label), ignored -> handler.run())
                .bounds(x, y, w, 20).build();
        if (KeymapConfig.instance().showHelpTooltips()) {
            button.setTooltip(Tooltip.create(Component.translatable(label + (action.equals("ClearSearch") ? "Tip2" : "Tip"))));
        }
        return addRenderableWidget(button);
    }

    private int initVks(KeyLayout layout, int left, int top, int span, int bar) {
        var groups = VKUtil.genLayout(layout, 0, 0, this::onVKKeyClicked, this::onVKSpecialClicked);
        var basic = groups.get(0);
        var extra = groups.get(1);
        var mouse = groups.get(2);
        var pad = groups.get(3);
        int middle = Math.max(extra.rect().w(), mouse.rect().w());
        int side = middle + 8 + pad.rect().w();
        int total = basic.rect().w() + 8 + side;
        int groupHeight = Math.max(basic.rect().h(), Math.max(pad.rect().h(),
                extra.rect().h() + 3 + mouse.rect().h()));
        int y = top + Math.max(0, (bar - top - groupHeight) / 2);
        boolean compact = total > span;
        int keyboardWidth = compact ? (showAuxiliary ? side : basic.rect().w()) : total;
        int x = left + Math.max(0, (span - keyboardWidth) / 2);
        if (!compact || !showAuxiliary) place(basic, x, y);
        if (!compact || showAuxiliary) {
            int sideX = compact ? x : x + basic.rect().w() + 8;
            int mouseY = place(extra, sideX, y) + 3;
            place(mouse, sideX, mouseY);
            place(pad, sideX + middle + 8, y);
        }
        if (!compact) return left;

        Component next = Component.translatable(showAuxiliary ? "keymap.mainKeys" : "keymap.extraKeys");
        addRenderableWidget(Button.builder(next, ignored -> {
            showAuxiliary = !showAuxiliary;
            rebuildWidgets();
        }).bounds(left, bar, 68, 20).build());
        return left + 72;
    }

    private int place(VirtualKeyboardWidget group, int x, int y) {
        for (KeyWidget key : group.childKeys()) {
            key.rect().left(x + key.left() - group.left());
            key.rect().top(y + key.top() - group.top());
            addRenderableWidget(key);
        }
        return y + group.rect().h();
    }

    @Override
    public void onClose() {
        KeymappingNotifier.clearSubscribers();
        super.onClose();
    }

    private void onBtnClearSearchClicked() {
        if (inpSearch.getValue().isEmpty()) {
            onClose();
            return;
        } else inpSearch.setValue("");
        setFocused(null);
    }

    protected void onListCatSelected(EWidget source) {
        inpSearch.setValue(listCat.itemSelected().category().getFilterSlug());
        setFocused(inpSearch);
        listKm.setItemSelected(null);
    }

    private void onSearchChanged(String newText) {
        listKm.filterString(newText);
        if (KeymapConfig.instance().showHelpTooltips()) {
            btnClearSearch.setTooltip(Tooltip.create(Component.translatable(
                    newText.isEmpty() ? "keymap.btnClearSearchTip2" : "keymap.btnClearSearchTip")));
        }
        listKm.setItemSelected(null);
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
        setFocused(null);
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean onMouseClicked(double mouseX, double mouseY, int button) {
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

    private void onVKSpecialClicked(VirtualKeyboardWidget source, KeyWidget keySource, int button) {
        if (keySource == null) return;
        if (keySource.key().code() == -2) {
            KeyComboData kd = new KeyComboData(button, KeyType.MOUSE, false, false, false);
            listKm.setKey(kd);
        }
    }

    @Override
    protected void preRenderScreen(@NotNull WidgetGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.fill(0, 0, width, height, 0x55000000);
        if (listKm != null) {
            guiGraphics.fill(listCat.left(), listCat.top(), listCat.right(), listCat.bottom(), 0x55000000);
            guiGraphics.fill(listKm.left(), listKm.top(), listKm.right(), listKm.bottom(), 0x55000000);
        }
    }
}
