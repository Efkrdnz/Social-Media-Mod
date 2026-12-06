package io.github.efkrdnz.spytech.client;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector2f;

/**
 * Everything GhostNet draws over the game: hack mode's boxes, labels and menus; the warning
 * when someone is hacking your phone; the markers of phones you track; and the big
 * ACCESS GRANTED / CONNECTION LOST.
 */
public final class HackOverlay {
    public static final int CYAN = 0xFF39E6FF;
    public static final int GREEN = 0xFF4CFF8A;
    public static final int RED = 0xFFFF5050;
    public static final int AMBER = 0xFFFFC23A;
    public static final int VIOLET = 0xFFB98CFF;
    public static final int ORANGE = 0xFFFF9A3C;
    public static final int GRAY = 0xFF8A93A0;
    private static final String HEX = "0123456789ABCDEF";

    private HackOverlay() {
    }

    static void register() {
        HudRenderCallback.EVENT.register(HackOverlay::render);
    }

    private static void render(DrawContext ctx, RenderTickCounter counter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) {
            return;
        }
        int w = ctx.getScaledWindowWidth();
        int h = ctx.getScaledWindowHeight();
        float delta = counter.getTickDelta(false);
        // Feeds and menus draw their own; F1 hides everything but a warning.
        boolean clear = client.currentScreen == null && !client.options.hudHidden;
        if (clear) {
            drawTracking(ctx, client, w, h);
            if (HackMode.on()) {
                drawHackMode(ctx, client, w, h, delta);
            }
        }
        drawIntrusion(ctx, client, w, h);
        if (clear) {
            drawFlash(ctx, client.textRenderer, w / 2, (int) (h * 0.66f));
        }
    }

    // ---- Hack mode ---------------------------------------------------------------------------

    private static void drawHackMode(DrawContext ctx, MinecraftClient client, int w, int h, float delta) {
        TextRenderer font = client.textRenderer;
        long now = System.currentTimeMillis();
        // A cold tint, scan lines and darker edges.
        ctx.fill(0, 0, w, h, 0x1A00B4FF);
        for (int y = (int) (now / 40 % 3); y < h; y += 3) {
            ctx.fill(0, y, w, y + 1, 0x0E000000);
        }
        ctx.fillGradient(0, 0, w, 50, 0x70000A12, 0x00000A12);
        ctx.fillGradient(0, h - 50, w, h, 0x00000A12, 0x70000A12);
        // A sweeping line, like a scanner.
        int sweep = (int) (now / 6 % (h + 80)) - 40;
        ctx.fillGradient(0, sweep - 20, w, sweep, 0x0039E6FF, 0x2039E6FF);
        ctx.fill(0, sweep, w, sweep + 1, 0x6039E6FF);

        drawReticle(ctx, w / 2, h / 2, now);
        String selected = drawTargets(ctx, font, HackMode.targets(), 0, 0, w, h, delta, true);
        HackMode.select(selected);

        // Header, top left.
        int x = 8;
        int y = 8;
        ctx.fill(x - 4, y - 4, x + 150, y + 42, 0x90000810);
        ctx.fill(x - 4, y - 4, x - 2, y + 42, GREEN);
        ctx.getMatrices().push();
        ctx.getMatrices().translate(x, y, 0);
        ctx.getMatrices().scale(1.5f, 1.5f, 1);
        ctx.drawText(font, glitch("GHOSTNET", now), 0, 0, GREEN, true);
        ctx.getMatrices().pop();
        ctx.drawText(font, Text.translatable("spytech.overlay.link", (int) HackMode.range()), x, y + 16, CYAN, false);
        ctx.drawText(font, Text.translatable("spytech.overlay.found", HackMode.targets().size()), x, y + 27, 0xFFB8C4D0, false);
        drawHexRain(ctx, font, w, h, now);

        // Help, above the hotbar, unless ACCESS GRANTED and the like are showing there.
        if (HackMode.flash() != null && now - HackMode.flashAt() < 2_000) {
            return;
        }
        Text help = Text.translatable("spytech.overlay.help", HackMode.keyName());
        int hw = font.getWidth(help);
        ctx.fill(w / 2 - hw / 2 - 6, h - 62, w / 2 + hw / 2 + 6, h - 49, 0x90000810);
        ctx.drawText(font, help, w / 2 - hw / 2, h - 59, 0xFFD0E8F0, false);
    }

    private static void drawReticle(DrawContext ctx, int x, int y, long now) {
        int r = 10 + (int) (Math.sin(now / 300.0) * 1.5);
        int c = 0xC039E6FF;
        ctx.fill(x - r, y - r, x - r + 4, y - r + 1, c);
        ctx.fill(x - r, y - r, x - r + 1, y - r + 4, c);
        ctx.fill(x + r - 4, y - r, x + r, y - r + 1, c);
        ctx.fill(x + r - 1, y - r, x + r, y - r + 4, c);
        ctx.fill(x - r, y + r - 1, x - r + 4, y + r, c);
        ctx.fill(x - r, y + r - 4, x - r + 1, y + r, c);
        ctx.fill(x + r - 4, y + r - 1, x + r, y + r, c);
        ctx.fill(x + r - 1, y + r - 4, x + r, y + r, c);
        ctx.fill(x, y, x + 1, y + 1, 0xFFFFFFFF);
    }

    /** A column of scrolling hex down the right edge. Only for the look. */
    private static void drawHexRain(DrawContext ctx, TextRenderer font, int w, int h, long now) {
        int rows = Math.min(14, (h - 120) / 10);
        long seed = now / 120;
        for (int i = 0; i < rows; i++) {
            StringBuilder line = new StringBuilder();
            long n = (seed + i) * 2654435761L;
            for (int c = 0; c < 8; c++) {
                line.append(HEX.charAt((int) ((n >>> (c * 4)) & 15)));
            }
            int alpha = 0x18 + (i * 0x60 / Math.max(1, rows));
            ctx.drawText(font, line.toString(), w - 58, 60 + i * 10, (alpha << 24) | 0x4CFF8A, false);
        }
    }

    /**
     * Draws a box and label on every target inside this rectangle and a menu on the one nearest
     * its middle. Returns that target's id, or null when none is near the middle.
     */
    @Nullable
    public static String drawTargets(DrawContext ctx, TextRenderer font, List<SpyTarget> targets,
                                     int cx, int cy, int cw, int ch, float delta, boolean showMenu) {
        int mx = cx + cw / 2;
        int my = cy + ch / 2;
        float best = Math.min(cw, ch) * 0.3f;
        int count = targets.size();
        int[][] boxes = new int[count][];
        String selected = null;
        for (int i = 0; i < count; i++) {
            SpyTarget target = targets.get(i);
            Vec3d[] bounds = target.bounds(delta);
            if (bounds == null) {
                continue;
            }
            Vector2f bottom = Projection.project(bounds[0]);
            Vector2f top = Projection.project(bounds[1]);
            if (bottom == null || top == null) {
                continue;
            }
            int height = Math.max(10, (int) Math.abs(bottom.y - top.y));
            int width = target.player() || target.minePro() ? Math.max(8, (int) (height * 0.6f)) : height;
            int x = (int) ((bottom.x + top.x) / 2);
            int t = (int) Math.min(bottom.y, top.y);
            int[] box = {x - width / 2, t, x + width / 2, t + height};
            int midX = x;
            int midY = t + height / 2;
            if (midX < cx || midX > cx + cw || midY < cy || midY > cy + ch) {
                continue;
            }
            boxes[i] = box;
            float d = (float) Math.hypot(midX - mx, midY - my) - Math.min(width, height) / 2f;
            if (d < best) {
                best = d;
                selected = target.id();
            }
        }
        long now = System.currentTimeMillis();
        String job = HackMode.jobId();
        Runnable menu = null;
        for (int i = 0; i < count; i++) {
            if (boxes[i] == null) {
                continue;
            }
            SpyTarget target = targets.get(i);
            int[] b = boxes[i];
            boolean isSelected = target.id().equals(selected);
            int color = color(target);
            int len = Math.max(3, Math.min(8, (b[2] - b[0]) / 3));
            if (isSelected) {
                ctx.fill(b[0], b[1], b[2], b[3], (color & 0x00FFFFFF) | 0x22000000);
            }
            brackets(ctx, b[0] - 2, b[1] - 2, b[2] + 2, b[3] + 2, len, isSelected ? 0xFFFFFFFF : color);
            if (isSelected) {
                brackets(ctx, b[0] - 4, b[1] - 4, b[2] + 4, b[3] + 4, len, color);
            }
            // The name above the box; the one picked also says what it is and how far.
            int lx = (b[0] + b[2]) / 2;
            if (isSelected) {
                ctx.drawCenteredTextWithShadow(font, target.name(), lx, b[1] - 24, 0xFFFFFFFF);
                ctx.drawCenteredTextWithShadow(font, subtitle(target), lx, b[1] - 13, color);
                double distance = Projection.camera().distanceTo(target.bounds(delta)[0]);
                ctx.drawText(font, Math.round(distance) + "m", b[2] + 6, b[3] - 8, 0xFFB8C4D0, true);
            } else {
                ctx.getMatrices().push();
                ctx.getMatrices().translate(lx, b[1] - 10, 0);
                ctx.getMatrices().scale(0.75f, 0.75f, 1);
                ctx.drawCenteredTextWithShadow(font, target.name(), 0, 0, (color & 0x00FFFFFF) | 0xD0000000);
                ctx.getMatrices().pop();
            }
            if (target.id().equals(job)) {
                drawProgress(ctx, font, b, now);
            }
            if (isSelected && showMenu) {
                dottedLine(ctx, mx, my, lx, (b[1] + b[3]) / 2, (color & 0x00FFFFFF) | 0x90000000);
                menu = () -> drawMenu(ctx, font, target, b[2] + 26, b[1] - 4, color);
            }
        }
        if (menu != null) {
            // On top of every other label.
            ctx.getMatrices().push();
            ctx.getMatrices().translate(0, 0, 50);
            menu.run();
            ctx.getMatrices().pop();
        }
        return selected;
    }

    private static void drawProgress(DrawContext ctx, TextRenderer font, int[] b, long now) {
        float p = Math.max(0, HackMode.progress());
        int bw = Math.max(40, b[2] - b[0] + 8);
        int x = (b[0] + b[2]) / 2 - bw / 2;
        int y = b[3] + 6;
        ctx.fill(x - 1, y - 1, x + bw + 1, y + 5, 0xC0000000);
        ctx.fill(x, y, x + (int) (bw * p), y + 4, HackMode.jobFirewall() ? AMBER : GREEN);
        String word = Text.translatable(HackMode.jobFirewall() ? "spytech.overlay.firewall" : "spytech.overlay.breaching").getString();
        String dots = ".".repeat((int) (now / 250 % 4));
        ctx.drawCenteredTextWithShadow(font, word + " " + Math.round(p * 100) + "%" + dots, (b[0] + b[2]) / 2, y + 8,
                HackMode.jobFirewall() ? AMBER : GREEN);
    }

    private static void drawMenu(DrawContext ctx, TextRenderer font, SpyTarget target, int x, int y, int color) {
        List<HackMode.Action> actions = HackMode.actions(target);
        int lines = Math.max(1, actions.size()) + (target.sight() ? 0 : 1);
        int width = 90;
        for (HackMode.Action action : actions) {
            width = Math.max(width, font.getWidth(action.label()) + 26);
        }
        int height = 5 + lines * 11;
        ctx.fill(x, y, x + width, y + height, 0xC0000810);
        ctx.fill(x, y, x + 2, y + height, color);
        int ly = y + 4;
        if (actions.isEmpty()) {
            ctx.drawText(font, Text.translatable("spytech.overlay.yours"), x + 6, ly, GRAY, false);
        }
        for (int i = 0; i < actions.size(); i++) {
            ctx.fill(x + 5, ly - 1, x + 15, ly + 9, color);
            ctx.drawText(font, String.valueOf(i + 1), x + 8, ly, 0xFF000000, false);
            ctx.drawText(font, actions.get(i).label(), x + 19, ly, 0xFFFFFFFF, false);
            ly += 11;
        }
        if (!target.sight()) {
            ctx.drawText(font, Text.translatable("spytech.overlay.no_sight"), x + 6, ly + (actions.isEmpty() ? 11 : 0), RED, false);
        }
    }

    private static int color(SpyTarget target) {
        if (target.mine()) {
            return GRAY;
        }
        int color = switch (target.kind()) {
            case "player" -> target.bugged() ? GREEN : CYAN;
            case "camera" -> target.access() > 0 ? GREEN : AMBER;
            case "printer" -> VIOLET;
            case "minepro" -> target.access() > 0 ? GREEN : ORANGE;
            default -> CYAN;
        };
        return target.sight() ? color : (color & 0x00FFFFFF) | 0x90000000;
    }

    private static Text subtitle(SpyTarget target) {
        Text kind = Text.translatable("spytech.kind." + target.kind());
        if (target.mine()) {
            return Text.translatable("spytech.overlay.sub_yours", kind);
        }
        if (target.player()) {
            return target.bugged() ? Text.translatable("spytech.overlay.sub_bugged", kind) : kind;
        }
        if (target.access() > 0) {
            return Text.translatable("spytech.overlay.sub_access", kind, clock(target.access()));
        }
        if (target.jammed() > 0) {
            return Text.translatable("spytech.overlay.sub_jammed", kind, clock(target.jammed()));
        }
        return target.owner().isEmpty() ? kind : Text.translatable("spytech.overlay.sub_owner", kind, target.owner());
    }

    public static String clock(int seconds) {
        return seconds / 60 + ":" + String.format("%02d", seconds % 60);
    }

    public static void brackets(DrawContext ctx, int l, int t, int r, int b, int len, int c) {
        ctx.fill(l, t, l + len, t + 1, c);
        ctx.fill(l, t, l + 1, t + len, c);
        ctx.fill(r - len, t, r, t + 1, c);
        ctx.fill(r - 1, t, r, t + len, c);
        ctx.fill(l, b - 1, l + len, b, c);
        ctx.fill(l, b - len, l + 1, b, c);
        ctx.fill(r - len, b - 1, r, b, c);
        ctx.fill(r - 1, b - len, r, b, c);
    }

    private static void dottedLine(DrawContext ctx, int x1, int y1, int x2, int y2, int color) {
        double length = Math.hypot(x2 - x1, y2 - y1);
        int steps = (int) (length / 3);
        for (int i = 2; i < steps - 2; i += 2) {
            int x = x1 + (int) ((x2 - x1) * i / (double) steps);
            int y = y1 + (int) ((y2 - y1) * i / (double) steps);
            ctx.fill(x, y, x + 1, y + 1, color);
        }
    }

    /** Swaps a letter for a random symbol now and then, for a flicker. */
    static String glitch(String text, long now) {
        if (now / 90 % 11 != 0) {
            return text;
        }
        char[] chars = text.toCharArray();
        int i = (int) (now / 90 % chars.length);
        chars[i] = "#%&$@!?/".charAt((int) (now % 8));
        return new String(chars);
    }

    // ---- Someone is hacking you ----------------------------------------------------------------

    private static void drawIntrusion(DrawContext ctx, MinecraftClient client, int w, int h) {
        TextRenderer font = client.textRenderer;
        SpyClient.Intrusion intrusion = SpyClient.intrusion();
        long now = System.currentTimeMillis();
        if (intrusion == null) {
            long since = now - SpyClient.intrusionEndedAt();
            if (since < 2_500) {
                Text closed = Text.translatable("spytech.intrusion.closed");
                int tw = font.getWidth(closed);
                ctx.fill(w / 2 - tw / 2 - 8, 26, w / 2 + tw / 2 + 8, 42, 0xC0101010);
                ctx.drawCenteredTextWithShadow(font, closed, w / 2, 30, 0xFFB0B0B0);
            }
            return;
        }
        // A red frame that pulses.
        int alpha = (int) (0x50 + 0x50 * Math.abs(Math.sin(now / 180.0)));
        int frame = (alpha << 24) | 0xFF2020;
        ctx.fill(0, 0, w, 3, frame);
        ctx.fill(0, h - 3, w, h, frame);
        ctx.fill(0, 0, 3, h, frame);
        ctx.fill(w - 3, 0, w, h, frame);

        int pw = 230;
        int x = w / 2 - pw / 2;
        int y = 24;
        int ph = intrusion.firewall() ? 62 : 52;
        ctx.fill(x, y, x + pw, y + ph, 0xD0280808);
        ctx.fill(x, y, x + pw, y + 1, RED);
        ctx.fill(x, y + ph - 1, x + pw, y + ph, RED);
        boolean blink = now / 400 % 2 == 0;
        ctx.drawCenteredTextWithShadow(font, Text.translatable("spytech.intrusion.title"), w / 2, y + 5, blink ? RED : 0xFFFFFFFF);
        Text source = intrusion.who().isEmpty() ? Text.translatable("spytech.intrusion.unknown")
                : Text.translatable("spytech.intrusion.source", intrusion.who());
        ctx.drawCenteredTextWithShadow(font, source, w / 2, y + 17, 0xFFFFD0D0);
        float p = MathHelper.clamp((now - intrusion.startedAt()) / (intrusion.ticks() * 50f), 0, 1);
        ctx.fill(x + 10, y + 30, x + pw - 10, y + 34, 0xFF401010);
        ctx.fill(x + 10, y + 30, x + 10 + (int) ((pw - 20) * p), y + 34, RED);
        ctx.drawCenteredTextWithShadow(font, Text.translatable("spytech.intrusion.hint"), w / 2, y + 39, 0xFFD0B0B0);
        if (intrusion.firewall()) {
            ctx.drawCenteredTextWithShadow(font, Text.translatable("spytech.intrusion.firewall"), w / 2, y + 50, AMBER);
        }
    }

    // ---- Phones you track ----------------------------------------------------------------------

    private static void drawTracking(DrawContext ctx, MinecraftClient client, int w, int h) {
        Map<UUID, Tracking.Tracked> tracked = Tracking.tracked();
        if (tracked.isEmpty() || client.options.hudHidden) {
            return;
        }
        TextRenderer font = client.textRenderer;
        for (Tracking.Tracked t : tracked.values()) {
            if (t.pos == null || t.dimension != client.world.getRegistryKey()) {
                continue;
            }
            Vec3d at = t.pos.add(0, 2.2, 0);
            Vector2f p = Projection.project(at);
            int distance = (int) client.player.getEyePos().distanceTo(t.pos);
            boolean onScreen = p != null && p.x > 10 && p.x < w - 10 && p.y > 10 && p.y < h - 10;
            float x;
            float y;
            if (onScreen) {
                x = p.x;
                y = p.y;
            } else {
                // Off screen: pinned to the edge, on the side to turn to.
                double dx;
                double dy;
                if (p != null) {
                    dx = p.x - w / 2f;
                    dy = p.y - h / 2f;
                } else {
                    Vec3d to = t.pos.subtract(client.player.getPos());
                    double rad = Math.toRadians(MathHelper.wrapDegrees(
                            (float) Math.toDegrees(Math.atan2(to.z, to.x)) - 90 - client.player.getYaw()));
                    dx = Math.sin(rad);
                    dy = 0; // behind you: straight left or right
                    if (Math.abs(dx) < 0.01) {
                        dx = 1;
                    }
                }
                double scale = Math.min((w / 2.0 - 30) / Math.max(1e-6, Math.abs(dx)), (h / 2.0 - 40) / Math.max(1e-6, Math.abs(dy)));
                x = (float) (w / 2 + dx * scale);
                y = (float) (h / 2 + dy * scale);
                String arrow = dx > 0 ? ">" : "<";
                ctx.drawCenteredTextWithShadow(font, arrow, (int) x + (dx > 0 ? 12 : -12), (int) y - 4, GREEN);
            }
            int ix = (int) x;
            int iy = (int) y;
            for (int i = 0; i < 5; i++) {
                ctx.fill(ix - i, iy - 4 + i, ix + i + 1, iy - 3 + i, GREEN);
                ctx.fill(ix - i, iy + 4 - i, ix + i + 1, iy + 5 - i, GREEN);
            }
            ctx.drawCenteredTextWithShadow(font, t.name, ix, iy - 16, GREEN);
            ctx.drawCenteredTextWithShadow(font, distance + "m", ix, iy + 8, 0xFFD0FFD8);
        }
    }

    // ---- ACCESS GRANTED -----------------------------------------------------------------------

    /** The big word after a hack, if one was shown in the last two seconds. */
    public static void drawFlash(DrawContext ctx, TextRenderer font, int x, int y) {
        Text flash = HackMode.flash();
        long since = System.currentTimeMillis() - HackMode.flashAt();
        if (flash == null || since > 2_000) {
            return;
        }
        int color = HackMode.flashColor();
        int alpha = since > 1_600 ? (int) (255 * (2_000 - since) / 400f) : 255;
        if (alpha < 8) {
            return;
        }
        int faded = (Math.max(8, alpha) << 24) | (color & 0x00FFFFFF);
        String word = since < 300 ? glitch(flash.getString(), since * 7) : flash.getString();
        int tw = font.getWidth(word) * 2;
        ctx.fill(x - tw / 2 - 12, y - 6, x + tw / 2 + 12, y + 34, (Math.min(alpha, 0xC0) << 24) | 0x000810);
        ctx.getMatrices().push();
        ctx.getMatrices().translate(x, y, 0);
        ctx.getMatrices().scale(2, 2, 1);
        if (since < 250) {
            ctx.drawCenteredTextWithShadow(font, word, -1, 0, (alpha << 24) | 0xFF3050);
            ctx.drawCenteredTextWithShadow(font, word, 1, 0, (alpha << 24) | 0x30E0FF);
        }
        ctx.drawCenteredTextWithShadow(font, word, 0, 0, faded);
        ctx.getMatrices().pop();
        Text detail = HackMode.flashDetail();
        if (detail != null) {
            ctx.drawCenteredTextWithShadow(font, detail, x, y + 21, (Math.max(8, alpha) << 24) | 0xE0E8F0);
        }
    }
}
