package io.github.efkrdnz.blocktech.client;

import com.google.gson.JsonObject;
import io.github.efkrdnz.blocktech.block.PrinterBlockEntity;
import io.github.efkrdnz.blockphone.client.gallery.GalleryScreen;
import io.github.efkrdnz.blockphone.client.photo.PhotoDrawing;
import io.github.efkrdnz.blockphone.client.photo.PhotoTexture;
import io.github.efkrdnz.blockphone.client.photo.PhotoTextures;
import io.github.efkrdnz.blockphone.client.screen.PixelButton;
import io.github.efkrdnz.blockphone.client.screen.ScrollingAppScreen;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import org.jetbrains.annotations.Nullable;

/**
 * The Print app: pick a printer, a photo from the gallery and a size, see how it will look,
 * and print. The printer makes maps you can hold or hang in item frames; bigger sizes are
 * posters made of several maps.
 */
public class PrintScreen extends ScrollingAppScreen {
    public static final int ACCENT = 0xFF8A4FB8;
    private static final int ROW = 26;
    /** Columns and rows of maps for each size. */
    private static final int[][] SIZES = {{1, 1}, {2, 1}, {2, 2}};
    private static int nextJob = 1;

    @Nullable
    private String printerId;
    @Nullable
    private Path photo;
    private int size;
    @Nullable
    private byte[][] tiles;
    @Nullable
    private PhotoTexture preview;
    private boolean converting;
    private boolean printing;
    @Nullable
    private Text status;
    private int statusColor = MUTED;

    public PrintScreen(Screen parent) {
        super(Text.translatable("app.blocktech.print"), parent, ACCENT);
        addTitleButton(CamerasScreen.REFRESH, this::load);
    }

    @Override
    protected void init() {
        super.init();
        load();
    }

    private void load() {
        if (!TechClient.available()) {
            return;
        }
        TechClient.refresh().whenComplete((json, error) -> {
            if (error != null) {
                setStatus(TechException.describe(error), 0xFFE06060);
            } else if (printerId == null && !TechClient.printers().isEmpty()) {
                printerId = TechClient.printers().get(0).id();
            }
        });
    }

    private void setStatus(@Nullable Text text, int color) {
        status = text;
        statusColor = color;
    }

    @Override
    protected int renderScrolled(DrawContext ctx, int left, int top, int width, int mouseX, int mouseY) {
        if (!TechClient.available()) {
            return drawCentered(ctx, Text.translatable("tech.blocktech.unavailable"), top + 30) + 30;
        }
        int y = top + 4;
        y += drawHeading(ctx, Text.translatable("tech.blocktech.print.printer"), left + 4, y);
        List<TechDevice> printers = TechClient.printers();
        for (TechDevice printer : printers) {
            boolean chosen = printer.id().equals(printerId);
            if (visible(y, ROW)) {
                boolean hover = hovered(left + 4, y, width - 8, ROW - 2, mouseX, mouseY);
                ctx.fill(left + 4, y, left + width - 4, y + ROW - 2, chosen ? 0xFF3A2A4E : hover ? 0xFF2A2A38 : CARD);
                if (chosen) {
                    ctx.fill(left + 4, y, left + 6, y + ROW - 2, ACCENT);
                }
                ctx.drawText(textRenderer, printer.name(), left + 10, y + 4, TEXT, false);
                Text supplies = printer.online()
                        ? Text.translatable("tech.blocktech.print.supplies", printer.paper(), printer.ink())
                        : Text.translatable("tech.blocktech.offline");
                ctx.drawText(textRenderer, supplies, left + 10, y + 14, printer.online() ? MUTED : 0xFFD06060, false);
            }
            hit(left + 4, y, width - 8, ROW - 2, () -> printerId = printer.id());
            y += ROW;
        }
        if (printers.isEmpty() && TechClient.loaded()) {
            y += drawWrapped(ctx, Text.translatable("tech.blocktech.no_printers"), left + 6, y + 2, width - 12, MUTED) + 6;
        }

        y += 4;
        y += drawHeading(ctx, Text.translatable("tech.blocktech.print.size"), left + 4, y);
        int bw = (width - 16) / 3;
        for (int i = 0; i < SIZES.length; i++) {
            PixelButton button = new PixelButton(left + 4 + i * (bw + 4), y, bw, 14);
            Text label = Text.literal(SIZES[i][0] + "×" + SIZES[i][1]);
            button.draw(ctx, textRenderer, label, i == size ? ACCENT : 0xFF3A3A48,
                    hovered(button.x(), button.y(), button.width(), button.height(), mouseX, mouseY) ? mouseX : -1, mouseY);
            int chosen = i;
            hit(button.x(), button.y(), button.width(), button.height(), () -> {
                if (size != chosen) {
                    size = chosen;
                    convert();
                }
            });
        }
        y += 18;
        y += drawWrapped(ctx, Text.translatable("tech.blocktech.print.size_hint", cols() * rows()), left + 5, y, width - 10, MUTED) + 4;

        y += drawHeading(ctx, Text.translatable("tech.blocktech.print.photo"), left + 4, y);
        // Preview, in the poster's shape.
        int pw = width - 16;
        int ph = pw * rows() / cols();
        if (ph > 120) {
            ph = 120;
            pw = ph * cols() / rows();
        }
        int px = left + (width - pw) / 2;
        if (visible(y, ph + 4)) {
            ctx.fill(px - 2, y - 2, px + pw + 2, y + ph + 2, 0xFF6B4A2A); // a wooden frame
            ctx.fill(px, y, px + pw, y + ph, 0xFF0C0C10);
            if (preview != null) {
                PhotoDrawing.drawCovered(ctx, preview, px, y, pw, ph);
                // Lines where one map ends and the next starts.
                for (int c = 1; c < cols(); c++) {
                    ctx.fill(px + pw * c / cols(), y, px + pw * c / cols() + 1, y + ph, 0x60000000);
                }
                for (int r = 1; r < rows(); r++) {
                    ctx.fill(px, y + ph * r / rows(), px + pw, y + ph * r / rows() + 1, 0x60000000);
                }
            } else {
                Text hint = Text.translatable(converting ? "tech.blocktech.print.converting" : "tech.blocktech.print.no_photo");
                ctx.drawCenteredTextWithShadow(textRenderer, hint, px + pw / 2, y + ph / 2 - 4, MUTED);
            }
        }
        hit(px, y, pw, ph, this::pickPhoto);
        y += ph + 6;

        PixelButton choose = new PixelButton(left + 4, y, width - 8, 14);
        choose.draw(ctx, textRenderer, Text.translatable(photo == null ? "tech.blocktech.print.choose" : "tech.blocktech.print.change"),
                0xFF3A3A48, hovered(choose.x(), choose.y(), choose.width(), choose.height(), mouseX, mouseY) ? mouseX : -1, mouseY);
        hit(choose.x(), choose.y(), choose.width(), choose.height(), this::pickPhoto);
        y += 18;

        PixelButton print = new PixelButton(left + 4, y, width - 8, 16);
        boolean ready = tiles != null && printerId != null && !printing;
        print.draw(ctx, textRenderer, Text.translatable(printing ? "tech.blocktech.print.printing" : "tech.blocktech.print.go", cols() * rows()),
                ready ? ACCENT : 0xFF4A4A58, hovered(print.x(), print.y(), print.width(), print.height(), mouseX, mouseY) ? mouseX : -1, mouseY);
        hit(print.x(), print.y(), print.width(), print.height(), this::print);
        y += 20;

        if (status != null) {
            y += drawWrapped(ctx, status, left + 5, y + 2, width - 10, statusColor) + 6;
        }
        y += drawWrapped(ctx, Text.translatable("tech.blocktech.print.refill", PrinterBlockEntity.INK_PER_ITEM),
                left + 5, y + 2, width - 10, MUTED) + 6;
        return y - top + 4;
    }

