package io.github.efkrdnz.spytech.test;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import io.github.efkrdnz.blocktech.TechHooks;
import io.github.efkrdnz.blocktech.block.Devices;
import io.github.efkrdnz.blocktech.block.PrinterBlock;
import io.github.efkrdnz.blocktech.block.PrinterBlockEntity;
import io.github.efkrdnz.blocktech.block.SecurityCameraBlock;
import io.github.efkrdnz.blocktech.block.SecurityCameraBlockEntity;
import io.github.efkrdnz.blocktech.block.TechBlocks;
import io.github.efkrdnz.blocktech.server.TechData;
import io.github.efkrdnz.blocktech.server.TechServer;
import io.github.efkrdnz.blockphone.item.PhoneItems;
import io.github.efkrdnz.spytech.item.SpyItems;
import io.github.efkrdnz.spytech.server.Hacks;
import io.github.efkrdnz.spytech.server.Jailbreak;
import io.github.efkrdnz.spytech.server.SpyConfig;
import io.github.efkrdnz.spytech.server.SpyData;
import io.github.efkrdnz.spytech.server.SpyServer;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** Runs on a real server: ./gradlew :spy:runGametest */
public class SpyGameTest implements FabricGameTest {
    /** Short hacks, so the tests don't wait long. */
    private static void fastConfig() {
        SpyConfig config = new SpyConfig();
        config.bugSeconds = 0.5;
        config.hijackSeconds = 0.5;
        config.jamSeconds = 0.5;
        config.junkSeconds = 0.5;
        config.scanCooldownSeconds = 0;
        config.strikeWarningSeconds = 0.05;
        config.strikeMinRadius = 1;
        config.overloadSeconds = 0.5;
        config.fuseSeconds = 0.25;
        config.phoneFuseSeconds = 0.25;
        config.overloadBreaksBlocks = false;
        SpyConfig.set(config);
    }

    /** A made-up player standing on this block of the test area, looking along +z. */
    private static FakePlayer player(TestContext ctx, String name, BlockPos relative) {
        FakePlayer player = FakePlayer.get(ctx.getWorld(), new GameProfile(UUID.randomUUID(), name));
        Vec3d at = Vec3d.ofBottomCenter(ctx.getAbsolutePos(relative));
        player.refreshPositionAndAngles(at.x, at.y, at.z, 0, 0);
        SpyServer.addTestPlayer(player);
        SpyServer.forgetCooldowns(player.getUuid());
        // Most tests are about hacking, so their players start with a jailbroken phone.
        SpyData.get(ctx.getWorld().getServer()).jailbroken.add(player.getUuid());
        return player;
    }

    private static void give(ServerPlayerEntity player, net.minecraft.item.Item item) {
        player.getInventory().insertStack(new ItemStack(item));
    }

    private static String refusal(Runnable action) {
        try {
            action.run();
            return "none";
        } catch (SpyServer.Refused | TechServer.Refused e) {
            return e.getMessage();
        }
    }

    private static JsonObject hack(ServerPlayerEntity hacker, String kind, String id, String action) {
        SpyServer.forgetCooldowns(hacker.getUuid());
        JsonObject args = new JsonObject();
        args.addProperty("kind", kind);
        args.addProperty("id", id);
        args.addProperty("action", action);
        return SpyServer.dispatch(hacker, "hack", args);
    }

    private static String strike(ServerPlayerEntity caller, int x, int z, int radius) {
        return refusal(() -> {
            SpyServer.forgetCooldowns(caller.getUuid());
            JsonObject args = new JsonObject();
            args.addProperty("x", x);
            args.addProperty("z", z);
            args.addProperty("radius", radius);
            SpyServer.dispatch(caller, "strike", args);
        });
    }

