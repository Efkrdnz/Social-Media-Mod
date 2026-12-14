package io.github.efkrdnz.blocksocial.client.ui;

import io.github.efkrdnz.blockphone.client.browser.BrowserApp;
import io.github.efkrdnz.blocksocial.client.web.WebMarkup;
import io.github.efkrdnz.blocksocial.client.web.WebPageScreen;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Style;
import org.jetbrains.annotations.Nullable;

/**
 * Text that players typed, with its links underlined and tappable: a BlockWeb address such as
 * {@code shop.block} or {@code shop.block/prices} opens in BlockWeb, and a web address
 * ({@code https://...}, {@code www....}) opens in the phone's Browser.
 */
public final class LinkText {
    public static final int LINK = 0xFF8EC8FF;
    private static final Pattern URL = Pattern.compile(
            "(?i)(?<![\\w.@/-])((?:https?://|www\\.)[^\\s<>\"]+|[a-z0-9][a-z0-9-]*\\.block(?:/[a-z0-9-]*)?)(?![\\w.-]*\\w)");

    private LinkText() {
    }

    /** A link in a text: characters {@code start} to {@code end}. */
    public record Link(int start, int end, String url) {
    }

    /** A wrapped line: characters {@code start} to {@code end} of the text. */
    public record Line(int start, int end) {
    }

    /** What a screen gives to make the links tappable: its hit areas, and which rows are visible. */
    public interface Area {
        void hit(int x, int y, int w, int h, Runnable action);

        boolean visible(int y, int h);
    }

    /** The links in {@code text}, with trailing punctuation left out. */
    public static List<Link> find(String text) {
        List<Link> links = new ArrayList<>();
        Matcher m = URL.matcher(text);
        while (m.find()) {
            int start = m.start(1);
            int end = m.end(1);
            while (end > start && ".,!?;:)]}'\"".indexOf(text.charAt(end - 1)) >= 0) {
                end--;
            }
            String url = text.substring(start, end);
            if (isBlockWeb(url) && blockTarget(url) == null) {
                continue;
            }
            if (end > start) {
                links.add(new Link(start, end, url));
            }
        }
        return links;
    }

    public static boolean isBlockWeb(String url) {
        String host = url.toLowerCase(java.util.Locale.ROOT);
        int slash = host.indexOf('/');
        return (slash >= 0 ? host.substring(0, slash) : host).endsWith(".block");
    }

    private static @Nullable WebMarkup.Target blockTarget(String url) {
        return WebMarkup.resolve("", url);
    }

    /** {@code text} wrapped to {@code width}. */
    public static List<Line> wrap(TextRenderer renderer, String text, int width) {
        List<Line> lines = new ArrayList<>();
        renderer.getTextHandler().wrapLines(text, width, Style.EMPTY, false, (style, start, end) -> lines.add(new Line(start, end)));
        if (lines.isEmpty()) {
            lines.add(new Line(0, 0));
        }
        return lines;
    }

    /** The widest line of {@code text} wrapped to {@code width}. */
    public static int width(TextRenderer renderer, String text, List<Line> lines) {
        int w = 0;
        for (Line line : lines) {
            w = Math.max(w, renderer.getWidth(text.substring(line.start(), line.end()).stripTrailing()));
        }
        return w;
    }

    /** Draws {@code text} wrapped to {@code width}, links underlined in blue; returns its height. */
    public static int draw(DrawContext ctx, TextRenderer renderer, String text, int x, int y, int width, int color,
            Area area, Screen screen) {
        List<Line> lines = wrap(renderer, text, width);
        List<Link> links = find(text);
        int ty = y;
        for (Line line : lines) {
            boolean shown = area.visible(ty, 9);
            int cx = x;
            int at = line.start();
            while (at < line.end()) {
                Link link = linkAt(links, at);
                int next;
                if (link != null) {
                    next = Math.min(line.end(), link.end());
                } else {
                    next = line.end();
                    for (Link l : links) {
                        if (l.start() > at && l.start() < next) {
                            next = l.start();
                        }
                    }
                }
                String piece = text.substring(at, next);
                int w = renderer.getWidth(piece);
                if (shown) {
                    ctx.drawText(renderer, piece, cx, ty, link != null ? LINK : color, false);
                    if (link != null) {
                        int uw = renderer.getWidth(piece.stripTrailing());
                        ctx.fill(cx, ty + 8, cx + uw, ty + 9, LINK);
                    }
                }
                if (link != null) {
                    String url = link.url();
                    area.hit(cx, ty - 1, w, 10, () -> open(screen, url));
                }
                cx += w;
                at = next;
            }
            ty += 9;
        }
        return ty - y;
    }

    private static @Nullable Link linkAt(List<Link> links, int at) {
        for (Link l : links) {
            if (at >= l.start() && at < l.end()) {
                return l;
            }
        }
        return null;
    }

    /** Opens a link: a BlockWeb page in BlockWeb, anything else in the Browser. */
    public static void open(Screen parent, String url) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (isBlockWeb(url)) {
            WebMarkup.Target target = blockTarget(url);
            if (target != null) {
                client.setScreen(new WebPageScreen(parent, target.address(), target.page()));
            }
            return;
        }
        String full = url.regionMatches(true, 0, "http", 0, 4) ? url : "https://" + url;
        client.setScreen(BrowserApp.open(parent, full));
    }
}
