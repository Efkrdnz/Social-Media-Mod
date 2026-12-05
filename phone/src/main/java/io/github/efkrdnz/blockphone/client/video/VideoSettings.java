package io.github.efkrdnz.blockphone.client.video;

import io.github.efkrdnz.blockphone.BlockPhone;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.minecraft.client.MinecraftClient;

/** The camera's video choices, kept in {@code .minecraft/blockphone/video.properties}. */
public final class VideoSettings {
    private static boolean loaded;
    private static Sound sound = Sound.GAME_AND_MIC;
    private static VideoRecorder.Shape shape = VideoRecorder.Shape.VERTICAL;

    private VideoSettings() {
    }

    /** What a video records for its sound. */
    public enum Sound {
        GAME_AND_MIC("game_and_mic", true, true),
        GAME("game", true, false),
        MIC("mic", false, true),
        NONE("none", false, false);

        public final String key;
        private final boolean game;
        private final boolean mic;

        Sound(String key, boolean game, boolean mic) {
            this.key = key;
            this.game = game;
            this.mic = mic;
        }

        public boolean game() {
            return game;
        }

        public boolean mic() {
            return mic;
        }

        public Sound next() {
            return values()[(ordinal() + 1) % values().length];
        }

        static Sound byKey(String key) {
            for (Sound s : values()) {
                if (s.key.equals(key)) {
                    return s;
                }
            }
            return GAME_AND_MIC;
        }
    }

    public static Sound sound() {
        load();
        return sound;
    }

    public static void setSound(Sound value) {
        load();
        sound = value;
        save();
    }

    public static VideoRecorder.Shape shape() {
        load();
        return shape;
    }

    public static void setShape(VideoRecorder.Shape value) {
        load();
        shape = value;
        save();
    }

    private static Path file() {
        return MinecraftClient.getInstance().runDirectory.toPath().resolve("blockphone").resolve("video.properties");
    }

    private static void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        Path file = file();
        if (!Files.isRegularFile(file)) {
            return;
        }
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(file)) {
            properties.load(reader);
            sound = Sound.byKey(properties.getProperty("sound", ""));
            shape = "wide".equals(properties.getProperty("shape")) ? VideoRecorder.Shape.WIDE : VideoRecorder.Shape.VERTICAL;
        } catch (IOException e) {
            BlockPhone.LOGGER.warn("Could not read {}", file, e);
        }
    }

    private static void save() {
        Path file = file();
        Properties properties = new Properties();
        properties.setProperty("sound", sound.key);
        properties.setProperty("shape", shape == VideoRecorder.Shape.WIDE ? "wide" : "vertical");
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file)) {
                properties.store(writer, "BlockPhone camera video settings");
            }
        } catch (IOException e) {
            BlockPhone.LOGGER.warn("Could not write {}", file, e);
        }
    }
}
