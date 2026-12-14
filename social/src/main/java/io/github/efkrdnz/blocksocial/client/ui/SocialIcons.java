package io.github.efkrdnz.blocksocial.client.ui;

import net.minecraft.client.gui.DrawContext;

/** Small pixel-art icons drawn from text patterns: '#' is the colour, 'o' is the outline. */
public final class SocialIcons {
    public static final String[] HEART = {
            ".oo.oo.",
            "o##o##o",
            "o#####o",
            "o#####o",
            ".o###o.",
            "..o#o..",
            "...o...",
    };
    public static final String[] HEART_EMPTY = {
            ".oo.oo.",
            "o..o..o",
            "o.....o",
            "o.....o",
            ".o...o.",
            "..o.o..",
            "...o...",
    };
    /** An arrow leaving a box: share. */
    public static final String[] SHARE = {
            "...o...",
            "..ooo..",
            ".o.o.o.",
            "...o...",
            "o..o..o",
            "o.....o",
            "ooooooo",
    };
    public static final String[] BUBBLE = {
            ".ooooo.",
            "o.....o",
            "o.....o",
            "o.....o",
            ".oo.oo.",
            "..oo...",
            "..o....",
    };
    public static final String[] INFO = {
            "..ooo..",
            ".o...o.",
            "o..o..o",
            "o.....o",
            "o..o..o",
            ".o.o.o.",
            "..ooo..",
    };
    public static final String[] TRASH = {
            "..ooo..",
            "ooooooo",
            ".o.o.o.",
            ".o.o.o.",
            ".o.o.o.",
            ".o.o.o.",
            "..ooo..",
    };
    public static final String[] PLUS = {
            "...o...",
            "...o...",
            "...o...",
            "ooooooo",
            "...o...",
            "...o...",
            "...o...",
    };
    public static final String[] PERSON = {
            "..ooo..",
            ".o###o.",
            ".o###o.",
            "..ooo..",
            ".o###o.",
            "o#####o",
            "ooooooo",
    };
    public static final String[] PENCIL = {
            ".....oo",
            "....o#o",
            "...o#o.",
            "..o#o..",
            ".o#o...",
            "oo.o...",
            "ooo....",
    };
    public static final String[] GEAR = {
            "...o...",
            ".ooooo.",
            ".o...o.",
            "oo.o.oo",
            ".o...o.",
            ".ooooo.",
            "...o...",
    };
    public static final String[] HOME = {
            "...o...",
            "..ooo..",
            ".o...o.",
            "ooooooo",
            ".o...o.",
            ".o.o.o.",
            ".ooooo.",
    };
    public static final String[] PHONE = {
            "ooo....",
            "oo.....",
            "oo.....",
            "oo.....",
            ".oo....",
            "..oo.oo",
            "...oooo",
    };
    /** A video camera, for video calls. */
    public static final String[] VIDEO = {
            ".......",
            "oooo..o",
            "o##o.oo",
            "o##ooo.",
            "o##o.oo",
            "oooo..o",
            ".......",
    };
    public static final String[] LOCK = {
            ".ooo.",
            "o...o",
            "ooooo",
            "oo.oo",
            "ooooo",
    };

    private SocialIcons() {
    }

    public static void draw(DrawContext ctx, String[] icon, int x, int y, int outline, int fill) {
        for (int row = 0; row < icon.length; row++) {
            String line = icon[row];
            for (int col = 0; col < line.length(); col++) {
                char c = line.charAt(col);
                if (c == 'o') {
                    ctx.fill(x + col, y + row, x + col + 1, y + row + 1, outline);
                } else if (c == '#') {
                    ctx.fill(x + col, y + row, x + col + 1, y + row + 1, fill);
                }
            }
        }
    }

    /** A tick box: filled with {@code color} and a tick when checked. */
    public static void checkbox(DrawContext ctx, int x, int y, boolean checked, int color) {
        ctx.fill(x, y, x + 7, y + 7, 0xFF0B0B10);
        ctx.fill(x + 1, y + 1, x + 6, y + 6, checked ? color : 0xFF2A2A34);
        if (checked) {
            ctx.fill(x + 2, y + 3, x + 3, y + 4, 0xFFFFFFFF);
            ctx.fill(x + 3, y + 4, x + 4, y + 5, 0xFFFFFFFF);
            ctx.fill(x + 4, y + 2, x + 5, y + 4, 0xFFFFFFFF);
        }
    }
}
