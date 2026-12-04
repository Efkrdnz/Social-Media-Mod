package io.github.efkrdnz.blocksocial.client.net;

import com.google.gson.JsonObject;
import io.github.efkrdnz.blocksocial.client.messages.ChatScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.toast.SystemToast;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

/** Pop-ups for things that happen while the phone is in your pocket. */
public final class SocialNotifications {
    private static final SystemToast.Type MESSAGE = new SystemToast.Type(4000L);
    private static final SystemToast.Type ACTIVITY = new SystemToast.Type(3000L);

    private SocialNotifications() {
    }

    static void onEvent(String type, JsonObject json) {
        MinecraftClient client = MinecraftClient.getInstance();
        String name = json.has("name") ? json.get("name").getAsString() : "?";
        switch (type) {
            case "message" -> {
                String from = json.getAsJsonObject("message").get("from").getAsString();
                // No pop-up for the conversation that is open on the phone.
                if (client.currentScreen instanceof ChatScreen chat && chat.peer().equals(from)) {
                    return;
                }
                String text = json.getAsJsonObject("message").get("text").getAsString();
                show(client, MESSAGE, Text.translatable("social.blocksocial.toast.message", name), Text.literal(text));
            }
            case "like" -> show(client, ACTIVITY, Text.translatable("social.blocksocial.toast.like", name), null);
            case "comment" -> show(client, ACTIVITY, Text.translatable("social.blocksocial.toast.comment", name),
                    Text.literal(json.get("text").getAsString()));
            case "follow" -> show(client, ACTIVITY, Text.translatable("social.blocksocial.toast.follow", name), null);
            case "post" -> show(client, ACTIVITY, Text.translatable("social.blocksocial.toast.post", name), null);
            default -> {
            }
        }
    }

    private static void show(MinecraftClient client, SystemToast.Type type, Text title, Text description) {
        SystemToast.show(client.getToastManager(), type, title, description);
        client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value(), 1.6F, 0.5F));
    }
}
