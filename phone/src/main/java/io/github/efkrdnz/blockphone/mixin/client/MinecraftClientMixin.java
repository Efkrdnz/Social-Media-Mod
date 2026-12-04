package io.github.efkrdnz.blockphone.mixin.client;

import io.github.efkrdnz.blockphone.client.camera.CameraMode;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** While the camera is active, clicks take photos instead of attacking, using or mining. */
@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    @Inject(method = "handleInputEvents", at = @At("HEAD"), cancellable = true)
    private void blockphone$cameraInput(CallbackInfo ci) {
        if (CameraMode.isActive()) {
            CameraMode.handleInput((MinecraftClient) (Object) this);
            ci.cancel();
        }
    }
}
