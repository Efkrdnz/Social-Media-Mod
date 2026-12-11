package io.github.efkrdnz.blockphone.client.camera;

import io.github.efkrdnz.blockphone.client.api.PhoneLens;
import io.github.efkrdnz.blockphone.client.video.VideoSettings;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

/**
 * The Camera app's screen, drawn in the phone's own pixels: the same picture on the phone in
 * hand and on the big phone (which scales it up and makes its buttons clickable).
 */
final class CameraLayout {
    private static final float[] ZOOMS = {1.0F, 2.0F, 4.0F};
    private static final int BAR = 22;

    /** A button, in phone pixels. */
    record Hit(float x1, float y1, float x2, float y2, Runnable action) {
        boolean contains(double x, double y) {
            return x >= x1 && x < x2 && y >= y1 && y < y2;
        }
    }

    private CameraLayout() {
    }

    /**
     * Draws the camera over a {@code width} by {@code height} phone-pixel area.
     *
     * @param hits   the buttons are added here, or null when nothing can be clicked
     * @param inHand shows the key hints of the phone in hand
     */
    static void paint(DrawContext ctx, int width, int height, boolean pressed, boolean inHand, @Nullable List<Hit> hits) {
        TextRenderer font = MinecraftClient.getInstance().textRenderer;
        PhoneLens.draw(ctx, 0, 0, width, height, false);
        int tint = CameraMode.filter().previewTint();
        if (tint != 0) {
            ctx.fill(0, 0, width, height, tint);
        }

        // Top: mode, then the time while filming or the zoom.
        ctx.fill(0, 0, width, 7, CameraDrawing.BAR);
        if (CameraDrawing.recordDot()) {
            ctx.fill(2, 2, 5, 5, CameraDrawing.RED);
        }
        small(ctx, font, CameraDrawing.modeLabel(), 7, 2, CameraDrawing.WHITE);
        Text time = CameraDrawing.recordingTime();
        if (time != null) {
            float tw = font.getWidth(time) / 2F;
            ctx.fill((int) (width - tw - 4), 0, width, 7, 0xFFB02020);
            small(ctx, font, time, width - tw - 2, 2, CameraDrawing.WHITE);
        } else {
            Text zoom = CameraDrawing.zoomLabel();
            small(ctx, font, zoom, width - font.getWidth(zoom) / 2F - 3, 2,
                    CameraMode.zoom() > 1.01F ? CameraDrawing.ACCENT : CameraDrawing.WHITE);
        }

        // Settings: flash, filter, shape and (for video) sound.
        float x = 2;
        float y = 9;
        x = chip(ctx, font, x, y, Text.translatable("camera.blockphone.flash_label." + VideoSettings.flash().key),
                CameraDrawing.flashColor(), true, CameraMode::nextFlash, hits) + 2;
        x = chip(ctx, font, x, y, CameraMode.filter().displayName(),
                tint != 0 ? CameraDrawing.ACCENT : CameraDrawing.WHITE, false, CameraMode::nextFilter, hits) + 2;
        x = chip(ctx, font, x, y, Text.literal(CameraMode.isWide() ? "16:9" : "9:16"),
                CameraMode.isRecording() ? CameraDrawing.GREY : CameraDrawing.WHITE, false, CameraMode::rotate, hits) + 2;
        if (CameraMode.isVideoMode()) {
            VideoSettings.Sound sound = VideoSettings.sound();
            String key = sound.game() && sound.mic() ? "game_and_mic" : sound.game() ? "game" : sound.mic() ? "mic" : "none";
            Text label = Text.translatable("camera.blockphone.sound_label." + key);
            if (x + font.getWidth(label) / 2F + 4 > width) {
                x = 2;
                y += 8;
            }
            chip(ctx, font, x, y, label, CameraMode.isRecording() ? CameraDrawing.GREY : CameraDrawing.WHITE,
                    false, CameraMode::nextSound, hits);
        }

        int barTop = height - BAR;
        // Zoom buttons just above the bar.
        if (time == null) {
            float zw = 11;
            float zx = (width - ZOOMS.length * (zw + 1)) / 2F;
            float zy = barTop - 9;
            for (float zoom : ZOOMS) {
                boolean on = Math.abs(CameraMode.zoom() - zoom) < 0.05F
                        || (zoom == ZOOMS[ZOOMS.length - 1] && CameraMode.zoom() > zoom);
                Text label = Text.literal(on ? CameraDrawing.zoomLabel().getString() : (int) zoom + "x");
                float lw = Math.max(zw, font.getWidth(label) / 2F + 3);
                fill(ctx, zx, zy, zx + lw, zy + 7, on ? 0xD0000000 : 0x80000000);
                small(ctx, font, label, zx + (lw - font.getWidth(label) / 2F) / 2F, zy + 1.5F,
                        on ? CameraDrawing.ACCENT : CameraDrawing.WHITE);
                float target = zoom;
                add(hits, zx, zy, zx + lw, zy + 7, () -> CameraMode.setZoom(target));
                zx += lw + 1;
            }
        }

        // The bar: photo or video, the last shot, the shutter, front or back camera.
        ctx.fill(0, barTop, width, height, 0xC0101014);
        float cx = width / 2F;
        Text photo = Text.translatable("camera.blockphone.tab.photo");
        Text video = Text.translatable("camera.blockphone.tab.video");
        float pw = font.getWidth(photo) / 2F;
        float vw = font.getWidth(video) / 2F;
        boolean videoMode = CameraMode.isVideoMode();
        small(ctx, font, photo, cx - 2 - pw, barTop + 1.5F, videoMode ? CameraDrawing.GREY : CameraDrawing.ACCENT);
        small(ctx, font, video, cx + 2, barTop + 1.5F, videoMode ? CameraDrawing.ACCENT : CameraDrawing.GREY);
        add(hits, cx - 3 - pw, barTop, cx - 1, barTop + 6, () -> CameraMode.setVideoMode(false));
        add(hits, cx + 1, barTop, cx + 3 + vw, barTop + 6, () -> CameraMode.setVideoMode(true));

        int sy = barTop + 14;
        int icx = Math.round(cx);
        CameraDrawing.shutter(ctx, icx, sy, 7, pressed);
        add(hits, icx - 7, sy - 7, icx + 7, sy + 7, CameraMode::shutter);
        if (CameraDrawing.lastShot(ctx, 6, sy - 5, 10)) {
            add(hits, 5, sy - 6, 17, sy + 6, () -> CameraMode.openGallery(MinecraftClient.getInstance()));
        }
        int fx = width - 11;
        CameraDrawing.circle(ctx, fx, sy, 6, 0xFF383844);
        flip(ctx, fx, sy, CameraMode.isSelfie() ? CameraDrawing.ACCENT : CameraDrawing.WHITE);
        add(hits, fx - 6, sy - 6, fx + 6, sy + 6, CameraMode::toggleSelfie);

        if (inHand) {
            Text hint = Text.translatable("camera.blockphone.hand_hint");
            float hw = font.getWidth(hint) / 2F;
            if (hw <= width - 4) {
                fill(ctx, (width - hw) / 2F - 1, y + 8, (width + hw) / 2F + 1, y + 13, 0x60000000);
                small(ctx, font, hint, (width - hw) / 2F, y + 8.5F, 0xC0FFFFFF);
            }
        }

        CameraDrawing.Message message = CameraDrawing.message();
        if (message != null) {
            List<OrderedText> lines = font.wrapLines(message.text(), (width - 8) * 2);
            float my = barTop - 12 - lines.size() * 5;
            float w = lines.stream().mapToInt(font::getWidth).max().orElse(0) / 2F;
            fill(ctx, (width - w) / 2F - 2, my - 2, (width + w) / 2F + 2, my + lines.size() * 5 + 1, CameraDrawing.BAR);
            for (OrderedText line : lines) {
                ctx.getMatrices().push();
                ctx.getMatrices().translate((width - font.getWidth(line) / 2F) / 2F, my, 0);
                ctx.getMatrices().scale(0.5F, 0.5F, 1);
                ctx.drawText(font, line, 0, 0, message.color(), false);
                ctx.getMatrices().pop();
                my += 5;
            }
        }

        int flash = CameraDrawing.shutterFlash();
        if (flash != 0) {
            ctx.fill(0, 0, width, barTop, flash);
        }
    }

