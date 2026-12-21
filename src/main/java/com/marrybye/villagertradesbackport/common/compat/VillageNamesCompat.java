package com.marrybye.villagertradesbackport.common.compat;

import net.minecraft.entity.IMerchant;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.village.MerchantRecipeList;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;
import com.marrybye.villagertradesbackport.common.data.VillagerBiomeType;
import com.marrybye.villagertradesbackport.common.data.VillagerDataIEEP;
import com.marrybye.villagertradesbackport.common.trade.VillagerProfession;
import com.marrybye.villagertradesbackport.common.trade.VillagerTradeManager;

import cpw.mods.fml.common.Loader;

/**
 * Soft bridge for Village Names. All direct VN class access is guarded by the runtime mod presence check and the
 * methods are only called on the server unless noted otherwise.
 */
public class VillageNamesCompat {

    private static final boolean IS_VILLAGE_NAMES_LOADED = Loader.isModLoaded("VillageNames");

    public static boolean isLoaded() {
        return IS_VILLAGE_NAMES_LOADED;
    }

    public static void init() {
        if (IS_VILLAGE_NAMES_LOADED) {
            VillagerTradesBackport.debug("Village Names detected; using its API without changing its configuration");
        }
    }

    public static void onVillagerDataChanged(EntityVillager villager) {
        if (!IS_VILLAGE_NAMES_LOADED || villager.worldObj == null || villager.worldObj.isRemote) {
            return;
        }
        try {
            astrotibs.villagenames.ieep.ExtendedVillager ev = astrotibs.villagenames.ieep.ExtendedVillager
                .get(villager);
            if (ev == null) {
                return;
            }
            VillagerDataIEEP data = VillagerTradeManager.getData(villager);
            VillagerProfession prof = data.getProfession();
            ev.setCareer(prof.getCareerId());
            ev.setProfessionLevel(Math.max(1, data.getLevel()));
            int vnBiome = convertBiome(data.getBiomeType());
            if (ev.getBiomeType() != vnBiome) {
                ev.setBiomeType(vnBiome);
            }
            if (ev.getSkinTone() == -99) {
                ev.setSkinTone(astrotibs.villagenames.utility.FunctionsVN.returnSkinToneForEntityLocation(villager));
            }
            sendModernSkinUpdateInternal(villager, ev);
        } catch (Throwable t) {
            VillagerTradesBackport.debug("VillageNames villager sync failed: {}", t.toString());
        }
    }

    /** Server-side hook fired when a player starts tracking a villager. */
    public static void onTrackingStarted(EntityVillager villager, EntityPlayer player) {
        if (!IS_VILLAGE_NAMES_LOADED || villager.worldObj == null || villager.worldObj.isRemote) {
            return;
        }
        sendModernSkinUpdate(villager);
    }

    public static int getVillagerLevel(IMerchant merchant, MerchantRecipeList trades) {
        if (merchant instanceof EntityVillager) {
            EntityVillager villager = (EntityVillager) merchant;
            if (VillagerTradeManager.isCustomizableVillager(villager)) {
                VillagerDataIEEP data = VillagerTradeManager.getData(villager);
                return data.getLevel();
            }
            if (IS_VILLAGE_NAMES_LOADED) {
                try {
                    int vnLevel = getVillageNamesProfessionLevel(villager);
                    if (vnLevel >= 1 && vnLevel <= 5) {
                        return vnLevel;
                    }
                } catch (Throwable t) {
                    VillagerTradesBackport.debug("VillageNames level read failed: {}", t.toString());
                }
            }
        }
        int level = 1;
        if (trades != null && !trades.isEmpty()) {
            int count = trades.size();
            if (count >= 6) {
                level = 5;
            } else if (count >= 5) {
                level = 4;
            } else if (count >= 4) {
                level = 3;
            } else if (count >= 3) {
                level = 2;
            }
        }
        return level;
    }

    public static void syncVillagerLevel(EntityVillager villager, int level) {
        if (IS_VILLAGE_NAMES_LOADED && villager.worldObj != null && !villager.worldObj.isRemote) {
            try {
                syncVillageNamesProfessionLevel(villager, level);
            } catch (Throwable t) {
                VillagerTradesBackport.debug("VillageNames level sync failed: {}", t.toString());
            }
        }
    }

