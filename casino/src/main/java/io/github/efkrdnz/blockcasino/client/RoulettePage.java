package io.github.efkrdnz.blockcasino.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import io.github.efkrdnz.blockbank.client.Money;
import io.github.efkrdnz.blockcasino.game.Roulette;
import io.github.efkrdnz.blockcasino.game.Roulette.Kind;
import io.github.efkrdnz.blockphone.client.screen.PixelButton;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;

/**
 * European roulette. Put chips on the table (left-click adds the chip you picked, right-click
 * takes it off), then spin. The server picks the number; the wheel and ball play it out and the
 * winnings show when the ball drops.
 *
 * <p>At a table with friends ({@link #room}) everyone's chips are on the same board, each in
 * their own colour. Chips go to the server as they are placed, and the wheel spins when the
 * table's clock runs out or the host spins it.
 */
public class RoulettePage extends CasinoPage {
    private static final float WHEEL_X = 94;
    private static final float WHEEL_Y = 112;
    private static final float WHEEL_R = 86;
    private static final int BOARD_X = 190;
    private static final int BOARD_Y = 36;
    private static final int CELL_W = 16;
    private static final int CELL_H = 20;
    private static final int NUMBERS_X = BOARD_X + CELL_W;
    private static final int DOZEN_Y = BOARD_Y + 3 * CELL_H;
    private static final int OUTSIDE_Y = DOZEN_Y + 16;
    private static final int CHIPS_Y = OUTSIDE_Y + 36;
    private static final int BUTTONS_Y = CHIPS_Y + 18;
    private static final int FELT = 0xFF1C6A3B;
    private static final int LINE = 0xD0EDE6D2;
    private static final long SPIN_MS = 5_200;
    private static final float IDLE_SPEED = 0.012f;
    private static final int HISTORY = 12;

    /** Numbers that came up, newest first; kept while the game runs. */
    private static final List<Integer> history = new ArrayList<>();
    /** The last bets spun, for Rebet. */
    private static Map<String, Spot> lastBets = new LinkedHashMap<>();
    private static long chip = 5;
    /** Each player's colour at a table with friends. */
    static final int[] COLOURS = {0xFFF0C75E, 0xFF5EC8F0, 0xFFF07EB8, 0xFF9AE05E, 0xFFF0A04E, 0xFFB08AF0, 0xFFF4F1EA, 0xFFE05E5E};

    /** A place on the table and what is on it. */
    private record Spot(Kind kind, int n, long amount) {
        String key() {
            return kind + ":" + n;
        }

        Spot plus(long more) {
            return new Spot(kind, n, amount + more);
        }
    }

    /** Someone else's chips at a table with friends. */
    private record Theirs(Kind kind, int n, long amount, int colour, int order) {
    }

    /** A clickable area of the board and the bet it takes. */
    private record Cell(int x, int y, int w, int h, Kind kind, int n) {
    }

    private final Map<String, Spot> bets = new LinkedHashMap<>();
    private final List<Cell> cells = new ArrayList<>();
    private boolean busy;
    // The spin being played out.
    private long spinAt = -1;
    private int result = -1;
    private long returned;
    private long spent;
    private long staked = -1;
    private boolean landed = true;
    private float wheelFrom;
    private int lastTickPocket = -1;
    /** When the spin ended, the number stays marked on the board. */
    private int marker = -1;

    // At a table with friends.
    private final boolean inRoom;
    private JsonObject room;
    private int version = -1;
    private int shownRound = -1;
    private boolean first = true;
    private int colour;
    private final List<Theirs> theirs = new ArrayList<>();
    private final List<Integer> roomHistory = new ArrayList<>();

    public RoulettePage(CasinoScreen screen) {
        this(screen, false);
    }

    private RoulettePage(CasinoScreen screen, boolean inRoom) {
        super(screen);
        this.inRoom = inRoom;
        buildCells();
        if (inRoom) {
            sync();
        }
    }

