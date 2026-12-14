package io.github.efkrdnz.blockphone.client.camera;

import io.github.efkrdnz.blockphone.client.api.LiveHandheldView;
import io.github.efkrdnz.blockphone.client.api.PhoneNav;
import io.github.efkrdnz.blockphone.client.handheld.HandheldPhone;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.jetbrains.annotations.Nullable;

/**
 * The camera on the phone in hand: a live viewfinder, while the player walks, looks around
 * and uses the other hand as normal. Left-click or Enter takes the photo (or starts and stops
 * filming), up and down zoom (smoothly, for as long as they are held), left and right switch
 * between photo and video. Right-click opens the big
 * camera, with a button for every setting.
 */
public final class CameraHandheldView extends LiveHandheldView {
    /** Zoom per tick while a zoom key is held: from 1x to 6x in about a second and a half. */
    private static final float HOLD_ZOOM = 1.06F;
    /** A zoom key held this many ticks keeps zooming. */
    private static final int HOLD_AFTER = 4;
    private int pressedTicks;
    private int upHeld;
    private int downHeld;

    @Override
    public void tick() {
        CameraMode.keepOpen();
        if (pressedTicks > 0) {
            pressedTicks--;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        boolean free = client.currentScreen == null;
        upHeld = free && HandheldPhone.key(PhoneNav.UP).isPressed() ? upHeld + 1 : 0;
        downHeld = free && HandheldPhone.key(PhoneNav.DOWN).isPressed() ? downHeld + 1 : 0;
        if (upHeld > HOLD_AFTER) {
            CameraMode.zoomBy(HOLD_ZOOM);
        } else if (downHeld > HOLD_AFTER) {
            CameraMode.zoomBy(1 / HOLD_ZOOM);
        }
    }

    /** The shutter, with the button shown pressed. */
    void pressShutter() {
        CameraMode.shutter();
        pressedTicks = 3;
    }

    @Override
    public boolean onNavigate(PhoneNav nav) {
        switch (nav) {
            case SELECT -> pressShutter();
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
