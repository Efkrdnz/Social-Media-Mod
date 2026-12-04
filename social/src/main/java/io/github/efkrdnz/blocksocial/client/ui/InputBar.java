package io.github.efkrdnz.blocksocial.client.ui;

import io.github.efkrdnz.blockphone.client.screen.PixelButton;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** A text field with a send button, along the bottom of a phone screen. */
public final class InputBar {
    public static final int HEIGHT = 18;
    public final TextFieldWidget field;
    public final PixelButton send;

    public InputBar(TextRenderer font, int left, int right, int bottom, int maxLength, Text placeholder) {
        int sendWidth = 14;
        field = new TextFieldWidget(font, left + 3, bottom - 15, right - left - sendWidth - 8, 12, placeholder);
        field.setMaxLength(maxLength);
        field.setPlaceholder(placeholder);
        send = new PixelButton(right - sendWidth - 3, bottom - 15, sendWidth, 12);
    }

    public void draw(DrawContext ctx, TextRenderer font, int left, int right, int bottom, int accent, int mouseX, int mouseY) {
        ctx.fill(left, bottom - HEIGHT, right, bottom, 0xFF101018);
        ctx.fill(left, bottom - HEIGHT, right, bottom - HEIGHT + 1, 0x30FFFFFF);
        send.draw(ctx, font, Text.literal(">"), accent, mouseX, mouseY);
    }
}
