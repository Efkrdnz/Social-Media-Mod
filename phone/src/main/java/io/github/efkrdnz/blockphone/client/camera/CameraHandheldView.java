package io.github.efkrdnz.blockphone.client.camera;

import io.github.efkrdnz.blockphone.client.api.LiveHandheldView;
import io.github.efkrdnz.blockphone.client.api.PhoneLens;
import io.github.efkrdnz.blockphone.client.api.PhoneNav;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

/**
 * The camera on the phone in hand: a live viewfinder, while the player walks, looks around
 * and uses the other hand as normal. Enter takes the photo (or starts and stops filming), up
 * and down zoom, left and right switch between photo and video. Right-click opens the big
 * camera, with a button for every setting.
 */
public final class CameraHandheldView extends LiveHandheldView {
    private int pressedTicks;

    @Override
    public void tick() {
        CameraMode.keepOpen();
        if (pressedTicks > 0) {
            pressedTicks--;
        }
    }

    @Override
    public boolean onNavigate(PhoneNav nav) {
        switch (nav) {
            case SELECT -> {
                CameraMode.shutter();
                pressedTicks = 3;
            }
            case UP -> CameraMode.zoomIn();
            case DOWN -> CameraMode.zoomOut();
            case LEFT, RIGHT -> CameraMode.setVideoMode(!CameraMode.isVideoMode());
            case BACK -> {
                return false; // Closes the camera, saving any video.
            }
        }
        return true;
    }

    @Override
    public boolean landscape() {
        return CameraMode.isWide();
    }

    @Override
    public @Nullable Screen openFullScreen(Screen home) {
        return new CameraScreen(home);
    }

    @Override
    public void paint(DrawContext ctx, int width, int height) {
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
            int tw = font.getWidth(time) / 2;
            ctx.fill(width - tw - 4, 0, width, 7, 0xFFB02020);
            small(ctx, font, time, width - tw - 2, 2, CameraDrawing.WHITE);
        } else {
            Text zoom = CameraDrawing.zoomLabel();
            small(ctx, font, zoom, width - font.getWidth(zoom) / 2 - 10, 2,
                    CameraMode.zoom() > 1.01F ? CameraDrawing.ACCENT : CameraDrawing.WHITE);
            CameraDrawing.flashIcon(ctx, width - 7, 0, CameraDrawing.flashColor());
        }

        // Bottom: the last shot, the shutter, and the filter's name.
        int barH = 18;
        int barTop = height - barH;
        ctx.fill(0, barTop, width, height, CameraDrawing.BAR);
        int cy = barTop + barH / 2;
        CameraDrawing.shutter(ctx, width / 2, cy, 7, pressedTicks > 0);
        CameraDrawing.lastShot(ctx, 5, cy - 5, 10);
        Text filter = CameraMode.filter().displayName();
        small(ctx, font, filter, width - 4 - font.getWidth(filter) / 2, cy - 2, CameraDrawing.WHITE);

        // A line of hints above the bar, and any message above that.
        Text hint = Text.translatable("camera.blockphone.hand_hint");
        int hw = font.getWidth(hint) / 2;
        if (hw <= width - 4) {
            small(ctx, font, hint, (width - hw) / 2, barTop - 6, 0xC0FFFFFF);
        }
        CameraDrawing.Message message = CameraDrawing.message();
        if (message != null) {
            List<OrderedText> lines = font.wrapLines(message.text(), (width - 8) * 2);
            int y = barTop - 9 - lines.size() * 5;
            int w = lines.stream().mapToInt(font::getWidth).max().orElse(0) / 2;
            ctx.fill((width - w) / 2 - 2, y - 2, (width + w) / 2 + 2, y + lines.size() * 5 + 1, CameraDrawing.BAR);
            for (OrderedText line : lines) {
                ctx.getMatrices().push();
                ctx.getMatrices().translate((width - font.getWidth(line) / 2F) / 2F, y, 0);
                ctx.getMatrices().scale(0.5F, 0.5F, 1);
                ctx.drawText(font, line, 0, 0, message.color(), false);
                ctx.getMatrices().pop();
                y += 5;
            }
        }

        int flash = CameraDrawing.shutterFlash();
        if (flash != 0) {
            ctx.fill(0, 0, width, height, flash);
        }
    }

    /** Text at half size: four phone pixels tall. */
    private static void small(DrawContext ctx, TextRenderer font, Text text, float x, float y, int color) {
        ctx.getMatrices().push();
        ctx.getMatrices().translate(x, y, 0);
        ctx.getMatrices().scale(0.5F, 0.5F, 1);
        ctx.drawText(font, text, 0, 0, color, false);
        ctx.getMatrices().pop();
    }
}
