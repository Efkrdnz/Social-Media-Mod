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
    /** The shrink button of a video call (left, top, right, bottom); null when not shown. */
    private int[] shrink;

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
        shrink = null;
        Calls.State state = Calls.state();
        if (state == Calls.State.IDLE) {
            if (client != null && client.currentScreen == this) {
                close(); // The call is over.
            }
            return;
        }
        if (VideoCall.isVideoCall() || VideoCall.showsVideo()) {
            renderVideo(ctx, state, mouseX, mouseY);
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
                    button(ctx, cx, by, GREY, false, Text.translatable("call.blocksocial.camera"), VideoCall::toggleCamera, mouseX, mouseY);
                    drawCamera(ctx, cx, by, TEXT, false);
                    button(ctx, cx + third, by, RED, true, Text.translatable("call.blocksocial.end"), Calls::hangUp, mouseX, mouseY);
                } else {
                    button(ctx, cx, by, RED, true, Text.translatable("call.blocksocial.end"), Calls::hangUp, mouseX, mouseY);
                }
            }
            default -> {
            }
        }
    }

    /**
     * A video call, FaceTime style: their video fills the screen and yours sits small in the
     * top corner (before they answer, yours fills it). The button at the top left shrinks the
     * call to a little window, and the call goes on.
     */
    private void renderVideo(DrawContext ctx, Calls.State state, int mouseX, int mouseY) {
        int left = frame.screenLeft();
        int right = frame.screenRight();
        int top = frame.screenTop();
        int bottom = frame.screenBottom();
        int width = frame.screenWidth();
        int cx = left + width / 2;
        CallAudio audio = Calls.audio();

        boolean theirs = state == Calls.State.ACTIVE && VideoCall.drawRemote(ctx, left, top, width, bottom - top);
        boolean yoursBig = false;
        if (!theirs) {
            if (state != Calls.State.ACTIVE && VideoCall.drawSelf(ctx, left, top, width, bottom - top)) {
                yoursBig = true; // Ringing: you see yourself, as on a real phone.
            } else {
                int face = 40;
                PlayerFaces.draw(ctx, Calls.peer(), cx - face / 2, top + (bottom - top) / 2 - face, face);
                if (state == Calls.State.ACTIVE) {
                    centered(ctx, Text.translatable("call.blocksocial.their_camera_off"), top + (bottom - top) / 2 + 6, MUTED);
                }
            }
        }
        if (!yoursBig && VideoCall.cameraOn()) {
            int sw = width / 3;
            int sh = sw * 16 / 9;
            int sx = right - sw - 4;
            int sy = frame.contentTop() + 2;
            ctx.fill(sx - 1, sy - 1, sx + sw + 1, sy + sh + 1, 0xFFFFFFFF);
            if (!VideoCall.drawSelf(ctx, sx, sy, sw, sh)) {
                ctx.fill(sx, sy, sx + sw, sy + sh, 0xFF202028);
            }
        }

        // Who and how long, over the top.
        int y = frame.contentTop() + 3;
        ctx.fill(left, frame.contentTop(), right, frame.contentTop() + 24, 0x60000000);
        Text status = switch (state) {
            case CALLING -> Text.translatable("call.blocksocial.calling_video");
            case RINGING -> Text.translatable("call.blocksocial.ringing");
            case INCOMING -> Text.translatable("call.blocksocial.incoming_video");
            case ACTIVE -> Text.literal(VoiceText.time((int) Calls.duration()));
            case ENDED, IDLE -> Calls.endedReason();
        };
        int textLeft = left + 18;
        ctx.drawText(textRenderer, Calls.name(), textLeft, y, TEXT, true);
        ctx.drawText(textRenderer, status, textLeft, y + 10, state == Calls.State.ENDED ? 0xFFE08080 : 0xFFD0F0D8, true);
        if (audio != null && audio.muted()) {
            ctx.drawText(textRenderer, Text.translatable("call.blocksocial.muted_short"), textLeft, y + 20, 0xFFE0B050, true);
        }

        // Shrink: the call goes on in a little window.
        int bx = left + 3;
        int byTop = frame.contentTop() + 4;
        boolean overShrink = mouseX >= bx && mouseX < bx + 12 && mouseY >= byTop && mouseY < byTop + 12;
        ctx.fill(bx, byTop, bx + 12, byTop + 12, overShrink ? 0xC0404050 : 0x90000000);
        ctx.fill(bx + 2, byTop + 2, bx + 10, byTop + 3, TEXT);
        ctx.fill(bx + 2, byTop + 2, bx + 3, byTop + 10, TEXT);
        ctx.fill(bx + 6, byTop + 6, bx + 10, byTop + 10, TEXT);
        shrink = new int[] {bx, byTop, bx + 12, byTop + 12};

        // The buttons, on a dark strip along the bottom.
        int by = bottom - 16;
        ctx.fill(left, by - 15, right, bottom, 0x80000000);
        switch (state) {
            case INCOMING -> {
                button(ctx, cx - width / 4, by, RED, true, null, Calls::hangUp, mouseX, mouseY);
                button(ctx, cx + width / 4, by, GREEN, false, null, Calls::answer, mouseX, mouseY);
                drawCamera(ctx, cx + width / 4 + 9, by - 9, TEXT, false);
            }
            case ACTIVE -> {
                int step = width / 4;
                int x0 = cx - step * 3 / 2;
                boolean muted = audio != null && audio.muted();
                button(ctx, x0, by, muted ? 0xFFE8E8F0 : GREY, false, null, Calls::toggleMute, mouseX, mouseY);
                drawMic(ctx, x0, by - 4, muted ? 0xFF202028 : TEXT, muted);
                boolean camera = VideoCall.cameraOn();
                button(ctx, x0 + step, by, camera ? GREY : 0xFFE8E8F0, false, null, VideoCall::toggleCamera, mouseX, mouseY);
                drawCamera(ctx, x0 + step, by, camera ? TEXT : 0xFF202028, !camera);
                button(ctx, x0 + step * 2, by, GREY, false, null, VideoCall::flip, mouseX, mouseY);
                drawFlip(ctx, x0 + step * 2, by, VideoCall.selfie() ? TEXT : 0xFFFFD84A);
                button(ctx, x0 + step * 3, by, RED, true, null, Calls::hangUp, mouseX, mouseY);
            }
            case CALLING, RINGING -> button(ctx, cx, by, RED, true, null, Calls::hangUp, mouseX, mouseY);
            default -> {
            }
        }
    }

    /** A video camera, struck through when off. */
    private static void drawCamera(DrawContext ctx, int cx, int cy, int color, boolean off) {
        ctx.fill(cx - 5, cy - 3, cx + 1, cy + 3, color);
        ctx.fill(cx + 1, cy - 1, cx + 2, cy + 1, color);
        ctx.fill(cx + 2, cy - 2, cx + 3, cy + 2, color);
        ctx.fill(cx + 3, cy - 3, cx + 4, cy + 3, color);
        if (off) {
            for (int i = 0; i < 9; i++) {
                ctx.fill(cx - 5 + i, cy - 4 + i, cx - 4 + i, cy - 3 + i, RED);
            }
        }
    }

    /** Two curved arrows: the front or back camera. */
    private static void drawFlip(DrawContext ctx, int cx, int cy, int color) {
        ctx.fill(cx - 4, cy - 4, cx + 3, cy - 3, color);
        ctx.fill(cx - 5, cy - 3, cx - 4, cy + 1, color);
        ctx.fill(cx + 1, cy - 6, cx + 2, cy - 1, color);
        ctx.fill(cx + 2, cy - 5, cx + 3, cy - 2, color);
        ctx.fill(cx - 3, cy + 3, cx + 4, cy + 4, color);
        ctx.fill(cx + 4, cy - 1, cx + 5, cy + 3, color);
        ctx.fill(cx - 2, cy + 1, cx - 1, cy + 6, color);
        ctx.fill(cx - 3, cy + 2, cx - 2, cy + 5, color);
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
    private void button(DrawContext ctx, int cx, int cy, int color, boolean hangUp, @org.jetbrains.annotations.Nullable Text label, Runnable action, int mouseX, int mouseY) {
        boolean hover = (mouseX - cx) * (mouseX - cx) + (mouseY - cy) * (mouseY - cy) <= RADIUS * RADIUS;
        circle(ctx, cx, cy, RADIUS, hover ? brighter(color) : color);
        if (color == GREEN || color == RED) {
            drawHandset(ctx, cx - 4, cy - 4, TEXT);
        }
        if (label != null) {
            int w = textRenderer.getWidth(label);
            ctx.drawText(textRenderer, label, cx - w / 2, cy + RADIUS + 3, MUTED, false);
        }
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
        if (button == 0 && shrink != null && mouseX >= shrink[0] && mouseX < shrink[2] && mouseY >= shrink[1] && mouseY < shrink[3]) {
            PhoneSounds.click();
            client.setScreen(null); // The call goes on: on the phone in hand, or in a little window without it.
            return true;
        }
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
