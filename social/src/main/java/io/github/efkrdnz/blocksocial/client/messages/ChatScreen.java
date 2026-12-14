package io.github.efkrdnz.blocksocial.client.messages;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.efkrdnz.blockphone.client.gallery.GalleryScreen;
import io.github.efkrdnz.blockphone.client.photo.PhotoDrawing;
import io.github.efkrdnz.blockphone.client.photo.PhotoTexture;
import io.github.efkrdnz.blockphone.client.screen.PhoneSounds;
import io.github.efkrdnz.blocksocial.client.blockgram.ComposeScreen;
import io.github.efkrdnz.blocksocial.client.net.SocialImages;
import io.github.efkrdnz.blocksocial.client.net.SocialClient;
import io.github.efkrdnz.blocksocial.client.net.VoiceClips;
import io.github.efkrdnz.blocksocial.client.voice.VoicePlayer;
import io.github.efkrdnz.blocksocial.client.voice.VoiceRecorder;
import io.github.efkrdnz.blocksocial.client.voice.VoiceText;
import io.github.efkrdnz.blocksocial.voice.VoiceFormat;
import java.util.concurrent.CompletableFuture;
import net.minecraft.util.Util;
import org.jetbrains.annotations.Nullable;
import io.github.efkrdnz.blocksocial.client.profile.ProfileScreen;
import io.github.efkrdnz.blocksocial.client.net.SocialException;
import io.github.efkrdnz.blocksocial.client.ui.LinkText;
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
    /** While the mic button is held: the recording, where the press began, and whether sliding away cancels it. */
    @Nullable
    private VoiceRecorder recorder;
    private double recordStartX;
    private boolean cancelling;
    /** A voice message tapped before it was downloaded: it plays once it is here. */
    @Nullable
    private String waitingToPlay;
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
        this(parent, peer, name, "");
    }

    /** A conversation with {@code draft} already typed, ready to send. */
    public ChatScreen(Screen parent, String peer, String name, String draft) {
        super(Text.literal(name), parent, MessagesScreen.ACCENT);
        this.draft = draft;
        this.peer = peer;
        load();
        if (SocialClient.callsAllowed()) {
            addTitleButton(io.github.efkrdnz.blocksocial.client.ui.SocialIcons.PHONE, () -> {
                if (io.github.efkrdnz.blocksocial.client.call.Calls.canCall()) {
                    io.github.efkrdnz.blocksocial.client.call.Calls.call(peer, name);
                }
                if (io.github.efkrdnz.blocksocial.client.call.Calls.state() != io.github.efkrdnz.blocksocial.client.call.Calls.State.IDLE) {
                    client.setScreen(new io.github.efkrdnz.blocksocial.client.call.CallScreen(this));
                }
            });
            addTitleButton(io.github.efkrdnz.blocksocial.client.ui.SocialIcons.VIDEO, () -> {
                if (io.github.efkrdnz.blocksocial.client.call.Calls.canCall()) {
                    io.github.efkrdnz.blocksocial.client.call.Calls.call(peer, name, true);
                }
                if (io.github.efkrdnz.blocksocial.client.call.Calls.state() != io.github.efkrdnz.blocksocial.client.call.Calls.State.IDLE) {
                    client.setScreen(new io.github.efkrdnz.blocksocial.client.call.CallScreen(this));
                }
            });
        }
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
                Text.translatable("messages.blocksocial.type"), true);
        input.field.setText(draft);
        input.field.setChangedListener(text -> draft = text);
        addDrawableChild(input.field);
        setInitialFocus(input.field);
    }

    @Override
    public void removed() {
        SocialClient.removeListener(listener);
        if (recorder != null) {
            recorder.cancel();
            recorder = null;
        }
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
            if (VoiceText.isVoice(message)) {
                y += drawVoice(ctx, message, mine, left, y, width, maxBubble, mouseX, mouseY) + 3;
                continue;
            }
            if (VoiceText.isPhoto(message)) {
                y += drawPhoto(ctx, message, mine, left, y, width, maxBubble) + 3;
                continue;
            }
            String body = message.get("text").getAsString();
            List<LinkText.Line> lines = LinkText.wrap(textRenderer, body, maxBubble - 8);
            int bubbleWidth = LinkText.width(textRenderer, body, lines) + 8;
            int bubbleHeight = lines.size() * 9 + 5;
            int x = mine ? left + width - 4 - bubbleWidth : left + 4;
            if (visible(y, bubbleHeight)) {
                int color = mine ? MINE : THEIRS;
                ctx.fill(x + 1, y, x + bubbleWidth - 1, y + bubbleHeight, color);
                ctx.fill(x, y + 1, x + bubbleWidth, y + bubbleHeight - 1, color);
            }
            // Drawn (and its links made tappable) even when only partly visible: each line checks itself.
            drawLinked(ctx, body, x + 4, y + 3, maxBubble - 8, TEXT);
            y += bubbleHeight + 3;
        }
        return y - top;
    }

    /** A photo, at its own shape within limits, with its caption under it. Tap to see it big. */
    private int drawPhoto(DrawContext ctx, JsonObject message, boolean mine, int left, int y, int width, int maxBubble) {
        String id = message.has("image") ? message.get("image").getAsString() : null;
        String caption = message.get("text").getAsString();
        int color = mine ? MINE : THEIRS;
        if (id == null) {
            Text gone = Text.translatable("messages.blocksocial.photo.gone");
            int bubbleWidth = Math.min(maxBubble, textRenderer.getWidth(gone) + 8);
            int x = mine ? left + width - 4 - bubbleWidth : left + 4;
            if (visible(y, 14)) {
                ctx.fill(x + 1, y, x + bubbleWidth - 1, y + 14, color);
                ctx.fill(x, y + 1, x + bubbleWidth, y + 13, color);
                ctx.drawText(textRenderer, textRenderer.trimToWidth(gone.getString(), bubbleWidth - 8), x + 4, y + 3, MUTED, false);
            }
            return 14;
        }
        int w = Math.max(1, message.get("imageW").getAsInt());
        int h = Math.max(1, message.get("imageH").getAsInt());
        int photoW = Math.min(maxBubble - 4, 110);
        int photoH = Math.max(40, Math.min(140, photoW * h / w));
        List<OrderedText> lines = caption.isEmpty() ? List.of() : textRenderer.wrapLines(Text.literal(caption), photoW - 4);
        int bubbleWidth = photoW + 4;
        int bubbleHeight = photoH + 4 + (lines.isEmpty() ? 0 : lines.size() * 9 + 2);
        int x = mine ? left + width - 4 - bubbleWidth : left + 4;
        if (visible(y, bubbleHeight)) {
            ctx.fill(x + 1, y, x + bubbleWidth - 1, y + bubbleHeight, color);
            ctx.fill(x, y + 1, x + bubbleWidth, y + bubbleHeight - 1, color);
            ctx.fill(x + 2, y + 2, x + 2 + photoW, y + 2 + photoH, 0xFF0B0B10);
            PhotoTexture photo = SocialImages.getPrivate(peer, id);
            if (photo != null) {
                PhotoDrawing.drawCovered(ctx, photo, x + 2, y + 2, photoW, photoH);
            } else {
                Text label = Text.translatable(SocialImages.isFailed(id) ? "blockgram.blocksocial.photo_failed" : "social.blocksocial.loading");
                String shown = textRenderer.trimToWidth(label.getString(), photoW - 4);
                ctx.drawText(textRenderer, shown, x + 2 + (photoW - textRenderer.getWidth(shown)) / 2, y + 2 + photoH / 2 - 4, MUTED, false);
            }
            int ty = y + photoH + 5;
            for (OrderedText line : lines) {
                ctx.drawText(textRenderer, line, x + 4, ty, TEXT, false);
                ty += 9;
            }
        }
        String sender = mine ? client.getSession().getUsername() : title.getString();
        hit(x, y, bubbleWidth, bubbleHeight, () -> client.setScreen(new MessagePhotoScreen(this, peer, id, sender, caption)));
        return bubbleHeight;
    }

    /** Opens the Gallery to pick a photo; what is typed goes with it as a caption. */
    private void pickPhoto() {
        if (sending || recorder != null) {
            return;
        }
        PhoneSounds.click();
        client.setScreen(GalleryScreen.picker(this, Text.translatable("messages.blocksocial.photo.pick"), photo -> {
            client.setScreen(this);
            sendPhoto(photo);
        }));
    }

    private void sendPhoto(java.nio.file.Path photo) {
        String caption = draft.trim();
        sending = true;
        status = Text.translatable("messages.blocksocial.photo.sending");
        CompletableFuture.supplyAsync(() -> ComposeScreen.encode(photo), Util.getIoWorkerExecutor()).thenAcceptAsync(png -> {
            JsonObject args = new JsonObject();
            args.addProperty("to", peer);
            args.addProperty("upload", SocialClient.upload(png));
            args.addProperty("text", caption);
            SocialClient.request("send_photo", args).whenComplete((json, error) -> {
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
        }, client).exceptionally(error -> {
            client.execute(() -> {
                sending = false;
                status = SocialException.describe(error);
            });
            return null;
        });
    }

    /** A voice message: play button, waveform (lit up as far as it has played) and length. */
    private int drawVoice(DrawContext ctx, JsonObject message, boolean mine, int left, int y, int width, int maxBubble,
                          int mouseX, int mouseY) {
        int ms = message.get("voiceMs").getAsInt();
        String id = message.has("voice") ? message.get("voice").getAsString() : null;
        Text gone = Text.translatable("messages.blocksocial.voice.gone", VoiceText.time(ms));
        // A sound that was let go is just a line of text, as wide as it needs.
        int bubbleWidth = Math.min(maxBubble, id == null ? textRenderer.getWidth(gone) + 8 : 124);
        int bubbleHeight = 18;
        int x = mine ? left + width - 4 - bubbleWidth : left + 4;
        if (!visible(y, bubbleHeight)) {
            return bubbleHeight;
        }
        int color = mine ? MINE : THEIRS;
        ctx.fill(x + 1, y, x + bubbleWidth - 1, y + bubbleHeight, color);
        ctx.fill(x, y + 1, x + bubbleWidth, y + bubbleHeight - 1, color);
        if (id == null) {
            ctx.drawText(textRenderer, textRenderer.trimToWidth(gone.getString(), bubbleWidth - 8), x + 4, y + 5, MUTED, false);
            return bubbleHeight;
        }
        float played = VoicePlayer.progress(id);
        boolean playing = played >= 0;
        boolean loading = id.equals(waitingToPlay);
        // Play / pause / loading, in a little round button.
        int bx = x + 3;
        int by = y + 3;
        ctx.fill(bx + 1, by, bx + 11, by + 12, 0x40FFFFFF);
        ctx.fill(bx, by + 1, bx + 12, by + 11, 0x40FFFFFF);
        if (loading) {
            int dot = (int) (Util.getMeasuringTimeMs() / 250 % 3);
            for (int i = 0; i < 3; i++) {
                ctx.fill(bx + 2 + i * 3, by + 5, bx + 4 + i * 3, by + 7, i == dot ? TEXT : 0x80FFFFFF);
            }
        } else if (playing) {
            ctx.fill(bx + 3, by + 3, bx + 5, by + 9, TEXT);
            ctx.fill(bx + 7, by + 3, bx + 9, by + 9, TEXT);
        } else {
            for (int i = 0; i < 4; i++) {
                ctx.fill(bx + 4 + i, by + 2 + i, bx + 5 + i, by + 10 - i, TEXT);
            }
        }
        // Waveform.
        String wave = message.has("wave") ? message.get("wave").getAsString() : "";
        int timeWidth = textRenderer.getWidth("0:00") + 4;
        int wx0 = x + 18;
        int wx1 = x + bubbleWidth - timeWidth - 3;
        int bars = VoiceFormat.WAVE_BARS;
        int mid = y + bubbleHeight / 2;
        for (int i = 0; i < bars; i++) {
            int level = i < wave.length() ? wave.charAt(i) - 'a' : 2;
            int h = 1 + level * 5 / 15;
            int b0 = wx0 + i * (wx1 - wx0) / bars;
            int b1 = Math.max(b0 + 1, wx0 + (i + 1) * (wx1 - wx0) / bars - 1);
            boolean lit = playing && (i + 0.5F) / bars <= played;
            ctx.fill(b0, mid - h, b1, mid + h + 1, lit ? TEXT : 0x90FFFFFF & (mine ? 0xFFB8E0C4 : 0xFFB0B0C0) | 0x90000000);
        }
        String time = VoiceText.time(playing ? Math.round(played * ms) : ms);
        ctx.drawText(textRenderer, time, x + bubbleWidth - 3 - textRenderer.getWidth(time), y + 5, playing ? TEXT : 0xFFD0D0D8, false);
        hit(x, y, bubbleWidth, bubbleHeight, () -> toggle(id));
        return bubbleHeight;
    }

    /** Plays a voice message, or stops it if it is playing. */
    private void toggle(String id) {
        if (VoicePlayer.isPlaying(id)) {
            VoicePlayer.stop();
            return;
        }
        if (id.equals(waitingToPlay)) {
            waitingToPlay = null;
            return;
        }
        VoicePlayer.stop();
        short[] pcm = VoiceClips.get(peer, id);
        if (pcm != null) {
            VoicePlayer.play(id, pcm);
            waitingToPlay = null;
        } else if (VoiceClips.isFailed(id)) {
            status = Text.translatable("messages.blocksocial.voice.load_failed");
        } else {
            waitingToPlay = id;
        }
    }

    private boolean micMode() {
        return SocialClient.voiceAllowed() && draft.isBlank() && !sending;
    }

    @Override
    protected void renderFixed(DrawContext ctx, int mouseX, int mouseY) {
        if (waitingToPlay != null) {
            short[] pcm = VoiceClips.get(peer, waitingToPlay);
            if (pcm != null) {
                VoicePlayer.play(waitingToPlay, pcm);
                waitingToPlay = null;
            } else if (VoiceClips.isFailed(waitingToPlay)) {
                waitingToPlay = null;
                status = Text.translatable("messages.blocksocial.voice.load_failed");
            }
        }
        if (VoicePlayer.takeFailure()) {
            status = Text.translatable("messages.blocksocial.voice.play_failed");
        }
        if (recorder != null && recorder.full()) {
            finishRecording(true); // The longest a voice message can be: it goes as it is.
        }
        // The recording strip takes the text box's place.
        input.field.visible = recorder == null;
        // Online dot after the name in the title bar.
        drawStatusDot(ctx, frame.screenLeft() + 6 + textRenderer.getWidth(title), frame.contentTop() + 6, online);
        // The name in the title bar opens the profile.
        hit(frame.screenLeft(), frame.contentTop(), textRenderer.getWidth(title) + 12, TITLE_BAR,
                () -> client.setScreen(new ProfileScreen(this, peer, title.getString())));
        if (!SocialClient.available()) {
            return;
        }
        input.draw(ctx, textRenderer, frame.screenLeft(), frame.screenRight(), frame.screenBottom(), MessagesScreen.ACCENT, mouseX, mouseY);
        if (recorder == null && input.attach != null) {
            hit(input.attach.x(), input.attach.y(), input.attach.width(), input.attach.height(), this::pickPhoto);
        }
        if (recorder != null) {
            drawRecording(ctx);
        } else if (micMode()) {
            // With nothing typed, the send button is the mic: hold it to record.
            input.send.draw(ctx, textRenderer, Text.empty(), MessagesScreen.ACCENT, mouseX, mouseY);
            drawMic(ctx, input.send.x() + input.send.width() / 2, input.send.y() + 2, TEXT);
        } else {
            hit(input.send.x(), input.send.y(), input.send.width(), input.send.height(), this::send);
        }
    }

    /** A little microphone, centred on {@code cx}, 8 pixels tall from {@code top}. */
    public static void drawMic(DrawContext ctx, int cx, int top, int color) {
        ctx.fill(cx - 1, top, cx + 1, top + 5, color);
        ctx.fill(cx - 2, top + 1, cx + 2, top + 4, color);
        ctx.fill(cx - 3, top + 3, cx - 2, top + 5, color);
        ctx.fill(cx + 2, top + 3, cx + 3, top + 5, color);
        ctx.fill(cx - 2, top + 5, cx + 2, top + 6, color);
        ctx.fill(cx, top + 6, cx + 1, top + 7, color);
        ctx.fill(cx - 2, top + 7, cx + 3, top + 8, color);
    }

    /** Over the input bar while recording: time, level, and how to cancel. */
    private void drawRecording(DrawContext ctx) {
        int left = frame.screenLeft();
        int right = frame.screenRight();
        int bottom = frame.screenBottom();
        int top = bottom - InputBar.HEIGHT;
        ctx.fill(left, top + 1, right, bottom, 0xFF101018);
        boolean blink = Util.getMeasuringTimeMs() / 400 % 2 == 0;
        ctx.fill(left + 5, top + 7, left + 9, top + 11, cancelling ? 0xFF606070 : blink ? 0xFFE03030 : 0xFF902020);
        String time = VoiceText.time(recorder.millis());
        ctx.drawText(textRenderer, time, left + 12, top + 5, TEXT, false);
        int x = left + 14 + textRenderer.getWidth(time);
        if (cancelling) {
            // The time is not needed any more: the warning gets the whole strip.
            ctx.fill(left + 11, top + 2, x, top + 16, 0xFF101018);
            String warn = textRenderer.trimToWidth(Text.translatable("messages.blocksocial.voice.release_cancel").getString(), input.send.x() - 3 - (left + 12));
            ctx.drawText(textRenderer, warn, left + 12, top + 5, 0xFFE05050, false);
        } else {
            // A live level meter, then the hint.
            int level = Math.round(recorder.level() * 6);
            for (int i = 0; i < 6; i++) {
                int h = 1 + i;
                ctx.fill(x + i * 3, top + 13 - h, x + i * 3 + 2, top + 13, i < level ? 0xFF50D070 : 0xFF33333F);
            }
            Text hint = Text.translatable("messages.blocksocial.voice.slide");
            int hx = x + 20;
            String shown = textRenderer.trimToWidth(hint.getString(), input.send.x() - 3 - hx);
            ctx.drawText(textRenderer, shown, hx, top + 5, MUTED, false);
        }
        // The held mic, red.
        int sx = input.send.x();
        int sy = input.send.y();
        ctx.fill(sx - 1, sy - 1, sx + input.send.width() + 1, sy + input.send.height() + 1, cancelling ? 0xFF606070 : 0xFFD03030);
        drawMic(ctx, sx + input.send.width() / 2, sy + 2, TEXT);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && recorder == null && SocialClient.available() && micMode() && input.send.contains(mouseX, mouseY)) {
            startRecording(mouseX);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (recorder != null) {
            cancelling = mouseX < recordStartX - 30;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (recorder != null && button == 0) {
            finishRecording(!cancelling && mouseX >= recordStartX - 30);
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void startRecording(double mouseX) {
        VoicePlayer.stop();
        recorder = VoiceRecorder.start();
        if (recorder == null) {
            status = Text.translatable("messages.blocksocial.voice.no_mic");
            return;
        }
        PhoneSounds.click();
        status = null;
        recordStartX = mouseX;
        cancelling = false;
    }

    /** Ends the recording: sends it, or throws it away. */
    private void finishRecording(boolean send) {
        VoiceRecorder done = recorder;
        recorder = null;
        cancelling = false;
        if (done == null) {
            return;
        }
        if (!send) {
            done.cancel();
            return;
        }
        short[] pcm = done.stop();
        if (VoiceFormat.millis(pcm.length) < VoiceFormat.MIN_MS) {
            status = Text.translatable("messages.blocksocial.voice.hold");
            return;
        }
        PhoneSounds.click();
        sending = true;
        status = Text.translatable("messages.blocksocial.voice.sending");
        CompletableFuture.supplyAsync(() -> new Encoded(VoiceFormat.encode(pcm, pcm.length), VoiceFormat.wave(pcm, pcm.length)),
                Util.getMainWorkerExecutor()).thenAcceptAsync(encoded -> {
            JsonObject args = new JsonObject();
            args.addProperty("to", peer);
            args.addProperty("upload", SocialClient.upload(encoded.file()));
            args.addProperty("wave", encoded.wave());
            SocialClient.request("send_voice", args).whenComplete((json, error) -> {
                sending = false;
                if (error != null) {
                    status = SocialException.describe(error);
                    return;
                }
                JsonObject message = json.getAsJsonObject("message");
                if (message.has("voice")) {
                    VoiceClips.remember(message.get("voice").getAsString(), pcm);
                }
                messages.add(message);
                status = null;
                scrollToBottom();
            });
        }, client);
    }

    private record Encoded(byte[] file, String wave) {
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (recorder != null && keyCode == GLFW.GLFW_KEY_ESCAPE) {
            finishRecording(false);
            return true;
        }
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
