package io.github.efkrdnz.blockphone.client.screen;

import io.github.efkrdnz.blockphone.client.flashlight.Flashlight;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

/** Top bar of the phone screen: in-game time on the left, battery on the right. */
public final class StatusBar {
    private static final int BACKGROUND = 0x66000000;
    private static final int TEXT = 0xFFFFFFFF;

    private StatusBar() {
    }

    public static void draw(DrawContext ctx, TextRenderer textRenderer, PhoneFrame frame) {
        int top = frame.screenTop();
        ctx.fill(frame.screenLeft(), top, frame.screenRight(), top + PhoneFrame.STATUS_BAR, BACKGROUND);
        ctx.drawText(textRenderer, gameTime(), frame.screenLeft() + 3, top + 2, TEXT, false);

        // Battery: always full until batteries are implemented.
        int bx = frame.screenRight() - 15;
        if (Flashlight.shining()) {
            drawTorch(ctx, bx - 7, top + 2);
        }
        int by = top + 3;
        ctx.fill(bx, by, bx + 11, by + 6, TEXT);
        ctx.fill(bx + 11, by + 2, bx + 12, by + 4, TEXT);
        ctx.fill(bx + 1, by + 1, bx + 10, by + 5, 0xFF000000);
        ctx.fill(bx + 2, by + 2, bx + 9, by + 4, 0xFF5BD75B);
    }

    /** A little lit torch, while the flashlight is on. */
    static void drawTorch(DrawContext ctx, int x, int y) {
        ctx.fill(x, y, x + 5, y + 2, 0xFFFFE680);
        ctx.fill(x + 1, y + 2, x + 4, y + 3, TEXT);
        ctx.fill(x + 2, y + 3, x + 3, y + 7, TEXT);
    }

    /** The world's time of day as HH:MM, where tick 0 is 06:00. */
    private static String gameTime() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) {
            return "--:--";
        }
        long ticks = Math.floorMod(client.world.getTimeOfDay(), 24000L);
        long hours = (ticks / 1000 + 6) % 24;
        long minutes = (ticks % 1000) * 60 / 1000;
        return String.format("%02d:%02d", hours, minutes);
    }
}
