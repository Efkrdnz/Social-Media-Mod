package io.github.efkrdnz.blockphone.client.browser.cef;

import com.cinemamod.mcef.MCEFBrowser;
import io.github.efkrdnz.blockphone.client.browser.BrowserData;
import io.github.efkrdnz.blockphone.client.browser.BrowserIcons;
import io.github.efkrdnz.blockphone.client.screen.AppScreen;
import io.github.efkrdnz.blockphone.client.screen.PhoneSounds;
import io.github.efkrdnz.blockphone.client.screen.ScrollingAppScreen;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The Browser: an address bar that also searches, the page (a real Chromium page from MCEF,
 * with mouse and keyboard passed through), a toolbar, and a start page of shortcuts, bookmarks
 * and recent pages.
 */
public class BrowserScreen extends AppScreen {
    public static final int CHROME = 0xFF26262F;
    public static final int ACCENT = 0xFF3A6FC4;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int MUTED = 0xFF9090A0;
    private static final int TOOLBAR = 14;
    private static final int ROW = 20;

    private record Shortcut(String label, String url, int color) {
    }

    private static final List<Shortcut> SHORTCUTS = List.of(
            new Shortcut("Google", "https://www.google.com", 0xFF3A6FC4),
            new Shortcut("Wikipedia", "https://en.wikipedia.org", 0xFF6A6A78),
            new Shortcut("YouTube", "https://m.youtube.com", 0xFFC04040),
            new Shortcut("MC Wiki", "https://minecraft.wiki", 0xFF3F8F4F));

    /** Whether the start page is showing instead of the page; kept between openings. */
    private static boolean onStart = true;

    private record Hit(int x, int y, int w, int h, Runnable action) {
    }

    private final List<Hit> hits = new ArrayList<>();
    private TextFieldWidget address;
    /** Keys go to the page after it was clicked, until the address bar is. */
    private boolean pageFocused;
    private double startScroll;
    private int startHeight;
    private boolean draggingPage;
    /** Whether this screen counts as showing the page (see {@link PhoneBrowser#shown}). */
    private boolean counted;

    public BrowserScreen(Screen parent) {
        super(Text.empty(), parent, CHROME);
        if (!PhoneBrowser.exists() && PhoneBrowser.url().isEmpty()) {
            onStart = true;
        }
    }

    @Override
    protected void init() {
        super.init();
        address = new TextFieldWidget(textRenderer, frame.screenLeft() + 3, frame.contentTop() + 2, frame.screenWidth() - 6, 10,
                Text.translatable("browser.blockphone.address"));
        address.setMaxLength(2048);
        address.setDrawsBackground(false);
        address.setPlaceholder(Text.translatable("browser.blockphone.search_hint").formatted(Formatting.GRAY));
        address.setText(onStart ? "" : PhoneBrowser.url());
        address.setCursorToStart(false);
        addDrawableChild(address);
        if (onStart) {
            setInitialFocus(address);
        }
        if (!counted) {
            counted = true;
            PhoneBrowser.shown();
        }
        if (!onStart) {
            PhoneBrowser.restore();
        }
        resizeBrowser();
    }

    @Override
    public void removed() {
        if (counted) {
            counted = false;
            PhoneBrowser.hidden();
        }
    }

    @Override
    public void resize(net.minecraft.client.MinecraftClient client, int width, int height) {
        String typed = address.getText();
        boolean focused = address.isFocused();
        super.resize(client, width, height);
        if (focused) {
            address.setText(typed);
        }
    }

    // ---- layout ----

    private int pageTop() {
        return appTop();
    }

    private int pageBottom() {
        return frame.screenBottom() - TOOLBAR;
    }

    private double scale() {
        return client.getWindow().getScaleFactor();
    }

    private void resizeBrowser() {
        double s = scale();
        PhoneBrowser.resize((int) Math.round(frame.screenWidth() * s), (int) Math.round((pageBottom() - pageTop()) * s));
    }

    private boolean inPage(double mouseX, double mouseY) {
        return mouseX >= frame.screenLeft() && mouseX < frame.screenRight() && mouseY >= pageTop() && mouseY < pageBottom();
    }

    private int pageX(double mouseX) {
        return (int) ((mouseX - frame.screenLeft()) * scale());
    }

    private int pageY(double mouseY) {
        return (int) ((mouseY - pageTop()) * scale());
    }

    private boolean showingPage() {
        return !onStart && PhoneBrowser.browser() != null;
    }

    // ---- drawing ----

