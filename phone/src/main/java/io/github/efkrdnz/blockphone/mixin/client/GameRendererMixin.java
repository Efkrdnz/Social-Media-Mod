package io.github.efkrdnz.blockphone.mixin.client;

import io.github.efkrdnz.blockphone.client.camera.CameraMode;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Camera zoom narrows the field of view. */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void blockphone$cameraZoom(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Double> cir) {
        if (changingFov && CameraMode.isActive()) {
            cir.setReturnValue(cir.getReturnValue() / CameraMode.fovDivisor());
        }
    }
}
