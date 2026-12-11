package io.github.efkrdnz.maidlink.client;

import io.github.efkrdnz.blockphone.client.screen.PhoneSounds;
import io.github.efkrdnz.blocktech.client.CameraFeed;
import io.github.efkrdnz.blocktech.client.FeedChrome;
import io.github.efkrdnz.blocktech.client.FeedHost;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * A video call with a maid. The picture is the world seen from a phone held up in front of
 * her face (or, with the flip button, what she sees). You talk by typing in the chat on the
 * right; her answers show as subtitles, in the chat, and over her head. Your own face is in
 * the corner. If she's too far away for the picture, the call goes on without it.
 */
public class MaidCallScreen extends Screen implements FeedHost {
    private static final int PANEL_BG = 0xF0121218;
    private static final int RING_MS = 2_400;
    /** How long a subtitle stays up. */
    private static final int SUBTITLE_MS = 9_000;
    /** How far in front of her face the phone is held. */
    private static final double LENS_DISTANCE = 2.1;

    private final Screen parent;
    private final MaidEntry maid;
    private final MaidChats.Conversation chat;
    private final long startedAt = System.currentTimeMillis();
    private boolean connected;
    private long connectedAt;
    private int rings;
    /** Front camera: her face. Back: what she sees. */
    private boolean front = true;
    private boolean showSelf = true;
    private float smoothYaw = Float.NaN;
    private double smoothDistance = LENS_DISTANCE;
    private long lastFrame;

    private int panelX;
    private int videoW;
    private TextFieldWidget input;
    private double chatScroll;
    private int seenLines = -1;

    public MaidCallScreen(Screen parent, MaidEntry maid) {
        super(Text.translatable("maidlink.call.title", maid.name()));
        this.parent = parent;
        this.maid = maid;
        this.chat = MaidChats.get(maid.id(), maid.name());
    }

    @Override
    protected void init() {
        int panelW = MathHelper.clamp(width * 34 / 100, 150, 230);
        panelX = width - panelW;
        videoW = panelX;
        String draft = input == null ? "" : input.getText();
        input = new TextFieldWidget(textRenderer, panelX + 6, height - 20, panelW - 30, 14,
                Text.translatable("maidlink.chat.placeholder"));
        input.setMaxLength(500);
        input.setPlaceholder(Text.translatable("maidlink.chat.placeholder"));
        input.setText(draft);
        addDrawableChild(input);
        setInitialFocus(input);
        MaidChats.viewing = maid.id();
        MaidChats.markRead(chat);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // The world behind is the picture.
    }

    @Override
    public void tick() {
        long now = System.currentTimeMillis();
        if (!connected) {
            int ring = (int) ((now - startedAt) / 1_200);
            if (ring >= rings) {
                rings = ring + 1;
                if (now - startedAt < RING_MS) {
                    MaidSounds.ring();
                }
            }
            if (now - startedAt >= RING_MS) {
                connect();
            }
        }
    }

    private void connect() {
        connected = true;
        connectedAt = System.currentTimeMillis();
        MaidSounds.pickUp();
        // She picks up and says hello; the line that asks for it isn't shown.
        MaidChats.prompt(chat, "(You picked up your master's video call. Greet them in a sentence, in character.)", true);
    }

    // ---- Picture -----------------------------------------------------------------------

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        long now = System.currentTimeMillis();
        float frameSeconds = lastFrame == 0 ? 0.016f : Math.min(0.2f, (now - lastFrame) / 1000f);
        lastFrame = now;
        Entity entity = connected ? maid.onClient() : null;
        boolean picture = entity != null && aim(entity, delta, frameSeconds);
        if (!picture) {
            CameraFeed.stop();
        }
        MaidChats.markRead(chat);

