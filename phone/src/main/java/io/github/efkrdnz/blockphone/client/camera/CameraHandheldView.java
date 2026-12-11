package io.github.efkrdnz.blockphone.client.camera;

import io.github.efkrdnz.blockphone.client.api.LiveHandheldView;
import io.github.efkrdnz.blockphone.client.api.PhoneNav;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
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
        CameraLayout.paint(ctx, width, height, pressedTicks > 0, true, null);
    }
}
