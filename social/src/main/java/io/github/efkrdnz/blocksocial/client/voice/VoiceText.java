package io.github.efkrdnz.blocksocial.client.voice;

import com.google.gson.JsonObject;
import net.minecraft.text.Text;

/** How voice messages are written where there is only room for text. */
public final class VoiceText {
    private VoiceText() {
    }

    public static boolean isVoice(JsonObject message) {
        return message.has("voiceMs") && message.get("voiceMs").getAsInt() > 0;
    }

    /** "0:07", "1:00". */
    public static String time(int millis) {
        int s = Math.max(0, Math.round(millis / 1000F));
        return s / 60 + ":" + String.format("%02d", s % 60);
    }

    /** The message's text, or "Voice message (0:07)". */
    public static String preview(JsonObject message) {
        if (isVoice(message)) {
            return Text.translatable("messages.blocksocial.voice.preview", time(message.get("voiceMs").getAsInt())).getString();
        }
        return message.get("text").getAsString();
    }
}
