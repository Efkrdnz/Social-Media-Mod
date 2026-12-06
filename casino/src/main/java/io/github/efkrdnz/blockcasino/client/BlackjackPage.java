package io.github.efkrdnz.blockcasino.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import io.github.efkrdnz.blockbank.client.Money;
import io.github.efkrdnz.blockcasino.game.Blackjack;
import io.github.efkrdnz.blockcasino.game.Cards;
import io.github.efkrdnz.blockphone.client.screen.PixelButton;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;

/**
 * Blackjack against the house. A villager deals at a C-shaped table: you pick a bet with the
 * chips and deal, then hit, stand or double. The server deals every card; this page only plays
 * out what it sends, one card at a time, and holds back the balance until the hand is shown.
 */
public class BlackjackPage extends CasinoPage {
    private static final int CX = CasinoScreen.CANVAS_W / 2;
    private static final int TABLE_TOP = 88;
    private static final int RX = 198;
    private static final int RY = 126;
    private static final int DEALER_Y = 92;
    private static final int PLAYER_Y = 156;
    private static final int CARDS_X = CX - 26;
    private static final int SPREAD = 16;
    private static final int SHOE_X = CX + 128;
    private static final int SHOE_Y = TABLE_TOP + 2;
    private static final int BET_X = CX - 98;
    private static final int BET_Y = 174;
    private static final int CONTROLS_Y = 198;
    private static final int FELT = 0xFF1C6A3B;
    private static final int PRINT = 0x90E9DCA6;
    private static final long DEAL_MS = 380;
    private static final long DEALER_DRAW_MS = 650;
    private static final long FLY_MS = 280;
    private static final long FLIP_MS = 420;
    private static final long TURN_MS = 260;
    /** How long before a card is dealt the hand goes to the shoe for it, and how long the flick lasts. */
    private static final long REACH_MS = 170;
    private static final long FLICK_MS = 180;

    /** The bet of the last hand, offered again for the next one. */
    private static long lastBet = 10;

    /** A card on the table as it is being shown: dealt at {@code at}, maybe turned over at {@code flipAt}. */
    private static final class Shown {
        int card;
        final long at;
        int flipTo = Cards.HIDDEN;
        long flipAt = -1;
        boolean landed;
        boolean turned;
        /** Where it left the dealer's hand; set when it does. */
        float fromX = Float.NaN;
        float fromY;

        Shown(int card, long at) {
            this.card = card;
            this.at = at;
        }

        int visible(long now) {
            return flipAt >= 0 && now >= flipAt + TURN_MS / 2 ? flipTo : card;
        }
    }

    /** Sized so the hands rest on the table's edge, with the cap near the top. */
    private final Dealer dealer = new Dealer(CX, 138, 122);
    /** Whether the dealer has a card in its hand, on its way from the shoe. */
    private boolean holding;
    private final List<Shown> playerCards = new ArrayList<>();
    private final List<Shown> dealerCards = new ArrayList<>();
    private long bet = lastBet;
    private JsonObject hand;
    private long staked = -1;
    private long nextFree;
    private long resultAt = -1;
    private boolean reacted;
    private boolean busy;

    public BlackjackPage(CasinoScreen screen) {
        super(screen);
    }

    @Override
    public Text title() {
        return Text.translatable("casino.blockcasino.blackjack");
    }

    /** Shows a hand left open earlier straight away, without dealing it again. */
    void resume(JsonObject hand) {
        apply(hand, true, true);
    }

    // ---- state ----

    private long now() {
        return Util.getMeasuringTimeMs();
    }

    private boolean playing() {
        return hand != null && !hand.get("over").getAsBoolean();
    }

    private boolean animating() {
        return now() < nextFree;
    }

    /** Whether the player can choose a bet and deal: no hand, or the last one is over and shown. */
    private boolean betting() {
        return hand == null || (!playing() && resultAt >= 0 && now() >= resultAt);
    }

    @Override
    public long heldBalance() {
        return hand != null && !playing() && now() < resultAt ? staked : -1;
    }

    @Override
    public void tick() {
        dealer.tick();
    }

    // ---- server ----

    private void deal() {
        if (busy) {
            return;
        }
        if (bet < screen.minBet) {
            screen.flash(Text.translatable("casino.blockcasino.pick_bet"));
            return;
        }
        if (bet > screen.balance()) {
            screen.flash(Text.translatable("casino.blockcasino.error.insufficient"));
            return;
        }
        JsonObject args = new JsonObject();
        args.addProperty("bet", bet);
        send("bj_deal", args, true);
    }

