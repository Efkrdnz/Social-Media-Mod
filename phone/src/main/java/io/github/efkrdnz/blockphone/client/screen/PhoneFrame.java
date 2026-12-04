package io.github.efkrdnz.blockphone.client.screen;

import net.minecraft.client.gui.DrawContext;

/**
 * Size and position of the phone on screen, plus drawing of its pixel-art body.
 * Everything is drawn with flat rectangles so it stays crisp at any GUI scale.
 */
public record PhoneFrame(int x, int y, int width, int height) {
    public static final int BEZEL = 7;
    public static final int TOP_BEZEL = 16;
    public static final int BOTTOM_BEZEL = 20;
    public static final int STATUS_BAR = 11;

    private static final int OUTLINE = 0xFF0B0B10;
    private static final int BODY = 0xFF34343F;
    private static final int BODY_LIGHT = 0xFF4C4C5A;
    private static final int BODY_DARK = 0xFF22222A;
    private static final int SCREEN_EDGE = 0xFF050508;
    private static final int WALLPAPER_TOP = 0xFF2E4A7A;
    private static final int WALLPAPER_BOTTOM = 0xFF7A4A8C;

    /** A phone as large as fits the window, keeping a 3:5 shape. */
    public static PhoneFrame centered(int screenWidth, int screenHeight) {
        int height = Math.max(120, Math.min(260, screenHeight - 12));
        int width = height * 3 / 5;
        return new PhoneFrame((screenWidth - width) / 2, (screenHeight - height) / 2, width, height);
    }

    public int screenLeft() {
        return x + BEZEL;
    }

    public int screenRight() {
        return x + width - BEZEL;
    }

    public int screenTop() {
        return y + TOP_BEZEL;
    }

    public int screenBottom() {
        return y + height - BOTTOM_BEZEL;
    }

    public int screenWidth() {
        return screenRight() - screenLeft();
    }

    /** Top of the area below the status bar, where apps draw. */
    public int contentTop() {
        return screenTop() + STATUS_BAR;
    }

    public int homeButtonX() {
        return x + width / 2 - 5;
    }

    public int homeButtonY() {
        return screenBottom() + 5;
    }

    public boolean isOverHomeButton(double mouseX, double mouseY) {
        return mouseX >= homeButtonX() - 2 && mouseX < homeButtonX() + 12
                && mouseY >= homeButtonY() - 2 && mouseY < homeButtonY() + 12;
    }

    public void drawBody(DrawContext ctx, boolean homeHovered) {
        int x2 = x + width;
        int y2 = y + height;

        // Outline with cut corners for a rounded pixel look.
        ctx.fill(x + 2, y, x2 - 2, y2, OUTLINE);
        ctx.fill(x + 1, y + 1, x2 - 1, y2 - 1, OUTLINE);
        ctx.fill(x, y + 2, x2, y2 - 2, OUTLINE);

        // Body with a light top-left edge and a dark bottom-right edge.
        ctx.fill(x + 2, y + 1, x2 - 2, y2 - 1, BODY);
        ctx.fill(x + 1, y + 2, x2 - 1, y2 - 2, BODY);
        ctx.fill(x + 2, y + 1, x2 - 2, y + 2, BODY_LIGHT);
        ctx.fill(x + 1, y + 2, x + 2, y2 - 2, BODY_LIGHT);
        ctx.fill(x + 2, y2 - 2, x2 - 2, y2 - 1, BODY_DARK);
        ctx.fill(x2 - 2, y + 2, x2 - 1, y2 - 2, BODY_DARK);

        // Speaker slot and front camera.
        int mid = x + width / 2;
        ctx.fill(mid - 10, y + 7, mid + 10, y + 9, OUTLINE);
        ctx.fill(mid + 14, y + 6, mid + 17, y + 9, OUTLINE);
        ctx.fill(mid + 15, y + 7, mid + 16, y + 8, 0xFF2A3A6A);

        // Screen.
        ctx.fill(screenLeft() - 1, screenTop() - 1, screenRight() + 1, screenBottom() + 1, SCREEN_EDGE);

        // Home button.
        int hx = homeButtonX();
        int hy = homeButtonY();
        ctx.fill(hx, hy, hx + 10, hy + 10, OUTLINE);
        ctx.fill(hx + 1, hy + 1, hx + 9, hy + 9, homeHovered ? BODY_LIGHT : BODY_DARK);
        ctx.fill(hx + 3, hy + 3, hx + 7, hy + 7, OUTLINE);
        ctx.fill(hx + 4, hy + 4, hx + 6, hy + 6, homeHovered ? BODY_LIGHT : BODY_DARK);
    }

    /** Fills the screen with the default wallpaper: a gradient in 4-pixel bands. */
    public void drawWallpaper(DrawContext ctx) {
        int top = screenTop();
        int bottom = screenBottom();
        int span = Math.max(1, bottom - top);
        for (int band = top; band < bottom; band += 4) {
            float t = (band - top) / (float) span;
            ctx.fill(screenLeft(), band, screenRight(), Math.min(bottom, band + 4), lerpColor(WALLPAPER_TOP, WALLPAPER_BOTTOM, t));
        }
    }

    static int lerpColor(int from, int to, float t) {
        int r = (int) (((from >> 16) & 0xFF) + (((to >> 16) & 0xFF) - ((from >> 16) & 0xFF)) * t);
        int g = (int) (((from >> 8) & 0xFF) + (((to >> 8) & 0xFF) - ((from >> 8) & 0xFF)) * t);
        int b = (int) ((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }
}
