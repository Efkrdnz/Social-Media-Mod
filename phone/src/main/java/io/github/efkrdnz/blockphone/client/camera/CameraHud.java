package io.github.efkrdnz.blockphone.client.camera;

import io.github.efkrdnz.blockphone.client.photo.PhotoDrawing;
import io.github.efkrdnz.blockphone.client.photo.PhotoTexture;
import io.github.efkrdnz.blockphone.client.photo.PhotoTextures;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

/** The viewfinder drawn over the world while the camera is active. */
final class CameraHud {
    private static final int WHITE = 0xFFFFFFFF;
    private static final int SHADOW = 0xFF000000;
    private static final int BAR = 0x99000000;
    private static final int ACCENT = 0xFFFFD84A;
    private static final int MARGIN = 14;
    private static final int BOTTOM_BAR = 14;

    private CameraHud() {
    }

    static void render(DrawContext ctx) {
        MinecraftClient client = MinecraftClient.getInstance();
        TextRenderer font = client.textRenderer;
        int width = ctx.getScaledWindowWidth();
        int height = ctx.getScaledWindowHeight();

        int tint = CameraMode.filter().previewTint();
        if (tint != 0) {
            ctx.fill(0, 0, width, height, tint);
        }

        int bottom = height - BOTTOM_BAR;
        drawCorners(ctx, MARGIN, MARGIN + 6, width - MARGIN, bottom - MARGIN);
        drawFocus(ctx, width / 2, (MARGIN + 6 + bottom - MARGIN) / 2);
        drawTopLine(ctx, font, width);
        drawZoomBar(ctx, width, height);
        drawLastPhoto(ctx, width, bottom);
        drawHints(ctx, font, client, width, height);

        long now = Util.getMeasuringTimeMs();
        if (CameraMode.savedMessageUntil > now) {
            Text saved = Text.translatable("message.blockphone.photo_saved");
            int x = (width - font.getWidth(saved)) / 2;
            int y = bottom - MARGIN - 14;
            ctx.fill(x - 4, y - 3, x + font.getWidth(saved) + 4, y + 11, BAR);
            ctx.drawText(font, saved, x, y, ACCENT, false);
        }

        // Shutter flash: white that fades over a quarter second.
        if (CameraMode.flashStartedAt >= 0) {
            long elapsed = now - CameraMode.flashStartedAt;
            if (elapsed < 250L) {
                int alpha = (int) (220 * (1.0F - elapsed / 250.0F));
                ctx.fill(0, 0, width, height, (alpha << 24) | 0xFFFFFF);
            } else {
                CameraMode.flashStartedAt = -1L;
            }
        }
    }

    /** Pixel-art corner brackets, with a 1px shadow so they show on bright scenes. */
    private static void drawCorners(DrawContext ctx, int left, int top, int right, int bottom) {
        int len = 14;
        int t = 2;
        for (int pass = 0; pass < 2; pass++) {
            int o = pass == 0 ? 1 : 0;
            int c = pass == 0 ? SHADOW : WHITE;
            ctx.fill(left + o, top + o, left + len + o, top + t + o, c);
            ctx.fill(left + o, top + o, left + t + o, top + len + o, c);
            ctx.fill(right - len + o, top + o, right + o, top + t + o, c);
            ctx.fill(right - t + o, top + o, right + o, top + len + o, c);
            ctx.fill(left + o, bottom - t + o, left + len + o, bottom + o, c);
            ctx.fill(left + o, bottom - len + o, left + t + o, bottom + o, c);
            ctx.fill(right - len + o, bottom - t + o, right + o, bottom + o, c);
            ctx.fill(right - t + o, bottom - len + o, right + o, bottom + o, c);
        }
    }

    private static void drawFocus(DrawContext ctx, int cx, int cy) {
        for (int pass = 0; pass < 2; pass++) {
            int o = pass == 0 ? 1 : 0;
            int c = pass == 0 ? SHADOW : WHITE;
            ctx.fill(cx - 8 + o, cy - 6 + o, cx - 4 + o, cy - 5 + o, c);
            ctx.fill(cx - 8 + o, cy - 6 + o, cx - 7 + o, cy - 2 + o, c);
            ctx.fill(cx + 4 + o, cy - 6 + o, cx + 8 + o, cy - 5 + o, c);
            ctx.fill(cx + 7 + o, cy - 6 + o, cx + 8 + o, cy - 2 + o, c);
            ctx.fill(cx - 8 + o, cy + 5 + o, cx - 4 + o, cy + 6 + o, c);
            ctx.fill(cx - 8 + o, cy + 2 + o, cx - 7 + o, cy + 6 + o, c);
            ctx.fill(cx + 4 + o, cy + 5 + o, cx + 8 + o, cy + 6 + o, c);
            ctx.fill(cx + 7 + o, cy + 2 + o, cx + 8 + o, cy + 6 + o, c);
        }
    }

