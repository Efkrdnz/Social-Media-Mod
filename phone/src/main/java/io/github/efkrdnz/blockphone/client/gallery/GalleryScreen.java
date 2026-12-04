package io.github.efkrdnz.blockphone.client.gallery;

import io.github.efkrdnz.blockphone.client.photo.PhotoDrawing;
import io.github.efkrdnz.blockphone.client.photo.PhotoStorage;
import io.github.efkrdnz.blockphone.client.photo.PhotoTexture;
import io.github.efkrdnz.blockphone.client.photo.PhotoTextures;
import io.github.efkrdnz.blockphone.client.screen.AppScreen;
import io.github.efkrdnz.blockphone.client.screen.PhoneSounds;
import io.github.efkrdnz.blockphone.client.screen.PhoneText;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

/** Grid of photo thumbnails, with tabs for camera photos and F2 screenshots. */
public class GalleryScreen extends AppScreen {
    public static final int ACCENT = 0xFFC0504D;
    private static final int COLUMNS = 3;
    private static final int GAP = 2;
    private static final int PADDING = 3;
    private static final int TAB_HEIGHT = 13;

    /** Remembered between openings so the gallery reopens on the same tab. */
    private static Tab lastTab = Tab.PHOTOS;

    private Tab tab;
    /** Set in picker mode: called with the chosen picture instead of opening the viewer. */
    @Nullable
    private final Consumer<Path> onPick;
    private List<Path> files = List.of();
    private double scroll;

    public enum Tab {
        PHOTOS("gallery.blockphone.tab.photos"),
        SCREENSHOTS("gallery.blockphone.tab.screenshots");

        final String key;

        Tab(String key) {
            this.key = key;
        }

        Path dir() {
            return this == PHOTOS ? PhotoStorage.photosDir() : PhotoStorage.screenshotsDir();
        }
    }

    public GalleryScreen(Screen parent) {
        this(parent, Text.translatable("app.blockphone.gallery"), null);
    }

    private GalleryScreen(Screen parent, Text title, @Nullable Consumer<Path> onPick) {
        super(title, parent, ACCENT);
        this.tab = onPick != null ? Tab.PHOTOS : lastTab;
        this.onPick = onPick;
    }

    /**
     * The gallery as a picture picker, for other apps (such as posting a photo). Tapping
     * a picture calls {@code onPick}; the caller decides which screen comes next.
     */
    public static GalleryScreen picker(Screen parent, Text title, Consumer<Path> onPick) {
        return new GalleryScreen(parent, title, onPick);
    }

    @Override
    protected void init() {
        super.init();
        reload();
    }

    private void reload() {
        files = PhotoStorage.list(tab.dir());
        scroll = Math.min(scroll, maxScroll());
    }

    private int tabsTop() {
        return appTop();
    }

    private int gridTop() {
        return appTop() + TAB_HEIGHT + PADDING;
    }

    private int gridBottom() {
        return frame.screenBottom();
    }

    private int cellSize() {
        return (frame.screenWidth() - 2 * PADDING - (COLUMNS - 1) * GAP) / COLUMNS;
    }

    private int rowCount() {
        return (files.size() + COLUMNS - 1) / COLUMNS;
    }

    private double maxScroll() {
        if (frame == null) {
            return 0;
        }
        int content = rowCount() * (cellSize() + GAP) + PADDING;
        return Math.max(0, content - (gridBottom() - gridTop()));
    }

    private int cellX(int index) {
        return frame.screenLeft() + PADDING + (index % COLUMNS) * (cellSize() + GAP);
    }

    private int cellY(int index) {
        return gridTop() + (index / COLUMNS) * (cellSize() + GAP) - (int) scroll;
    }

    private int fileAt(double mouseX, double mouseY) {
        if (mouseY < gridTop() || mouseY >= gridBottom()) {
            return -1;
        }
        int size = cellSize();
        for (int i = 0; i < files.size(); i++) {
            int x = cellX(i);
            int y = cellY(i);
            if (mouseX >= x && mouseX < x + size && mouseY >= y && mouseY < y + size) {
                return i;
            }
        }
        return -1;
    }

