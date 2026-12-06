package io.github.efkrdnz.blockcasino.server;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import io.github.efkrdnz.blockcasino.game.Blackjack;
import io.github.efkrdnz.blockcasino.game.Cards;
import io.github.efkrdnz.blockcasino.game.Shoe;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;

/**
 * Blackjack for up to five friends against one dealer, with the same rules as the solo table.
 * A round goes: betting (it starts once everyone has bet, or when the clock runs out after the
 * first bet), each player's turn from the dealer's left, the dealer's hand, then the result.
 * A player who doesn't act in time stands. Bets are taken when placed and paid when the round
 * ends, to the player's account even if they have left the table.
 */
public final class BlackjackRoom extends Room {
    public static final int SEATS = 5;
    public static final long BET_MS = 15_000;
    public static final long TURN_MS = 25_000;
    public static final long RESULT_MS = 5_000;
    /** Time the app takes to deal one card, and to draw one for the dealer, so timers wait for it. */
    static final long DEAL_MS = 380;
    static final long DEALER_DRAW_MS = 650;

    enum Phase { BETTING, PLAYING, RESULT }

    /** A player's place at the table and their hand this round. */
    static final class Seat {
        final UUID player;
        final String name;
        long bet;
        boolean doubled;
        final List<Integer> cards = new ArrayList<>();
        boolean done;
        Blackjack.Outcome outcome;
        long payout;

        Seat(UUID player, String name) {
            this.player = player;
            this.name = name;
        }

        boolean inHand() {
            return !cards.isEmpty();
        }

        long stake() {
            return doubled ? 2 * bet : bet;
        }
    }

    Shoe shoe = new Shoe();
    final Seat[] seats = new Seat[SEATS];
    /** Hands of players who left mid-round: played out and paid with everyone else's. */
    private final List<Seat> departed = new ArrayList<>();
    final List<Integer> dealer = new ArrayList<>();
    Phase phase = Phase.BETTING;
    int turn = -1;
    long deadline;
    int round;

    BlackjackRoom(int id, boolean open) {
        super(id, "blackjack", open);
    }

    @Override
    int capacity() {
        return SEATS;
    }

    @Override
    void joined(UUID player, String name) {
        for (int i = 0; i < SEATS; i++) {
            if (seats[i] == null) {
                seats[i] = new Seat(player, name);
                return;
            }
        }
    }