    private void move(String action) {
        if (busy || !playing() || animating()) {
            return;
        }
        screen.play(SoundEvents.UI_BUTTON_CLICK.value(), 1.2f, 0.6f);
        send(action, new JsonObject(), false);
    }

    private void send(String action, JsonObject args, boolean fresh) {
        busy = true;
        CasinoClient.request(action, args).whenComplete((json, error) -> client.execute(() -> {
            busy = false;
            if (error != null) {
                screen.flash(CasinoException.describe(error));
                return;
            }
            if (fresh) {
                lastBet = bet;
            }
            staked = json.get("staked").getAsLong();
            apply(json.getAsJsonObject("hand"), fresh, false);
        }));
    }

    /** Lines up the new cards in this hand to be dealt one after another. */
    private void apply(JsonObject next, boolean fresh, boolean instant) {
        long now = now();
        long t = instant ? now - 10_000 : Math.max(now + 120, nextFree);
        List<Integer> p = ints(next.getAsJsonArray("player"));
        List<Integer> d = ints(next.getAsJsonArray("dealer"));
        if (fresh) {
            playerCards.clear();
            dealerCards.clear();
            resultAt = -1;
            reacted = instant;
            playerCards.add(new Shown(p.get(0), t));
            t += DEAL_MS;
            dealerCards.add(new Shown(d.get(0), t));
            t += DEAL_MS;
            playerCards.add(new Shown(p.get(1), t));
            t += DEAL_MS;
            dealerCards.add(new Shown(Cards.HIDDEN, t));
            t += DEAL_MS;
        }
        for (int i = playerCards.size(); i < p.size(); i++) {
            playerCards.add(new Shown(p.get(i), t));
            t += DEAL_MS;
        }
        Shown hole = dealerCards.get(1);
        if (hole.card == Cards.HIDDEN && hole.flipAt < 0 && d.get(1) != Cards.HIDDEN) {
            hole.flipTo = d.get(1);
            hole.flipAt = t;
            t += FLIP_MS;
        }
        for (int i = dealerCards.size(); i < d.size(); i++) {
            dealerCards.add(new Shown(d.get(i), t));
            t += DEALER_DRAW_MS;
        }
        if (instant) {
            for (Shown s : playerCards) {
                s.landed = true;
            }
            for (Shown s : dealerCards) {
                s.landed = true;
                s.turned = true;
            }
            t = now;
        }
        nextFree = t;
        hand = next;
        if (!playing()) {
            resultAt = t + 150;
        }
    }

    private static List<Integer> ints(JsonArray array) {
        List<Integer> list = new ArrayList<>();
        array.forEach(e -> list.add(e.getAsInt()));
        return list;
    }

    // ---- drawing ----

    @Override
    public void renderBackground(DrawContext ctx, int x, int y, int width, int height) {
        Room.wall(ctx, x, y, width, height);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        long now = now();
        animateDealer(now);
        dealer.drawBody(ctx, delta);
        var m = ctx.getMatrices();
        m.push();
        // In front of the villager, so the table hides its legs.
        m.translate(0, 0, 150);
        drawTable(ctx);
        drawShoe(ctx);
        drawBet(ctx, now);
        drawTotals(ctx, now);
        drawControls(ctx, mouseX, mouseY);
        m.pop();
        // The arms lie on the felt; the cards go over them.
        dealer.drawArms(ctx);
        m.push();
        m.translate(0, 0, 300);
        if (holding) {
            float[] h = dealer.hand();
            CardArt.card(ctx, font, h[0] - CardArt.CARD_W / 2f, h[1] - CardArt.CARD_H / 2f, Cards.HIDDEN, 1);
        }
        drawCards(ctx, dealerCards, DEALER_Y, now);
        drawCards(ctx, playerCards, PLAYER_Y, now);
        if (hand != null && !playing() && now >= resultAt) {
            react();
            drawResult(ctx);
        }
        m.pop();
    }

