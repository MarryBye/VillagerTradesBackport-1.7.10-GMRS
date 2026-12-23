package com.marrybye.villagertradesbackport.common.world;

import java.util.List;
import java.util.Random;

import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.structure.MapGenVillage;
import net.minecraft.world.gen.structure.StructureStart;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;

import com.marrybye.villagertradesbackport.Config;

/** Pillager outposts in open biomes, away from villages. */
final class MapGenOutpost extends MapGenIllagerStructure {

    private static final int SALT = 165745296;
    private static final int SEPARATION = 8;
    /** One of this many attempts succeeds. */
    private static final int RARITY = 5;
    private static final int VILLAGE_DISTANCE = 10;
    private static final int VILLAGE_SPACING = 32;
    private static final int VILLAGE_SEPARATION = 8;
    private static final int VILLAGE_SALT = 10387312;

    MapGenOutpost(World world) {
        super(world, SALT, SEPARATION, false);
    }

    @Override
    public String func_143025_a() {
        return "VTB_Outpost";
    }

    @Override
    protected int getSpacing() {
        return Config.outpostSpacing;
    }

    @Override
    protected boolean isEnabled() {
        return Config.enableOutposts;
    }

    @Override
    protected boolean isValidLocation(int chunkX, int chunkZ) {
        Random random = new Random((long) (chunkX >> 4 ^ chunkZ >> 4 << 4) ^ this.worldObj.getSeed());
        random.nextInt();
        return random.nextInt(RARITY) == 0 && isOutpostBiome(
            this.worldObj.getWorldChunkManager()
                .getBiomeGenAt((chunkX << 4) + 8, (chunkZ << 4) + 8))
            && !this.isNearVillage(chunkX, chunkZ);
    }

    /** Desert, plains, savanna, snowy plains, taiga and mountains. */
    static boolean isOutpostBiome(BiomeGenBase biome) {
        for (Type excluded : new Type[] { Type.OCEAN, Type.RIVER, Type.BEACH, Type.MESA, Type.SWAMP, Type.JUNGLE,
            Type.NETHER, Type.END, Type.MUSHROOM }) {
            if (BiomeDictionary.isBiomeOfType(biome, excluded)) {
                return false;
            }
        }
        for (Type allowed : new Type[] { Type.SANDY, Type.PLAINS, Type.SAVANNA, Type.SNOWY, Type.CONIFEROUS,
            Type.MOUNTAIN }) {
            if (BiomeDictionary.isBiomeOfType(biome, allowed)) {
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("rawtypes")
    private boolean isNearVillage(int chunkX, int chunkZ) {
        List biomes = MapGenVillage.villageSpawnBiomes;
        for (int x = chunkX - VILLAGE_DISTANCE; x <= chunkX + VILLAGE_DISTANCE; ++x) {
            for (int z = chunkZ - VILLAGE_DISTANCE; z <= chunkZ + VILLAGE_DISTANCE; ++z) {
                if (isRegionStart(this.worldObj, x, z, VILLAGE_SPACING, VILLAGE_SEPARATION, VILLAGE_SALT, false)
                    && this.worldObj.getWorldChunkManager()
                        .areBiomesViable((x << 4) + 8, (z << 4) + 8, 0, biomes)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Whether a position is in one of the cages with an iron golem. */
    boolean isInCage(int x, int y, int z) {
        this.func_142038_b(x, y, z);
        for (Object value : this.structureMap.values()) {
            StructureStart start = (StructureStart) value;
            if (!start.getBoundingBox()
                .isVecInside(x, y, z)) {
                continue;
            }
            for (Object piece : start.getComponents()) {
                if (piece instanceof TemplatePiece && ((TemplatePiece) piece).isGolemCage()
                    && ((TemplatePiece) piece).getBoundingBox()
                        .isVecInside(x, y, z)) {
                    return true;
                }
            }
        }
        return false;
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
            OutpostLayout layout = new OutpostLayout(world, chunkX << 4, chunkZ << 4);
            layout.build(this.components);
            this.updateBoundingBox();
            if (!this.components.isEmpty()) {
                // The guards keep spawning in the whole camp, not only at the buildings.
                this.boundingBox.expandTo(layout.getCamp());
            }
        }
    }
}
