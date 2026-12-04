package io.github.efkrdnz.blockphone.client.browser.cef;

import com.cinemamod.mcef.MCEFBrowser;
import io.github.efkrdnz.blockphone.client.browser.BrowserData;
import io.github.efkrdnz.blockphone.client.browser.BrowserIcons;
import io.github.efkrdnz.blockphone.client.handheld.HandheldPhone;
import io.github.efkrdnz.blockphone.client.screen.PhoneFrame;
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
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The Browser, full screen and sideways. Opening it turns the phone on its side and zooms in
 * until its screen fills yours; closing it does the same backwards. A bar at the top has the
 * address (which also searches) and the buttons; the page is a real Chromium page from MCEF,
 * with mouse and keyboard passed through. With no page open, a start page shows shortcuts,
 * bookmarks and recent pages.
 */
public class BrowserScreen extends Screen {
    public static final int CHROME = 0xFF26262F;
    public static final int ACCENT = 0xFF3A6FC4;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int MUTED = 0xFF9090A0;
    private static final int BAR = 16;
    private static final int BUTTON = 15;
    private static final int ROW = 20;
    private static final long OPEN_MS = 520;
    private static final long CLOSE_MS = 420;
    /** Share of the animation spent turning; the rest zooms. */
    private static final float TURN_PART = 0.45F;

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

    @Nullable
    private final Screen parent;
    private final List<Hit> hits = new ArrayList<>();
    private TextFieldWidget address;
    /** Keys go to the page after it was clicked, until the address bar is. */
    private boolean pageFocused;
    private double startScroll;
    private boolean draggingPage;
    private long openedAt = -1;
    private long closingAt = -1;
    @Nullable
    private Screen closeTo;

    public BrowserScreen(@Nullable Screen parent) {
        super(Text.translatable("app.blockphone.browser"));
        this.parent = parent;
        if (!PhoneBrowser.exists() && PhoneBrowser.url().isEmpty()) {
            onStart = true;
        }
    }

    @Override
    protected void init() {
        address = new TextFieldWidget(textRenderer, 3 * BUTTON + 8, 4, Math.max(20, width - 6 * BUTTON - 16), 10,
                Text.translatable("browser.blockphone.address"));
        address.setMaxLength(2048);
        address.setDrawsBackground(false);
        address.setPlaceholder(Text.translatable("browser.blockphone.search_hint").formatted(Formatting.GRAY));
        address.setText(onStart ? "" : addressText());
        addSelectableChild(address);
        if (openedAt < 0) {
            openedAt = Util.getMeasuringTimeMs();
            PhoneSounds.click();
        }
        if (onStart) {
            setInitialFocus(address);
        } else {
            PhoneBrowser.restore();
        }
        resizeBrowser();
    }

