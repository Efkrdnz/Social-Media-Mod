package io.github.efkrdnz.blockphone.client.handheld;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.VertexSorter;
import io.github.efkrdnz.blockphone.client.api.LiveHandheldView;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.resource.ResourceManager;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.lwjgl.opengl.GL11;

/** The texture of a {@link LiveHandheldView}, drawn each frame before the world. */
final class LiveScreenTexture {
    private static SimpleFramebuffer framebuffer;

    private LiveScreenTexture() {
    }

    static void paint(MinecraftClient client, LiveHandheldView view) {
        boolean side = view.landscape();
        int w = side ? 150 : 90;
        int h = side ? 90 : 150;
        int tw = w * LiveHandheldView.SCALE;
        int th = h * LiveHandheldView.SCALE;
        if (framebuffer == null) {
            framebuffer = new SimpleFramebuffer(tw, th, false, MinecraftClient.IS_SYSTEM_MAC);
            framebuffer.setClearColor(0, 0, 0, 1);
            client.getTextureManager().registerTexture(LiveHandheldView.TEXTURE, new Texture());
        } else if (framebuffer.textureWidth != tw || framebuffer.textureHeight != th) {
            framebuffer.resize(tw, th, MinecraftClient.IS_SYSTEM_MAC);
        }
        framebuffer.clear(MinecraftClient.IS_SYSTEM_MAC);
        framebuffer.beginWrite(true);

        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0, tw, th, 0, 1000, 21000), VertexSorter.BY_Z);
        Matrix4fStack modelView = RenderSystem.getModelViewStack();
        modelView.pushMatrix();
        modelView.translation(0, 0, -11000);
        RenderSystem.applyModelViewMatrix();

        DrawContext ctx = new DrawContext(client, client.getBufferBuilders().getEntityVertexConsumers());
        ctx.getMatrices().scale(LiveHandheldView.SCALE, LiveHandheldView.SCALE, 1);
        try {
            view.paint(ctx, w, h);
            ctx.draw();
        } finally {
            modelView.popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.restoreProjectionMatrix();
            framebuffer.endWrite();
            client.getFramebuffer().beginWrite(true);
        }
    }

    private static final class Texture extends AbstractTexture {
        @Override
        public int getGlId() {
            return framebuffer.getColorAttachment();
        }

        @Override
        public void clearGlId() {
            // The frame buffer owns the GL texture.
        }

        @Override
        public void load(ResourceManager manager) {
        }

        @Override
        public void bindTexture() {
            RenderSystem.bindTexture(getGlId());
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        }
    }
}
