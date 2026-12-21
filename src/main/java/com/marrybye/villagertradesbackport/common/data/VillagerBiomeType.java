package com.marrybye.villagertradesbackport.common.data;

import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.world.biome.BiomeGenBase;

/**
 * Villager outfit biome variants introduced in 1.14. In 1.7.10 biomes have no categories, so the variant is derived
 * from the vanilla biome name and temperature.
 */
public enum VillagerBiomeType {

    PLAINS("plains"),
    DESERT("desert"),
    JUNGLE("jungle"),
    SAVANNA("savanna"),
    SNOW("snow"),
    SWAMP("swamp"),
    TAIGA("taiga");

    private final String textureName;

    VillagerBiomeType(String textureName) {
        this.textureName = textureName;
    }

    public String getTextureName() {
        return this.textureName;
    }

    public static VillagerBiomeType fromName(String name) {
        if (name != null) {
            for (VillagerBiomeType type : values()) {
                if (type.name()
                    .equalsIgnoreCase(name) || type.textureName.equalsIgnoreCase(name)) {
                    return type;
                }
            }
        }
        return PLAINS;
    }

    public static VillagerBiomeType fromBiome(BiomeGenBase biome) {
        if (biome == null) {
            return PLAINS;
        }
        String name = biome.biomeName != null ? biome.biomeName.toLowerCase() : "";
        if (name.contains("desert") || name.contains("mesa") || name.contains("badlands")) {
            return DESERT;
        }
        if (name.contains("jungle")) {
            return JUNGLE;
        }
        if (name.contains("savanna")) {
            return SAVANNA;
        }
        if (name.contains("swamp")) {
            return SWAMP;
        }
        // 26.4 Snowy Taiga maps to SNOW; Cold Taiga and other cold/icy biomes are snowy as well.
        if (name.contains("snow") || name.contains("ice")
            || name.contains("frozen")
            || name.contains("cold")
            || biome.temperature <= 0.15F) {
            return SNOW;
        }
        if (name.contains("taiga") || name.contains("extreme hills") || name.contains("windswept")) {
            return TAIGA;
        }
        return PLAINS;
    }

    public static VillagerBiomeType fromEntity(EntityVillager villager) {
        if (villager == null || villager.worldObj == null) {
            return PLAINS;
        }
        int x = (int) Math.floor(villager.posX);
        int z = (int) Math.floor(villager.posZ);
        if (!villager.worldObj.blockExists(x, (int) Math.floor(villager.posY), z)) {
            return PLAINS;
        }
        return fromBiome(villager.worldObj.getBiomeGenForCoords(x, z));
    }
}
