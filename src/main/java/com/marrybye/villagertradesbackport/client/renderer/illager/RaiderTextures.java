package com.marrybye.villagertradesbackport.client.renderer.illager;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import com.marrybye.villagertradesbackport.common.data.VillagerBiomeType;
import com.marrybye.villagertradesbackport.common.entity.EntityRaider;

/**
 * The two textures of a raider for each style of clothes, for example desert_pillager.png and desert_pillager_2.png.
 */
final class RaiderTextures {

    private final Map<VillagerBiomeType, ResourceLocation[]> textures = new EnumMap<VillagerBiomeType, ResourceLocation[]>(
        VillagerBiomeType.class);

    RaiderTextures(String name) {
        for (VillagerBiomeType style : VillagerBiomeType.values()) {
            String file = style == VillagerBiomeType.PLAINS ? name : style.getTextureName() + "_" + name;
            this.textures.put(style, new ResourceLocation[] { locate(file), locate(file + "_2") });
        }
    }

    private static ResourceLocation locate(String file) {
        return new ResourceLocation("villagertradesbackport", "textures/entity/illager/" + file + ".png");
    }

    ResourceLocation get(Entity entity) {
        EntityRaider raider = (EntityRaider) entity;
        return this.textures.get(raider.getStyle())[raider.hasSecondLook() ? 1 : 0];
    }
}
