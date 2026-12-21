package com.marrybye.villagertradesbackport.client.renderer.villager;

import net.minecraft.util.ResourceLocation;

import com.marrybye.villagertradesbackport.common.data.VillagerBiomeType;
import com.marrybye.villagertradesbackport.common.trade.VillagerProfession;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class VillagerTextureResolver {

    private static final ResourceLocation BASE = new ResourceLocation(
        "villagertradesbackport",
        "textures/entity/villager/villager.png");
    private static final ResourceLocation BABY_BASE = new ResourceLocation(
        "villagertradesbackport",
        "textures/entity/villager/villager_baby.png");
    private static final String[] LEVEL_NAMES = new String[] { "stone", "iron", "gold", "emerald", "diamond" };

    private VillagerTextureResolver() {}

    public static ResourceLocation getBaseTexture(boolean child) {
        return child ? BABY_BASE : BASE;
    }

    public static ResourceLocation getBiomeTexture(VillagerBiomeType type, boolean child) {
        VillagerBiomeType resolved = type != null ? type : VillagerBiomeType.PLAINS;
        return new ResourceLocation(
            "villagertradesbackport",
            "textures/entity/villager/" + (child ? "baby/" : "type/") + resolved.getTextureName() + ".png");
    }

    public static ResourceLocation getProfessionTexture(VillagerProfession profession) {
        if (profession == null || profession == VillagerProfession.NONE) {
            return null;
        }
        return new ResourceLocation(
            "villagertradesbackport",
            "textures/entity/villager/profession/" + profession.getAssetName() + ".png");
    }

    public static ResourceLocation getLevelTexture(int level) {
        int index = Math.max(0, Math.min(4, level - 1));
        return new ResourceLocation(
            "villagertradesbackport",
            "textures/entity/villager/profession_level/" + LEVEL_NAMES[index] + ".png");
    }
}
