package io.github.efkrdnz.blockphone.client.video;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import io.github.efkrdnz.blockphone.BlockPhone;
import io.github.efkrdnz.blockphone.client.photo.PhotoTexture;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.util.Locale;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.SourceDataLine;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.opengl.GL11;
import org.lwjgl.system.MemoryUtil;

/**
 * Plays a video in the gallery: FFmpeg decodes small frames into a texture on one
 * thread and the sound into Java's audio output on another, and the picture follows
 * the sound's clock (or the wall clock, if there is no sound to play).
 */
public final class VideoPlayback {
    private static final int RATE = 48000;
    private static final Pattern SIZE = Pattern.compile("Video: .*?, (\\d{2,5})x(\\d{2,5})");
    private static final Pattern DURATION = Pattern.compile("Duration: (\\d+):(\\d+):(\\d+(?:\\.\\d+)?)");
    private static final Pattern AUDIO = Pattern.compile("Stream #.*Audio:");

    private record Frame(ByteBuffer pixels, double time) {
    }

    private final int width;
    private final int height;
    private final double start;
    private final double duration;
    private final Identifier textureId;
    private final NativeImageBackedTexture texture;
    private final BlockingQueue<Frame> frames = new ArrayBlockingQueue<>(4);
    private final BlockingQueue<ByteBuffer> spare = new ArrayBlockingQueue<>(6);
    private final Process video;
    @Nullable
    private Process audio;
    @Nullable
    private SourceDataLine line;
    private volatile boolean videoDone;
    private volatile boolean closed;
    private boolean paused;
    private boolean shown;
    private double position;
    // Wall clock, used without sound.
    private long playingSince;
    private double playedBefore;

    private VideoPlayback(Path file, int maxW, int maxH, double start) throws IOException {
        Path program = FFmpeg.program();
        if (program == null) {
            throw new IOException("FFmpeg is not ready");
        }
        Probe probe = probe(program, file);
        float scale = Math.min(1F, Math.min(maxW / (float) probe.width, maxH / (float) probe.height));
        this.width = Math.max(2, Math.round(probe.width * scale) & ~1);
        this.height = Math.max(2, Math.round(probe.height * scale) & ~1);
        this.duration = probe.duration;
        this.start = Math.max(0, Math.min(start, Math.max(0, duration - 0.1)));
        this.position = this.start;
        int bytes = width * height * 4;
        for (int i = 0; i < 6; i++) {
            spare.add(ByteBuffer.allocateDirect(bytes));
        }
        this.texture = new NativeImageBackedTexture(width, height, false);
        this.textureId = MinecraftClient.getInstance().getTextureManager().registerDynamicTexture("blockphone_video", texture);

        String at = String.format(Locale.ROOT, "%.3f", this.start);
        this.video = new ProcessBuilder(program.toString(), "-hide_banner", "-loglevel", "error", "-ss", at, "-i", file.toString(),
                "-an", "-vf", "fps=" + VideoRecorder.FPS + ",scale=" + width + ":" + height,
                "-f", "rawvideo", "-pix_fmt", "rgba", "-")
                .redirectError(ProcessBuilder.Redirect.DISCARD)
                .start();
        Thread reader = new Thread(() -> readFrames(bytes), "BlockPhone video playback");
        reader.setDaemon(true);
        reader.start();

        if (probe.sound) {
            startSound(program, file, at);
        }
        playingSince = Util.getMeasuringTimeMs();
    }

    /** Starts playing {@code file} from {@code start} seconds, decoded to fit {@code maxW} by {@code maxH}. */
    public static VideoPlayback open(Path file, int maxW, int maxH, double start) throws IOException {
        RenderSystem.assertOnRenderThread();
        return new VideoPlayback(file, maxW, maxH, start);
    }

    private record Probe(int width, int height, double duration, boolean sound) {
    }

