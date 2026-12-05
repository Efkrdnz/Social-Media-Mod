package io.github.efkrdnz.blockphone.client.camera;

import io.github.efkrdnz.blockphone.BlockPhone;
import io.github.efkrdnz.blockphone.client.flashlight.Flashlight;
import io.github.efkrdnz.blockphone.client.gallery.GalleryScreen;
import io.github.efkrdnz.blockphone.client.photo.PhotoFilter;
import io.github.efkrdnz.blockphone.client.photo.PhotoMetadata;
import io.github.efkrdnz.blockphone.client.photo.PhotoStorage;
import io.github.efkrdnz.blockphone.client.screen.PhoneHomeScreen;
import io.github.efkrdnz.blockphone.client.video.FFmpeg;
import io.github.efkrdnz.blockphone.client.video.VideoRecorder;
import io.github.efkrdnz.blockphone.client.video.VideoSettings;
import io.github.efkrdnz.blockphone.client.video.VideoStorage;
import java.nio.file.Path;
import java.util.List;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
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
    static KeyBinding modeKey;
    static KeyBinding micKey;
    static KeyBinding flashKey;

    private static boolean active;
    private static float zoom = MIN_ZOOM;
    private static PhotoFilter filter = PhotoFilter.NONE;
    private static boolean selfie;
    private static Perspective perspectiveBefore = Perspective.FIRST_PERSON;
    private static boolean captureNextFrame;
    /** A photo waiting for its flash to light the scene; -1 when none. */
    private static long flashPhotoSince = -1L;
    /** Frames drawn since the flash's light arrived. */
    private static int litFrames;
    /** Longest a photo waits for its flash, in case the light never comes (no room for it, say). */
    private static final long FLASH_WAIT_MS = 450L;
    static long flashStartedAt = -1L;
    static long savedMessageUntil = -1L;
    @Nullable
    static Path lastPhoto;

    /** Filming videos rather than taking photos. */
    private static boolean videoMode;
    private static boolean toggleRecording;
    @Nullable
    static VideoRecorder recorder;
    /** True while a finished video is being put together. */
    static boolean savingVideo;
    /** A message over the bottom of the viewfinder, until a time. */
    @Nullable
    static Text notice;
    static long noticeUntil = -1L;

    private CameraMode() {
    }

    public static void init() {
        selfieKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.blockphone.camera.selfie", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, KEY_CATEGORY));
        filterKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.blockphone.camera.filter", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, KEY_CATEGORY));
        galleryKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.blockphone.camera.gallery", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, KEY_CATEGORY));
        modeKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.blockphone.camera.mode", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_B, KEY_CATEGORY));
        micKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.blockphone.camera.mic", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_M, KEY_CATEGORY));
        flashKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.blockphone.camera.flash", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H, KEY_CATEGORY));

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

    static boolean isVideoMode() {
        return videoMode;
    }

    static boolean isRecording() {
        return recorder != null;
    }

    static void notice(Text text, long ms) {
        notice = text;
        noticeUntil = Util.getMeasuringTimeMs() + ms;
    }

    /** True while the camera is open in selfie mode (used by the selfie camera and arm pose). */
    public static boolean isSelfieActive() {
        return active && selfie;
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
        toggleRecording = false;
        flashPhotoSince = -1L;
        for (KeyBinding key : List.of(selfieKey, filterKey, galleryKey, modeKey, micKey, flashKey)) {
            drain(key);
        }
        if (videoMode) {
            FFmpeg.ensure();
        }
        showLast();
    }

    private static void showLast() {
        List<Path> files = videoMode ? VideoStorage.listPosters() : PhotoStorage.list(PhotoStorage.photosDir());
        lastPhoto = files.isEmpty() ? null : files.get(0);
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
        flashPhotoSince = -1L;
        toggleRecording = false;
        stopRecording(client);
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
        while (modeKey.wasPressed()) {
            cycleMode();
        }
        while (flashKey.wasPressed()) {
            VideoSettings.setFlash(VideoSettings.flash().next());
            notice(Text.translatable(Flashlight.available() || VideoSettings.flash() == VideoSettings.Flash.OFF
                    ? "camera.blockphone.flash." + VideoSettings.flash().key : "camera.blockphone.flash.no_server"), 1500L);
        }
        while (micKey.wasPressed()) {
            if (recorder == null) {
                VideoSettings.setSound(VideoSettings.sound().next());
                notice(Text.translatable("camera.blockphone.sound." + VideoSettings.sound().key), 1500L);
            }
        }
        if (galleryKey.wasPressed()) {
            drain(galleryKey);
            boolean videos = videoMode;
            exit(false);
            client.setScreen(new GalleryScreen(new PhoneHomeScreen(), videos ? GalleryScreen.Tab.VIDEOS : null));
            return;
        }

        // Swallow the game's own key presses (inventory, hotbar, drop...) so they do not
        // fire when the camera closes. Movement keys are held keys and keep working.
        for (KeyBinding key : options.allKeys) {
            if (!KEY_CATEGORY.equals(key.getCategory())) {
                drain(key);
            }
        }

        if (shoot && videoMode) {
            toggleRecording = true;
        } else if (shoot && !captureNextFrame && flashPhotoSince < 0) {
            client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 1.4F, 0.8F));
            if (flashFires() && Flashlight.available()) {
                // Light first, then the photo once the light is there, as phones pre-flash.
                Flashlight.flash(8);
                flashPhotoSince = Util.getMeasuringTimeMs();
                litFrames = 0;
            } else {
                captureNextFrame = true;
            }
        }
    }

    /** Whether the flash goes off now: always when on, in the dark when automatic. */
    static boolean flashFires() {
        return switch (VideoSettings.flash()) {
            case ON -> true;
            case OFF -> false;
            case AUTO -> Flashlight.isDark();
        };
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
        MinecraftClient client = MinecraftClient.getInstance();
        if (flashPhotoSince >= 0) {
            // The flash's light has arrived once the block light at the player's head is bright;
            // a few more frames let the world be redrawn with it.
            if (Flashlight.blockLightAtHead() >= 14) {
                litFrames++;
            }
            if (litFrames >= 3 || Util.getMeasuringTimeMs() - flashPhotoSince > FLASH_WAIT_MS) {
                flashPhotoSince = -1L;
                captureNextFrame = true;
            }
        }
        if (captureNextFrame) {
            captureNextFrame = false;
            capture(client);
        }
        if (toggleRecording) {
            toggleRecording = false;
            if (recorder != null) {
                stopRecording(client);
            } else {
                startRecording(client);
            }
        }
        if (recorder != null) {
            recorder.frame(client.getFramebuffer());
            if (recorder.failed()) {
                recorder.cancel();
                recorder = null;
                Flashlight.setVideoLight(false);
                notice(Text.translatable("message.blockphone.video_failed"), 4000L);
            } else if (recorder.full()) {
                stopRecording(client);
            }
        }
        CameraHud.render(ctx);
    }

    /** Photo, then video upright (9:16), then video sideways (16:9), then photo again. */
    private static void cycleMode() {
        if (recorder != null) {
            return;
        }
        if (!videoMode) {
            videoMode = true;
            VideoSettings.setShape(VideoRecorder.Shape.VERTICAL);
            FFmpeg.ensure();
        } else if (VideoSettings.shape() == VideoRecorder.Shape.VERTICAL) {
            VideoSettings.setShape(VideoRecorder.Shape.WIDE);
        } else {
            videoMode = false;
        }
        showLast();
    }

    private static void startRecording(MinecraftClient client) {
        if (savingVideo) {
            notice(Text.translatable("camera.blockphone.still_saving"), 2000L);
            return;
        }
        if (FFmpeg.state() != FFmpeg.State.READY) {
            // The first time, FFmpeg is fetched; recording can start once it is there.
            FFmpeg.ensure();
            return;
        }
        try {
            recorder = VideoRecorder.start(VideoSettings.shape(), filter, client.getFramebuffer(),
                    PhotoMetadata.capture(client, filter, selfie, zoom));
            client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.BLOCK_NOTE_BLOCK_BELL.value(), 1.6F, 0.7F));
            // The flash, for a video, is a light kept on while filming.
            Flashlight.setVideoLight(flashFires());
            if (VideoSettings.sound().mic() && !recorder.hasMic()) {
                notice(Text.translatable("camera.blockphone.no_mic"), 3000L);
            } else if (VideoSettings.sound().game() && !recorder.hasGameSound()) {
                notice(Text.translatable("camera.blockphone.no_game_sound"), 3000L);
            }
        } catch (Exception e) {
            BlockPhone.LOGGER.error("Could not start recording", e);
            notice(Text.translatable("message.blockphone.video_failed"), 4000L);
        }
    }

    private static void stopRecording(MinecraftClient client) {
        VideoRecorder stopping = recorder;
        if (stopping == null) {
            return;
        }
        recorder = null;
        Flashlight.setVideoLight(false);
        savingVideo = true;
        client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.BLOCK_NOTE_BLOCK_BELL.value(), 1.2F, 0.7F));
        stopping.stop().whenCompleteAsync((video, error) -> {
            savingVideo = false;
            if (error != null) {
                BlockPhone.LOGGER.error("Could not save video", error);
                Text message = Text.translatable("message.blockphone.video_failed");
                if (active) {
                    notice(message, 4000L);
                } else if (client.player != null) {
                    client.player.sendMessage(message, true);
                }
                return;
            }
            if (videoMode) {
                lastPhoto = VideoStorage.posterFor(video);
            }
            if (active) {
                notice(Text.translatable("message.blockphone.video_saved"), 2000L);
            } else if (client.player != null) {
                client.player.sendMessage(Text.translatable("message.blockphone.video_saved"), true);
            }
        }, client);
    }

    private static void capture(MinecraftClient client) {
        NativeImage frame = ScreenshotRecorder.takeScreenshot(client.getFramebuffer());
        flashStartedAt = Util.getMeasuringTimeMs();
        PhotoStorage.save(frame, filter, PhotoMetadata.capture(client, filter, selfie, zoom)).whenCompleteAsync((path, error) -> {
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
