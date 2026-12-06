package io.github.efkrdnz.blocktech.client;

import com.google.gson.JsonObject;
import io.github.efkrdnz.blocktech.block.CameraMount;
import io.github.efkrdnz.blocktech.block.SecurityCameraBlockEntity;
import io.github.efkrdnz.blockphone.client.screen.PhoneSounds;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import org.lwjgl.glfw.GLFW;

/**
 * A live camera feed on the phone, held sideways. Drag or use the arrow keys / WASD to turn
 * the camera (as far as its mount lets it), scroll to zoom, Q and E for the previous and next
 * camera. The new aim is saved on the camera, so its head turns in the world too.
 */
public class CameraFeedScreen extends Screen {
    private static final float KEY_TURN_SPEED = 70; // degrees per second
    private static final float DRAG_SPEED = 0.35f;
    private static final long AIM_SEND_MS = 100;
    private static final int BEZEL = 0xFF101014;
    private static final int OUTSIDE = 0xE0000000;
    private static final int GREEN = 0xFF7CFFA0;

    private final Screen parent;
    private final List<TechDevice> cameras;
    private int index;
    private float yaw;
    private float pitch;
    private float zoom = 1;
    private boolean aimChanged;
    private long lastAimSent;
    private long lastFrame;
    private boolean signal;
    private final Random noise = Random.create();
    // Viewport, in GUI pixels.
    private int vx;
    private int vy;
    private int vw;
    private int vh;

    public CameraFeedScreen(Screen parent, List<TechDevice> cameras, int index) {
        super(Text.translatable("app.blocktech.cameras"));
        this.parent = parent;
        this.cameras = cameras;
        this.index = MathHelper.clamp(index, 0, cameras.size() - 1);
        startCamera();
    }

    private TechDevice camera() {
        return cameras.get(index);
    }

    private void startCamera() {
        TechDevice camera = camera();
        yaw = camera.yaw();
        pitch = camera.pitch();
        aimChanged = false;
        // The live block entity knows the latest aim if the camera is nearby.
        SecurityCameraBlockEntity live = live();
        if (live != null) {
            yaw = live.yaw();
            pitch = live.pitch();
        }
    }

    /** The camera's block entity on this client, or null when it is out of range. */
    private SecurityCameraBlockEntity live() {
        TechDevice camera = camera();
        if (client == null || client.world == null || client.world.getRegistryKey() != camera.dimension()
                || !client.world.getChunkManager().isChunkLoaded(camera.pos().getX() >> 4, camera.pos().getZ() >> 4)) {
            return null;
        }
        return client.world.getBlockEntity(camera.pos()) instanceof SecurityCameraBlockEntity live ? live : null;
    }

