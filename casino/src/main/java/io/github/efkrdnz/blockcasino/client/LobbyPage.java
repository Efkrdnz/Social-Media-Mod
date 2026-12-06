package io.github.efkrdnz.blockcasino.client;

import io.github.efkrdnz.blockbank.client.Money;
import io.github.efkrdnz.blockcasino.game.Cards;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import net.minecraft.util.math.RotationAxis;

/** The Casino's front room: a tile for each game. */
public class LobbyPage extends CasinoPage {
    private static final int TILE_W = 168;
    private static final int TILE_H = 132;
    private static final int TILE_Y = 48;

    public LobbyPage(CasinoScreen screen) {
        super(screen);
    }

    @Override
    public Text title() {
        return Text.translatable("app.blockcasino.casino");
    }

    @Override
    public void renderBackground(DrawContext ctx, int x, int y, int width, int height) {
        Room.wall(ctx, x, y, width, height);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        int cx = CasinoScreen.CANVAS_W / 2;
        Room.neon(ctx, font, Text.translatable("casino.blockcasino.lobby.title"), cx, 12, 2);
        if (!CasinoClient.available()) {
            centered(ctx, Text.translatable("casino.blockcasino.unavailable"), cx, 100, 0xFFE0D6C8);
            return;
        }
        int left = cx - TILE_W - 8;
        int right = cx + 8;
        tile(ctx, left, mouseX, mouseY, 0xFF1C6A3C, 0xFF124A29,
                Text.translatable("casino.blockcasino.blackjack"), Text.translatable("casino.blockcasino.lobby.blackjack"));
        blackjackArt(ctx, left + TILE_W / 2, TILE_Y + 52);
        screen.hit(left, TILE_Y, TILE_W, TILE_H, () -> open(new BlackjackPage(screen)));

        tile(ctx, right, mouseX, mouseY, 0xFF4A2716, 0xFF2C160B,
                Text.translatable("casino.blockcasino.roulette"), Text.translatable("casino.blockcasino.lobby.roulette"));
        float spin = (Util.getMeasuringTimeMs() % 36_000L) / 100f;
        RouletteWheel.draw(ctx, font, right + TILE_W / 2f, TILE_Y + 50, 38, spin, -spin * 1.7f, 0.86f, -1);
        screen.hit(right, TILE_Y, TILE_W, TILE_H, () -> open(new RoulettePage(screen)));

        Text limits = Text.translatable("casino.blockcasino.lobby.limits", Money.number(screen.minBet), Money.number(screen.maxBet));
        centered(ctx, limits, cx, TILE_Y + TILE_H + 14, 0xFFB8A890);
    }

    private void open(CasinoPage page) {
        screen.play(SoundEvents.UI_BUTTON_CLICK.value(), 1);
        screen.show(page);
    }

    private void tile(DrawContext ctx, int x, int mouseX, int mouseY, int top, int bottom, Text name, Text line) {
        boolean over = hovered(x, TILE_Y, TILE_W, TILE_H, mouseX, mouseY);
        int y = TILE_Y;
        Shapes.rounded(ctx, x - 1, y - 1, x + TILE_W + 1, y + TILE_H + 1, over ? CasinoScreen.GOLD : 0xFF7A5A2A);
        ctx.fillGradient(x, y, x + TILE_W, y + TILE_H, top, bottom);
        ctx.fill(x, y + TILE_H - 30, x + TILE_W, y + TILE_H, 0x80000000);
        ctx.drawText(font, name, x + 8, y + TILE_H - 26, over ? CasinoScreen.GOLD : 0xFFFFFFFF, true);
        ctx.drawText(font, line, x + 8, y + TILE_H - 14, 0xFFC8BCA8, false);
    }

    private void blackjackArt(DrawContext ctx, int cx, int cy) {
        var m = ctx.getMatrices();
        int[] cards = {Cards.of(1, Cards.SPADES), Cards.of(13, Cards.HEARTS)};
        float[] angles = {-12, 10};
        for (int i = 0; i < 2; i++) {
            m.push();
            m.translate(cx - 12 + i * 14, cy + 4, 0);
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(angles[i]));
            m.scale(1.5f, 1.5f, 1);
            CardArt.card(ctx, font, -CardArt.CARD_W / 2f, -CardArt.CARD_H / 2f, cards[i], 1);
            m.pop();
        }
        CardArt.stack(ctx, font, cx + 44, cy + 18, 8, 130);
    }
}
