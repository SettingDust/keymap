package com.github.einjerjar.mc.widgets;

import com.github.einjerjar.mc.keymap.utils.Utils;
import com.mojang.blaze3d.platform.InputConstants;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import net.minecraft.locale.Language;
import org.jetbrains.annotations.NotNull;

@Accessors(fluent = true)
public class EInput extends EWidget {
    protected final StringBuilder text = new StringBuilder();
    protected final String placeholder = Language.getInstance().getOrDefault("keymap.inpSearchPlaceholder");

    protected String display = "";

    @Getter
    int cursor = 0;

    @Setter
    EInputChangedAction onChanged;

    public EInput(int x, int y, int w, int h) {
        super(x, y, w, h);
    }

    public String text() {
        return text.toString();
    }

    public void setCursor(int c) {
        cursor = Utils.clamp(c, 0, text.length());
        updateDisplay();
    }

    public void moveCursor(int offset) {
        setCursor(cursor + offset);
    }

    protected void updateDisplay() {
        display = text.toString();
        int maxW = rect.w() - padding.x() * 2;
        int tWidth = font.width(display);
        if (tWidth > maxW) {
            StringBuilder temp = new StringBuilder(text);
            display = new StringBuilder(font.plainSubstrByWidth(temp.reverse().toString(), maxW))
                    .reverse()
                    .toString();
            temp.reverse();

            int delta = text.length() - display.length();
            int cDelta = cursor - delta;
            if (cDelta <= 0) {
                int start = cursor == 0 ? 0 : temp.offsetByCodePoints(cursor, -1);
                display = font.plainSubstrByWidth(temp.substring(start), maxW);
            }
        }
        if (onChanged != null) onChanged.run(this, text.toString());
    }

    public void text(String t) {
        text.setLength(0);
        text.append(t);
        moveCursor(text.length());
        updateDisplay();
    }

    public void textAppend(String t) {
        text.append(t);
        updateDisplay();
        moveCursor(text.length());
    }

    public void textDelete(int count) {
        if (cursor > text.length() || cursor < 0 || count == 0) return;
        int before = text.codePointCount(0, cursor);
        int after = text.codePointCount(cursor, text.length());
        int end = text.offsetByCodePoints(cursor, -Utils.clamp(count, -after, before));
        int start = Math.min(cursor, end);
        text.delete(start, Math.max(cursor, end));
        setCursor(start);
    }

    protected void write(String s) {
        text.insert(cursor, s);
        moveCursor(s.length());
    }

    @Override
    protected boolean onCharTyped(int codePoint, int modifiers) {
        if (codePoint >= 32 && codePoint != 127 && codePoint != '§') {
            write(Character.toString(codePoint));
            return true;
        }
        return false;
    }

    @Override
    protected boolean onKeyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == InputConstants.KEY_BACKSPACE) {
            textDelete(1);
            return true;
        }
        if (keyCode == InputConstants.KEY_DELETE) {
            textDelete(-1);
            return true;
        }
        if (keyCode == InputConstants.KEY_LEFT) {
            if (cursor > 0) setCursor(text.offsetByCodePoints(cursor, -1));
            return true;
        }
        if (keyCode == InputConstants.KEY_RIGHT) {
            if (cursor < text.length()) setCursor(text.offsetByCodePoints(cursor, 1));
            return true;
        }
        if (keyCode == InputConstants.KEY_END) {
            setCursor(text.length());
            return true;
        }
        if (keyCode == InputConstants.KEY_HOME) {
            setCursor(0);
            return true;
        }

        return false;
    }

    @Override
    protected void renderWidget(@NotNull WidgetGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        drawBg(guiGraphics);
        drawOutline(guiGraphics);

        if (!display.isEmpty()) {
            guiGraphics.drawString(
                    font,
                    display,
                    left() + padding.x(),
                    top() + padding.y(),
                    colorVariant().text());
        } else {
            guiGraphics.drawString(
                    font,
                    placeholder,
                    left() + padding.x(),
                    top() + padding.y(),
                    color.disabled().text());
        }

        int cPosX = 0;
        if (cursor > 0) {
            int cDelta = cursor - (text.length() - display.length());
            cPosX = font.width(display.substring(0, Math.min(cDelta <= 0 ? 1 : cDelta, display.length())));
        }

        guiGraphics.hLine(
                left() + padding.x() + cPosX,
                left() + padding.x() + cPosX + 4,
                bottom() - padding.y(),
                focused() ? 0xffff0000 : 0xffffffff);
    }

    public interface EInputChangedAction {
        void run(EInput source, String newText);
    }
}
