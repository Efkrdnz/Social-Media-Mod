package io.github.efkrdnz.blockphone.client.browser.cef;

import com.cinemamod.mcef.MCEF;
import com.cinemamod.mcef.MCEFBrowser;
import com.mojang.blaze3d.systems.RenderSystem;
import io.github.efkrdnz.blockphone.BlockPhone;
import io.github.efkrdnz.blockphone.client.browser.BrowserData;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import org.cef.browser.CefBrowser;
import org.cef.browser.CefFrame;
import org.cef.handler.CefDisplayHandlerAdapter;
import org.cef.handler.CefLifeSpanHandlerAdapter;
import org.cef.handler.CefLoadHandler;
import org.cef.handler.CefLoadHandlerAdapter;
import org.cef.handler.CefRequestHandlerAdapter;
import org.cef.handler.CefResourceRequestHandler;
import org.cef.handler.CefResourceRequestHandlerAdapter;
import org.cef.misc.BoolRef;
import org.cef.network.CefCookieManager;
import org.cef.network.CefRequest;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * The phone's one browser tab: a Chromium browser from MCEF, drawn off screen into a texture.
 * It lives on while the phone is closed, so a page is still there when you come back, but is
 * closed after a few minutes out of sight to free its memory; the address is kept and loaded
 * again next time.
 */
public final class PhoneBrowser {
    /** Chrome on Android, so sites send their phone version. */
    private static final String MOBILE_AGENT = "Mozilla/5.0 (Linux; Android 14; BlockPhone) AppleWebKit/537.36 "
            + "(KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36";
    /** Pages narrower than this many CSS pixels are zoomed out to fit, like a phone does. */
    private static final int MIN_CSS_WIDTH = 360;
    private static final long CLOSE_HIDDEN_AFTER_MS = 3 * 60 * 1000L;

    @Nullable
    private static MCEFBrowser browser;
    private static boolean handlersAdded;
    private static String url = "";
    private static String title = "";
    private static boolean loading;
    private static boolean canGoBack;
    private static boolean canGoForward;
    @Nullable
    private static String error;
    private static int views;
    private static long hiddenSince;
    private static int width;
    private static int height;
    private static double zoom;

    private PhoneBrowser() {
    }

    /** Whether Chromium has started; on first launch MCEF downloads it, which takes a while. */
    public static boolean ready() {
        return MCEF.isInitialized();
    }

    public static boolean exists() {
        return browser != null;
    }

    public static String url() {
        return url;
    }

    public static String title() {
        return title.isEmpty() ? BrowserData.shortUrl(url) : title;
    }

    public static boolean loading() {
        return loading;
    }

    public static boolean canGoBack() {
        return browser != null && canGoBack;
    }

    public static boolean canGoForward() {
        return browser != null && canGoForward;
    }

    public static @Nullable String error() {
        return error;
    }

    /** Opens an address, starting the browser if needed. */
    public static void load(String address) {
        if (!ready() || address.isEmpty()) {
            return;
        }
        error = null;
        url = address;
        title = "";
        if (browser == null) {
            create(address);
        } else {
            browser.loadURL(address);
        }
    }

    private static void create(String address) {
        addHandlers();
        browser = MCEF.createBrowser(address, false, Math.max(1, width), Math.max(1, height));
        zoom = Double.NaN;
        canGoBack = canGoForward = false;
        loading = true;
    }

    /** The browser was closed while hidden: bring the last page back. */
    public static void restore() {
        if (browser == null && ready() && !url.isEmpty()) {
            create(url);
        }
    }

    /** The page's size in real pixels. */
    public static int pixelWidth() {
        return width;
    }

    public static int pixelHeight() {
        return height;
    }

    public static @Nullable MCEFBrowser browser() {
        return browser;
    }

    /** Sizes the page in real pixels, zooming out on narrow screens so sites fit. */
    public static void resize(int pixelWidth, int pixelHeight) {
        width = Math.max(1, pixelWidth);
        height = Math.max(1, pixelHeight);
        if (browser == null) {
            return;
        }
        browser.resize(width, height);
        applyZoom();
    }

    private static void applyZoom() {
        if (browser == null) {
            return;
        }
        // Chromium zoom levels are powers of 1.2.
        double level = width >= MIN_CSS_WIDTH ? 0 : Math.log(width / (double) MIN_CSS_WIDTH) / Math.log(1.2);
        if (level != zoom) {
            zoom = level;
            browser.setZoomLevel(level);
        }
    }

    public static void goBack() {
        if (browser != null) {
            browser.goBack();
        }
    }

    public static void goForward() {
        if (browser != null) {
            browser.goForward();
        }
    }

    public static void reloadOrStop() {
        if (browser == null) {
            restore();
        } else if (loading) {
            browser.stopLoad();
        } else {
            error = null;
            browser.reload();
        }
    }

    /** A screen or the phone in hand started showing the page. */
    public static void shown() {
        views++;
    }

    /** It stopped showing the page; when nothing shows it, sounds and videos pause. */
    public static void hidden() {
        views = Math.max(0, views - 1);
        if (views == 0 && browser != null) {
            hiddenSince = System.currentTimeMillis();
            browser.executeJavaScript("document.querySelectorAll('video,audio').forEach(m=>m.pause())", "", 0);
            browser.setFocus(false);
        }
    }

