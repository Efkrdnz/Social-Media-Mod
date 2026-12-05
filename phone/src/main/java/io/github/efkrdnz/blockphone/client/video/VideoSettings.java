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
    private static boolean mic = true;
    private static VideoRecorder.Shape shape = VideoRecorder.Shape.VERTICAL;

    private VideoSettings() {
    }

    public static boolean mic() {
        load();
        return mic;
    }

    public static void setMic(boolean value) {
        load();
        mic = value;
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
            mic = !"false".equals(properties.getProperty("mic"));
            shape = "wide".equals(properties.getProperty("shape")) ? VideoRecorder.Shape.WIDE : VideoRecorder.Shape.VERTICAL;
        } catch (IOException e) {
            BlockPhone.LOGGER.warn("Could not read {}", file, e);
        }
    }

    private static void save() {
        Path file = file();
        Properties properties = new Properties();
        properties.setProperty("mic", String.valueOf(mic));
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