    private int seatOf(UUID player) {
        for (int i = 0; i < SEATS; i++) {
            if (seats[i] != null && seats[i].player.equals(player)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    void left(MinecraftServer server, UUID player) {
        int index = seatOf(player);
        if (index < 0) {
            return;
        }
        Seat seat = seats[index];
        seats[index] = null;
        if (phase == Phase.BETTING) {
            CasinoServer.give(server, player, seat.bet, "Blackjack (bet returned)");
            return;
        }
        if (phase == Phase.PLAYING && seat.inHand()) {
            seat.done = true;
            departed.add(seat);
            if (turn == index) {
                nextTurn(server, Rooms.clock.getAsLong());
            }
        }
    }

    @Override
    void act(MinecraftServer server, UUID player, String action, JsonObject args) {
        int index = seatOf(player);
        if (index < 0) {
            throw new CasinoServer.Refused("no_room");
        }
        Seat seat = seats[index];
        long now = Rooms.clock.getAsLong();
        switch (action) {
            case "bet" -> {
                if (phase != Phase.BETTING) {
                    throw new CasinoServer.Refused("not_now");
                }
                if (seat.bet > 0) {
                    throw new CasinoServer.Refused("in_hand");
                }
                long amount = CasinoServer.amount(args, "bet", CasinoServer.MAX_BET);
                if (!CasinoServer.take(server, player, amount, "Blackjack")) {
                    throw new CasinoServer.Refused("insufficient");
                }
                seat.bet = amount;
                if (deadline == 0) {
                    deadline = now + BET_MS;
                }
                if (everyoneBet()) {
                    deal(server, now);
                }
            }
            case "hit", "stand", "double" -> {
                if (phase != Phase.PLAYING || turn != index) {
                    throw new CasinoServer.Refused("not_your_turn");
                }
                move(server, seat, action, now);
            }
            default -> throw new CasinoServer.Refused("bad_request");
        }
    }

    private boolean everyoneBet() {
        for (Seat seat : seats) {
            if (seat != null && seat.bet == 0) {
                return false;
            }
        }
        return true;
    }

    private void move(MinecraftServer server, Seat seat, String action, long now) {
        switch (action) {
            case "hit" -> {
                seat.cards.add(shoe.draw());
                int total = Blackjack.total(seat.cards);
                if (total > 21) {
                    seat.outcome = Blackjack.Outcome.BUST;
                    seat.done = true;
                } else if (total == 21) {
                    seat.done = true;
                }
            }
            case "stand" -> seat.done = true;
            case "double" -> {
                if (seat.cards.size() != 2 || seat.doubled) {
                    throw new CasinoServer.Refused("cant_double");
                }
                if (!CasinoServer.take(server, seat.player, seat.bet, "Blackjack (double)")) {
                    throw new CasinoServer.Refused("insufficient");
                }
                seat.doubled = true;
                seat.cards.add(shoe.draw());
                if (Blackjack.total(seat.cards) > 21) {
                    seat.outcome = Blackjack.Outcome.BUST;
                }
                seat.done = true;
            }
            default -> throw new CasinoServer.Refused("bad_request");
        }
        if (seat.done) {
            nextTurn(server, now);
        } else {
            deadline = now + TURN_MS + DEAL_MS;
        }
    }

    /** Deals everyone who bet: a card each round the table, the dealer's second face down. */
    private void deal(MinecraftServer server, long now) {
        round++;
        dealer.clear();
        int dealt = 0;
        for (int pass = 0; pass < 2; pass++) {
            for (Seat seat : seats) {
                if (seat != null && seat.bet > 0) {
                    seat.cards.add(shoe.draw());
                    dealt++;
                }
            }
            dealer.add(shoe.draw());
            dealt++;
        }
        phase = Phase.PLAYING;
        boolean dealerNatural = Blackjack.isBlackjack(dealer);
        for (Seat seat : seats) {
            if (seat == null || !seat.inHand()) {
                continue;
            }
            boolean natural = Blackjack.isBlackjack(seat.cards);
            if (dealerNatural) {
                seat.outcome = natural ? Blackjack.Outcome.PUSH : Blackjack.Outcome.DEALER_BLACKJACK;
                seat.done = true;
            } else if (natural) {
                seat.outcome = Blackjack.Outcome.BLACKJACK;
                seat.done = true;
            }
        }
        turn = -1;
        // The first turn's clock starts once the cards have landed.
        nextTurn(server, now + dealt * DEAL_MS);
    }

    /** Passes the turn to the next player still in; when there is none, the dealer plays. */
    private void nextTurn(MinecraftServer server, long now) {
        for (int i = turn + 1; i < SEATS; i++) {
            Seat seat = seats[i];
            if (seat != null && seat.inHand() && !seat.done) {
                turn = i;
                deadline = now + TURN_MS;
                return;
            }
        }
        turn = -1;
        finishRound(server, now);
    }

    private List<Seat> hands() {
        List<Seat> hands = new ArrayList<>(departed);
        for (Seat seat : seats) {
            if (seat != null && seat.inHand()) {
                hands.add(seat);
            }
        }
        return hands;
    }

    /** The dealer plays (if anyone is still standing against it) and everyone is paid. */
    private void finishRound(MinecraftServer server, long now) {
        List<Seat> hands = hands();
        boolean anyoneStanding = false;
        for (Seat seat : hands) {
            if (seat.outcome == null) {
                anyoneStanding = true;
            }
        }
        int before = dealer.size();
        if (anyoneStanding) {
            while (Blackjack.total(dealer) < 17) {
                dealer.add(shoe.draw());
            }
        }
        int theirs = Blackjack.total(dealer);
        for (Seat seat : hands) {
            if (seat.outcome == null) {
                int mine = Blackjack.total(seat.cards);
                if (theirs > 21) {
                    seat.outcome = Blackjack.Outcome.DEALER_BUST;
                } else if (mine > theirs) {
                    seat.outcome = Blackjack.Outcome.WIN;
                } else if (mine == theirs) {
                    seat.outcome = Blackjack.Outcome.PUSH;
                } else {
                    seat.outcome = Blackjack.Outcome.LOSE;
                }
            }
            seat.payout = switch (seat.outcome) {
                case BLACKJACK -> seat.bet + seat.bet * 3 / 2;
                case WIN, DEALER_BUST -> 2 * seat.stake();
                case PUSH -> seat.stake();
                case LOSE, BUST, DEALER_BLACKJACK -> 0;
            };
            String what = seat.outcome == Blackjack.Outcome.PUSH ? "Blackjack (push)" : "Blackjack win";
            CasinoServer.give(server, seat.player, seat.payout, what);
        }
        departed.clear();
        phase = Phase.RESULT;
        // The hole card turns over, then each card the dealer drew, then the result shows.
        deadline = now + RESULT_MS + (dealer.size() - before + 1) * DEALER_DRAW_MS;
    }

    private void newRound() {
        phase = Phase.BETTING;
        deadline = 0;
        turn = -1;
        dealer.clear();
        for (Seat seat : seats) {
            if (seat != null) {
                seat.bet = 0;
                seat.doubled = false;
                seat.cards.clear();
                seat.done = false;
                seat.outcome = null;
                seat.payout = 0;
            }
        }
    }

    @Override
    boolean tick(MinecraftServer server, long now) {
        if (deadline == 0 || now < deadline) {
            return false;
        }
        switch (phase) {
            case BETTING -> {
                boolean anyBet = false;
                for (Seat seat : seats) {
                    anyBet |= seat != null && seat.bet > 0;
                }
                if (anyBet) {
                    deal(server, now);
                } else {
                    deadline = 0;
                }
            }
            case PLAYING -> {
                // Out of time: the player stands.
                if (turn >= 0 && seats[turn] != null) {
                    seats[turn].done = true;
                }
                nextTurn(server, now);
            }
            case RESULT -> newRound();
        }
        return true;
    }

    @Override
    void shutdown(MinecraftServer server) {
        if (phase == Phase.BETTING) {
            for (Seat seat : seats) {
                if (seat != null) {
                    CasinoServer.give(server, seat.player, seat.bet, "Blackjack (bet returned)");
                    seat.bet = 0;
                }
            }
        } else if (phase == Phase.PLAYING) {
            for (Seat seat : hands()) {
                seat.done = true;
            }
            finishRound(server, Rooms.clock.getAsLong());
        }
    }

    @Override
    JsonObject gameState(UUID viewer, long now) {
        JsonObject json = new JsonObject();
        json.addProperty("phase", phase.name().toLowerCase(Locale.ROOT));
        json.addProperty("round", round);
        json.addProperty("turn", turn);
        json.addProperty("deadline_in", left(deadline, now));
        boolean reveal = phase == Phase.RESULT;
        JsonArray dealerCards = new JsonArray();
        List<Integer> visible = new ArrayList<>();
        for (int i = 0; i < dealer.size(); i++) {
            int card = i == 1 && !reveal ? Cards.HIDDEN : dealer.get(i);
            dealerCards.add(card);
            visible.add(card);
        }
        json.add("dealer", dealerCards);
        json.addProperty("dealer_total", Blackjack.total(visible));
        JsonArray list = new JsonArray();
        for (int i = 0; i < SEATS; i++) {
            Seat seat = seats[i];
            if (seat == null) {
                list.add(com.google.gson.JsonNull.INSTANCE);
                continue;
            }
            JsonObject s = new JsonObject();
            s.addProperty("name", seat.name);
            s.addProperty("you", seat.player.equals(viewer));
            s.addProperty("bet", seat.bet);
            s.addProperty("doubled", seat.doubled);
            JsonArray cards = new JsonArray();
            seat.cards.forEach(cards::add);
            s.add("cards", cards);
            s.addProperty("total", Blackjack.total(seat.cards));
            s.addProperty("soft", Blackjack.soft(seat.cards));
            s.addProperty("done", seat.done);
            if (seat.outcome != null && reveal) {
                s.addProperty("outcome", seat.outcome.name().toLowerCase(Locale.ROOT));
                s.addProperty("payout", seat.payout);
            } else if (seat.outcome == Blackjack.Outcome.BUST) {
                s.addProperty("outcome", "bust");
            }
            s.addProperty("can_double", phase == Phase.PLAYING && turn == i && seat.cards.size() == 2 && !seat.doubled);
            list.add(s);
        }
        json.add("seats", list);
        return json;
    }

}