    @Override
    public void removed() {
        PhoneBrowser.unfocus();
        // Leaving with a page open: it carries on, sideways, on the phone in your hand.
        if (!onStart && PhoneBrowser.exists() && HandheldPhone.viewType() != BrowserHandheldView.class) {
            HandheldPhone.show(new BrowserHandheldView());
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static String addressText() {
        String search = BrowserData.searchText(PhoneBrowser.url());
        return search != null ? search : PhoneBrowser.url();
    }

    // ---- opening and closing ----

    /** 0 is the phone in your hand's position, 1 is full screen. */
    private float progress() {
        long now = Util.getMeasuringTimeMs();
        if (closingAt >= 0) {
            return 1 - MathHelper.clamp((now - closingAt) / (float) CLOSE_MS, 0, 1);
        }
        return MathHelper.clamp((now - openedAt) / (float) OPEN_MS, 0, 1);
    }

    private boolean fullyOpen() {
        return closingAt < 0 && progress() >= 1;
    }

    @Override
    public void close() {
        if (closingAt >= 0 || client == null) {
            return;
        }
        PhoneSounds.click();
        closeTo = parent;
        closingAt = Util.getMeasuringTimeMs();
        setFocused(null);
        address.setFocused(false);
        pageFocused = false;
        PhoneBrowser.unfocus();
    }

    private static float ease(float t) {
        t = MathHelper.clamp(t, 0, 1);
        return t * t * (3 - 2 * t);
    }

    // ---- layout ----

    private double scale() {
        return client.getWindow().getScaleFactor();
    }

    private void resizeBrowser() {
        int w = client.getWindow().getFramebufferWidth();
        int h = client.getWindow().getFramebufferHeight() - (int) Math.round(BAR * scale());
        PhoneBrowser.resize(w, h);
    }

    private boolean inPage(double mouseX, double mouseY) {
        return mouseY >= BAR && mouseY < height;
    }

    private int pageX(double mouseX) {
        return (int) (mouseX * scale());
    }

    private int pageY(double mouseY) {
        return (int) ((mouseY - BAR) * scale());
    }

    private boolean showingPage() {
        return fullyOpen() && !onStart && PhoneBrowser.browser() != null;
    }

    // ---- drawing ----

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        hits.clear();
        float p = progress();
        if (closingAt >= 0 && p <= 0) {
            client.setScreen(closeTo);
            return;
        }
        if (p < 1) {
            renderBackground(ctx, mouseX, mouseY, delta);
            renderTurning(ctx, p);
            return;
        }
        ctx.fill(0, 0, width, height, 0xFF15151C);
        renderPage(ctx, 0, BAR, width, height, mouseX, mouseY);
        renderBar(ctx, mouseX, mouseY);
        address.render(ctx, mouseX, mouseY, delta);
    }

    /** The phone turning on its side and growing until its screen is yours. */
    private void renderTurning(DrawContext ctx, float p) {
        PhoneFrame frame = PhoneFrame.centered(width, height);
        float turn = ease(p / TURN_PART);
        float zoom = ease((p - TURN_PART) / (1 - TURN_PART));
        float sw = frame.screenWidth();
        float sh = frame.screenBottom() - frame.screenTop();
        float scx = frame.screenLeft() + sw / 2;
        float scy = frame.screenTop() + sh / 2;
        // Sideways, the screen is sh wide and sw tall; grow it until it covers the window.
        float target = Math.max(width / sh, height / sw);
        float scale = MathHelper.lerp(zoom, 1, target);
        float cx = MathHelper.lerp(zoom, scx, width / 2f);
        float cy = MathHelper.lerp(zoom, scy, height / 2f);

        var matrices = ctx.getMatrices();
        matrices.push();
        matrices.translate(cx, cy, 0);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-90 * turn));
        matrices.scale(scale, scale, 1);
        matrices.translate(-scx, -scy, 0);
        frame.drawBody(ctx, false);
        ctx.fill(frame.screenLeft(), frame.screenTop(), frame.screenRight(), frame.screenBottom(), 0xFF15151C);
        matrices.pop();

