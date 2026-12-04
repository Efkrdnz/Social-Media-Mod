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
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;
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
 * It keeps running while the Browser is closed, so a video plays on in the phone in your hand
 * and the page is just as you left it when you come back. Leaving the world closes it; the
 * address is kept and loaded again next time.
 */
public final class PhoneBrowser {
    /** Chrome on Android, so sites send their phone version. */
    private static final String MOBILE_AGENT = "Mozilla/5.0 (Linux; Android 14; BlockPhone) AppleWebKit/537.36 "
            + "(KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36";
    /** Pages narrower than this many CSS pixels are zoomed out to fit, like a phone does. */
    private static final int MIN_CSS_WIDTH = 360;
    /** Wider pages are zoomed in, so text stays a phone's size on a big monitor. */
    private static final int MAX_CSS_WIDTH = 1000;
    /** The page as a texture, for the phone in hand. */
    public static final Identifier TEXTURE = BlockPhone.id("browser_page");
    private static boolean textureRegistered;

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
        int css = Math.max(MIN_CSS_WIDTH, Math.min(MAX_CSS_WIDTH, width));
        double level = Math.log(width / (double) css) / Math.log(1.2);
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

    /** Keys stop going to the page; it keeps playing. */
    public static void unfocus() {
        if (browser != null) {
            browser.setFocus(false);
        }
    }

    /** Plays or pauses the page's video, if it has one. */
    public static void togglePlay() {
        if (browser != null) {
            browser.executeJavaScript("(()=>{const v=[...document.querySelectorAll('video')].find(v=>v.currentTime>0)"
                    + "||document.querySelector('video');if(v){v.paused?v.play():v.pause();}})()", "", 0);
        }
    }

    /** The page as a texture, or null before it has drawn anything. */
    public static @Nullable Identifier texture() {
        if (browser == null || browser.getRenderer().getTextureID() == 0) {
            return null;
        }
        if (!textureRegistered) {
            textureRegistered = true;
            MinecraftClient.getInstance().getTextureManager().registerTexture(TEXTURE, new PageTexture());
        }
        return TEXTURE;
    }

    /** Points the texture manager at MCEF's texture; smooth filtering, as it is shown smaller. */
    private static final class PageTexture extends AbstractTexture {
        @Override
        public int getGlId() {
            return browser == null ? 0 : browser.getRenderer().getTextureID();
        }

        @Override
        public void clearGlId() {
            // MCEF owns the GL texture.
        }

        @Override
        public void load(ResourceManager manager) {
        }

        @Override
        public void bindTexture() {
            RenderSystem.bindTexture(getGlId());
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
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
