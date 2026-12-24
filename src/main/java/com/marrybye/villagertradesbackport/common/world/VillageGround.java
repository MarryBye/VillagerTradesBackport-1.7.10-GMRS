package com.marrybye.villagertradesbackport.common.world;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.structure.StructureBoundingBox;

/**
 * Ground of a village in one chunk area. 26.4 bends the terrain to the houses while it is generated; here the finished
 * ground is leveled below the houses and gets a slope around them.
 */
final class VillageGround {

    /** Width of the slope around a house. */
    static final int SLOPE = 5;

    private final StructureBoundingBox area;
    /** Topmost block of the ground by column, taken before the first building is placed. */
    private final int[] heights;
    private final int sizeX;

    VillageGround(World world, StructureBoundingBox area, List<GroundPad> pads) {
        this.area = area;
        this.sizeX = area.getXSize();
        this.heights = new int[this.sizeX * area.getZSize()];
        for (int x = area.minX; x <= area.maxX; ++x) {
            for (int z = area.minZ; z <= area.maxZ; ++z) {
                shape(world, x, z, pads);
                this.heights[this.getIndex(x, z)] = findGround(world, x, z);
            }
        }
    }

    private int getIndex(int x, int z) {
        return (z - this.area.minZ) * this.sizeX + x - this.area.minX;
    }

    /** Height of the ground, or of the water above it. */
    int getHeight(int x, int z) {
        return this.heights[this.getIndex(x, z)];
    }

    private static void shape(World world, int x, int z, List<GroundPad> pads) {
        GroundPad nearest = null;
        int distance = SLOPE + 1;
        for (GroundPad pad : pads) {
            int padDistance = pad.getDistance(x, z);
            if (padDistance < distance) {
                nearest = pad;
                distance = padDistance;
            }
        }
        if (nearest == null) {
            return;
        }
        int ground = findGround(world, x, z);
        int highest = nearest.groundY - 1 + distance;
        int lowest = nearest.groundY - 1 - distance;
        if (distance == 0) {
            clear(world, x, z, highest);
        }
        boolean isLiquid = world.getBlock(x, ground, z)
            .getMaterial()
            .isLiquid();
        if (distance > 0 && isLiquid) {
            return;
        }
        if (ground > highest) {
            clear(world, x, z, highest);
            if (world.getBlock(x, highest, z)
                .getMaterial()
                .isOpaque()) {
                setTop(world, x, highest, z);
            }
        }
        if (Math.min(ground, highest) < lowest || distance == 0) {
            fill(world, x, z, lowest);
        }
    }

    private static void clear(World world, int x, int z, int groundY) {
        int top = world.getChunkFromBlockCoords(x, z)
            .getTopFilledSegment() + 15;
        for (int y = top; y > groundY; --y) {
            if (!world.isAirBlock(x, y, z)) {
                world.setBlock(x, y, z, Blocks.air, 0, 2);
            }
        }
    }

    /** Raises a column to a height; does nothing where the ground is already closed. */
    private static void fill(World world, int x, int z, int height) {
        int bottom = height;
        while (bottom > 0 && !isGround(world.getBlock(x, bottom, z))) {
            --bottom;
        }
        if (bottom == height) {
            return;
        }
        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        if (world.getBlock(x, bottom, z) == Blocks.grass) {
            world.setBlock(x, bottom, z, Blocks.dirt, 0, 2);
        }
        for (int y = bottom + 1; y < height; ++y) {
            world.setBlock(x, y, z, biome.fillerBlock, 0, 2);
        }
        setTop(world, x, height, z);
    }

    private static void setTop(World world, int x, int y, int z) {
        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        world.setBlock(x, y, z, biome.topBlock, biome.field_150604_aj, 2);
    }

    private static int findGround(World world, int x, int z) {
        int y = world.getChunkFromBlockCoords(x, z)
            .getTopFilledSegment() + 15;
        while (y > 0) {
            Block block = world.getBlock(x, y, z);
            if (isGround(block) || block.getMaterial()
                .isLiquid()) {
                return y;
            }
            --y;
        }
        return y;
    }

    /** Trees, plants and snow belong to the decoration. */
    private static boolean isGround(Block block) {
        Material material = block.getMaterial();
        return material.blocksMovement() && material != Material.leaves
            && material != Material.wood
            && material != Material.cactus
            && material != Material.gourd;
    }
}
