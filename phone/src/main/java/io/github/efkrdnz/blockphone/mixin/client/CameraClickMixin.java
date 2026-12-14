package io.github.efkrdnz.blockphone.mixin.client;

import io.github.efkrdnz.blockphone.client.camera.CameraMode;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** With the camera up on the phone in hand, left-click is the shutter: no hitting or breaking. */
@Mixin(MinecraftClient.class)
public abstract class CameraClickMixin {
    @Inject(method = "doAttack", at = @At("HEAD"), cancellable = true)
    private void blockphone$shutter(CallbackInfoReturnable<Boolean> cir) {
        if (CameraMode.leftClickInHand((MinecraftClient) (Object) this)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "handleBlockBreaking", at = @At("HEAD"), cancellable = true)
    private void blockphone$noBreaking(boolean breaking, CallbackInfo ci) {
        if (breaking && CameraMode.leftClickIsShutter((MinecraftClient) (Object) this)) {
            ci.cancel();
        }
    }
}