    /**
     * Moves the dealer for this moment: to the shoe just before each card, a flick towards
     * where it goes as it is dealt, onto the hole card to turn it, otherwise hands down.
     * The head follows the same card.
     */
    private void animateDealer(long now) {
        long latest = Long.MIN_VALUE;
        float tx = 0;
        float ty = 0;
        boolean pick = false;
        boolean toPlayer = false;
        for (int pass = 0; pass < 2; pass++) {
            List<Shown> list = pass == 0 ? playerCards : dealerCards;
            int y = pass == 0 ? PLAYER_Y : DEALER_Y;
            for (int i = 0; i < list.size(); i++) {
                Shown s = list.get(i);
                float cx = CARDS_X + i * SPREAD + CardArt.CARD_W / 2f;
                float cy = y + CardArt.CARD_H / 2f;
                if (!s.landed && now >= s.at - REACH_MS && now < s.at && s.at - REACH_MS > latest) {
                    latest = s.at - REACH_MS;
                    tx = SHOE_X + 13;
                    ty = SHOE_Y + 4;
                    pick = true;
                    toPlayer = pass == 0;
                }
                if (now >= s.at && now < s.at + FLICK_MS && s.at > latest) {
                    latest = s.at;
                    tx = cx;
                    ty = cy;
                    pick = false;
                    toPlayer = pass == 0;
                }
                if (s.flipAt >= 0 && now >= s.flipAt - 150 && now < s.flipAt + TURN_MS && s.flipAt - 150 > latest) {
                    latest = s.flipAt - 150;
                    tx = cx;
                    ty = cy;
                    pick = false;
                    toPlayer = false;
                }
            }
        }
        holding = pick && latest != Long.MIN_VALUE && now >= latest + REACH_MS / 2;
        if (latest == Long.MIN_VALUE) {
            dealer.rest(TABLE_TOP);
            dealer.lookAt(0, playing() ? 0.05f : 0.3f);
        } else {
            dealer.reach(tx, ty);
            dealer.restOtherHand(TABLE_TOP);
            dealer.lookAt((tx - CX) / 120f, pick ? 0.35f : toPlayer ? 0.8f : 0.55f);
        }
    }

    private void drawTable(DrawContext ctx) {
        // The dealer's straight edge, then the round wooden rail and the felt inside it.
        ctx.fill(CX - RX - 8, TABLE_TOP - 5, CX + RX + 8, TABLE_TOP + 1, 0xFF3B1F0D);
        ctx.fill(CX - RX - 8, TABLE_TOP - 5, CX + RX + 8, TABLE_TOP - 4, 0xFF7A4A24);
        Shapes.ellipse(ctx, CX, TABLE_TOP, RX + 8, RY + 8, 0, 180, 0xFF4A2814);
        Shapes.ellipseRing(ctx, CX, TABLE_TOP, RX + 8, RY + 8, 2, 0, 180, 0xFF6E3F1F);
        Shapes.ellipse(ctx, CX, TABLE_TOP, RX, RY, 0, 180, FELT);
        Shapes.ellipseRing(ctx, CX, TABLE_TOP, RX, RY, 9, 0, 180, 0x26000000);
        ctx.fill(CX - RX, TABLE_TOP, CX + RX, TABLE_TOP + 2, 0x30000000);
        // Printing on the felt.
        Shapes.ellipseRing(ctx, CX, TABLE_TOP, 128, 63, 1, 18, 162, PRINT);
        printed(ctx, Text.translatable("casino.blockcasino.felt.pays"), TABLE_TOP + 38, 1);
        printed(ctx, Text.translatable("casino.blockcasino.felt.dealer"), TABLE_TOP + 49, 0.75f);
        // The betting circle.
        Shapes.ring(ctx, BET_X, BET_Y, 13, 14, PRINT);
    }

    private void printed(DrawContext ctx, Text text, int y, float scale) {
        var m = ctx.getMatrices();
        m.push();
        m.translate(CX, y, 0);
        m.scale(scale, scale, 1);
        ctx.drawText(font, text, -font.getWidth(text) / 2, 0, PRINT, false);
        m.pop();
    }

    private void drawShoe(DrawContext ctx) {
        int x = SHOE_X;
        int y = SHOE_Y;
        CardArt.card(ctx, font, x + 2, y - 3, Cards.HIDDEN, 1);
        Shapes.rounded(ctx, x - 2, y + 6, x + 28, y + 30, 0xFF141418);
        ctx.fill(x - 1, y + 7, x + 27, y + 9, 0xFF3A3A44);
        ctx.fill(x + 2, y + 12, x + 24, y + 26, 0xFF24242C);
    }

    private void drawBet(DrawContext ctx, long now) {
        long amount;
        if (hand == null) {
            amount = bet;
        } else if (playing() || now < resultAt) {
            amount = hand.get("bet").getAsLong() * (hand.get("doubled").getAsBoolean() ? 2 : 1);
        } else {
            amount = hand.has("payout") ? hand.get("payout").getAsLong() : 0;
        }
        if (amount > 0) {
            CardArt.stack(ctx, font, BET_X, BET_Y + 2, 9, amount);
        }
    }

