package io.github.efkrdnz.blockphone.client.photo;

import net.minecraft.client.gui.DrawContext;

/** Helpers to draw photo textures fitted or cropped into a box. */
public final class PhotoDrawing {
    private PhotoDrawing() {
    }

    /** Draws the whole photo as large as fits in the box, centred (letterboxed). */
    public static void drawContained(DrawContext ctx, PhotoTexture photo, int x, int y, int width, int height) {
        float scale = Math.min(width / (float) photo.width(), height / (float) photo.height());
        int w = Math.max(1, Math.round(photo.width() * scale));
        int h = Math.max(1, Math.round(photo.height() * scale));
        int dx = x + (width - w) / 2;
        int dy = y + (height - h) / 2;
        ctx.drawTexture(photo.id(), dx, dy, w, h, 0, 0, photo.width(), photo.height(), photo.width(), photo.height());
    }

    /** Fills the box with the middle of the photo, cropping what does not fit. */
    public static void drawCovered(DrawContext ctx, PhotoTexture photo, int x, int y, int width, int height) {
        float scale = Math.max(width / (float) photo.width(), height / (float) photo.height());
        int regionWidth = Math.min(photo.width(), Math.round(width / scale));
        int regionHeight = Math.min(photo.height(), Math.round(height / scale));
        int u = (photo.width() - regionWidth) / 2;
        int v = (photo.height() - regionHeight) / 2;
        ctx.drawTexture(photo.id(), x, y, width, height, u, v, regionWidth, regionHeight, photo.width(), photo.height());
    }
}
