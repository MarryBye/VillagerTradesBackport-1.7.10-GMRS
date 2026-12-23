package com.marrybye.villagertradesbackport.common.world;

import java.util.Random;

import net.minecraft.block.material.Material;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureStart;
import net.minecraftforge.common.BiomeDictionary;

import com.marrybye.villagertradesbackport.Config;

/** Woodland mansions in roofed forests. */
final class MapGenMansion extends MapGenIllagerStructure {

    private static final int SALT = 10387319;
    private static final int SEPARATION = 20;
    private static final int LOWEST_GROUND = 60;

    MapGenMansion(World world) {
        super(world, SALT, SEPARATION, true);
    }

    @Override
    public String func_143025_a() {
        return "VTB_Mansion";
    }

    @Override
    protected int getSpacing() {
        return Config.mansionSpacing;
    }

    @Override
    protected boolean isEnabled() {
        return Config.enableMansions;
    }

    @Override
    protected boolean isValidLocation(int chunkX, int chunkZ) {
        return isRoofedForest(
            this.worldObj.getWorldChunkManager()
                .getBiomeGenAt((chunkX << 4) + 7, (chunkZ << 4) + 7));
    }

    static boolean isRoofedForest(BiomeGenBase biome) {
        return biome == BiomeGenBase.roofedForest || biome.biomeID == BiomeGenBase.roofedForest.biomeID + 128
            || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.FOREST)
                && BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.DENSE)
                && BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.SPOOKY)
                && !BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.MAGICAL);
    }

    @Override
    protected StructureStart getStructureStart(int chunkX, int chunkZ) {
        return new Start(this.worldObj, chunkX, chunkZ);
    }

    /** Must keep its public empty constructor for loading. */
    public static class Start extends StructureStart {

        public Start() {}

        @SuppressWarnings("unchecked")
        Start(World world, int chunkX, int chunkZ) {
            super(chunkX, chunkZ);
            Random random = new Random(chunkX * 341873128712L ^ chunkZ * 132897987541L ^ world.getSeed());
            int rotation = random.nextInt(4);
            int x = (chunkX << 4) + 7;
            int z = (chunkZ << 4) + 7;
            int offsetX = rotation == 1 || rotation == 2 ? -5 : 5;
            int offsetZ = rotation == 2 || rotation == 3 ? -5 : 5;
            TerrainProbe terrain = new TerrainProbe(world);
            int ground = Math.min(
                Math.min(terrain.getSurface(x, z), terrain.getSurface(x, z + offsetZ)),
                Math.min(terrain.getSurface(x + offsetX, z), terrain.getSurface(x + offsetX, z + offsetZ)));
            if (ground >= LOWEST_GROUND) {
                MansionLayout.create(random, x, ground, z, rotation, this.components);
            }
            this.updateBoundingBox();
        }

        @Override
        public void generateStructure(World world, Random random, StructureBoundingBox area) {
            super.generateStructure(world, random, area);
            int floor = this.boundingBox.minY;
            for (int x = area.minX; x <= area.maxX; ++x) {
                for (int z = area.minZ; z <= area.maxZ; ++z) {
                    if (this.isInsidePiece(x, floor, z) && world.getBlock(x, floor, z)
                        .getMaterial() != Material.air) {
                        TemplatePiece.fillBelow(world, x, floor - 1, z);
                    }
                }
            }
        }

        private boolean isInsidePiece(int x, int y, int z) {
            for (Object component : this.components) {
                if (((StructureComponent) component).getBoundingBox()
                    .isVecInside(x, y, z)) {
                    return true;
                }
            }
            return false;
        }
    }
}
