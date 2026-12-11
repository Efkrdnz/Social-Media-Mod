package io.github.efkrdnz.maidlink.client.messages;

import io.github.efkrdnz.blocksocial.client.api.PhoneCalls;
import io.github.efkrdnz.blocksocial.client.voice.VoicePlayer;
import io.github.efkrdnz.blocksocial.client.voice.VoiceRecorder;
import io.github.efkrdnz.maidlink.MaidLink;
import io.github.efkrdnz.maidlink.ai.AiException;
import io.github.efkrdnz.maidlink.ai.AiSettings;
import io.github.efkrdnz.maidlink.ai.SpeechClient;
import io.github.efkrdnz.maidlink.ai.SpeechGate;
import io.github.efkrdnz.maidlink.client.MaidChats;
import java.util.Arrays;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

/**
 * Talking with a maid on a call, out loud. While she listens, the microphone is open; when you
 * stop talking, what you said is written out and sent to her, as if you'd typed it. Her
 * replies are spoken in a voice of her own. It takes turns, as on a walkie-talkie: she doesn't
 * listen while she's thinking or speaking, so she won't hear herself through your speakers.
 *
 * <p>All of it goes from your computer to the AI service with your own key, like her chat.
 */
public final class MaidVoice {
    /** The voice player's id for her speech. */
    private static final String VOICE_ID = "maidlink:voice";
    /** After a failure, wait this long before listening again. */
    private static final long RETRY_MS = 4000;
    /** Restart the recording after this long without speech, so it never fills up. */
    private static final long IDLE_RESTART_MS = 12_000;

    @Nullable
    private static String peer;
    @Nullable
    private static VoiceRecorder recorder;
    private static final SpeechGate gate = new SpeechGate();
    private static boolean noMicrophone;
    private static boolean transcribing;
    /** Her reply being turned into speech: its text, until it starts playing. */
    @Nullable
    private static String preparing;
    /** The last reply handled, by its time. */
    private static long handledReplyAt;
    @Nullable
    private static short[] playing;
    @Nullable
    private static Text problem;
    private static long quietUntil;
    /** Bumped on every call, so late answers from an old one are ignored. */
    private static int generation;

    private MaidVoice() {
    }

    /** Whether you can talk to maids out loud: a Gemini or OpenAI key, and voice not off. */
    public static boolean available() {
        return AiSettings.get().speechProvider() != null;
    }

    /** Whether she hears you on the call with {@code peer}. */
    public static boolean hears(String peer) {
        return available() && !noMicrophone;
    }

    /** True while you're talking to her. */
    public static boolean listening(String callPeer) {
        return callPeer.equals(peer) && gate.talking();
    }

    /** True while what you said is being written out. */
    public static boolean transcribing(String callPeer) {
        return callPeer.equals(peer) && transcribing;
    }

    /** True while her answer is being turned into speech: its subtitle waits for her voice. */
    public static boolean preparing(String callPeer) {
        return callPeer.equals(peer) && preparing != null;
    }

    /** True while her voice is playing. */
    public static boolean speaking(String callPeer) {
        return callPeer.equals(peer) && playing != null;
    }

    /** What went wrong with her ears or voice, if anything: shown as a subtitle. */
    @Nullable
    public static Text problem(String callPeer) {
        return callPeer.equals(peer) ? problem : null;
    }

    /** 0 to 1: how loud she is right now. */
    public static float level(String callPeer) {
        short[] pcm = playing;
        if (!callPeer.equals(peer) || pcm == null) {
            return 0;
        }
        float at = VoicePlayer.progress(VOICE_ID);
        if (at < 0) {
            return 0;
        }
        int middle = (int) (at * pcm.length);
        int peak = 0;
        for (int i = Math.max(0, middle - 800); i < Math.min(pcm.length, middle + 800); i++) {
            peak = Math.max(peak, Math.abs(pcm[i]));
        }
        return Math.min(1F, peak / 16000F);
    }

    /** The call with {@code callPeer} was answered. */
    static void start(String callPeer, long since) {
        stop();
        peer = callPeer;
        generation++;
        handledReplyAt = since;
        noMicrophone = false;
    }

    /** The call is over. */
    static void stop() {
        if (recorder != null) {
            recorder.cancel();
            recorder = null;
        }
        if (playing != null || preparing != null) {
            VoicePlayer.stop();
        }
        gate.reset();
        peer = null;
        transcribing = false;
        preparing = null;
        playing = null;
        problem = null;
        generation++;
    }

