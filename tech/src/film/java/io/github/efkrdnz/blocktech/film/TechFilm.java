package io.github.efkrdnz.blocktech.film;

import io.github.efkrdnz.blockphone.item.PhoneItems;
import io.github.efkrdnz.blocktech.block.DeviceBlockEntity;
import io.github.efkrdnz.blocktech.block.Devices;
import io.github.efkrdnz.blocktech.block.SecurityCameraBlock;
import io.github.efkrdnz.blocktech.block.TechBlocks;
import io.github.efkrdnz.blocktech.client.CamerasScreen;
import io.github.efkrdnz.blocktech.client.TechClient;
import io.github.efkrdnz.blocktech.server.TechData;
import io.github.efkrdnz.film.Film;
import io.github.efkrdnz.film.Scenes;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.HuskEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;

/** Development only: films BlockTech's clips. FILM_CLIP picks one (T1 by default). */
public class TechFilm implements ClientModInitializer {
    private static volatile BlockPos camera;
    private static volatile Direction out;
    private static volatile int along;
    private static volatile HuskEntity husk;

    @Override
    public void onInitializeClient() {
        Film.start("TechFilm", Scenes.SEED, false, GameMode.CREATIVE, Difficulty.EASY, Scenes::calmRules);
        switch (System.getenv().getOrDefault("FILM_CLIP", "T1")) {
            default -> t1();
        }
    }

    /**
     * T1: a security camera on a house by the street. Watch it live, drag to turn it down the street,
     * a husk walks in and the phone gets a motion alert; back outside, the camera has turned.
     */
    private static void t1() {
        Scenes.setUp(6000L);
        Film.server(server -> {
            var player = server.getPlayerManager().getPlayerList().get(0);
            Scenes.toVillageStreet(server, player);
            server.getOverworld().getGameRules().get(net.minecraft.world.GameRules.DO_MOB_SPAWNING).set(false, server);
            var inv = player.getInventory();
            inv.clear();
            inv.setStack(0, new ItemStack(PhoneItems.PHONE));
            inv.setStack(1, new ItemStack(TechBlocks.SECURITY_CAMERA_ITEM, 3));
            inv.selectedSlot = 0;
            placeCamera(server, player);
            // Villagers wander into the shot; this clip is about the camera, so send them away.
            var world = server.getOverworld();
            for (var v : world.getEntitiesByClass(net.minecraft.entity.passive.MerchantEntity.class,
                    new net.minecraft.util.math.Box(camera).expand(48), e -> true)) {
                v.discard();
            }
        });
        Film.waitUntil(() -> camera != null, 6000);
        Scenes.waitForWorld();
        Film.record("T1");
        Film.run(() -> Film.clearToasts = false);
        // A husk comes up the street; the camera spots it and the phone shows a motion alert.
        Film.server(TechFilm::spawnHusk);
        Film.waitTicks(25);
        // The Cameras app on the phone; tap the camera for its live feed.
        Film.run(() -> MinecraftClient.getInstance().setScreen(new CamerasScreen(null)));
        Film.waitUntil(() -> !TechClient.cameras().isEmpty(), 100);
        Film.waitTicks(6);
        Film.moveTo(c -> new double[] {c.getWindow().getScaledWidth() * 0.62, c.getWindow().getScaledHeight() * 0.8}, 0);
        Film.showPointer(true);
        Film.moveTo(TechFilm::firstRow, 10);
        Film.waitTicks(3);
        Film.tap();
        Film.waitTicks(5);
        // If the tap was missed, open the feed as the tap would have.
        Film.run(() -> {
            MinecraftClient c = MinecraftClient.getInstance();
            if (c.currentScreen instanceof CamerasScreen list) {
                c.setScreen(new io.github.efkrdnz.blocktech.client.CameraFeedScreen(list,
                        new java.util.ArrayList<>(TechClient.cameras()), 0));
            }
        });
        // Opening the feed with a press can tilt it as the finger settles: level it as it was aimed.
        Film.run(() -> {
            Object feed = MinecraftClient.getInstance().currentScreen;
            float pitch = (float) Film.fieldOf(feed, "pitch");
            Film.invoke(feed, "turn", new Class<?>[] {float.class, float.class}, 0F, 12F - pitch);
        });
        Film.waitTicks(12);
        Film.run(() -> System.out.println("FILM feed pitch " + Film.fieldOf(MinecraftClient.getInstance().currentScreen, "pitch")));
        Film.showPointer(false);
        Film.moveTo(c -> new double[] {c.getWindow().getScaledWidth() * 0.45, c.getWindow().getScaledHeight() * 0.55}, 0);
        Film.waitTicks(2);
        Film.showPointer(true);
        Film.waitTicks(4);
        // Drag to follow the husk up the street.
        Film.then(c -> {
            Vec3d lens = Vec3d.ofCenter(camera);
            Vec3d to = husk.getPos().add(0, 1, 0).subtract(lens);
            float yaw = (float) Math.toDegrees(Math.atan2(-to.x, to.z));
            float delta = MathHelper.wrapDegrees(yaw - out.asRotation());
            dragPixels = delta / 0.7F;
            System.out.println("FILM turning the camera " + delta + " degrees; husk at " + husk.getBlockPos() + ", camera " + camera);
            return true;
        });
        Film.then(new DeferredDrag());
        Film.waitTicks(4);
        Film.showPointer(false);
        Film.waitTicks(45);
        Film.run(() -> MinecraftClient.getInstance().setScreen(null));
        // Back outside, the alert the camera raised shows up.
        Film.waitUntil(() -> !((java.util.List<?>) Film.fieldOf(MinecraftClient.getInstance().getToastManager(),
                "visibleEntries")).isEmpty(), 200);
        Film.waitTicks(50);
        Film.quit();
    }

