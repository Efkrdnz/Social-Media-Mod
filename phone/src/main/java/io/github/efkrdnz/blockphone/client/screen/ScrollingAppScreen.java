package io.github.efkrdnz.blockphone.client.screen;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

/**
 * An app screen with a scrolling list or grid: subclasses draw the content in
 * {@link #renderScrolled} and register clickable regions with {@link #hit} while drawing.
 * Optional icon buttons go in the title bar. Addon apps can build on this too.
 */
public abstract class ScrollingAppScreen extends AppScreen {
    public static final int TEXT = 0xFFFFFFFF;
    public static final int MUTED = 0xFF9090A0;
    public static final int CARD = 0xFF1E1E28;

    protected double scroll;
    protected int contentHeight;
    private final List<Hit> hits = new ArrayList<>();
    private final List<TitleButton> titleButtons = new ArrayList<>();
    private boolean drawingScrolled;

    private record TitleButton(String[] icon, Runnable action) {
    }

    /** {@code scrolled} regions only count where the scrolling area is visible. */
    private record Hit(int x, int y, int w, int h, boolean scrolled, Runnable action) {
    }

    protected ScrollingAppScreen(Text title, Screen parent, int accent) {
        super(title, parent, accent);
    }

    /**
     * Adds a 7×7 icon button to the title bar; the first one added is rightmost. The icon is
     * rows of text where 'o' is a lit pixel.
     */
    protected void addTitleButton(String[] icon, Runnable action) {
        titleButtons.add(new TitleButton(icon, action));
    }

    /** Takes every title bar button away, to add a different set. */
    protected void clearTitleButtons() {
        titleButtons.clear();
    }

    protected int scrollTop() {
        return appTop();
    }

    protected int scrollBottom() {
        return frame.screenBottom();
    }

    protected double maxScroll() {
        return Math.max(0, contentHeight - (scrollBottom() - scrollTop()));
    }

    /** Registers a clickable region for this frame. */
    protected void hit(int x, int y, int w, int h, Runnable action) {
        hits.add(new Hit(x, y, w, h, drawingScrolled, action));
    }

    protected boolean hovered(int x, int y, int w, int h, int mouseX, int mouseY) {
        boolean inside = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
        return inside && (!drawingScrolled || (mouseY >= scrollTop() && mouseY < scrollBottom()));
    }

    @Override
    protected final void renderApp(DrawContext ctx, int mouseX, int mouseY, float delta) {
        hits.clear();
        int buttonX = frame.screenRight() - 12;
        for (TitleButton button : titleButtons) {
            int y = frame.contentTop() + 3;
            boolean hover = mouseX >= buttonX - 2 && mouseX < buttonX + 9 && mouseY >= y - 2 && mouseY < y + 9;
            drawPattern(ctx, button.icon(), buttonX, y, hover ? 0xFFFFFFFF : 0xFFE0E0E8);
            hit(buttonX - 2, y - 3, 11, 13, button.action());
            buttonX -= 12;
        }
        ctx.enableScissor(frame.screenLeft(), scrollTop(), frame.screenRight(), scrollBottom());
        drawingScrolled = true;
        contentHeight = renderScrolled(ctx, frame.screenLeft(), scrollTop() - (int) scroll, frame.screenWidth(), mouseX, mouseY);
        drawingScrolled = false;
        // Every scissor pushed must be popped, or the clip outlives the frame.
        ctx.disableScissor();
        scroll = Math.min(scroll, maxScroll());
        drawScrollbar(ctx);
        renderFixed(ctx, mouseX, mouseY);
    }

    /** Draws the scrolling content from ({@code left}, {@code top}) and returns its height. */
    protected abstract int renderScrolled(DrawContext ctx, int left, int top, int width, int mouseX, int mouseY);

    /** Draws parts that do not scroll, such as a bar at the bottom. */
    protected void renderFixed(DrawContext ctx, int mouseX, int mouseY) {
    }

    protected boolean visible(int y, int height) {
        return y + height > scrollTop() && y < scrollBottom();
    }

    /** Draws wrapped, centred, muted text and returns the height used. */
    protected int drawCentered(DrawContext ctx, Text text, int y) {
        int height = 0;
        for (OrderedText line : textRenderer.wrapLines(text, frame.screenWidth() - 16)) {
            int x = frame.screenLeft() + (frame.screenWidth() - textRenderer.getWidth(line)) / 2;
            ctx.drawText(textRenderer, line, x, y + height, MUTED, false);
            height += 10;
        }
        return height;
    }

    /** Draws wrapped text and returns the height used. */
    protected int drawWrapped(DrawContext ctx, Text text, int x, int y, int width, int color) {
        int height = 0;
        for (OrderedText line : textRenderer.wrapLines(text, width)) {
            if (visible(y + height, 9)) {
                ctx.drawText(textRenderer, line, x, y + height, color, false);
            }
            height += 9;
        }
        return height;
    }

    /** Draws a small section heading and returns its height. */
    protected int drawHeading(DrawContext ctx, Text text, int x, int y) {
        ctx.drawText(textRenderer, text, x, y + 3, MUTED, false);
        return 14;
    }

    /** Draws an icon made of text rows, 'o' being a lit pixel. */
    public static void drawPattern(DrawContext ctx, String[] icon, int x, int y, int color) {
        for (int row = 0; row < icon.length; row++) {
            for (int col = 0; col < icon[row].length(); col++) {
                if (icon[row].charAt(col) == 'o') {
                    ctx.fill(x + col, y + row, x + col + 1, y + row + 1, color);
                }
            }
        }
    }

    private void drawScrollbar(DrawContext ctx) {
        double max = maxScroll();
        if (max <= 0) {
            return;
        }
        int trackTop = scrollTop();
        int trackHeight = scrollBottom() - trackTop;
        int barHeight = Math.max(10, (int) (trackHeight * trackHeight / (double) contentHeight));
        int barTop = trackTop + (int) ((trackHeight - barHeight) * (scroll / max));
        int x = frame.screenRight() - 2;
        ctx.fill(x, barTop, x + 1, barTop + barHeight, 0x80FFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (Hit hit : List.copyOf(hits)) {
                boolean inside = mouseX >= hit.x && mouseX < hit.x + hit.w && mouseY >= hit.y && mouseY < hit.y + hit.h;
                boolean shown = !hit.scrolled || (mouseY >= scrollTop() && mouseY < scrollBottom());
                if (inside && shown) {
                    PhoneSounds.click();
                    hit.action.run();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scroll = Math.max(0, Math.min(maxScroll(), scroll - verticalAmount * 18));
        return true;
    }
}