    /** Every client tick while a call with a maid is on. */
    static void tick(MaidChats.Conversation chat) {
        String callPeer = peer;
        if (callPeer == null) {
            return;
        }
        SpeechClient speech = SpeechClient.of(AiSettings.get());
        if (speech == null) {
            closeMicrophone();
            return;
        }
        speakNewReply(chat, speech, callPeer);
        if (playing != null && !VoicePlayer.isPlaying(VOICE_ID)) {
            playing = null;
        }
        boolean listen = !PhoneCalls.muted() && !noMicrophone && !transcribing && preparing == null && playing == null
                && !chat.waiting && System.currentTimeMillis() >= quietUntil;
        if (!listen) {
            closeMicrophone();
            return;
        }
        if (recorder == null) {
            recorder = VoiceRecorder.start();
            gate.reset();
            if (recorder == null) {
                noMicrophone = true;
                problem = Text.translatable("maidlink.voice.no_mic");
                return;
            }
        }
        long at = recorder.millis();
        switch (gate.feed(recorder.level(), at)) {
            case STARTED -> problem = null;
            case ENDED -> {
                short[] all = recorder.stop();
                recorder = null;
                int from = (int) Math.min(all.length, gate.from() * SpeechClient.RATE / 1000);
                int to = (int) Math.min(all.length, gate.to() * SpeechClient.RATE / 1000);
                if (to - from > SpeechClient.RATE / 4) {
                    send(chat, speech, callPeer, Arrays.copyOfRange(all, from, to));
                }
            }
            case DROPPED -> {
                recorder.cancel();
                recorder = null;
            }
            case NONE -> {
                if (!gate.talking() && (at > IDLE_RESTART_MS || recorder.full())) {
                    recorder.cancel();
                    recorder = null;
                }
            }
        }
    }

    /** For the demo, which has no microphone: as if you had just said {@code pcm}. */
    public static void demoSaid(short[] pcm) {
        String callPeer = peer;
        SpeechClient speech = SpeechClient.of(AiSettings.get());
        if (callPeer != null && speech != null) {
            closeMicrophone();
            send(MaidChats.get(callPeer.substring(MaidPhoneCalls.PREFIX.length()), ""), speech, callPeer, pcm);
        }
    }

    private static void closeMicrophone() {
        if (recorder != null) {
            recorder.cancel();
            recorder = null;
        }
        gate.reset();
    }

    /** What you said, written out, then sent to her. */
    private static void send(MaidChats.Conversation chat, SpeechClient speech, String callPeer, short[] pcm) {
        transcribing = true;
        int asked = generation;
        MinecraftClient client = MinecraftClient.getInstance();
        speech.transcribe(pcm).whenComplete((text, error) -> client.execute(() -> {
            if (asked != generation) {
                return;
            }
            transcribing = false;
            if (error != null) {
                failed("maidlink.voice.ears_failed", error);
                return;
            }
            String said = SpeechClient.cleanTranscript(text);
            if (!said.isEmpty() && PhoneCalls.talkingWith(callPeer)) {
                MaidChats.send(chat, said, true);
            }
        }));
    }

    /** Speaks her newest reply, once. */
    private static void speakNewReply(MaidChats.Conversation chat, SpeechClient speech, String callPeer) {
        if (chat.lastReplyAt <= handledReplyAt || chat.lastReply.isBlank()) {
            return;
        }
        handledReplyAt = chat.lastReplyAt;
        String text = chat.lastReply;
        String words = SpeechClient.sayable(text);
        if (words.isEmpty()) {
            return;
        }
        preparing = text;
        int asked = generation;
        MinecraftClient client = MinecraftClient.getInstance();
        speech.speak(words, speech.voiceFor(callPeer.substring(MaidPhoneCalls.PREFIX.length())))
                .whenComplete((pcm, error) -> client.execute(() -> {
                    if (asked != generation) {
                        return;
                    }
                    preparing = null;
                    if (error != null) {
                        failed("maidlink.voice.voice_failed", error);
                        return;
                    }
                    if (pcm.length == 0 || !PhoneCalls.talkingWith(callPeer)) {
                        return;
                    }
                    // Her reply's subtitle shows from now, as she starts to speak.
                    chat.lastReplyAt = System.currentTimeMillis();
                    handledReplyAt = chat.lastReplyAt;
                    playing = pcm;
                    VoicePlayer.play(VOICE_ID, pcm);
                }));
    }

    private static void failed(String key, Throwable error) {
        AiException e = AiException.of(error);
        MaidLink.LOGGER.warn("MaidLink speech request failed: {}", e.getMessage());
        problem = Text.translatable(key, Text.translatable("maidlink.error.ai." + e.code));
        quietUntil = System.currentTimeMillis() + RETRY_MS;
    }
}
