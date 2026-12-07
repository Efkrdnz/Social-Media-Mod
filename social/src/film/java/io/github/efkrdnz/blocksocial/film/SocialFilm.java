package io.github.efkrdnz.blocksocial.film;

import io.github.efkrdnz.blockphone.client.photo.PhotoFilter;
import io.github.efkrdnz.blockphone.client.photo.PhotoMetadata;
import io.github.efkrdnz.blockphone.client.photo.PhotoStorage;
import io.github.efkrdnz.blockphone.item.PhoneItems;
import io.github.efkrdnz.blocksocial.client.blockgram.FeedScreen;
import io.github.efkrdnz.film.Film;
import io.github.efkrdnz.film.PhoneSteps;
import io.github.efkrdnz.film.Scenes;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import org.lwjgl.glfw.GLFW;

/**
 * Development only: films BlockSocial's clips. Two clients take part: Alice (FILM_ROLE unset)
 * hosts the world and opens it to LAN, Bob (FILM_ROLE=bob) joins it. Each records its own
 * display; the two videos are put side by side afterwards.
 */
public class SocialFilm implements ClientModInitializer {
    private static final int PORT = 25599;

    @Override
    public void onInitializeClient() {
        boolean bob = "bob".equals(System.getenv("FILM_ROLE"));
        String clip = System.getenv().getOrDefault("FILM_CLIP", "S1");
        clearPhotos();
        if (bob) {
            Film.join("localhost:" + PORT);
            switch (clip) {
                default -> s1Bob();
            }
        } else {
            Film.start("SocialFilm", Scenes.SEED, false, GameMode.SURVIVAL, Difficulty.PEACEFUL, Scenes::calmRules);
            switch (clip) {
                default -> s1Alice();
            }
        }
    }

