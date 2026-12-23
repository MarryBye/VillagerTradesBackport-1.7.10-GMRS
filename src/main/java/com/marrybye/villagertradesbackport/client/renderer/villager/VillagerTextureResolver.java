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
    private static final String[] LEVEL_NAMES = new String[] { "stone", "iron", "gold", "emerald", "diamond" };

    private VillagerTextureResolver() {}

    public static ResourceLocation getBaseTexture() {
        return BASE;
    }

    /**
     * Whether the biome outfit shows its own hat under the profession outfit. Mirrors the "hat" values of the 26.4
     * villager texture metadata and the rule of VillagerProfessionLayer.
     */
    public static boolean isBiomeHatVisible(VillagerBiomeType type, VillagerProfession profession) {
        if (profession == null) {
            return true;
        }
        switch (profession) {
            case FARMER:
            case FISHERMAN:
            case FLETCHER:
            case LIBRARIAN:
            case SHEPHERD:
                return false;
            case BUTCHER:
                return type != VillagerBiomeType.DESERT && type != VillagerBiomeType.SNOW;
            default:
                return true;
        }
    }

    public static ResourceLocation getBiomeTexture(VillagerBiomeType type) {
        VillagerBiomeType resolved = type != null ? type : VillagerBiomeType.PLAINS;
        return new ResourceLocation(
            "villagertradesbackport",
            "textures/entity/villager/type/" + resolved.getTextureName() + ".png");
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
