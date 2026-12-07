package io.github.efkrdnz.blockcasino.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One hand of blackjack against the house. The rules: six decks, the dealer stands on all 17s
 * and peeks for blackjack, blackjack pays 3 to 2, double down on any first two cards (one more
 * card, then stand). No splits or insurance yet.
 *
 * <p>Money is not handled here: {@link #stake()} is what the player has bet and
 * {@link #payout()} what they get back when the hand is over (stake included).
 */
public final class Blackjack {
    public enum Outcome {
        /** A natural 21 with the first two cards: pays 3 to 2. */
        BLACKJACK,
        WIN,
        DEALER_BUST,
        PUSH,
        LOSE,
        BUST,
        DEALER_BLACKJACK
    }

    private final long bet;
    private final List<Integer> player = new ArrayList<>();
    private final List<Integer> dealer = new ArrayList<>();
    private boolean doubled;
    private Outcome outcome;

    private Blackjack(long bet) {
        this.bet = bet;
    }

    /** Deals a new hand: player, dealer, player, dealer (face down). It may be over at once. */
    public static Blackjack deal(Shoe shoe, long bet) {
        Blackjack hand = new Blackjack(bet);
        hand.player.add(shoe.draw());
        hand.dealer.add(shoe.draw());
        hand.player.add(shoe.draw());
        hand.dealer.add(shoe.draw());
        boolean playerNatural = isBlackjack(hand.player);
        // The dealer peeks under an ace or a ten: a dealer blackjack ends the hand at once.
        if (isBlackjack(hand.dealer)) {
            hand.outcome = playerNatural ? Outcome.PUSH : Outcome.DEALER_BLACKJACK;
        } else if (playerNatural) {
            hand.outcome = Outcome.BLACKJACK;
        }
        return hand;
    }

    public void hit(Shoe shoe) {
        requirePlaying();
        player.add(shoe.draw());
        int total = total(player);
        if (total > 21) {
            outcome = Outcome.BUST;
        } else if (total == 21) {
            dealerPlays(shoe);
        }
    }

    public void stand(Shoe shoe) {
        requirePlaying();
        dealerPlays(shoe);
    }

    /** Doubles the bet, takes exactly one more card and stands. The caller takes the extra bet. */
    public void doubleDown(Shoe shoe) {
        if (!canDouble()) {
            throw new IllegalStateException("can't double");
        }
        doubled = true;
        player.add(shoe.draw());
        if (total(player) > 21) {
            outcome = Outcome.BUST;
        } else {
            dealerPlays(shoe);
        }
    }

    public boolean canDouble() {
        return !over() && player.size() == 2;
    }

    private void dealerPlays(Shoe shoe) {
        while (total(dealer) < 17) {
            dealer.add(shoe.draw());
        }
        int mine = total(player);
        int theirs = total(dealer);
        if (theirs > 21) {
            outcome = Outcome.DEALER_BUST;
        } else if (mine > theirs) {
            outcome = Outcome.WIN;
        } else if (mine == theirs) {
            outcome = Outcome.PUSH;
        } else {
            outcome = Outcome.LOSE;
        }
    }

    private void requirePlaying() {
        if (over()) {
            throw new IllegalStateException("hand is over");
        }
    }

    public boolean over() {
        return outcome != null;
    }

    /** Null while the player is still deciding. */
    public Outcome outcome() {
        return outcome;
    }

    public long bet() {
        return bet;
    }

    public boolean doubled() {
        return doubled;
    }

    /** Everything the player has put in: the bet, twice if they doubled. */
    public long stake() {
        return doubled ? 2 * bet : bet;
    }

    /** What goes back to the player once the hand is over, their stake included; 0 if they lost. */
    public long payout() {
        if (outcome == null) {
            return 0;
        }
        return switch (outcome) {
            case BLACKJACK -> bet + bet * 3 / 2;
            case WIN, DEALER_BUST -> 2 * stake();
            case PUSH -> stake();
            case LOSE, BUST, DEALER_BLACKJACK -> 0;
        };
    }

    public List<Integer> playerCards() {
        return Collections.unmodifiableList(player);
    }

    public List<Integer> dealerCards() {
        return Collections.unmodifiableList(dealer);
    }

    /** The dealer's cards as the player may see them: the hole card stays hidden while they play. */
    public List<Integer> visibleDealerCards() {
        if (over()) {
            return dealerCards();
        }
        return List.of(dealer.get(0), Cards.HIDDEN);
    }

    /** Best total of a hand, counting one ace as 11 when that doesn't go over 21. */
    public static int total(List<Integer> cards) {
        int sum = 0;
        boolean ace = false;
        for (int card : cards) {
            if (card == Cards.HIDDEN) {
                continue;
            }
            sum += Cards.points(card);
            ace |= Cards.rank(card) == 1;
        }
        return ace && sum + 10 <= 21 ? sum + 10 : sum;
    }

    /** Whether the total counts an ace as 11 ("soft 17"). */
    public static boolean soft(List<Integer> cards) {
        int sum = 0;
        boolean ace = false;
        for (int card : cards) {
            if (card == Cards.HIDDEN) {
                continue;
            }
            sum += Cards.points(card);
            ace |= Cards.rank(card) == 1;
        }
        return ace && sum + 10 <= 21;
    }

    public static boolean isBlackjack(List<Integer> cards) {
        return cards.size() == 2 && total(cards) == 21;
    }
}
