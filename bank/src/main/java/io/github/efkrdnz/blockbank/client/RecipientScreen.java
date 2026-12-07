package io.github.efkrdnz.blockbank.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.efkrdnz.blockphone.client.screen.ScrollingAppScreen;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

/** Who to send money to: everyone who has played on this world, online players first. */
public class RecipientScreen extends ScrollingAppScreen {
    private static final int ROW = 14;
    private final BankScreen bank;
    private final List<JsonObject> players = new ArrayList<>();
    private Text status;

    public RecipientScreen(BankScreen bank) {
        super(Text.translatable("bank.blockbank.send_to"), bank, BankScreen.ACCENT);
        this.bank = bank;
        status = Text.translatable("bank.blockbank.loading");
        BankClient.request("players", new JsonObject()).whenComplete((json, error) -> {
            if (error != null) {
                status = BankException.describe(error);
                return;
            }
            for (JsonElement player : json.getAsJsonArray("players")) {
                players.add(player.getAsJsonObject());
            }
            players.sort(Comparator.<JsonObject, Boolean>comparing(p -> !p.get("online").getAsBoolean())
                    .thenComparing(p -> p.get("name").getAsString(), String.CASE_INSENSITIVE_ORDER));
            status = players.isEmpty() ? Text.translatable("bank.blockbank.no_players") : null;
        });
    }

    @Override
    protected int renderScrolled(DrawContext ctx, int left, int top, int width, int mouseX, int mouseY) {
        int y = top + 2;
        for (JsonObject player : players) {
            String id = player.get("id").getAsString();
            String name = player.get("name").getAsString();
            boolean online = player.get("online").getAsBoolean();
            if (visible(y, ROW)) {
                if (hovered(left, y, width, ROW, mouseX, mouseY)) {
                    ctx.fill(left, y, left + width, y + ROW, 0x18FFFFFF);
                }
                ctx.fill(left + 4, y + 5, left + 7, y + 8, online ? 0xFF50D070 : 0xFF606070);
                ctx.drawText(textRenderer, name, left + 10, y + 3, online ? TEXT : MUTED, false);
            }
            // Back to the bank afterwards, not to this list.
            hit(left, y, width, ROW, () -> client.setScreen(new TransferScreen(bank, id, name)));
            y += ROW;
        }
        if (status != null) {
            y += drawCentered(ctx, status, y + 10) + 14;
        }
        return y - top;
    }
}
