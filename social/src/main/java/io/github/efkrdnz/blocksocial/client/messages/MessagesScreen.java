package io.github.efkrdnz.blocksocial.client.messages;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.efkrdnz.blockphone.client.screen.PhoneBadge;
import io.github.efkrdnz.blocksocial.client.net.SocialClient;
import io.github.efkrdnz.blocksocial.client.net.SocialException;
import io.github.efkrdnz.blocksocial.client.ui.SocialIcons;
import io.github.efkrdnz.blocksocial.client.ui.SocialScreen;
import io.github.efkrdnz.blocksocial.client.ui.SocialTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Direct messages with players of this world: one row per conversation, newest first. */
public class MessagesScreen extends SocialScreen {
    public static final int ACCENT = 0xFF3E9A5C;
    private static final int ROW = 24;

    private final List<JsonObject> conversations = new ArrayList<>();
    private final BiConsumer<String, JsonObject> listener = (type, json) -> {
        if (type.equals("message")) {
            load();
        }
    };

    public MessagesScreen(Screen parent) {
        super(Text.translatable("app.blocksocial.messages"), parent, ACCENT);
        addTitleButton(SocialIcons.PLUS, () -> client.setScreen(new PlayerPickerScreen(this)));
    }

    @Override
    protected void init() {
        super.init();
        SocialClient.addListener(listener);
        load();
    }

    @Override
    public void removed() {
        SocialClient.removeListener(listener);
    }

    private void load() {
        if (!SocialClient.available()) {
            return;
        }
        if (conversations.isEmpty()) {
            status = Text.translatable("social.blocksocial.loading");
        }
        SocialClient.request("conversations", new JsonObject()).whenComplete((json, error) -> {
            if (error != null) {
                status = SocialException.describe(error);
                return;
            }
            SocialClient.updateUnread(json);
            conversations.clear();
            for (JsonElement entry : json.getAsJsonArray("conversations")) {
                conversations.add(entry.getAsJsonObject());
            }
            status = conversations.isEmpty() ? Text.translatable("messages.blocksocial.empty") : null;
        });
    }

    @Override
    protected int renderScrolled(DrawContext ctx, int left, int top, int width, int mouseX, int mouseY) {
        int y = top;
        for (JsonObject conversation : conversations) {
            if (visible(y, ROW)) {
                drawRow(ctx, conversation, left, y, width, mouseX, mouseY);
            }
            String peer = conversation.get("peer").getAsString();
            String name = conversation.get("name").getAsString();
            hit(left, y, width, ROW, () -> client.setScreen(new ChatScreen(this, peer, name)));
            y += ROW;
        }
        return y - top;
    }

    private void drawRow(DrawContext ctx, JsonObject conversation, int left, int y, int width, int mouseX, int mouseY) {
        boolean hover = mouseX >= left && mouseX < left + width && mouseY >= y && mouseY < y + ROW
                && mouseY >= scrollTop() && mouseY < scrollBottom();
        if (hover) {
            ctx.fill(left, y, left + width, y + ROW, 0x18FFFFFF);
        }
        int unread = conversation.get("unread").getAsInt();
        boolean online = conversation.get("online").getAsBoolean();
        JsonObject last = conversation.getAsJsonObject("last");
        int x = left + 4;
        ChatScreen.drawStatusDot(ctx, x, y + 5, online);
        Text name = Text.literal(conversation.get("name").getAsString()).formatted(unread > 0 ? Formatting.BOLD : Formatting.RESET);
        ctx.drawText(textRenderer, name, x + 6, y + 3, TEXT, false);
        Text age = SocialTime.ago(last.get("time").getAsLong());
        ctx.drawText(textRenderer, age, left + width - 4 - textRenderer.getWidth(age), y + 3, MUTED, false);

        boolean mine = last.get("from").getAsString().equals(SocialClient.selfId());
        String preview = (mine ? "» " : "") + io.github.efkrdnz.blocksocial.client.voice.VoiceText.preview(last);
        int previewWidth = width - 8 - (unread > 0 ? 14 : 0);
        String fitted = textRenderer.trimToWidth(preview, previewWidth);
        if (fitted.length() < preview.length()) {
            fitted = textRenderer.trimToWidth(preview, previewWidth - textRenderer.getWidth("...")) + "...";
        }
        ctx.drawText(textRenderer, fitted, x, y + 13, unread > 0 ? 0xFFE0E0E8 : MUTED, false);
        PhoneBadge.draw(ctx, textRenderer, unread, left + width - 3, y + 12);
        ctx.fill(left + 4, y + ROW - 1, left + width - 4, y + ROW, 0x18FFFFFF);
    }
}
