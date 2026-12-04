package io.github.efkrdnz.blocksocial.client;

import io.github.efkrdnz.blockphone.client.api.PhoneApps;
import io.github.efkrdnz.blockphone.client.screen.PlaceholderAppScreen;
import io.github.efkrdnz.blocksocial.BlockSocial;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class BlockSocialClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Adds Blockgram to the phone's home screen through BlockPhone's app API.
        Text title = Text.translatable("app.blocksocial.blockgram");
        Identifier icon = BlockSocial.id("textures/gui/app/blockgram.png");
        Text description = Text.translatable("app.blocksocial.blockgram.description");
        PhoneApps.register(BlockSocial.id("blockgram"), title, icon,
                home -> new PlaceholderAppScreen(title, icon, description, home, 0xFFB0508A));
    }
}