    private static float dragPixels = 100;

    /** The middle of the first camera in the Cameras app's list. */
    private static double[] firstRow(MinecraftClient client) {
        var frame = io.github.efkrdnz.film.PhoneSteps.frame(client);
        int top = (int) Film.invoke(client.currentScreen, "scrollTop", new Class<?>[0]);
        return new double[] {frame.screenLeft() + 4 + (frame.screenWidth() - 28) / 2.0, top + 4 + 14};
    }

    /** Drags sideways in the direction worked out just before. */
    private static final class DeferredDrag implements Film.Step {
        private boolean queued;

        @Override
        public boolean tick(MinecraftClient client) {
            if (!queued) {
                queued = true;
                Film.dragNow(dragPixels, 4, 30);
            }
            return Film.dragDone();
        }
    }

    private static boolean wallBlock(ServerWorld world, BlockPos pos) {
        var state = world.getBlockState(pos);
        return state.isSolidBlock(world, pos) && Scenes.buildings.contains(BlockPos.asLong(pos.getX(), 0, pos.getZ()))
                && !state.isIn(net.minecraft.registry.tag.BlockTags.DIRT) && !state.isOf(net.minecraft.block.Blocks.DIRT_PATH);
    }

    /**
     * Finds a flat house wall facing the street (3 wide and 3 tall, with open street in front) and puts a
     * camera on it at head height, looking out at the street.
     */
    private static void placeCamera(MinecraftServer server, ServerPlayerEntity player) {
        ServerWorld world = server.getOverworld();
        BlockPos street = Scenes.streetBlock;
        Direction dir = Scenes.streetDir;
        int feet = street.getY() + 1;
        BlockPos found = null;
        Direction foundOut = null;
        int foundAlong = 0;
        double bestScore = -1;
        for (int a = 5; a < Scenes.streetLength - 1; a++) {
            for (Direction side : new Direction[] {dir.rotateYClockwise(), dir.rotateYCounterclockwise()}) {
                for (int d = 2; d <= 6; d++) {
                    BlockPos wall = street.offset(dir, a).offset(side, d).withY(feet + 1);
                    BlockPos spot = wall.offset(side.getOpposite());
                    boolean ok = true;
                    for (int w = 0; w <= 0 && ok; w++) {
                        for (int h = -1; h <= 1 && ok; h++) {
                            BlockPos part = wall.offset(dir, w).up(h);
                            ok = wallBlock(world, part);
                        }
                    }
                    // Open space in front: the spot and the street side of it, at feet and head height.
                    for (int k = 1; k <= d - 1 && ok; k++) {
                        for (int h = -1; h <= 0 && ok; h++) {
                            BlockPos air = wall.offset(side.getOpposite(), k).up(h);
                            ok = !world.getBlockState(air).isSolidBlock(world, air);
                        }
                    }
                    if (!ok) {
                        continue;
                    }
                    double score = 10 - Math.abs(a - Scenes.streetLength / 2.0) - d;
                    if (score > bestScore) {
                        bestScore = score;
                        found = spot;
                        foundOut = side.getOpposite();
                        foundAlong = a;
                    }
                }
            }
        }
        if (found == null) {
            // No house wall close enough: a post of stripped logs at the side of the street instead.
            Direction side = dir.rotateYClockwise();
            foundAlong = Scenes.streetLength / 2;
            BlockPos post = street.offset(dir, foundAlong).offset(side, 2).withY(feet);
            for (int h = 0; h < 3; h++) {
                world.setBlockState(post.up(h), net.minecraft.block.Blocks.STRIPPED_SPRUCE_LOG.getDefaultState());
            }
            found = post.up(2).offset(side.getOpposite());
            foundOut = side.getOpposite();
            System.out.println("FILM no wall: camera on a post");
        }
        BlockPos spot = found;
        out = foundOut;
        along = foundAlong;
        world.setBlockState(spot, TechBlocks.SECURITY_CAMERA.getDefaultState().with(SecurityCameraBlock.FACING, out));
        Devices.claim(world, spot, player.getUuid(), TechData.Type.CAMERA);
        TechData data = TechData.get(server);
        data.rename(data.find(TechData.id(world.getRegistryKey(), spot)), "Front door");
        ((DeviceBlockEntity) world.getBlockEntity(spot)).setName("Front door");
        ((io.github.efkrdnz.blocktech.block.SecurityCameraBlockEntity) world.getBlockEntity(spot)).aim(out.asRotation(), 12);
        // Stand in the street a few blocks back, looking at it.
        BlockPos stand = street.offset(dir, along - 7).offset(out, 1).up();
        Vec3d feetPos = Vec3d.ofBottomCenter(stand);
        Vec3d to = Vec3d.ofCenter(spot).subtract(feetPos.add(0, player.getStandingEyeHeight(), 0));
        float yaw = (float) Math.toDegrees(Math.atan2(-to.x, to.z));
        float pitch = (float) -Math.toDegrees(Math.atan2(to.y, Math.hypot(to.x, to.z)));
        // Clear flowers and tall grass around you and on the way to the camera, so nothing is in the way.
        BlockPos min = new BlockPos(Math.min(stand.getX(), spot.getX()) - 3, stand.getY(), Math.min(stand.getZ(), spot.getZ()) - 3);
        BlockPos max = new BlockPos(Math.max(stand.getX(), spot.getX()) + 3, stand.getY() + 2, Math.max(stand.getZ(), spot.getZ()) + 3);
        for (BlockPos p : BlockPos.iterate(min, max)) {
            var state = world.getBlockState(p);
            if (state.getBlock() instanceof net.minecraft.block.PlantBlock && state.getFluidState().isEmpty()) {
                world.setBlockState(p, net.minecraft.block.Blocks.AIR.getDefaultState(), 3);
            }
        }
        player.networkHandler.requestTeleport(feetPos.x, feetPos.y, feetPos.z, yaw, pitch);
        camera = spot;
        System.out.println("FILM camera at " + spot + " facing " + out + ", " + along + " blocks down the street");
    }

