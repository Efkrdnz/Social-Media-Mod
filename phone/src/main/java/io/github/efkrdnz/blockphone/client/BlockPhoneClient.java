package io.github.efkrdnz.blockphone.client;

import io.github.efkrdnz.blockphone.client.app.BuiltinApps;
import io.github.efkrdnz.blockphone.client.camera.CameraMode;
import io.github.efkrdnz.blockphone.client.handheld.HandheldPhone;
import io.github.efkrdnz.blockphone.client.maps.MapTerrain;
import io.github.efkrdnz.blockphone.client.maps.Places;
import io.github.efkrdnz.blockphone.client.photo.PhotoTextures;
import io.github.efkrdnz.blockphone.client.screen.PhoneHomeScreen;
import io.github.efkrdnz.blockphone.item.PhoneItem;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;

public class BlockPhoneClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BuiltinApps.register();
        // Right-click with the phone opens it full screen.
        PhoneItem.clientOpener = BlockPhoneClient::openPhone;
        CameraMode.init();
        HandheldPhone.init();
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> {
            PhotoTextures.clear();
            MapTerrain.clear();
            Places.unload();
        }));
    }

    public static void openPhone() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.currentScreen == null && !CameraMode.isActive()) {
            client.setScreen(new PhoneHomeScreen());
        }
    }
}
