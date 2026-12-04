package io.github.efkrdnz.blockphone.mixin.client;

import io.github.efkrdnz.blockphone.client.camera.CameraMode;
import io.github.efkrdnz.blockphone.client.camera.SelfieCamera;
import com.llamalad7.mixinextras.injector.WrapWithCondition;
import io.github.efkrdnz.blockphone.client.handheld.HandheldPhone;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Camera zoom narrows the field of view; the selfie camera has a wide lens. While a phone
 * is held, the hand does not bob with walking, so the screen stays readable.
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void blockphone$cameraZoom(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Double> cir) {
        if (changingFov && CameraMode.isActive()) {
            // The selfie camera has its own wide lens, whatever the player's FOV setting.
            double base = CameraMode.isSelfieActive() ? SelfieCamera.FOV : cir.getReturnValue();
            cir.setReturnValue(base / CameraMode.fovDivisor());
        }
    }

    @WrapWithCondition(method = "renderHand", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/GameRenderer;bobView(Lnet/minecraft/client/util/math/MatrixStack;F)V"))
    private boolean blockphone$steadyPhoneHand(GameRenderer renderer, MatrixStack matrices, float tickDelta) {
        return !HandheldPhone.isHolding(MinecraftClient.getInstance().player);
    }
}
