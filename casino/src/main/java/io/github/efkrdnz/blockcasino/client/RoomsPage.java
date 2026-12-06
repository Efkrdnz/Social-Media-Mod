package io.github.efkrdnz.blockcasino.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

/**
 * Tables with friends: start one (open to everyone on the server, or only to friends you
 * invite), or sit down at one you can see. Invitations are marked in gold.
 */
public class RoomsPage extends CasinoPage {
    private static final int LIST_X = 168;
    private static final int LIST_W = CasinoScreen.CANVAS_W - LIST_X - 12;
    private static final int LIST_Y = 40;
    private static final int ROW_H = 22;
    private static final int ROWS = 7;
    private static final int REFRESH_TICKS = 60;

    /** Whether new tables are open to everyone; kept between visits. */
    private static boolean open = true;

    private final List<JsonObject> rooms = new ArrayList<>();
    private JsonObject mine;
    private boolean loaded;
    private boolean busy;
    private int ticks;
    private int scroll;

    public RoomsPage(CasinoScreen screen) {
        super(screen);
        refresh();
    }

    @Override
    public Text title() {
        return Text.translatable("casino.blockcasino.rooms");
    }

    /** Opens the page for the room the player is at. */
    static void openTable(CasinoScreen screen, JsonObject state) {
        CasinoClient.setRoom(state);
        screen.show(state.get("game").getAsString().equals("blackjack")
                ? new MultiBlackjackPage(screen)
                : RoulettePage.room(screen));
    }

    private void refresh() {
        CasinoClient.request("rooms", new JsonObject()).whenComplete((json, error) -> client.execute(() -> {
            if (error != null) {
                screen.flash(CasinoException.describe(error));
                return;
            }
            loaded = true;
            rooms.clear();
            for (var entry : json.getAsJsonArray("rooms")) {
                rooms.add(entry.getAsJsonObject());
            }
            // Invitations first, then open tables.
            rooms.sort((a, b) -> Boolean.compare(b.get("invited").getAsBoolean(), a.get("invited").getAsBoolean()));
            mine = json.has("room") ? json.getAsJsonObject("room") : null;
            CasinoClient.setRoom(mine);
        }));
    }

    @Override
    public void tick() {
        if (++ticks % REFRESH_TICKS == 0 && !busy) {
            refresh();
        }
    }

    private void create(String game) {
        JsonObject args = new JsonObject();
        args.addProperty("game", game);
        args.addProperty("open", open);
        send("room_create", args);
    }

    private void join(int id) {
        JsonObject args = new JsonObject();
        args.addProperty("id", id);
        send("room_join", args);
    }

    private void send(String action, JsonObject args) {
        if (busy) {
            return;
        }
        busy = true;
        screen.play(SoundEvents.UI_BUTTON_CLICK.value(), 1);
        CasinoClient.request(action, args).whenComplete((json, error) -> client.execute(() -> {
            busy = false;
            if (error != null) {
                screen.flash(CasinoException.describe(error));
                refresh();
                return;
            }
            openTable(screen, json);
        }));
    }

    // ---- drawing ----

    @Override
    public void renderBackground(DrawContext ctx, int x, int y, int width, int height) {
        Parlor.wall(ctx, x, y, width, height);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        Parlor.neon(ctx, font, Text.translatable("casino.blockcasino.rooms.title"), CasinoScreen.CANVAS_W / 2, 8, 1.5f);
        drawNew(ctx, mouseX, mouseY);
        drawList(ctx, mouseX, mouseY);
    }

    private void drawNew(DrawContext ctx, int mouseX, int mouseY) {
        int x = 12;
        int y = LIST_Y;
        int w = LIST_X - 24;
        Shapes.rounded(ctx, x - 1, y - 1, x + w + 1, y + 150, 0xFF5A3A1A);
        Shapes.rounded(ctx, x, y, x + w, y + 149, 0xE0140A0C);
        ctx.drawText(font, Text.translatable("casino.blockcasino.rooms.new"), x + 8, y + 8, CasinoScreen.GOLD, true);
        boolean idle = !busy && CasinoClient.available();
        button(ctx, x + 8, y + 24, w - 16, Text.translatable("casino.blockcasino.rooms.new_blackjack"), 0xFF1F8A4C, idle,
                mouseX, mouseY, () -> create("blackjack"));
        button(ctx, x + 8, y + 44, w - 16, Text.translatable("casino.blockcasino.rooms.new_roulette"), 0xFF8A3A2A, idle,
                mouseX, mouseY, () -> create("roulette"));
        ctx.drawText(font, Text.translatable("casino.blockcasino.rooms.who"), x + 8, y + 72, 0xFFC8BCA8, false);
        toggle(ctx, x + 8, y + 84, w - 16, true, Text.translatable("casino.blockcasino.rooms.open"), mouseX, mouseY);
        toggle(ctx, x + 8, y + 100, w - 16, false, Text.translatable("casino.blockcasino.rooms.private"), mouseX, mouseY);
        Text hint = Text.translatable(open ? "casino.blockcasino.rooms.open_hint" : "casino.blockcasino.rooms.private_hint");
        int line = y + 120;
        for (var part : font.wrapLines(hint, w - 16)) {
            ctx.drawText(font, part, x + 8, line, 0xFF9A8E7C, false);
            line += 10;
        }
    }

