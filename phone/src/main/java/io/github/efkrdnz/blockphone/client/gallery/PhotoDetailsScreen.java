package io.github.efkrdnz.blockphone.client.gallery;

import io.github.efkrdnz.blockphone.client.photo.PhotoMetadata;
import io.github.efkrdnz.blockphone.client.photo.PhotoStorage;
import io.github.efkrdnz.blockphone.client.screen.AppScreen;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

/**
 * Everything recorded about a photo. A lock marks fields that are private by default:
 * when the photo is posted they are left out unless the poster chooses to share them.
 */
public class PhotoDetailsScreen extends AppScreen {
    private static final int LABEL_COLOR = 0xFF9090A0;
    private static final int VALUE_COLOR = 0xFFFFFFFF;
    private static final int PADDING = 4;

    private final List<PhotoMetadata.Entry> entries;
    private final String fileName;
    private double scroll;
    private int contentHeight;

    public PhotoDetailsScreen(Screen parent, Path photo) {
        super(Text.translatable("gallery.blockphone.details"), parent, GalleryScreen.ACCENT);
        this.entries = PhotoStorage.readMetadata(photo).map(PhotoMetadata::describe).orElse(List.of());
        this.fileName = photo.getFileName().toString();
    }

    @Override
    protected void renderApp(DrawContext ctx, int mouseX, int mouseY, float delta) {
        int left = frame.screenLeft() + PADDING;
        int width = frame.screenWidth() - 2 * PADDING - 3;
        int top = appTop() + 3;
        int bottom = frame.screenBottom();

        ctx.enableScissor(frame.screenLeft(), appTop(), frame.screenRight(), bottom);
        int y = top - (int) scroll;

        List<Text> lines = new ArrayList<>();
        if (entries.isEmpty()) {
            lines.add(Text.translatable("gallery.blockphone.details.none"));
        }
        for (PhotoMetadata.Entry entry : entries) {
            boolean locked = entry.field().privateByDefault();
            ctx.drawText(textRenderer, entry.field().label(), left + (locked ? 8 : 0), y, LABEL_COLOR, false);
            if (locked) {
                drawLock(ctx, left, y);
            }
            y += 10;
            for (OrderedText line : textRenderer.wrapLines(entry.value(), width)) {
                ctx.drawText(textRenderer, line, left, y, VALUE_COLOR, false);
                y += 9;
            }
            y += 4;
        }

        // File name and the lock legend at the end.
        ctx.fill(left, y, left + width, y + 1, 0x30FFFFFF);
        y += 4;
        for (OrderedText line : textRenderer.wrapLines(Text.literal(fileName), width)) {
            ctx.drawText(textRenderer, line, left, y, LABEL_COLOR, false);
            y += 9;
        }
        if (entries.stream().anyMatch(e -> e.field().privateByDefault())) {
            y += 3;
            drawLock(ctx, left, y);
            for (OrderedText line : textRenderer.wrapLines(Text.translatable("gallery.blockphone.details.private"), width - 8)) {
                ctx.drawText(textRenderer, line, left + 8, y, LABEL_COLOR, false);
                y += 9;
            }
        }
        for (Text line : lines) {
            ctx.drawText(textRenderer, line, left, y, LABEL_COLOR, false);
            y += 9;
        }
        contentHeight = y + (int) scroll - top + PADDING;
        ctx.disableScissor();

        double max = maxScroll();
        if (max > 0) {
            int trackHeight = bottom - appTop();
            int thumbHeight = Math.max(10, (int) (trackHeight * trackHeight / (trackHeight + max)));
            int thumbY = appTop() + (int) ((trackHeight - thumbHeight) * (scroll / max));
            ctx.fill(frame.screenRight() - 2, thumbY, frame.screenRight(), thumbY + thumbHeight, 0x90FFFFFF);
        }
    }

    /** A 5x7 pixel padlock. */
    private static void drawLock(DrawContext ctx, int x, int y) {
        int c = 0xFFE0B040;
        ctx.fill(x + 1, y, x + 4, y + 1, c);
        ctx.fill(x, y + 1, x + 1, y + 3, c);
        ctx.fill(x + 4, y + 1, x + 5, y + 3, c);
        ctx.fill(x, y + 3, x + 5, y + 7, c);
        ctx.fill(x + 2, y + 4, x + 3, y + 6, 0xFF15151C);
    }

    private double maxScroll() {
        return Math.max(0, contentHeight - (frame.screenBottom() - appTop()));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scroll = Math.max(0, Math.min(maxScroll(), scroll - verticalAmount * 18));
        return true;
    }
}