    @Override
    protected void renderApp(DrawContext ctx, int mouseX, int mouseY, float delta) {
        hits.clear();
        int left = frame.screenLeft();
        int right = frame.screenRight();
        // The address bar sits in the title bar.
        int top = frame.contentTop();
        ctx.fill(left + 1, top + 1, right - 1, top + TITLE_BAR - 2, address.isFocused() ? 0xFF101016 : 0xFF1A1A22);
        if (!address.isFocused() && !onStart && !address.getText().isEmpty()) {
            // Unfocused, show the address the way phones do: the site, not the whole thing.
            address.setVisible(false);
            String url = PhoneBrowser.url();
            String search = BrowserData.searchText(url);
            String shown = search != null ? search : url.startsWith("https://") ? BrowserData.shortUrl(url) : url;
            ctx.drawText(textRenderer, textRenderer.trimToWidth(shown, frame.screenWidth() - 8), left + 4, top + 3, 0xFFD0D0D8, false);
            hits.add(new Hit(left, top, frame.screenWidth(), TITLE_BAR, this::focusAddress));
        } else {
            address.setVisible(true);
        }

        int pageTop = pageTop();
        int pageBottom = pageBottom();
        if (!PhoneBrowser.ready()) {
            ctx.fill(left, pageTop, right, pageBottom, 0xFF15151C);
            drawCenteredWrapped(ctx, Text.translatable("browser.blockphone.engine_loading"), pageTop + 30, MUTED);
        } else if (onStart) {
            renderStart(ctx, left, pageTop, frame.screenWidth(), pageBottom, mouseX, mouseY);
        } else {
            ctx.fill(left, pageTop, right, pageBottom, 0xFFFFFFFF);
            if (!PhoneBrowser.draw(ctx, left, pageTop, frame.screenWidth(), pageBottom - pageTop, 1f)) {
                drawCenteredWrapped(ctx, Text.translatable("browser.blockphone.loading"), pageTop + 30, 0xFF707080);
            }
            String error = PhoneBrowser.error();
            if (error != null && !PhoneBrowser.loading()) {
                ctx.fill(left, pageTop, right, pageBottom, 0xFF15151C);
                int y = pageTop + 24;
                y += drawCenteredWrapped(ctx, Text.translatable("browser.blockphone.error"), y, TEXT) + 4;
                y += drawCenteredWrapped(ctx, Text.literal(error), y, MUTED) + 4;
                drawCenteredWrapped(ctx, Text.translatable("browser.blockphone.error_hint"), y, MUTED);
            }
            if (PhoneBrowser.loading()) {
                // A bar that sweeps along the top while the page loads.
                int w = frame.screenWidth();
                int seg = w / 3;
                int x = (int) ((System.currentTimeMillis() / 4) % (w + seg)) - seg;
                ctx.fill(Math.max(left, left + x), pageTop, Math.min(right, left + x + seg), pageTop + 2, ACCENT);
            }
        }
        renderToolbar(ctx, mouseX, mouseY);
    }

    private void renderToolbar(DrawContext ctx, int mouseX, int mouseY) {
        int left = frame.screenLeft();
        int y = pageBottom();
        ctx.fill(left, y, frame.screenRight(), frame.screenBottom(), CHROME);
        ctx.fill(left, y, frame.screenRight(), y + 1, 0xFF0B0B10);
        boolean page = !onStart && !PhoneBrowser.url().isEmpty();
        boolean starred = page && BrowserData.isBookmarked(PhoneBrowser.url());
        String[][] icons = {BrowserIcons.BACK, BrowserIcons.FORWARD, PhoneBrowser.loading() && !onStart ? BrowserIcons.STOP : BrowserIcons.RELOAD,
                starred ? BrowserIcons.STAR_FULL : BrowserIcons.STAR, BrowserIcons.HOME};
        boolean[] enabled = {onStart ? !PhoneBrowser.url().isEmpty() : true, !onStart && PhoneBrowser.canGoForward(),
                page, page, !onStart};
        Runnable[] actions = {this::back, this::forward, this::reload, this::star, this::home};
        int slot = frame.screenWidth() / icons.length;
        for (int i = 0; i < icons.length; i++) {
            int x = left + i * slot;
            boolean hover = enabled[i] && mouseX >= x && mouseX < x + slot && mouseY >= y && mouseY < frame.screenBottom();
            int color = !enabled[i] ? 0xFF4A4A56 : i == 3 && starred ? 0xFFE8C040 : hover ? 0xFFFFFFFF : 0xFFC8C8D0;
            ScrollingAppScreen.drawPattern(ctx, icons[i], x + (slot - 7) / 2, y + 4, color);
            if (enabled[i]) {
                hits.add(new Hit(x, y, slot, TOOLBAR, actions[i]));
            }
        }
    }