        if (!connected) {
            drawRinging(ctx, now);
        } else if (!picture) {
            FeedChrome.staticNoise(ctx, 0, 0, videoW, height);
            ctx.fill(0, 0, videoW, height, 0xA0000000);
            Text name = Text.literal(maid.name());
            drawBig(ctx, name, videoW / 2, height / 2 - 30, 2f, 0xFFFFFFFF);
            ctx.drawCenteredTextWithShadow(textRenderer, Text.translatable(maid.live() ? "maidlink.call.no_video"
                    : "maidlink.call.no_video_far"), videoW / 2, height / 2 - 4, 0xFFC8C8D0);
            ctx.drawCenteredTextWithShadow(textRenderer, Text.translatable("maidlink.call.voice_only"),
                    videoW / 2, height / 2 + 8, 0xFF9090A0);
        }
        if (connected) {
            drawTopBar(ctx, now);
            if (showSelf) {
                drawSelf(ctx);
            }
            drawSubtitle(ctx, now);
        }
        drawButtons(ctx, mouseX, mouseY);
        drawPanel(ctx, mouseX, mouseY);
        super.render(ctx, mouseX, mouseY, delta);
    }

    /**
     * Points the feed at her: in front of her face looking back (front camera), or out of her
     * eyes (back). Returns false if there's nothing to show.
     */
    private boolean aim(Entity entity, float delta, float frameSeconds) {
        float headYaw = entity instanceof LivingEntity living
                ? MathHelper.lerpAngleDegrees(delta, living.prevHeadYaw, living.headYaw) : entity.getYaw(delta);
        if (Float.isNaN(smoothYaw)) {
            smoothYaw = headYaw;
        }
        // Follows her head, but gently: a hand-held phone, not a camera bolted to her face.
        float follow = 1 - (float) Math.exp(-frameSeconds * 4);
        smoothYaw += MathHelper.wrapDegrees(headYaw - smoothYaw) * follow;
        double eyeHeight = entity.getStandingEyeHeight();
        if (entity instanceof net.minecraft.entity.passive.TameableEntity tame && tame.isInSittingPose()) {
            // Sitting maids are drawn lower than their hitbox says.
            eyeHeight -= 0.45;
        }
        Vec3d eye = entity.getLerpedPos(delta).add(0, eyeHeight, 0);
        if (!front) {
            Vec3d forward = Vec3d.fromPolar(0, headYaw);
            float pitch = entity.getPitch(delta);
            CameraFeed.followAt(entity, eye.add(forward.multiply(0.25)), headYaw, pitch, 1);
            return true;
        }
        Vec3d forward = Vec3d.fromPolar(0, smoothYaw);
        // Don't put the phone inside a wall: hold it closer if something is in the way.
        double distance = LENS_DISTANCE;
        Vec3d far = eye.add(forward.multiply(LENS_DISTANCE + 0.3));
        BlockHitResult hit = entity.getWorld().raycast(new RaycastContext(eye, far, RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE, entity));
        if (hit.getType() == HitResult.Type.BLOCK) {
            distance = Math.max(0.5, hit.getPos().distanceTo(eye) - 0.35);
        }
        smoothDistance += (distance - smoothDistance) * (distance < smoothDistance ? 1 : follow);
        // Held a little above her eyes, looking down at her face and shoulders: a selfie angle.
        Vec3d lens = eye.add(forward.multiply(smoothDistance)).add(0, 0.2, 0);
        float pitch = (float) Math.toDegrees(Math.atan2(0.45, smoothDistance));
        // The picture is the left part of the window: turn the lens so she sits in its middle.
        double focal = (height / 2.0) / Math.tan(Math.toRadians(35));
        float offset = (float) Math.toDegrees(Math.atan((width / 2.0 - videoW / 2.0) / focal));
        CameraFeed.look(entity, lens, smoothYaw + 180 + offset, pitch, 1);
        return true;
    }

    private void drawRinging(DrawContext ctx, long now) {
        ctx.fill(0, 0, videoW, height, 0xFF1A1020);
        // Soft rings spreading out from her picture.
        int cx = videoW / 2;
        int cy = height / 2 - 20;
        for (int i = 0; i < 3; i++) {
            float t = ((now - startedAt) / 1200f + i / 3f) % 1f;
            int r = 22 + (int) (t * 46);
            int alpha = (int) ((1 - t) * 90);
            ring(ctx, cx, cy, r, alpha << 24 | (MaidLinkClient.ACCENT & 0xFFFFFF));
        }
        MaidListScreen.drawAvatar(ctx, maid, maid.onClient(), cx - 20, cy - 20, 40, cx, cy);
        drawBig(ctx, Text.literal(maid.name()), cx, cy + 32, 1.5f, 0xFFFFFFFF);
        String dots = ".".repeat((int) ((now / 400) % 4));
        ctx.drawCenteredTextWithShadow(textRenderer, Text.translatable("maidlink.call.calling").append(dots), cx, cy + 50, 0xFFC8B8C8);
    }

    private static void ring(DrawContext ctx, int cx, int cy, int r, int color) {
        for (int a = 0; a < 360; a += 4) {
            double rad = Math.toRadians(a);
            int x = cx + (int) Math.round(Math.cos(rad) * r);
            int y = cy + (int) Math.round(Math.sin(rad) * r);
            ctx.fill(x, y, x + 2, y + 2, color);
        }
    }

    private void drawTopBar(DrawContext ctx, long now) {
        ctx.fillGradient(0, 0, videoW, 30, 0x90000000, 0x00000000);
        ctx.drawTextWithShadow(textRenderer, maid.name(), 8, 6, 0xFFFFFFFF);
        long seconds = (now - connectedAt) / 1000;
        String time = String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
        ctx.drawTextWithShadow(textRenderer, time, 8 + textRenderer.getWidth(maid.name()) + 6, 6, 0xFFB8B8C8);
        // Signal: full when the picture is live, one bar when she's out of range.
        int bars = maid.onClient() != null ? 4 : 1;
        for (int i = 0; i < 4; i++) {
            int h = 2 + i * 2;
            ctx.fill(videoW - 26 + i * 4, 13 - h, videoW - 24 + i * 4, 13, i < bars ? 0xFFFFFFFF : 0x50FFFFFF);
        }
        if (!front) {
            ctx.drawTextWithShadow(textRenderer, Text.translatable("maidlink.call.her_view"), 8, 18, 0xFFFFD27A);
        }
    }

    /** Your face, in the corner, like a phone's front camera. */
    private void drawSelf(DrawContext ctx) {
        if (client.player == null) {
            return;
        }
        int w = 54;
        int h = 72;
        int x = videoW - w - 8;
        int y = 22;
        ctx.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF000000);
        ctx.fillGradient(x, y, x + w, y + h, 0xFF5A6A8A, 0xFF2A2A3A);
        InventoryScreen.drawEntity(ctx, x, y, x + w, y + h, 46, 0.62f, x + w / 2f, y + h / 2f - 6, client.player);
    }

    private void drawSubtitle(DrawContext ctx, long now) {
        String text;
        if (chat.waiting) {
            text = "…";
        } else if (!chat.lastReply.isEmpty() && now - chat.lastReplyAt < SUBTITLE_MS) {
            text = chat.lastReply;
        } else {
            return;
        }
        int maxW = Math.min(videoW - 40, 320);
        List<OrderedText> lines = textRenderer.wrapLines(Text.literal(text), maxW);
        if (lines.size() > 4) {
            lines = lines.subList(lines.size() - 4, lines.size());
        }
        int lineW = 0;
        for (OrderedText line : lines) {
            lineW = Math.max(lineW, textRenderer.getWidth(line));
        }
        int h = lines.size() * 10 + 6;
        int y = height - 52 - h;
        int x = (videoW - lineW) / 2;
        ctx.fill(x - 5, y, x + lineW + 5, y + h, 0xB0000000);
        for (int i = 0; i < lines.size(); i++) {
            ctx.drawText(textRenderer, lines.get(i), (videoW - textRenderer.getWidth(lines.get(i))) / 2, y + 4 + i * 10, 0xFFFFFFFF, false);
        }
    }

    // ---- Buttons -----------------------------------------------------------------------

    private int[] hangUpButton() {
        return new int[]{videoW / 2 - 15, height - 40, 30, 30};
    }

    private int[] flipButton() {
        return new int[]{videoW / 2 - 55, height - 36, 22, 22};
    }

    private int[] selfButton() {
        return new int[]{videoW / 2 + 33, height - 36, 22, 22};
    }

    private void drawButtons(DrawContext ctx, int mouseX, int mouseY) {
        int[] hang = hangUpButton();
        boolean hover = inside(hang, mouseX, mouseY);
        disc(ctx, hang, hover ? 0xFFFF4A4A : 0xFFE03030);
        // A handset lying down.
        int hx = hang[0] + 7;
        int hy = hang[1] + 13;
        ctx.fill(hx, hy, hx + 16, hy + 3, 0xFFFFFFFF);
        ctx.fill(hx, hy + 3, hx + 4, hy + 6, 0xFFFFFFFF);
        ctx.fill(hx + 12, hy + 3, hx + 16, hy + 6, 0xFFFFFFFF);
        if (!connected) {
            return;
        }
        int[] flip = flipButton();
        disc(ctx, flip, inside(flip, mouseX, mouseY) ? 0xC0606070 : 0xA0303040);
        CallIcons.flip(ctx, flip[0] + 7, flip[1] + 7, front ? 0xFFFFFFFF : 0xFFFFD27A);
        int[] self = selfButton();
        disc(ctx, self, inside(self, mouseX, mouseY) ? 0xC0606070 : 0xA0303040);
        CallIcons.face(ctx, self[0] + 7, self[1] + 7, showSelf ? 0xFFFFFFFF : 0xFF808090);
    }

    private static void disc(DrawContext ctx, int[] r, int color) {
        int x = r[0];
        int y = r[1];
        int s = r[2];
        int cut = Math.max(2, s / 5);
        ctx.fill(x + cut, y, x + s - cut, y + s, color);
        ctx.fill(x, y + cut, x + s, y + s - cut, color);
        ctx.fill(x + cut / 2, y + cut / 2, x + s - cut / 2, y + s - cut / 2, color);
    }

    private static boolean inside(int[] r, double mx, double my) {
        return mx >= r[0] && my >= r[1] && mx < r[0] + r[2] && my < r[1] + r[3];
    }

    // ---- Chat panel ---------------------------------------------------------------------

    private void drawPanel(DrawContext ctx, int mouseX, int mouseY) {
        int w = width - panelX;
        ctx.fill(panelX, 0, width, height, PANEL_BG);
        ctx.fill(panelX, 0, panelX + 1, height, 0x40FFFFFF);
        ctx.drawTextWithShadow(textRenderer, Text.translatable("maidlink.call.chat"), panelX + 6, 6, 0xFFFFFFFF);
        ctx.fill(panelX, 18, width, 19, 0x30FFFFFF);
        int top = 22;
        int bottom = height - 26;
        // Messages, newest at the bottom.
        int maxW = (int) ((w - 12) * 0.8f);
        List<MaidChats.Line> lines = chat.visible();
        int total = 0;
        int[] heights = new int[lines.size()];
        for (int i = 0; i < lines.size(); i++) {
            heights[i] = height(lines.get(i), maxW) + 4;
            total += heights[i];
        }
        if (chat.waiting) {
            total += 17;
        }
        if (chat.error != null) {
            total += textRenderer.wrapLines(chat.error, w - 12).size() * 9 + 4;
        }
        int view = bottom - top;
        double maxScroll = Math.max(0, total - view);
        if (lines.size() != seenLines) {
            seenLines = lines.size();
            chatScroll = 0;
        }
        chatScroll = MathHelper.clamp(chatScroll, 0, maxScroll);
        int y = top + Math.min(0, view - total) + (int) chatScroll;
        ctx.enableScissor(panelX + 1, top, width, bottom);
        for (int i = 0; i < lines.size(); i++) {
            MaidChats.Line line = lines.get(i);
            if (y + heights[i] > top && y < bottom) {
                drawLine(ctx, line, y, maxW);
            }
            y += heights[i];
        }
        if (chat.waiting) {
            int x = panelX + 6;
            ctx.fill(x, y, x + 26, y + 13, MaidChatScreen.HERS);
            long t = System.currentTimeMillis() / 160;
            for (int i = 0; i < 3; i++) {
                int lift = (t % 6) / 2 == i ? 1 : 0;
                ctx.fill(x + 6 + i * 6, y + 6 - lift, x + 9 + i * 6, y + 9 - lift, 0xFFB8B8C8);
            }
            y += 17;
        }
        if (chat.error != null) {
            for (OrderedText line : textRenderer.wrapLines(chat.error, w - 12)) {
                ctx.drawText(textRenderer, line, panelX + 6, y, 0xFFFF7A7A, false);
                y += 9;
            }
        }
        ctx.disableScissor();
        // Input bar.
        ctx.fill(panelX + 1, height - 26, width, height, 0xFF0C0C12);
        int sx = width - 20;
        boolean hover = mouseX >= sx && mouseX < sx + 15 && mouseY >= height - 20 && mouseY < height - 6;
        ctx.fill(sx, height - 20, sx + 15, height - 6, hover ? 0xFFE06A8A : MaidLinkClient.ACCENT);
        ctx.drawCenteredTextWithShadow(textRenderer, ">", sx + 8, height - 17, 0xFFFFFFFF);
    }

    private int height(MaidChats.Line line, int maxW) {
        if (line.note()) {
            return 10;
        }
        return textRenderer.wrapLines(Text.literal(line.text()), maxW - 8).size() * 9 + 6;
    }

    private void drawLine(DrawContext ctx, MaidChats.Line line, int y, int maxW) {
        if (line.note()) {
            ctx.drawCenteredTextWithShadow(textRenderer, line.text(), panelX + (width - panelX) / 2, y + 1, 0xFF8080A0);
            return;
        }
        List<OrderedText> wrapped = textRenderer.wrapLines(Text.literal(line.text()), maxW - 8);
        int w = 0;
        for (OrderedText l : wrapped) {
            w = Math.max(w, textRenderer.getWidth(l));
        }
        int h = wrapped.size() * 9 + 6;
        int x = line.me() ? width - w - 14 : panelX + 6;
        ctx.fill(x, y, x + w + 8, y + h, line.me() ? MaidChatScreen.MINE : MaidChatScreen.HERS);
        for (int i = 0; i < wrapped.size(); i++) {
            ctx.drawText(textRenderer, wrapped.get(i), x + 4, y + 3 + i * 9, 0xFFFFFFFF, false);
        }
    }

    // ---- Input -------------------------------------------------------------------------

    private void submit() {
        String text = input.getText().strip();
        if (text.isEmpty() || chat.waiting || !connected) {
            return;
        }
        input.setText("");
        MaidSounds.sent();
        MaidChats.send(chat, text, true);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            if (inside(hangUpButton(), mouseX, mouseY)) {
                close();
                return true;
            }
            if (connected && inside(flipButton(), mouseX, mouseY)) {
                PhoneSounds.click();
                front = !front;
                smoothYaw = Float.NaN;
                return true;
            }
            if (connected && inside(selfButton(), mouseX, mouseY)) {
                PhoneSounds.click();
                showSelf = !showSelf;
                return true;
            }
            if (mouseX >= width - 20 && mouseY >= height - 20 && mouseY < height - 6) {
                PhoneSounds.click();
                submit();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (mouseX >= panelX) {
            chatScroll += verticalAmount * 18;
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if ((keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) && input.isFocused()) {
            submit();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }

    @Override
    public void removed() {
        CameraFeed.stop();
        MaidSounds.hangUp();
        if (connected) {
            long seconds = (System.currentTimeMillis() - connectedAt) / 1000;
            MaidChats.note(chat, Text.translatable("maidlink.call.ended",
                    String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60)).getString());
        }
        if (maid.id().equals(MaidChats.viewing)) {
            MaidChats.viewing = null;
        }
    }

    private void drawBig(DrawContext ctx, Text text, int cx, int y, float scale, int color) {
        ctx.getMatrices().push();
        ctx.getMatrices().translate(cx, y, 0);
        ctx.getMatrices().scale(scale, scale, 1);
        ctx.drawCenteredTextWithShadow(textRenderer, text, 0, 0, color);
        ctx.getMatrices().pop();
    }

    // ---- For the demo ------------------------------------------------------------------

    public void demoSend(String text) {
        input.setText(text);
        submit();
    }

    public void demoFlip() {
        front = !front;
        smoothYaw = Float.NaN;
    }

    public boolean demoConnected() {
        return connected;
    }

    @Nullable
    MaidEntry maid() {
        return maid;
    }
}
