package io.github.efkrdnz.blockcasino.test;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import io.github.efkrdnz.blockbank.server.BankData;
import io.github.efkrdnz.blockbank.server.BankServer;
import io.github.efkrdnz.blockcasino.game.Blackjack;
import io.github.efkrdnz.blockcasino.game.Cards;
import io.github.efkrdnz.blockcasino.game.Roulette;
import io.github.efkrdnz.blockcasino.game.Roulette.Bet;
import io.github.efkrdnz.blockcasino.game.Roulette.Kind;
import io.github.efkrdnz.blockcasino.game.Shoe;
import io.github.efkrdnz.blockcasino.server.CasinoServer;
import java.util.List;
import java.util.UUID;
import java.util.function.IntSupplier;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;

/** Runs on a real server: ./gradlew :casino:runGametest */
public class CasinoGameTest implements FabricGameTest {
    private static final int S = Cards.SPADES;
    private static final int H = Cards.HEARTS;
    private static final int D = Cards.DIAMONDS;
    private static final int C = Cards.CLUBS;

    private static FakePlayer player(TestContext ctx, String name, long balance) {
        FakePlayer player = FakePlayer.get(ctx.getWorld(), new GameProfile(UUID.randomUUID(), name));
        BankServer.change(ctx.getWorld().getServer(), player.getUuid(), balance, "admin", "", "");
        return player;
    }

    private static long balance(TestContext ctx, ServerPlayerEntity player) {
        return BankData.get(ctx.getWorld().getServer()).balance(player.getUuid());
    }

    private static JsonObject act(ServerPlayerEntity player, String action, JsonObject args) {
        CasinoServer.forgetCooldowns(player.getUuid());
        return CasinoServer.dispatch(player, action, args);
    }

    private static JsonObject deal(ServerPlayerEntity player, long bet, int... cards) {
        CasinoServer.stackShoe(player.getUuid(), Shoe.stacked(cards));
        JsonObject args = new JsonObject();
        args.addProperty("bet", bet);
        return act(player, "bj_deal", args);
    }

    private static String refusal(ServerPlayerEntity player, String action, JsonObject args) {
        try {
            act(player, action, args);
            return null;
        } catch (CasinoServer.Refused e) {
            return e.getMessage();
        }
    }

    private static String outcome(JsonObject answer) {
        JsonObject hand = answer.getAsJsonObject("hand");
        return hand.has("outcome") ? hand.get("outcome").getAsString() : null;
    }