    private void renderStart(DrawContext ctx, int left, int top, int width, int bottom, int mouseX, int mouseY) {
        ctx.fill(left, top, left + width, bottom, 0xFF15151C);
        ctx.enableScissor(left, top, left + width, bottom);
        int y = top + 6 - (int) startScroll;
        int start = y;

        // Shortcut tiles.
        int tile = 20;
        int slot = width / SHORTCUTS.size();
        for (int i = 0; i < SHORTCUTS.size(); i++) {
            Shortcut s = SHORTCUTS.get(i);
            int x = left + i * slot + (slot - tile) / 2;
            boolean hover = mouseX >= left + i * slot && mouseX < left + (i + 1) * slot && mouseY >= y && mouseY < y + tile + 12
                    && mouseY >= top && mouseY < bottom;
            ctx.fill(x - 1, y - 1, x + tile + 1, y + tile + 1, hover ? 0xFFFFFFFF : 0xFF0B0B10);
            ctx.fill(x, y, x + tile, y + tile, s.color());
            ctx.fill(x, y, x + tile, y + 1, 0x30FFFFFF);
            String letter = s.label().substring(0, 1);
            ctx.drawText(textRenderer, letter, x + (tile - textRenderer.getWidth(letter)) / 2, y + 6, TEXT, true);
            String label = textRenderer.trimToWidth(s.label(), slot - 2);
            ctx.drawText(textRenderer, label, left + i * slot + (slot - textRenderer.getWidth(label)) / 2, y + tile + 3, 0xFFC8C8D0, false);
            hits.add(new Hit(left + i * slot, y, slot, tile + 12, () -> open(s.url())));
        }
        y += tile + 18;

        List<BrowserData.Page> bookmarks = BrowserData.bookmarks();
        if (!bookmarks.isEmpty()) {
            ctx.drawText(textRenderer, Text.translatable("browser.blockphone.bookmarks"), left + 4, y, MUTED, false);
            y += 11;
            for (BrowserData.Page page : bookmarks) {
                y = pageRow(ctx, page, left, y, width, top, bottom, mouseX, mouseY, true);
            }
            y += 6;
        }

        List<BrowserData.Page> history = BrowserData.history();
        ctx.drawText(textRenderer, Text.translatable("browser.blockphone.recent"), left + 4, y, MUTED, false);
        if (!history.isEmpty()) {
            Text clear = Text.translatable("browser.blockphone.clear");
            int cw = textRenderer.getWidth(clear);
            int cx = left + width - cw - 4;
            boolean hover = mouseX >= cx - 2 && mouseX < cx + cw + 2 && mouseY >= y - 2 && mouseY < y + 10;
            ctx.drawText(textRenderer, clear, cx, y, hover ? TEXT : ACCENT, false);
            hits.add(new Hit(cx - 2, y - 2, cw + 4, 12, BrowserData::clearHistory));
        }
        y += 11;
        if (history.isEmpty()) {
            ctx.drawText(textRenderer, Text.translatable("browser.blockphone.no_recent"), left + 4, y + 2, 0xFF6A6A78, false);
            y += 14;
        }
        for (BrowserData.Page page : history.subList(0, Math.min(12, history.size()))) {
            y = pageRow(ctx, page, left, y, width, top, bottom, mouseX, mouseY, false);
        }
        ctx.disableScissor();
        startHeight = y - start + 10;
        startScroll = Math.max(0, Math.min(startScroll, Math.max(0, startHeight - (bottom - top))));
    }

    private int pageRow(DrawContext ctx, BrowserData.Page page, int left, int y, int width, int top, int bottom,
                        int mouseX, int mouseY, boolean bookmark) {
        boolean hover = mouseX >= left && mouseX < left + width && mouseY >= y && mouseY < y + ROW && mouseY >= top && mouseY < bottom;
        if (hover) {
            ctx.fill(left, y, left + width, y + ROW, 0xFF1E1E28);
        }
        String site = BrowserData.shortUrl(page.url());
        int letterColor = 0xFF000000 | (site.hashCode() & 0x7F7F7F) | 0x303030;
        ctx.fill(left + 4, y + 4, left + 16, y + 16, letterColor);
        String letter = site.isEmpty() ? "?" : site.substring(0, 1).toUpperCase(Locale.ROOT);
        ctx.drawText(textRenderer, letter, left + 10 - textRenderer.getWidth(letter) / 2, y + 6, TEXT, false);
        int tx = left + 20;
        int room = width - 24;
        String title = page.title().isEmpty() ? site : page.title();
        ctx.drawText(textRenderer, textRenderer.trimToWidth(title, room), tx, y + 2, TEXT, false);
        ctx.drawText(textRenderer, textRenderer.trimToWidth(site, room), tx, y + 11, MUTED, false);
        if (y + ROW > top && y < bottom) {
            hits.add(new Hit(left, Math.max(y, top), width, Math.min(y + ROW, bottom) - Math.max(y, top), () -> open(page.url())));
        }
        return y + ROW;
    }

