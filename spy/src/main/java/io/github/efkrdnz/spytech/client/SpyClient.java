package io.github.efkrdnz.spytech.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.efkrdnz.blocktech.TechHooks;
import io.github.efkrdnz.blockphone.client.api.PhoneNotifications;
import io.github.efkrdnz.spytech.SpyTech;
import io.github.efkrdnz.spytech.net.SpyPayloads;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** GhostNet's line to the server: requests, and the events that arrive unasked. */
public final class SpyClient {
    public static final Identifier APP = SpyTech.id("ghostnet");
    private static final long TIMEOUT_MS = 15_000;

    private static final Map<Integer, Pending> pending = new HashMap<>();
    private static int nextRequestId = 1;
    /** Cameras that are jammed right now, by device id. */
    private static final Set<String> jammed = new HashSet<>();
    /** Log lines and lost bugs not looked at yet, for the app's badge. */
    private static int unseen;

    /** Someone is hacking this player's phone right now. */
    public record Intrusion(String who, long startedAt, int ticks, boolean firewall) {
    }

    private static Intrusion intrusion;
    private static long intrusionEndedAt;

    private record Pending(CompletableFuture<JsonObject> future, long sentAt) {
    }

    private SpyClient() {
    }

    static void init() {
        ClientPlayNetworking.registerGlobalReceiver(SpyPayloads.Response.ID, (payload, context) -> onResponse(payload));
        ClientPlayNetworking.registerGlobalReceiver(SpyPayloads.Event.ID, (payload, context) -> onEvent(payload));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(SpyClient::reset));
        ClientTickEvents.END_CLIENT_TICK.register(client -> expireRequests());
        TechHooks.feedJammed = jammed::contains;
    }

    /** False on servers without Spy Tech, or when not in a world. */
    public static boolean available() {
        return MinecraftClient.getInstance().getNetworkHandler() != null
                && ClientPlayNetworking.canSend(SpyPayloads.Request.ID);
    }

    public static int unseen() {
        return unseen;
    }

    public static void seen() {
        unseen = 0;
    }

    public static Intrusion intrusion() {
        return intrusion;
    }

    public static long intrusionEndedAt() {
        return intrusionEndedAt;
    }

    public static CompletableFuture<JsonObject> request(String action, JsonObject args) {
        CompletableFuture<JsonObject> future = new CompletableFuture<>();
        if (!available()) {
            future.completeExceptionally(new SpyException("unavailable"));
            return future;
        }
        int id = nextRequestId++;
        pending.put(id, new Pending(future, System.currentTimeMillis()));
        ClientPlayNetworking.send(new SpyPayloads.Request(id, action, args.toString()));
        return future;
    }

    private static void onResponse(SpyPayloads.Response response) {
        Pending request = pending.remove(response.requestId());
        if (request == null) {
            return;
        }
        JsonObject json;
        try {
            json = JsonParser.parseString(response.json()).getAsJsonObject();
        } catch (RuntimeException e) {
            request.future().completeExceptionally(new SpyException("bad_response"));
            return;
        }
        if (response.ok()) {
            request.future().complete(json);
        } else {
            request.future().completeExceptionally(new SpyException(json.has("error") ? json.get("error").getAsString() : "server_error"));
        }
    }

    private static void onEvent(SpyPayloads.Event event) {
        JsonObject json;
        try {
            json = JsonParser.parseString(event.json()).getAsJsonObject();
        } catch (RuntimeException e) {
            SpyTech.LOGGER.warn("Bad GhostNet event {}", event.type());
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        switch (event.type()) {
            case "hack_start" -> HackMode.started(json);
            case "hack_done" -> HackMode.done(json);
            case "hack_failed" -> HackMode.failed(json);
            case "jams" -> {
                jammed.clear();
                for (JsonElement id : json.getAsJsonArray("ids")) {
                    jammed.add(id.getAsString());
                }
            }
            case "intrusion" -> {
                intrusion = new Intrusion(json.get("who").getAsString(), System.currentTimeMillis(),
                        json.get("ticks").getAsInt(), json.get("firewall").getAsBoolean());
                unseen++;
                client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.BLOCK_NOTE_BLOCK_DIDGERIDOO.value(), 0.6f, 1f));
            }
            case "intrusion_end" -> {
                if (intrusion != null) {
                    intrusionEndedAt = System.currentTimeMillis();
                }
                intrusion = null;
            }
            case "ring" -> PhoneNotifications.post(APP, Text.translatable("spytech.ring.title"),
                    Text.translatable("spytech.ring.message"));
            case "bug_lost" -> {
                unseen++;
                Tracking.stop(null);
                PhoneNotifications.post(APP, Text.translatable("spytech.bug_lost.title"),
                        Text.translatable("spytech.bug_lost.message", json.get("name").getAsString()));
            }
            case "device_hacked" -> {
                unseen++;
                PhoneNotifications.post(APP, Text.translatable("spytech.device_hacked.title"),
                        Text.translatable("spytech.device_hacked." + json.get("what").getAsString(), json.get("name").getAsString()));
            }
            default -> {
            }
        }
    }

    private static void expireRequests() {
        if (pending.isEmpty()) {
            return;
        }
        long now = System.currentTimeMillis();
        Iterator<Pending> it = pending.values().iterator();
        while (it.hasNext()) {
            Pending request = it.next();
            if (now - request.sentAt() > TIMEOUT_MS) {
                it.remove();
                request.future().completeExceptionally(new SpyException("timeout"));
            }
        }
    }

    private static void reset() {
        for (Pending request : pending.values()) {
            request.future().completeExceptionally(new SpyException("unavailable"));
        }
        pending.clear();
        jammed.clear();
        unseen = 0;
        intrusion = null;
        HackMode.off();
        Tracking.stop(null);
    }
}
