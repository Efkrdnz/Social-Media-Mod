package io.github.efkrdnz.blockphone.mixin.client;

import io.github.efkrdnz.blockphone.client.handheld.HandheldPhoneRenderer;
import io.github.efkrdnz.blockphone.item.PhoneItems;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** In first person, the phone is drawn as a 3D phone with its live screen. */
@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"), cancellable = true)
    private void blockphone$renderPhone(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
                                        float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
                                        VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        if (item.isOf(PhoneItems.PHONE) && !player.isUsingSpyglass()) {
            HandheldPhoneRenderer.render(player, tickDelta, hand, swingProgress, equipProgress, matrices, vertexConsumers, light);
            ci.cancel();
        }
    }
}
