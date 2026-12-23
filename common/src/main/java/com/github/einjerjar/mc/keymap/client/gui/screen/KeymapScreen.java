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
    private Button btnClearSearch;
    private EditBox inpSearch;
    private VirtualKeyboardWidget auxiliary, numpad, popup;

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
        int bar = initVks(layout, left, keyboardTop, span);
        int searchX = left;
        int listTop = bar + 25;
        int listHeight = Math.max(20, height - listTop - 10);
        int categories = span / 3;
        listCat = new CategoryListWidget(font.lineHeight + 5, left, listTop, categories, listHeight);
        listKm = new KeymapListWidget(font.lineHeight, left + categories + 6, listTop,
                span - categories - 6, listHeight);
        listCat.onItemSelected(this::onListCatSelected);
        listKm.onItemSelected(ignored -> revealBinding());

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

    private int initVks(KeyLayout layout, int left, int top, int span) {
        popup = null;
        var keys = layout.keys();
        var navigation = new java.util.HashMap<Integer, KeyData>();
        for (KeyRow row : keys.extra()) {
            for (KeyData key : row.row()) navigation.put(KeyCodes.toStored(key.code(), false), key);
        }

        // Use stored GLFW codes across both GLFW and SDL clients.
        int[][] suffix = {{261}, {268}, {266}, {267}, {265}, {263, 264, 262}};
        List<KeyRow> rows = new ArrayList<>();
        List<Integer> trailing = new ArrayList<>();
        for (KeyRow row : keys.basic()) {
            var line = new ArrayList<>(row.row());
            int before = line.size();
            if (rows.size() < suffix.length) {
                for (int code : suffix[rows.size()]) {
                    KeyData key = navigation.remove(code);
                    if (key != null) line.add(key);
                }
            }
            trailing.add(line.size() - before);
            rows.add(new KeyRow(line));
        }
        var main = new VirtualKeyboardWidget(rows, 0, 0, 0, 0);
        main.onKeyClicked(this::onVKKeyClicked);
        int boardWidth = Math.min(width - 4, main.rect().w());
        top += Math.max(0, (height / 2 - 22 - top - main.rect().h() - 28) / 2);
        int start = Math.max(0, (width - boardWidth) / 2);
        int at = 0;
        for (int i = 0; i < rows.size(); i++) {
            int count = rows.get(i).row().size();
            var line = main.childKeys().subList(at, at + count);
            at += count;
            if (line.isEmpty()) continue;
            int free = boardWidth - line.get(count - 1).right();
            // Center Up on Down in the inverted T, leaving space for Right.
            if (i == 4 && trailing.get(i) == 1) free -= line.get(count - 1).rect().w() + main.gap();
            int ordinary = count - trailing.get(i);
            for (int j = 0; j < count; j++) {
                KeyWidget key = line.get(j);
                int shift = j >= ordinary ? free : j * free / Math.max(1, ordinary);
                key.rect().left(start + key.left() + shift);
                key.rect().top(top + key.top());
                addRenderableWidget(key);
            }
        }

        int tray = top + main.rect().h() + 4;
        var buttons = keys.mouse().stream().flatMap(row -> row.row().stream()).toList();
        var mouse = new VirtualKeyboardWidget(List.of(new KeyRow(buttons)), 0, 0, 0, 0);
        mouse.onKeyClicked(this::onVKKeyClicked);
        mouse.onSpecialKeyClicked(this::onVKSpecialClicked);
        place(mouse, left, tray);
        List<KeyData> other = new ArrayList<>();
        for (KeyRow row : keys.extra()) {
            for (KeyData key : row.row()) if (navigation.containsValue(key)) other.add(key);
        }
        var system = List.of(new KeyData(283, "Print", true, false, 10, 0),
                new KeyData(281, "Scroll", true, false, 14, 0), new KeyData(284, "Pause", true, false, 12, 0));
        auxiliary = popupKeys(List.of(new KeyRow(system), new KeyRow(other)));
        numpad = popupKeys(keys.numpad());
        int size = Math.min(72, (span - mouse.rect().w() - 8) / 2);
        int right = left + span;
        popupButton("extraKeys", auxiliary, right - size * 2 - 4, tray, size);
        popupButton("numpad", numpad, right - size, tray, size);
        return Math.max(height / 2 - 22, tray + 24);
    }

    private VirtualKeyboardWidget popupKeys(List<KeyRow> rows) {
        // Paint the panel first. Its children are separately hit-tested and drawn by EScreen.
        var group = new VirtualKeyboardWidget(rows, 0, 0, 0, 0) {
            @Override
            protected void renderWidget(@NotNull WidgetGraphics g, int mouseX, int mouseY, float tick) {
                g.fill(left(), top(), right(), bottom(), 0xff090807);
                g.fill(left() + 1, top() + 1, right() - 1, bottom() - 1, 0xff827970);
                g.fill(left() + 2, top() + 2, right() - 2, bottom() - 2, 0xff302b27);
            }
        };
        group.onKeyClicked(this::onVKKeyClicked);
        group.onSpecialKeyClicked(this::onVKSpecialClicked);
        return group;
    }

    private void popupButton(String label, VirtualKeyboardWidget group, int x, int y, int size) {
        int dx = x + size - group.rect().w() - 5;
        int dy = y - group.rect().h() - 8;
        group.rect().left(dx - 5);
        group.rect().top(dy - 5);
        group.rect().w(group.rect().w() + 10);
        group.rect().h(group.rect().h() + 10);
        for (KeyWidget key : group.childKeys()) {
            key.rect().left(dx + key.left());
            key.rect().top(dy + key.top());
        }
        addRenderableWidget(Button.builder(Component.translatable("keymap." + label), ignored ->
                popup = popup == group ? null : group).bounds(x, y, size, 20).build());
    }

    @Override
    public List<EWidget> widgets() {
        if (popup == null) return super.widgets();
        var visible = new ArrayList<>(super.widgets());
        visible.add(popup);
        visible.addAll(popup.childKeys());
        return visible;
    }

    private void revealBinding() {
        var entry = listKm.itemSelected();
        popup = null;
        if (entry == null || entry.map().isMouse()) return;
        int code = entry.map().getSingleCode();
        for (var group : List.of(auxiliary, numpad)) {
            if (group.childKeys().stream().anyMatch(key -> key.key().code() == code)) popup = group;
        }
    }

    private void place(VirtualKeyboardWidget group, int x, int y) {
        for (KeyWidget key : group.childKeys()) {
            key.rect().left(x + key.left() - group.left());
            key.rect().top(y + key.top() - group.top());
            addRenderableWidget(key);
        }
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
        popup = null;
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
        if (popup != null && keyCode == InputConstants.KEY_ESCAPE) {
            popup = null;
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
        popup = null;
        setFocused(null);
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean onMouseClicked(double mouseX, double mouseY, int button) {
        if (popup != null && !popup.rect().contains(mouseX, mouseY)) popup = null;
        if (getFocused() == listKm && hoveredWidget != listKm) {
            listKm.setItemSelected(null);
        }
        return false;
    }

    private void onVKKeyClicked(VirtualKeyboardWidget source) {
        if (source.lastActionFrom() == null) return;
        popup = null;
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