    private void drawCards(DrawContext ctx, List<Shown> cards, int y, long now) {
        for (int i = 0; i < cards.size(); i++) {
            Shown s = cards.get(i);
            if (now < s.at) {
                continue;
            }
            float tx = CARDS_X + i * SPREAD;
            if (Float.isNaN(s.fromX)) {
                // It leaves from the dealer's hand, wherever that is now.
                float[] h = dealer.hand();
                s.fromX = h[0] - CardArt.CARD_W / 2f;
                s.fromY = h[1] - CardArt.CARD_H / 2f;
            }
            float t = ease(Math.min(1, (now - s.at) / (float) FLY_MS));
            float x = MathHelper.lerp(t, s.fromX, tx);
            float cy = MathHelper.lerp(t, s.fromY, y);
            if (!s.landed && t >= 1) {
                s.landed = true;
                screen.play(SoundEvents.ITEM_BOOK_PAGE_TURN, 1.3f + (i % 3) * 0.08f, 0.9f);
            }
            int card = s.card;
            float squeeze = 1;
            if (s.flipAt >= 0 && now >= s.flipAt) {
                float f = Math.min(1, (now - s.flipAt) / (float) TURN_MS);
                squeeze = Math.abs(1 - 2 * f);
                card = f >= 0.5f ? s.flipTo : s.card;
                if (f >= 0.5f && !s.turned) {
                    s.turned = true;
                    screen.play(SoundEvents.ITEM_BOOK_PAGE_TURN, 1.0f, 0.9f);
                }
            }
            CardArt.card(ctx, font, x, cy, card, squeeze);
        }
    }

    private void drawTotals(DrawContext ctx, long now) {
        List<Integer> mine = landed(playerCards, now);
        if (!mine.isEmpty()) {
            pill(ctx, CARDS_X - 8, PLAYER_Y + 10, total(mine));
        }
        List<Integer> theirs = landed(dealerCards, now);
        if (!theirs.isEmpty()) {
            pill(ctx, CARDS_X - 8, DEALER_Y + 10, total(theirs));
        }
    }

    private static String total(List<Integer> cards) {
        int total = Blackjack.total(cards);
        if (Blackjack.soft(cards) && total < 21) {
            return (total - 10) + "/" + total;
        }
        return Integer.toString(total);
    }

    /** Cards that have landed face up so far, for the totals. */
    private static List<Integer> landed(List<Shown> cards, long now) {
        List<Integer> out = new ArrayList<>();
        for (Shown s : cards) {
            if (s.landed) {
                int card = s.visible(now);
                if (card != Cards.HIDDEN) {
                    out.add(card);
                }
            }
        }
        return out;
    }

    /** A small dark label whose right edge is at x. */
    private void pill(DrawContext ctx, int right, int y, String text) {
        int w = font.getWidth(text) + 8;
        Shapes.rounded(ctx, right - w, y, right, y + 11, 0xC0101014);
        ctx.drawText(font, text, right - w + 4, y + 2, 0xFFFFFFFF, false);
    }

    private void react() {
        if (reacted) {
            return;
        }
        reacted = true;
        String outcome = hand.get("outcome").getAsString();
        switch (outcome) {
            case "blackjack", "win", "dealer_bust" -> {
                dealer.shakeHead();
                screen.play(SoundEvents.ENTITY_VILLAGER_NO, 1, 0.8f);
                screen.play(SoundEvents.ENTITY_PLAYER_LEVELUP, 1.4f, 0.5f);
            }
            case "push" -> screen.play(SoundEvents.ENTITY_VILLAGER_AMBIENT, 1, 0.8f);
            default -> screen.play(SoundEvents.ENTITY_VILLAGER_YES, 1, 0.8f);
        }
    }

    private void drawResult(DrawContext ctx) {
        String outcome = hand.get("outcome").getAsString();
        long stake = hand.get("bet").getAsLong() * (hand.get("doubled").getAsBoolean() ? 2 : 1);
        long net = hand.get("payout").getAsLong() - stake;
        Text title = Text.translatable("casino.blockcasino.result." + outcome);
        String amount = net > 0 ? "+" + Money.number(net) : net < 0 ? "-" + Money.number(-net) : "±0";
        int color = net > 0 ? 0xFF7CE0A0 : net < 0 ? 0xFFF08A7E : 0xFFE0D6C8;
        int w = Math.max(font.getWidth(title) * 2, font.getWidth(amount)) + 24;
        int y = TABLE_TOP + 34;
        var m = ctx.getMatrices();
        m.push();
        m.translate(0, 0, 60);
        Shapes.rounded(ctx, CX - w / 2 - 1, y - 1, CX + w / 2 + 1, y + 33, net > 0 ? CasinoScreen.GOLD : 0xFF6A5A4A);
        Shapes.rounded(ctx, CX - w / 2, y, CX + w / 2, y + 32, 0xE8140A0C);
        m.push();
        m.translate(CX, y + 4, 0);
        m.scale(2, 2, 1);
        ctx.drawText(font, title, -font.getWidth(title) / 2, 0, net > 0 ? CasinoScreen.GOLD : 0xFFFFFFFF, true);
        m.pop();
        ctx.drawText(font, amount, CX - font.getWidth(amount) / 2, y + 22, color, true);
        m.pop();
    }