    /** Called every client tick: closes a browser nobody has looked at for a while. */
    public static void tick() {
        if (browser != null && views == 0 && System.currentTimeMillis() - hiddenSince > CLOSE_HIDDEN_AFTER_MS) {
            close();
        }
    }

    public static void close() {
        if (browser != null) {
            browser.close();
            browser = null;
            loading = false;
        }
    }

    /** Signs out of every site: deletes all cookies. */
    public static void clearCookies() {
        if (ready()) {
            CefCookieManager manager = CefCookieManager.getGlobalManager();
            if (manager != null) {
                manager.deleteCookies("", "");
            }
        }
    }

    /**
     * Draws the page's texture. {@code vBottom} below 1 shows only the top part, as the phone in
     * hand does when its screen is shorter than the page.
     */
    public static boolean draw(DrawContext ctx, int x, int y, int w, int h, float vBottom) {
        if (browser == null) {
            return false;
        }
        int texture = browser.getRenderer().getTextureID();
        if (texture == 0) {
            return false;
        }
        ctx.draw();
        RenderSystem.setShader(GameRenderer::getPositionTexProgram);
        RenderSystem.setShaderTexture(0, texture);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.disableBlend();
        Matrix4f matrix = ctx.getMatrices().peek().getPositionMatrix();
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
        buffer.vertex(matrix, x, y, 0).texture(0, 0);
        buffer.vertex(matrix, x, y + h, 0).texture(0, vBottom);
        buffer.vertex(matrix, x + w, y + h, 0).texture(1, vBottom);
        buffer.vertex(matrix, x + w, y, 0).texture(1, 0);
        BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.enableBlend();
        return true;
    }

    private static boolean ours(CefBrowser b) {
        return b != null && b == browser;
    }

    private static void addHandlers() {
        if (handlersAdded) {
            return;
        }
        handlersAdded = true;
        MinecraftClient client = MinecraftClient.getInstance();
        MCEF.getClient().addDisplayHandler(new CefDisplayHandlerAdapter() {
            @Override
            public void onAddressChange(CefBrowser b, CefFrame frame, String address) {
                if (ours(b) && (frame == null || frame.isMain())) {
                    client.execute(() -> url = address);
                }
            }

            @Override
            public void onTitleChange(CefBrowser b, String newTitle) {
                if (ours(b)) {
                    client.execute(() -> {
                        title = newTitle;
                        BrowserData.titled(url, newTitle);
                    });
                }
            }
        });
        MCEF.getClient().addLoadHandler(new CefLoadHandlerAdapter() {
            @Override
            public void onLoadingStateChange(CefBrowser b, boolean isLoading, boolean back, boolean forward) {
                if (ours(b)) {
                    client.execute(() -> {
                        loading = isLoading;
                        canGoBack = back;
                        canGoForward = forward;
                        if (isLoading) {
                            error = null;
                            zoom = Double.NaN;
                            applyZoom();
                        }
                    });
                }
            }

            @Override
            public void onLoadEnd(CefBrowser b, CefFrame frame, int status) {
                if (ours(b) && frame.isMain()) {
                    String address = frame.getURL();
                    client.execute(() -> {
                        // Chromium keeps zoom per site, so each new site needs it again.
                        zoom = Double.NaN;
                        applyZoom();
                        BrowserData.visited(address, title);
                    });
                }
            }

            @Override
            public void onLoadError(CefBrowser b, CefFrame frame, CefLoadHandler.ErrorCode code, String text, String failedUrl) {
                // ERR_ABORTED is a page replaced by another before it finished: not a failure.
                if (ours(b) && frame.isMain() && code != CefLoadHandler.ErrorCode.ERR_ABORTED) {
                    client.execute(() -> error = text == null || text.isEmpty() ? code.name() : text);
                }
            }
        });
        // MCEF does not use these handlers itself; other browsers are left as they were.
        MCEF.getClient().getHandle().addLifeSpanHandler(new CefLifeSpanHandlerAdapter() {
            @Override
            public boolean onBeforePopup(CefBrowser b, CefFrame frame, String target, String name) {
                if (ours(b)) {
                    // A phone has one tab: links that want a new window open in this one.
                    b.loadURL(target);
                    return true;
                }
                return false;
            }
        });
        CefResourceRequestHandler mobile = new CefResourceRequestHandlerAdapter() {
            @Override
            public boolean onBeforeResourceLoad(CefBrowser b, CefFrame frame, CefRequest request) {
                request.setHeaderByName("User-Agent", MOBILE_AGENT, true);
                return false;
            }
        };
        MCEF.getClient().getHandle().addRequestHandler(new CefRequestHandlerAdapter() {
            @Override
            public CefResourceRequestHandler getResourceRequestHandler(CefBrowser b, CefFrame frame, CefRequest request,
                    boolean navigation, boolean download, String initiator, BoolRef disableDefault) {
                return ours(b) && BrowserData.mobile() ? mobile : null;
            }
        });
        BlockPhone.LOGGER.info("BlockPhone browser ready");
    }
}
