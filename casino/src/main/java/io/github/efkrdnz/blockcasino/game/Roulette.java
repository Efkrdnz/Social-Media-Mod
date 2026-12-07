package io.github.efkrdnz.blockcasino.game;

/**
 * European roulette: one zero, 37 pockets. Bets and what they pay, as on the table: a single
 * number pays 35 to 1, a dozen or a column 2 to 1, red/black, odd/even and 1-18/19-36 even
 * money. Zero loses every outside bet.
 */
public final class Roulette {
    public static final int POCKETS = 37;
    /** The numbers in their order around the wheel, clockwise from zero. */
    public static final int[] WHEEL = {0, 32, 15, 19, 4, 21, 2, 25, 17, 34, 6, 27, 13, 36, 11, 30, 8, 23, 10,
            5, 24, 16, 33, 1, 20, 14, 31, 9, 22, 18, 29, 7, 28, 12, 35, 3, 26};
    private static final boolean[] RED = new boolean[POCKETS];

    static {
        for (int n : new int[] {1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36}) {
            RED[n] = true;
        }
    }

    public enum Kind {
        STRAIGHT(35), RED(1), BLACK(1), ODD(1), EVEN(1), LOW(1), HIGH(1), DOZEN(2), COLUMN(2);

        /** Winnings per emerald bet, besides getting the bet back. */
        public final int pays;

        Kind(int pays) {
            this.pays = pays;
        }
    }

    /**
     * A bet. {@code n} is the number for {@link Kind#STRAIGHT} (0 to 36), which dozen or column
     * for {@link Kind#DOZEN} and {@link Kind#COLUMN} (1 to 3), and 0 for the others.
     */
    public record Bet(Kind kind, int n, long amount) {
        public boolean valid() {
            return switch (kind) {
                case STRAIGHT -> n >= 0 && n < POCKETS;
                case DOZEN, COLUMN -> n >= 1 && n <= 3;
                default -> n == 0;
            };
        }

        public boolean wins(int number) {
            return covers(kind, n, number);
        }

        /** What this bet gives back when {@code number} comes up: bet plus winnings, or 0. */
        public long returns(int number) {
            return wins(number) ? amount * (kind.pays + 1) : 0;
        }
    }

    private Roulette() {
    }

    /** Whether a bet of this kind on {@code n} wins on {@code number}. */
    public static boolean covers(Kind kind, int n, int number) {
        if (kind == Kind.STRAIGHT) {
            return number == n;
        }
        if (number == 0) {
            return false;
        }
        return switch (kind) {
            case RED -> RED[number];
            case BLACK -> !RED[number];
            case ODD -> number % 2 == 1;
            case EVEN -> number % 2 == 0;
            case LOW -> number <= 18;
            case HIGH -> number >= 19;
            case DOZEN -> (number - 1) / 12 + 1 == n;
            case COLUMN -> (number - 1) % 3 + 1 == n;
            case STRAIGHT -> false;
        };
    }

    public static boolean red(int number) {
        return number > 0 && RED[number];
    }

    /** Where a number is around the wheel, 0 to 36. */
    public static int pocketOf(int number) {
        for (int i = 0; i < WHEEL.length; i++) {
            if (WHEEL[i] == number) {
                return i;
            }
        }
        throw new IllegalArgumentException("no pocket " + number);
    }
}
