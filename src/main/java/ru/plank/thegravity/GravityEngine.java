package ru.plank.thegravity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.storage.TagValueInput;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class GravityEngine {
    private static final int CHUNK_RADIUS = 4;

    private GravityEngine() {}

    static void applyToLoadedPlayerAreas(ServerLevel level) {
        Set<Long> visitedChunks = new HashSet<>();

        for (var player : level.players()) {
            ChunkPos center = player.chunkPosition();
            for (int dx = -CHUNK_RADIUS; dx <= CHUNK_RADIUS; dx++) {
                for (int dz = -CHUNK_RADIUS; dz <= CHUNK_RADIUS; dz++) {
                    int chunkX = center.x + dx;
                    int chunkZ = center.z + dz;
                    long key = ChunkPos.asLong(chunkX, chunkZ);
                    if (!visitedChunks.add(key)) {
                        continue;
                    }

                    var chunk = level.getChunkSource().getChunk(
                        chunkX, chunkZ, ChunkStatus.FULL, false
                    );
                    if (chunk == null) {
                        continue;
                    }

                    int minX = chunkX << 4;
                    int minZ = chunkZ << 4;
                    for (int localX = 0; localX < 16; localX++) {
                        for (int localZ = 0; localZ < 16; localZ++) {
                            moveColumnDown(level, minX + localX, minZ + localZ);
                        }
                    }
                }
            }
        }
    }

    private static void moveColumnDown(ServerLevel level, int x, int z) {
        int minY = level.getMinY();
        int maxY = level.getMaxY();
        List<FallingBlock> falling = new ArrayList<>();

        int y = minY;
        while (y < maxY) {
            BlockPos current = new BlockPos(x, y, z);
            if (level.getBlockState(current).isAir()) {
                y++;
                continue;
            }

            int runStart = y;
            while (y < maxY && !level.getBlockState(new BlockPos(x, y, z)).isAir()) {
                y++;
            }

            if (runStart <= minY || !level.getBlockState(new BlockPos(x, runStart - 1, z)).isAir()) {
                continue;
            }

            for (int moveY = runStart; moveY < y; moveY++) {
                BlockPos source = new BlockPos(x, moveY, z);
                BlockState state = level.getBlockState(source);
                BlockEntity blockEntity = level.getBlockEntity(source);
                CompoundTag data = blockEntity == null
                    ? null
                    : blockEntity.saveWithFullMetadata(level.registryAccess());
                falling.add(new FallingBlock(source, state, data));
            }
        }

        if (falling.isEmpty()) {
            return;
        }

        for (FallingBlock block : falling) {
            level.setBlock(block.source(), Blocks.AIR.defaultBlockState(), 3);
        }

        for (FallingBlock block : falling) {
            BlockPos destination = block.source().below();
            level.setBlock(destination, block.state(), 3);
            if (block.data() != null) {
                BlockEntity movedEntity = level.getBlockEntity(destination);
                if (movedEntity != null) {
                    movedEntity.loadWithComponents(
                        TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), block.data())
                    );
                    movedEntity.setChanged();
                }
            }
        }
    }

    private record FallingBlock(BlockPos source, BlockState state, CompoundTag data) {}
}
