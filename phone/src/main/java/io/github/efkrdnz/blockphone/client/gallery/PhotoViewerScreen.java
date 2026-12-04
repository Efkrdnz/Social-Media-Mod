package io.github.efkrdnz.blockphone.client.gallery;

import com.google.gson.JsonObject;
import io.github.efkrdnz.blockphone.BlockPhone;
import io.github.efkrdnz.blockphone.client.photo.PhotoDrawing;
import io.github.efkrdnz.blockphone.client.photo.PhotoFilter;
import io.github.efkrdnz.blockphone.client.photo.PhotoStorage;
import io.github.efkrdnz.blockphone.client.photo.PhotoTexture;
import io.github.efkrdnz.blockphone.client.photo.PhotoTextures;
import io.github.efkrdnz.blockphone.client.screen.PhoneScreen;
import io.github.efkrdnz.blockphone.client.screen.PhoneSounds;
import io.github.efkrdnz.blockphone.client.screen.PixelButton;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * One photo at a time, with previous/next, delete and full screen. Click the photo or
 * press F to see it full screen; arrow keys move between photos.
 */
public class PhotoViewerScreen extends PhoneScreen {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm");
    private static final int TOOLBAR = 16;
    private static final int INFO = 32;
    private static final long CONFIRM_MS = 3000L;

    private final List<Path> files;
    private int index;
    @Nullable
    private PhotoTexture image;
    private int loadGeneration;
    private boolean fullScreen;
    /** Time until which a second click on Delete deletes; -1 when not armed. */
    private long deleteArmedUntil = -1L;
    private List<Text> info = List.of();

    private PixelButton previous;
    private PixelButton delete;
    private PixelButton full;
    private PixelButton next;

    public PhotoViewerScreen(GalleryScreen parent, List<Path> files, int index) {
        super(Text.translatable("app.blockphone.gallery"), parent);
        this.files = new ArrayList<>(files);
        this.index = index;
    }

    @Override
    protected void init() {
        super.init();
        int top = frame.screenBottom() - TOOLBAR + 1;
        int w = frame.screenWidth() - 4;
        int small = 18;
        int left = frame.screenLeft() + 2;
        int wide = (w - 2 * small - 3 * 2) / 2;
        previous = new PixelButton(left, top, small, TOOLBAR - 3);
        delete = new PixelButton(left + small + 2, top, wide, TOOLBAR - 3);
        full = new PixelButton(left + small + 2 + wide + 2, top, wide, TOOLBAR - 3);
        next = new PixelButton(left + w - small, top, small, TOOLBAR - 3);
        if (image == null) {
            show(index);
        }
    }

    private void show(int newIndex) {
        index = newIndex;
        deleteArmedUntil = -1L;
        PhotoTextures.release(image);
        image = null;
        Path path = files.get(index);
        info = describe(path);
        int generation = ++loadGeneration;
        PhotoTextures.load(path, PhotoTextures.FULL_SIZE, loaded -> {
            if (generation != loadGeneration || client == null || client.currentScreen != this) {
                PhotoTextures.release(loaded);
            } else {
                image = loaded;
            }
        });
    }

    /** Date, and for camera photos where it was taken and the filter used. */
    private static List<Text> describe(Path path) {
        List<Text> lines = new ArrayList<>();
        Optional<JsonObject> meta = PhotoStorage.readMetadata(path);
        LocalDateTime taken = LocalDateTime.ofInstant(Instant.ofEpochMilli(PhotoStorage.lastModified(path)), ZoneId.systemDefault());
        if (meta.isPresent() && meta.get().has("taken")) {
            try {
                taken = OffsetDateTime.parse(meta.get().get("taken").getAsString())
                        .atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
            } catch (Exception ignored) {
                // Keep the file date.
            }
        }
        lines.add(Text.literal(DATE.format(taken)));
        meta.ifPresent(json -> {
            if (json.has("x") && json.has("y") && json.has("z")) {
                lines.add(Text.translatable("gallery.blockphone.taken_at",
                        json.get("x").getAsInt(), json.get("y").getAsInt(), json.get("z").getAsInt()));
            }
            Text filter = json.has("filter") ? PhotoFilter.byKey(json.get("filter").getAsString()).displayName() : null;
            boolean selfie = json.has("selfie") && json.get("selfie").getAsBoolean();
            if (selfie || (filter != null && !json.get("filter").getAsString().equals(PhotoFilter.NONE.key()))) {
                Text kind = Text.translatable(selfie ? "gallery.blockphone.kind.selfie" : "gallery.blockphone.kind.photo");
                lines.add(filter == null ? kind : Text.empty().append(kind).append(" · ").append(filter));
            }
        });
        return lines;
    }

    private int imageTop() {
        return frame.contentTop();
    }

