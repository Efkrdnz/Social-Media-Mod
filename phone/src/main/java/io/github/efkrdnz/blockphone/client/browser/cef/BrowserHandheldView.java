package io.github.efkrdnz.blockphone.client.browser.cef;

import com.cinemamod.mcef.MCEFBrowser;
import io.github.efkrdnz.blockphone.client.api.HandheldView;
import io.github.efkrdnz.blockphone.client.api.PhoneNav;
import io.github.efkrdnz.blockphone.client.browser.BrowserData;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

/**
 * The open page on the phone in your hand, to read while you walk: Up and Down scroll, Left
 * and Right go back and forward. Searching needs the full screen (right-click).
 */
public class BrowserHandheldView implements HandheldView {
    private static final int HEADER = 10;
    private static final int SCROLL = 3;

    public BrowserHandheldView() {
        PhoneBrowser.shown();
        PhoneBrowser.restore();
    }

    @Override
    public void render(DrawContext ctx, int width, int height) {
        TextRenderer font = MinecraftClient.getInstance().textRenderer;
        ctx.fill(0, 0, width, height, 0xFF15151C);
        ctx.fill(0, 0, width, HEADER, BrowserScreen.CHROME);
        String search = BrowserData.searchText(PhoneBrowser.url());
        String label = search != null ? search : BrowserData.shortUrl(PhoneBrowser.url());
        ctx.drawText(font, font.trimToWidth(label, width - 4), 2, 1, 0xFFD0D0D8, false);
        if (PhoneBrowser.loading()) {
            int seg = width / 3;
            int x = (int) ((System.currentTimeMillis() / 4) % (width + seg)) - seg;
            ctx.fill(Math.max(0, x), HEADER - 1, Math.min(width, x + seg), HEADER, BrowserScreen.ACCENT);
        }
        int pageHeight = height - HEADER;
        MCEFBrowser browser = PhoneBrowser.browser();
        if (browser != null) {
            // Show the page at full width; it is cut at the bottom if this screen is shorter.
            int texWidth = Math.max(1, widthOf());
            int texHeight = Math.max(1, heightOf());
            int drawnHeight = Math.min(pageHeight, width * texHeight / texWidth);
            float v = drawnHeight / (float) (width * texHeight / texWidth);
            if (PhoneBrowser.draw(ctx, 0, HEADER, width, drawnHeight, Math.min(1f, v))) {
                return;
            }
        }
        Text message = Text.translatable(PhoneBrowser.ready() ? "browser.blockphone.hand_empty" : "browser.blockphone.engine_loading");
        int y = HEADER + 12;
        for (OrderedText line : font.wrapLines(message, width - 8)) {
            ctx.drawText(font, line, (width - font.getWidth(line)) / 2, y, 0xFF9090A0, false);
            y += 10;
        }
    }

    private static int widthOf() {
        return PhoneBrowser.pixelWidth();
    }

    private static int heightOf() {
        return PhoneBrowser.pixelHeight();
    }

    @Override
    public boolean onNavigate(PhoneNav nav) {
        MCEFBrowser browser = PhoneBrowser.browser();
        if (browser == null) {
            return false;
        }
        int x = PhoneBrowser.pixelWidth() / 2;
        int y = PhoneBrowser.pixelHeight() / 2;
        switch (nav) {
            case UP -> browser.sendMouseWheel(x, y, SCROLL, 0);
            case DOWN -> browser.sendMouseWheel(x, y, -SCROLL, 0);
            case LEFT -> PhoneBrowser.goBack();
            case RIGHT -> PhoneBrowser.goForward();
            default -> {
                return false;
            }
        }
        return true;
    }

    @Override
    public void onClose() {
        PhoneBrowser.hidden();
    }
}
