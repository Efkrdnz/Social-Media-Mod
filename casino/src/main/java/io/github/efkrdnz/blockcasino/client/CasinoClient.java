package io.github.efkrdnz.blockcasino.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.efkrdnz.blockcasino.BlockCasino;
import io.github.efkrdnz.blockcasino.net.CasinoPayloads;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;

/** The phone's line to the casino on the server: requests and their answers. */
public final class CasinoClient {
    public static final Identifier APP = BlockCasino.id("casino");
    private static final long TIMEOUT_MS = 15_000;

    private static final Map<Integer, Pending> pending = new HashMap<>();
    private static int nextRequestId = 1;

    private record Pending(CompletableFuture<JsonObject> future, long sentAt) {
    }

    private CasinoClient() {
    }

    static void init() {
        ClientPlayNetworking.registerGlobalReceiver(CasinoPayloads.Response.ID, (payload, context) -> onResponse(payload));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(CasinoClient::reset));
        ClientTickEvents.END_CLIENT_TICK.register(client -> expireRequests());
    }

    /** False on servers without BlockCasino, or when not in a world. */
    public static boolean available() {
        return MinecraftClient.getInstance().getNetworkHandler() != null
                && ClientPlayNetworking.canSend(CasinoPayloads.Request.ID);
    }

    public static CompletableFuture<JsonObject> request(String action, JsonObject args) {
        CompletableFuture<JsonObject> future = new CompletableFuture<>();
        if (!available()) {
            future.completeExceptionally(new CasinoException("unavailable"));
            return future;
        }
        int id = nextRequestId++;
        pending.put(id, new Pending(future, System.currentTimeMillis()));
        ClientPlayNetworking.send(new CasinoPayloads.Request(id, action, args.toString()));
        return future;
    }

    private static void onResponse(CasinoPayloads.Response response) {
        Pending request = pending.remove(response.requestId());
        if (request == null) {
            return;
        }
        JsonObject json;
        try {
            json = JsonParser.parseString(response.json()).getAsJsonObject();
        } catch (RuntimeException e) {
            request.future().completeExceptionally(new CasinoException("bad_response"));
            return;
        }
        if (response.ok()) {
            request.future().complete(json);
        } else {
            String key = json.has("error") ? json.get("error").getAsString() : "server_error";
            request.future().completeExceptionally(new CasinoException(key));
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
                request.future().completeExceptionally(new CasinoException("timeout"));
            }
        }
    }

    private static void reset() {
        for (Pending request : pending.values()) {
            request.future().completeExceptionally(new CasinoException("unavailable"));
        }
        pending.clear();
    }
}
