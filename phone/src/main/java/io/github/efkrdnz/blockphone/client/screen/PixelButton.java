package io.github.efkrdnz.blockphone.client.screen;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

/** A flat pixel-art button: bounds, drawing and hit testing. Screens handle the clicks. */
public record PixelButton(int x, int y, int width, int height) {
    private static final int OUTLINE = 0xFF0B0B10;

    public boolean contains(double mouseX, double mouseY) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    public void draw(DrawContext ctx, TextRenderer font, Text label, int color, double mouseX, double mouseY) {
        boolean hovered = contains(mouseX, mouseY);
        ctx.fill(x, y, x + width, y + height, OUTLINE);
        ctx.fill(x + 1, y + 1, x + width - 1, y + height - 1, hovered ? brighten(color) : color);
        ctx.fill(x + 1, y + 1, x + width - 1, y + 2, 0x30FFFFFF);
        ctx.fill(x + 1, y + height - 2, x + width - 1, y + height - 1, 0x40000000);
        int textX = x + (width - font.getWidth(label)) / 2;
        int textY = y + (height - 8) / 2;
        ctx.drawText(font, label, textX, textY, 0xFFFFFFFF, true);
    }

    private static int brighten(int argb) {
        int r = Math.min(255, ((argb >> 16) & 0xFF) + 30);
        int g = Math.min(255, ((argb >> 8) & 0xFF) + 30);
        int b = Math.min(255, (argb & 0xFF) + 30);
        return (argb & 0xFF000000) | (r << 16) | (g << 8) | b;
    }
}