    public static void sendModernSkinUpdate(EntityVillager villager) {
        if (!IS_VILLAGE_NAMES_LOADED || villager.worldObj == null || villager.worldObj.isRemote) {
            return;
        }
        try {
            astrotibs.villagenames.ieep.ExtendedVillager ev = astrotibs.villagenames.ieep.ExtendedVillager
                .get(villager);
            if (ev == null) {
                return;
            }
            if (ev.getBiomeType() == -1) {
                ev.setBiomeType(astrotibs.villagenames.utility.FunctionsVN.returnBiomeTypeForEntityLocation(villager));
            }
            if (ev.getSkinTone() == -99) {
                ev.setSkinTone(astrotibs.villagenames.utility.FunctionsVN.returnSkinToneForEntityLocation(villager));
            }
            sendModernSkinUpdateInternal(villager, ev);
        } catch (Throwable t) {
            VillagerTradesBackport.debug("VillageNames skin update failed: {}", t.toString());
        }
    }

    private static void sendModernSkinUpdateInternal(EntityVillager villager,
        astrotibs.villagenames.ieep.ExtendedVillager ev) {
        cpw.mods.fml.common.network.NetworkRegistry.TargetPoint targetPoint = new cpw.mods.fml.common.network.NetworkRegistry.TargetPoint(
            villager.dimension,
            villager.posX,
            villager.posY,
            villager.posZ,
            80.0D);
        astrotibs.villagenames.VillageNames.VNNetworkWrapper.sendToAllAround(
            new astrotibs.villagenames.network.MessageModernVillagerSkin(
                villager.getEntityId(),
                villager.getProfession(),
                ev.getCareer(),
                ev.getBiomeType(),
                ev.getProfessionLevel(),
                ev.getSkinTone()),
            targetPoint);
    }

    /** Maps our 1.14 biome variant to Village Names' biome type id using its own biome table. */
    public static int convertBiome(VillagerBiomeType type) {
        if (type == null) {
            return 0;
        }
        if (!IS_VILLAGE_NAMES_LOADED) {
            return 0;
        }
        try {
            net.minecraft.world.biome.BiomeGenBase biome;
            switch (type) {
                case DESERT:
                    biome = net.minecraft.world.biome.BiomeGenBase.desert;
                    break;
                case JUNGLE:
                    biome = net.minecraft.world.biome.BiomeGenBase.jungle;
                    break;
                case SAVANNA:
                    biome = net.minecraft.world.biome.BiomeGenBase.savanna;
                    break;
                case SNOW:
                    biome = net.minecraft.world.biome.BiomeGenBase.icePlains;
                    break;
                case SWAMP:
                    biome = net.minecraft.world.biome.BiomeGenBase.swampland;
                    break;
                case TAIGA:
                    biome = net.minecraft.world.biome.BiomeGenBase.taiga;
                    break;
                case PLAINS:
                default:
                    biome = net.minecraft.world.biome.BiomeGenBase.plains;
                    break;
            }
            return astrotibs.villagenames.utility.FunctionsVN.biomeToSkinType(biome);
        } catch (Throwable t) {
            VillagerTradesBackport.debug("VillageNames biome conversion failed: {}", t.toString());
            return 0;
        }
    }

    private static int getVillageNamesProfessionLevel(EntityVillager villager) {
        astrotibs.villagenames.ieep.ExtendedVillager ev = astrotibs.villagenames.ieep.ExtendedVillager.get(villager);
        return ev != null ? ev.getProfessionLevel() : -1;
    }

    private static void syncVillageNamesProfessionLevel(EntityVillager villager, int level) {
        astrotibs.villagenames.ieep.ExtendedVillager ev = astrotibs.villagenames.ieep.ExtendedVillager.get(villager);
        if (ev != null && ev.getProfessionLevel() != level) {
            ev.setProfessionLevel(level);
            sendModernSkinUpdate(villager);
        }
    }
}