    /** The wheel at the table with friends the player sits at. */
    static RoulettePage room(CasinoScreen screen) {
        return new RoulettePage(screen, true);
    }

    private List<Integer> history() {
        return inRoom ? roomHistory : history;
    }

    // ---- following the table ----

    private void sync() {
        if (CasinoClient.roomVersion() == version) {
            return;
        }
        version = CasinoClient.roomVersion();
        JsonObject next = CasinoClient.room();
        if (next == null || !next.get("game").getAsString().equals("roulette")) {
            screen.show(new RoomsPage(screen));
            return;
        }
        applyRoom(next);
    }

    private void applyRoom(JsonObject next) {
        room = next;
        boolean instant = first;
        first = false;
        String phase = next.get("phase").getAsString();
        bets.clear();
        theirs.clear();
        JsonObject me = null;
        int order = 0;
        for (var element : next.getAsJsonArray("players")) {
            JsonObject player = element.getAsJsonObject();
            boolean you = player.get("you").getAsBoolean();
            if (you) {
                me = player;
                colour = player.get("colour").getAsInt();
            }
            for (var b : player.getAsJsonArray("bets")) {
                JsonObject bet = b.getAsJsonObject();
                Kind kind = Kind.valueOf(bet.get("kind").getAsString());
                int n = bet.get("n").getAsInt();
                long amount = bet.get("amount").getAsLong();
                if (you) {
                    Spot spot = new Spot(kind, n, amount);
                    bets.put(spot.key(), spot);
                } else {
                    theirs.add(new Theirs(kind, n, amount, player.get("colour").getAsInt(), order));
                }
            }
            if (!you) {
                order++;
            }
        }
        if (phase.equals("betting") || instant) {
            roomHistory.clear();
            next.getAsJsonArray("history").forEach(e -> roomHistory.add(e.getAsInt()));
        }
        int round = next.get("round").getAsInt();
        if (phase.equals("spinning") && round != shownRound) {
            shownRound = round;
            result = next.get("number").getAsInt();
            returned = me != null && me.has("returned") ? me.get("returned").getAsLong() : 0;
            spent = me == null ? 0 : me.get("total").getAsLong();
            if (!bets.isEmpty()) {
                lastBets = new LinkedHashMap<>(bets);
            }
            if (instant) {
                landed = true;
                marker = result;
                spinAt = Util.getMeasuringTimeMs() - SPIN_MS;
            } else {
                staked = next.get("balance").getAsLong() - returned;
                wheelFrom = wheelAngle(Util.getMeasuringTimeMs());
                spinAt = Util.getMeasuringTimeMs();
                landed = false;
                marker = -1;
                screen.play(SoundEvents.BLOCK_WOODEN_BUTTON_CLICK_ON, 0.6f, 1);
            }
        }
    }

    private boolean roomBetting() {
        return room != null && room.get("phase").getAsString().equals("betting");
    }

    private void act(String action, JsonObject args) {
        if (busy) {
            return;
        }
        busy = true;
        args.addProperty("action", action);
        CasinoClient.request("room_act", args).whenComplete((json, error) -> client.execute(() -> {
            busy = false;
            if (error != null) {
                screen.flash(CasinoException.describe(error));
                return;
            }
            CasinoClient.setRoom(json);
        }));
    }

    private static JsonObject spotJson(Kind kind, int n, long amount) {
        JsonObject bet = new JsonObject();
        bet.addProperty("kind", kind.name());
        bet.addProperty("n", n);
        if (amount > 0) {
            bet.addProperty("amount", amount);
        }
        return bet;
    }

    @Override
    public boolean back() {
        if (!inRoom) {
            return false;
        }
        // Getting up gives back chips not yet spun.
        screen.play(SoundEvents.UI_BUTTON_CLICK.value(), 1);
        CasinoClient.request("room_leave", new JsonObject());
        CasinoClient.setRoom(null);
        screen.show(new RoomsPage(screen));
        return true;
    }

