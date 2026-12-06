package io.github.efkrdnz.blocktech.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.efkrdnz.blocktech.client.CameraFeed;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The game never draws your own character unless the view is your own. A security camera
 * isn't you, so while a feed is up you show up on it like anyone else.
 */
@Mixin(WorldRenderer.class)
public class WorldRendererMixin {
    @ModifyExpressionValue(method = "render", at = @At(value = "CONSTANT",
            args = "classValue=net/minecraft/client/network/ClientPlayerEntity"))
    private boolean blocktech$showYourselfOnCamera(boolean isLocalPlayer) {
        return isLocalPlayer && !CameraFeed.active();
    }
}
