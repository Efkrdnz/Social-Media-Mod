package io.github.efkrdnz.spytech.client;

import io.github.efkrdnz.blocktech.client.CameraFeed;
import io.github.efkrdnz.blocktech.client.FeedChrome;
import io.github.efkrdnz.blocktech.client.FeedHost;
import io.github.efkrdnz.blocktech.client.MineProRecorder;
import io.github.efkrdnz.blockphone.client.screen.PhoneSounds;
import java.util.UUID;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Eyes: see what the owner of a bugged phone sees, from their own eyes, as they look around.
 * Works while they are close enough for your game to show them. R films it.
 */
public class EyesScreen extends Screen implements FeedHost {
    @Nullable
    private final Screen parent;
    private final UUID victim;
    private final String name;
    private float zoom = 1;
    private boolean signal;
    private int vx;
    private int vy;
    private int vw;
    private int vh;

    public EyesScreen(@Nullable Screen parent, UUID victim, String name) {
        super(Text.translatable("spytech.action.eyes"));
        this.parent = parent;
        this.victim = victim;
        this.name = name;
    }

    @Nullable
    private PlayerEntity target() {
        if (client == null || client.world == null) {
            return null;
        }
        PlayerEntity player = client.world.getPlayerByUuid(victim);
        return player == null || player.isRemoved() || player == client.player ? null : player;
    }

    @Override
    protected void init() {
        int[] view = FeedChrome.viewport(width, height);
        vx = view[0];
        vy = view[1];
        vw = view[2];
        vh = view[3];
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // The world behind is the feed.
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        PlayerEntity target = target();
        signal = target != null;
        if (signal) {
            Vec3d eye = target.getLerpedPos(delta).add(0, target.getStandingEyeHeight(), 0);
            float yaw = MathHelper.lerpAngleDegrees(delta, target.prevHeadYaw, target.headYaw);
            CameraFeed.followAt(target, eye, yaw, target.getPitch(delta), zoom);
        } else {
            CameraFeed.stop();
        }
        FeedChrome.bezel(ctx, width, height, vx, vy, vw, vh);
        long now = System.currentTimeMillis();
        if (!signal) {
            FeedChrome.staticNoise(ctx, vx, vy, vw, vh);
            ctx.drawCenteredTextWithShadow(textRenderer, Text.translatable("tech.blocktech.feed.no_signal"),
                    vx + vw / 2, vy + vh / 2 - 8, 0xFFFFFFFF);
            ctx.drawCenteredTextWithShadow(textRenderer, Text.translatable("spytech.eyes.range"),
                    vx + vw / 2, vy + vh / 2 + 4, 0xFFB0B0B0);
        } else {
            // Faint scan lines and green corners: this is a stolen picture.
            for (int y = vy + 14; y < vy + vh; y += 3) {
                ctx.fill(vx, y, vx + vw, y + 1, 0x10000000);
            }
            HackOverlay.brackets(ctx, vx + 8, vy + 22, vx + vw - 8, vy + vh - 8, 12, 0xC04CFF8A);
            FeedChrome.recordingTime(ctx, textRenderer, vx, vy);
            String zoomText = String.format("%.1fx", zoom);
            ctx.drawTextWithShadow(textRenderer, FeedChrome.clock(client), vx + 12, vy + vh - 20, 0xFFFFFFFF);
            ctx.drawTextWithShadow(textRenderer, zoomText, vx + vw - 12 - textRenderer.getWidth(zoomText), vy + vh - 20, 0xFFFFFFFF);
            String tag = HackOverlay.glitch("GHOSTNET // " + name.toUpperCase(), now);
            ctx.drawTextWithShadow(textRenderer, tag, vx + 12, vy + 26, HackOverlay.GREEN);
        }
        ctx.fill(vx, vy, vx + vw, vy + 14, 0x90000000);
        if (signal && now / 600 % 2 == 0) {
            ctx.fill(vx + 5, vy + 4, vx + 11, vy + 10, HackOverlay.GREEN);
        }
        ctx.drawTextWithShadow(textRenderer, Text.translatable("spytech.eyes.tag"), vx + 14, vy + 3, HackOverlay.GREEN);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.translatable("spytech.eyes.title", name), vx + vw / 2, vy + 3, 0xFFFFFFFF);
        FeedChrome.recordButton(ctx, textRenderer, vx, vy, vw, mouseX, mouseY);
        ctx.drawTextWithShadow(textRenderer, "x", vx + vw - 10, vy + 3,
                mouseX >= vx + vw - 14 && mouseY >= vy && mouseY < vy + 14 ? FeedChrome.GREEN : 0xFFFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.translatable("spytech.eyes.help"), vx + vw / 2, vy + vh + 14, 0xFFB0B0B0);
        HackOverlay.drawFlash(ctx, textRenderer, width / 2, (int) (height * 0.36f));
    }

    private void record() {
        if (!signal && !MineProRecorder.recording()) {
            return;
        }
        MineProRecorder.toggleFeed("eyes:" + name);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && FeedChrome.hoverRecord(vx, vy, vw, mouseX, mouseY)) {
            PhoneSounds.click();
            record();
            return true;
        }
        if (button == 0 && mouseY >= vy && mouseY < vy + 14 && mouseX >= vx + vw - 14) {
            PhoneSounds.click();
            close();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        zoom = MathHelper.clamp(zoom + (float) verticalAmount * 0.25f, 1, 4);
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_R) {
            record();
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
    }
}
