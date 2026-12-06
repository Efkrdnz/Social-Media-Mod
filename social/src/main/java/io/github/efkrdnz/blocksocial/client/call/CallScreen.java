package io.github.efkrdnz.blocksocial.client.call;

import io.github.efkrdnz.blockphone.client.screen.PhoneScreen;
import io.github.efkrdnz.blockphone.client.screen.PhoneSounds;
import io.github.efkrdnz.blocksocial.client.messages.ChatScreen;
import io.github.efkrdnz.blocksocial.client.ui.PlayerFaces;
import io.github.efkrdnz.blocksocial.client.voice.CallAudio;
import io.github.efkrdnz.blocksocial.client.voice.VoiceText;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;

/**
 * The call on the phone: who, how long, and round buttons to answer, decline, mute and hang
 * up. Leaving it (Esc or the home button) keeps the call going.
 */
public class CallScreen extends PhoneScreen {
    private static final int GREEN = 0xFF2FA35A;
    private static final int RED = 0xFFD03A3A;
    private static final int GREY = 0xFF4A4A58;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int MUTED = 0xFFB0B0C0;
    private static final int RADIUS = 11;

    private record Button(int cx, int cy, Runnable action) {
    }

    private final java.util.List<Button> buttons = new java.util.ArrayList<>();

    public CallScreen(Screen parent) {
        super(Text.translatable("call.blocksocial.title"), parent);
    }

    @Override
    protected void renderScreenBackground(DrawContext ctx) {
        ctx.fillGradient(frame.screenLeft(), frame.screenTop(), frame.screenRight(), frame.screenBottom(), 0xFF1A2A24, 0xFF0E0E14);
    }

    @Override
    protected void renderContent(DrawContext ctx, int mouseX, int mouseY, float delta) {
        buttons.clear();
        Calls.State state = Calls.state();
        if (state == Calls.State.IDLE) {
            close(); // The call is over.
            return;
        }
        int left = frame.screenLeft();
        int width = frame.screenWidth();
        int cx = left + width / 2;
        int top = frame.contentTop();
        CallAudio audio = Calls.audio();

        // The face, with rings that pulse while they talk.
        int face = 32;
        int fy = top + 26;
        float talking = audio != null ? audio.peerLevel() : 0;
        if (state == Calls.State.INCOMING || state == Calls.State.RINGING) {
            talking = (float) (0.5 + 0.5 * Math.sin(Util.getMeasuringTimeMs() / 180.0));
        }
        int ring = Math.round(talking * 6);
        if (ring > 0) {
            ctx.fill(cx - face / 2 - ring - 1, fy - ring - 1, cx + face / 2 + ring + 1, fy + face + ring + 1, 0x302FA35A);
            ctx.fill(cx - face / 2 - 2, fy - 2, cx + face / 2 + 2, fy + face + 2, 0x802FA35A);
        }
        PlayerFaces.draw(ctx, Calls.peer(), cx - face / 2, fy, face);

        int y = fy + face + 8;
        centered(ctx, Text.literal(Calls.name()), y, TEXT);
        y += 12;
        Text status = switch (state) {
            case CALLING -> Text.translatable("call.blocksocial.calling");
            case RINGING -> Text.translatable("call.blocksocial.ringing");
            case INCOMING -> Text.translatable("call.blocksocial.incoming");
            case ACTIVE -> Text.literal(VoiceText.time((int) Calls.duration()));
            case ENDED, IDLE -> Calls.endedReason();
        };
        y += centered(ctx, status, y, state == Calls.State.ENDED ? 0xFFE08080 : MUTED);
        if (audio != null) {
            y += 6;
            if (audio.noMicrophone()) {
                y += centered(ctx, Text.translatable("call.blocksocial.no_mic"), y, 0xFFE0B050);
            } else if (audio.muted()) {
                y += centered(ctx, Text.translatable("call.blocksocial.muted"), y, 0xFFE0B050);
            }
            if (audio.noSpeaker()) {
                centered(ctx, Text.translatable("call.blocksocial.no_speaker"), y, 0xFFE0B050);
            }
        }

        // The buttons.
        int by = frame.screenBottom() - 34;
        int third = width / 4;
        switch (state) {
            case INCOMING -> {
                button(ctx, cx - third, by, RED, true, Text.translatable("call.blocksocial.decline"), Calls::hangUp, mouseX, mouseY);
                button(ctx, cx + third, by, GREEN, false, Text.translatable("call.blocksocial.answer"), Calls::answer, mouseX, mouseY);
            }
            case CALLING, RINGING, ACTIVE -> {
                boolean muted = audio != null && audio.muted();
                if (state == Calls.State.ACTIVE) {
                    button(ctx, cx - third, by, muted ? 0xFFE8E8F0 : GREY, false,
                            Text.translatable(muted ? "call.blocksocial.unmute" : "call.blocksocial.mute"), Calls::toggleMute, mouseX, mouseY);
                    drawMic(ctx, cx - third, by - 4, muted ? 0xFF202028 : TEXT, muted);
                    button(ctx, cx + third, by, RED, true, Text.translatable("call.blocksocial.end"), Calls::hangUp, mouseX, mouseY);
                } else {
                    button(ctx, cx, by, RED, true, Text.translatable("call.blocksocial.end"), Calls::hangUp, mouseX, mouseY);
                }
            }
            default -> {
            }
        }
    }

