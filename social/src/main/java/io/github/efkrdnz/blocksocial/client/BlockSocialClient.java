package io.github.efkrdnz.blocksocial.client;

import io.github.efkrdnz.blockphone.client.api.PhoneApps;
import io.github.efkrdnz.blocksocial.BlockSocial;
import io.github.efkrdnz.blocksocial.client.blockgram.FeedScreen;
import io.github.efkrdnz.blocksocial.client.messages.MessagesScreen;
import io.github.efkrdnz.blocksocial.client.net.SocialClient;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.text.Text;

public class BlockSocialClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SocialClient.init();
        // Both apps join the phone's home screen through BlockPhone's app API.
        PhoneApps.register(BlockSocial.id("blockgram"), Text.translatable("app.blocksocial.blockgram"),
                BlockSocial.id("textures/gui/app/blockgram.png"), FeedScreen::new);
        PhoneApps.register(BlockSocial.id("messages"), Text.translatable("app.blocksocial.messages"),
                BlockSocial.id("textures/gui/app/messages.png"), MessagesScreen::new, null, SocialClient::unread);
    }
}