    @Override
    public Text title() {
        return Text.translatable("casino.blockcasino.roulette");
    }

    private void buildCells() {
        cells.add(new Cell(BOARD_X, BOARD_Y, CELL_W, 3 * CELL_H, Kind.STRAIGHT, 0));
        for (int c = 0; c < 12; c++) {
            for (int r = 0; r < 3; r++) {
                int number = 3 * c + (3 - r);
                cells.add(new Cell(NUMBERS_X + c * CELL_W, BOARD_Y + r * CELL_H, CELL_W, CELL_H, Kind.STRAIGHT, number));
            }
        }
        for (int r = 0; r < 3; r++) {
            cells.add(new Cell(NUMBERS_X + 12 * CELL_W, BOARD_Y + r * CELL_H, CELL_W + 4, CELL_H, Kind.COLUMN, 3 - r));
        }
        for (int d = 0; d < 3; d++) {
            cells.add(new Cell(NUMBERS_X + d * 4 * CELL_W, DOZEN_Y, 4 * CELL_W, 16, Kind.DOZEN, d + 1));
        }
        Kind[] outside = {Kind.LOW, Kind.EVEN, Kind.RED, Kind.BLACK, Kind.ODD, Kind.HIGH};
        for (int i = 0; i < outside.length; i++) {
            cells.add(new Cell(NUMBERS_X + i * 2 * CELL_W, OUTSIDE_Y, 2 * CELL_W, 16, outside[i], 0));
        }
    }

    private long total() {
        long sum = 0;
        for (Spot spot : bets.values()) {
            sum += spot.amount;
        }
        return sum;
    }

    private boolean spinning() {
        return spinAt >= 0 && !landed;
    }

    @Override
    public long heldBalance() {
        return spinning() ? staked : -1;
    }

    // ---- betting ----

    private void place(Cell cell) {
        if (spinning() || busy) {
            return;
        }
        if (inRoom) {
            if (!roomBetting()) {
                return;
            }
            if (total() + chip > screen.maxRouletteTotal) {
                screen.flash(Text.translatable("casino.blockcasino.error.bet_too_high"));
                return;
            }
            act("bet", spotJson(cell.kind, cell.n, chip));
            marker = -1;
            screen.play(SoundEvents.BLOCK_STONE_BUTTON_CLICK_ON, 1.5f + (float) Math.random() * 0.2f, 0.6f);
            return;
        }
        if (marker >= 0 && landed) {
            // A new bet after a spin starts a new round.
            marker = -1;
        }
        long sum = total() + chip;
        if (sum > screen.maxRouletteTotal) {
            screen.flash(Text.translatable("casino.blockcasino.error.bet_too_high"));
            return;
        }
        if (sum > screen.balance()) {
            screen.flash(Text.translatable("casino.blockcasino.error.insufficient"));
            return;
        }
        Spot spot = new Spot(cell.kind, cell.n, 0);
        bets.merge(spot.key(), spot.plus(chip), (a, b) -> a.plus(chip));
        screen.play(SoundEvents.BLOCK_STONE_BUTTON_CLICK_ON, 1.5f + (float) Math.random() * 0.2f, 0.6f);
    }

    private void takeOff(Cell cell) {
        if (spinning() || busy) {
            return;
        }
        String key = cell.kind + ":" + cell.n;
        Spot spot = bets.get(key);
        if (spot == null) {
            return;
        }
        if (inRoom) {
            if (roomBetting()) {
                act("unbet", spotJson(cell.kind, cell.n, 0));
                screen.play(SoundEvents.BLOCK_STONE_BUTTON_CLICK_OFF, 1.3f, 0.6f);
            }
            return;
        }
        if (spot.amount <= chip) {
            bets.remove(key);
        } else {
            bets.put(key, new Spot(spot.kind, spot.n, spot.amount - chip));
        }
        screen.play(SoundEvents.BLOCK_STONE_BUTTON_CLICK_OFF, 1.3f, 0.6f);
    }