    @Override
    protected void renderApp(DrawContext ctx, int mouseX, int mouseY, float delta) {
        drawTabs(ctx, mouseX, mouseY);

        if (files.isEmpty()) {
            Text empty = Text.translatable(tab == Tab.PHOTOS ? "gallery.blockphone.empty.photos" : "gallery.blockphone.empty.screenshots");
            int y = gridTop() + 30;
            for (OrderedText line : textRenderer.wrapLines(empty, frame.screenWidth() - 16)) {
                int x = frame.screenLeft() + (frame.screenWidth() - textRenderer.getWidth(line)) / 2;
                ctx.drawText(textRenderer, line, x, y, 0xFFA0A0B0, false);
                y += 10;
            }
            return;
        }

        ctx.enableScissor(frame.screenLeft(), gridTop(), frame.screenRight(), gridBottom());
        int size = cellSize();
        int hovered = fileAt(mouseX, mouseY);
        for (int i = 0; i < files.size(); i++) {
            int x = cellX(i);
            int y = cellY(i);
            if (y + size < gridTop() || y > gridBottom()) {
                continue; // Off screen: do not load its thumbnail yet.
            }
            PhotoTexture thumb = PhotoTextures.thumbnail(files.get(i));
            if (thumb != null) {
                PhotoDrawing.drawCovered(ctx, thumb, x, y, size, size);
            } else {
                ctx.fill(x, y, x + size, y + size, 0xFF2A2A34);
            }
            if (i == hovered) {
                ctx.fill(x, y, x + size, y + size, 0x40FFFFFF);
                ctx.drawBorder(x, y, size, size, 0xFFFFFFFF);
            }
        }
        ctx.disableScissor();

        // Scroll bar.
        double max = maxScroll();
        if (max > 0) {
            int trackTop = gridTop();
            int trackHeight = gridBottom() - gridTop();
            int thumbHeight = Math.max(10, (int) (trackHeight * trackHeight / (trackHeight + max)));
            int thumbY = trackTop + (int) ((trackHeight - thumbHeight) * (scroll / max));
            ctx.fill(frame.screenRight() - 2, thumbY, frame.screenRight(), thumbY + thumbHeight, 0x90FFFFFF);
        }
    }

    private void drawTabs(DrawContext ctx, int mouseX, int mouseY) {
        int top = tabsTop();
        int half = frame.screenWidth() / 2;
        for (Tab t : Tab.values()) {
            int x = frame.screenLeft() + t.ordinal() * half;
            boolean selected = t == tab;
            boolean hovered = mouseX >= x && mouseX < x + half && mouseY >= top && mouseY < top + TAB_HEIGHT;
            ctx.fill(x, top, x + half, top + TAB_HEIGHT, selected ? 0xFF22222C : hovered ? 0xFF1E1E26 : 0xFF18181F);
            if (selected) {
                ctx.fill(x, top + TAB_HEIGHT - 2, x + half, top + TAB_HEIGHT, ACCENT);
            }
            PhoneText.drawCenteredFitted(ctx, textRenderer, Text.translatable(t.key), x + half / 2, top + 3,
                    half - 4, selected ? 0xFFFFFFFF : 0xFF9090A0, false);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int top = tabsTop();
            if (mouseY >= top && mouseY < top + TAB_HEIGHT && mouseX >= frame.screenLeft() && mouseX < frame.screenRight()) {
                Tab clicked = mouseX < frame.screenLeft() + frame.screenWidth() / 2 ? Tab.PHOTOS : Tab.SCREENSHOTS;
                if (clicked != tab) {
                    PhoneSounds.click();
                    tab = clicked;
                    if (onPick == null) {
                        lastTab = clicked;
                    }
                    scroll = 0;
                    reload();
                }
                return true;
            }
            int index = fileAt(mouseX, mouseY);
            if (index >= 0 && client != null) {
                PhoneSounds.click();
                if (onPick != null) {
                    onPick.accept(files.get(index));
                } else {
                    client.setScreen(new PhotoViewerScreen(this, files, index));
                }
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scroll = Math.max(0, Math.min(maxScroll(), scroll - verticalAmount * (cellSize() + GAP) / 2.0));
        return true;
    }
}
