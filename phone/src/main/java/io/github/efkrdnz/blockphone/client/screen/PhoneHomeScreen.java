package io.github.efkrdnz.blockphone.client.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.efkrdnz.blockphone.client.api.PhoneApp;
import io.github.efkrdnz.blockphone.client.api.PhoneApps;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Grid of app icons, three per row, with pages when they do not fit. */
public class PhoneHomeScreen extends PhoneScreen {
    private static final int COLUMNS = 3;
    private static final int ICON = 32;
    private static final int CELL_HEIGHT = ICON + 16;
    private static final int GRID_TOP_PADDING = 8;
    private static final int PAGE_DOTS_HEIGHT = 10;

    private List<PhoneApp> apps = List.of();
    private int page;

    public PhoneHomeScreen() {
        super(Text.translatable("screen.blockphone.home"), null);
    }

    @Override
    protected void init() {
        super.init();
        apps = PhoneApps.all();
        page = Math.min(page, pageCount() - 1);
    }

    private int rowsPerPage() {
        int gridHeight = frame.screenBottom() - frame.contentTop() - GRID_TOP_PADDING - PAGE_DOTS_HEIGHT;
        return Math.max(1, gridHeight / CELL_HEIGHT);
    }

    private int appsPerPage() {
        return rowsPerPage() * COLUMNS;
    }

    private int pageCount() {
        return Math.max(1, (apps.size() + appsPerPage() - 1) / appsPerPage());
    }

    private int cellWidth() {
        return frame.screenWidth() / COLUMNS;
    }

    private int cellX(int slot) {
        return frame.screenLeft() + (slot % COLUMNS) * cellWidth();
    }

    private int cellY(int slot) {
        return frame.contentTop() + GRID_TOP_PADDING + (slot / COLUMNS) * CELL_HEIGHT;
    }

    /** Index into {@link #apps} of the icon under the mouse, or -1. */
    private int appAt(double mouseX, double mouseY) {
        int first = page * appsPerPage();
        for (int slot = 0; slot < appsPerPage() && first + slot < apps.size(); slot++) {
            int iconX = cellX(slot) + (cellWidth() - ICON) / 2;
            int iconY = cellY(slot);
            if (mouseX >= iconX && mouseX < iconX + ICON && mouseY >= iconY && mouseY < iconY + ICON) {
                return first + slot;
            }
        }
        return -1;
    }

    @Override
    protected void renderContent(DrawContext ctx, int mouseX, int mouseY, float delta) {
        int hovered = appAt(mouseX, mouseY);
        int first = page * appsPerPage();
        for (int slot = 0; slot < appsPerPage() && first + slot < apps.size(); slot++) {
            PhoneApp app = apps.get(first + slot);
            int iconX = cellX(slot) + (cellWidth() - ICON) / 2;
            int iconY = cellY(slot);

            if (first + slot == hovered) {
                ctx.fill(iconX - 2, iconY - 2, iconX + ICON + 2, iconY + ICON + 2, 0x55FFFFFF);
            }
            drawIcon(ctx, app.icon(), iconX, iconY, ICON);

            String label = textRenderer.trimToWidth(app.name().getString(), cellWidth() - 2);
            int labelX = cellX(slot) + (cellWidth() - textRenderer.getWidth(label)) / 2;
            ctx.drawText(textRenderer, label, labelX, iconY + ICON + 3, 0xFFFFFFFF, true);
        }

        if (pageCount() > 1) {
            int dotsWidth = pageCount() * 6 - 2;
            int dotX = frame.screenLeft() + (frame.screenWidth() - dotsWidth) / 2;
            int dotY = frame.screenBottom() - 7;
            for (int i = 0; i < pageCount(); i++) {
                ctx.fill(dotX + i * 6, dotY, dotX + i * 6 + 4, dotY + 4, i == page ? 0xFFFFFFFF : 0x80FFFFFF);
            }
        }
    }

    /** Draws a 16x16 icon texture scaled to {@code size} pixels. */
    public static void drawIcon(DrawContext ctx, Identifier icon, int x, int y, int size) {
        RenderSystem.enableBlend();
        ctx.drawTexture(icon, x, y, size, size, 0, 0, 16, 16, 16, 16);
        RenderSystem.disableBlend();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int index = appAt(mouseX, mouseY);
            if (index >= 0 && client != null) {
                PhoneSounds.click();
                client.setScreen(apps.get(index).open(this));
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        double amount = horizontalAmount != 0 ? horizontalAmount : verticalAmount;
        if (amount < 0 && page < pageCount() - 1) {
            page++;
            return true;
        }
        if (amount > 0 && page > 0) {
            page--;
            return true;
        }
        return false;
    }
}