    // ---- blackjack ----

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void blackjackPaysThreeToTwo(TestContext ctx) {
        FakePlayer player = player(ctx, "Natural", 100);
        // Player A, K; dealer 9 showing, 7 under.
        JsonObject answer = deal(player, 10, Cards.of(1, S), Cards.of(9, H), Cards.of(13, C), Cards.of(7, D));
        ctx.assertEquals("blackjack", outcome(answer), "ace and king is blackjack");
        ctx.assertEquals(115L, balance(ctx, player), "a 10 bet on blackjack wins 15");
        ctx.assertEquals(90L, answer.get("staked").getAsLong(), "the balance before winnings is sent for the animation");
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void dealerBlackjackEndsTheHand(TestContext ctx) {
        FakePlayer player = player(ctx, "Unlucky", 100);
        JsonObject answer = deal(player, 10, Cards.of(10, S), Cards.of(1, H), Cards.of(9, C), Cards.of(12, D));
        ctx.assertEquals("dealer_blackjack", outcome(answer), "the dealer peeks and has blackjack");
        ctx.assertEquals(90L, balance(ctx, player), "the bet is lost");
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void standAndWin(TestContext ctx) {
        FakePlayer player = player(ctx, "Stander", 100);
        // Player 10+9 = 19; dealer 10 + 7 = 17 stands.
        JsonObject answer = deal(player, 10, Cards.of(10, S), Cards.of(10, H), Cards.of(9, C), Cards.of(7, D));
        ctx.assertTrue(outcome(answer) == null, "the hand goes on");
        ctx.assertEquals(90L, balance(ctx, player), "the bet is taken when dealt");
        JsonArray dealer = answer.getAsJsonObject("hand").getAsJsonArray("dealer");
        ctx.assertEquals(Cards.HIDDEN, dealer.get(1).getAsInt(), "the hole card is not sent while the player plays");
        answer = act(player, "bj_stand", new JsonObject());
        ctx.assertEquals("win", outcome(answer), "19 beats 17");
        ctx.assertEquals(110L, balance(ctx, player), "a win pays even money");
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void hitAndBust(TestContext ctx) {
        FakePlayer player = player(ctx, "Greedy", 50);
        deal(player, 20, Cards.of(10, S), Cards.of(9, H), Cards.of(6, C), Cards.of(8, D), Cards.of(13, H));
        JsonObject answer = act(player, "bj_hit", new JsonObject());
        ctx.assertEquals("bust", outcome(answer), "16 plus a king is 26");
        ctx.assertEquals(30L, balance(ctx, player), "the bet is lost");
        ctx.assertEquals(2, answer.getAsJsonObject("hand").getAsJsonArray("dealer").size(), "the dealer doesn't draw when the player busts");
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void doubleDownPaysDouble(TestContext ctx) {
        FakePlayer player = player(ctx, "Doubler", 100);
        // Player 5+6 = 11, doubles and gets a 10; dealer 10+7.
        deal(player, 20, Cards.of(5, S), Cards.of(10, H), Cards.of(6, C), Cards.of(7, D), Cards.of(10, C));
        JsonObject answer = act(player, "bj_double", new JsonObject());
        ctx.assertEquals("win", outcome(answer), "21 beats 17");
        ctx.assertEquals(140L, balance(ctx, player), "40 at stake wins 40");
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void dealerDrawsToSeventeenAndBusts(TestContext ctx) {
        FakePlayer player = player(ctx, "Patient", 100);
        // Player 10+2 = 12 stands; dealer 10+6 = 16 draws a 9.
        deal(player, 10, Cards.of(10, S), Cards.of(10, H), Cards.of(2, C), Cards.of(6, D), Cards.of(9, C));
        JsonObject answer = act(player, "bj_stand", new JsonObject());
        ctx.assertEquals("dealer_bust", outcome(answer), "16 plus 9 is a bust");
        ctx.assertEquals(110L, balance(ctx, player), "a dealer bust pays even money");
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void pushReturnsTheBet(TestContext ctx) {
        FakePlayer player = player(ctx, "Even", 100);
        deal(player, 10, Cards.of(10, S), Cards.of(10, H), Cards.of(8, C), Cards.of(8, D));
        JsonObject answer = act(player, "bj_stand", new JsonObject());
        ctx.assertEquals("push", outcome(answer), "18 against 18");
        ctx.assertEquals(100L, balance(ctx, player), "the bet comes back");
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void betsAreChecked(TestContext ctx) {
        FakePlayer player = player(ctx, "Careful", 15);
        JsonObject big = new JsonObject();
        big.addProperty("bet", 20);
        ctx.assertEquals("insufficient", refusal(player, "bj_deal", big), "can't bet more than the account holds");
        JsonObject huge = new JsonObject();
        huge.addProperty("bet", CasinoServer.MAX_BET + 1);
        ctx.assertEquals("bet_too_high", refusal(player, "bj_deal", huge), "the table has a limit");
        JsonObject zero = new JsonObject();
        zero.addProperty("bet", 0);
        ctx.assertEquals("bad_amount", refusal(player, "bj_deal", zero), "no empty bets");
        ctx.assertEquals("no_hand", refusal(player, "bj_hit", new JsonObject()), "no hitting without a hand");
        deal(player, 10, Cards.of(10, S), Cards.of(10, H), Cards.of(5, C), Cards.of(8, D));
        JsonObject again = new JsonObject();
        again.addProperty("bet", 1);
        ctx.assertEquals("in_hand", refusal(player, "bj_deal", again), "one hand at a time");
        ctx.assertEquals("insufficient", refusal(player, "bj_double", new JsonObject()), "doubling needs the money too");
        ctx.assertEquals(5L, balance(ctx, player), "refusals take nothing");
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void leavingFinishesTheHand(TestContext ctx) {
        FakePlayer player = player(ctx, "Leaver", 100);
        deal(player, 10, Cards.of(10, S), Cards.of(10, H), Cards.of(10, C), Cards.of(7, D));
        CasinoServer.left(ctx.getWorld().getServer(), player.getUuid());
        ctx.assertEquals(110L, balance(ctx, player), "20 stands against 17 and is paid on leaving");
        ctx.assertEquals("no_hand", refusal(player, "bj_stand", new JsonObject()), "the hand is gone");
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void reopeningFindsTheHand(TestContext ctx) {
        FakePlayer player = player(ctx, "Returner", 100);
        deal(player, 10, Cards.of(10, S), Cards.of(10, H), Cards.of(5, C), Cards.of(7, D));
        JsonObject hello = act(player, "hello", new JsonObject());
        ctx.assertTrue(hello.has("hand"), "the open hand is sent back");
        ctx.assertEquals(Cards.HIDDEN, hello.getAsJsonObject("hand").getAsJsonArray("dealer").get(1).getAsInt(), "still face down");
        CasinoServer.left(ctx.getWorld().getServer(), player.getUuid());
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void blackjackTotals(TestContext ctx) {
        ctx.assertEquals(21, Blackjack.total(List.of(Cards.of(1, S), Cards.of(13, H))), "A K");
        ctx.assertEquals(12, Blackjack.total(List.of(Cards.of(1, S), Cards.of(1, H))), "A A");
        ctx.assertEquals(21, Blackjack.total(List.of(Cards.of(1, S), Cards.of(1, H), Cards.of(9, C))), "A A 9");
        ctx.assertEquals(13, Blackjack.total(List.of(Cards.of(1, S), Cards.of(5, H), Cards.of(7, C))), "A 5 7");
        ctx.assertTrue(Blackjack.soft(List.of(Cards.of(1, S), Cards.of(6, H))), "A 6 is soft 17");
        ctx.assertTrue(!Blackjack.soft(List.of(Cards.of(1, S), Cards.of(6, H), Cards.of(10, C))), "A 6 10 is hard 17");
        // The dealer stands on soft 17: A 6 draws nothing.
        Blackjack hand = Blackjack.deal(Shoe.stacked(Cards.of(10, S), Cards.of(1, H), Cards.of(8, C), Cards.of(6, D), Cards.of(5, C)), 10);
        hand.stand(Shoe.stacked(Cards.of(5, C)));
        ctx.assertEquals(2, hand.dealerCards().size(), "the dealer stands on soft 17");
        ctx.assertEquals(Blackjack.Outcome.WIN, hand.outcome(), "18 beats 17");
        ctx.complete();
    }

    // ---- roulette ----

    private static JsonObject spin(ServerPlayerEntity player, int number, Object... bets) {
        IntSupplier before = CasinoServer.wheel;
        CasinoServer.wheel = () -> number;
        try {
            JsonArray list = new JsonArray();
            for (int i = 0; i < bets.length; i += 3) {
                JsonObject bet = new JsonObject();
                bet.addProperty("kind", ((Kind) bets[i]).name());
                bet.addProperty("n", (Integer) bets[i + 1]);
                bet.addProperty("amount", (Integer) bets[i + 2]);
                list.add(bet);
            }
            JsonObject args = new JsonObject();
            args.add("bets", list);
            return act(player, "roulette_spin", args);
        } finally {
            CasinoServer.wheel = before;
        }
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void roulettePays(TestContext ctx) {
        FakePlayer player = player(ctx, "Spinner", 100);
        // 17 is black and odd, in the second dozen and the second column.
        JsonObject answer = spin(player, 17, Kind.STRAIGHT, 17, 2, Kind.RED, 0, 10, Kind.ODD, 0, 5,
                Kind.DOZEN, 2, 3, Kind.COLUMN, 2, 4);
        ctx.assertEquals(17, answer.get("number").getAsInt(), "the wheel says 17");
        // 2*36 + 0 + 5*2 + 3*3 + 4*3 = 72 + 10 + 9 + 12 = 103 back on 24 bet.
        ctx.assertEquals(103L, answer.get("returned").getAsLong(), "each winning bet pays its odds");
        ctx.assertEquals(179L, balance(ctx, player), "100 - 24 + 103");
        ctx.assertEquals(76L, answer.get("staked").getAsLong(), "balance before winnings");
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void zeroLosesOutsideBets(TestContext ctx) {
        FakePlayer player = player(ctx, "Zero", 100);
        JsonObject answer = spin(player, 0, Kind.RED, 0, 10, Kind.BLACK, 0, 10, Kind.EVEN, 0, 10, Kind.LOW, 0, 10);
        ctx.assertEquals(0L, answer.get("returned").getAsLong(), "zero is neither red nor black, even nor low");
        ctx.assertEquals(60L, balance(ctx, player), "all four bets lost");
        answer = spin(player, 0, Kind.STRAIGHT, 0, 1);
        ctx.assertEquals(36L, answer.get("returned").getAsLong(), "a bet on zero pays 35 to 1");
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void rouletteBetsAreChecked(TestContext ctx) {
        FakePlayer player = player(ctx, "Checker", 2_000);
        ctx.assertEquals("bad_bet", refusalSpin(player, Kind.STRAIGHT, 37, 1), "there is no 37");
        ctx.assertEquals("bad_bet", refusalSpin(player, Kind.DOZEN, 4, 1), "three dozens only");
        ctx.assertEquals("bad_bet", refusalSpin(player, Kind.RED, 5, 1), "red takes no number");
        ctx.assertEquals("bet_too_high", refusalSpin(player, Kind.RED, 0, 600, Kind.BLACK, 0, 600), "the table limit is for the whole spin");
        ctx.assertEquals("bad_amount", refusalSpin(player, Kind.RED, 0, -5), "no negative bets");
        ctx.assertEquals("no_bets", refusalSpin(player), "something must be on the table");
        ctx.assertEquals(2_000L, balance(ctx, player), "refusals take nothing");
        FakePlayer poor = player(ctx, "Poor", 3);
        ctx.assertEquals("insufficient", refusalSpin(poor, Kind.RED, 0, 4), "can't bet more than the account holds");
        ctx.complete();
    }

    private static String refusalSpin(ServerPlayerEntity player, Object... bets) {
        try {
            spin(player, 1, bets);
            return null;
        } catch (CasinoServer.Refused e) {
            return e.getMessage();
        }
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void rouletteTable(TestContext ctx) {
        int reds = 0;
        for (int n = 1; n <= 36; n++) {
            reds += Roulette.red(n) ? 1 : 0;
            ctx.assertTrue(new Bet(Kind.COLUMN, (n - 1) % 3 + 1, 1).wins(n), "column of " + n);
            ctx.assertTrue(new Bet(Kind.DOZEN, (n - 1) / 12 + 1, 1).wins(n), "dozen of " + n);
            ctx.assertTrue(new Bet(Kind.RED, 0, 1).wins(n) != new Bet(Kind.BLACK, 0, 1).wins(n), n + " is red or black");
        }
        ctx.assertEquals(18, reds, "half the numbers are red");
        ctx.assertEquals(37L, java.util.Arrays.stream(Roulette.WHEEL).distinct().count(), "every number is on the wheel once");
        ctx.assertEquals(3L, new Bet(Kind.COLUMN, 3, 1).returns(36), "36 is in the third column, 2 to 1");
        ctx.complete();
    }
}
