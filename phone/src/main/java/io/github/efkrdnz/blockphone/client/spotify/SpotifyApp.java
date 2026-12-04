package io.github.efkrdnz.blockphone.client.spotify;

import io.github.efkrdnz.blockphone.BlockPhone;
import io.github.efkrdnz.blockphone.client.api.PhoneApps;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * Registers Spotify: log in with your own Spotify account, then search, browse your playlists
 * and control what plays. Spotify plays on your own devices (the Spotify app on this computer,
 * your phone, a speaker); the phone in the game is the remote.
 */
public final class SpotifyApp {
    private SpotifyApp() {
    }

    public static void register(Identifier icon) {
        SpotifyPlayer.init();
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(SpotifyArt::clear));
        PhoneApps.builder(BlockPhone.id("spotify"), Text.translatable("app.blockphone.spotify"), icon)
                .screen(SpotifyScreen::new)
                .handheld(SpotifyHandheldView::new)
                .settings(SpotifySettingsScreen::new)
                .register();
    }
}
