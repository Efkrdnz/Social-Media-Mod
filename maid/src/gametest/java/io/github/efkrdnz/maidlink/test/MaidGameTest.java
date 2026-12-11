package io.github.efkrdnz.maidlink.test;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.init.InitEntities;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.sun.net.httpserver.HttpServer;
import io.github.efkrdnz.maidlink.ai.AiClient;
import io.github.efkrdnz.maidlink.ai.AiException;
import io.github.efkrdnz.maidlink.ai.AiProvider;
import io.github.efkrdnz.maidlink.ai.MaidBrain;
import io.github.efkrdnz.maidlink.server.MaidServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

/** Runs on a real server with Touhou Little Maid: ./gradlew :maid:runGametest */
public class MaidGameTest implements FabricGameTest {
    private static ServerPlayerEntity owner(TestContext ctx, String name) {
        ServerPlayerEntity player = FakePlayer.get(ctx.getWorld(), new GameProfile(UUID.randomUUID(), name));
        BlockPos at = ctx.getAbsolutePos(new BlockPos(1, 2, 1));
        player.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
        return player;
    }

    private static EntityMaid maid(TestContext ctx, ServerPlayerEntity owner) {
        EntityMaid maid = ctx.spawnEntity(InitEntities.MAID, new BlockPos(3, 2, 3));
        maid.setOwnerUuid(owner.getUuid());
        maid.setTamed(true, true);
        if (MaidServer.find(ctx.getWorld().getServer(), maid.getUuid()) == null) {
            throw new AssertionError("Not findable: alive=" + maid.isAlive() + " removed=" + maid.getRemovalReason()
                    + " lookup=" + ctx.getWorld().getEntity(maid.getUuid()) + " health=" + maid.getHealth());
        }
        return maid;
    }

    private static JsonObject id(EntityMaid maid) {
        JsonObject args = new JsonObject();
        args.addProperty("maid", maid.getUuid().toString());
        return args;
    }

