package io.github.efkrdnz.blocktech.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

/**
 * What the game view is showing while a camera feed is open: the world is drawn from the
 * camera's lens instead of the player's eyes. The view follows a stand-in entity that only
 * exists on this client, so the hand and hotbar step aside and (with WorldRendererMixin) the
 * player's own body shows up if they walk into the shot.
 */
public final class CameraFeed {
    /** The camera being watched, or null when the game shows the player's own view. */
    @Nullable
    private static BlockPos watching;
    private static Vec3d lens = Vec3d.ZERO;
    private static float yaw;
    private static float pitch;
    private static float zoom = 1;
    @Nullable
    private static Entity eye;
    private static boolean hudWasHidden;

    private CameraFeed() {
    }

    public static boolean active() {
        return watching != null;
    }

    @Nullable
    public static BlockPos watching() {
        return watching;
    }

    public static Vec3d lens() {
        return lens;
    }

    public static float yaw() {
        return yaw;
    }

    public static float pitch() {
        return pitch;
    }

    public static float zoom() {
        return zoom;
    }

    /** Shows the world from this camera. Call every frame the feed is up. */
    public static void show(BlockPos camera, Vec3d lensPos, float lensYaw, float lensPitch, float lensZoom) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) {
            stop();
            return;
        }
        if (watching == null) {
            hudWasHidden = client.options.hudHidden;
        }
        if (eye == null || eye.getWorld() != client.world) {
            eye = EntityType.MARKER.create(client.world);
        }
        watching = camera;
        lens = lensPos;
        yaw = lensYaw;
        pitch = lensPitch;
        zoom = lensZoom;
        // Keeps chunk culling and sound centred on the camera; the exact pose is set by CameraMixin.
        eye.setPosition(lensPos);
        eye.prevX = lensPos.x;
        eye.prevY = lensPos.y;
        eye.prevZ = lensPos.z;
        eye.setYaw(lensYaw);
        eye.setPitch(lensPitch);
        eye.prevYaw = lensYaw;
        eye.prevPitch = lensPitch;
        // Hides the hand, the hotbar and the crosshair.
        client.options.hudHidden = true;
        client.gameRenderer.setBlockOutlineEnabled(false);
        if (client.getCameraEntity() != eye) {
            client.setCameraEntity(eye);
        }
    }

    /** Back to the player's own eyes. Safe to call when no feed is up. */
    public static void stop() {
        if (watching == null) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        watching = null;
        zoom = 1;
        client.options.hudHidden = hudWasHidden;
        client.gameRenderer.setBlockOutlineEnabled(true);
        if (client.player != null && client.getCameraEntity() == eye) {
            client.setCameraEntity(client.player);
        }
        eye = null;
    }

    /** Puts the view back if the feed screen went away without saying so. */
    static void tick(MinecraftClient client) {
        if (watching != null && !(client.currentScreen instanceof CameraFeedScreen)) {
            stop();
        }
    }
}
