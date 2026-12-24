package com.marrybye.villagertradesbackport.common.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFlower;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenSavannaTree;
import net.minecraft.world.gen.feature.WorldGenTaiga1;
import net.minecraft.world.gen.feature.WorldGenTaiga2;
import net.minecraft.world.gen.feature.WorldGenTrees;
import net.minecraft.world.gen.feature.WorldGenerator;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;
import com.marrybye.villagertradesbackport.common.block.modern.ModernBlocks;

/** Decorations of the village pools with the numbers of the 26.4 features. */
final class VillageFeatures {

    private VillageFeatures() {}

    static void place(String name, World world, Random random, int x, int y, int z) {
        switch (name) {
            case "oak":
                grow(new WorldGenTrees(false), world, random, x, y, z);
                break;
            case "acacia":
                grow(new WorldGenSavannaTree(false), world, random, x, y, z);
                break;
            case "spruce":
                grow(new WorldGenTaiga2(false), world, random, x, y, z);
                break;
            case "pine":
                grow(new WorldGenTaiga1(), world, random, x, y, z);
                break;
            case "pile_hay":
            case "pile_melon":
            case "pile_snow":
            case "pile_ice":
            case "pile_pumpkin":
                placePile(name, world, random, x, y, z);
                break;
            case "flower_plain":
                for (int i = 0; i < 64; ++i) {
                    placePlant(
                        name,
                        world,
                        random,
                        x + spread(random, 6),
                        y + spread(random, 2),
                        z + spread(random, 6));
                }
                break;
            case "patch_cactus":
                placePatch(name, 10, world, random, x, y, z);
                break;
            case "patch_taiga_grass":
                placePatch(name, 32, world, random, x, y, z);
                break;
            case "patch_berry_bush":
                placePatch(name, 96, world, random, x, y, z);
                break;
            default:
                VillagerTradesBackport.LOG.error("Villages use the unknown feature {}", name);
        }
    }

    private static void grow(WorldGenerator tree, World world, Random random, int x, int y, int z) {
        tree.generate(world, random, x, y, z);
    }

    /** Offset that is more likely in the middle. */
    private static int spread(Random random, int range) {
        return random.nextInt(range + 1) - random.nextInt(range + 1);
    }

    private static void placePatch(String name, int tries, World world, Random random, int x, int y, int z) {
        for (int i = 0; i < tries; ++i) {
            placePlant(name, world, random, x + spread(random, 7), y + spread(random, 3), z + spread(random, 7));
        }
    }

    private static void placePlant(String name, World world, Random random, int x, int y, int z) {
        if (!world.isAirBlock(x, y, z)) {
            return;
        }
        Block block;
        int meta = 0;
        switch (name) {
            case "patch_cactus": {
                int height = 1 + random.nextInt(random.nextInt(3) + 1);
                for (int i = 0; i < height && world.isAirBlock(x, y + i, z)
                    && Blocks.cactus.canBlockStay(world, x, y + i, z); ++i) {
                    world.setBlock(x, y + i, z, Blocks.cactus, 0, 2);
                }
                return;
            }
            case "patch_taiga_grass":
                block = Blocks.tallgrass;
                meta = random.nextInt(5) == 0 ? 1 : 2;
                break;
            case "patch_berry_bush":
                block = ModernBlocks.findBlock("sweet_berry_bush");
                meta = 3;
                if (block == null || world.getBlock(x, y - 1, z) != Blocks.grass) {
                    return;
                }
                break;
            default: {
                String flower = world.getBiomeGenForCoords(x, z)
                    .func_150572_a(random, x, y, z);
                block = BlockFlower.func_149857_e(flower);
                meta = BlockFlower.func_149856_f(flower);
                if (block == null || block.getMaterial() == Material.air) {
                    return;
                }
            }
        }
        if (block.canBlockStay(world, x, y, z)) {
            world.setBlock(x, y, z, block, meta, 2);
        }
    }

    /** 26.4 BlockPileFeature. */
    private static void placePile(String name, World world, Random random, int x, int y, int z) {
        int radiusX = 2 + random.nextInt(2);
        int radiusZ = 2 + random.nextInt(2);
        for (int offsetY = 0; offsetY <= 1; ++offsetY) {
            for (int offsetZ = -radiusZ; offsetZ <= radiusZ; ++offsetZ) {
                for (int offsetX = -radiusX; offsetX <= radiusX; ++offsetX) {
                    if (offsetX * offsetX + offsetZ * offsetZ <= random.nextFloat() * 10.0F - random.nextFloat() * 6.0F
                        || random.nextFloat() < 0.031F) {
                        placePileBlock(name, world, random, x + offsetX, y + offsetY, z + offsetZ);
                    }
                }
            }
        }
    }

    private static void placePileBlock(String name, World world, Random random, int x, int y, int z) {
        if (!world.isAirBlock(x, y, z) || !World.doesBlockHaveSolidTopSurface(world, x, y - 1, z)) {
            return;
        }
        Block block;
        int meta = 0;
        switch (name) {
            case "pile_hay":
                block = Blocks.hay_block;
                meta = random.nextInt(3) * 4;
                break;
            case "pile_melon":
                block = Blocks.melon_block;
                break;
            case "pile_snow":
                block = Blocks.snow_layer;
                break;
            case "pile_ice": {
                Block blueIce = ModernBlocks.findBlock("blue_ice");
                block = random.nextInt(6) == 0 && blueIce != null ? blueIce : Blocks.packed_ice;
                break;
            }
            default:
                block = random.nextInt(20) == 0 ? Blocks.lit_pumpkin : Blocks.pumpkin;
        }
        world.setBlock(x, y, z, block, meta, 2);
    }
}
