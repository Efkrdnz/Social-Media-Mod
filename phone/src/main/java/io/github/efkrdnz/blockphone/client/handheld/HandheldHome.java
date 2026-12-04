package io.github.efkrdnz.blockphone.client.handheld;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.efkrdnz.blockphone.client.api.PhoneApp;
import io.github.efkrdnz.blockphone.client.api.PhoneNav;
import io.github.efkrdnz.blockphone.client.app.HomeLayout;
import io.github.efkrdnz.blockphone.client.screen.PhoneBadge;
import io.github.efkrdnz.blockphone.client.screen.PhoneText;
import io.github.efkrdnz.blockphone.client.wallpaper.Wallpapers;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

/**
 * The home screen of the phone in hand: a 3-wide icon grid with a selection box. A picked-up
 * app moves with the arrows, saved to the home layout as it goes.
 */
final class HandheldHome {
    private static final int COLUMNS = 3;
    private static final int CELL_W = 30;
    private static final int CELL_H = 26;
    private static final int GRID_TOP = 5;
    private static final int NAME_BAR = 12;

    private int selected;
    /** First visible row, so the selection stays on screen. */
    private int scrollRow;
    /** Whether the selected app is picked up and moves with the arrows. */
    private boolean moving;
    private int ticks;

    boolean isMoving() {
        return moving;
    }

    /** Picks up the selected app; false if there is none. */
    boolean startMoving() {
        moving = selectedApp() != null;
        return moving;
    }

    void stopMoving() {
        moving = false;
    }

    @Nullable
    PhoneApp selectedApp() {
        List<PhoneApp> apps = HandheldPhone.apps();
        return apps.isEmpty() ? null : apps.get(Math.min(selected, apps.size() - 1));
    }

    void move(PhoneNav nav) {
        int count = HandheldPhone.apps().size();
        if (count == 0) {
            return;
        }
        int next = selected;
        switch (nav) {
            case LEFT -> next = selected - 1;
            case RIGHT -> next = selected + 1;
            case UP -> next = selected - COLUMNS;
            case DOWN -> next = Math.min(count - 1, selected + COLUMNS);
            default -> {
            }
        }
        if (next >= 0 && next < count) {
            if (moving) {
                PhoneApp app = selectedApp();
                if (app != null) {
                    HomeLayout.move(app, next);
                }
            }
            selected = next;
        }
    }

    void render(DrawContext ctx, int width, int height) {
        MinecraftClient client = MinecraftClient.getInstance();
        TextRenderer font = client.textRenderer;
        List<PhoneApp> apps = HandheldPhone.apps();
        selected = Math.min(selected, Math.max(0, apps.size() - 1));
        ticks++;

        Wallpapers.draw(ctx, 0, 0, width, height);

        int rowsVisible = Math.max(1, (height - GRID_TOP - NAME_BAR) / CELL_H);
        int row = selected / COLUMNS;
        if (row < scrollRow) {
            scrollRow = row;
        } else if (row >= scrollRow + rowsVisible) {
            scrollRow = row - rowsVisible + 1;
        }

        int left = (width - COLUMNS * CELL_W) / 2;
        RenderSystem.enableBlend();
        for (int i = scrollRow * COLUMNS; i < apps.size() && i < (scrollRow + rowsVisible) * COLUMNS; i++) {
            int cx = left + (i % COLUMNS) * CELL_W + (CELL_W - 16) / 2;
            int cy = GRID_TOP + (i / COLUMNS - scrollRow) * CELL_H + 3;
            if (i == selected && moving) {
                // Picked up: lifted a pixel, with a blinking yellow frame.
                cy -= 1;
                int frame = (ticks / 4) % 2 == 0 ? 0xFFFFD040 : 0xFFFFF0A0;
                ctx.fill(cx - 3, cy - 3, cx + 19, cy + 19, frame);
                ctx.fill(cx - 2, cy - 2, cx + 18, cy + 18, 0xFF3A3020);
            } else if (i == selected) {
                ctx.fill(cx - 3, cy - 3, cx + 19, cy + 19, 0xFFFFFFFF);
                ctx.fill(cx - 2, cy - 2, cx + 18, cy + 18, 0xFF2A2A40);
            }
            ctx.drawTexture(apps.get(i).icon(), cx, cy, 0, 0, 16, 16, 16, 16);
        }
        RenderSystem.disableBlend();
        for (int i = scrollRow * COLUMNS; i < apps.size() && i < (scrollRow + rowsVisible) * COLUMNS; i++) {
            int cx = left + (i % COLUMNS) * CELL_W + (CELL_W - 16) / 2;
            int cy = GRID_TOP + (i / COLUMNS - scrollRow) * CELL_H + 3;
            PhoneBadge.draw(ctx, font, apps.get(i).badge(), cx + 20, cy - 5);
        }

        // Scroll hint when there are more rows below.
        int rows = (apps.size() + COLUMNS - 1) / COLUMNS;
        if (scrollRow + rowsVisible < rows) {
            int ax = width / 2;
            int ay = height - NAME_BAR - 4;
            ctx.fill(ax - 2, ay, ax + 3, ay + 1, 0xC0FFFFFF);
            ctx.fill(ax - 1, ay + 1, ax + 2, ay + 2, 0xC0FFFFFF);
            ctx.fill(ax, ay + 2, ax + 1, ay + 3, 0xC0FFFFFF);
        }

        // Name of the selected app.
        ctx.fill(0, height - NAME_BAR, width, height, 0xC0000000);
        PhoneApp app = selectedApp();
        Text label = app == null ? Text.empty()
                : moving ? Text.translatable("hand.blockphone.moving", app.name()) : app.name();
        PhoneText.drawCenteredFitted(ctx, font, label, width / 2, height - NAME_BAR + 2, width - 4, 0xFFFFFFFF, false);
    }
}
