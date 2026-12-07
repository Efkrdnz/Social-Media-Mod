package io.github.efkrdnz.blocksocial.client.ui;

import io.github.efkrdnz.blockphone.client.screen.PixelButton;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

/** A text field with a send button, along the bottom of a phone screen. */
public final class InputBar {
    public static final int HEIGHT = 18;
    public final TextFieldWidget field;
    public final PixelButton send;
    /** A button left of the field for adding a photo, when asked for. */
    @Nullable
    public final PixelButton attach;

    public InputBar(TextRenderer font, int left, int right, int bottom, int maxLength, Text placeholder) {
        this(font, left, right, bottom, maxLength, placeholder, false);
    }

    public InputBar(TextRenderer font, int left, int right, int bottom, int maxLength, Text placeholder, boolean withAttach) {
        int sendWidth = 14;
        int fieldLeft = left + 3 + (withAttach ? sendWidth + 3 : 0);
        field = new TextFieldWidget(font, fieldLeft, bottom - 15, right - fieldLeft - sendWidth - 5, 12, placeholder);
        field.setMaxLength(maxLength);
        field.setPlaceholder(placeholder);
        send = new PixelButton(right - sendWidth - 3, bottom - 15, sendWidth, 12);
        attach = withAttach ? new PixelButton(left + 3, bottom - 15, sendWidth, 12) : null;
    }

    public void draw(DrawContext ctx, TextRenderer font, int left, int right, int bottom, int accent, int mouseX, int mouseY) {
        ctx.fill(left, bottom - HEIGHT, right, bottom, 0xFF101018);
        ctx.fill(left, bottom - HEIGHT, right, bottom - HEIGHT + 1, 0x30FFFFFF);
        send.draw(ctx, font, Text.literal(">"), accent, mouseX, mouseY);
        if (attach != null) {
            attach.draw(ctx, font, Text.empty(), 0xFF3A3A48, mouseX, mouseY);
            drawPicture(ctx, attach.x() + 3, attach.y() + 2, 0xFFE8E8F0);
        }
    }

    /** A little picture (frame, sun and hill), 8 wide and 8 tall. */
    public static void drawPicture(DrawContext ctx, int x, int y, int color) {
        ctx.fill(x, y, x + 8, y + 1, color);
        ctx.fill(x, y + 7, x + 8, y + 8, color);
        ctx.fill(x, y, x + 1, y + 8, color);
        ctx.fill(x + 7, y, x + 8, y + 8, color);
        ctx.fill(x + 5, y + 2, x + 6, y + 3, 0xFFF0D050);
        ctx.fill(x + 2, y + 5, x + 3, y + 7, color);
        ctx.fill(x + 3, y + 4, x + 5, y + 7, color);
        ctx.fill(x + 5, y + 5, x + 7, y + 7, color);
    }
}