    private int imageBottom() {
        return frame.screenBottom() - TOOLBAR - INFO;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (fullScreen) {
            ctx.fill(0, 0, width, height, 0xFF000000);
            if (image != null) {
                PhotoDrawing.drawContained(ctx, image, 0, 0, width, height);
            }
            Text hint = Text.translatable("gallery.blockphone.fullscreen_hint");
            ctx.drawText(textRenderer, hint, (width - textRenderer.getWidth(hint)) / 2, height - 12, 0x80FFFFFF, false);
            return;
        }
        super.renderBackground(ctx, mouseX, mouseY, delta);
    }

    @Override
    protected void renderScreenBackground(DrawContext ctx) {
        ctx.fill(frame.screenLeft(), frame.screenTop(), frame.screenRight(), frame.screenBottom(), 0xFF000000);
    }

    @Override
    protected void renderContent(DrawContext ctx, int mouseX, int mouseY, float delta) {
        int top = imageTop();
        int bottom = imageBottom();
        if (image != null) {
            PhotoDrawing.drawContained(ctx, image, frame.screenLeft(), top, frame.screenWidth(), bottom - top);
        } else {
            Text loading = Text.translatable("gallery.blockphone.loading");
            ctx.drawText(textRenderer, loading, frame.screenLeft() + (frame.screenWidth() - textRenderer.getWidth(loading)) / 2,
                    (top + bottom) / 2 - 4, 0xFF808090, false);
        }

        // Counter, e.g. "3 / 12", over the top of the photo.
        Text counter = Text.literal((index + 1) + " / " + files.size());
        int cw = textRenderer.getWidth(counter);
        ctx.fill(frame.screenRight() - cw - 6, top + 2, frame.screenRight() - 2, top + 12, 0x80000000);
        ctx.drawText(textRenderer, counter, frame.screenRight() - cw - 4, top + 3, 0xFFFFFFFF, false);

        int y = bottom + 3;
        for (Text line : info) {
            String trimmed = textRenderer.trimToWidth(line.getString(), frame.screenWidth() - 6);
            ctx.drawText(textRenderer, trimmed, frame.screenLeft() + 3, y, y == bottom + 3 ? 0xFFFFFFFF : 0xFFA0A0B0, false);
            y += 9;
            if (y > frame.screenBottom() - TOOLBAR - 6) {
                break;
            }
        }

        boolean armed = deleteArmedUntil > Util.getMeasuringTimeMs();
        previous.draw(ctx, textRenderer, Text.literal("<"), 0xFF3A3A48, mouseX, mouseY);
        delete.draw(ctx, textRenderer, Text.translatable(armed ? "gallery.blockphone.delete_confirm" : "gallery.blockphone.delete"),
                armed ? 0xFFC03030 : 0xFF3A3A48, mouseX, mouseY);
        full.draw(ctx, textRenderer, Text.translatable("gallery.blockphone.fullscreen"), 0xFF3A3A48, mouseX, mouseY);
        next.draw(ctx, textRenderer, Text.literal(">"), 0xFF3A3A48, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        if (fullScreen) {
            fullScreen = false;
            return true;
        }
        if (previous.contains(mouseX, mouseY)) {
            PhoneSounds.click();
            step(-1);
            return true;
        }
        if (next.contains(mouseX, mouseY)) {
            PhoneSounds.click();
            step(1);
            return true;
        }
        if (full.contains(mouseX, mouseY)) {
            PhoneSounds.click();
            fullScreen = true;
            return true;
        }
        if (delete.contains(mouseX, mouseY)) {
            PhoneSounds.click();
            onDelete();
            return true;
        }
        if (mouseX >= frame.screenLeft() && mouseX < frame.screenRight() && mouseY >= imageTop() && mouseY < imageBottom()) {
            fullScreen = true;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void step(int direction) {
        if (files.size() > 1) {
            show(Math.floorMod(index + direction, files.size()));
        }
    }

    private void onDelete() {
        long now = Util.getMeasuringTimeMs();
        if (deleteArmedUntil < now) {
            deleteArmedUntil = now + CONFIRM_MS;
            return;
        }
        Path path = files.get(index);
        try {
            PhotoStorage.delete(path);
        } catch (IOException e) {
            BlockPhone.LOGGER.error("Could not delete {}", path, e);
            return;
        }
        PhotoTextures.invalidate(path);
        files.remove(index);
        if (files.isEmpty()) {
            close();
        } else {
            show(Math.min(index, files.size() - 1));
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (fullScreen && (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_F)) {
            fullScreen = false;
            return true;
        }
        switch (keyCode) {
            case GLFW.GLFW_KEY_LEFT -> {
                step(-1);
                return true;
            }
            case GLFW.GLFW_KEY_RIGHT -> {
                step(1);
                return true;
            }
            case GLFW.GLFW_KEY_F -> {
                fullScreen = true;
                return true;
            }
            default -> {
                return super.keyPressed(keyCode, scanCode, modifiers);
            }
        }
    }

    @Override
    public void removed() {
        loadGeneration++;
        PhotoTextures.release(image);
        image = null;
    }
}
