package io.github.efkrdnz.maidlink.client;

import io.github.efkrdnz.blockphone.client.api.PhoneApps;
import io.github.efkrdnz.maidlink.MaidLink;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** The MaidLink app on the phone: your maids, their chats, video calls and the AI settings. */
public class MaidLinkClient implements ClientModInitializer {
    public static final Identifier APP_ID = MaidLink.id("maidlink");
    /** The app's colour: a maid's dress. */
    public static final int ACCENT = 0xFFD14A6E;

    @Override
    public void onInitializeClient() {
        MaidNet.register();
        PhoneApps.builder(APP_ID, Text.translatable("app.maidlink.maidlink"), MaidLink.id("textures/gui/app/maidlink.png"))
                .screen(MaidListScreen::new)
                .badge(MaidChats::unread)
                .notifications()
                .settings(MaidSettingsScreen::new)
                .register();
    }
}
