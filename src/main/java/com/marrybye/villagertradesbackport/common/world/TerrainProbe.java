package com.marrybye.villagertradesbackport.common.world;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;

/**
 * Terrain heights before decoration. Structures are planned while the chunks below them may not exist yet, so the
 * chunks are generated on the side and thrown away.
 */
final class TerrainProbe {

    private final IChunkProvider generator;
    private final Map<Long, Chunk> chunks = new HashMap<Long, Chunk>();

    TerrainProbe(World world) {
        this.generator = ((WorldServer) world).theChunkProviderServer.currentChunkProvider;
    }

    private Chunk getChunk(int x, int z) {
        long key = (long) (x >> 4) << 32 | (z >> 4) & 0xFFFFFFFFL;
        Chunk chunk = this.chunks.get(key);
        if (chunk == null) {
            chunk = this.generator.provideChunk(x >> 4, z >> 4);
            this.chunks.put(key, chunk);
        }
        return chunk;
    }

    /** Height of the topmost block, water included. */
    int getSurface(int x, int z) {
        Chunk chunk = this.getChunk(x, z);
        int y = chunk.getTopFilledSegment() + 15;
        while (y > 0 && chunk.getBlock(x & 15, y, z & 15)
            .getMaterial() == Material.air) {
            --y;
        }
        return y;
    }

    boolean isLiquidSurface(int x, int z) {
        Block block = this.getChunk(x, z)
            .getBlock(x & 15, this.getSurface(x, z), z & 15);
        return block.getMaterial()
            .isLiquid();
    }
}