    private static boolean hasId(JsonArray array, String id) {
        for (JsonElement e : array) {
            if (e.getAsJsonObject().get("id").getAsString().equals(id)) {
                return true;
            }
        }
        return false;
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void contextKnowsInventoryAndSurroundings(TestContext ctx) {
        MaidServer.forgetCooldowns();
        ServerPlayerEntity player = owner(ctx, "Master");
        EntityMaid maid = maid(ctx, player);
        maid.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        maid.getMaidInv().setStackInSlot(0, new ItemStack(Items.BREAD, 5));
        maid.getMaidInv().setStackInSlot(1, new ItemStack(Items.BREAD, 3));
        maid.getMaidInv().setStackInSlot(2, new ItemStack(Items.DIAMOND, 2));
        ctx.setBlockState(new BlockPos(0, 2, 4), Blocks.CHEST);
        ctx.setBlockState(new BlockPos(0, 1, 0), Blocks.FARMLAND);
        ctx.setBlockState(new BlockPos(0, 2, 0), Blocks.WHEAT.getDefaultState().with(CropBlock.AGE, 7));
        ctx.spawnEntity(EntityType.ZOMBIE, new BlockPos(4, 2, 4)).setAiDisabled(true);
        ctx.spawnEntity(EntityType.COW, new BlockPos(2, 2, 4)).setAiDisabled(true);

        JsonObject s = MaidServer.dispatch(player, "context", id(maid));
        ctx.assertTrue(s.get("live").getAsBoolean(), "Context should be live");
        ctx.assertTrue(hasId(s.getAsJsonArray("hands"), "minecraft:iron_sword"), "Sword in hand missing: " + s.get("hands"));
        int bread = 0;
        for (JsonElement e : s.getAsJsonArray("inventory")) {
            JsonObject o = e.getAsJsonObject();
            if (o.get("id").getAsString().equals("minecraft:bread")) {
                bread = o.get("count").getAsInt();
            }
        }
        ctx.assertTrue(bread == 8, "Bread stacks should merge to 8, got " + bread);
        ctx.assertTrue(hasId(s.getAsJsonArray("inventory"), "minecraft:diamond"), "Diamonds missing");
        JsonObject nearby = s.getAsJsonObject("nearby");
        ctx.assertTrue(hasId(nearby.getAsJsonArray("hostile"), "minecraft:zombie"), "Zombie not seen: " + nearby);
        ctx.assertTrue(hasId(nearby.getAsJsonArray("creatures"), "minecraft:cow"), "Cow not seen: " + nearby);
        ctx.assertTrue(hasId(s.getAsJsonArray("blocks"), "minecraft:chest"), "Chest not seen: " + s.get("blocks"));
        ctx.assertTrue(s.getAsJsonObject("owner").get("sameDim").getAsBoolean(), "Owner should be here");

        // What the model reads mentions all of it in plain words.
        String status = MaidBrain.status(s, System.currentTimeMillis());
        for (String word : new String[]{"Iron Sword", "Bread", "Diamond", "Zombie", "Cow", "Chest"}) {
            ctx.assertTrue(status.contains(word), "Status note lacks " + word + ":\n" + status);
        }
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void sitStandSayAndList(TestContext ctx) {
        MaidServer.forgetCooldowns();
        ServerPlayerEntity player = owner(ctx, "Master2");
        EntityMaid maid = maid(ctx, player);

        JsonObject args = id(maid);
        args.addProperty("action", "sit");
        MaidServer.dispatch(player, "act", args);
        ctx.assertTrue(maid.isMaidInSittingPose(), "She should sit");
        args.addProperty("action", "stand");
        MaidServer.forgetCooldowns();
        MaidServer.dispatch(player, "act", args);
        ctx.assertFalse(maid.isMaidInSittingPose(), "She should stand");

        JsonObject say = id(maid);
        say.addProperty("text", "Hello, Master!");
        ctx.assertTrue(MaidServer.dispatch(player, "say", say).get("shown").getAsBoolean(), "Bubble should show");

        JsonArray maids = MaidServer.dispatch(player, "maids", new JsonObject()).getAsJsonArray("maids");
        ctx.assertTrue(maids.size() >= 1 && hasId(maids, maid.getUuid().toString()), "Maid not listed: " + maids);
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void strangersCannotUseHer(TestContext ctx) {
        MaidServer.forgetCooldowns();
        ServerPlayerEntity player = owner(ctx, "Master3");
        ServerPlayerEntity stranger = owner(ctx, "Stranger");
        EntityMaid maid = maid(ctx, player);
        for (String action : new String[]{"context", "say", "act"}) {
            JsonObject args = id(maid);
            args.addProperty("text", "hi");
            args.addProperty("action", "sit");
            String refusal = "none";
            try {
                MaidServer.dispatch(stranger, action, args);
            } catch (MaidServer.Refused refused) {
                refusal = refused.getMessage();
            }
            ctx.assertTrue(refusal.equals("not_yours"), "Stranger's " + action + " gave: " + refusal);
            MaidServer.forgetCooldowns();
        }
        ctx.assertFalse(maid.isMaidInSittingPose(), "Stranger made her sit");
        ctx.assertTrue(MaidServer.dispatch(stranger, "maids", new JsonObject()).getAsJsonArray("maids").isEmpty(),
                "Stranger sees someone else's maid");
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void replyTagsAreParsed(TestContext ctx) {
        MaidBrain.Reply reply = MaidBrain.parse("Of course, Master! [sit]\n[Status: ignore]");
        ctx.assertTrue(reply.text().equals("Of course, Master!"), "Text was: " + reply.text());
        ctx.assertTrue(reply.actions().equals(List.of("sit")), "Actions were: " + reply.actions());
        ctx.assertTrue(MaidBrain.parse("Just chatting.").actions().isEmpty(), "No tags expected");
        ctx.complete();
    }

    // ---- The three AI formats, against a pretend server on this computer -----------

    private record Fake(HttpServer server, AtomicReference<String> lastBody, AtomicReference<String> lastPath,
                        AtomicReference<String> lastKey) {
        String base() {
            return "http://127.0.0.1:" + server.getAddress().getPort();
        }
    }

    private static Fake fake(int status, String reply) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        AtomicReference<String> body = new AtomicReference<>("");
        AtomicReference<String> path = new AtomicReference<>("");
        AtomicReference<String> key = new AtomicReference<>("");
        server.createContext("/", exchange -> {
            body.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            path.set(exchange.getRequestURI().getPath());
            String k = exchange.getRequestHeaders().getFirst("x-api-key");
            if (k == null) k = exchange.getRequestHeaders().getFirst("x-goog-api-key");
            if (k == null) k = exchange.getRequestHeaders().getFirst("authorization");
            key.set(k == null ? "" : k);
            byte[] bytes = reply.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("content-type", "application/json");
            exchange.sendResponseHeaders(status, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        });
        server.start();
        return new Fake(server, body, path, key);
    }

    private static final List<AiClient.Turn> TURNS = List.of(
            new AiClient.Turn(false, "(dropped: before the first user turn)"),
            new AiClient.Turn(true, "Hi"),
            new AiClient.Turn(true, "What's in your bag?"));

    private static String call(Fake fake, AiProvider provider, String model) throws Exception {
        try {
            return new AiClient(provider, "test-key", model, fake.base()).chat("You are a maid.", TURNS)
                    .get(10, TimeUnit.SECONDS);
        } finally {
            fake.server().stop(0);
        }
    }

    private static String failure(Fake fake, AiProvider provider, String model) {
        try {
            call(fake, provider, model);
            return "none";
        } catch (Exception e) {
            return AiException.of(e).code;
        }
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void claudeFormat(TestContext ctx) throws Exception {
        Fake fake = fake(200, "{\"content\":[{\"type\":\"thinking\",\"thinking\":\"\"},"
                + "{\"type\":\"text\",\"text\":\"Bread and diamonds!\"}],\"stop_reason\":\"end_turn\"}");
        String reply = call(fake, AiProvider.ANTHROPIC, "claude-opus-5-5");
        ctx.assertTrue(reply.equals("Bread and diamonds!"), "Reply was: " + reply);
        ctx.assertTrue(fake.lastPath().get().endsWith("/messages"), "Path was " + fake.lastPath().get());
        ctx.assertTrue(fake.lastKey().get().equals("test-key"), "Key header missing");
        JsonObject body = JsonParser.parseString(fake.lastBody().get()).getAsJsonObject();
        ctx.assertTrue(body.get("system").getAsString().equals("You are a maid."), "System prompt missing");
        JsonArray messages = body.getAsJsonArray("messages");
        ctx.assertTrue(messages.size() == 1, "Turns should merge into one user turn: " + messages);
        ctx.assertTrue(body.getAsJsonObject("output_config").get("effort").getAsString().equals("low"), "Effort missing");
        ctx.assertTrue(body.get("fallbacks").getAsString().equals("default"), "Fallbacks missing");
        ctx.assertFalse(body.has("temperature"), "Temperature must not be sent");

        String refused = failure(fake(200, "{\"content\":[],\"stop_reason\":\"refusal\"}"), AiProvider.ANTHROPIC, "claude-opus-5-5");
        ctx.assertTrue(refused.equals("refused"), "Refusal code was " + refused);
        String badKey = failure(fake(401, "{\"type\":\"error\",\"error\":{\"type\":\"authentication_error\",\"message\":\"invalid x-api-key\"}}"),
                AiProvider.ANTHROPIC, "claude-opus-5-5");
        ctx.assertTrue(badKey.equals("bad_key"), "401 code was " + badKey);
        String busy = failure(fake(529, "{\"type\":\"error\",\"error\":{\"type\":\"overloaded_error\",\"message\":\"Overloaded\"}}"),
                AiProvider.ANTHROPIC, "claude-opus-5-5");
        ctx.assertTrue(busy.equals("overloaded"), "529 code was " + busy);
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void geminiFormat(TestContext ctx) throws Exception {
        Fake fake = fake(200, "{\"candidates\":[{\"content\":{\"role\":\"model\",\"parts\":["
                + "{\"text\":\"thinking...\",\"thought\":true},{\"text\":\"Some bread.\"}]}}]}");
        String reply = call(fake, AiProvider.GEMINI, "gemini-flash-latest");
        ctx.assertTrue(reply.equals("Some bread."), "Reply was: " + reply);
        ctx.assertTrue(fake.lastPath().get().endsWith("/models/gemini-flash-latest:generateContent"), "Path was " + fake.lastPath().get());
        JsonObject body = JsonParser.parseString(fake.lastBody().get()).getAsJsonObject();
        ctx.assertTrue(body.has("systemInstruction"), "systemInstruction missing");
        String noModel = failure(fake(404, "{\"error\":{\"code\":404,\"message\":\"models/x is not found\"}}"), AiProvider.GEMINI, "x");
        ctx.assertTrue(noModel.equals("bad_model"), "404 code was " + noModel);
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void openAiFormat(TestContext ctx) throws Exception {
        Fake fake = fake(200, "{\"choices\":[{\"message\":{\"role\":\"assistant\",\"content\":\"Bread, Master.\"}}]}");
        String reply = call(fake, AiProvider.OPENAI, "gpt-5-mini");
        ctx.assertTrue(reply.equals("Bread, Master."), "Reply was: " + reply);
        ctx.assertTrue(fake.lastPath().get().endsWith("/chat/completions"), "Path was " + fake.lastPath().get());
        ctx.assertTrue(fake.lastKey().get().equals("Bearer test-key"), "Bearer missing: " + fake.lastKey().get());
        JsonObject body = JsonParser.parseString(fake.lastBody().get()).getAsJsonObject();
        ctx.assertTrue(body.getAsJsonArray("messages").get(0).getAsJsonObject().get("role").getAsString().equals("system"),
                "System message first");
        String limited = failure(fake(429, "{\"error\":{\"message\":\"Rate limit\"}}"), AiProvider.OPENAI, "gpt-5-mini");
        ctx.assertTrue(limited.equals("rate_limited"), "429 code was " + limited);
        ctx.assertTrue(AiClient.pick(AiProvider.OPENAI, List.of("text-embedding-3", "gpt-5-mini", "dall-e-3")).equals("gpt-5-mini"),
                "Picked the wrong model");
        ctx.assertTrue(AiClient.pick(AiProvider.ANTHROPIC, List.of("claude-haiku-5-5", "claude-opus-5-5")).equals("claude-opus-5-5"),
                "Picked the wrong Claude");
        ctx.complete();
    }
}