    @Override
    protected void init() {
        // A phone on its side, as large as the window allows at 16:9.
        int maxW = width - 40;
        int maxH = height - 64; // room under the phone for the help line
        vw = Math.min(maxW, maxH * 16 / 9);
        vh = vw * 9 / 16;
        vx = (width - vw) / 2;
        vy = (height - vh) / 2;
        if (lastFrame == 0) {
            startCamera();
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // The world behind is the feed: no blur, no darkening.
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        long now = System.currentTimeMillis();
        float seconds = lastFrame == 0 ? 0 : Math.min(0.1f, (now - lastFrame) / 1000f);
        lastFrame = now;
        turnWithKeys(seconds);
        TechDevice camera = camera();
        SecurityCameraBlockEntity live = live();
        signal = live != null;
        if (signal) {
            Vec3d lens = CameraMount.lens(camera.pos(), yaw, pitch);
            CameraFeed.show(camera.pos(), lens, yaw, pitch, zoom);
        } else {
            CameraFeed.stop();
        }
        sendAim(now, false);

        // Everything outside the phone is dimmed; the phone has a thick dark bezel.
        ctx.fill(0, 0, width, vy - 8, OUTSIDE);
        ctx.fill(0, vy + vh + 8, width, height, OUTSIDE);
        ctx.fill(0, vy - 8, vx - 14, vy + vh + 8, OUTSIDE);
        ctx.fill(vx + vw + 14, vy - 8, width, vy + vh + 8, OUTSIDE);
        ctx.fill(vx - 14, vy - 8, vx + vw + 14, vy, BEZEL);
        ctx.fill(vx - 14, vy + vh, vx + vw + 14, vy + vh + 8, BEZEL);
        ctx.fill(vx - 14, vy, vx, vy + vh, BEZEL);
        ctx.fill(vx + vw, vy, vx + vw + 14, vy + vh, BEZEL);
        ctx.fill(vx - 9, vy + vh / 2 - 3, vx - 4, vy + vh / 2 + 3, 0xFF2A2A34); // front camera dot

        if (!signal) {
            drawStatic(ctx);
            Text lost = Text.translatable(camera.online() ? "tech.blocktech.feed.no_signal" : "tech.blocktech.feed.offline");
            ctx.drawCenteredTextWithShadow(textRenderer, lost, vx + vw / 2, vy + vh / 2 - 8, 0xFFFFFFFF);
            ctx.drawCenteredTextWithShadow(textRenderer, Text.translatable("tech.blocktech.feed.range"),
                    vx + vw / 2, vy + vh / 2 + 4, 0xFFB0B0B0);
        } else {
            drawOverlay(ctx, camera);
        }
        drawTopBar(ctx, camera, mouseX, mouseY);
    }

    private void drawOverlay(DrawContext ctx, TechDevice camera) {
        // Corner brackets.
        int m = 8;
        int l = 12;
        int c = 0xC0FFFFFF;
        ctx.fill(vx + m, vy + m + 14, vx + m + l, vy + m + 15, c);
        ctx.fill(vx + m, vy + m + 14, vx + m + 1, vy + m + 14 + l, c);
        ctx.fill(vx + vw - m - l, vy + m + 14, vx + vw - m, vy + m + 15, c);
        ctx.fill(vx + vw - m - 1, vy + m + 14, vx + vw - m, vy + m + 14 + l, c);
        ctx.fill(vx + m, vy + vh - m - 1, vx + m + l, vy + vh - m, c);
        ctx.fill(vx + m, vy + vh - m - l, vx + m + 1, vy + vh - m, c);
        ctx.fill(vx + vw - m - l, vy + vh - m - 1, vx + vw - m, vy + vh - m, c);
        ctx.fill(vx + vw - m - 1, vy + vh - m - l, vx + vw - m, vy + vh - m, c);

        // Bottom line: clock, heading and zoom.
        String clock = clock();
        ctx.drawTextWithShadow(textRenderer, clock, vx + m + 4, vy + vh - m - 12, 0xFFFFFFFF);
        String heading = Text.translatable("tech.blocktech.feed.heading", compass(yaw), Math.round(-pitch)).getString();
        String zoomText = String.format("%.1fx", zoom);
        ctx.drawTextWithShadow(textRenderer, heading + "  " + zoomText,
                vx + vw - m - 4 - textRenderer.getWidth(heading + "  " + zoomText), vy + vh - m - 12, 0xFFFFFFFF);

        // Turn limits: a small bar for pan (wall cameras) and one for tilt.
        int barY = vy + vh - m - 22;
        if (CameraMount.kind(camera.facing()) == CameraMount.Kind.WALL) {
            float base = camera.facing().asRotation();
            float offset = MathHelper.wrapDegrees(yaw - base);
            int bw = 60;
            int bx = vx + vw / 2 - bw / 2;
            ctx.fill(bx, barY, bx + bw, barY + 2, 0x80FFFFFF);
            int knob = bx + Math.round((offset + CameraMount.WALL_PAN) / (2 * CameraMount.WALL_PAN) * (bw - 4));
            ctx.fill(knob, barY - 2, knob + 4, barY + 4, GREEN);
        }
        float min = CameraMount.minPitch(camera.facing());
        float max = CameraMount.maxPitch(camera.facing());
        int bh = 50;
        int by = vy + vh / 2 - bh / 2;
        int bx = vx + vw - m - 6;
        ctx.fill(bx, by, bx + 2, by + bh, 0x80FFFFFF);
        int knob = by + Math.round((pitch - min) / (max - min) * (bh - 4));
        ctx.fill(bx - 2, knob, bx + 4, knob + 4, GREEN);

        ctx.drawCenteredTextWithShadow(textRenderer, Text.translatable("tech.blocktech.feed.help"),
                vx + vw / 2, vy + vh + 14, 0xFFB0B0B0);
    }

    private void drawTopBar(DrawContext ctx, TechDevice camera, int mouseX, int mouseY) {
        ctx.fill(vx, vy, vx + vw, vy + 14, 0x90000000);
        boolean blink = (System.currentTimeMillis() / 600) % 2 == 0;
        if (signal) {
            if (blink) {
                ctx.fill(vx + 5, vy + 4, vx + 11, vy + 10, 0xFFE03030);
            }
            ctx.drawTextWithShadow(textRenderer, Text.translatable("tech.blocktech.feed.live"), vx + 14, vy + 3, 0xFFFFFFFF);
        }
        String title = camera.name() + "  " + (index + 1) + "/" + cameras.size();
        ctx.drawCenteredTextWithShadow(textRenderer, title, vx + vw / 2, vy + 3, 0xFFFFFFFF);
        if (cameras.size() > 1) {
            int lx = vx + vw / 2 - textRenderer.getWidth(title) / 2 - 14;
            int rx = vx + vw / 2 + textRenderer.getWidth(title) / 2 + 8;
            ctx.drawTextWithShadow(textRenderer, "<", lx, vy + 3, inArrow(mouseX, mouseY, lx) ? GREEN : 0xFFFFFFFF);
            ctx.drawTextWithShadow(textRenderer, ">", rx, vy + 3, inArrow(mouseX, mouseY, rx) ? GREEN : 0xFFFFFFFF);
        }
        String close = "x";
        ctx.drawTextWithShadow(textRenderer, close, vx + vw - 10, vy + 3,
                mouseX >= vx + vw - 14 && mouseY < vy + 14 && mouseY >= vy ? GREEN : 0xFFFFFFFF);
    }

    private boolean inArrow(double mouseX, double mouseY, int x) {
        return mouseX >= x - 3 && mouseX < x + 9 && mouseY >= vy && mouseY < vy + 14;
    }

    private void drawStatic(DrawContext ctx) {
        ctx.fill(vx, vy, vx + vw, vy + vh, 0xFF202024);
        int cell = 3;
        for (int y = vy; y < vy + vh; y += cell) {
            for (int x = vx; x < vx + vw; x += cell) {
                int v = noise.nextInt(120) + 40;
                ctx.fill(x, y, Math.min(x + cell, vx + vw), Math.min(y + cell, vy + vh), 0xFF000000 | v << 16 | v << 8 | v);
            }
        }
    }

    private String clock() {
        long time = client.world == null ? 0 : client.world.getTimeOfDay();
        long day = time / 24000 + 1;
        long ticks = time % 24000;
        int hours = (int) ((ticks / 1000 + 6) % 24);
        int minutes = (int) (ticks % 1000 * 60 / 1000);
        return Text.translatable("tech.blocktech.feed.clock", day, String.format("%02d:%02d", hours, minutes)).getString();
    }

    private static String compass(float yaw) {
        String[] names = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
        int i = Math.floorMod(Math.round(MathHelper.wrapDegrees(yaw) / 45f), 8);
        return names[i];
    }

    private void turnWithKeys(float seconds) {
        if (client == null || seconds <= 0) {
            return;
        }
        long window = client.getWindow().getHandle();
        float dx = 0;
        float dy = 0;
        if (InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_LEFT) || InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_A)) {
            dx -= 1;
        }
        if (InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_RIGHT) || InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_D)) {
            dx += 1;
        }
        if (InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_UP) || InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_W)) {
            dy -= 1;
        }
        if (InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_DOWN) || InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_S)) {
            dy += 1;
        }
        if (dx != 0 || dy != 0) {
            float speed = KEY_TURN_SPEED * seconds / zoom;
            turn(dx * speed, dy * speed);
        }
    }

    /** Turns the camera by these many degrees, within its mount's limits. */
    public void turn(float dYaw, float dPitch) {
        if (!signal && lastFrame != 0) {
            return;
        }
        TechDevice camera = camera();
        float newYaw = CameraMount.clampYaw(camera.facing(), yaw + dYaw);
        float newPitch = CameraMount.clampPitch(camera.facing(), pitch + dPitch);
        if (newYaw != yaw || newPitch != pitch) {
            yaw = newYaw;
            pitch = newPitch;
            aimChanged = true;
        }
    }

    private void sendAim(long now, boolean force) {
        if (!aimChanged || (!force && now - lastAimSent < AIM_SEND_MS)) {
            return;
        }
        aimChanged = false;
        lastAimSent = now;
        JsonObject args = new JsonObject();
        args.addProperty("id", camera().id());
        args.addProperty("yaw", yaw);
        args.addProperty("pitch", pitch);
        TechClient.request("aim", args).exceptionally(error -> {
            if (TechException.key(error).equals("slow_down")) {
                aimChanged = true; // try again on the next send
            }
            return null;
        });
        updateList();
    }

    /** Keeps the list the feed was opened from in step with the new aim. */
    private void updateList() {
        TechDevice c = camera();
        cameras.set(index, new TechDevice(c.id(), c.type(), c.name(), c.dimension(), c.pos(), c.online(), c.facing(),
                yaw, pitch, c.alerts(), c.paper(), c.ink()));
    }

    private void switchCamera(int step) {
        if (cameras.size() < 2) {
            return;
        }
        sendAim(System.currentTimeMillis(), true);
        index = Math.floorMod(index + step, cameras.size());
        zoom = 1;
        lastFrame = 0;
        startCamera();
        PhoneSounds.click();
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (button == 0) {
            turn((float) deltaX * DRAG_SPEED * 2 / zoom, (float) deltaY * DRAG_SPEED * 2 / zoom);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        zoom = MathHelper.clamp(zoom + (float) verticalAmount * 0.25f, 1, 4);
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && mouseY >= vy && mouseY < vy + 14) {
            if (mouseX >= vx + vw - 14) {
                PhoneSounds.click();
                close();
                return true;
            }
            String title = camera().name() + "  " + (index + 1) + "/" + cameras.size();
            int lx = vx + vw / 2 - textRenderer.getWidth(title) / 2 - 14;
            int rx = vx + vw / 2 + textRenderer.getWidth(title) / 2 + 8;
            if (inArrow(mouseX, mouseY, lx)) {
                switchCamera(-1);
                return true;
            }
            if (inArrow(mouseX, mouseY, rx)) {
                switchCamera(1);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        switch (keyCode) {
            case GLFW.GLFW_KEY_Q, GLFW.GLFW_KEY_PAGE_UP -> {
                switchCamera(-1);
                return true;
            }
            case GLFW.GLFW_KEY_E, GLFW.GLFW_KEY_PAGE_DOWN -> {
                switchCamera(1);
                return true;
            }
            case GLFW.GLFW_KEY_EQUAL, GLFW.GLFW_KEY_KP_ADD -> {
                zoom = Math.min(4, zoom + 0.5f);
                return true;
            }
            case GLFW.GLFW_KEY_MINUS, GLFW.GLFW_KEY_KP_SUBTRACT -> {
                zoom = Math.max(1, zoom - 0.5f);
                return true;
            }
            default -> {
                return super.keyPressed(keyCode, scanCode, modifiers);
            }
        }
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }

    @Override
    public void removed() {
        sendAim(System.currentTimeMillis(), true);
        CameraFeed.stop();
    }

    /** For the demo: sets the aim and zoom as if the player had turned the camera. */
    public void setView(float newYaw, float newPitch, float newZoom) {
        TechDevice camera = camera();
        yaw = CameraMount.clampYaw(camera.facing(), newYaw);
        pitch = CameraMount.clampPitch(camera.facing(), newPitch);
        zoom = MathHelper.clamp(newZoom, 1, 4);
        aimChanged = true;
    }
}