    private int cols() {
        return SIZES[size][0];
    }

    private int rows() {
        return SIZES[size][1];
    }

    private void pickPhoto() {
        client.setScreen(GalleryScreen.picker(this, Text.translatable("tech.blocktech.print.pick"), path -> {
            photo = path;
            client.setScreen(this);
            convert();
        }));
    }

    /** Loads the photo and turns it into map colours, off the render thread. */
    public void convert() {
        if (photo == null) {
            return;
        }
        Path path = photo;
        int cols = cols();
        int rows = rows();
        converting = true;
        tiles = null;
        PhotoTextures.release(preview);
        preview = null;
        CompletableFuture.supplyAsync(() -> {
            try (InputStream in = Files.newInputStream(path); NativeImage image = NativeImage.read(in)) {
                return MapDither.convert(image, cols, rows);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }, Util.getMainWorkerExecutor()).whenCompleteAsync((result, error) -> {
            if (!path.equals(photo) || cols != cols() || rows != rows()) {
                return; // the choice changed while this was working
            }
            converting = false;
            if (error != null) {
                setStatus(Text.translatable("tech.blocktech.print.bad_photo"), 0xFFE06060);
                return;
            }
            tiles = result;
            preview = PhotoTextures.upload(MapDither.preview(result, cols, rows));
            setStatus(null, MUTED);
        }, client);
    }

    private void print() {
        if (printing) {
            return;
        }
        if (printerId == null) {
            setStatus(Text.translatable("tech.blocktech.no_printers"), 0xFFE06060);
            return;
        }
        if (tiles == null) {
            setStatus(Text.translatable("tech.blocktech.print.no_photo"), 0xFFE06060);
            return;
        }
        int job = nextJob++;
        TechClient.sendTiles(job, tiles);
        JsonObject args = new JsonObject();
        args.addProperty("id", printerId);
        args.addProperty("job", job);
        args.addProperty("cols", cols());
        args.addProperty("rows", rows());
        printing = true;
        setStatus(null, MUTED);
        TechClient.request("print", args).whenComplete((json, error) -> {
            printing = false;
            if (error != null) {
                setStatus(TechException.describe(error), 0xFFE06060);
            } else {
                setStatus(Text.translatable("tech.blocktech.print.done", json.get("printed").getAsInt()), 0xFF7CDA9A);
                TechClient.refresh();
            }
        });
    }

    /** For the demo: as if this photo had been picked in the gallery. */
    public void choose(Path path, int sizeIndex) {
        photo = path;
        size = sizeIndex;
        convert();
    }

    public boolean ready() {
        return tiles != null;
    }

    public void printNow() {
        print();
    }
}
