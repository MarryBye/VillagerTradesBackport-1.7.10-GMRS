package com.marrybye.villagertradesbackport.common.entity;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;

import com.marrybye.villagertradesbackport.Config;
import com.marrybye.villagertradesbackport.common.data.VillagerBiomeType;
import com.marrybye.villagertradesbackport.common.data.VillagerDataIEEP;
import com.marrybye.villagertradesbackport.common.trade.VillagerTradeManager;

/**
 * Decides which clothes raiders wear. They come in the seven styles of the villagers, and every style is a kind of its
 * own with its own abilities, see {@link RaiderAbilities}. PLAINS are the raiders of 26.4.
 */
public final class RaiderStyle {

    private static final int SHORE_STEP = 24;

    private RaiderStyle() {}

    /** Style of raiders that live in or come from this place. */
    public static VillagerBiomeType at(World world, int x, int z) {
        if (!Config.enableRaiderStyles) {
            return VillagerBiomeType.PLAINS;
        }
        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        VillagerBiomeType style = of(biome);
        if (style != VillagerBiomeType.PLAINS || !isWater(biome)) {
            return style;
        }
        // Rivers and beaches have no clothes of their own, people there come from the land next to them.
        for (int distance = SHORE_STEP; distance <= 2 * SHORE_STEP; distance += SHORE_STEP) {
            for (int side = 0; side < 8; ++side) {
                double angle = side * Math.PI / 4.0D;
                BiomeGenBase land = world.getBiomeGenForCoords(
                    x + (int) Math.round(Math.cos(angle) * distance),
                    z + (int) Math.round(Math.sin(angle) * distance));
                if (!isWater(land)) {
                    return of(land);
                }
            }
        }
        return style;
    }

    private static boolean isWater(BiomeGenBase biome) {
        return BiomeDictionary.isBiomeOfType(biome, Type.RIVER) || BiomeDictionary.isBiomeOfType(biome, Type.BEACH)
            || BiomeDictionary.isBiomeOfType(biome, Type.OCEAN);
    }

    /** The outfit of villagers, and for biomes of other mods whose name tells nothing their dictionary types. */
    private static VillagerBiomeType of(BiomeGenBase biome) {
        if (biome.getEnableSnow() || biome.temperature <= 0.15F) {
            return VillagerBiomeType.SNOW;
        }
        VillagerBiomeType named = VillagerBiomeType.fromBiome(biome);
        if (named != VillagerBiomeType.PLAINS) {
            return named;
        }
        if (BiomeDictionary.isBiomeOfType(biome, Type.MESA)) {
            return VillagerBiomeType.DESERT;
        }
        if (BiomeDictionary.isBiomeOfType(biome, Type.SAVANNA)) {
            return VillagerBiomeType.SAVANNA;
        }
        if (BiomeDictionary.isBiomeOfType(biome, Type.JUNGLE)) {
            return VillagerBiomeType.JUNGLE;
        }
        if (BiomeDictionary.isBiomeOfType(biome, Type.SWAMP)) {
            return VillagerBiomeType.SWAMP;
        }
        if (BiomeDictionary.isBiomeOfType(biome, Type.SANDY) && !isWater(biome) && biome.temperature >= 1.0F) {
            return VillagerBiomeType.DESERT;
        }
        if (BiomeDictionary.isBiomeOfType(biome, Type.CONIFEROUS)
            || BiomeDictionary.isBiomeOfType(biome, Type.MOUNTAIN)) {
            return VillagerBiomeType.TAIGA;
        }
        return VillagerBiomeType.PLAINS;
    }

    /** Raiders dress like most of the villagers they attack; the biome decides where nobody has an outfit. */
    @SuppressWarnings("unchecked")
    public static VillagerBiomeType ofVillage(World world, int x, int y, int z, int radius) {
        if (!Config.enableRaiderStyles) {
            return VillagerBiomeType.PLAINS;
        }
        Map<VillagerBiomeType, Integer> outfits = new EnumMap<VillagerBiomeType, Integer>(VillagerBiomeType.class);
        List<EntityVillager> villagers = world.getEntitiesWithinAABB(
            EntityVillager.class,
            AxisAlignedBB.getBoundingBox(x - radius, y - 48, z - radius, x + radius + 1, y + 48, z + radius + 1));
        VillagerBiomeType most = null;
        for (EntityVillager villager : villagers) {
            VillagerDataIEEP data = VillagerTradeManager.getData(villager);
            if (!villager.isEntityAlive() || data == null) {
                continue;
            }
            VillagerBiomeType outfit = data.getBiomeType();
            int count = outfits.containsKey(outfit) ? outfits.get(outfit) + 1 : 1;
            outfits.put(outfit, count);
            if (most == null || count > outfits.get(most)) {
                most = outfit;
            }
        }
        return most != null ? most : at(world, x, z);
    }
}