    private void rebet() {
        long sum = 0;
        for (Spot spot : lastBets.values()) {
            sum += spot.amount;
        }
        if (sum > screen.balance()) {
            screen.flash(Text.translatable("casino.blockcasino.error.insufficient"));
            return;
        }
        if (inRoom) {
            JsonArray list = new JsonArray();
            for (Spot spot : lastBets.values()) {
                list.add(spotJson(spot.kind, spot.n, spot.amount));
            }
            JsonObject args = new JsonObject();
            args.add("bets", list);
            act("bets", args);
            marker = -1;
            screen.play(SoundEvents.BLOCK_STONE_BUTTON_CLICK_ON, 1.5f, 0.6f);
            return;
        }
        bets.clear();
        bets.putAll(lastBets);
        marker = -1;
        screen.play(SoundEvents.BLOCK_STONE_BUTTON_CLICK_ON, 1.5f, 0.6f);
    }

    private void spin() {
        if (inRoom) {
            act("spin", new JsonObject());
            return;
        }
        if (busy || spinning() || bets.isEmpty()) {
            return;
        }
        JsonArray list = new JsonArray();
        for (Spot spot : bets.values()) {
            JsonObject bet = new JsonObject();
            bet.addProperty("kind", spot.kind.name());
            bet.addProperty("n", spot.n);
            bet.addProperty("amount", spot.amount);
            list.add(bet);
        }
        JsonObject args = new JsonObject();
        args.add("bets", list);
        busy = true;
        CasinoClient.request("roulette_spin", args).whenComplete((json, error) -> client.execute(() -> {
            busy = false;
            if (error != null) {
                screen.flash(CasinoException.describe(error));
                return;
            }
            lastBets = new LinkedHashMap<>(bets);
            staked = json.get("staked").getAsLong();
            result = json.get("number").getAsInt();
            returned = json.get("returned").getAsLong();
            spent = json.get("bet").getAsLong();
            wheelFrom = wheelAngle(Util.getMeasuringTimeMs());
            spinAt = Util.getMeasuringTimeMs();
            landed = false;
            marker = -1;
            screen.play(SoundEvents.BLOCK_WOODEN_BUTTON_CLICK_ON, 0.6f, 1);
        }));
    }

    private void finishSpin() {
        landed = true;
        marker = result;
        history().add(0, result);
        while (history().size() > HISTORY) {
            history().remove(history().size() - 1);
        }
        if (!inRoom) {
            bets.clear();
        }
        if (returned > 0) {
            screen.play(SoundEvents.ENTITY_PLAYER_LEVELUP, 1.2f, 0.6f);
        } else {
            screen.play(SoundEvents.BLOCK_NOTE_BLOCK_BASS.value(), 0.6f, 0.7f);
        }
    }

    // ---- the wheel's motion ----

    /** The wheel turns slowly all the time, and fast for a while after a spin. */
    private float wheelAngle(long now) {
        if (spinAt < 0) {
            return (now % 1_000_000L) * IDLE_SPEED;
        }
        float t = (now - spinAt) / (float) SPIN_MS;
        float extra = 420 * ease(Math.min(1, t), 2);
        return wheelFrom + extra + (now - spinAt) * IDLE_SPEED;
    }

    private float ballAngle(long now, float wheel) {
        float pocket = wheel + Roulette.pocketOf(result) * RouletteWheel.STEP;
        if (landed) {
            return pocket;
        }
        float t = Math.min(1, (now - spinAt) / (float) SPIN_MS);
        // Several turns the other way, slowing down until it sits in its pocket.
        return pocket - 360 * 6 * (1 - ease(t, 3));
    }

