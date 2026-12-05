package io.github.efkrdnz.blockphone.client.camera;

import io.github.efkrdnz.blockphone.client.flashlight.Flashlight;
import io.github.efkrdnz.blockphone.client.photo.PhotoDrawing;
import io.github.efkrdnz.blockphone.client.photo.PhotoTexture;
import io.github.efkrdnz.blockphone.client.photo.PhotoTextures;
import io.github.efkrdnz.blockphone.client.video.FFmpeg;
import io.github.efkrdnz.blockphone.client.video.VideoRecorder;
import io.github.efkrdnz.blockphone.client.video.VideoSettings;
import io.github.efkrdnz.blockphone.client.video.VideoStorage;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

/** The viewfinder drawn over the world while the camera is active. */
final class CameraHud {
    private static final int WHITE = 0xFFFFFFFF;
    private static final int SHADOW = 0xFF000000;
    private static final int BAR = 0x99000000;
    private static final int ACCENT = 0xFFFFD84A;
    private static final int RED = 0xFFE03A3A;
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
        if (CameraMode.isVideoMode()) {
            // Shade what the video leaves out, and frame what it keeps.
            VideoRecorder.Shape shape = VideoSettings.shape();
            int cropW = Math.min(width, height * shape.ratioW / shape.ratioH);
            int cropH = Math.min(height, width * shape.ratioH / shape.ratioW);
            int x0 = (width - cropW) / 2;
            int y0 = (height - cropH) / 2;
            ctx.fill(0, 0, x0, height, 0xA0000000);
            ctx.fill(x0 + cropW, 0, width, height, 0xA0000000);
            ctx.fill(x0, 0, x0 + cropW, y0, 0xA0000000);
            ctx.fill(x0, y0 + cropH, x0 + cropW, height, 0xA0000000);
            drawCorners(ctx, x0 + 6, Math.max(y0, 13) + 6, x0 + cropW - 6, Math.min(y0 + cropH, bottom) - 6);
        } else {
            drawCorners(ctx, MARGIN, MARGIN + 6, width - MARGIN, bottom - MARGIN);
        }
        drawFocus(ctx, width / 2, (MARGIN + 6 + bottom - MARGIN) / 2);
        drawTopLine(ctx, font, width);
        if (CameraMode.isVideoMode()) {
            drawMic(ctx, font);
        }
        drawFlash(ctx, font, width);
        drawZoomBar(ctx, width, height);
        drawLastPhoto(ctx, width, bottom);
        drawHints(ctx, font, client, width, height);

        long now = Util.getMeasuringTimeMs();
        Text message = null;
        int color = ACCENT;
        if (CameraMode.savedMessageUntil > now) {
            message = Text.translatable("message.blockphone.photo_saved");
        } else if (CameraMode.notice != null && CameraMode.noticeUntil > now) {
            message = CameraMode.notice;
        } else if (CameraMode.savingVideo) {
            message = Text.translatable("camera.blockphone.saving_video");
            color = WHITE;
        } else if (CameraMode.isVideoMode()) {
            switch (FFmpeg.state()) {
                case UNKNOWN, CHECKING -> message = Text.translatable("camera.blockphone.ffmpeg.checking");
                case DOWNLOADING -> message = Text.translatable("camera.blockphone.ffmpeg.downloading",
                        Math.round(FFmpeg.progress() * 100));
                case FAILED -> {
                    message = Text.translatable("camera.blockphone.ffmpeg.failed", String.valueOf(FFmpeg.problem()));
                    color = 0xFFFF8080;
                }
                case READY -> {
                }
            }
            if (message != null && color == ACCENT) {
                color = WHITE;
            }
        }
        if (message != null) {
            List<OrderedText> lines = font.wrapLines(message, Math.min(width - 40, 260));
            int y = bottom - MARGIN - 14 - (lines.size() - 1) * 10;
            int w = lines.stream().mapToInt(font::getWidth).max().orElse(0);
            int x = (width - w) / 2;
            ctx.fill(x - 4, y - 3, x + w + 4, y + lines.size() * 10 + 1, BAR);
            for (OrderedText line : lines) {
                ctx.drawText(font, line, (width - font.getWidth(line)) / 2, y, color, false);
                y += 10;
            }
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
        Text mode;
        if (CameraMode.isVideoMode()) {
            VideoRecorder.Shape shape = VideoSettings.shape();
            mode = Text.translatable(CameraMode.isSelfie() ? "camera.blockphone.video_selfie" : "camera.blockphone.video",
                    shape.ratioW + ":" + shape.ratioH);
        } else {
            mode = Text.translatable(CameraMode.isSelfie() ? "camera.blockphone.selfie" : "camera.blockphone.photo");
        }
        VideoRecorder recorder = CameraMode.recorder;
        // Red dot before the mode; it blinks while filming.
        boolean blink = recorder != null && (Util.getMeasuringTimeMs() / 500) % 2 == 1;
        if (!blink) {
            ctx.fill(5, 4, 9, 8, RED);
        }
        ctx.drawText(font, mode, 12, 3, WHITE, false);

        if (recorder != null) {
            Text time = Text.literal(VideoStorage.formatTime(recorder.elapsedMs() / 1000.0 - 0.49) + " / "
                    + VideoStorage.formatTime(VideoRecorder.MAX_MS / 1000.0));
            int tw = font.getWidth(time);
            ctx.fill((width - tw) / 2 - 4, 0, (width + tw) / 2 + 4, 13, 0xFFB02020);
            ctx.drawText(font, time, (width - tw) / 2, 3, WHITE, false);
        } else {
            Text zoom = Text.literal(String.format("%.1fx", CameraMode.zoom()));
            ctx.drawText(font, zoom, (width - font.getWidth(zoom)) / 2, 3, CameraMode.zoom() > 1.0F ? ACCENT : WHITE, false);
        }

        Text filter = Text.translatable("camera.blockphone.filter", CameraMode.filter().displayName());
        ctx.drawText(font, filter, width - font.getWidth(filter) - 5, 3, WHITE, false);
    }

