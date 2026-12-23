package com.github.einjerjar.mc.widgets;

import com.mojang.blaze3d.platform.InputConstants;

import com.github.einjerjar.mc.keymap.config.KeymapConfig;
import com.github.einjerjar.mc.widgets.utils.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@Accessors(fluent = true, chain = true)
public abstract class EList<T extends EList.EListEntry<T>> extends EWidget {
    protected final Point<Double> lastClick = new Point<>(0d);

    @Getter
    private boolean draggingThumb;

    @Getter
    protected int itemHeight;

    @Getter
    protected int scrollBarWidth = 6;

    @Getter
    protected int scrollSpeed = 8;

    @Getter
    protected List<T> items = new ArrayList<>();

    @Getter
    protected T itemHovered;

    @Getter
    protected T itemSelected;

    @Getter
    protected T lastItemSelected;

    protected Minecraft client;
    protected double scrollOffset = 0;
    private double thumbGrabOffset;
    protected double lastScrollPos;
    protected boolean canDeselectItem = true;
    protected boolean lastClickWasInside = false;
    protected boolean didDrag = false;

    @Setter
    SimpleWidgetAction<EList<T>> onItemSelected;

    // region Constructor
    protected EList(int itemHeight, int x, int y, int w, int h) {
        super(x, y, w, h);
        _init(itemHeight);
    }

    protected EList(int itemHeight, Rect rect) {
        super(rect);
        _init(itemHeight);
    }
    // endregion

    // region Helpers

    protected List<T> filteredItems() {
        return items;
    }

    public void setItemSelectedWithIndex(int i) {
        if (size() == 0) return;
        if (size() <= i) setItemSelected(items.get(0));
        else setItemSelected(items.get(i));
    }

    protected void setSelected(T i, boolean selected) {
        if (i != null) i.selected(selected);
    }

    // FIXME: Redundant code
    protected void setItemSelected(T t) {
        setLastItemSelected(itemSelected);
        setSelected(itemSelected, false);
        itemSelected = t;
        setSelected(itemSelected, true);
    }

    protected void setLastItemSelected(T t) {
        setSelected(lastItemSelected, false);
        lastItemSelected = t;
        setSelected(lastItemSelected, true);
    }

    public void updateFilteredList() {
        //    override to do exactly as it says
    }

    public void addItem(T item) {
        if (items.contains(item)) return;
        items.add(item);
    }

    public void removeItem(T item) {
        items.remove(item);
    }

    public void clearItems() {
        items.clear();
        updateFilteredList();
    }

    public int size() {
        return filteredItems().size();
    }

    protected int scrollBarX() {
        return right() - scrollBarWidth;
    }

    protected T getHoveredItem(double mouseX, double mouseY) {
        if (draggingThumb || inScrollbar(mouseX, mouseY)) return null;
        if (mouseX < left() + padding.x() || mouseX >= contentRight()
                || mouseY < top() + padding.y() || mouseY >= bottom() - padding.y()) return null;
        int index = (int) ((mouseY - rowTop(0)) / itemHeight);
        if (index < 0 || index >= size() || !rowVisible(index)) return null;
        return filteredItems().get(index);
    }

    private int contentRight() {
        return right() - (maxScroll() > 0 ? Math.max(padding.x(), scrollBarWidth) : padding.x());
    }

    private int rowTop(int index) {
        return top() + padding.y() + index * itemHeight - (int) scrollOffset;
    }

    private boolean rowVisible(int index) {
        int center = rowTop(index) + itemHeight / 2;
        return center >= top() + padding.y() && center < bottom() - padding.y();
    }

    protected int contentHeight() {
        return size() * itemHeight;
    }

    protected double maxScroll() {
        return Math.max(0, contentHeight() - (rect.h() - padding.y() * 2));
    }

    protected boolean inScrollbar(double mouseX, double mouseY) {
        return maxScroll() > 0 && mouseY >= top() + padding.y()
                && mouseY < bottom() - padding.y()
                && mouseX >= scrollBarX()
                && mouseX < right();
    }

    public void setScrollPos(double pos) {
        scrollOffset = WidgetUtils.clamp(pos, 0, maxScroll());
    }

    public void relativeScrollPos(double pos) {
        scrollOffset = WidgetUtils.clamp(scrollOffset + pos, 0, maxScroll());
    }

    // endregion

    protected void _init(int itemHeight) {
        this.client = Minecraft.getInstance();
        this.itemHeight = itemHeight;
        this.allowRightClick = true;
    }

    // region Render
    @Override
    protected void renderWidget(@NotNull WidgetGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (KeymapConfig.instance().debug()) {
            drawOutline(guiGraphics, 0xff_ff0000);
        }
        renderList(guiGraphics, mouseX, mouseY, partialTick);
        renderScrollBar(guiGraphics);
    }

    private int trackHeight() {
        return Math.max(0, rect.h() - 2 * padding.y());
    }

    private int thumbHeight() {
        int h = trackHeight();
        return Math.min(h, Math.max(8, (int) ((double) h * h / Math.max(1, contentHeight()))));
    }

    private int thumbTop() {
        return top() + padding.y() + (int) Math.round(scrollOffset / maxScroll() * (trackHeight() - thumbHeight()));
    }

    private void dragThumb(double mouseY) {
        int travel = trackHeight() - thumbHeight();
        if (travel > 0) setScrollPos((mouseY - top() - padding.y() - thumbGrabOffset) / travel * maxScroll());
    }