    /** A husk (it doesn't burn in daylight) down the street, walking up it towards the camera. */
    private static void spawnHusk(MinecraftServer server) {
        ServerWorld world = server.getOverworld();
        Direction dir = Scenes.streetDir;
        BlockPos from = Scenes.streetBlock.offset(dir, along + 11).up();
        from = world.getTopPosition(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, from);
        HuskEntity mob = EntityType.HUSK.create(world);
        mob.refreshPositionAndAngles(Vec3d.ofBottomCenter(from), dir.getOpposite().asRotation(), 0);
        mob.setPersistent();
        world.spawnEntity(mob);
        husk = mob;
        BlockPos to = Scenes.streetBlock.offset(dir, along + 4).up();
        // Its own goals would send it wandering; walk it up the street instead.
        Object goals = Film.fieldOf(mob, "goalSelector");
        Film.invoke(goals, "clear", new Class<?>[] {java.util.function.Predicate.class},
                (java.util.function.Predicate<Object>) g -> true);
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(s -> {
            if (mob.isAlive()) {
                mob.getMoveControl().moveTo(to.getX() + 0.5, to.getY(), to.getZ() + 0.5, 0.6);
                mob.getLookControl().lookAt(to.getX() + 0.5, to.getY() + 1.5, to.getZ() + 0.5);
            }
        });
    }
}
