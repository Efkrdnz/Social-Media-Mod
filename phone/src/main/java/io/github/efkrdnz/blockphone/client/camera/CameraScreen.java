package io.github.efkrdnz.blockphone.client.camera;

import io.github.efkrdnz.blockphone.client.api.PhoneLens;
import io.github.efkrdnz.blockphone.client.handheld.HandheldPhone;
import io.github.efkrdnz.blockphone.client.screen.PhoneScreen;
import io.github.efkrdnz.blockphone.client.screen.PhoneSounds;
import io.github.efkrdnz.blockphone.client.video.VideoSettings;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * The Camera app on the big phone: the live viewfinder with a button for every setting
 * (flash, filter, sound, upright or sideways, front or back camera, zoom, photo or video)
 * and the shutter. Closing it goes back to the camera on the phone in hand, if it is held.
 */
public class CameraScreen extends PhoneScreen {
    private static final float[] ZOOMS = {1.0F, 2.0F, 4.0F};
    private static final int CONTROLS = 40;

    private record Hit(int x1, int y1, int x2, int y2, Runnable action) {
        boolean contains(double x, double y) {
            return x >= x1 && x < x2 && y >= y1 && y < y2;
        }
    }

    private final List<Hit> hits = new ArrayList<>();
    private int pressedTicks;

    public CameraScreen(Screen parent) {
        super(Text.translatable("app.blockphone.camera"), parent);
    }

    @Override
    public void tick() {
        CameraMode.keepOpen();
        if (pressedTicks > 0) {
            pressedTicks--;
        }
    }

    @Override
    protected void init() {
        super.init();
        CameraMode.keepOpen();
    }

    @Override
    protected void renderScreenBackground(DrawContext ctx) {
        ctx.fill(frame.screenLeft(), frame.screenTop(), frame.screenRight(), frame.screenBottom(), 0xFF000000);
    }

