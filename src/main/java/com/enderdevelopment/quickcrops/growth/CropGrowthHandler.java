package com.enderdevelopment.quickcrops.growth;

import com.enderdevelopment.quickcrops.config.QuickCropsConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Grows crops very quickly: every {@code growthIntervalTicks} each crop block
 * within {@code growthRadius} of a player advances by several growth stages.
 */
public class CropGrowthHandler {
    private final QuickCropsConfig config;
    private final Map<ServerLevel, Integer> tickCounters = new WeakHashMap<>();

    public CropGrowthHandler(QuickCropsConfig config) {
        this.config = config;
    }

    public void tick(ServerLevel level) {
        if (!config.isEnabled()) {
            return;
        }
        int counter = tickCounters.merge(level, 1, Integer::sum);
        if (counter < config.getGrowthIntervalTicks()) {
            return;
        }
        tickCounters.put(level, 0);

        int radius = config.getGrowthRadius();
        for (ServerPlayer player : level.players()) {
            growAround(level, player.blockPosition(), radius);
        }
    }

    private void growAround(ServerLevel level, BlockPos center, int radius) {
        BlockPos min = center.offset(-radius, -radius, -radius);
        BlockPos max = center.offset(radius, radius, radius);

        int minX = min.getX() >> 4;
        int maxX = max.getX() >> 4;
        int minZ = min.getZ() >> 4;
        int maxZ = max.getZ() >> 4;

        for (int chunkX = minX; chunkX <= maxX; chunkX++) {
            for (int chunkZ = minZ; chunkZ <= maxZ; chunkZ++) {
                if (!level.hasChunk(chunkX, chunkZ)) {
                    continue;
                }
                growInChunk(level, chunkX, chunkZ, min, max);
            }
        }
    }

    private void growInChunk(ServerLevel level, int chunkX, int chunkZ, BlockPos min, BlockPos max) {
        int startX = Math.max(min.getX(), chunkX << 4);
        int endX = Math.min(max.getX(), (chunkX << 4) + 15);
        int startZ = Math.max(min.getZ(), chunkZ << 4);
        int endZ = Math.min(max.getZ(), (chunkZ << 4) + 15);

        for (int x = startX; x <= endX; x++) {
            for (int z = startZ; z <= endZ; z++) {
                int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                int minY = min.getY();
                int maxY = Math.min(max.getY(), top + 1);
                for (int y = minY; y <= maxY; y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    BlockState state = level.getBlockState(pos);
                    if (state.getBlock() instanceof CropBlock crop) {
                        growCrop(level, pos, state, crop);
                    }
                }
            }
        }
    }

    private void growCrop(ServerLevel level, BlockPos pos, BlockState state, CropBlock crop) {
        int age = crop.getAge(state);
        int maxAge = crop.getMaxAge();
        if (age >= maxAge) {
            return;
        }
        int newAge = Math.min(maxAge, age + 3);
        level.setBlock(pos, crop.getStateForAge(newAge), 2);
    }
}