    /** A small button with a half-size label; returns its right edge. */
    private static float chip(DrawContext ctx, TextRenderer font, float x, float y, Text label, int color, boolean flashIcon,
                              Runnable action, @Nullable List<Hit> hits) {
        float w = font.getWidth(label) / 2F + 3 + (flashIcon ? 4 : 0);
        fill(ctx, x, y, x + w, y + 7, 0xA0000000);
        float tx = x + 1.5F;
        if (flashIcon) {
            ctx.getMatrices().push();
            ctx.getMatrices().translate(tx, y + 1.5F, 0);
            ctx.getMatrices().scale(0.5F, 0.5F, 1);
            CameraDrawing.flashIcon(ctx, 0, 0, color);
            ctx.getMatrices().pop();
            tx += 4;
        }
        small(ctx, font, label, tx, y + 1.5F, color);
        add(hits, x, y, x + w, y + 7, action);
        return x + w;
    }

    /** Two curved arrows: front or back camera. */
    private static void flip(DrawContext ctx, int cx, int cy, int color) {
        ctx.getMatrices().push();
        ctx.getMatrices().translate(cx, cy, 0);
        ctx.getMatrices().scale(0.6F, 0.6F, 1);
        ctx.fill(-4, -4, 3, -3, color);
        ctx.fill(-5, -3, -4, 1, color);
        ctx.fill(1, -6, 2, -1, color);
        ctx.fill(2, -5, 3, -2, color);
        ctx.fill(-3, 3, 4, 4, color);
        ctx.fill(4, -1, 5, 3, color);
        ctx.fill(-2, 1, -1, 6, color);
        ctx.fill(-3, 2, -2, 5, color);
        ctx.getMatrices().pop();
    }

    private static void add(@Nullable List<Hit> hits, float x1, float y1, float x2, float y2, Runnable action) {
        if (hits != null) {
            hits.add(new Hit(x1, y1, x2, y2, action));
        }
    }

    /** A rectangle at fractional phone pixels (they are finer on the screens it is drawn to). */
    private static void fill(DrawContext ctx, float x1, float y1, float x2, float y2, int color) {
        ctx.getMatrices().push();
        ctx.getMatrices().translate(x1, y1, 0);
        ctx.getMatrices().scale(0.5F, 0.5F, 1);
        ctx.fill(0, 0, Math.round((x2 - x1) * 2), Math.round((y2 - y1) * 2), color);
        ctx.getMatrices().pop();
    }

    /** Text at half size: four phone pixels tall. */
    static void small(DrawContext ctx, TextRenderer font, Text text, float x, float y, int color) {
        ctx.getMatrices().push();
        ctx.getMatrices().translate(x, y, 0);
        ctx.getMatrices().scale(0.5F, 0.5F, 1);
        ctx.drawText(font, text, 0, 0, color, false);
        ctx.getMatrices().pop();
    }
}