    /** A round option: filled when chosen. */
    private void toggle(DrawContext ctx, int x, int y, int w, boolean value, Text label, int mouseX, int mouseY) {
        boolean chosen = open == value;
        boolean over = hovered(x, y, w, 12, mouseX, mouseY);
        Shapes.disc(ctx, x + 5, y + 5, 5, over ? CasinoScreen.GOLD : 0xFF8A7A62);
        Shapes.disc(ctx, x + 5, y + 5, 4, 0xFF140A0C);
        if (chosen) {
            Shapes.disc(ctx, x + 5, y + 5, 2.5f, CasinoScreen.GOLD);
        }
        ctx.drawText(font, label, x + 14, y + 1, chosen ? 0xFFFFFFFF : 0xFFB8A890, false);
        screen.hit(x, y, w, 12, () -> {
            open = value;
            screen.play(SoundEvents.UI_BUTTON_CLICK.value(), 1.4f, 0.5f);
        });
    }

    private void drawList(DrawContext ctx, int mouseX, int mouseY) {
        int x = LIST_X;
        int y = LIST_Y;
        if (mine != null) {
            // The table the player already sits at.
            Shapes.rounded(ctx, x - 1, y - 1, x + LIST_W + 1, y + ROW_H + 1, CasinoScreen.GOLD);
            Shapes.rounded(ctx, x, y, x + LIST_W, y + ROW_H, 0xF0281408);
            Text line = Text.translatable("casino.blockcasino.rooms.yours", tableName(mine.get("host").getAsString(), mine.get("game").getAsString()));
            ctx.drawText(font, line, x + 8, y + 7, 0xFFFFFFFF, true);
            button(ctx, x + LIST_W - 66, y + 4, 60, Text.translatable("casino.blockcasino.rooms.back"), 0xFF1F8A4C, !busy,
                    mouseX, mouseY, () -> openTable(screen, mine));
            y += ROW_H + 6;
        }
        ctx.drawText(font, Text.translatable("casino.blockcasino.rooms.tables"), x, y, 0xFFC8BCA8, false);
        y += 12;
        List<JsonObject> shown = new ArrayList<>();
        for (JsonObject room : rooms) {
            if (!room.get("member").getAsBoolean()) {
                shown.add(room);
            }
        }
        if (shown.isEmpty()) {
            Text empty = Text.translatable(loaded ? "casino.blockcasino.rooms.none" : "casino.blockcasino.loading");
            int line = y + 16;
            for (var part : font.wrapLines(empty, LIST_W - 20)) {
                ctx.drawText(font, part, x + 10, line, 0xFF9A8E7C, false);
                line += 10;
            }
            return;
        }
        int rows = Math.min(ROWS - (mine != null ? 1 : 0), shown.size());
        scroll = Math.max(0, Math.min(scroll, shown.size() - rows));
        for (int i = 0; i < rows; i++) {
            row(ctx, shown.get(i + scroll), x, y, mouseX, mouseY);
            y += ROW_H + 2;
        }
        if (shown.size() > rows) {
            String more = (scroll + 1) + "-" + (scroll + rows) + " / " + shown.size();
            ctx.drawText(font, more, x + LIST_W - font.getWidth(more), LIST_Y - 12, 0xFF9A8E7C, false);
        }
    }

    private void row(DrawContext ctx, JsonObject room, int x, int y, int mouseX, int mouseY) {
        boolean invited = room.get("invited").getAsBoolean();
        String game = room.get("game").getAsString();
        Shapes.rounded(ctx, x - 1, y - 1, x + LIST_W + 1, y + ROW_H + 1, invited ? CasinoScreen.GOLD : 0xFF5A3A1A);
        Shapes.rounded(ctx, x, y, x + LIST_W, y + ROW_H, 0xE0140A0C);
        // A chip in the game's colour.
        CardArt.chip(ctx, font, x + 11, y + ROW_H / 2f, 7, game.equals("blackjack") ? 25 : 100, false);
        ctx.drawText(font, tableName(room.get("host").getAsString(), game), x + 22, y + 3, 0xFFFFFFFF, true);
        int players = room.get("players").getAsInt();
        int max = room.get("max").getAsInt();
        Text info = invited
                ? Text.translatable("casino.blockcasino.rooms.invited", players, max)
                : Text.translatable(room.get("open").getAsBoolean() ? "casino.blockcasino.rooms.seats" : "casino.blockcasino.rooms.seats_private", players, max);
        ctx.drawText(font, info, x + 22, y + 12, invited ? CasinoScreen.GOLD : 0xFF9A8E7C, false);
        boolean full = players >= max;
        int id = room.get("id").getAsInt();
        button(ctx, x + LIST_W - 50, y + 4, 44, Text.translatable(full ? "casino.blockcasino.rooms.full" : "casino.blockcasino.rooms.join"),
                0xFF1F8A4C, !busy && !full, mouseX, mouseY, () -> join(id));
    }

    static Text tableName(String host, String game) {
        return Text.translatable("casino.blockcasino.rooms.table_of", host, Text.translatable("casino.blockcasino." + game));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        scroll -= (int) Math.signum(amount);
        return true;
    }
}