    protected void renderScrollBar(WidgetGraphics guiGraphics) {
        if (maxScroll() <= 0) return;
        int y = thumbTop();
        guiGraphics.fill(scrollBarX(), top() + padding.y(), right(), bottom() - padding.y(), 0x88000000);
        guiGraphics.fill(scrollBarX(), y, right(), y + thumbHeight(), draggingThumb ? 0xffffffff : 0x99ffffff);
    }

    protected void renderList(@NotNull WidgetGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (itemHovered != null) itemHovered.hovered(false);
        itemHovered = getHoveredItem(mouseX, mouseY);
        if (itemHovered != null) itemHovered.hovered(true);

        for (int i = 0; i < size(); i++) {
            if (!rowVisible(i)) continue;
            T e = filteredItems().get(i);
            int x = left() + padding.x();
            Rect r = new Rect(x, rowTop(i), contentRight() - x, itemHeight);
            e.render(guiGraphics, r, partialTick);
        }
    }

    @Nullable
    @Override
    public List<Component> getTooltips() {
        if (itemHovered != null) return itemHovered.getTooltips();
        return null;
    }

    protected void sort() {
        //    self-explanatory
    }

    // endregion

    @Override
    public boolean onMouseReleased(boolean inside, double mouseX, double mouseY, int button) {
        if (!lastClickWasInside && inside) return false;
        lastClickWasInside = false;
        if (draggingThumb) {
            draggingThumb = false;
            return true;
        }
        if (didDrag) {
            didDrag = false;
            return false;
        }
        if (inside && button == InputConstants.MOUSE_BUTTON_RIGHT) {
            setItemSelected(null);
            return true;
        }
        itemHovered = getHoveredItem(mouseX, mouseY);
        if (itemHovered == null && itemSelected != null) {
            if (canDeselectItem) {
                setItemSelected(null);
            }
            return false;
        }
        if (itemHovered == null) return false;

        if (!inside) return false;
        if (getHoveredItem(lastClick.x(), lastClick.y()) != itemHovered) return false;
        // ghost hover is a pain to deal with, so just refresh everything
        for (T item : items) {
            item.selected(false);
            item.hovered(false);
        }
        setItemSelected(itemHovered);
        if (itemSelected != null) {
            itemSelected.selected(true);
            if (onItemSelected != null) onItemSelected.run(this);
        }
        return true;
    }

    @Override
    protected boolean onMouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        relativeScrollPos(-scrollY * scrollSpeed);
        return true;
    }

    @Override
    public EWidget focused(boolean focused) {
        if (!focused && itemSelected != null && canDeselectItem) {
            setItemSelected(null);
        }
        return super.focused(focused);
    }

    @Override
    public boolean onMouseClicked(boolean inside, double mouseX, double mouseY, int button) {
        lastClickWasInside = inside;
        didDrag = false;
        draggingThumb = inside && button == InputConstants.MOUSE_BUTTON_LEFT && inScrollbar(mouseX, mouseY);
        if (draggingThumb) {
            thumbGrabOffset = mouseY - thumbTop();
            if (thumbGrabOffset < 0 || thumbGrabOffset >= thumbHeight()) {
                thumbGrabOffset = thumbHeight() / 2.0;
                dragThumb(mouseY);
            }
            return true;
        }
        lastClick.setXY(mouseX, mouseY);
        lastScrollPos = scrollOffset;
        if (!inside) {
            onMouseReleased(inside, mouseX, mouseY, button);
        }
        return getHoveredItem(mouseX, mouseY) != null;
    }

    @Override
    protected boolean onMouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (!lastClickWasInside) return false;
        if (draggingThumb) {
            dragThumb(mouseY);
            return true;
        }
        if (!didDrag && Math.abs(mouseY - lastClick.y()) < 3) return true;
        didDrag = true;
        setScrollPos(lastScrollPos - (mouseY - lastClick.y()));
        return true;
    }

    @Accessors(fluent = true, chain = true)
    public abstract static class EListEntry<T extends EListEntry<T>> implements Tooltipped {
        protected final Font font;
        protected final List<Component> tooltips = new ArrayList<>();

        @Getter
        @Setter
        protected boolean selected = false;

        @Getter
        @Setter
        protected boolean hovered = false;

        @Getter
        protected EList<T> container;

        protected ColorGroup color = new ColorGroup(
                new ColorSet(0xffffff, ColorType.NORMAL),
                new ColorSet(0xff3333, ColorType.HOVER),
                new ColorSet(0x00ff00, ColorType.ACTIVE),
                new ColorSet(0xffffff, ColorType.DISABLED));

        protected EListEntry(EList<T> container) {
            font = Minecraft.getInstance().font;
            this.container = container;
        }

        protected ColorSet getVariant() {
            if (selected) return color.active();
            if (hovered) return color.hover();
            return color.normal();
        }

        @Override
        public List<Component> getTooltips() {
            return tooltips;
        }

        public void render(@NotNull WidgetGraphics guiGraphics, Rect r, float partialTick) {
            renderWidget(guiGraphics, r, partialTick);
        }

        public void updateTooltips() {
            //    self-explanatory
        }

        public void provideTooltips(List<Component> tips) {
            tooltips.clear();
            if (tips == null) return;
            tooltips.addAll(tips);
        }

        public abstract void renderWidget(@NotNull WidgetGraphics guiGraphics, Rect r, float partialTick);
    }
}
