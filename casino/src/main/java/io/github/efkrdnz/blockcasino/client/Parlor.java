package io.github.efkrdnz.blockcasino.client;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

/** The casino's surroundings: patterned walls and a neon sign. */
final class Parlor {
    private Parlor() {
    }

    /** A dark red wall with a diamond wallpaper and a gold trim along the bottom. */
    static void wall(DrawContext ctx, int x, int y, int width, int height) {
        ctx.fillGradient(x, y, x + width, y + height, 0xFF3A1019, 0xFF16060A);
        for (int j = 0; j < height; j += 16) {
            for (int i = (j / 16) % 2 * 16; i < width; i += 32) {
                int px = x + i + 16;
                int py = y + j + 8;
                ctx.fill(px - 1, py - 3, px + 1, py + 3, 0x14FFD08A);
                ctx.fill(px - 3, py - 1, px + 3, py + 1, 0x14FFD08A);
            }
        }
        // A soft pool of light from a lamp above the middle of the room.
        for (int i = 0; i < 6; i++) {
            float k = 1 - i * 0.14f;
            Shapes.ellipse(ctx, x + width / 2f, y, width * 0.34f * k, height * 0.8f * k, 0, 180, 0x0AFFE2B0);
        }
    }

    /** Text with a soft glow, like a neon sign. */
    static void neon(DrawContext ctx, TextRenderer font, Text text, int cx, int y, float scale) {
        var m = ctx.getMatrices();
        int w = font.getWidth(text);
        m.push();
        m.translate(cx, y, 0);
        m.scale(scale, scale, 1);
        int[][] offsets = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int[] o : offsets) {
            ctx.drawText(font, text, -w / 2 + o[0], o[1], 0x55FF6A8A, false);
        }
        ctx.drawText(font, text, -w / 2, 0, 0xFFFFE3EC, false);
        m.pop();
    }
}
