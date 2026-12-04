package io.github.efkrdnz.blockphone.client.maps;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/**
 * Map colours of the terrain, one chunk at a time, in vanilla map colours with height
 * shading. Chunks are remembered after they unload, so the map keeps showing places you
 * have been this session; loaded chunks are re-read every few seconds.
 */
public final class MapTerrain {
    /** Shown for terrain never seen. */
    public static final int UNKNOWN = 0xFF101014;
    private static final int MAX_CHUNKS = 8192;
    private static final long REFRESH_MS = 3000;
    /** Chunks read per frame at most, so zooming out does not stall the game. */
    private static final int CHUNKS_PER_FRAME = 48;

    private static final Map<Long, Chunk> CACHE = new LinkedHashMap<>(256, 0.75F, true);
    private static RegistryKey<World> dimension;
    private static int budget;

    private record Chunk(int[] colors, long time) {
    }

    private MapTerrain() {
    }

    /** Call once before reading a frame's worth of colours. */
    public static void beginFrame() {
        budget = CHUNKS_PER_FRAME;
    }

    /** Colour of the column at (x, z), as NativeImage ABGR; {@link #UNKNOWN} if never seen. */
    public static int color(ClientWorld world, int x, int z) {
        if (world.getRegistryKey() != dimension) {
            CACHE.clear();
            dimension = world.getRegistryKey();
        }
        int cx = x >> 4;
        int cz = z >> 4;
        long key = ChunkPos.toLong(cx, cz);
        Chunk chunk = CACHE.get(key);
        long now = Util.getMeasuringTimeMs();
        if ((chunk == null || now - chunk.time > REFRESH_MS) && budget > 0
                && world.getChunkManager().isChunkLoaded(cx, cz)) {
            budget--;
            chunk = new Chunk(read(world, cx, cz), now);
            CACHE.put(key, chunk);
            if (CACHE.size() > MAX_CHUNKS) {
                Iterator<Long> it = CACHE.keySet().iterator();
                it.next();
                it.remove();
            }
        }
        return chunk == null ? UNKNOWN : chunk.colors[((z & 15) << 4) | (x & 15)];
    }

    public static void clear() {
        CACHE.clear();
        dimension = null;
    }

    private static int[] read(ClientWorld world, int cx, int cz) {
        int[] colors = new int[256];
        boolean ceiling = world.getDimension().hasCeiling();
        var player = MinecraftClient.getInstance().player;
        int startY = player != null ? player.getBlockY() + 2 : 64;
        BlockPos.Mutable pos = new BlockPos.Mutable();
        int baseX = cx << 4;
        int baseZ = cz << 4;
        for (int lx = 0; lx < 16; lx++) {
            int x = baseX + lx;
            // Height of the block just north, for the shading.
            int north = surfaceY(world, pos, x, baseZ - 1, ceiling, startY);
            for (int lz = 0; lz < 16; lz++) {
                int z = baseZ + lz;
                int y = surfaceY(world, pos, x, z, ceiling, startY);
                BlockState state = world.getBlockState(pos.set(x, y, z));
                MapColor color = state.getMapColor(world, pos);
                MapColor.Brightness brightness = y > north ? MapColor.Brightness.HIGH
                        : y < north ? MapColor.Brightness.LOW : MapColor.Brightness.NORMAL;
                colors[(lz << 4) | lx] = color == MapColor.CLEAR ? UNKNOWN : color.getRenderColor(brightness) | 0xFF000000;
                north = y;
            }
        }
        return colors;
    }

    /** Y of the top block in a column; below the ceiling in the Nether. */
    private static int surfaceY(ClientWorld world, BlockPos.Mutable pos, int x, int z, boolean ceiling, int startY) {
        if (!ceiling) {
            return world.getTopY(Heightmap.Type.WORLD_SURFACE, x, z) - 1;
        }
        for (int y = startY; y > startY - 48 && y > world.getBottomY(); y--) {
            if (!world.getBlockState(pos.set(x, y, z)).isAir()) {
                return y;
            }
        }
        return startY;
    }
}