    @Override
    protected void renderContent(DrawContext ctx, int mouseX, int mouseY, float delta) {
        hits.clear();
        int left = frame.screenLeft();
        int right = frame.screenRight();
        int width = frame.screenWidth();
        int top = frame.contentTop();
        int bottom = frame.screenBottom();
        int previewBottom = bottom - CONTROLS;

        // The viewfinder, showing exactly what the photo or video keeps.
        PhoneLens.draw(ctx, left, top, width, previewBottom - top, false);
        int tint = CameraMode.filter().previewTint();
        if (tint != 0) {
            ctx.fill(left, top, right, previewBottom, tint);
        }

        // Settings along the top.
        int y = top + 2;
        int x = left + 2;
        x = chip(ctx, x, y, Text.translatable("camera.blockphone.flash_label." + VideoSettings.flash().key),
                CameraDrawing.flashColor(), true, CameraMode::nextFlash, mouseX, mouseY);
        x = chip(ctx, x, y, CameraMode.filter().displayName(), CameraMode.filter().previewTint() != 0 ? CameraDrawing.ACCENT : CameraDrawing.WHITE,
                false, CameraMode::nextFilter, mouseX, mouseY);
        Text shape = Text.literal(CameraMode.isWide() ? "16:9" : "9:16");
        chip(ctx, x, y, shape, CameraMode.isRecording() ? CameraDrawing.GREY : CameraDrawing.WHITE, false, CameraMode::rotate, mouseX, mouseY);
        if (CameraMode.isVideoMode()) {
            VideoSettings.Sound sound = VideoSettings.sound();
            String key = sound.game() && sound.mic() ? "game_and_mic" : sound.game() ? "game" : sound.mic() ? "mic" : "none";
            chip(ctx, left + 2, y + 13, Text.translatable("camera.blockphone.sound_label." + key),
                    CameraMode.isRecording() ? CameraDrawing.GREY : CameraDrawing.WHITE, false, CameraMode::nextSound, mouseX, mouseY);
        }
        Text time = CameraDrawing.recordingTime();
        if (time != null) {
            int tw = textRenderer.getWidth(time);
            int ty = previewBottom - 14;
            ctx.fill(left + (width - tw) / 2 - 3, ty - 2, left + (width + tw) / 2 + 3, ty + 9, 0xFFB02020);
            ctx.drawText(textRenderer, time, left + (width - tw) / 2, ty, CameraDrawing.WHITE, false);
        }

        // Zoom buttons, just above the controls.
        if (time == null) {
            int zw = 18;
            int zx = left + (width - ZOOMS.length * (zw + 2)) / 2;
            int zy = previewBottom - 14;
            for (float zoom : ZOOMS) {
                boolean on = Math.abs(CameraMode.zoom() - zoom) < 0.05F
                        || (zoom == ZOOMS[ZOOMS.length - 1] && CameraMode.zoom() > zoom);
                Text label = Text.literal(on ? CameraDrawing.zoomLabel().getString() : (int) zoom + "x");
                int lw = Math.max(zw, textRenderer.getWidth(label) + 4);
                ctx.fill(zx, zy, zx + lw, zy + 11, on ? 0xD0000000 : 0x80000000);
                ctx.drawText(textRenderer, label, zx + (lw - textRenderer.getWidth(label)) / 2, zy + 2,
                        on ? CameraDrawing.ACCENT : CameraDrawing.WHITE, false);
                float target = zoom;
                hits.add(new Hit(zx, zy, zx + lw, zy + 11, () -> CameraMode.setZoom(target)));
                zx += lw + 2;
            }
        }

        CameraDrawing.Message message = CameraDrawing.message();
        if (message != null) {
            List<OrderedText> lines = textRenderer.wrapLines(message.text(), width - 10);
            int my = previewBottom - 20 - lines.size() * 10;
            int w = lines.stream().mapToInt(textRenderer::getWidth).max().orElse(0);
            ctx.fill(left + (width - w) / 2 - 3, my - 2, left + (width + w) / 2 + 3, my + lines.size() * 10, CameraDrawing.BAR);
            for (OrderedText line : lines) {
                ctx.drawText(textRenderer, line, left + (width - textRenderer.getWidth(line)) / 2, my, message.color(), false);
                my += 10;
            }
        }

        // The controls: photo or video, the last shot, the shutter, front or back camera.
        ctx.fill(left, previewBottom, right, bottom, 0xFF101014);
        int cx = left + width / 2;
        Text photo = Text.translatable("camera.blockphone.tab.photo");
        Text video = Text.translatable("camera.blockphone.tab.video");
        int pw = textRenderer.getWidth(photo);
        int vw = textRenderer.getWidth(video);
        int ty = previewBottom + 2;
        boolean videoMode = CameraMode.isVideoMode();
        ctx.drawText(textRenderer, photo, cx - 4 - pw, ty, videoMode ? CameraDrawing.GREY : CameraDrawing.ACCENT, false);
        ctx.drawText(textRenderer, video, cx + 4, ty, videoMode ? CameraDrawing.ACCENT : CameraDrawing.GREY, false);
        hits.add(new Hit(cx - 6 - pw, ty - 1, cx - 2, ty + 9, () -> CameraMode.setVideoMode(false)));
        hits.add(new Hit(cx + 2, ty - 1, cx + 6 + vw, ty + 9, () -> CameraMode.setVideoMode(true)));

        int sy = bottom - 14;
        int r = 11;
        CameraDrawing.shutter(ctx, cx, sy, r, pressedTicks > 0);
        hits.add(new Hit(cx - r, sy - r, cx + r, sy + r, this::shoot));

        int thumb = 18;
        int thx = left + 10;
        if (CameraDrawing.lastShot(ctx, thx, sy - thumb / 2, thumb)) {
            hits.add(new Hit(thx, sy - thumb / 2, thx + thumb, sy + thumb / 2, () -> CameraMode.openGallery(client)));
        }

        int fx = right - 18;
        boolean overFlip = (mouseX - fx) * (mouseX - fx) + (mouseY - sy) * (mouseY - sy) <= 81;
        CameraDrawing.circle(ctx, fx, sy, 9, overFlip ? 0xFF505060 : 0xFF383844);
        drawFlip(ctx, fx, sy, CameraMode.isSelfie() ? CameraDrawing.ACCENT : CameraDrawing.WHITE);
        hits.add(new Hit(fx - 9, sy - 9, fx + 9, sy + 9, CameraMode::toggleSelfie));

        int flash = CameraDrawing.shutterFlash();
        if (flash != 0) {
            ctx.fill(left, top, right, previewBottom, flash);
        }
    }

