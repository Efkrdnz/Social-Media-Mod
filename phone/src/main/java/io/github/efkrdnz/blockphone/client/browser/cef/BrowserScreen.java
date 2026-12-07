package io.github.efkrdnz.blockphone.client.browser.cef;

import com.cinemamod.mcef.MCEFBrowser;
import io.github.efkrdnz.blockphone.client.browser.BrowserData;
import io.github.efkrdnz.blockphone.client.browser.BrowserIcons;
import io.github.efkrdnz.blockphone.client.gallery.GalleryScreen;
import io.github.efkrdnz.blockphone.client.handheld.HandheldPhone;
import io.github.efkrdnz.blockphone.client.screen.PhoneFrame;
import io.github.efkrdnz.blockphone.client.screen.PhoneSounds;
import io.github.efkrdnz.blockphone.client.screen.ScrollingAppScreen;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Vector;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.cef.callback.CefFileDialogCallback;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The Browser, zoomed up from the phone until it fills your screen. Each tab is held upright
 * (tall, a phone-shaped page down the middle of your screen: sites use their phone layout, and
 * Reels and Shorts fit) or sideways (wide, the whole screen, for videos); the rotate button
 * turns it. Upright, the address is at the top and the buttons at the bottom, as on a phone;
 * sideways, everything is in one bar at the top. The tabs button shows every tab.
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
    private static final long TURN_MS = 260;
    /** Share of the sideways animation spent turning; the rest zooms. */
    private static final float TURN_PART = 0.45F;

    private record Shortcut(String label, String url, int color) {
    }

    private static final List<Shortcut> SHORTCUTS = List.of(
            new Shortcut("Google", "https://www.google.com", 0xFF3A6FC4),
            new Shortcut("YouTube", "https://m.youtube.com", 0xFFC04040),
            new Shortcut("Insta", "https://www.instagram.com", 0xFFC0407A),
            new Shortcut("Wikipedia", "https://en.wikipedia.org", 0xFF6A6A78),
            new Shortcut("MC Wiki", "https://minecraft.wiki", 0xFF3F8F4F));

    private record Hit(int x, int y, int w, int h, Runnable action) {
    }

    /** A line of the right-click menu; no action for one that only explains. */
    private record MenuItem(Text label, @Nullable Runnable action) {
    }

    @Nullable
    private final Screen parent;
    private final List<Hit> hits = new ArrayList<>();
    private TextFieldWidget address;
    /** Keys go to the page after it was clicked, until the address bar is. */
    private boolean pageFocused;
    private double startScroll;
    private double tabsScroll;
    private boolean showingTabs;
    private boolean draggingPage;
    private long openedAt = -1;
    private long closingAt = -1;
    /** When the phone was last turned between upright and sideways, for its little animation. */
    private long turnedAt = -1;
    /** The right-click menu, while it shows, and where. */
    @Nullable
    private List<MenuItem> menu;
    private double menuX;
    private double menuY;
    private final List<Hit> menuHits = new ArrayList<>();
    /** A message over the page (saving, saved...), until a time, with the Gallery tab to view. */
    @Nullable
    private static Text notice;
    private static long noticeUntil;
    @Nullable
    private static GalleryScreen.Tab noticeTab;

    // Layout, worked out in init: the phone-shaped panel and the page inside it.
    private boolean tall;
    private int panelX;
    private int panelW;
    private int pageTop;
    private int pageBottom;

    public BrowserScreen(@Nullable Screen parent) {
        super(Text.translatable("app.blockphone.browser"));
        this.parent = parent;
    }

    private static BrowserTab tab() {
        return PhoneBrowser.tab();
    }

    @Override
    protected void init() {
        layout();
        int fieldLeft = fieldLeft();
        address = new TextFieldWidget(textRenderer, fieldLeft + 4, 4, Math.max(20, fieldRight() - fieldLeft - 8), 10,
                Text.translatable("browser.blockphone.address"));
        address.setMaxLength(2048);
        address.setDrawsBackground(false);
        address.setPlaceholder(Text.translatable("browser.blockphone.search_hint").formatted(Formatting.GRAY));
        address.setText(tab().onStart() ? "" : addressText());
        addSelectableChild(address);
        if (openedAt < 0) {
            openedAt = Util.getMeasuringTimeMs();
            PhoneSounds.click();
        }
        if (tab().onStart() && !showingTabs) {
            setInitialFocus(address);
        } else {
            PhoneBrowser.restore();
        }
        resizeBrowser();
    }

    /** The phone's screen shape, so the upright page has the shape the phone grows into. */
    private float phoneShape() {
        PhoneFrame frame = PhoneFrame.centered(width, height);
        return frame.screenWidth() / (float) (frame.screenBottom() - frame.screenTop());
    }

    private void layout() {
        tall = tab().tall();
        panelW = tall ? Math.min(width, Math.round(height * phoneShape())) : width;
        panelX = (width - panelW) / 2;
        pageTop = BAR;
        pageBottom = height - (tall ? BAR : 0);
    }

    private int fieldLeft() {
        return tall ? panelX + 3 : panelX + 3 * BUTTON + 4;
    }

    private int fieldRight() {
        return tall ? panelX + panelW - BUTTON - 3 : panelX + panelW - 6 * BUTTON - 4;
    }

    /** Lays everything out again after the tab or its shape changed. */
    private void relayout() {
        String typed = address != null && address.isFocused() ? address.getText() : null;
        clearAndInit();
        if (typed != null) {
            address.setText(typed);
        }
    }

    /**
     * Shows a message over the page; {@code open} adds a button to see it in the Gallery.
     *
     * @return false if the Browser is not on screen, so the message was not shown
     */
    static boolean notice(Text message, @Nullable GalleryScreen.Tab open) {
        if (!(MinecraftClient.getInstance().currentScreen instanceof BrowserScreen)) {
            return false;
        }
        notice = message;
        noticeTab = open;
        noticeUntil = Util.getMeasuringTimeMs() + (open != null ? 5000L : 3500L);
        return true;
    }

    /**
     * The page said what was under the mouse when it was right-clicked: offer to save the
     * picture or video, or to open the picture or link in a new tab.
     */
    static void mediaMenu(BrowserTab tab, String img, String video, String link) {
        if (!(MinecraftClient.getInstance().currentScreen instanceof BrowserScreen screen) || tab != tab()) {
            return;
        }
        List<MenuItem> items = new ArrayList<>();
        if (!video.isEmpty()) {
            if (video.startsWith("http") || video.startsWith("data:")) {
                items.add(new MenuItem(Text.translatable("browser.blockphone.menu.save_video"), () -> BrowserDownloads.save(tab, video)));
            } else {
                items.add(new MenuItem(Text.translatable("browser.blockphone.menu.video_streamed"), null));
            }
        }
        if (img.startsWith("http") || img.startsWith("data:")) {
            items.add(new MenuItem(Text.translatable("browser.blockphone.menu.save_photo"), () -> BrowserDownloads.save(tab, img)));
            if (img.startsWith("http")) {
                items.add(new MenuItem(Text.translatable("browser.blockphone.menu.open_photo"), () -> PhoneBrowser.openFrom(tab.browser, img)));
            }
        }
        if (link.startsWith("http")) {
            BrowserDownloads.Kind kind = BrowserDownloads.kindOf(null, null, link);
            if (kind != null && !link.equals(img) && !link.equals(video)) {
                items.add(new MenuItem(Text.translatable(kind == BrowserDownloads.Kind.PHOTO ? "browser.blockphone.menu.save_photo"
                        : "browser.blockphone.menu.save_video"), () -> BrowserDownloads.save(tab, link)));
            }
            items.add(new MenuItem(Text.translatable("browser.blockphone.menu.open_link"), () -> PhoneBrowser.openFrom(tab.browser, link)));
        }
        screen.menu = items.isEmpty() ? null : items;
    }

    /** A page asked for a new window, which opened as a tab: show it. */
    static void tabOpened() {
        if (MinecraftClient.getInstance().currentScreen instanceof BrowserScreen screen) {
            screen.showingTabs = false;
            screen.pageFocused = true;
            screen.relayout();
        }
    }

    /**
     * A page asked for a file to upload: let the player choose one of their photos or
     * videos from the gallery, then come back to the page.
     */
    static void pickFile(boolean photos, boolean videos, CefFileDialogCallback callback) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!(client.currentScreen instanceof BrowserScreen screen) || !screen.fullyOpen()) {
            callback.Cancel();
            return;
        }
        if (!FileDialogFix.ensure()) {
            // This build of Chromium cannot be handed files: say so rather than pretend.
            callback.Cancel();
            if (client.player != null) {
                client.player.sendMessage(Text.translatable("browser.blockphone.upload_unsupported"), true);
            }
            return;
        }
        // Every tab is always offered: a site's list of file types is only a hint (plenty
        // list pictures alone and take videos fine), and a site that can't take a file says
        // so itself. The picker opens on what the site asked for.
        client.setScreen(GalleryScreen.mediaPicker(screen, Text.translatable("browser.blockphone.pick_file"), true, true,
                videos && !photos ? GalleryScreen.Tab.VIDEOS : GalleryScreen.Tab.PHOTOS,
                file -> {
                    callback.Continue(new Vector<>(List.of(file.toAbsolutePath().toString())));
                    client.setScreen(screen);
                    screen.pageFocused = true;
                },
                callback::Cancel));
    }

    @Override
    public void removed() {
        // Leaving with a page open: it carries on in the phone in your hand, still playing.
        if (!tab().onStart() && PhoneBrowser.exists()) {
            if (HandheldPhone.viewType() != BrowserHandheldView.class) {
                HandheldPhone.show(new BrowserHandheldView());
            }
            PhoneBrowser.keepPlaying();
        } else {
            PhoneBrowser.unfocus();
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
        showingTabs = false;
        closingAt = Util.getMeasuringTimeMs();
        setFocused(null);
        address.setFocused(false);
        pageFocused = false;
        PhoneBrowser.notePlaying();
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
        PhoneBrowser.resize((int) Math.round(panelW * scale()), (int) Math.round((pageBottom - pageTop) * scale()));
    }

    private boolean inPage(double mouseX, double mouseY) {
        return mouseX >= panelX && mouseX < panelX + panelW && mouseY >= pageTop && mouseY < pageBottom;
    }

    /** In the page's own pixels, which may be more than the screen's (see {@link BrowserTab#renderScale}). */
    private int pageX(double mouseX) {
        return (int) ((mouseX - panelX) * scale() * tab().renderScale);
    }

    private int pageY(double mouseY) {
        return (int) ((mouseY - pageTop) * scale() * tab().renderScale);
    }

    private boolean showingPage() {
        return fullyOpen() && !showingTabs && !tab().onStart() && PhoneBrowser.browser() != null;
    }

    // ---- drawing ----

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        hits.clear();
        float p = progress();
        if (closingAt >= 0 && p <= 0) {
            client.setScreen(parent);
            return;
        }
        if (p < 1) {
            renderBackground(ctx, mouseX, mouseY, delta);
            renderZooming(ctx, p);
            return;
        }
        if (tall) {
            renderBackground(ctx, mouseX, mouseY, delta);
        }
        float turning = turnedAt < 0 ? 1 : MathHelper.clamp((Util.getMeasuringTimeMs() - turnedAt) / (float) TURN_MS, 0, 1);
        var matrices = ctx.getMatrices();
        matrices.push();
        if (turning < 1) {
            // Just turned: the new shape swings in from the old one.
            float t = ease(turning);
            matrices.translate(width / 2f, height / 2f, 0);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((tall ? -90 : 90) * (1 - t)));
            float s = MathHelper.lerp(t, 0.6F, 1);
            matrices.scale(s, s, 1);
            matrices.translate(-width / 2f, -height / 2f, 0);
        }
        ctx.fill(panelX, 0, panelX + panelW, height, 0xFF15151C);
        if (tall) {
            ctx.fill(panelX - 1, 0, panelX, height, 0xFF0B0B10);
            ctx.fill(panelX + panelW, 0, panelX + panelW + 1, height, 0xFF0B0B10);
        }
        if (showingTabs) {
            renderTabs(ctx, mouseX, mouseY);
        } else {
            renderPage(ctx, mouseX, mouseY);
        }
        renderBars(ctx, mouseX, mouseY);
        if (!showingTabs) {
            address.render(ctx, mouseX, mouseY, delta);
            renderShareHint(ctx);
            renderNotice(ctx, mouseX, mouseY);
            renderMenu(ctx, mouseX, mouseY);
        }
        matrices.pop();
    }

    /**
     * The phone growing until its screen is the browser. Sideways tabs turn the phone on its
     * side first; upright ones grow straight up.
     */
    private void renderZooming(DrawContext ctx, float p) {
        PhoneFrame frame = PhoneFrame.centered(width, height);
        float turn = tall ? 0 : ease(p / TURN_PART);
        float zoom = tall ? ease(p) : ease((p - TURN_PART) / (1 - TURN_PART));
        float sw = frame.screenWidth();
        float sh = frame.screenBottom() - frame.screenTop();
        float scx = frame.screenLeft() + sw / 2;
        float scy = frame.screenTop() + sh / 2;
        // Upright the screen grows to the window's height; sideways (sh wide, sw tall) it covers the window.
        float target = tall ? height / sh : Math.max(width / sh, height / sw);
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

        if (tall || turn >= 1) {
            // Square to the screen: draw the browser into the phone's screen as it grows.
            int w = Math.round((tall ? sw : sh) * scale);
            int h = Math.round((tall ? sh : sw) * scale);
            int x1 = Math.max(0, Math.round(cx - w / 2f));
            int y1 = Math.max(0, Math.round(cy - h / 2f));
            int x2 = Math.min(width, Math.round(cx + w / 2f));
            int y2 = Math.min(height, Math.round(cy + h / 2f));
            int bar = Math.max(2, Math.round(BAR * (y2 - y1) / (float) height));
            int bottomBar = tall ? bar : 0;
            ctx.fill(x1, y1, x2, y1 + bar, CHROME);
            ctx.fill(x1, y2 - bottomBar, x2, y2, CHROME);
            if (!tab().onStart()) {
                PhoneBrowser.draw(ctx, x1, y1 + bar, x2 - x1, y2 - y1 - bar - bottomBar);
            }
        }
    }

    /**
     * While a photo or video from the gallery waits for the page to ask for it: a strip along
     * the bottom of the page saying how to get there. Its X drops it.
     */
    /** Saving and saved messages, and how far a download has got, at the top of the page. */
    private void renderNotice(DrawContext ctx, int mouseX, int mouseY) {
        int done = BrowserDownloads.progress();
        if (done >= 0) {
            int w = panelW * Math.max(3, done) / 100;
            ctx.fill(panelX, pageTop, panelX + w, pageTop + 2, ACCENT);
        }
        if (notice == null || Util.getMeasuringTimeMs() > noticeUntil) {
            return;
        }
        Text view = noticeTab != null ? Text.translatable("browser.blockphone.save.view") : null;
        int viewW = view == null ? 0 : textRenderer.getWidth(view) + 10;
        int w = Math.min(panelW - 8, textRenderer.getWidth(notice) + 10 + viewW);
        int x = panelX + (panelW - w) / 2;
        int y = pageTop + 6;
        var lines = textRenderer.wrapLines(notice, w - 10 - viewW);
        int h = 5 + lines.size() * 9;
        ctx.fill(x, y, x + w, y + h, 0xE8101016);
        ctx.fill(x, y + h - 1, x + w, y + h, ACCENT);
        for (int i = 0; i < lines.size(); i++) {
            ctx.drawText(textRenderer, lines.get(i), x + 5, y + 3 + i * 9, TEXT, false);
        }
        if (view != null) {
            int vx = x + w - viewW;
            boolean over = mouseX >= vx && mouseX < x + w && mouseY >= y && mouseY < y + h;
            ctx.fill(vx, y, x + w, y + h - 1, over ? 0xFF4A80D8 : ACCENT);
            ctx.drawText(textRenderer, view, vx + 5, y + (h - 8) / 2, TEXT, false);
            GalleryScreen.Tab tab = noticeTab;
            hits.add(new Hit(vx, y, viewW, h, () -> {
                notice = null;
                client.setScreen(new GalleryScreen(this, tab));
            }));
        }
    }

    private void renderMenu(DrawContext ctx, int mouseX, int mouseY) {
        menuHits.clear();
        if (menu == null) {
            return;
        }
        int w = 0;
        for (MenuItem item : menu) {
            w = Math.max(w, textRenderer.getWidth(item.label()) + 12);
        }
        w = Math.min(w, panelW - 8);
        int h = menu.size() * 14 + 2;
        int x = (int) MathHelper.clamp(menuX, panelX + 4, panelX + panelW - 4 - w);
        int y = (int) MathHelper.clamp(menuY, pageTop + 2, pageBottom - 2 - h);
        ctx.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF0B0B10);
        ctx.fill(x, y, x + w, y + h, CHROME);
        int rowY = y + 1;
        for (MenuItem item : menu) {
            boolean over = item.action() != null && mouseX >= x && mouseX < x + w && mouseY >= rowY && mouseY < rowY + 14;
            if (over) {
                ctx.fill(x, rowY, x + w, rowY + 14, ACCENT);
            }
            String label = textRenderer.trimToWidth(item.label().getString(), w - 12);
            ctx.drawText(textRenderer, label, x + 6, rowY + 3, item.action() != null ? TEXT : MUTED, false);
            if (item.action() != null) {
                Runnable action = item.action();
                menuHits.add(new Hit(x, rowY, w, 14, action));
            }
            rowY += 14;
        }
    }

    private void renderShareHint(DrawContext ctx) {
        Text hint = PhoneBrowser.shareHint(tab());
        if (hint == null || tab().onStart()) {
            return;
        }
        int left = panelX + 4;
        int right = panelX + panelW - 4;
        var lines = textRenderer.wrapLines(hint, right - left - 18);
        int h = lines.size() * 9 + 6;
        int top = pageBottom - h - 4;
        ctx.fill(left, top, right, top + h, 0xE0101016);
        ctx.fill(left, top, left + 2, top + h, ACCENT);
        int y = top + 4;
        for (var line : lines) {
            ctx.drawText(textRenderer, line, left + 6, y, TEXT, false);
            y += 9;
        }
        ctx.drawText(textRenderer, "x", right - 9, top + 4, MUTED, false);
        hits.add(new Hit(right - 14, top, 14, h, PhoneBrowser::cancelShare));
    }

    private void renderBars(DrawContext ctx, int mouseX, int mouseY) {
        int right = panelX + panelW;
        ctx.fill(panelX, 0, right, BAR, CHROME);
        ctx.fill(panelX, BAR - 1, right, BAR, 0xFF0B0B10);
        boolean start = tab().onStart();
        boolean page = !start && !PhoneBrowser.url().isEmpty();
        boolean starred = page && BrowserData.isBookmarked(PhoneBrowser.url());
        int fieldLeft = fieldLeft();
        int fieldRight = fieldRight();

        if (showingTabs) {
            Text heading = Text.translatable("browser.blockphone.tabs", PhoneBrowser.tabs().size());
            ctx.drawText(textRenderer, heading, fieldLeft + 4, 4, TEXT, false);
        } else {
            ctx.fill(fieldLeft, 2, fieldRight, BAR - 3, address.isFocused() ? 0xFF101016 : 0xFF1A1A22);
            if (!address.isFocused() && page) {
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
        }

        boolean canBack = showingTabs || (start ? !PhoneBrowser.url().isEmpty() : true);
        Button back = new Button(BrowserIcons.BACK, canBack, 0, this::back);
        Button forward = new Button(BrowserIcons.FORWARD, !showingTabs && !start && PhoneBrowser.canGoForward(), 0, PhoneBrowser::goForward);
        Button reload = new Button(PhoneBrowser.loading() && !start ? BrowserIcons.STOP : BrowserIcons.RELOAD,
                !showingTabs && page, 0, this::reload);
        Button star = new Button(starred ? BrowserIcons.STAR_FULL : BrowserIcons.STAR, !showingTabs && page,
                starred ? 0xFFE8C040 : 0, this::star);
        Button home = new Button(BrowserIcons.HOME, showingTabs || !start, 0, this::home);
        Button tabs = new Button(null, true, showingTabs ? ACCENT : 0, this::toggleTabs);
        Button rotate = new Button(BrowserIcons.ROTATE, true, 0, this::rotate);
        boolean desktop = tab().desktop();
        Button desktopSite = new Button(BrowserIcons.DESKTOP, !showingTabs, desktop ? ACCENT : 0, this::toggleDesktop);
        Button phone = new Button(BrowserIcons.PHONE, true, 0, this::close);

        if (tall) {
            button(ctx, right - BUTTON, 0, phone, mouseX, mouseY);
            // The other buttons go in a bar along the bottom, as on a phone.
            int top = height - BAR;
            ctx.fill(panelX, top, right, height, CHROME);
            ctx.fill(panelX, top, right, top + 1, 0xFF0B0B10);
            Button[] row = {back, forward, reload, star, home, tabs, desktopSite, rotate};
            float slot = panelW / (float) row.length;
            for (int i = 0; i < row.length; i++) {
                button(ctx, panelX + Math.round(i * slot + (slot - BUTTON) / 2), top, row[i], mouseX, mouseY);
            }
        } else {
            button(ctx, panelX, 0, back, mouseX, mouseY);
            button(ctx, panelX + BUTTON, 0, forward, mouseX, mouseY);
            button(ctx, panelX + 2 * BUTTON, 0, reload, mouseX, mouseY);
            button(ctx, right - 6 * BUTTON, 0, star, mouseX, mouseY);
            button(ctx, right - 5 * BUTTON, 0, desktopSite, mouseX, mouseY);
            button(ctx, right - 4 * BUTTON, 0, home, mouseX, mouseY);
            button(ctx, right - 3 * BUTTON, 0, tabs, mouseX, mouseY);
            button(ctx, right - 2 * BUTTON, 0, rotate, mouseX, mouseY);
            button(ctx, right - BUTTON, 0, phone, mouseX, mouseY);
        }

        if (PhoneBrowser.loading() && !start && !showingTabs) {
            // A bar that sweeps along under the top bar while the page loads.
            int seg = panelW / 4;
            int x = (int) ((Util.getMeasuringTimeMs() / 3) % (panelW + seg)) - seg;
            ctx.fill(panelX + Math.max(0, x), BAR - 2, panelX + Math.min(panelW, x + seg), BAR, ACCENT);
        }
    }

    /** A toolbar button; a null icon draws the tab count in a box, as phones do. */
    private record Button(String[] icon, boolean enabled, int color, Runnable action) {
    }

    private void button(DrawContext ctx, int x, int y, Button b, int mouseX, int mouseY) {
        boolean hover = b.enabled() && mouseX >= x && mouseX < x + BUTTON && mouseY >= y && mouseY < y + BAR;
        if (hover) {
            ctx.fill(x + 1, y + 1, x + BUTTON - 1, y + BAR - 2, 0xFF34343F);
        }
        int c = !b.enabled() ? 0xFF4A4A56 : b.color() != 0 ? b.color() : hover ? 0xFFFFFFFF : 0xFFC8C8D0;
        if (b.icon() != null) {
            ScrollingAppScreen.drawPattern(ctx, b.icon(), x + (BUTTON - 7) / 2, y + 4, c);
        } else {
            int bx = x + 2;
            int by = y + 2;
            ctx.fill(bx, by, bx + 11, by + 11, c);
            ctx.fill(bx + 1, by + 1, bx + 10, by + 10, CHROME);
            String count = String.valueOf(PhoneBrowser.tabs().size());
            ctx.drawText(textRenderer, count, bx + 6 - textRenderer.getWidth(count) / 2, by + 2, c, false);
        }
        if (b.enabled()) {
            hits.add(new Hit(x, y, BUTTON, BAR, b.action()));
        }
    }

    private void renderPage(DrawContext ctx, int mouseX, int mouseY) {
        int left = panelX;
        int w = panelW;
        if (!PhoneBrowser.ready()) {
            drawCentered(ctx, Text.translatable("browser.blockphone.engine_loading"), pageTop + 40, MUTED);
        } else if (tab().onStart()) {
            renderStart(ctx, mouseX, mouseY);
        } else {
            ctx.fill(left, pageTop, left + w, pageBottom, 0xFFFFFFFF);
            if (!PhoneBrowser.draw(ctx, left, pageTop, w, pageBottom - pageTop)) {
                drawCentered(ctx, Text.translatable("browser.blockphone.loading"), pageTop + 40, 0xFF707080);
            }
            String error = PhoneBrowser.error();
            if (error != null && !PhoneBrowser.loading()) {
                ctx.fill(left, pageTop, left + w, pageBottom, 0xFF15151C);
                int y = pageTop + 40;
                y += drawCentered(ctx, Text.translatable("browser.blockphone.error"), y, TEXT) + 4;
                y += drawCentered(ctx, Text.literal(error), y, MUTED) + 4;
                drawCentered(ctx, Text.translatable("browser.blockphone.error_hint"), y, MUTED);
            }
        }
    }

    /** Shortcuts, bookmarks and recent pages, in a column down the middle. */
    private void renderStart(DrawContext ctx, int mouseX, int mouseY) {
        int top = pageTop;
        int bottom = pageBottom;
        int width = Math.min(panelW - 16, 300);
        int left = panelX + (panelW - width) / 2;
        ctx.enableScissor(panelX, top, panelX + panelW, bottom);
        int y = top + 14 - (int) startScroll;
        int start = y;

        // As many shortcuts in a row as fit with their names; more rows when narrow.
        int perRow = Math.max(3, Math.min(SHORTCUTS.size(), width / 52));
        int slot = width / perRow;
        int tile = 24;
        int rows = (SHORTCUTS.size() + perRow - 1) / perRow;
        for (int i = 0; i < SHORTCUTS.size(); i++) {
            Shortcut s = SHORTCUTS.get(i);
            int inRow = Math.min(perRow, SHORTCUTS.size() - (i / perRow) * perRow);
            int sx = left + (width - inRow * slot) / 2 + (i % perRow) * slot;
            int ty = y + (i / perRow) * (tile + 18);
            int x = sx + (slot - tile) / 2;
            boolean hover = mouseX >= sx && mouseX < sx + slot && mouseY >= ty && mouseY < ty + tile + 12 && mouseY >= top;
            ctx.fill(x - 1, ty - 1, x + tile + 1, ty + tile + 1, hover ? 0xFFFFFFFF : 0xFF0B0B10);
            ctx.fill(x, ty, x + tile, ty + tile, s.color());
            ctx.fill(x, ty, x + tile, ty + 1, 0x30FFFFFF);
            String letter = s.label().substring(0, 1);
            ctx.drawText(textRenderer, letter, x + (tile - textRenderer.getWidth(letter) + 1) / 2, ty + 8, TEXT, true);
            String label = textRenderer.trimToWidth(s.label(), slot - 1);
            ctx.drawText(textRenderer, label, sx + (slot - textRenderer.getWidth(label)) / 2, ty + tile + 3, 0xFFC8C8D0, false);
            hits.add(new Hit(sx, ty, slot, tile + 12, () -> open(s.url())));
        }
        y += rows * (tile + 18) + 4;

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
        drawLetter(ctx, site, left + 4, y + 4, 12);
        int room = width - 24;
        String title = page.title().isEmpty() ? site : page.title();
        ctx.drawText(textRenderer, textRenderer.trimToWidth(title, room), left + 20, y + 2, TEXT, false);
        ctx.drawText(textRenderer, textRenderer.trimToWidth(site, room), left + 20, y + 11, MUTED, false);
        if (y + ROW > top && y < bottom) {
            hits.add(new Hit(left, Math.max(y, top), width, Math.min(y + ROW, bottom) - Math.max(y, top), () -> open(page.url())));
        }
        return y + ROW;
    }

    /** A coloured square with a site's first letter, standing in for its icon. */
    private void drawLetter(DrawContext ctx, String site, int x, int y, int size) {
        int color = 0xFF000000 | (site.hashCode() & 0x7F7F7F) | 0x303030;
        ctx.fill(x, y, x + size, y + size, color);
        String letter = site.isEmpty() ? "+" : site.substring(0, 1).toUpperCase(Locale.ROOT);
        ctx.drawText(textRenderer, letter, x + (size - textRenderer.getWidth(letter) + 1) / 2, y + (size - 7) / 2, TEXT, false);
    }

    /** Every tab as a card with a live preview: tap one to switch, x to close, + for a new tab. */
    private void renderTabs(DrawContext ctx, int mouseX, int mouseY) {
        int top = pageTop;
        int bottom = pageBottom;
        ctx.enableScissor(panelX, top, panelX + panelW, bottom);
        int pad = 6;
        int y = top + pad - (int) tabsScroll;
        int start = y;

        // A "new tab" button across the top.
        int nx = panelX + pad;
        int nw = panelW - 2 * pad;
        boolean canNew = PhoneBrowser.canOpenTab();
        boolean nh = mouseX >= nx && mouseX < nx + nw && mouseY >= y && mouseY < y + 16 && mouseY >= top && mouseY < bottom;
        ctx.fill(nx, y, nx + nw, y + 16, nh ? 0xFF2E2E3A : 0xFF22222C);
        Text label = Text.translatable(canNew ? "browser.blockphone.new_tab" : "browser.blockphone.new_tab_full");
        int lw = textRenderer.getWidth(label) + 10;
        ScrollingAppScreen.drawPattern(ctx, BrowserIcons.PLUS, nx + (nw - lw) / 2, y + 4, ACCENT);
        ctx.drawText(textRenderer, label, nx + (nw - lw) / 2 + 10, y + 4, TEXT, false);
        hits.add(new Hit(nx, Math.max(y, top), nw, 16, this::newTab));
        y += 16 + pad;

        List<BrowserTab> tabs = PhoneBrowser.tabs();
        int cols = tall ? 2 : Math.max(2, Math.min(4, panelW / 140));
        int cardW = (panelW - pad * (cols + 1)) / cols;
        int thumbH = Math.round(cardW * (tall ? 1.3F : 0.62F));
        int cardH = 12 + thumbH;
        for (int i = 0; i < tabs.size(); i++) {
            BrowserTab t = tabs.get(i);
            int index = i;
            int cx = panelX + pad + (i % cols) * (cardW + pad);
            int cy = y + (i / cols) * (cardH + pad);
            if (cy + cardH < top || cy > bottom) {
                continue;
            }
            boolean current = i == PhoneBrowser.currentIndex();
            boolean hover = mouseX >= cx && mouseX < cx + cardW && mouseY >= cy && mouseY < cy + cardH && mouseY >= top && mouseY < bottom;
            ctx.fill(cx - 1, cy - 1, cx + cardW + 1, cy + cardH + 1, current ? ACCENT : hover ? 0xFF6A6A78 : 0xFF0B0B10);
            ctx.fill(cx, cy, cx + cardW, cy + 12, current ? 0xFF2C3E60 : 0xFF2A2A34);
            String name = t.onStart() ? Text.translatable("browser.blockphone.new_tab_title").getString() : t.title();
            ctx.drawText(textRenderer, textRenderer.trimToWidth(name, cardW - 16), cx + 3, cy + 2, TEXT, false);
            int xx = cx + cardW - 10;
            boolean xHover = mouseX >= xx - 2 && mouseX < xx + 9 && mouseY >= cy && mouseY < cy + 12;
            ScrollingAppScreen.drawPattern(ctx, BrowserIcons.CLOSE, xx, cy + 3, xHover ? 0xFFFF8080 : 0xFFB0B0BC);
            ctx.fill(cx, cy + 12, cx + cardW, cy + cardH, 0xFF1E1E28);
            if (t.onStart() || !t.drawPreview(ctx, cx, cy + 12, cardW, thumbH)) {
                drawLetter(ctx, t.onStart() ? "" : BrowserData.shortUrl(t.url()), cx + (cardW - 16) / 2, cy + 12 + (thumbH - 16) / 2, 16);
            }
            // The close button is checked first, as it sits on the card.
            hits.add(new Hit(xx - 3, Math.max(cy, top), 13, 12, () -> {
                PhoneBrowser.closeTab(index);
                relayout();
            }));
            hits.add(new Hit(cx, Math.max(cy, top), cardW, Math.min(cy + cardH, bottom) - Math.max(cy, top), () -> selectTab(index)));
        }
        int rows = (tabs.size() + cols - 1) / cols;
        y += rows * (cardH + pad);
        ctx.disableScissor();
        int contentHeight = y - start + pad;
        tabsScroll = Math.max(0, Math.min(tabsScroll, Math.max(0, contentHeight - (bottom - top))));
    }

    private int drawCentered(DrawContext ctx, Text text, int y, int color) {
        int h = 0;
        for (var line : textRenderer.wrapLines(text, Math.min(panelW - 20, 300))) {
            ctx.drawText(textRenderer, line, panelX + (panelW - textRenderer.getWidth(line)) / 2, y + h, color, false);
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

    /** Opens an address or searches for what was typed, in the current tab. */
    public void open(String typed) {
        String url = BrowserData.toUrl(typed);
        if (url.isEmpty() || !PhoneBrowser.ready()) {
            return;
        }
        showingTabs = false;
        resizeBrowser();
        PhoneBrowser.load(url);
        resizeBrowser();
        address.setText(typed.strip());
        setFocused(null);
        address.setFocused(false);
        pageFocused = true;
    }

    private void back() {
        if (showingTabs) {
            showingTabs = false;
            relayout();
        } else if (tab().onStart()) {
            // Back from the start page returns to the page that was open in this tab.
            tab().start = false;
            PhoneBrowser.restore();
            relayout();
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
        showingTabs = false;
        tab().start = true;
        startScroll = 0;
        PhoneBrowser.unfocus();
        relayout();
        setFocused(address);
        address.setFocused(true);
        pageFocused = false;
    }

    private void toggleTabs() {
        showingTabs = !showingTabs;
        tabsScroll = 0;
        pageFocused = false;
        PhoneBrowser.unfocus();
        relayout();
    }

    private void newTab() {
        PhoneBrowser.newTab();
        showingTabs = false;
        startScroll = 0;
        relayout();
        setFocused(address);
        address.setFocused(true);
    }

    private void selectTab(int index) {
        PhoneBrowser.select(index);
        showingTabs = false;
        pageFocused = !tab().onStart();
        relayout();
    }

    /**
     * Asks sites for their computer version (or back to the phone one). The computer
     * version needs room, so an upright phone is turned sideways.
     */
    private void toggleDesktop() {
        boolean desktop = !tab().desktop();
        if (desktop && tab().tall()) {
            tab().tall = false;
            turnedAt = Util.getMeasuringTimeMs();
        }
        // Lay out the new shape first, so the page reloads at the size it will be shown.
        relayout();
        tab().setDesktop(desktop);
    }

    /** Turns the phone: upright for most sites, Reels and Shorts; sideways for videos. */
    private void rotate() {
        tab().tall = !tab().tall();
        turnedAt = Util.getMeasuringTimeMs();
        relayout();
    }

    // ---- input ----

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!fullyOpen()) {
            return true;
        }
        if (menu != null) {
            // Any click closes the menu; one on a line also does what it says.
            menu = null;
            for (Hit hit : List.copyOf(menuHits)) {
                if (button == 0 && mouseX >= hit.x && mouseX < hit.x + hit.w && mouseY >= hit.y && mouseY < hit.y + hit.h) {
                    PhoneSounds.click();
                    hit.action.run();
                }
            }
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
            if (button == 1) {
                menuX = mouseX;
                menuY = mouseY;
            }
            browser.sendMousePress(pageX(mouseX), pageY(mouseY), button);
            draggingPage = true;
            return true;
        }
        if (tall && (mouseX < panelX || mouseX >= panelX + panelW)) {
            // A click beside the phone puts the page away, like clicking outside a window.
            pageFocused = false;
            PhoneBrowser.unfocus();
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
            // Scrolling is in the page's pixels: scale it so a notch scrolls as far however sharp the page is.
            PhoneBrowser.browser().sendMouseWheel(pageX(mouseX), pageY(mouseY), verticalAmount * tab().renderScale, 0);
            return true;
        }
        if (showingTabs) {
            tabsScroll = Math.max(0, tabsScroll - verticalAmount * 24);
            return true;
        }
        if (tab().onStart()) {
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
        if (showingTabs && keyCode == GLFW.GLFW_KEY_ESCAPE) {
            back();
            return true;
        }
        if (menu != null && keyCode == GLFW.GLFW_KEY_ESCAPE) {
            menu = null;
            return true;
        }
        if (address.isFocused()) {
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                open(address.getText());
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ESCAPE && !tab().onStart()) {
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
