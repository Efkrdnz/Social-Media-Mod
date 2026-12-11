package io.github.efkrdnz.blockphone.client.handheld;

import io.github.efkrdnz.blockphone.BlockPhone;
import io.github.efkrdnz.blockphone.client.api.ScreenImage;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

/**
 * Draws the phone in first person as a small 3D slab with the live screen texture on
 * its face. Held low at the side like a map in one hand; raised in front of the
 * player when the phone is in use.
 */
public final class HandheldPhoneRenderer {
    /** Body colours, one 4x4 block each: bezel, edge, back, glass black. */
    private static final Identifier BODY = BlockPhone.id("textures/entity/phone_body.png");

    // Model, in screen pixels: the screen is WIDTH x HEIGHT, the body adds bezels around it.
    private static final float SIDE = 5;
    private static final float TOP = 12;
    private static final float BOTTOM = 14;
    private static final float DEPTH = 7;
    /** World size of one screen pixel. */
    private static final float PIXEL = 0.0023F;

    private HandheldPhoneRenderer() {
    }

    public static void render(AbstractClientPlayerEntity player, float tickDelta, Hand hand, float swingProgress,
                              float equipProgress, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
        Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        float side = arm == Arm.RIGHT ? 1.0F : -1.0F;
        boolean active = hand == HandheldPhone.activeHand(player);
        float raise = active ? HandheldPhone.raiseAmount(tickDelta) : 0.0F;
        // Sideways, for watching: nearer the middle and a little closer, turned less.
        float turn = active ? HandheldPhone.turnAmount(tickDelta) * raise : 0.0F;

        matrices.push();
        // Lowered: at the side like a map in one hand. Raised: up and to the side of the
        // holding hand, turned a little towards the eyes, leaving the middle of the view clear.
        float x = MathHelper.lerp(turn, MathHelper.lerp(raise, side * 0.42F, side * 0.29F), side * 0.17F);
        float y = MathHelper.lerp(turn, MathHelper.lerp(raise, -0.22F, -0.09F), -0.06F) + equipProgress * -0.9F;
        float z = MathHelper.lerp(turn, MathHelper.lerp(raise, -0.78F, -0.47F), -0.44F);

        // Swing, like the map.
        float swing = MathHelper.sin(MathHelper.sqrt(swingProgress) * (float) Math.PI);
        x += side * -0.3F * swing;
        y += 0.2F * MathHelper.sin(MathHelper.sqrt(swingProgress) * (float) (Math.PI * 2)) - 0.2F * swing;
        matrices.translate(x, y, z);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(MathHelper.lerp(raise, -28.0F, -4.0F) + swing * -30.0F));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * MathHelper.lerp(turn, MathHelper.lerp(raise, -12.0F, -14.0F), -6.0F)));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * MathHelper.lerp(turn, MathHelper.lerp(raise, -6.0F, -2.0F), 0.0F)));

        // Map-style space: x to the right, y down, -z towards the camera.
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
        matrices.scale(PIXEL, PIXEL, PIXEL);
        // Turned sideways with its top to the left.
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-90.0F * turn));
        float bodyW = HandheldScreenTexture.WIDTH + 2 * SIDE;
        float bodyH = HandheldScreenTexture.HEIGHT + TOP + BOTTOM;
        matrices.translate(-bodyW / 2, -bodyH / 2, 0);

        drawBody(matrices, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(BODY)), light, bodyW, bodyH);
        drawScreen(matrices, consumers.getBuffer(RenderLayer.getText(HandheldScreenTexture.ID)));
        ScreenImage image = active ? HandheldPhone.screenImage() : null;
        if (image != null) {
            VertexConsumer vc = consumers.getBuffer(RenderLayer.getText(image.texture()));
            if (HandheldPhone.isLandscape()) {
                drawImage(matrices, vc, image);
            } else {
                drawUpright(matrices, vc, image);
            }
        }
        matrices.pop();
    }

    private static void drawBody(MatrixStack matrices, VertexConsumer vc, int light, float w, float h) {
        MatrixStack.Entry entry = matrices.peek();
        // Front bezel, back and four edges.
        box(vc, entry, 0, 0, 0, w, h, 0, 0, light, 0, 0, -1);
        box(vc, entry, 0, 0, DEPTH, w, h, DEPTH, 2, light, 0, 0, 1);
        quad(vc, entry, 0, 0, 0, w, 0, 0, w, 0, DEPTH, 0, 0, DEPTH, 1, light, 0, -1, 0);
        quad(vc, entry, 0, h, 0, w, h, 0, w, h, DEPTH, 0, h, DEPTH, 1, light, 0, 1, 0);
        quad(vc, entry, 0, 0, 0, 0, h, 0, 0, h, DEPTH, 0, 0, DEPTH, 1, light, -1, 0, 0);
        quad(vc, entry, w, 0, 0, w, h, 0, w, h, DEPTH, w, 0, DEPTH, 1, light, 1, 0, 0);

        // Speaker slot, front camera and home button, just in front of the bezel.
        float mid = w / 2;
        box(vc, entry, mid - 10, 4.5F, -0.2F, mid + 10, 6.5F, -0.2F, 3, light, 0, 0, -1);
        box(vc, entry, mid + 14, 4, -0.2F, mid + 17, 7, -0.2F, 3, light, 0, 0, -1);
        float hy = h - BOTTOM / 2;
        box(vc, entry, mid - 4, hy - 4, -0.2F, mid + 4, hy + 4, -0.2F, 3, light, 0, 0, -1);
        box(vc, entry, mid - 3, hy - 3, -0.3F, mid + 3, hy + 3, -0.3F, 1, light, 0, 0, -1);
        // Black edge around the glass.
        box(vc, entry, SIDE - 1, TOP - 1, -0.1F, w - SIDE + 1, h - BOTTOM + 1, -0.1F, 3, light, 0, 0, -1);
    }

    private static void drawScreen(MatrixStack matrices, VertexConsumer vc) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        float x1 = SIDE;
        float y1 = TOP;
        float x2 = SIDE + HandheldScreenTexture.WIDTH;
        float y2 = TOP + HandheldScreenTexture.HEIGHT;
        float z = -0.4F;
        int full = LightmapTextureManager.MAX_LIGHT_COORDINATE;
        // Frame buffer textures are stored bottom-up, so the top of the screen is v = 1.
        vc.vertex(m, x1, y2, z).color(-1).texture(0, 0).light(full);
        vc.vertex(m, x2, y2, z).color(-1).texture(1, 0).light(full);
        vc.vertex(m, x2, y1, z).color(-1).texture(1, 1).light(full);
        vc.vertex(m, x1, y1, z).color(-1).texture(0, 1).light(full);
    }

    /**
     * A sideways picture fitted inside the screen. In the phone's own (upright) pixels, a point
     * (lx, ly) of the wide picture area sits at x = WIDTH - ly, y = lx.
     */
    private static void drawImage(MatrixStack matrices, VertexConsumer vc, ScreenImage image) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        float areaW = HandheldScreenTexture.HEIGHT;
        float areaH = HandheldScreenTexture.WIDTH;
        float scale = Math.min(areaW / image.width(), areaH / image.height());
        float w = image.width() * scale;
        float h = image.height() * scale;
        float l = (areaW - w) / 2;
        float t = (areaH - h) / 2;
        float z = -0.45F;
        int full = LightmapTextureManager.MAX_LIGHT_COORDINATE;
        // v of the picture's top and bottom rows: a frame buffer's run from the bottom up.
        float top = image.bottomUp() ? 1 : 0;
        float bottom = 1 - top;
        // Corners of the picture: top left, bottom left, bottom right, top right.
        vc.vertex(m, SIDE + areaH - t, TOP + l, z).color(-1).texture(0, top).light(full);
        vc.vertex(m, SIDE + areaH - (t + h), TOP + l, z).color(-1).texture(0, bottom).light(full);
        vc.vertex(m, SIDE + areaH - (t + h), TOP + l + w, z).color(-1).texture(1, bottom).light(full);
        vc.vertex(m, SIDE + areaH - t, TOP + l + w, z).color(-1).texture(1, top).light(full);
    }

    /** A picture fitted inside the upright screen, over the whole of it (no status bar). */
    private static void drawUpright(MatrixStack matrices, VertexConsumer vc, ScreenImage image) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        float areaW = HandheldScreenTexture.WIDTH;
        float areaH = HandheldScreenTexture.HEIGHT;
        float scale = Math.min(areaW / image.width(), areaH / image.height());
        float w = image.width() * scale;
        float h = image.height() * scale;
        float x1 = SIDE + (areaW - w) / 2;
        float y1 = TOP + (areaH - h) / 2;
        float z = -0.45F;
        int full = LightmapTextureManager.MAX_LIGHT_COORDINATE;
        // v of the picture's top and bottom rows: a frame buffer's run from the bottom up.
        float top = image.bottomUp() ? 1 : 0;
        float bottom = 1 - top;
        // Same winding as the screen: bottom left, bottom right, top right, top left.
        vc.vertex(m, x1, y1 + h, z).color(-1).texture(0, bottom).light(full);
        vc.vertex(m, x1 + w, y1 + h, z).color(-1).texture(1, bottom).light(full);
        vc.vertex(m, x1 + w, y1, z).color(-1).texture(1, top).light(full);
        vc.vertex(m, x1, y1, z).color(-1).texture(0, top).light(full);
    }

    /** A flat rectangle at a fixed depth, using colour block {@code color} of the body texture. */
    private static void box(VertexConsumer vc, MatrixStack.Entry e, float x1, float y1, float z1, float x2, float y2, float z2,
                            int color, int light, float nx, float ny, float nz) {
        quad(vc, e, x1, y2, z1, x2, y2, z1, x2, y1, z2, x1, y1, z2, color, light, nx, ny, nz);
    }

    private static void quad(VertexConsumer vc, MatrixStack.Entry e,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz,
                             int color, int light, float nx, float ny, float nz) {
        // Sample the middle of the colour's 4x4 block so the face is one flat colour.
        float u = (color * 4 + 2) / 16.0F;
        float v = 2 / 16.0F;
        vertex(vc, e, ax, ay, az, u, v, light, nx, ny, nz);
        vertex(vc, e, bx, by, bz, u, v, light, nx, ny, nz);
        vertex(vc, e, cx, cy, cz, u, v, light, nx, ny, nz);
        vertex(vc, e, dx, dy, dz, u, v, light, nx, ny, nz);
    }

    private static void vertex(VertexConsumer vc, MatrixStack.Entry e, float x, float y, float z, float u, float v,
                               int light, float nx, float ny, float nz) {
        vc.vertex(e.getPositionMatrix(), x, y, z).color(-1).texture(u, v).overlay(OverlayTexture.DEFAULT_UV)
                .light(light).normal(e, nx, ny, nz);
    }
}
