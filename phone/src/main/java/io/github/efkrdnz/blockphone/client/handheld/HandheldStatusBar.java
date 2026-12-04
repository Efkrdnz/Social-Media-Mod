package io.github.efkrdnz.blockphone.client.handheld;

import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Time and battery along the top of the phone in hand. */
final class HandheldStatusBar {
    static final int HEIGHT = 10;

    private HandheldStatusBar() {
    }

    static void draw(DrawContext ctx, int width) {
        MinecraftClient client = MinecraftClient.getInstance();
        ctx.fill(0, 0, width, HEIGHT, 0xFF000000);
        String time = "--:--";
        if (client.world != null) {
            long ticks = Math.floorMod(client.world.getTimeOfDay(), 24000L);
            time = String.format(Locale.ROOT, "%02d:%02d", (ticks / 1000 + 6) % 24, (ticks % 1000) * 60 / 1000);
        }
        ctx.drawText(client.textRenderer, time, 2, 1, 0xFFFFFFFF, false);
        int bx = width - 13;
        ctx.fill(bx, 2, bx + 10, 8, 0xFFFFFFFF);
        ctx.fill(bx + 10, 4, bx + 11, 6, 0xFFFFFFFF);
        ctx.fill(bx + 1, 3, bx + 9, 7, 0xFF000000);
        ctx.fill(bx + 2, 4, bx + 8, 6, 0xFF5BD75B);
    }
}
