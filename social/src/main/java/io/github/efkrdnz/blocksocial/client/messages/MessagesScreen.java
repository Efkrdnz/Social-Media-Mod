package io.github.efkrdnz.blocksocial.client.messages;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.efkrdnz.blockphone.client.screen.PhoneBadge;
import io.github.efkrdnz.blocksocial.client.api.MessageContacts;
import io.github.efkrdnz.blocksocial.client.net.SocialClient;
import io.github.efkrdnz.blocksocial.client.net.SocialException;
import io.github.efkrdnz.blocksocial.client.ui.SocialIcons;
import io.github.efkrdnz.blocksocial.client.ui.SocialScreen;
import io.github.efkrdnz.blocksocial.client.ui.SocialTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.jetbrains.annotations.Nullable;

/**
 * Direct messages: one row per conversation, newest first. Players of this world, and contacts
 * other mods add through {@link MessageContacts} (MaidLink's maids).
 */
public class MessagesScreen extends SocialScreen {
    public static final int ACCENT = 0xFF3E9A5C;
    private static final int ROW = 24;

    /** One row of the list, whoever it's with. */
    record Row(String name, @Nullable Text tag, int tagColor, String preview, boolean mine, long time, int unread,
               boolean online, Runnable open) {
    }

    private final List<JsonObject> conversations = new ArrayList<>();
    private boolean loaded;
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
        for (MessageContacts.Source source : MessageContacts.sources()) {
            source.refresh(() -> {
            });
        }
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
            loaded = true;
            status = null;
        });
    }

    private List<Row> rows() {
        List<Row> rows = new ArrayList<>();
        for (JsonObject conversation : conversations) {
            String peer = conversation.get("peer").getAsString();
            String name = conversation.get("name").getAsString();
            JsonObject last = conversation.getAsJsonObject("last");
            rows.add(new Row(name, null, 0, io.github.efkrdnz.blocksocial.client.voice.VoiceText.preview(last),
                    last.get("from").getAsString().equals(SocialClient.selfId()), last.get("time").getAsLong(),
                    conversation.get("unread").getAsInt(), conversation.get("online").getAsBoolean(),
                    () -> client.setScreen(new ChatScreen(this, peer, name))));
        }
        for (MessageContacts.Source source : MessageContacts.sources()) {
            for (MessageContacts.Contact contact : source.conversations()) {
                rows.add(new Row(contact.name(), contact.tag(), contact.tagColor(), contact.preview(), contact.previewMine(),
                        contact.time(), contact.unread(), contact.online(),
                        () -> client.setScreen(source.open(this, contact))));
            }
        }
        rows.sort(Comparator.comparingLong(Row::time).reversed());
        return rows;
    }

    @Override
    protected int renderScrolled(DrawContext ctx, int left, int top, int width, int mouseX, int mouseY) {
        int y = top;
        List<Row> rows = rows();
        for (Row row : rows) {
            if (visible(y, ROW)) {
                drawRow(ctx, row, left, y, width, mouseX, mouseY);
            }
            hit(left, y, width, ROW, row.open());
            y += ROW;
        }
        if (rows.isEmpty() && loaded && status == null) {
            drawCentered(ctx, Text.translatable("messages.blocksocial.empty"), y + 12);
            y += 40;
        }
        return y - top;
    }

    private void drawRow(DrawContext ctx, Row row, int left, int y, int width, int mouseX, int mouseY) {
        boolean hover = mouseX >= left && mouseX < left + width && mouseY >= y && mouseY < y + ROW
                && mouseY >= scrollTop() && mouseY < scrollBottom();
        if (hover) {
            ctx.fill(left, y, left + width, y + ROW, 0x18FFFFFF);
        }
        int x = left + 4;
        ChatScreen.drawStatusDot(ctx, x, y + 5, row.online());
        Text name = Text.literal(row.name()).formatted(row.unread() > 0 ? Formatting.BOLD : Formatting.RESET);
        ctx.drawText(textRenderer, name, x + 6, y + 3, TEXT, false);
        if (row.tag() != null) {
            drawTag(ctx, row.tag(), row.tagColor(), x + 6 + textRenderer.getWidth(name) + 3, y + 2);
        }
        Text age = SocialTime.ago(row.time());
        ctx.drawText(textRenderer, age, left + width - 4 - textRenderer.getWidth(age), y + 3, MUTED, false);

        String preview = (row.mine() ? "» " : "") + row.preview();
        int previewWidth = width - 8 - (row.unread() > 0 ? 14 : 0);
        String fitted = textRenderer.trimToWidth(preview, previewWidth);
        if (fitted.length() < preview.length()) {
            fitted = textRenderer.trimToWidth(preview, previewWidth - textRenderer.getWidth("...")) + "...";
        }
        ctx.drawText(textRenderer, fitted, x, y + 13, row.unread() > 0 ? 0xFFE0E0E8 : MUTED, false);
        PhoneBadge.draw(ctx, textRenderer, row.unread(), left + width - 3, y + 12);
        ctx.fill(left + 4, y + ROW - 1, left + width - 4, y + ROW, 0x18FFFFFF);
    }

    /** A small coloured label, such as "Maid", after a name. */
    static void drawTag(DrawContext ctx, Text tag, int color, int x, int y) {
        var font = net.minecraft.client.MinecraftClient.getInstance().textRenderer;
        int w = Math.round(font.getWidth(tag) * 0.75f) + 4;
        ctx.fill(x, y, x + w, y + 9, color);
        ctx.getMatrices().push();
        ctx.getMatrices().translate(x + 2, y + 2, 0);
        ctx.getMatrices().scale(0.75f, 0.75f, 1);
        ctx.drawText(font, tag, 0, 0, 0xFFFFFFFF, false);
        ctx.getMatrices().pop();
    }
}
