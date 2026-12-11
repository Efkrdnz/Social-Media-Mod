package io.github.efkrdnz.maidlink.client;

import io.github.efkrdnz.blockphone.client.screen.ScrollingAppScreen;
import net.minecraft.client.gui.DrawContext;

/** Small pixel icons for the call buttons, 8×8. */
final class CallIcons {
    private static final String[] FLIP = {
            " oooo   ",
            "o    o  ",
            "o    o o",
            "o   ooo ",
            " ooo   o",
            "o    o  ",
            "  o  o  ",
            "   oo   "};
    private static final String[] FACE = {
            "  oooo  ",
            " o    o ",
            "o o  o o",
            "o      o",
            "o o  o o",
            " o oo o ",
            "  oooo  ",
            "        "};

    private CallIcons() {
    }

    static void flip(DrawContext ctx, int x, int y, int color) {
        ScrollingAppScreen.drawPattern(ctx, FLIP, x, y, color);
    }

    static void face(DrawContext ctx, int x, int y, int color) {
        ScrollingAppScreen.drawPattern(ctx, FACE, x, y, color);
    }
}