    /** A small button with a label; returns where the next one goes. */
    private int chip(DrawContext ctx, int x, int y, Text label, int color, boolean flashIcon, Runnable action, int mouseX, int mouseY) {
        int w = textRenderer.getWidth(label) + 6 + (flashIcon ? 8 : 0);
        boolean hover = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + 11;
        ctx.fill(x, y, x + w, y + 11, hover ? 0xD0303040 : 0xA0000000);
        int tx = x + 3;
        if (flashIcon) {
            CameraDrawing.flashIcon(ctx, tx, y + 2, color);
            tx += 8;
        }
        ctx.drawText(textRenderer, label, tx, y + 2, color, false);
        hits.add(new Hit(x, y, x + w, y + 11, action));
        return x + w + 2;
    }

    /** Two curved arrows: switch between the front and back cameras. */
    private static void drawFlip(DrawContext ctx, int cx, int cy, int color) {
        ctx.fill(cx - 4, cy - 4, cx + 3, cy - 3, color);
        ctx.fill(cx - 5, cy - 3, cx - 4, cy + 1, color);
        ctx.fill(cx + 1, cy - 6, cx + 2, cy - 1, color);
        ctx.fill(cx + 2, cy - 5, cx + 3, cy - 2, color);
        ctx.fill(cx - 3, cy + 3, cx + 4, cy + 4, color);
        ctx.fill(cx + 4, cy - 1, cx + 5, cy + 3, color);
        ctx.fill(cx - 2, cy + 1, cx - 1, cy + 6, color);
        ctx.fill(cx - 3, cy + 2, cx - 2, cy + 5, color);
    }

    /** Back to the game when the camera is up on the phone in hand, else back to the phone. */
    @Override
    public void close() {
        if (client != null && HandheldPhone.view() instanceof CameraHandheldView
                && HandheldPhone.isHolding(client.player)) {
            client.setScreen(null);
        } else {
            super.close();
        }
    }

    private void shoot() {
        CameraMode.shutter();
        pressedTicks = 3;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (Hit hit : hits) {
                if (hit.contains(mouseX, mouseY)) {
                    PhoneSounds.click();
                    hit.action().run();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        if (vertical > 0) {
            CameraMode.zoomIn();
        } else if (vertical < 0) {
            CameraMode.zoomOut();
        }
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_SPACE || keyCode == GLFW.GLFW_KEY_ENTER) {
            shoot();
            return true;
        }
        if (CameraMode.selfieKey.matchesKey(keyCode, scanCode)) {
            CameraMode.toggleSelfie();
        } else if (CameraMode.filterKey.matchesKey(keyCode, scanCode)) {
            CameraMode.nextFilter();
        } else if (CameraMode.modeKey.matchesKey(keyCode, scanCode)) {
            CameraMode.setVideoMode(!CameraMode.isVideoMode());
        } else if (CameraMode.flashKey.matchesKey(keyCode, scanCode)) {
            CameraMode.nextFlash();
        } else if (CameraMode.micKey.matchesKey(keyCode, scanCode)) {
            CameraMode.nextSound();
        } else if (CameraMode.rotateKey.matchesKey(keyCode, scanCode)) {
            CameraMode.rotate();
        } else if (CameraMode.galleryKey.matchesKey(keyCode, scanCode)) {
            CameraMode.openGallery(client);
        } else {
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
        return true;
    }
}