    private static String cameraId(TestContext ctx, BlockPos relative, ServerPlayerEntity owner) {
        ctx.setBlockState(relative, TechBlocks.SECURITY_CAMERA.getDefaultState().with(SecurityCameraBlock.FACING, Direction.DOWN));
        BlockPos pos = ctx.getAbsolutePos(relative);
        Devices.claim(ctx.getWorld(), pos, owner.getUuid(), TechData.Type.CAMERA);
        return TechData.id(ctx.getWorld().getRegistryKey(), pos);
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void bugNeedsChip(TestContext ctx) {
        fastConfig();
        FakePlayer hacker = player(ctx, "Hacker", new BlockPos(1, 1, 1));
        FakePlayer victim = player(ctx, "Victim", new BlockPos(1, 1, 5));
        String refused = refusal(() -> hack(hacker, "player", victim.getUuidAsString(), "bug"));
        ctx.assertTrue(refused.equals("no_chip"), "hacking without a chip was " + refused);
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void jailbreakUnlocksGhostNet(TestContext ctx) {
        fastConfig();
        FakePlayer hacker = player(ctx, "Hacker", new BlockPos(1, 1, 1));
        FakePlayer victim = player(ctx, "Victim", new BlockPos(1, 1, 5));
        SpyData.get(ctx.getWorld().getServer()).jailbroken.remove(hacker.getUuid());
        give(hacker, SpyItems.GHOSTNET_CHIP);
        // A chip alone isn't enough, but your own phone's defences always work.
        String refused = refusal(() -> hack(hacker, "player", victim.getUuidAsString(), "bug"));
        ctx.assertTrue(refused.equals("no_jailbreak"), "hacking without a jailbreak was " + refused);
        refused = refusal(() -> SpyServer.dispatch(hacker, "bugs", new JsonObject()));
        ctx.assertTrue(refused.equals("no_jailbreak"), "listing bugs without a jailbreak was " + refused);
        SpyServer.dispatch(hacker, "phone_scan", new JsonObject());
        SpyServer.dispatch(hacker, "log", new JsonObject());
        // No phone to jailbreak: nothing happens and the chip stays.
        ItemStack chip = hacker.getInventory().getStack(hacker.getInventory().getSlotWithStack(new ItemStack(SpyItems.GHOSTNET_CHIP)));
        Jailbreak.use(hacker, chip);
        ctx.assertFalse(Jailbreak.has(hacker), "jailbroken without a phone");
        ctx.assertTrue(chip.getCount() == 1, "chip used up without a phone");
        // With a phone: jailbroken, and the chip is used up.
        give(hacker, io.github.efkrdnz.blockphone.item.PhoneItems.PHONE);
        Jailbreak.use(hacker, chip);
        ctx.assertTrue(Jailbreak.has(hacker), "not jailbroken with a phone");
        ctx.assertTrue(chip.isEmpty(), "chip not used up");
        // Hacking now needs another chip in the inventory.
        refused = refusal(() -> hack(hacker, "player", victim.getUuidAsString(), "bug"));
        ctx.assertTrue(refused.equals("no_chip"), "hacking without a second chip was " + refused);
        // Servers can turn the jailbreak off: then everyone has GhostNet.
        SpyData.get(ctx.getWorld().getServer()).jailbroken.remove(hacker.getUuid());
        SpyConfig.get().requireJailbreak = false;
        ctx.assertTrue(Jailbreak.has(hacker), "jailbreak still needed with requireJailbreak off");
        SpyConfig.get().requireJailbreak = true;
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void starterPhoneOnlyOnce(TestContext ctx) {
        FakePlayer newcomer = player(ctx, "Newcomer", new BlockPos(1, 1, 1));
        ctx.assertTrue(io.github.efkrdnz.blockphone.item.StarterPhone.give(newcomer), "no starter phone");
        ctx.assertTrue(SpyItems.carries(newcomer, io.github.efkrdnz.blockphone.item.PhoneItems.PHONE), "phone not in the inventory");
        newcomer.getInventory().clear();
        ctx.assertFalse(io.github.efkrdnz.blockphone.item.StarterPhone.give(newcomer), "a second starter phone");
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void bugIsPlantedAfterTheHack(TestContext ctx) {
        fastConfig();
        FakePlayer hacker = player(ctx, "Hacker", new BlockPos(1, 1, 1));
        FakePlayer victim = player(ctx, "Victim", new BlockPos(1, 1, 5));
        give(hacker, SpyItems.GHOSTNET_CHIP);
        int ticks = hack(hacker, "player", victim.getUuidAsString(), "bug").get("ticks").getAsInt();
        SpyData data = SpyData.get(ctx.getWorld().getServer());
        ctx.assertFalse(data.bugged(hacker.getUuid(), victim.getUuid()), "bugged before the hack finished");
        ctx.runAtTick(ticks + 3, () -> {
            ctx.assertTrue(data.bugged(hacker.getUuid(), victim.getUuid()), "no bug after the hack");
            // Now the bug works: the hacker can find the victim, and nobody else can.
            SpyServer.forgetCooldowns(hacker.getUuid());
            JsonObject args = new JsonObject();
            args.addProperty("id", victim.getUuidAsString());
            JsonObject found = SpyServer.dispatch(hacker, "locate", args);
            ctx.assertTrue(Math.abs(found.get("z").getAsDouble() - victim.getZ()) < 0.01, "located in the wrong place");
            FakePlayer stranger = player(ctx, "Stranger", new BlockPos(2, 1, 1));
            String refused = refusal(() -> SpyServer.dispatch(stranger, "locate", args));
            ctx.assertTrue(refused.equals("not_bugged"), "a stranger locating the victim was " + refused);
            ctx.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void wallsBlockHacks(TestContext ctx) {
        fastConfig();
        FakePlayer hacker = player(ctx, "Hacker", new BlockPos(1, 1, 1));
        FakePlayer victim = player(ctx, "Victim", new BlockPos(1, 1, 5));
        give(hacker, SpyItems.GHOSTNET_CHIP);
        for (int x = 0; x < 3; x++) {
            for (int y = 1; y < 4; y++) {
                ctx.setBlockState(new BlockPos(x, y, 3), Blocks.STONE.getDefaultState());
            }
        }
        String refused = refusal(() -> hack(hacker, "player", victim.getUuidAsString(), "bug"));
        ctx.assertTrue(refused.equals("no_sight"), "hacking through a wall was " + refused);
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void walkingAwayCutsTheHack(TestContext ctx) {
        fastConfig();
        FakePlayer hacker = player(ctx, "Hacker", new BlockPos(1, 1, 1));
        FakePlayer victim = player(ctx, "Victim", new BlockPos(1, 1, 5));
        give(hacker, SpyItems.GHOSTNET_CHIP);
        int ticks = hack(hacker, "player", victim.getUuidAsString(), "bug").get("ticks").getAsInt();
        ctx.runAtTick(2, () -> victim.refreshPositionAndAngles(victim.getX(), victim.getY(), victim.getZ() + 60, 0, 0));
        ctx.runAtTick(ticks + 5, () -> {
            ctx.assertFalse(SpyData.get(ctx.getWorld().getServer()).bugged(hacker.getUuid(), victim.getUuid()),
                    "bugged although the victim got away");
            ctx.assertTrue(Hacks.job(hacker.getUuid()) == null, "the hack is still running");
            ctx.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void firewallSlowsAndNames(TestContext ctx) {
        fastConfig();
        FakePlayer hacker = player(ctx, "Hacker", new BlockPos(1, 1, 1));
        FakePlayer victim = player(ctx, "Victim", new BlockPos(1, 1, 5));
        give(hacker, SpyItems.GHOSTNET_CHIP);
        give(victim, SpyItems.FIREWALL_CHIP);
        JsonObject started = hack(hacker, "player", victim.getUuidAsString(), "bug");
        SpyConfig config = SpyConfig.get();
        ctx.assertTrue(started.get("firewall").getAsBoolean(), "the firewall wasn't noticed");
        ctx.assertTrue(started.get("ticks").getAsInt() == config.ticks(config.bugSeconds * config.firewallSlowdown),
                "the firewall didn't slow the hack: " + started.get("ticks"));
        SpyData.LogEntry entry = SpyData.get(ctx.getWorld().getServer()).log(victim.getUuid()).getFirst();
        ctx.assertTrue(entry.kind().equals("intrusion") && entry.who().equals("Hacker"), "the log doesn't name the hacker");
        Hacks.cancel(ctx.getWorld().getServer(), hacker.getUuid());
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void phoneScanRemovesBugs(TestContext ctx) {
        fastConfig();
        FakePlayer hacker = player(ctx, "Hacker", new BlockPos(1, 1, 1));
        FakePlayer victim = player(ctx, "Victim", new BlockPos(1, 1, 5));
        SpyData data = SpyData.get(ctx.getWorld().getServer());
        data.addBug(hacker.getUuid(), victim.getUuid());
        JsonObject result = SpyServer.dispatch(victim, "phone_scan", new JsonObject());
        ctx.assertTrue(result.get("removed").getAsInt() == 1, "the scan didn't find the bug");
        ctx.assertTrue(result.getAsJsonArray("by").get(0).getAsString().isEmpty(), "named the hacker without a firewall");
        ctx.assertFalse(data.bugged(hacker.getUuid(), victim.getUuid()), "the bug is still there");
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void hijackedCameraCanBeTurned(TestContext ctx) {
        fastConfig();
        FakePlayer owner = player(ctx, "Owner", new BlockPos(0, 1, 0));
        FakePlayer hacker = player(ctx, "Hacker", new BlockPos(1, 1, 1));
        give(hacker, SpyItems.GHOSTNET_CHIP);
        String camera = cameraId(ctx, new BlockPos(1, 4, 5), owner);
        JsonObject aim = new JsonObject();
        aim.addProperty("id", camera);
        aim.addProperty("yaw", 90);
        aim.addProperty("pitch", 60);
        String before = refusal(() -> TechServer.dispatch(hacker, "aim", aim));
        ctx.assertTrue(before.equals("not_found"), "turning someone else's camera was " + before);
        int ticks = hack(hacker, "camera", camera, "hijack").get("ticks").getAsInt();
        ctx.runAtTick(ticks + 3, () -> {
            ctx.assertTrue(Hacks.hasAccess(hacker.getUuid(), camera), "no access after the hijack");
            TechServer.forgetCooldowns(hacker.getUuid());
            JsonObject turned = TechServer.dispatch(hacker, "aim", aim);
            ctx.assertTrue(turned.has("yaw"), "the hijacker couldn't turn the camera");
            ctx.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void jammedCameraSendsNoAlerts(TestContext ctx) {
        fastConfig();
        FakePlayer owner = player(ctx, "Owner", new BlockPos(0, 1, 0));
        FakePlayer hacker = player(ctx, "Hacker", new BlockPos(1, 1, 1));
        give(hacker, SpyItems.GHOSTNET_CHIP);
        String camera = cameraId(ctx, new BlockPos(1, 4, 5), owner);
        ctx.assertFalse(TechHooks.alertsMuted.test(camera), "muted before the jam");
        int ticks = hack(hacker, "camera", camera, "jam").get("ticks").getAsInt();
        ctx.runAtTick(ticks + 3, () -> {
            ctx.assertTrue(TechHooks.alertsMuted.test(camera), "the jam didn't mute the camera");
            ctx.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void hackedPrinterPrintsJunk(TestContext ctx) {
        fastConfig();
        FakePlayer owner = player(ctx, "Owner", new BlockPos(0, 1, 0));
        FakePlayer hacker = player(ctx, "Hacker", new BlockPos(1, 1, 1));
        give(hacker, SpyItems.GHOSTNET_CHIP);
        BlockPos relative = new BlockPos(1, 1, 5);
        ctx.setBlockState(relative, TechBlocks.PRINTER.getDefaultState().with(PrinterBlock.FACING, Direction.NORTH));
        BlockPos pos = ctx.getAbsolutePos(relative);
        Devices.claim(ctx.getWorld(), pos, owner.getUuid(), TechData.Type.PRINTER);
        PrinterBlockEntity printer = (PrinterBlockEntity) ctx.getWorld().getBlockEntity(pos);
        printer.addPaper(2);
        printer.addInk(2);
        int paper = printer.paper();
        String id = TechData.id(ctx.getWorld().getRegistryKey(), pos);
        int ticks = hack(hacker, "printer", id, "junk").get("ticks").getAsInt();
        ctx.runAtTick(ticks + 3, () -> {
            ctx.assertTrue(printer.paper() == paper - 1, "no paper was used");
            boolean map = !ctx.getWorld().getEntitiesByClass(ItemEntity.class, new Box(pos).expand(3),
                    item -> item.getStack().isOf(Items.FILLED_MAP)).isEmpty();
            ctx.assertTrue(map, "no junk page came out");
            ctx.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void yourOwnDevicesCantBeHacked(TestContext ctx) {
        fastConfig();
        FakePlayer owner = player(ctx, "Owner", new BlockPos(1, 1, 1));
        give(owner, SpyItems.GHOSTNET_CHIP);
        String camera = cameraId(ctx, new BlockPos(1, 4, 5), owner);
        String refused = refusal(() -> hack(owner, "camera", camera, "hijack"));
        ctx.assertTrue(refused.equals("yours"), "hacking your own camera was " + refused);
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void strikeCarvesACrater(TestContext ctx) {
        fastConfig();
        for (int x = 1; x <= 7; x++) {
            for (int z = 1; z <= 7; z++) {
                ctx.setBlockState(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
        for (int y = 2; y <= 4; y++) {
            ctx.setBlockState(new BlockPos(4, y, 4), Blocks.OAK_PLANKS);
        }
        ctx.setBlockState(new BlockPos(1, 2, 7), Blocks.OBSIDIAN);
        PigEntity pig = ctx.spawnEntity(EntityType.PIG, new BlockPos(5, 2, 4));
        FakePlayer caller = player(ctx, "Caller", new BlockPos(1, 2, 1));
        give(caller, SpyItems.SATELLITE_UPLINK);
        BlockPos center = ctx.getAbsolutePos(new BlockPos(4, 1, 4));
        String refused = strike(caller, center.getX(), center.getZ(), 2);
        ctx.assertTrue(refused.equals("none"), "the strike was " + refused);
        ctx.runAtTick(6, () -> {
            for (int y = 1; y <= 4; y++) {
                ctx.assertTrue(ctx.getBlockState(new BlockPos(4, y, 4)).isAir(), "block left at the centre, height " + y + ": " + ctx.getBlockState(new BlockPos(4, y, 4)));
            }
            ctx.expectBlock(Blocks.STONE, new BlockPos(1, 1, 4));
            ctx.expectBlock(Blocks.OBSIDIAN, new BlockPos(1, 2, 7));
            ctx.assertFalse(pig.isAlive(), "the pig in the blast survived");
            ctx.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void strikeRules(TestContext ctx) {
        fastConfig();
        FakePlayer caller = player(ctx, "Caller", new BlockPos(1, 1, 1));
        BlockPos center = ctx.getAbsolutePos(new BlockPos(4, 0, 4));
        String refused = strike(caller, center.getX(), center.getZ(), 1);
        ctx.assertTrue(refused.equals("no_uplink"), "striking without an uplink was " + refused);
        give(caller, SpyItems.SATELLITE_UPLINK);
        refused = strike(caller, center.getX() + 1_000, center.getZ(), 1);
        ctx.assertTrue(refused.equals("too_far"), "striking 1000 blocks away was " + refused);
        refused = strike(caller, center.getX(), center.getZ(), 1);
        ctx.assertTrue(refused.equals("none"), "the first strike was " + refused);
        refused = strike(caller, center.getX(), center.getZ(), 1);
        ctx.assertTrue(refused.equals("strike_busy"), "a second strike before the first landed was " + refused);
        ctx.runAtTick(6, () -> {
            String again = strike(caller, center.getX(), center.getZ(), 1);
            ctx.assertTrue(again.equals("strike_wait"), "a strike while recharging was " + again);
            ctx.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void cameraSelfDestructs(TestContext ctx) {
        fastConfig();
        FakePlayer owner = player(ctx, "Owner", new BlockPos(0, 1, 0));
        FakePlayer hacker = player(ctx, "Hacker", new BlockPos(1, 1, 1));
        give(hacker, SpyItems.GHOSTNET_CHIP);
        String camera = cameraId(ctx, new BlockPos(1, 4, 5), owner);
        int ticks = hack(hacker, "camera", camera, "overload").get("ticks").getAsInt();
        ctx.runAtTick(ticks + 2, () -> {
            ctx.expectBlock(TechBlocks.SECURITY_CAMERA, new BlockPos(1, 4, 5));
            String again = refusal(() -> hack(hacker, "camera", camera, "overload"));
            ctx.assertTrue(again.equals("already_armed"), "a second self-destruct was " + again);
        });
        ctx.runAtTick(ticks + 12, () -> {
            ctx.expectBlock(Blocks.AIR, new BlockPos(1, 4, 5));
            ctx.assertTrue(TechData.get(ctx.getWorld().getServer()).find(camera) == null, "the camera is still on its owner's list");
            ctx.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void phoneSelfDestructs(TestContext ctx) {
        fastConfig();
        FakePlayer hacker = player(ctx, "Hacker", new BlockPos(1, 1, 1));
        FakePlayer victim = player(ctx, "Victim", new BlockPos(1, 1, 5));
        give(hacker, SpyItems.GHOSTNET_CHIP);
        give(victim, PhoneItems.PHONE);
        String refused = refusal(() -> hack(hacker, "player", victim.getUuidAsString(), "overload"));
        ctx.assertTrue(refused.equals("not_bugged"), "overloading a phone that isn't bugged was " + refused);
        int bug = hack(hacker, "player", victim.getUuidAsString(), "bug").get("ticks").getAsInt();
        SpyData data = SpyData.get(ctx.getWorld().getServer());
        ctx.runAtTick(bug + 3, () -> {
            ctx.assertTrue(data.bugged(hacker.getUuid(), victim.getUuid()), "no bug to start from");
            int ticks = hack(hacker, "player", victim.getUuidAsString(), "overload").get("ticks").getAsInt();
            ctx.runAtTick(bug + 3 + ticks + 12, () -> {
                ctx.assertFalse(victim.getInventory().contains(new ItemStack(PhoneItems.PHONE)), "the phone survived");
                ctx.assertFalse(data.bugged(hacker.getUuid(), victim.getUuid()), "a blown-up phone is still bugged");
                ctx.complete();
            });
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void paperStormEmptiesThePrinter(TestContext ctx) {
        fastConfig();
        FakePlayer owner = player(ctx, "Owner", new BlockPos(0, 1, 0));
        FakePlayer hacker = player(ctx, "Hacker", new BlockPos(1, 1, 1));
        give(hacker, SpyItems.GHOSTNET_CHIP);
        BlockPos relative = new BlockPos(1, 1, 5);
        ctx.setBlockState(relative, TechBlocks.PRINTER.getDefaultState().with(PrinterBlock.FACING, Direction.NORTH));
        BlockPos pos = ctx.getAbsolutePos(relative);
        Devices.claim(ctx.getWorld(), pos, owner.getUuid(), TechData.Type.PRINTER);
        PrinterBlockEntity printer = (PrinterBlockEntity) ctx.getWorld().getBlockEntity(pos);
        printer.addPaper(4);
        printer.addInk(8);
        int paper = printer.paper();
        String id = TechData.id(ctx.getWorld().getRegistryKey(), pos);
        int ticks = hack(hacker, "printer", id, "storm").get("ticks").getAsInt();
        ctx.runAtTick(ticks + 80, () -> {
            ctx.assertTrue(paper - printer.paper() >= 3, "the storm printed only " + (paper - printer.paper()) + " pages");
            ctx.complete();
        });
    }
}
