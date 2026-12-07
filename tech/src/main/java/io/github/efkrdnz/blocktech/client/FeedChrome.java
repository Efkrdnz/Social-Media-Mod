package io.github.efkrdnz.blocktech.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.math.random.Random;

/** What every live feed shares: the phone held sideways, the viewfinder marks, static, the clock. */
public final class FeedChrome {
    static final int BEZEL = 0xFF101014;
    static final int OUTSIDE = 0xE0000000;
    public static final int GREEN = 0xFF7CFFA0;
    private static final Random NOISE = Random.create();

    private FeedChrome() {
    }

    /** The picture's place on screen: {x, y, width, height}, 16:9, leaving room for a help line. */
    public static int[] viewport(int width, int height) {
        int vw = Math.min(width - 40, (height - 64) * 16 / 9);
        int vh = vw * 9 / 16;
        return new int[]{(width - vw) / 2, (height - vh) / 2, vw, vh};
    }

    public static void bezel(DrawContext ctx, int width, int height, int vx, int vy, int vw, int vh) {
        ctx.fill(0, 0, width, vy - 8, OUTSIDE);
        ctx.fill(0, vy + vh + 8, width, height, OUTSIDE);
        ctx.fill(0, vy - 8, vx - 14, vy + vh + 8, OUTSIDE);
        ctx.fill(vx + vw + 14, vy - 8, width, vy + vh + 8, OUTSIDE);
        ctx.fill(vx - 14, vy - 8, vx + vw + 14, vy, BEZEL);
        ctx.fill(vx - 14, vy + vh, vx + vw + 14, vy + vh + 8, BEZEL);
        ctx.fill(vx - 14, vy, vx, vy + vh, BEZEL);
        ctx.fill(vx + vw, vy, vx + vw + 14, vy + vh, BEZEL);
        ctx.fill(vx - 9, vy + vh / 2 - 3, vx - 4, vy + vh / 2 + 3, 0xFF2A2A34); // front camera dot
    }

    public static void brackets(DrawContext ctx, int vx, int vy, int vw, int vh) {
        int m = 8;
        int l = 12;
        int c = 0xC0FFFFFF;
        ctx.fill(vx + m, vy + m + 14, vx + m + l, vy + m + 15, c);
        ctx.fill(vx + m, vy + m + 14, vx + m + 1, vy + m + 14 + l, c);
        ctx.fill(vx + vw - m - l, vy + m + 14, vx + vw - m, vy + m + 15, c);
        ctx.fill(vx + vw - m - 1, vy + m + 14, vx + vw - m, vy + m + 14 + l, c);
        ctx.fill(vx + m, vy + vh - m - 1, vx + m + l, vy + vh - m, c);
        ctx.fill(vx + m, vy + vh - m - l, vx + m + 1, vy + vh - m, c);
        ctx.fill(vx + vw - m - l, vy + vh - m - 1, vx + vw - m, vy + vh - m, c);
        ctx.fill(vx + vw - m - 1, vy + vh - m - l, vx + vw - m, vy + vh - m, c);
    }

    public static void staticNoise(DrawContext ctx, int vx, int vy, int vw, int vh) {
        ctx.fill(vx, vy, vx + vw, vy + vh, 0xFF202024);
        int cell = 3;
        for (int y = vy; y < vy + vh; y += cell) {
            for (int x = vx; x < vx + vw; x += cell) {
                int v = NOISE.nextInt(120) + 40;
                ctx.fill(x, y, Math.min(x + cell, vx + vw), Math.min(y + cell, vy + vh), 0xFF000000 | v << 16 | v << 8 | v);
            }
        }
    }

    public static String clock(MinecraftClient client) {
        long time = client.world == null ? 0 : client.world.getTimeOfDay();
        long day = time / 24000 + 1;
        long ticks = time % 24000;
        int hours = (int) ((ticks / 1000 + 6) % 24);
        int minutes = (int) (ticks % 1000 * 60 / 1000);
        return Text.translatable("tech.blocktech.feed.clock", day, String.format("%02d:%02d", hours, minutes)).getString();
    }

    /** The record button in the top bar: a red dot, or a square while filming. Returns its x. */
    public static int recordButton(DrawContext ctx, TextRenderer font, int vx, int vy, int vw, int mouseX, int mouseY) {
        int x = vx + vw - 34;
        boolean hover = hoverRecord(vx, vy, vw, mouseX, mouseY);
        ctx.fill(x - 2, vy + 2, x + 12, vy + 12, hover ? 0x60FFFFFF : 0x30FFFFFF);
        if (MineProRecorder.recording()) {
            ctx.fill(x + 2, vy + 4, x + 8, vy + 10, 0xFFFFFFFF);
        } else {
            ctx.fill(x + 2, vy + 4, x + 8, vy + 10, 0xFFE03030);
            ctx.fill(x + 1, vy + 5, x + 9, vy + 9, 0xFFE03030);
        }
        return x;
    }

    public static boolean hoverRecord(int vx, int vy, int vw, double mouseX, double mouseY) {
        int x = vx + vw - 34;
        return mouseX >= x - 2 && mouseX < x + 12 && mouseY >= vy + 2 && mouseY < vy + 12;
    }

    /** "REC 0:42" under the LIVE sign while filming. */
    public static void recordingTime(DrawContext ctx, TextRenderer font, int vx, int vy) {
        if (MineProRecorder.recording()) {
            ctx.drawTextWithShadow(font, "REC " + MineProRecorder.clock(MineProRecorder.elapsedMs()), vx + 14, vy + 18, 0xFFFF6060);
        }
    }
}