    // ---- controls ----

    private void drawControls(DrawContext ctx, int mouseX, int mouseY) {
        ctx.fill(0, CONTROLS_Y, CasinoScreen.CANVAS_W, CasinoScreen.CANVAS_H, 0xE0140A0C);
        ctx.fill(0, CONTROLS_Y, CasinoScreen.CANVAS_W, CONTROLS_Y + 1, 0xFF5A3A1A);
        int y = CONTROLS_Y + 6;
        if (betting()) {
            for (int i = 0; i < CardArt.CHIPS.length; i++) {
                long value = CardArt.CHIPS[i];
                int x = 16 + i * 24;
                boolean over = hovered(x - 10, y - 2, 20, 20, mouseX, mouseY);
                CardArt.chip(ctx, font, x, y + 7 - (over ? 2 : 0), 9, value, true);
                screen.hit(x - 10, y - 2, 20, 20, () -> addChip(value));
            }
            Text label = Text.translatable("casino.blockcasino.bet", Money.number(bet));
            ctx.drawText(font, label, 136, y + 4, 0xFFFFFFFF, true);
            button(ctx, 290, y, 56, Text.translatable("casino.blockcasino.clear"), 0xFF5A4A42, bet > 0, mouseX, mouseY, () -> {
                bet = 0;
                screen.play(SoundEvents.UI_BUTTON_CLICK.value(), 1);
            });
            button(ctx, 352, y, 68, Text.translatable("casino.blockcasino.deal"), 0xFF1F8A4C, !busy && bet > 0, mouseX, mouseY, this::deal);
        } else {
            boolean ready = playing() && !busy && !animating();
            boolean canDouble = ready && hand.get("can_double").getAsBoolean() && hand.get("bet").getAsLong() <= screen.balance();
            button(ctx, CX - 104, y, 64, Text.translatable("casino.blockcasino.hit"), 0xFF1F8A4C, ready, mouseX, mouseY, () -> move("bj_hit"));
            button(ctx, CX - 32, y, 64, Text.translatable("casino.blockcasino.stand"), 0xFFB03A3A, ready, mouseX, mouseY, () -> move("bj_stand"));
            button(ctx, CX + 40, y, 64, Text.translatable("casino.blockcasino.double"), 0xFF8A6A1F, canDouble, mouseX, mouseY, () -> move("bj_double"));
        }
    }

    private void addChip(long value) {
        if (hand != null && !playing()) {
            // Changing the bet after a hand clears the last bet's chips from the table.
            hand = null;
            playerCards.clear();
            dealerCards.clear();
        }
        long next = bet + value;
        if (next > screen.maxBet) {
            screen.flash(Text.translatable("casino.blockcasino.error.bet_too_high"));
            return;
        }
        if (next > screen.balance()) {
            screen.flash(Text.translatable("casino.blockcasino.error.insufficient"));
            return;
        }
        bet = next;
        screen.play(SoundEvents.BLOCK_STONE_BUTTON_CLICK_ON, 1.6f, 0.6f);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Right-click a chip to take that much off the bet.
        if (button == 1 && betting()) {
            int y = CONTROLS_Y + 6;
            for (int i = 0; i < CardArt.CHIPS.length; i++) {
                int x = 16 + i * 24;
                if (hovered(x - 10, y - 2, 20, 20, mouseX, mouseY)) {
                    bet = Math.max(0, bet - CardArt.CHIPS[i]);
                    screen.play(SoundEvents.BLOCK_STONE_BUTTON_CLICK_OFF, 1.4f, 0.6f);
                    return true;
                }
            }
        }
        return false;
    }

    private void button(DrawContext ctx, int x, int y, int w, Text label, int color, boolean enabled,
                        int mouseX, int mouseY, Runnable action) {
        PixelButton button = new PixelButton(x, y, w, 15);
        button.draw(ctx, font, label, enabled ? color : 0xFF3A3236, enabled ? mouseX : -1, mouseY);
        if (enabled) {
            screen.hit(x, y, w, 15, action);
        }
    }

    private static float ease(float t) {
        return 1 - (1 - t) * (1 - t) * (1 - t);
    }
}
