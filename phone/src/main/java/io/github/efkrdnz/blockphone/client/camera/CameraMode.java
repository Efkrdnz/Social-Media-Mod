package io.github.efkrdnz.blockphone.client.camera;

import com.google.gson.JsonObject;
import io.github.efkrdnz.blockphone.BlockPhone;
import io.github.efkrdnz.blockphone.client.gallery.GalleryScreen;
import io.github.efkrdnz.blockphone.client.photo.PhotoFilter;
import io.github.efkrdnz.blockphone.client.photo.PhotoStorage;
import io.github.efkrdnz.blockphone.client.screen.PhoneHomeScreen;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.List;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The camera app. While it is active the player keeps moving and looking around as
 * normal, the HUD and hand are hidden and a viewfinder is drawn instead, and clicks
 * take photos instead of attacking or using items.
 *
 * <p>Mixins route the game's input, scroll, Escape key, FOV and HUD rendering here
 * while {@link #isActive()} is true.
 */
public final class CameraMode {
    public static final String KEY_CATEGORY = "key.categories.blockphone";
    static final float MIN_ZOOM = 1.0F;
    static final float MAX_ZOOM = 8.0F;
    private static final float ZOOM_STEP = 1.25F;

    static KeyBinding selfieKey;
    static KeyBinding filterKey;
    static KeyBinding galleryKey;

    private static boolean active;
    private static float zoom = MIN_ZOOM;
    private static PhotoFilter filter = PhotoFilter.NONE;
    private static boolean selfie;
    private static Perspective perspectiveBefore = Perspective.FIRST_PERSON;
    private static boolean captureNextFrame;
    static long flashStartedAt = -1L;
    static long savedMessageUntil = -1L;
    @Nullable
    static Path lastPhoto;

    private CameraMode() {
    }

    public static void init() {
        selfieKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.blockphone.camera.selfie", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, KEY_CATEGORY));
        filterKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.blockphone.camera.filter", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, KEY_CATEGORY));
        galleryKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.blockphone.camera.gallery", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, KEY_CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(CameraMode::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> exit(false)));
    }

    public static boolean isActive() {
        return active;
    }

    static float zoom() {
        return zoom;
    }

    /** What the field of view is divided by: the zoom level. */
    public static double fovDivisor() {
        return zoom;
    }

    static PhotoFilter filter() {
        return filter;
    }

    static boolean isSelfie() {
        return selfie;
    }

    /** Starts the camera. The caller closes the phone screen. */
    public static void enter() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (active || client.player == null) {
            return;
        }
        active = true;
        zoom = MIN_ZOOM;
        selfie = false;
        captureNextFrame = false;
        perspectiveBefore = client.options.getPerspective();
        setPerspective(client, Perspective.FIRST_PERSON);
        client.gameRenderer.setRenderHand(false);
        for (KeyBinding key : List.of(selfieKey, filterKey, galleryKey)) {
            drain(key);
        }
        List<Path> photos = PhotoStorage.list(PhotoStorage.photosDir());
        lastPhoto = photos.isEmpty() ? null : photos.get(0);
    }

    /**
     * Stops the camera and restores the view.
     *
     * @param backToPhone whether to show the phone's home screen afterwards
     */
    public static void exit(boolean backToPhone) {
        if (!active) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        active = false;
        captureNextFrame = false;
        setPerspective(client, perspectiveBefore);
        client.gameRenderer.setRenderHand(true);
        if (backToPhone) {
            client.setScreen(new PhoneHomeScreen());
        }
    }

    private static void tick(MinecraftClient client) {
        if (!active) {
            return;
        }
        // Any screen opening (death, chat, the phone via its key...) ends the camera.
        if (client.player == null || client.currentScreen != null) {
            exit(false);
        }
    }

    /** Replaces the game's key handling while the camera is active. */
    public static void handleInput(MinecraftClient client) {
        GameOptions options = client.options;
        boolean shoot = false;
        while (options.attackKey.wasPressed()) {
            shoot = true;
        }
        while (options.useKey.wasPressed()) {
            shoot = true;
        }
        while (selfieKey.wasPressed()) {
            selfie = !selfie;
            setPerspective(client, selfie ? Perspective.THIRD_PERSON_FRONT : Perspective.FIRST_PERSON);
        }
        while (filterKey.wasPressed()) {
            filter = filter.next();
        }
        if (galleryKey.wasPressed()) {
            drain(galleryKey);
            exit(false);
            client.setScreen(new GalleryScreen(new PhoneHomeScreen()));
            return;
        }

        // Swallow the game's own key presses (inventory, hotbar, drop...) so they do not
        // fire when the camera closes. Movement keys are held keys and keep working.
        for (KeyBinding key : options.allKeys) {
            if (!KEY_CATEGORY.equals(key.getCategory())) {
                drain(key);
            }
        }

        if (shoot && !captureNextFrame) {
            captureNextFrame = true;
            client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 1.4F, 0.8F));
        }
    }

    /** Mouse wheel while the camera is active: zoom in or out. */
    public static void onScroll(double amount) {
        if (amount > 0) {
            zoom = Math.min(MAX_ZOOM, zoom * ZOOM_STEP);
        } else if (amount < 0) {
            zoom = Math.max(MIN_ZOOM, zoom / ZOOM_STEP);
        }
    }

    /**
     * Called instead of the HUD. The frame buffer holds just the world at this point,
     * so this is where a requested photo is captured, before the viewfinder is drawn.
     */
    public static void renderHud(DrawContext ctx, RenderTickCounter tickCounter) {
        if (captureNextFrame) {
            captureNextFrame = false;
            capture(MinecraftClient.getInstance());
        }
        CameraHud.render(ctx);
    }

    private static void capture(MinecraftClient client) {
        NativeImage frame = ScreenshotRecorder.takeScreenshot(client.getFramebuffer());
        flashStartedAt = Util.getMeasuringTimeMs();
        PhotoStorage.save(frame, filter, metadata(client)).whenCompleteAsync((path, error) -> {
            if (error != null) {
                BlockPhone.LOGGER.error("Could not save photo", error);
                if (client.player != null) {
                    client.player.sendMessage(Text.translatable("message.blockphone.photo_failed"), true);
                }
                return;
            }
            lastPhoto = path;
            savedMessageUntil = Util.getMeasuringTimeMs() + 2000L;
        }, client);
    }

    private static JsonObject metadata(MinecraftClient client) {
        JsonObject json = new JsonObject();
        json.addProperty("taken", OffsetDateTime.now().toString());
        if (client.player != null && client.world != null) {
            json.addProperty("world", worldName(client));
            json.addProperty("dimension", client.world.getRegistryKey().getValue().toString());
            json.addProperty("x", client.player.getBlockX());
            json.addProperty("y", client.player.getBlockY());
            json.addProperty("z", client.player.getBlockZ());
            json.addProperty("photographer", client.player.getGameProfile().getName());
        }
        json.addProperty("filter", filter.key());
        json.addProperty("selfie", selfie);
        json.addProperty("zoom", Math.round(zoom * 10) / 10.0);
        return json;
    }

    private static String worldName(MinecraftClient client) {
        if (client.getServer() != null) {
            return client.getServer().getSaveProperties().getLevelName();
        }
        ServerInfo server = client.getCurrentServerEntry();
        return server != null ? server.name : "";
    }

    private static void setPerspective(MinecraftClient client, Perspective perspective) {
        if (client.options.getPerspective() != perspective) {
            client.options.setPerspective(perspective);
            client.worldRenderer.scheduleTerrainUpdate();
        }
    }

    private static void drain(KeyBinding key) {
        while (key.wasPressed()) {
            // Discard queued presses.
        }
    }
}
