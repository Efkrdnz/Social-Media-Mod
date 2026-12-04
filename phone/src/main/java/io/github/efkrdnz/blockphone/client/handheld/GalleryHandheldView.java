package io.github.efkrdnz.blockphone.client.handheld;

import com.google.gson.JsonObject;
import io.github.efkrdnz.blockphone.client.api.HandheldView;
import io.github.efkrdnz.blockphone.client.api.PhoneNav;
import io.github.efkrdnz.blockphone.client.gallery.GalleryScreen;
import io.github.efkrdnz.blockphone.client.gallery.PhotoViewerScreen;
import io.github.efkrdnz.blockphone.client.photo.PhotoDates;
import io.github.efkrdnz.blockphone.client.photo.PhotoDrawing;
import io.github.efkrdnz.blockphone.client.photo.PhotoStorage;
import io.github.efkrdnz.blockphone.client.photo.PhotoTexture;
import io.github.efkrdnz.blockphone.client.photo.PhotoTextures;
import io.github.efkrdnz.blockphone.client.screen.PhoneHomeScreen;
import io.github.efkrdnz.blockphone.client.screen.PhoneText;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

/** The Gallery in hand: flick through photos with Left and Right; Enter opens one full screen. */
public class GalleryHandheldView implements HandheldView {
    private final List<Path> photos = PhotoStorage.list(PhotoStorage.photosDir());
    private int index;

    @Override
    public boolean onNavigate(PhoneNav nav) {
        if (photos.isEmpty()) {
            return false;
        }
        switch (nav) {
            case LEFT, UP -> index = Math.floorMod(index - 1, photos.size());
            case RIGHT, DOWN -> index = Math.floorMod(index + 1, photos.size());
            case SELECT -> {
                MinecraftClient.getInstance().setScreen(
                        new PhotoViewerScreen(new GalleryScreen(new PhoneHomeScreen()), photos, index));
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    @Override
    public void render(DrawContext ctx, int width, int height) {
        TextRenderer font = MinecraftClient.getInstance().textRenderer;
        ctx.fill(0, 0, width, 12, GalleryScreen.ACCENT);
        ctx.drawText(font, Text.translatable("app.blockphone.gallery"), 3, 2, 0xFFFFFFFF, true);
        if (photos.isEmpty()) {
            int y = 40;
            for (OrderedText line : font.wrapLines(Text.translatable("gallery.blockphone.empty.photos"), width - 8)) {
                ctx.drawText(font, line, (width - font.getWidth(line)) / 2, y, 0xFFA0A0B0, false);
                y += 10;
            }
            return;
        }
        Path photo = photos.get(index);
        PhotoTexture thumb = PhotoTextures.thumbnail(photo);
        int top = 14;
        int bottom = height - 24;
        if (thumb != null) {
            PhotoDrawing.drawContained(ctx, thumb, 0, top, width, bottom - top);
        }
        String counter = (index + 1) + "/" + photos.size();
        ctx.drawText(font, counter, width - font.getWidth(counter) - 2, 2, 0xFFFFFFFF, true);

        String date = PhotoStorage.readMetadata(photo).map(GalleryHandheldView::date)
                .orElseGet(() -> photo.getFileName().toString());
        PhoneText.drawCenteredFitted(ctx, font, Text.literal(date), width / 2, height - 21, width - 4, 0xFFFFFFFF, false);
        PhoneText.drawCenteredFitted(ctx, font, Text.translatable("hand.blockphone.gallery_hint"), width / 2, height - 10,
                width - 4, 0xFF9090A0, false);
    }

    private static String date(JsonObject json) {
        try {
            return PhotoDates.format(OffsetDateTime.parse(json.get("taken").getAsString()));
        } catch (Exception e) {
            return "";
        }
    }
}
