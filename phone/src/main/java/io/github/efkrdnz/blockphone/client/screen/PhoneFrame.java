package io.github.efkrdnz.blockphone.client.screen;

import io.github.efkrdnz.blockphone.client.handheld.HandheldPhone;
import io.github.efkrdnz.blockphone.client.wallpaper.Wallpapers;
import net.minecraft.client.gui.DrawContext;

/**
 * Size and position of the phone on screen, plus drawing of its pixel-art body.
 * Everything is drawn with flat rectangles so it stays crisp at any GUI scale.
 *
 * <p>When the player holds the phone in first person, the phone in their hand is lifted up to
 * the face instead ({@code lifted}): its screen lands exactly on this frame's screen, so only the
 * screen is drawn here and the 3D phone and the arm holding it are the body.
 */
public record PhoneFrame(int x, int y, int width, int height, boolean lifted) {
    public static final int BEZEL = 7;
    public static final int TOP_BEZEL = 16;
    public static final int BOTTOM_BEZEL = 20;
    public static final int STATUS_BAR = 11;

    private static final int OUTLINE = 0xFF0B0B10;
    private static final int BODY = 0xFF34343F;
    private static final int BODY_LIGHT = 0xFF4C4C5A;
    private static final int BODY_DARK = 0xFF22222A;
    private static final int SCREEN_EDGE = 0xFF050508;

    /** Model of the phone in hand, in its screen pixels: the screen and the bezels around it. */
    public static final int MODEL_SCREEN_WIDTH = 90;
    public static final int MODEL_SCREEN_HEIGHT = 150;
    public static final int MODEL_TOP = 12;
    public static final int MODEL_BOTTOM = 14;

    public PhoneFrame(int x, int y, int width, int height) {
        this(x, y, width, height, false);
    }

    /**
     * The phone, as large as fits the window: the phone in hand lifted to the face when it can
     * be, else a flat phone keeping a 3:5 shape.
     */
    public static PhoneFrame centered(int screenWidth, int screenHeight) {
        if (HandheldPhone.canLift()) {
            return lifted(screenWidth, screenHeight);
        }
        int height = Math.max(120, Math.min(260, screenHeight - 12));
        int width = height * 3 / 5;
        return new PhoneFrame((screenWidth - width) / 2, (screenHeight - height) / 2, width, height);
    }

    /**
     * Where the phone in hand ends up when lifted: its screen exactly the model's 3:5, as large
     * as lets the whole phone fit the window, with the phone (not the screen) in the middle.
     */
    public static PhoneFrame lifted(int screenWidth, int screenHeight) {
        float bodyPerScreen = (MODEL_SCREEN_HEIGHT + MODEL_TOP + MODEL_BOTTOM) / (float) MODEL_SCREEN_HEIGHT;
        int screenH = (int) Math.min(224, (screenHeight - 8) / bodyPerScreen);
        screenH = Math.max(100, screenH - screenH % 5);
        int screenW = screenH * MODEL_SCREEN_WIDTH / MODEL_SCREEN_HEIGHT;
        float pixel = screenH / (float) MODEL_SCREEN_HEIGHT;
        // The bezel is deeper below the screen than above it.
        int screenTop = Math.round(screenHeight / 2F - screenH / 2F - (MODEL_BOTTOM - MODEL_TOP) / 2F * pixel);
        int screenLeft = (screenWidth - screenW) / 2;
        return new PhoneFrame(screenLeft - BEZEL, screenTop - TOP_BEZEL, screenW + 2 * BEZEL,
                screenH + TOP_BEZEL + BOTTOM_BEZEL, true);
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

        drawHomeButton(ctx, homeHovered);
    }

    /** The home button below the screen. */
    public void drawHomeButton(DrawContext ctx, boolean homeHovered) {
        int hx = homeButtonX();
        int hy = homeButtonY();
        ctx.fill(hx, hy, hx + 10, hy + 10, OUTLINE);
        ctx.fill(hx + 1, hy + 1, hx + 9, hy + 9, homeHovered ? BODY_LIGHT : BODY_DARK);
        ctx.fill(hx + 3, hy + 3, hx + 7, hy + 7, OUTLINE);
        ctx.fill(hx + 4, hy + 4, hx + 6, hy + 6, homeHovered ? BODY_LIGHT : BODY_DARK);
    }

    /** Fills the screen with the player's wallpaper. */
    public void drawWallpaper(DrawContext ctx) {
        Wallpapers.draw(ctx, screenLeft(), screenTop(), screenWidth(), screenBottom() - screenTop());
    }
}
