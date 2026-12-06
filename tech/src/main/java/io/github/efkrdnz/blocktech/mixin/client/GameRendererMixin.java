package io.github.efkrdnz.blocktech.mixin.client;

import io.github.efkrdnz.blocktech.client.CameraFeed;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Security cameras have a fixed lens (70°) that the feed can zoom. */
@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void blocktech$cameraLens(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Double> cir) {
        if (changingFov && CameraFeed.active()) {
            cir.setReturnValue(70.0 / CameraFeed.zoom());
        }
    }
}