        if (turn >= 1) {
            // Upright again on screen: draw the browser into the sideways screen.
            int w = Math.round(sh * scale);
            int h = Math.round(sw * scale);
            int x1 = Math.max(0, Math.round(cx - w / 2f));
            int y1 = Math.max(0, Math.round(cy - h / 2f));
            int x2 = Math.min(width, Math.round(cx + w / 2f));
            int y2 = Math.min(height, Math.round(cy + h / 2f));
            int bar = Math.max(2, Math.round(BAR * (y2 - y1) / (float) height));
            ctx.fill(x1, y1, x2, y1 + bar, CHROME);
            if (!onStart) {
                PhoneBrowser.draw(ctx, x1, y1 + bar, x2 - x1, y2 - y1 - bar, 1f);
            }
        }
    }

    private void renderBar(DrawContext ctx, int mouseX, int mouseY) {
        ctx.fill(0, 0, width, BAR, CHROME);
        ctx.fill(0, BAR - 1, width, BAR, 0xFF0B0B10);
        int fieldLeft = 3 * BUTTON + 4;
        int fieldRight = width - 3 * BUTTON - 4;
        ctx.fill(fieldLeft, 2, fieldRight, BAR - 3, address.isFocused() ? 0xFF101016 : 0xFF1A1A22);
        if (!address.isFocused() && !onStart && !PhoneBrowser.url().isEmpty()) {
            // Unfocused, show the address the way phones do: the site, or the words searched for.
            String url = PhoneBrowser.url();
            String search = BrowserData.searchText(url);
            String shown = search != null ? search : url.startsWith("https://") ? BrowserData.shortUrl(url) : url;
            address.setVisible(false);
            ctx.drawText(textRenderer, textRenderer.trimToWidth(shown, fieldRight - fieldLeft - 8), fieldLeft + 4, 4, 0xFFD0D0D8, false);
            hits.add(new Hit(fieldLeft, 0, fieldRight - fieldLeft, BAR, this::focusAddress));
        } else {
            address.setVisible(true);
        }

        boolean page = !onStart && !PhoneBrowser.url().isEmpty();
        boolean starred = page && BrowserData.isBookmarked(PhoneBrowser.url());
        button(ctx, 0, BrowserIcons.BACK, onStart ? !PhoneBrowser.url().isEmpty() : true, 0, mouseX, mouseY, this::back);
        button(ctx, BUTTON, BrowserIcons.FORWARD, !onStart && PhoneBrowser.canGoForward(), 0, mouseX, mouseY, PhoneBrowser::goForward);
        button(ctx, 2 * BUTTON, PhoneBrowser.loading() && !onStart ? BrowserIcons.STOP : BrowserIcons.RELOAD, page, 0, mouseX, mouseY,
                this::reload);
        button(ctx, width - 3 * BUTTON, starred ? BrowserIcons.STAR_FULL : BrowserIcons.STAR, page, starred ? 0xFFE8C040 : 0,
                mouseX, mouseY, this::star);
        button(ctx, width - 2 * BUTTON, BrowserIcons.HOME, !onStart, 0, mouseX, mouseY, this::home);
        button(ctx, width - BUTTON, BrowserIcons.PHONE, true, 0, mouseX, mouseY, this::close);

        if (PhoneBrowser.loading() && !onStart) {
            // A bar that sweeps along under the top bar while the page loads.
            int seg = width / 4;
            int x = (int) ((Util.getMeasuringTimeMs() / 3) % (width + seg)) - seg;
            ctx.fill(Math.max(0, x), BAR - 2, Math.min(width, x + seg), BAR, ACCENT);
        }
    }

    private void button(DrawContext ctx, int x, String[] icon, boolean enabled, int color, int mouseX, int mouseY, Runnable action) {
        boolean hover = enabled && mouseX >= x && mouseX < x + BUTTON && mouseY >= 0 && mouseY < BAR;
        if (hover) {
            ctx.fill(x + 1, 1, x + BUTTON - 1, BAR - 2, 0xFF34343F);
        }
        int c = !enabled ? 0xFF4A4A56 : color != 0 ? color : hover ? 0xFFFFFFFF : 0xFFC8C8D0;
        ScrollingAppScreen.drawPattern(ctx, icon, x + (BUTTON - 7) / 2, 4, c);
        if (enabled) {
            hits.add(new Hit(x, 0, BUTTON, BAR, action));
        }
    }

    private void renderPage(DrawContext ctx, int left, int top, int w, int bottom, int mouseX, int mouseY) {
        if (!PhoneBrowser.ready()) {
            drawCentered(ctx, Text.translatable("browser.blockphone.engine_loading"), top + 40, MUTED);
        } else if (onStart) {
            renderStart(ctx, top, bottom, mouseX, mouseY);
        } else {
            ctx.fill(left, top, left + w, bottom, 0xFFFFFFFF);
            if (!PhoneBrowser.draw(ctx, left, top, w, bottom - top, 1f)) {
                drawCentered(ctx, Text.translatable("browser.blockphone.loading"), top + 40, 0xFF707080);
            }
            String error = PhoneBrowser.error();
            if (error != null && !PhoneBrowser.loading()) {
                ctx.fill(left, top, left + w, bottom, 0xFF15151C);
                int y = top + 40;
                y += drawCentered(ctx, Text.translatable("browser.blockphone.error"), y, TEXT) + 4;
                y += drawCentered(ctx, Text.literal(error), y, MUTED) + 4;
                drawCentered(ctx, Text.translatable("browser.blockphone.error_hint"), y, MUTED);
            }
        }
    }

    /** Shortcuts, bookmarks and recent pages, in a column down the middle. */
    private void renderStart(DrawContext ctx, int top, int bottom, int mouseX, int mouseY) {
        int width = Math.min(this.width - 16, 300);
        int left = (this.width - width) / 2;
        ctx.enableScissor(0, top, this.width, bottom);
        int y = top + 14 - (int) startScroll;
        int start = y;

        int tile = 24;
        int slot = width / SHORTCUTS.size();
        for (int i = 0; i < SHORTCUTS.size(); i++) {
            Shortcut s = SHORTCUTS.get(i);
            int sx = left + i * slot;
            int x = sx + (slot - tile) / 2;
            boolean hover = mouseX >= sx && mouseX < sx + slot && mouseY >= y && mouseY < y + tile + 12 && mouseY >= top;
            ctx.fill(x - 1, y - 1, x + tile + 1, y + tile + 1, hover ? 0xFFFFFFFF : 0xFF0B0B10);
            ctx.fill(x, y, x + tile, y + tile, s.color());
            ctx.fill(x, y, x + tile, y + 1, 0x30FFFFFF);
            String letter = s.label().substring(0, 1);
            ctx.drawText(textRenderer, letter, x + (tile - textRenderer.getWidth(letter)) / 2, y + 8, TEXT, true);
            String label = textRenderer.trimToWidth(s.label(), slot - 2);
            ctx.drawText(textRenderer, label, sx + (slot - textRenderer.getWidth(label)) / 2, y + tile + 3, 0xFFC8C8D0, false);
            hits.add(new Hit(sx, y, slot, tile + 12, () -> open(s.url())));
        }
        y += tile + 22;

        List<BrowserData.Page> bookmarks = BrowserData.bookmarks();
        if (!bookmarks.isEmpty()) {
            ctx.drawText(textRenderer, Text.translatable("browser.blockphone.bookmarks"), left + 4, y, MUTED, false);
            y += 11;
            for (BrowserData.Page page : bookmarks) {
                y = pageRow(ctx, page, left, y, width, top, bottom, mouseX, mouseY);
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
        for (BrowserData.Page page : history.subList(0, Math.min(15, history.size()))) {
            y = pageRow(ctx, page, left, y, width, top, bottom, mouseX, mouseY);
        }
        ctx.disableScissor();
        int contentHeight = y - start + 20;
        startScroll = Math.max(0, Math.min(startScroll, Math.max(0, contentHeight - (bottom - top))));
    }

    private int pageRow(DrawContext ctx, BrowserData.Page page, int left, int y, int width, int top, int bottom,
                        int mouseX, int mouseY) {
        boolean hover = mouseX >= left && mouseX < left + width && mouseY >= y && mouseY < y + ROW && mouseY >= top && mouseY < bottom;
        if (hover) {
            ctx.fill(left, y, left + width, y + ROW, 0xFF1E1E28);
        }
        String site = BrowserData.shortUrl(page.url());
        int letterColor = 0xFF000000 | (site.hashCode() & 0x7F7F7F) | 0x303030;
        ctx.fill(left + 4, y + 4, left + 16, y + 16, letterColor);
        String letter = site.isEmpty() ? "?" : site.substring(0, 1).toUpperCase(Locale.ROOT);
        ctx.drawText(textRenderer, letter, left + 10 - textRenderer.getWidth(letter) / 2, y + 6, TEXT, false);
        int room = width - 24;
        String title = page.title().isEmpty() ? site : page.title();
        ctx.drawText(textRenderer, textRenderer.trimToWidth(title, room), left + 20, y + 2, TEXT, false);
        ctx.drawText(textRenderer, textRenderer.trimToWidth(site, room), left + 20, y + 11, MUTED, false);
        if (y + ROW > top && y < bottom) {
            hits.add(new Hit(left, Math.max(y, top), width, Math.min(y + ROW, bottom) - Math.max(y, top), () -> open(page.url())));
        }
        return y + ROW;
    }

    private int drawCentered(DrawContext ctx, Text text, int y, int color) {
        int h = 0;
        for (var line : textRenderer.wrapLines(text, Math.min(width - 20, 300))) {
            ctx.drawText(textRenderer, line, (width - textRenderer.getWidth(line)) / 2, y + h, color, false);
            h += 10;
        }
        return h;
    }

    // ---- actions ----

    private void focusAddress() {
        address.setVisible(true);
        address.setText(addressText());
        setFocused(address);
        address.setFocused(true);
        address.setSelectionStart(0);
        address.setSelectionEnd(address.getText().length());
        pageFocused = false;
        PhoneBrowser.unfocus();
    }

    /** Opens an address or searches for what was typed. */
    public void open(String typed) {
        String url = BrowserData.toUrl(typed);
        if (url.isEmpty() || !PhoneBrowser.ready()) {
            return;
        }
        onStart = false;
        resizeBrowser();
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
        setFocused(address);
        address.setFocused(true);
        pageFocused = false;
        PhoneBrowser.unfocus();
    }

    // ---- input ----

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!fullyOpen()) {
            return true;
        }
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
        if (!fullyOpen()) {
            return true;
        }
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
}