    /** Each run starts with an empty gallery, so the photo taken for the clip comes first. */
    private static void clearPhotos() {
        Path dir = PhotoStorage.photosDir();
        if (!Files.isDirectory(dir)) {
            return;
        }
        try (var files = Files.list(dir)) {
            for (Path file : files.toList()) {
                Files.deleteIfExists(file);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    // ---- S1: Alice posts a photo, Bob likes it, Alice sees the like ----

    private static void s1Alice() {
        Scenes.setUp(6000L);
        Film.server(server -> {
            var player = server.getPlayerManager().getPlayerList().get(0);
            Scenes.toVillageStreet(server, player);
            player.getInventory().clear();
            player.getInventory().setStack(0, new ItemStack(PhoneItems.PHONE));
            player.getInventory().selectedSlot = 0;
            // Villagers wander into the shot; send them away.
            var world = server.getOverworld();
            for (var v : world.getEntitiesByClass(net.minecraft.entity.passive.MerchantEntity.class,
                    new net.minecraft.util.math.Box(player.getBlockPos()).expand(64), e -> true)) {
                v.discard();
            }
        });
        Film.waitUntil(() -> Scenes.streetStart != null, 6000);
        Scenes.waitForWorld();
        // A photo of the village for the post, taken without the HUD or the phone in hand.
        Film.look(() -> Scenes.streetDir.asRotation() + 8F, 2, 10);
        Film.run(() -> MinecraftClient.getInstance().options.hudHidden = true);
        Film.waitTicks(4);
        Film.run(() -> {
            MinecraftClient c = MinecraftClient.getInstance();
            PhotoStorage.save(ScreenshotRecorder.takeScreenshot(c.getFramebuffer()), PhotoFilter.NONE,
                    PhotoMetadata.capture(c, PhotoFilter.NONE, false, 1F)).join();
        });
        Film.run(() -> MinecraftClient.getInstance().options.hudHidden = false);
        Film.look(() -> Scenes.streetDir.asRotation(), 8, 10);
        // Open to LAN; Bob joins and is put a few steps up the street, facing Alice.
        Film.server(server -> {
            server.openToLan(GameMode.SURVIVAL, false, PORT);
        });
        Film.signal("lan");
        Film.waitUntil(() -> MinecraftClient.getInstance().getServer().getPlayerManager().getCurrentPlayerCount() > 1, 6000);
        Film.server(server -> {
            List<ServerPlayerEntity> players = server.getPlayerManager().getPlayerList();
            ServerPlayerEntity alice = players.get(0);
            ServerPlayerEntity bob = players.get(1);
            BlockPos at = Scenes.streetBlock.offset(Scenes.streetDir, 6).up();
            Vec3d feet = Vec3d.ofBottomCenter(at);
            bob.getInventory().clear();
            bob.getInventory().setStack(0, new ItemStack(PhoneItems.PHONE));
            bob.getInventory().selectedSlot = 0;
            bob.networkHandler.requestTeleport(feet.x, feet.y, feet.z, Scenes.streetDir.getOpposite().asRotation(), 8);
            alice.getInventory().selectedSlot = 0;
        });
        Film.waitSignal("ready", 3000);
        Film.signal("go");
        Film.record("S1");
        Film.waitTicks(20);
        // Blockgram: + picks a photo from the gallery, a caption, post.
        Film.run(() -> MinecraftClient.getInstance().setScreen(new FeedScreen(null)));
        Film.waitTicks(14);
        Film.moveTo(c -> new double[] {c.getWindow().getScaledWidth() * 0.6, c.getWindow().getScaledHeight() * 0.75}, 0);
        Film.showPointer(true);
        Film.moveTo(c -> {
            var frame = PhoneSteps.frame(c);
            return new double[] {frame.screenRight() - 12 + 3.5, frame.contentTop() + 3 + 3.5};
        }, 10);
        Film.waitTicks(3);
        Film.tap();
        Film.waitTicks(10);
        Film.moveTo(c -> {
            Object gallery = c.currentScreen;
            int x = (int) Film.invoke(gallery, "cellX", new Class<?>[] {int.class}, 0);
            int y = (int) Film.invoke(gallery, "cellY", new Class<?>[] {int.class}, 0);
            int size = (int) Film.invoke(gallery, "cellSize", new Class<?>[0]);
            return new double[] {x + size / 2.0, y + size / 2.0};
        }, 8);
        Film.waitTicks(3);
        Film.tap();
        Film.waitTicks(10);
        Film.showPointer(false);
        Film.type("New house!", 2);
        Film.waitTicks(8);
        Film.key(GLFW.GLFW_KEY_ENTER);
        Film.waitUntil(() -> MinecraftClient.getInstance().currentScreen instanceof FeedScreen, 200);
        Film.signal("posted");
        // Bob likes it: open the feed again and the heart shows 1.
        Film.waitSignal("liked", 1200);
        Film.waitTicks(10);
        Film.run(() -> MinecraftClient.getInstance().setScreen(new FeedScreen(null)));
        Film.waitTicks(60);
        Film.signal("done");
        Film.quit();
    }

    private static void s1Bob() {
        Film.run(() -> {
            MinecraftClient c = MinecraftClient.getInstance();
            c.getTutorialManager().setStep(net.minecraft.client.tutorial.TutorialStep.NONE);
            c.options.getViewDistance().setValue(8);
        });
        Film.waitTicks(40);
        Scenes.waitForWorld();
        Film.signal("ready");
        Film.waitSignal("go", 3000);
        Film.record("S1b");
        Film.waitSignal("posted", 2400);
        Film.waitTicks(12);
        // The new post is at the top of Bob's feed; a tap on the photo likes it.
        Film.run(() -> MinecraftClient.getInstance().setScreen(new FeedScreen(null)));
        Film.waitUntil(() -> MinecraftClient.getInstance().currentScreen instanceof FeedScreen feed
                && !((List<?>) Film.fieldOf(feed, "posts")).isEmpty(), 200);
        Film.waitTicks(16);
        Film.moveTo(c -> new double[] {c.getWindow().getScaledWidth() * 0.6, c.getWindow().getScaledHeight() * 0.8}, 0);
        Film.showPointer(true);
        Film.moveTo(c -> {
            var frame = PhoneSteps.frame(c);
            int top = (int) Film.invoke(c.currentScreen, "scrollTop", new Class<?>[0]);
            return new double[] {(frame.screenLeft() + frame.screenRight()) / 2.0, top + 3 + 12 + 30};
        }, 10);
        Film.waitTicks(3);
        Film.tap();
        Film.waitTicks(6);
        Film.signal("liked");
        Film.showPointer(false);
        Film.waitSignal("done", 600);
        Film.quit();
    }
}