    /** Mode on the left, zoom in the middle, filter on the right. */
    private static void drawTopLine(DrawContext ctx, TextRenderer font, int width) {
        ctx.fill(0, 0, width, 13, BAR);
        Text mode = Text.translatable(CameraMode.isSelfie() ? "camera.blockphone.selfie" : "camera.blockphone.photo");
        // Recording-style red dot before the mode.
        ctx.fill(5, 4, 9, 8, 0xFFE03A3A);
        ctx.drawText(font, mode, 12, 3, WHITE, false);

        Text zoom = Text.literal(String.format("%.1fx", CameraMode.zoom()));
        ctx.drawText(font, zoom, (width - font.getWidth(zoom)) / 2, 3, CameraMode.zoom() > 1.0F ? ACCENT : WHITE, false);

        Text filter = Text.translatable("camera.blockphone.filter", CameraMode.filter().displayName());
        ctx.drawText(font, filter, width - font.getWidth(filter) - 5, 3, WHITE, false);
    }

    /** Vertical zoom level bar on the right edge. */
    private static void drawZoomBar(DrawContext ctx, int width, int height) {
        int barHeight = Math.min(80, height / 3);
        int x = width - 8;
        int top = (height - barHeight) / 2;
        ctx.fill(x - 1, top - 1, x + 3, top + barHeight + 1, SHADOW);
        ctx.fill(x, top, x + 2, top + barHeight, 0x80FFFFFF);
        double t = Math.log(CameraMode.zoom() / CameraMode.MIN_ZOOM) / Math.log(CameraMode.MAX_ZOOM / CameraMode.MIN_ZOOM);
        int knobY = top + barHeight - (int) Math.round(t * barHeight);
        ctx.fill(x - 2, knobY - 2, x + 4, knobY + 2, SHADOW);
        ctx.fill(x - 1, knobY - 1, x + 3, knobY + 1, ACCENT);
    }

    /** Thumbnail of the last photo taken, bottom right, like a phone camera. */
    private static void drawLastPhoto(DrawContext ctx, int width, int bottom) {
        if (CameraMode.lastPhoto == null) {
            return;
        }
        PhotoTexture thumb = PhotoTextures.thumbnail(CameraMode.lastPhoto);
        if (thumb == null) {
            return;
        }
        int size = 28;
        int x = width - MARGIN - size - 8;
        int y = bottom - MARGIN - size - 6;
        ctx.fill(x - 2, y - 2, x + size + 2, y + size + 2, WHITE);
        PhotoDrawing.drawCovered(ctx, thumb, x, y, size, size);
    }

    /** Key hints along the bottom, on two rows if one does not fit. */
    private static void drawHints(DrawContext ctx, TextRenderer font, MinecraftClient client, int width, int height) {
        List<Text> hints = new ArrayList<>();
        hints.add(hint(client.options.attackKey.getBoundKeyLocalizedText(), "camera.blockphone.hint.shoot"));
        hints.add(hint(Text.translatable("camera.blockphone.key.scroll"), "camera.blockphone.hint.zoom"));
        hints.add(hint(CameraMode.selfieKey.getBoundKeyLocalizedText(), "camera.blockphone.hint.selfie"));
        hints.add(hint(CameraMode.filterKey.getBoundKeyLocalizedText(), "camera.blockphone.hint.filter"));
        hints.add(hint(CameraMode.galleryKey.getBoundKeyLocalizedText(), "camera.blockphone.hint.gallery"));
        hints.add(hint(Text.translatable("camera.blockphone.key.escape"), "camera.blockphone.hint.back"));

        int gap = 10;
        int total = hints.stream().mapToInt(font::getWidth).sum() + gap * (hints.size() - 1);
        List<List<Text>> rows = total <= width - 8
                ? List.of(hints)
                : List.of(hints.subList(0, 3), hints.subList(3, hints.size()));

        int barTop = height - BOTTOM_BAR - (rows.size() - 1) * 10;
        ctx.fill(0, barTop, width, height, BAR);
        int y = barTop + 3;
        for (List<Text> row : rows) {
            int rowWidth = row.stream().mapToInt(font::getWidth).sum() + gap * (row.size() - 1);
            int x = (width - rowWidth) / 2;
            for (Text text : row) {
                ctx.drawText(font, text, x, y, WHITE, false);
                x += font.getWidth(text) + gap;
            }
            y += 10;
        }
    }

    private static Text hint(Text key, String action) {
        return Text.empty()
                .append(Text.literal("[").append(key).append("] ").withColor(ACCENT & 0xFFFFFF))
                .append(Text.translatable(action));
    }
}