    private int drawCenteredWrapped(DrawContext ctx, Text text, int y, int color) {
        int h = 0;
        for (var line : textRenderer.wrapLines(text, frame.screenWidth() - 12)) {
            ctx.drawText(textRenderer, line, frame.screenLeft() + (frame.screenWidth() - textRenderer.getWidth(line)) / 2, y + h, color, false);
            h += 10;
        }
        return h;
    }

    // ---- actions ----

    private void focusAddress() {
        address.setVisible(true);
        String search = BrowserData.searchText(PhoneBrowser.url());
        address.setText(search != null ? search : PhoneBrowser.url());
        setFocused(address);
        address.setFocused(true);
        address.setSelectionStart(0);
        address.setSelectionEnd(address.getText().length());
        pageFocused = false;
        MCEFBrowser browser = PhoneBrowser.browser();
        if (browser != null) {
            browser.setFocus(false);
        }
    }

    /** Opens an address or searches for what was typed. */
    public void open(String typed) {
        String url = BrowserData.toUrl(typed);
        if (url.isEmpty() || !PhoneBrowser.ready()) {
            return;
        }
        onStart = false;
        PhoneBrowser.load(url);
        resizeBrowser();
        address.setText(typed.strip());
        setFocused(null);
        address.setFocused(false);
        pageFocused = true;
    }

    private void back() {
        if (onStart) {
            // Back from the start page returns to the page that was open.
            onStart = false;
            PhoneBrowser.restore();
            resizeBrowser();
        } else if (PhoneBrowser.canGoBack()) {
            PhoneBrowser.goBack();
        } else {
            home();
        }
    }

    private void forward() {
        PhoneBrowser.goForward();
    }

    private void reload() {
        PhoneBrowser.reloadOrStop();
        resizeBrowser();
    }

    private void star() {
        BrowserData.toggleBookmark(PhoneBrowser.url(), PhoneBrowser.title());
    }

    private void home() {
        onStart = true;
        startScroll = 0;
        address.setText("");
        pageFocused = false;
        MCEFBrowser browser = PhoneBrowser.browser();
        if (browser != null) {
            browser.setFocus(false);
        }
    }

    // ---- input ----

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (Hit hit : List.copyOf(hits)) {
            if (button == 0 && mouseX >= hit.x && mouseX < hit.x + hit.w && mouseY >= hit.y && mouseY < hit.y + hit.h) {
                PhoneSounds.click();
                hit.action.run();
                return true;
            }
        }
        if (showingPage() && inPage(mouseX, mouseY)) {
            MCEFBrowser browser = PhoneBrowser.browser();
            setFocused(null);
            address.setFocused(false);
            pageFocused = true;
            browser.setFocus(true);
            browser.sendMousePress(pageX(mouseX), pageY(mouseY), button);
            draggingPage = true;
            return true;
        }
        pageFocused = false;
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (draggingPage && PhoneBrowser.browser() != null) {
            draggingPage = false;
            PhoneBrowser.browser().sendMouseRelease(pageX(mouseX), pageY(mouseY), button);
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        if (showingPage() && (inPage(mouseX, mouseY) || draggingPage)) {
            PhoneBrowser.browser().sendMouseMove(pageX(mouseX), pageY(mouseY));
        }
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (draggingPage && PhoneBrowser.browser() != null) {
            PhoneBrowser.browser().sendMouseMove(pageX(mouseX), pageY(mouseY));
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (showingPage() && inPage(mouseX, mouseY)) {
            PhoneBrowser.browser().sendMouseWheel(pageX(mouseX), pageY(mouseY), verticalAmount, 0);
            return true;
        }
        if (onStart) {
            startScroll = Math.max(0, startScroll - verticalAmount * 18);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (address.isFocused()) {
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                open(address.getText());
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ESCAPE && !onStart) {
                // Escape leaves the address bar first, as in a desktop browser.
                setFocused(null);
                address.setFocused(false);
                return true;
            }
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
        if (pageFocused && showingPage() && keyCode != GLFW.GLFW_KEY_ESCAPE) {
            PhoneBrowser.browser().sendKeyPress(keyCode, scanCode, modifiers);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (pageFocused && showingPage() && !address.isFocused()) {
            PhoneBrowser.browser().sendKeyRelease(keyCode, scanCode, modifiers);
            return true;
        }
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (pageFocused && showingPage() && !address.isFocused()) {
            PhoneBrowser.browser().sendKeyTyped(chr, modifiers);
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    /** For tests and other apps: whether the start page is showing. */
    public static boolean onStartPage() {
        return onStart;
    }

    @Nullable
    public static String currentUrl() {
        return PhoneBrowser.url();
    }
}