    private static Probe probe(Path program, Path file) throws IOException {
        Process process = new ProcessBuilder(program.toString(), "-hide_banner", "-i", file.toString())
                .redirectErrorStream(true).start();
        String info;
        try (InputStream in = process.getInputStream()) {
            info = new String(in.readAllBytes());
        }
        try {
            process.waitFor(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        Matcher size = SIZE.matcher(info);
        if (!size.find()) {
            throw new IOException("Not a video FFmpeg can read");
        }
        double seconds = 0;
        Matcher d = DURATION.matcher(info);
        if (d.find()) {
            seconds = Integer.parseInt(d.group(1)) * 3600 + Integer.parseInt(d.group(2)) * 60 + Double.parseDouble(d.group(3));
        }
        return new Probe(Integer.parseInt(size.group(1)), Integer.parseInt(size.group(2)), seconds, AUDIO.matcher(info).find());
    }

    private void readFrames(int bytes) {
        long index = 0;
        byte[] chunk = new byte[64 * 1024];
        try (InputStream in = video.getInputStream()) {
            while (!closed) {
                ByteBuffer buffer = spare.poll(1, TimeUnit.SECONDS);
                if (buffer == null) {
                    continue;
                }
                buffer.clear();
                while (buffer.hasRemaining()) {
                    int n = in.read(chunk, 0, Math.min(chunk.length, buffer.remaining()));
                    if (n < 0) {
                        break;
                    }
                    buffer.put(chunk, 0, n);
                }
                if (buffer.hasRemaining()) {
                    spare.offer(buffer);
                    break; // End of the video.
                }
                buffer.flip();
                Frame frame = new Frame(buffer, start + index++ / (double) VideoRecorder.FPS);
                while (!closed && !frames.offer(frame, 1, TimeUnit.SECONDS)) {
                    // Waiting for the picture to catch up (or for play to resume).
                }
            }
        } catch (Exception e) {
            if (!closed) {
                BlockPhone.LOGGER.warn("Video playback stopped", e);
            }
        }
        videoDone = true;
    }

    private void startSound(Path program, Path file, String at) {
        try {
            AudioFormat format = new AudioFormat(RATE, 16, 2, true, false);
            DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
            if (!AudioSystem.isLineSupported(info)) {
                return;
            }
            SourceDataLine out = (SourceDataLine) AudioSystem.getLine(info);
            out.open(format, RATE / 5 * 4);
            setVolume(out);
            Process decoder = new ProcessBuilder(program.toString(), "-hide_banner", "-loglevel", "error", "-ss", at,
                    "-i", file.toString(), "-vn", "-f", "s16le", "-ar", String.valueOf(RATE), "-ac", "2", "-")
                    .redirectError(ProcessBuilder.Redirect.DISCARD)
                    .start();
            this.audio = decoder;
            this.line = out;
            out.start();
            Thread thread = new Thread(() -> {
                byte[] buffer = new byte[RATE / 25 * 4];
                try (InputStream in = decoder.getInputStream()) {
                    int n;
                    while (!closed && (n = in.readNBytes(buffer, 0, buffer.length)) > 0) {
                        out.write(buffer, 0, n - n % 4);
                    }
                    if (!closed) {
                        out.drain();
                    }
                } catch (Exception e) {
                    if (!closed) {
                        BlockPhone.LOGGER.warn("Video sound stopped", e);
                    }
                }
            }, "BlockPhone video sound");
            thread.setDaemon(true);
            thread.start();
        } catch (Exception e) {
            BlockPhone.LOGGER.info("Playing the video without sound: {}", e.toString());
            if (line != null) {
                line.close();
                line = null;
            }
        }
    }

    /** Follows the game's master volume. */
    private static void setVolume(SourceDataLine out) {
        if (!out.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            return;
        }
        FloatControl gain = (FloatControl) out.getControl(FloatControl.Type.MASTER_GAIN);
        float volume = MinecraftClient.getInstance().options.getSoundVolume(SoundCategory.MASTER);
        float db = (float) (20 * Math.log10(Math.max(0.0001, volume)));
        gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), db)));
    }

    /** Where playback is, in seconds. */
    private double clock() {
        if (line != null) {
            return start + line.getLongFramePosition() / (double) RATE;
        }
        return paused ? playedBefore + start : start + playedBefore + (Util.getMeasuringTimeMs() - playingSince) / 1000.0;
    }

    /** Shows the frame that is due. Call each frame before drawing. */
    public void update() {
        if (closed) {
            return;
        }
        double now = clock();
        Frame due = null;
        Frame next;
        while ((next = frames.peek()) != null && (next.time() <= now || !shown)) {
            frames.poll();
            if (due != null) {
                spare.offer(due.pixels());
            }
            due = next;
            shown = true;
        }
        if (due != null) {
            upload(due.pixels());
            position = due.time();
            spare.offer(due.pixels());
        }
    }

    private void upload(ByteBuffer pixels) {
        GlStateManager._bindTexture(texture.getGlId());
        GlStateManager._pixelStore(GL11.GL_UNPACK_ROW_LENGTH, 0);
        GlStateManager._pixelStore(GL11.GL_UNPACK_SKIP_PIXELS, 0);
        GlStateManager._pixelStore(GL11.GL_UNPACK_SKIP_ROWS, 0);
        GlStateManager._pixelStore(GL11.GL_UNPACK_ALIGNMENT, 4);
        GlStateManager._texSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, width, height, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE,
                MemoryUtil.memAddress(pixels));
    }

    public PhotoTexture texture() {
        return new PhotoTexture(textureId, width, height);
    }

    /** True once a frame has been shown, so there is a picture to draw. */
    public boolean started() {
        return shown;
    }

    public double position() {
        return position;
    }

    public double duration() {
        return duration;
    }

    public boolean ended() {
        return videoDone && frames.isEmpty();
    }

    public boolean paused() {
        return paused;
    }

    public boolean hasSound() {
        return line != null;
    }

    public void setPaused(boolean pause) {
        if (pause == paused || closed) {
            return;
        }
        if (pause) {
            playedBefore += (Util.getMeasuringTimeMs() - playingSince) / 1000.0;
            if (line != null) {
                line.stop();
            }
        } else {
            playingSince = Util.getMeasuringTimeMs();
            if (line != null) {
                line.start();
            }
        }
        paused = pause;
    }

    public void close() {
        if (closed) {
            return;
        }
        closed = true;
        video.destroy();
        if (audio != null) {
            audio.destroy();
        }
        if (line != null) {
            line.stop();
            line.flush();
            line.close();
        }
        MinecraftClient.getInstance().getTextureManager().destroyTexture(textureId);
        // The frame buffers are ordinary Java memory, freed once the threads let go of them.
        frames.clear();
        spare.clear();
    }
}
