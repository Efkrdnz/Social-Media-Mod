package io.github.efkrdnz.blocksocial.client.messages;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.efkrdnz.blocksocial.client.api.MessageContacts;
import io.github.efkrdnz.blocksocial.client.net.SocialClient;
import io.github.efkrdnz.blocksocial.client.net.SocialException;
import io.github.efkrdnz.blocksocial.client.ui.SocialScreen;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/**
 * Everyone who has played on this world, online players first, to start a conversation, then
 * the contacts other mods add (MaidLink's maids).
 */
public class PlayerPickerScreen extends SocialScreen {
    private static final int ROW = 14;
    private final List<JsonObject> players = new ArrayList<>();
    private boolean loaded;

    public PlayerPickerScreen(Screen parent) {
        super(Text.translatable("messages.blocksocial.new"), parent, MessagesScreen.ACCENT);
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
                loaded = true;
                status = null;
            });
        }
    }

    @Override
    protected void init() {
        super.init();
        for (MessageContacts.Source source : MessageContacts.sources()) {
            source.refresh(() -> {
            });
        }
    }

    @Override
    protected int renderScrolled(DrawContext ctx, int left, int top, int width, int mouseX, int mouseY) {
        int y = top + 2;
        if (!players.isEmpty()) {
            y += header(ctx, Text.translatable("messages.blocksocial.players"), left, y);
        }
        for (JsonObject player : players) {
            String id = player.get("id").getAsString();
            String name = player.get("name").getAsString();
            boolean online = player.get("online").getAsBoolean();
            drawPerson(ctx, name, online, left, y, width, mouseX, mouseY);
            // Back to the conversation list afterwards, not to this picker.
            hit(left, y, width, ROW, () -> client.setScreen(new ChatScreen(parent, id, name)));
            y += ROW;
        }
        boolean anyone = !players.isEmpty();
        for (MessageContacts.Source source : MessageContacts.sources()) {
            List<MessageContacts.Contact> people = source.people();
            if (people.isEmpty()) {
                continue;
            }
            anyone = true;
            y += 4;
            Text group = people.getFirst().tag();
            if (group != null) {
                y += header(ctx, group, left, y);
            }
            for (MessageContacts.Contact contact : people) {
                drawPerson(ctx, contact.name(), contact.online(), left, y, width, mouseX, mouseY);
                hit(left, y, width, ROW, () -> client.setScreen(source.open(parent, contact)));
                y += ROW;
            }
        }
        if (!anyone && loaded && status == null) {
            drawCentered(ctx, Text.translatable("messages.blocksocial.no_players"), y + 10);
            y += 40;
        }
        return y - top;
    }

    private int header(DrawContext ctx, Text text, int left, int y) {
        if (visible(y, 10)) {
            ctx.drawText(textRenderer, text, left + 4, y + 1, MUTED, false);
        }
        return 11;
    }

    private void drawPerson(DrawContext ctx, String name, boolean online, int left, int y, int width, int mouseX,
                            int mouseY) {
        if (!visible(y, ROW)) {
            return;
        }
        if (mouseX >= left && mouseX < left + width && mouseY >= y && mouseY < y + ROW && mouseY >= scrollTop()) {
            ctx.fill(left, y, left + width, y + ROW, 0x18FFFFFF);
        }
        ChatScreen.drawStatusDot(ctx, left + 4, y + 4, online);
        ctx.drawText(textRenderer, name, left + 10, y + 3, online ? TEXT : MUTED, false);
    }
}
