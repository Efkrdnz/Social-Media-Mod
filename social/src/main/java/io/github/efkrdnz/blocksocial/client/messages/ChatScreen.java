package io.github.efkrdnz.blocksocial.client.messages;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.efkrdnz.blocksocial.client.net.SocialClient;
import io.github.efkrdnz.blocksocial.client.profile.ProfileScreen;
import io.github.efkrdnz.blocksocial.client.net.SocialException;
import io.github.efkrdnz.blocksocial.client.ui.InputBar;
import io.github.efkrdnz.blocksocial.client.ui.SocialScreen;
import io.github.efkrdnz.blocksocial.client.ui.SocialTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** One conversation: bubbles, newest at the bottom, updated live as messages arrive. */
public class ChatScreen extends SocialScreen {
    private static final int MINE = 0xFF2F7A49;
    private static final int THEIRS = 0xFF33333F;

    private final String peer;
    private final List<JsonObject> messages = new ArrayList<>();
    private boolean online;
    private InputBar input;
    private String draft = "";
    private boolean sending;
    private final BiConsumer<String, JsonObject> listener = (type, json) -> {
        if (type.equals("message")) {
            JsonObject message = json.getAsJsonObject("message");
            if (message.get("from").getAsString().equals(peer())) {
                messages.add(message);
                online = true;
                scrollToBottom();
                markRead();
            }
        }
    };

    public ChatScreen(Screen parent, String peer, String name) {
        super(Text.literal(name), parent, MessagesScreen.ACCENT);
        this.peer = peer;
        load();
    }

    public String peer() {
        return peer;
    }

    static void drawStatusDot(DrawContext ctx, int x, int y, boolean online) {
        ctx.fill(x, y, x + 3, y + 3, online ? 0xFF50D070 : 0xFF606070);
    }

    private void load() {
        if (!SocialClient.available()) {
            return;
        }
        status = Text.translatable("social.blocksocial.loading");
        JsonObject args = new JsonObject();
        args.addProperty("peer", peer);
        SocialClient.request("thread", args).whenComplete((json, error) -> {
            if (error != null) {
                status = SocialException.describe(error);
                return;
            }
            SocialClient.updateUnread(json);
            online = json.get("online").getAsBoolean();
            messages.clear();
            for (JsonElement message : json.getAsJsonArray("messages")) {
                messages.add(message.getAsJsonObject());
            }
            status = messages.isEmpty() ? Text.translatable("messages.blocksocial.say_hi") : null;
            scrollToBottom();
        });
    }

    private void markRead() {
        JsonObject args = new JsonObject();
        args.addProperty("peer", peer);
        SocialClient.request("read", args).thenAccept(SocialClient::updateUnread);
    }

    @Override
    protected void init() {
        super.init();
        SocialClient.addListener(listener);
        input = new InputBar(textRenderer, frame.screenLeft(), frame.screenRight(), frame.screenBottom(), 256,
                Text.translatable("messages.blocksocial.type"));
        input.field.setText(draft);
        input.field.setChangedListener(text -> draft = text);
        addDrawableChild(input.field);
        setInitialFocus(input.field);
    }

    @Override
    public void removed() {
        SocialClient.removeListener(listener);
    }

    @Override
    protected int scrollBottom() {
        return frame.screenBottom() - InputBar.HEIGHT;
    }

    @Override
    protected int renderScrolled(DrawContext ctx, int left, int top, int width, int mouseX, int mouseY) {
        int maxBubble = width * 3 / 4;
        int y = top + 3;
        long previousTime = 0;
        for (JsonObject message : messages) {
            long time = message.get("time").getAsLong();
            if (time - previousTime > 10 * 60_000) {
                // A time stamp when the conversation picks up after a pause.
                Text stamp = Text.literal(SocialTime.ago(time).getString() + " · " + SocialTime.clock(time));
                if (visible(y, 9)) {
                    ctx.drawText(textRenderer, stamp, left + (width - textRenderer.getWidth(stamp)) / 2, y, MUTED, false);
                }
                y += 11;
            }
            previousTime = time;
            boolean mine = !message.get("from").getAsString().equals(peer);
            List<OrderedText> lines = textRenderer.wrapLines(Text.literal(message.get("text").getAsString()), maxBubble - 8);
            int textWidth = 0;
            for (OrderedText line : lines) {
                textWidth = Math.max(textWidth, textRenderer.getWidth(line));
            }
            int bubbleWidth = textWidth + 8;
            int bubbleHeight = lines.size() * 9 + 5;
            int x = mine ? left + width - 4 - bubbleWidth : left + 4;
            if (visible(y, bubbleHeight)) {
                int color = mine ? MINE : THEIRS;
                ctx.fill(x + 1, y, x + bubbleWidth - 1, y + bubbleHeight, color);
                ctx.fill(x, y + 1, x + bubbleWidth, y + bubbleHeight - 1, color);
                int ty = y + 3;
                for (OrderedText line : lines) {
                    ctx.drawText(textRenderer, line, x + 4, ty, TEXT, false);
                    ty += 9;
                }
            }
            y += bubbleHeight + 3;
        }
        return y - top;
    }

    @Override
    protected void renderFixed(DrawContext ctx, int mouseX, int mouseY) {
        // Online dot after the name in the title bar.
        drawStatusDot(ctx, frame.screenLeft() + 6 + textRenderer.getWidth(title), frame.contentTop() + 6, online);
        // The name in the title bar opens the profile.
        hit(frame.screenLeft(), frame.contentTop(), textRenderer.getWidth(title) + 12, TITLE_BAR,
                () -> client.setScreen(new ProfileScreen(this, peer, title.getString())));
        if (!SocialClient.available()) {
            return;
        }
        input.draw(ctx, textRenderer, frame.screenLeft(), frame.screenRight(), frame.screenBottom(), MessagesScreen.ACCENT, mouseX, mouseY);
        hit(input.send.x(), input.send.y(), input.send.width(), input.send.height(), this::send);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if ((keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) && input.field.isFocused()) {
            send();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void send() {
        String text = draft.trim();
        if (sending || text.isEmpty()) {
            return;
        }
        sending = true;
        JsonObject args = new JsonObject();
        args.addProperty("to", peer);
        args.addProperty("text", text);
        SocialClient.request("send", args).whenComplete((json, error) -> {
            sending = false;
            if (error != null) {
                status = SocialException.describe(error);
                return;
            }
            messages.add(json.getAsJsonObject("message"));
            status = null;
            input.field.setText("");
            scrollToBottom();
        });
    }
}