    private float ballRadius(long now) {
        if (landed) {
            return 0.68f;
        }
        float t = Math.min(1, (now - spinAt) / (float) SPIN_MS);
        if (t < 0.62f) {
            return 0.87f;
        }
        float drop = (t - 0.62f) / 0.25f;
        if (drop < 1) {
            // Bounces over the frets on the way in.
            return MathHelper.lerp(ease(drop, 2), 0.87f, 0.68f) + 0.04f * Math.abs(MathHelper.sin(drop * 9)) * (1 - drop);
        }
        return 0.68f;
    }

    private static float ease(float t, int power) {
        return 1 - (float) Math.pow(1 - MathHelper.clamp(t, 0, 1), power);
    }

    // ---- drawing ----

    @Override
    public void renderBackground(DrawContext ctx, int x, int y, int width, int height) {
        ctx.fillGradient(x, y, x + width, y + height, 0xFF17532F, 0xFF0D3A20);
        for (int j = 0; j < height; j += 4) {
            ctx.fill(x, y + j, x + width, y + j + 1, 0x08000000);
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (inRoom) {
            sync();
            if (screen.page() != this) {
                return;
            }
        }
        long now = Util.getMeasuringTimeMs();
        if (spinAt >= 0 && !landed && now - spinAt >= SPIN_MS) {
            finishSpin();
        }
        float wheel = wheelAngle(now);
        boolean ball = result >= 0;
        float ballAngle = ball ? ballAngle(now, wheel) : 0;
        if (spinning()) {
            tickSound(ballAngle - wheel, now);
        }
        RouletteWheel.draw(ctx, font, WHEEL_X, WHEEL_Y, WHEEL_R, wheel, ballAngle, ball ? ballRadius(now) : -1,
                landed ? marker : -1);
        drawHistory(ctx);
        drawBoard(ctx, mouseX, mouseY);
        drawControls(ctx, mouseX, mouseY);
        drawStatus(ctx);
        if (inRoom) {
            drawTable(ctx, mouseX, mouseY);
        }
    }

    /** Who plays at this table, in their colours, and the way to invite more. */
    private void drawTable(DrawContext ctx, int mouseX, int mouseY) {
        var players = room.getAsJsonArray("players");
        if (players.size() < 8) {
            button(ctx, 4, 4, 46, Text.translatable("casino.blockcasino.invite"), 0xFF3A5A8A, true, mouseX, mouseY,
                    () -> screen.show(new InvitePage(screen, this)));
        }
        var m = ctx.getMatrices();
        m.push();
        m.translate(6, CasinoScreen.CANVAS_H - 9, 0);
        m.scale(0.75f, 0.75f, 1);
        int x = 0;
        Text name = RoomsPage.tableName(room.get("host").getAsString(), "roulette");
        ctx.drawText(font, name, x, 0, 0xFFCFE6D6, true);
        x += font.getWidth(name) + 10;
        for (var element : players) {
            JsonObject player = element.getAsJsonObject();
            int c = COLOURS[player.get("colour").getAsInt() % COLOURS.length];
            Shapes.disc(ctx, x + 3, 3.5f, 3.5f, c);
            String line = player.get("name").getAsString();
            long total = player.get("total").getAsLong();
            if (total > 0) {
                line += " " + Money.number(total);
            }
            ctx.drawText(font, line, x + 9, 0, player.get("you").getAsBoolean() ? 0xFFFFFFFF : 0xFFB8CCBE, true);
            x += font.getWidth(line) + 18;
        }
        m.pop();
    }

    /** A click each time the ball crosses into another pocket once it has dropped. */
    private void tickSound(float relative, long now) {
        float t = (now - spinAt) / (float) SPIN_MS;
        if (t < 0.62f) {
            return;
        }
        int pocket = Math.floorMod((int) Math.floor(relative / RouletteWheel.STEP + 0.5f), Roulette.POCKETS);
        if (pocket != lastTickPocket) {
            lastTickPocket = pocket;
            screen.play(SoundEvents.BLOCK_NOTE_BLOCK_HAT.value(), 1.8f, 0.25f);
        }
    }

    private void drawHistory(DrawContext ctx) {
        ctx.drawText(font, Text.translatable("casino.blockcasino.roulette.last"), BOARD_X, 10, 0xFFCFE6D6, false);
        int x = BOARD_X + font.getWidth(Text.translatable("casino.blockcasino.roulette.last")) + 6;
        List<Integer> history = history();
        for (int i = 0; i < history.size() && x + 15 <= CasinoScreen.CANVAS_W - 4; i++) {
            int number = history.get(i);
            Shapes.rounded(ctx, x, 6, x + 15, 21, i == 0 ? CasinoScreen.GOLD : 0xFF0B0B10);
            ctx.fill(x + 1, 7, x + 14, 20, RouletteWheel.color(number));
            String text = Integer.toString(number);
            ctx.drawText(font, text, x + 8 - font.getWidth(text) / 2, 10, 0xFFFFFFFF, false);
            x += 17;
        }
    }

    private void drawBoard(DrawContext ctx, int mouseX, int mouseY) {
        int right = NUMBERS_X + 12 * CELL_W + CELL_W + 4;
        Shapes.rounded(ctx, BOARD_X - 3, BOARD_Y - 3, right + 3, OUTSIDE_Y + 19, 0xFF0F3E22);
        Cell over = null;
        for (Cell cell : cells) {
            if (hovered(cell.x, cell.y, cell.w, cell.h, mouseX, mouseY)) {
                over = cell;
            }
        }
        for (Cell cell : cells) {
            int fill = switch (cell.kind) {
                case STRAIGHT -> RouletteWheel.color(cell.n);
                default -> FELT;
            };
            ctx.fill(cell.x, cell.y, cell.x + cell.w, cell.y + cell.h, LINE);
            ctx.fill(cell.x + 1, cell.y + 1, cell.x + cell.w - (cell.x + cell.w >= right ? 1 : 0), cell.y + cell.h - 1, fill);
            if (over != null && cell.kind == Kind.STRAIGHT && Roulette.covers(over.kind, over.n, cell.n)
                    && !spinning()) {
                ctx.fill(cell.x + 1, cell.y + 1, cell.x + cell.w, cell.y + cell.h - 1, 0x50FFFFFF);
            }
            if (cell.kind == Kind.STRAIGHT && cell.n == marker && landed) {
                ctx.fill(cell.x + 1, cell.y + 1, cell.x + cell.w, cell.y + cell.h - 1, 0x70FFF0B0);
            }
            label(ctx, cell);
            if (!spinning() && !busy) {
                screen.hit(cell.x, cell.y, cell.w, cell.h, () -> place(cell));
            }
        }
        if (over != null && !spinning()) {
            int x2 = over.x + over.w;
            ctx.fill(over.x, over.y, x2, over.y + 1, CasinoScreen.GOLD);
            ctx.fill(over.x, over.y + over.h - 1, x2, over.y + over.h, CasinoScreen.GOLD);
            ctx.fill(over.x, over.y, over.x + 1, over.y + over.h, CasinoScreen.GOLD);
            ctx.fill(x2 - 1, over.y, x2, over.y + over.h, CasinoScreen.GOLD);
        }
        // The chips: other players' a little to the side, each ringed in their colour.
        for (Theirs other : theirs) {
            for (Cell cell : cells) {
                if (cell.kind == other.kind && cell.n == other.n) {
                    float ox = cell.x + cell.w / 2f + 3 + (other.order % 3) * 2;
                    float oy = cell.y + cell.h / 2f - 3 - (other.order % 3);
                    Shapes.disc(ctx, ox, oy, 5.5f, COLOURS[other.colour % COLOURS.length]);
                    CardArt.chip(ctx, font, ox, oy, 4.5f, other.amount, false);
                }
            }
        }
        for (Spot spot : bets.values()) {
            for (Cell cell : cells) {
                if (cell.kind == spot.kind && cell.n == spot.n) {
                    if (inRoom) {
                        Shapes.disc(ctx, cell.x + cell.w / 2f, cell.y + cell.h / 2f, 7.5f, COLOURS[colour % COLOURS.length]);
                    }
                    CardArt.chip(ctx, font, cell.x + cell.w / 2f, cell.y + cell.h / 2f, 6.5f, spot.amount, false);
                    String text = CardArt.shortValue(spot.amount);
                    var m = ctx.getMatrices();
                    m.push();
                    m.translate(cell.x + cell.w / 2f, cell.y + cell.h / 2f, 0);
                    m.scale(0.5f, 0.5f, 1);
                    ctx.drawText(font, text, -font.getWidth(text) / 2, -3, 0xFFFFFFFF, true);
                    m.pop();
                }
            }
        }
        // The marker on the number that came up.
        if (landed && marker >= 0) {
            for (Cell cell : cells) {
                if (cell.kind == Kind.STRAIGHT && cell.n == marker) {
                    float mx = cell.x + cell.w / 2f;
                    float my = cell.y + cell.h / 2f;
                    Shapes.disc(ctx, mx, my + 1, 5, 0x66000000);
                    Shapes.disc(ctx, mx, my, 5, 0xFFF4F1EA);
                    Shapes.disc(ctx, mx, my, 3, 0xFFD8D2C4);
                }
            }
        }
    }

    private void label(DrawContext ctx, Cell cell) {
        String text = switch (cell.kind) {
            case STRAIGHT -> Integer.toString(cell.n);
            case COLUMN -> "2:1";
            case DOZEN -> Text.translatable("casino.blockcasino.roulette.dozen." + cell.n).getString();
            case LOW -> "1-18";
            case HIGH -> "19-36";
            case EVEN -> Text.translatable("casino.blockcasino.roulette.even").getString();
            case ODD -> Text.translatable("casino.blockcasino.roulette.odd").getString();
            case RED, BLACK -> "";
        };
        float cx = cell.x + cell.w / 2f;
        float cy = cell.y + cell.h / 2f;
        if (cell.kind == Kind.RED || cell.kind == Kind.BLACK) {
            // A diamond in the colour.
            int color = cell.kind == Kind.RED ? RouletteWheel.RED : RouletteWheel.BLACK;
            Shapes.quad(ctx, cx, cy - 6, cx - 9, cy, cx, cy + 6, cx + 9, cy, LINE);
            Shapes.quad(ctx, cx, cy - 5, cx - 7.5f, cy, cx, cy + 5, cx + 7.5f, cy, color);
            return;
        }
        float scale = cell.kind == Kind.STRAIGHT || font.getWidth(text) > cell.w - 2 ? 0.75f : 1;
        var m = ctx.getMatrices();
        m.push();
        m.translate(cx, cy, 0);
        if (cell.kind == Kind.STRAIGHT && cell.n == 0) {
            scale = 1;
        }
        m.scale(scale, scale, 1);
        ctx.drawText(font, text, -font.getWidth(text) / 2, -4, 0xFFFFFFFF, false);
        m.pop();
    }

    private void drawControls(DrawContext ctx, int mouseX, int mouseY) {
        for (int i = 0; i < CardArt.CHIPS.length; i++) {
            long value = CardArt.CHIPS[i];
            int x = NUMBERS_X + 10 + i * 24;
            boolean selected = value == chip;
            if (selected) {
                Shapes.disc(ctx, x, CHIPS_Y - 2, 11.5f, CasinoScreen.GOLD);
            }
            CardArt.chip(ctx, font, x, CHIPS_Y - (selected ? 2 : 0), 9.5f, value, true);
            screen.hit(x - 10, CHIPS_Y - 12, 20, 22, () -> {
                chip = value;
                screen.play(SoundEvents.BLOCK_STONE_BUTTON_CLICK_ON, 1.8f, 0.5f);
            });
        }
        Text bet = Text.translatable("casino.blockcasino.bet", Money.number(total()));
        ctx.drawText(font, bet, NUMBERS_X + 10 + 5 * 24 + 4, CHIPS_Y - 4, 0xFFFFFFFF, true);

        boolean idle = !spinning() && !busy && (!inRoom || roomBetting());
        int x = NUMBERS_X;
        button(ctx, x, 56, Text.translatable("casino.blockcasino.clear"), 0xFF5A4A42, idle && !bets.isEmpty(), mouseX, mouseY, () -> {
            if (inRoom) {
                act("clear", new JsonObject());
            } else {
                bets.clear();
            }
            screen.play(SoundEvents.UI_BUTTON_CLICK.value(), 1);
        });
        button(ctx, x + 62, 56, Text.translatable("casino.blockcasino.rebet"), 0xFF3A5A8A,
                idle && bets.isEmpty() && !lastBets.isEmpty(), mouseX, mouseY, this::rebet);
        if (!inRoom) {
            button(ctx, x + 124, 84, Text.translatable("casino.blockcasino.spin"), 0xFFB0892A, idle && !bets.isEmpty(), mouseX, mouseY, this::spin);
        } else if (room.get("you_host").getAsBoolean()) {
            // The host can spin before the clock runs out, once there are chips down.
            boolean any = !bets.isEmpty() || !theirs.isEmpty();
            button(ctx, x + 124, 84, Text.translatable("casino.blockcasino.room.spin_now"), 0xFFB0892A, idle && any, mouseX, mouseY, this::spin);
        }
    }

    private void drawStatus(DrawContext ctx) {
        int y = BUTTONS_Y + 22;
        Text line;
        int color = 0xFFCFE6D6;
        long seconds = inRoom ? (CasinoClient.roomTimeLeft() + 999) / 1000 : 0;
        if (spinning() || (busy && !inRoom)) {
            line = Text.translatable("casino.blockcasino.roulette.spinning");
        } else if (inRoom && roomBetting() && seconds > 0) {
            line = Text.translatable("casino.blockcasino.room.spins_in", seconds);
            color = seconds <= 5 ? 0xFFF08A7E : 0xFFCFE6D6;
        } else if (marker >= 0) {
            String colour = marker == 0 ? "green" : Roulette.red(marker) ? "red" : "black";
            Text number = Text.translatable("casino.blockcasino.roulette.number." + colour, marker);
            if (returned > 0) {
                long net = returned - spent;
                String signed = (net >= 0 ? "+" : "-") + Money.number(Math.abs(net));
                line = Text.translatable("casino.blockcasino.roulette.won", number, Money.number(returned), signed);
                color = net >= 0 ? CasinoScreen.GOLD : 0xFFCFE6D6;
            } else {
                line = Text.translatable("casino.blockcasino.roulette.lost", number);
            }
        } else {
            line = Text.translatable(inRoom ? "casino.blockcasino.room.roulette_hint" : "casino.blockcasino.roulette.hint");
        }
        ctx.drawText(font, line, NUMBERS_X, y, color, true);
    }

    private void button(DrawContext ctx, int x, int w, Text label, int color, boolean enabled, int mouseX, int mouseY, Runnable action) {
        PixelButton button = new PixelButton(x, BUTTONS_Y, w, 15);
        button.draw(ctx, font, label, enabled ? color : 0xFF2E3A32, enabled ? mouseX : -1, mouseY);
        if (enabled) {
            screen.hit(x, BUTTONS_Y, w, 15, action);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 1) {
            return false;
        }
        for (Cell cell : cells) {
            if (hovered(cell.x, cell.y, cell.w, cell.h, mouseX, mouseY)) {
                takeOff(cell);
                return true;
            }
        }
        return false;
    }
}