    /** Under the filter: the flash's setting, yellow when it will go off (or is lighting the video). */
    private static void drawFlash(DrawContext ctx, TextRenderer font, int width) {
        VideoSettings.Flash flash = VideoSettings.flash();
        Text label = Text.translatable("camera.blockphone.flash_label." + flash.key);
        boolean fires = CameraMode.isRecording() ? Flashlight.shining() : CameraMode.flashFires();
        int w = font.getWidth(label) + 16;
        int x = width - 3 - w;
        ctx.fill(x, 16, width - 3, 28, BAR);
        int color = fires ? 0xFFFFE060 : flash == VideoSettings.Flash.OFF ? 0xFFA0A0A0 : WHITE;
        // A little lightning bolt.
        ctx.fill(x + 6, 18, x + 8, 21, color);
        ctx.fill(x + 4, 21, x + 9, 22, color);
        ctx.fill(x + 5, 22, x + 7, 26, color);
        ctx.drawText(font, label, x + 12, 18, color, false);
    }

    /** Under the mode: whether the microphone is on, with a level meter while filming. */
    private static void drawMic(DrawContext ctx, TextRenderer font) {
        VideoSettings.Sound sound = VideoSettings.sound();
        VideoRecorder recorder = CameraMode.recorder;
        boolean game = recorder != null ? recorder.hasGameSound() : sound.game();
        boolean mic = recorder != null ? recorder.hasMic() : sound.mic();
        String key = game && mic ? "game_and_mic" : game ? "game" : mic ? "mic" : "none";
        Text label = Text.translatable("camera.blockphone.sound_label." + key);
        boolean on = game || mic;
        int w = font.getWidth(label) + (on ? 26 : 8);
        ctx.fill(3, 16, 3 + w, 28, BAR);
        ctx.drawText(font, label, 7, 18, on ? WHITE : 0xFFA0A0A0, false);
        if (on) {
            int mx = 7 + font.getWidth(label) + 4;
            ctx.fill(mx, 20, mx + 16, 24, 0xFF404040);
            if (recorder != null) {
                float level = (float) Math.sqrt(Math.max(recorder.micLevel(), recorder.gameLevel()));
                int lw = Math.round(16 * Math.min(1, level));
                ctx.fill(mx, 20, mx + lw, 24, level > 0.9F ? RED : 0xFF60E060);
            }
        }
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
        boolean video = CameraMode.isVideoMode();
        String shoot = !video ? "camera.blockphone.hint.shoot"
                : CameraMode.isRecording() ? "camera.blockphone.hint.stop" : "camera.blockphone.hint.record";
        hints.add(hint(client.options.attackKey.getBoundKeyLocalizedText(), shoot));
        hints.add(hint(Text.translatable("camera.blockphone.key.scroll"), "camera.blockphone.hint.zoom"));
        hints.add(hint(CameraMode.modeKey.getBoundKeyLocalizedText(), "camera.blockphone.hint.mode"));
        if (video) {
            hints.add(hint(CameraMode.micKey.getBoundKeyLocalizedText(), "camera.blockphone.hint.sound"));
        }
        hints.add(hint(CameraMode.flashKey.getBoundKeyLocalizedText(), "camera.blockphone.hint.flash"));
        hints.add(hint(CameraMode.selfieKey.getBoundKeyLocalizedText(), "camera.blockphone.hint.selfie"));
        hints.add(hint(CameraMode.filterKey.getBoundKeyLocalizedText(), "camera.blockphone.hint.filter"));
        hints.add(hint(CameraMode.galleryKey.getBoundKeyLocalizedText(), "camera.blockphone.hint.gallery"));
        hints.add(hint(Text.translatable("camera.blockphone.key.escape"), "camera.blockphone.hint.back"));

        int gap = 10;
        int total = hints.stream().mapToInt(font::getWidth).sum() + gap * (hints.size() - 1);
        List<List<Text>> rows = total <= width - 8
                ? List.of(hints)
                : List.of(hints.subList(0, hints.size() / 2), hints.subList(hints.size() / 2, hints.size()));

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