    private int centered(DrawContext ctx, Text text, int y, int color) {
        int h = 0;
        for (OrderedText line : textRenderer.wrapLines(text, frame.screenWidth() - 12)) {
            ctx.drawText(textRenderer, line, frame.screenLeft() + (frame.screenWidth() - textRenderer.getWidth(line)) / 2, y + h, color, false);
            h += 10;
        }
        return h;
    }

    /** A round button; {@code handset} draws a phone on it (the mute button draws its own icon). */
    private void button(DrawContext ctx, int cx, int cy, int color, boolean hangUp, Text label, Runnable action, int mouseX, int mouseY) {
        boolean hover = (mouseX - cx) * (mouseX - cx) + (mouseY - cy) * (mouseY - cy) <= RADIUS * RADIUS;
        circle(ctx, cx, cy, RADIUS, hover ? brighter(color) : color);
        if (color == GREEN || color == RED) {
            drawHandset(ctx, cx - 4, cy - 4, TEXT);
        }
        int w = textRenderer.getWidth(label);
        ctx.drawText(textRenderer, label, cx - w / 2, cy + RADIUS + 3, MUTED, false);
        buttons.add(new Button(cx, cy, action));
    }

    private static int brighter(int color) {
        int r = Math.min(255, ((color >> 16) & 0xFF) + 30);
        int g = Math.min(255, ((color >> 8) & 0xFF) + 30);
        int b = Math.min(255, (color & 0xFF) + 30);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    private static void circle(DrawContext ctx, int cx, int cy, int r, int color) {
        for (int dy = -r; dy < r; dy++) {
            double y = dy + 0.5;
            int half = (int) Math.round(Math.sqrt(r * r - y * y));
            ctx.fill(cx - half, cy + dy, cx + half, cy + dy + 1, color);
        }
    }

    private static final String[] HANDSET = {
            "oo.......",
            "ooo......",
            "ooo......",
            ".oo......",
            "..oo.....",
            "...oo.oo.",
            "....ooooo",
            ".....oooo",
            ".......o.",
    };

    /** A little telephone handset, 9 by 9. */
    public static void drawHandset(DrawContext ctx, int x, int y, int color) {
        for (int row = 0; row < HANDSET.length; row++) {
            for (int col = 0; col < HANDSET[row].length(); col++) {
                if (HANDSET[row].charAt(col) == 'o') {
                    ctx.fill(x + col, y + row, x + col + 1, y + row + 1, color);
                }
            }
        }
    }

    /** A microphone, struck through when muted. */
    private static void drawMic(DrawContext ctx, int cx, int top, int color, boolean muted) {
        ChatScreen.drawMic(ctx, cx, top, color);
        if (muted) {
            for (int i = 0; i < 9; i++) {
                ctx.fill(cx - 4 + i, top - 1 + i, cx - 3 + i, top + i, RED);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (Button b : buttons) {
                if ((mouseX - b.cx()) * (mouseX - b.cx()) + (mouseY - b.cy()) * (mouseY - b.cy()) <= RADIUS * RADIUS) {
                    PhoneSounds.click();
                    b.action().run();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (Calls.key().matchesKey(keyCode, scanCode)) {
            if (Calls.state() == Calls.State.INCOMING) {
                Calls.answer();
            } else {
                Calls.hangUp();
            }
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_M && Calls.state() == Calls.State.ACTIVE) {
            Calls.toggleMute();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
