package io.github.efkrdnz.blocksocial.client.messages;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.efkrdnz.blocksocial.client.net.SocialClient;
import io.github.efkrdnz.blocksocial.client.net.SocialException;
import io.github.efkrdnz.blocksocial.client.ui.SocialScreen;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Everyone who has played on this world, online players first, to start a conversation. */
public class PlayerPickerScreen extends SocialScreen {
    private static final int ROW = 14;
    private final List<JsonObject> players = new ArrayList<>();
    /** Text to start the new message with, such as a shared link; empty for none. */
    private final String draft;

    public PlayerPickerScreen(Screen parent) {
        this(parent, "");
    }

    /** Picking who to send {@code draft} to, as when sharing a BlockWeb page. */
    public PlayerPickerScreen(Screen parent, String draft) {
        super(Text.translatable(draft.isEmpty() ? "messages.blocksocial.new" : "messages.blocksocial.send_to"), parent, MessagesScreen.ACCENT);
        this.draft = draft;
        if (SocialClient.available()) {
            status = Text.translatable("social.blocksocial.loading");
            SocialClient.request("players", new JsonObject()).whenComplete((json, error) -> {
                if (error != null) {
                    status = SocialException.describe(error);
                    return;
                }
                for (JsonElement player : json.getAsJsonArray("players")) {
                    players.add(player.getAsJsonObject());
                }
                players.sort(Comparator.<JsonObject, Boolean>comparing(p -> !p.get("online").getAsBoolean())
                        .thenComparing(p -> p.get("name").getAsString(), String.CASE_INSENSITIVE_ORDER));
                status = players.isEmpty() ? Text.translatable("messages.blocksocial.no_players") : null;
            });
        }
    }

    @Override
    protected int renderScrolled(DrawContext ctx, int left, int top, int width, int mouseX, int mouseY) {
        int y = top + 2;
        for (JsonObject player : players) {
            String id = player.get("id").getAsString();
            String name = player.get("name").getAsString();
            boolean online = player.get("online").getAsBoolean();
            if (visible(y, ROW)) {
                if (mouseX >= left && mouseX < left + width && mouseY >= y && mouseY < y + ROW && mouseY >= scrollTop()) {
                    ctx.fill(left, y, left + width, y + ROW, 0x18FFFFFF);
                }
                ChatScreen.drawStatusDot(ctx, left + 4, y + 4, online);
                ctx.drawText(textRenderer, name, left + 10, y + 3, online ? TEXT : MUTED, false);
            }
            // Back to the conversation list afterwards, not to this picker.
            hit(left, y, width, ROW, () -> client.setScreen(new ChatScreen(parent, id, name, draft)));
            y += ROW;
        }
        return y - top;
    }
}
