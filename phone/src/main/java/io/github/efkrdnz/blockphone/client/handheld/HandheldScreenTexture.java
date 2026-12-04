package io.github.efkrdnz.blockphone.client.handheld;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.VertexSorter;
import io.github.efkrdnz.blockphone.BlockPhone;
import java.util.function.Consumer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.lwjgl.opengl.GL11;

/**
 * The picture on the phone in hand: an off-screen frame buffer that GUI code draws
 * into at 1:1 pixels, exposed as a texture so the hand renderer can map it onto the
 * phone model. Nearest-neighbour filtering keeps the pixels sharp.
 */
public final class HandheldScreenTexture {
    public static final int WIDTH = 90;
    public static final int HEIGHT = 150;
    public static final Identifier ID = BlockPhone.id("handheld_screen");

    private static Framebuffer framebuffer;

    private HandheldScreenTexture() {
    }

    /** Draws into the texture. Must run on the render thread, outside other rendering. */
    public static void draw(MinecraftClient client, Consumer<DrawContext> painter) {
        if (framebuffer == null) {
            framebuffer = new SimpleFramebuffer(WIDTH, HEIGHT, false, MinecraftClient.IS_SYSTEM_MAC);
            framebuffer.setClearColor(0, 0, 0, 1);
            client.getTextureManager().registerTexture(ID, new Texture());
        }
        framebuffer.clear(MinecraftClient.IS_SYSTEM_MAC);
        framebuffer.beginWrite(true);

        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0, WIDTH, HEIGHT, 0, 1000, 21000), VertexSorter.BY_Z);
        Matrix4fStack modelView = RenderSystem.getModelViewStack();
        modelView.pushMatrix();
        modelView.translation(0, 0, -11000);
        RenderSystem.applyModelViewMatrix();

        DrawContext ctx = new DrawContext(client, client.getBufferBuilders().getEntityVertexConsumers());
        try {
            painter.accept(ctx);
            ctx.draw();
        } finally {
            modelView.popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.restoreProjectionMatrix();
            framebuffer.endWrite();
            client.getFramebuffer().beginWrite(true);
        }
    }

    /** Points the texture manager at the frame buffer's colour attachment. */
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
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        }
    }
}
