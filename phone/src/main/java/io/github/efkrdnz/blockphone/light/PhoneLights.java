package io.github.efkrdnz.blockphone.light;

import io.github.efkrdnz.blockphone.BlockPhone;
import io.github.efkrdnz.blockphone.item.PhoneItems;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LightBlock;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

/**
 * The phone's flashlight and camera flash, done with vanilla's invisible light blocks: the
 * server puts them where the phone shines (at the player's head and where they look) and takes
 * them away again as they move, so the light follows the player and nothing is left behind.
 * Only air, and still water (as a waterlogged light), is ever replaced, and a light block is
 * only ever removed if this placed it.
 */
public final class PhoneLights {
    /** How far the flashlight reaches, in blocks. */
    private static final double RANGE = 32;
    /** The light around the phone itself while the flashlight is on (a flash is 15). */
    private static final int GLOW = 10;
    private static final int MAX_FLASH_TICKS = 20;

    /** Client to server: whether the flashlight is on, and a flash to fire for so many ticks (0 for none). */
    public record SetLight(boolean torch, int flashTicks) implements CustomPayload {
        public static final Id<SetLight> ID = new Id<>(BlockPhone.id("light"));
        public static final PacketCodec<RegistryByteBuf, SetLight> CODEC = PacketCodec.tuple(
                PacketCodecs.BOOL, SetLight::torch,
                PacketCodecs.VAR_INT, SetLight::flashTicks,
                SetLight::new);

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    private static final class State {
        boolean torch;
        int flashUntil;
        @Nullable
        ServerWorld world;
        /** The light blocks this placed, and their levels. */
        final Map<BlockPos, Integer> placed = new HashMap<>();
    }

    private static final Map<UUID, State> STATES = new HashMap<>();

    private PhoneLights() {
    }

    public static void register() {
        PayloadTypeRegistry.playC2S().register(SetLight.ID, SetLight.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(SetLight.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            State state = STATES.computeIfAbsent(player.getUuid(), id -> new State());
            state.torch = payload.torch();
            int flash = MathHelper.clamp(payload.flashTicks(), 0, MAX_FLASH_TICKS);
            if (flash > 0) {
                state.flashUntil = player.server.getTicks() + flash;
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(PhoneLights::tick);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            State state = STATES.remove(handler.player.getUuid());
            if (state != null) {
                clear(state);
            }
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            STATES.values().forEach(PhoneLights::clear);
            STATES.clear();
        });
    }

    private static void tick(MinecraftServer server) {
        Iterator<Map.Entry<UUID, State>> it = STATES.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, State> entry = it.next();
            State state = entry.getValue();
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(entry.getKey());
            Map<BlockPos, Integer> want = player == null ? Map.of() : wanted(player, state, server.getTicks());
            ServerWorld world = player == null ? null : player.getServerWorld();
            if (state.world != world) {
                clear(state);
                state.world = world;
            }
            if (world != null) {
                update(world, state, want);
            }
            if (player == null || (!state.torch && state.placed.isEmpty() && server.getTicks() >= state.flashUntil)) {
                it.remove();
            }
        }
    }

    /** Where light should be for this player now, and how bright. */
    private static Map<BlockPos, Integer> wanted(ServerPlayerEntity player, State state, int now) {
        boolean flash = now < state.flashUntil;
        boolean torch = state.torch && player.getInventory().contains(stack -> stack.isOf(PhoneItems.PHONE));
        if ((!torch && !flash) || player.isSpectator() || !player.isAlive()) {
            return Map.of();
        }
        Map<BlockPos, Integer> want = new HashMap<>();
        Vec3d eye = player.getEyePos();
        want.put(BlockPos.ofFloored(eye), flash ? 15 : GLOW);
        HitResult hit = player.raycast(RANGE, 1.0F, false);
        if (hit instanceof BlockHitResult block && hit.getType() == HitResult.Type.BLOCK) {
            BlockPos spot = block.getBlockPos().offset(block.getSide());
            double distance = Math.sqrt(spot.getSquaredDistance(eye));
            // Further away, the beam is a little dimmer, as a real one spreads out.
            want.merge(spot, flash ? 15 : MathHelper.clamp(15 - (int) (distance / 6), 11, 15), Math::max);
            if (distance > 12) {
                // Light the way there too.
                BlockPos middle = BlockPos.ofFloored(eye.lerp(Vec3d.ofCenter(spot), 0.5));
                want.merge(middle, 11, Math::max);
            }
        }
        return want;
    }

    private static void update(ServerWorld world, State state, Map<BlockPos, Integer> want) {
        Iterator<Map.Entry<BlockPos, Integer>> placed = state.placed.entrySet().iterator();
        while (placed.hasNext()) {
            Map.Entry<BlockPos, Integer> entry = placed.next();
            if (!want.containsKey(entry.getKey())) {
                remove(world, entry.getKey());
                placed.remove();
            }
        }
        for (Map.Entry<BlockPos, Integer> entry : want.entrySet()) {
            BlockPos pos = entry.getKey();
            int level = entry.getValue();
            if (!world.isChunkLoaded(pos) || world.isOutOfHeightLimit(pos)) {
                continue;
            }
            BlockState current = world.getBlockState(pos);
            Integer ours = state.placed.get(pos);
            if (ours != null) {
                if (!current.isOf(Blocks.LIGHT)) {
                    state.placed.remove(pos); // Something replaced it: no longer ours.
                } else if (ours != level) {
                    world.setBlockState(pos, current.with(LightBlock.LEVEL_15, level), Block.NOTIFY_ALL);
                    state.placed.put(pos, level);
                }
                continue;
            }
            boolean water = current.isOf(Blocks.WATER) && current.getFluidState().isStill();
            if (current.isAir() || water) {
                world.setBlockState(pos, Blocks.LIGHT.getDefaultState().with(LightBlock.LEVEL_15, level)
                        .with(LightBlock.WATERLOGGED, water), Block.NOTIFY_ALL);
                state.placed.put(pos, level);
            }
        }
    }

    /** Takes away every light this placed for one player. */
    private static void clear(State state) {
        if (state.world != null) {
            for (BlockPos pos : state.placed.keySet()) {
                remove(state.world, pos);
            }
        }
        state.placed.clear();
    }

    /** Takes a light block away, leaving water if it had filled with water. */
    private static void remove(ServerWorld world, BlockPos pos) {
        if (!world.isChunkLoaded(pos)) {
            return;
        }
        BlockState current = world.getBlockState(pos);
        if (current.isOf(Blocks.LIGHT)) {
            world.setBlockState(pos, current.get(LightBlock.WATERLOGGED) ? Blocks.WATER.getDefaultState()
                    : Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
        }
    }
}
