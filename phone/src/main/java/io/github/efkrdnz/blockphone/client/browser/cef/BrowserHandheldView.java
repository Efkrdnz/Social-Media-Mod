package io.github.efkrdnz.blockphone.client.browser.cef;

import com.cinemamod.mcef.MCEFBrowser;
import io.github.efkrdnz.blockphone.client.api.HandheldView;
import io.github.efkrdnz.blockphone.client.api.PhoneNav;
import io.github.efkrdnz.blockphone.client.api.ScreenImage;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

/**
 * The open page on the phone in your hand, which keeps playing as you walk: held sideways for a
 * wide tab, like a phone playing a video, and upright for a tall one (Reels, Shorts). Enter plays or pauses, Up and Down scroll, Left and Right go back
 * and forward; right-click opens the Browser full screen again.
 */
public class BrowserHandheldView implements HandheldView {
    private static final int SCROLL = 3;

    public BrowserHandheldView() {
        PhoneBrowser.restore();
    }

    @Override
    public boolean landscape() {
        // Held the way the tab is: sideways for a wide tab, upright for a tall one.
        return !PhoneBrowser.tab().tall();
    }

    @Override
    public @Nullable ScreenImage screenImage() {
        Identifier texture = PhoneBrowser.texture();
        return texture == null || PhoneBrowser.error() != null ? null
                : new ScreenImage(texture, PhoneBrowser.pixelWidth(), PhoneBrowser.pixelHeight());
    }

    @Override
    public @Nullable Screen openFullScreen(Screen home) {
        return new BrowserScreen(home);
    }

    /** Shown when there is no page to show. */
    @Override
    public void render(DrawContext ctx, int width, int height) {
        TextRenderer font = MinecraftClient.getInstance().textRenderer;
        ctx.fill(0, 0, width, height, 0xFF15151C);
        String key = !PhoneBrowser.ready() ? "browser.blockphone.engine_loading"
                : PhoneBrowser.error() != null ? "browser.blockphone.error" : "browser.blockphone.hand_empty";
        int y = height / 2 - 10;
        for (OrderedText line : font.wrapLines(Text.translatable(key), width - 12)) {
            ctx.drawText(font, line, (width - font.getWidth(line)) / 2, y, 0xFF9090A0, false);
            y += 10;
        }
    }

    @Override
    public boolean onNavigate(PhoneNav nav) {
        MCEFBrowser browser = PhoneBrowser.browser();
        if (browser == null) {
            return false;
        }
        double scroll = SCROLL * PhoneBrowser.tab().renderScale;
        int x = PhoneBrowser.pixelWidth() / 2;
        int y = PhoneBrowser.pixelHeight() / 2;
        switch (nav) {
            case UP -> browser.sendMouseWheel(x, y, scroll, 0);
            case DOWN -> browser.sendMouseWheel(x, y, -scroll, 0);
            case LEFT -> PhoneBrowser.goBack();
            case RIGHT -> PhoneBrowser.goForward();
            case SELECT -> PhoneBrowser.togglePlay();
            default -> {
                return false;
            }
        }
        return true;
    }
}
