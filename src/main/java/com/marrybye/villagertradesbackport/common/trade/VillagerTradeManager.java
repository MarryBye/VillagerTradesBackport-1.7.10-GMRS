package com.marrybye.villagertradesbackport.common.trade;

import java.util.List;

import net.minecraft.entity.ai.EntityAIAvoidEntity;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.WorldServer;

import com.marrybye.villagertradesbackport.Config;
import com.marrybye.villagertradesbackport.VillagerTradesBackport;
import com.marrybye.villagertradesbackport.common.compat.NeorismCompat;
import com.marrybye.villagertradesbackport.common.compat.VillageNamesCompat;
import com.marrybye.villagertradesbackport.common.data.VillagerBiomeType;
import com.marrybye.villagertradesbackport.common.data.VillagerDataIEEP;
import com.marrybye.villagertradesbackport.common.network.ModNetwork;
import com.marrybye.villagertradesbackport.common.network.PacketSyncVillagerData;
import com.marrybye.villagertradesbackport.common.poi.PoiEntry;
import com.marrybye.villagertradesbackport.common.poi.WorkstationPoiData;
import com.marrybye.villagertradesbackport.mixins.AccessorEntityVillager;
import com.marrybye.villagertradesbackport.mixins.AccessorMerchantRecipe;

import cpw.mods.fml.common.Loader;

public class VillagerTradeManager {

    public static final boolean IS_VILLAGE_NAMES_LOADED = Loader.isModLoaded("VillageNames");

    public static final int XP_LEVEL_1 = 0;
    public static final int XP_LEVEL_2 = 10;
    public static final int XP_LEVEL_3 = 70;
    public static final int XP_LEVEL_4 = 150;
    public static final int XP_LEVEL_5 = 250;
    public static final int LEVEL_UP_REST_TICKS = 200;

    public static int getMinXpForLevel(int level) {
        switch (level) {
            case 1:
                return XP_LEVEL_1;
            case 2:
                return XP_LEVEL_2;
            case 3:
                return XP_LEVEL_3;
            case 4:
                return XP_LEVEL_4;
            default:
                return XP_LEVEL_5;
        }
    }

    public static int getMaxXpForLevel(int level) {
        switch (level) {
            case 1:
                return XP_LEVEL_2;
            case 2:
                return XP_LEVEL_3;
            case 3:
                return XP_LEVEL_4;
            case 4:
                return XP_LEVEL_5;
            default:
                return XP_LEVEL_5;
        }
    }

    public static int getLevelFromXp(int xp) {
        return VillagerDataIEEP.computeLevel(xp);
    }

    /**
     * A villager is managed when it is a vanilla villager (professions 0..4, or 5 for the VillageNames nitwit) and
     * is not a custom faction villager such as the Neorism converted villager. Profession ID 6 is never claimed by
     * this mod and stays available for other mods.
     */
    public static boolean isCustomizableVillager(EntityVillager villager) {
        if (villager == null || !Config.enableTrading) {
            return false;
        }
        if (isNeorismConvertedVillager(villager)) {
            return false;
        }
        int prof = villager.getProfession();
        if (prof >= 0 && prof <= 4) {
            return true;
        }
        if (prof == 5 && IS_VILLAGE_NAMES_LOADED) {
            return true;
        }
        return false;
    }

    private static boolean isNeorismConvertedVillager(EntityVillager villager) {
        for (Class<?> type = villager.getClass(); type != null
            && type != EntityVillager.class; type = type.getSuperclass()) {
            if ("com.marrybye.neorism.common.entity.converted.EntityConvertedVillager".equals(type.getName())) {
                return true;
            }
        }
        return false;
    }

    public static VillagerDataIEEP getData(EntityVillager villager) {
        return VillagerDataIEEP.get(villager);
    }

    public static VillagerProfession getProfession(EntityVillager villager) {
        if (!isCustomizableVillager(villager)) {
            return null;
        }
        return getData(villager).getProfession();
    }

    public static void setProfession(EntityVillager villager, VillagerProfession prof) {
        VillagerProfession target = prof != null ? prof : VillagerProfession.NONE;
        VillagerDataIEEP data = getData(villager);
        data.setProfession(target);
        data.setManaged(true);
        if (data.getRawBiomeType() == null) {
            data.setBiomeType(VillagerBiomeType.fromEntity(villager));
        }
        villager.setProfession(target.getVanillaProfession());
        if (!target.isRealProfession()) {
            ((AccessorEntityVillager) villager).setBuyingList(new MerchantRecipeList());
        }
        VillageNamesCompat.onVillagerDataChanged(villager);
        syncToTracking(villager);
    }

    public static int getVillagerXp(EntityVillager villager) {
        return getData(villager).getXp();
    }

    public static void setVillagerXp(EntityVillager villager, int xp) {
        VillagerDataIEEP data = getData(villager);
        data.setXp(xp);
        VillageNamesCompat.syncVillagerLevel(villager, data.getLevel());
        syncToTracking(villager);
    }

    /**
     * Server-side one-time initialization and legacy migration. Preserves vanilla / saved buying lists and maps
     * legacy professions instead of resetting every villager to unemployed.
     */
    public static void ensureInitialized(EntityVillager villager) {
        if (villager == null || villager.worldObj == null || villager.worldObj.isRemote) {
            return;
        }
        if (!isCustomizableVillager(villager)) {
            return;
        }
        VillagerDataIEEP data = getData(villager);
        if (data.isManaged()) {
            data.setProfession(data.getProfession());
            villager.setProfession(
                data.getProfession()
                    .getVanillaProfession());
            if (data.getRawBiomeType() == null) {
                data.setBiomeType(VillagerBiomeType.fromEntity(villager));
            }
            return;
        }

        data.setManaged(true);
        if (data.getRawBiomeType() == null) {
            data.setBiomeType(VillagerBiomeType.fromEntity(villager));
        }
        boolean migrated = data.migrateLegacyTags(villager);
        if (migrated) {
            villager.setProfession(
                data.getProfession()
                    .getVanillaProfession());
            if (!data.getProfession()
                .isRealProfession()) {
                if (((AccessorEntityVillager) villager).getBuyingList() == null) {
                    ((AccessorEntityVillager) villager).setBuyingList(new MerchantRecipeList());
                }
            }
            VillageNamesCompat.onVillagerDataChanged(villager);
            VillagerTradesBackport.debug(
                "Migrated villager {} to profession {} (xp={})",
                villager.getEntityId(),
                data.getProfession(),
                data.getXp());
            return;
        }

        if (villager.isChild()) {
            data.setProfession(VillagerProfession.NONE);
            villager.setProfession(VillagerProfession.NONE.getVanillaProfession());
            if (((AccessorEntityVillager) villager).getBuyingList() == null) {
                ((AccessorEntityVillager) villager).setBuyingList(new MerchantRecipeList());
            }
            return;
        }

        int vanillaProfession = villager.getProfession();
        if (vanillaProfession == 5 && IS_VILLAGE_NAMES_LOADED) {
            data.setProfession(VillagerProfession.NITWIT);
            villager.setProfession(VillagerProfession.NITWIT.getVanillaProfession());
            if (((AccessorEntityVillager) villager).getBuyingList() == null) {
                ((AccessorEntityVillager) villager).setBuyingList(new MerchantRecipeList());
            }
        } else {
            VillagerProfession mapped = VillagerProfession.fromVanillaProfession(vanillaProfession);
            data.setProfession(mapped);
            villager.setProfession(mapped.getVanillaProfession());
            MerchantRecipeList buyingList = ((AccessorEntityVillager) villager).getBuyingList();
            if (buyingList == null) {
                if (mapped.isRealProfession()) {
                    initVillagerTrades(villager);
                } else {
                    ((AccessorEntityVillager) villager).setBuyingList(new MerchantRecipeList());
                }
            }
        }
        VillageNamesCompat.onVillagerDataChanged(villager);
        VillagerTradesBackport.debug("Initialized villager {} as {}", villager.getEntityId(), data.getProfession());
    }

    /**
     * Initializes trades for a vanilla/VillageNames villager with 2 trades from Tier 1.
     */
    public static void initVillagerTrades(EntityVillager villager) {
        AccessorEntityVillager acc = (AccessorEntityVillager) villager;
        VillagerProfession prof = getData(villager).getProfession();

        if (!prof.isRealProfession()) {
            acc.setBuyingList(new MerchantRecipeList());
            return;
        }

        MerchantRecipeList list = new MerchantRecipeList();
        VillagerDataIEEP tradeData = getData(villager);
        if (tradeData.getRawBiomeType() == null) {
            tradeData.setBiomeType(VillagerBiomeType.fromEntity(villager));
        }
        List<MerchantRecipe> tier1Trades = ProfessionTrades
            .generateTradesForTier(prof, 1, villager.getRNG(), 2, list, tradeData.getBiomeType());
        for (MerchantRecipe r : tier1Trades) {
            list.add(r);
        }

        acc.setBuyingList(list);
        tradeData.setXp(0);
        VillagerTradesBackport
            .debug("Initialized tier 1 trades for villager {} as {}", villager.getEntityId(), prof.getTitle());
    }

    /**
     * Called on the server when a trade is used. Increments XP, checks for level up and unlocks new tier trades.
     */
    public static boolean onTradeUsed(EntityVillager villager, MerchantRecipe recipe, EntityPlayer player) {
        if (!isCustomizableVillager(villager) || villager.worldObj == null || villager.worldObj.isRemote) {
            return false;
        }
        if (isTradeLocked(villager)) {
            return false;
        }
        ((AccessorEntityVillager) villager).setNeedsInitilization(false);

        VillagerDataIEEP tradeData = getData(villager);
        int currentXp = tradeData.getXp();
        int oldLevel = tradeData.getLevel();

        int tradeXp = (recipe instanceof ITradeOffer) ? ((ITradeOffer) recipe).getVillagerXp() : 1;
        int newXp = currentXp;
        int newLevel = oldLevel;
        boolean leveledUp = false;

        if (Config.enableLeveling) {
            newXp = currentXp + tradeXp;
            tradeData.setXp(newXp);
            newLevel = tradeData.getLevel();
            leveledUp = newLevel > oldLevel;
            if (leveledUp) {
                performLevelUp(villager, oldLevel, newLevel);
                // 26.4 Villager.rewardTradeXp: regeneration I for 200 ticks on every career level up.
                villager.addPotionEffect(new PotionEffect(Potion.regeneration.id, 200, 0));
                startLevelUpRest(villager, LEVEL_UP_REST_TICKS);
            }
            VillageNamesCompat.syncVillagerLevel(villager, newLevel);
            syncToTracking(villager);
        }

        if (Config.enableReputation && player != null) {
            getData(villager).getGossip()
                .add(
                    player.getUniqueID(),
                    com.marrybye.villagertradesbackport.common.reputation.GossipType.TRADING,
                    com.marrybye.villagertradesbackport.common.reputation.GossipType.REPUTATION_CHANGE_PER_TRADE);
        }
        EntityPlayer customer = player != null ? player : villager.getCustomer();
        if (customer != null) {
            updateSpecialPrices(villager, customer);
        }

        // Spawn a single orb with the total 3-6 XP (plus 5 on level up), matching 26.4 rewardTradeXp.
        if (Config.enablePlayerXp) {
            int playerExp = 3 + villager.getRNG()
                .nextInt(4);
            if (leveledUp) {
                playerExp += 5;
            }
            villager.worldObj.spawnEntityInWorld(
                new EntityXPOrb(villager.worldObj, villager.posX, villager.posY + 0.5D, villager.posZ, playerExp));
        }

        VillagerTradesBackport.debug(
            "Villager {} used trade for {} XP: {} -> {} XP, level {} -> {}",
            villager.getEntityId(),
            tradeXp,
            currentXp,
            newXp,
            oldLevel,
            newLevel);
        return leveledUp;
    }

    public static boolean isTradeLocked(EntityVillager villager) {
        if (villager == null || villager.worldObj == null || !isCustomizableVillager(villager)) {
            return false;
        }
        VillagerDataIEEP data = getData(villager);
        long until = data.getTradeLockUntil();
        if (until <= 0L) {
            return false;
        }
        if (villager.worldObj.getTotalWorldTime() >= until) {
            data.setTradeLockUntil(0L);
            return false;
        }
        return true;
    }

    /** Makes the villager stand still and unavailable for trading during its level-up regeneration effect. */
    public static void startLevelUpRest(EntityVillager villager, int ticks) {
        if (villager == null || villager.worldObj == null) {
            return;
        }
        getData(villager).setTradeLockUntil(villager.worldObj.getTotalWorldTime() + Math.max(1, ticks));
        if (villager.getNavigator() != null) {
            villager.getNavigator()
                .clearPathEntity();
        }
        villager.motionX = 0.0D;
        villager.motionZ = 0.0D;
    }

    public static void performLevelUp(EntityVillager villager, int fromLevel, int toLevel) {
        AccessorEntityVillager acc = (AccessorEntityVillager) villager;
        VillagerProfession prof = getData(villager).getProfession();
        if (!prof.isRealProfession()) {
            return;
        }

        MerchantRecipeList buyList = acc.getBuyingList();
        if (buyList == null) {
            buyList = new MerchantRecipeList();
            acc.setBuyingList(buyList);
        }

        VillagerDataIEEP levelData = getData(villager);
        if (levelData.getRawBiomeType() == null) {
            levelData.setBiomeType(VillagerBiomeType.fromEntity(villager));
        }
        for (int lvl = fromLevel + 1; lvl <= toLevel; lvl++) {
            List<MerchantRecipe> newTrades = ProfessionTrades
                .generateTradesForTier(prof, lvl, villager.getRNG(), 2, buyList, levelData.getBiomeType());
            for (MerchantRecipe r : newTrades) {
                buyList.add(r);
            }
        }

        VillageNamesCompat.onVillagerDataChanged(villager);
        VillageNamesCompat.syncVillagerLevel(villager, toLevel);
        syncToTracking(villager);
        VillagerTradesBackport
            .debug("Villager {} leveled up from {} to {} ({})", villager.getEntityId(), fromLevel, toLevel, prof);

        // Vanilla EntityVillager.useRecipe already plays mob.villager.yes; only play particles here.
        villager.worldObj.setEntityState(villager, (byte) 14);
    }

    public static void restockAllTrades(MerchantRecipeList buyList) {
        if (buyList == null) {
            return;
        }
        for (Object obj : (List<?>) buyList) {
            if (obj instanceof MerchantRecipe) {
                MerchantRecipe mr = (MerchantRecipe) obj;
                if (mr instanceof ITradeOffer) {
                    ((ITradeOffer) mr).updateDemand();
                }
                ((AccessorMerchantRecipe) mr).setToolUses(0);
            }
        }
    }

    public static boolean isRecipeDuplicate(MerchantRecipe existing, MerchantRecipe candidate) {
        if (existing == null || candidate == null) return false;

        ItemStack existingSell = existing.getItemToSell();
        ItemStack candidateSell = candidate.getItemToSell();
        ItemStack existingBuy1 = existing.getItemToBuy();
        ItemStack candidateBuy1 = candidate.getItemToBuy();
        ItemStack existingBuy2 = existing.getSecondItemToBuy();
        ItemStack candidateBuy2 = candidate.getSecondItemToBuy();

        if (existingSell == null || candidateSell == null || existingBuy1 == null || candidateBuy1 == null) {
            return false;
        }
        if (!isSameSell(existingSell, candidateSell)) {
            return false;
        }
        return isSameBuy(existingBuy1, candidateBuy1) && isSameBuy(existingBuy2, candidateBuy2);
    }

    private static boolean isSameBuy(ItemStack a, ItemStack b) {
        if (a == null || b == null) {
            return a == b;
        }
        if (a.getItem() != b.getItem()) {
            return false;
        }
        if (a.getItemDamage() != b.getItemDamage()) {
            return false;
        }
        return ItemStack.areItemStackTagsEqual(a, b);
    }

    private static boolean isSameSell(ItemStack a, ItemStack b) {
        if (a.getItem() != b.getItem()) {
            return false;
        }
        if (a.getItem() == Items.enchanted_book) {
            return areEnchantedBooksEquivalent(a, b);
        }
        if (a.getItem() == Items.map) {
            String n1 = a.getDisplayName();
            String n2 = b.getDisplayName();
            return n1 != null && n1.equals(n2);
        }
        if (a.isItemStackDamageable()) {
            if (!a.isItemEnchanted() && !b.isItemEnchanted()) {
                return true;
            }
            if (a.isItemEnchanted() && b.isItemEnchanted()) {
                return areEnchantmentTagsEqual(a, b);
            }
            return false;
        }
        return a.getItemDamage() == b.getItemDamage() && ItemStack.areItemStackTagsEqual(a, b);
    }

    public static boolean areEnchantedBooksEquivalent(ItemStack b1, ItemStack b2) {
        if (b1 == null || b2 == null) return false;
        NBTTagCompound tag1 = b1.getTagCompound();
        NBTTagCompound tag2 = b2.getTagCompound();
        if (tag1 == null || tag2 == null) return tag1 == tag2;
        NBTTagList list1 = tag1.getTagList("StoredEnchantments", 10);
        NBTTagList list2 = tag2.getTagList("StoredEnchantments", 10);
        if (list1.tagCount() == 0 || list2.tagCount() == 0) return false;

        NBTTagCompound ench1 = list1.getCompoundTagAt(0);
        NBTTagCompound ench2 = list2.getCompoundTagAt(0);
        return ench1.getShort("id") == ench2.getShort("id");
    }

    public static boolean areEnchantmentTagsEqual(ItemStack i1, ItemStack i2) {
        if (i1 == null || i2 == null) return false;
        NBTTagCompound tag1 = i1.getTagCompound();
        NBTTagCompound tag2 = i2.getTagCompound();
        if (tag1 == null || tag2 == null) return tag1 == tag2;
        NBTTagList list1 = tag1.getTagList("ench", 10);
        NBTTagList list2 = tag2.getTagList("ench", 10);
        return list1.equals(list2);
    }

    public static boolean isRecipeDuplicateOfAny(List<?> list, MerchantRecipe candidate) {
        if (list == null || candidate == null) return false;
        for (Object obj : list) {
            if (obj instanceof MerchantRecipe) {
                if (isRecipeDuplicate((MerchantRecipe) obj, candidate)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static void ensureAiTasks(EntityVillager villager) {
        if (villager == null || villager.worldObj == null || villager.worldObj.isRemote) {
            return;
        }
        if (!isCustomizableVillager(villager)) {
            return;
        }
        VillagerDataIEEP data = getData(villager);
        if (data.areAiTasksAdded()) {
            return;
        }
        data.setAiTasksAdded(true);
        villager.tasks.addTask(0, new com.marrybye.villagertradesbackport.common.ai.EntityAILevelUpRest(villager));
        villager.tasks.addTask(2, new com.marrybye.villagertradesbackport.common.ai.EntityAIClaimWorkstation(villager));
        villager.tasks.addTask(2, new com.marrybye.villagertradesbackport.common.ai.EntityAIWorkAtStation(villager));
        // 26.4 VillagerHostilesSensor: villagers keep away from raiders.
        villager.tasks.addTask(
            1,
            new EntityAIAvoidEntity(
                villager,
                com.marrybye.villagertradesbackport.common.entity.EntityRaider.class,
                12.0F,
                0.6D,
                0.6D));
        VillagerTradesBackport.debug("Added workstation AI tasks to villager {}", villager.getEntityId());
    }

    public static void handleDailyReset(EntityVillager villager) {
        if (villager == null || villager.worldObj == null || villager.worldObj.isRemote) {
            return;
        }
        VillagerDataIEEP data = getData(villager);
        long day = villager.worldObj.getWorldTime() / 24000L;
        if (data.getLastRestockDay() != day) {
            data.setLastRestockDay(day);
            data.setRestocksToday(0);
        }
    }

    public static void maybeDecayGossip(EntityVillager villager, long worldTime) {
        if (!Config.enableReputation) {
            return;
        }
        VillagerDataIEEP data = getData(villager);
        long last = data.getLastGossipDecayTick();
        if (last == 0L || worldTime < last || worldTime - last >= 24000L) {
            if (last != 0L && worldTime >= last) {
                data.getGossip()
                    .decay();
            }
            data.setLastGossipDecayTick(worldTime);
        }
    }

    public static boolean shareGossip(EntityVillager source, EntityVillager target) {
        if (!Config.enableReputation || !Config.enableGossipSharing || source == null || target == null) {
            return false;
        }
        VillagerDataIEEP sourceData = getData(source);
        if (sourceData.getGossip()
            .isEmpty()) {
            return false;
        }
        VillagerDataIEEP targetData = getData(target);
        int transferred = targetData.getGossip()
            .transferFrom(sourceData.getGossip(), source.getRNG(), 10);
        if (transferred > 0) {
            VillagerTradesBackport.debug(
                "Villager {} shared gossip with {} ({} topics)",
                source.getEntityId(),
                target.getEntityId(),
                transferred);
            return true;
        }
        return false;
    }

    /** Hero of the Village gift handling; wired with the potion effect implementation. */
    public static void tryGiveHeroGift(EntityVillager villager) {
        if (villager == null || villager.worldObj == null || villager.worldObj.isRemote) {
            return;
        }
        com.marrybye.villagertradesbackport.common.potion.HeroOfVillageGifts.tick(villager);
    }

    public static boolean needsRestock(MerchantRecipeList buyList) {
        if (buyList == null) {
            return false;
        }
        for (Object obj : (List<?>) buyList) {
            if (obj instanceof MerchantRecipe) {
                MerchantRecipe mr = (MerchantRecipe) obj;
                if (((AccessorMerchantRecipe) mr).getToolUses() > 0 || mr.isRecipeDisabled()) {
                    return true;
                }
            }
        }
        return false;
    }

    public static void claimWorkstation(EntityVillager villager,
        com.marrybye.villagertradesbackport.common.poi.PoiEntry entry) {
        if (villager == null || villager.worldObj == null || villager.worldObj.isRemote || entry == null) {
            return;
        }
        VillagerDataIEEP data = getData(villager);
        if (data.hasJobSite()) {
            return;
        }
        com.marrybye.villagertradesbackport.common.poi.WorkstationPoiData poi = com.marrybye.villagertradesbackport.common.poi.WorkstationPoiData
            .get(villager.worldObj);
        if (poi == null || poi.getPoiAt(villager.worldObj, entry.x, entry.y, entry.z) == null) {
            return;
        }
        if (!poi.claim(entry, villager.getUniqueID())) {
            return;
        }
        VillagerProfession previous = data.getProfession();
        boolean replaceFreshProfession = previous.isRealProfession() && data.getXp() == 0;
        data.setJobSite(entry.x, entry.y, entry.z, villager.dimension);
        if (!previous.isRealProfession() || replaceFreshProfession) {
            setProfession(villager, entry.profession);
            getData(villager).setXp(0);
            initVillagerTrades(villager);
            VillageNamesCompat.onVillagerDataChanged(villager);
            syncToTracking(villager);
            villager.worldObj.playSoundAtEntity(villager, "mob.villager.yes", 1.0F, 1.0F);
            villager.worldObj.setEntityState(villager, (byte) 14);
            VillagerTradesBackport.debug(
                "Villager {} claimed workstation at {}, {}, {} as {}",
                villager.getEntityId(),
                entry.x,
                entry.y,
                entry.z,
                entry.profession);
        } else {
            VillageNamesCompat.onVillagerDataChanged(villager);
            syncToTracking(villager);
            villager.worldObj.playSoundAtEntity(villager, "mob.villager.yes", 1.0F, 1.0F);
            VillagerTradesBackport.debug(
                "Villager {} reattached locked profession {} to workstation at {}, {}, {}",
                villager.getEntityId(),
                previous,
                entry.x,
                entry.y,
                entry.z);
        }
    }

    /**
     * Checks that the POI index still lists the villager as the owner of its job site and claims it again when it is
     * free. Returns false when another villager took it over, for example while this one was a zombie.
     */
    public static boolean confirmJobSiteOwnership(EntityVillager villager) {
        VillagerDataIEEP data = getData(villager);
        WorkstationPoiData poi = WorkstationPoiData.get(villager.worldObj);
        if (poi == null || !data.hasJobSite()) {
            return false;
        }
        int x = data.getJobSiteX();
        int y = data.getJobSiteY();
        int z = data.getJobSiteZ();
        PoiEntry entry = poi.getPoiAt(villager.worldObj, x, y, z);
        if (entry == null) {
            poi.onBlockChanged(villager.worldObj, x, y, z);
            entry = poi.getPoiAt(villager.worldObj, x, y, z);
        }
        if (entry == null) {
            return false;
        }
        return villager.getUniqueID()
            .equals(entry.ownerVillagerId) || poi.claim(entry, villager.getUniqueID());
    }

    public static void handleJobSiteLost(EntityVillager villager) {
        if (villager == null || villager.worldObj == null || villager.worldObj.isRemote) {
            return;
        }
        VillagerDataIEEP data = getData(villager);
        if (!data.hasJobSite()) {
            return;
        }
        int x = data.getJobSiteX();
        int y = data.getJobSiteY();
        int z = data.getJobSiteZ();
        data.clearJobSite();
        com.marrybye.villagertradesbackport.common.poi.WorkstationPoiData poi = com.marrybye.villagertradesbackport.common.poi.WorkstationPoiData
            .get(villager.worldObj);
        if (poi != null) {
            com.marrybye.villagertradesbackport.common.poi.PoiEntry entry = poi.getPoiAt(villager.worldObj, x, y, z);
            if (entry != null) {
                poi.release(entry, villager.getUniqueID());
            }
            poi.releaseOwner(villager.getUniqueID());
        }
        VillagerTradesBackport.debug("Villager {} lost workstation at {}, {}, {}", villager.getEntityId(), x, y, z);
        if (data.getXp() == 0) {
            setProfession(villager, VillagerProfession.NONE);
            ((AccessorEntityVillager) villager).setBuyingList(new MerchantRecipeList());
            villager.worldObj.setEntityState(villager, (byte) 13);
            villager.worldObj.playSoundAtEntity(villager, "mob.villager.no", 1.0F, 1.0F);
        } else {
            villager.setProfession(
                data.getProfession()
                    .getVanillaProfession());
            VillageNamesCompat.onVillagerDataChanged(villager);
            syncToTracking(villager);
        }
    }

    public static void onVillagerDeath(EntityVillager villager) {
        if (villager == null || villager.worldObj == null || villager.worldObj.isRemote) {
            return;
        }
        com.marrybye.villagertradesbackport.common.poi.WorkstationPoiData poi = com.marrybye.villagertradesbackport.common.poi.WorkstationPoiData
            .get(villager.worldObj);
        if (poi != null) {
            poi.releaseOwner(villager.getUniqueID());
        }
    }

    public static boolean restockAtWorkstation(EntityVillager villager, int x, int y, int z) {
        if (villager == null || villager.worldObj == null || villager.worldObj.isRemote) {
            return false;
        }
        VillagerDataIEEP data = getData(villager);
        VillagerProfession profession = data.getProfession();
        if (!profession.isRealProfession()) {
            return false;
        }
        if (!villager.worldObj.blockExists(x, y, z)) {
            return false;
        }
        net.minecraft.block.Block block = villager.worldObj.getBlock(x, y, z);
        int meta = villager.worldObj.getBlockMetadata(x, y, z);
        if (com.marrybye.villagertradesbackport.common.trade.WorkstationRegistry.getProfession(block, meta)
            != profession) {
            handleJobSiteLost(villager);
            return false;
        }
        MerchantRecipeList buyList = ((AccessorEntityVillager) villager).getBuyingList();
        if (buyList == null) {
            return false;
        }
        restockAllTrades(buyList);
        EntityPlayer customer = villager.getCustomer();
        if (customer != null) {
            updateSpecialPrices(villager, customer);
        }
        data.setRestocksToday(data.getRestocksToday() + 1);
        data.setLastRestockTick(villager.worldObj.getWorldTime());
        String sound = workSoundFor(profession);
        if (sound != null) {
            villager.worldObj.playSoundEffect(
                x + 0.5D,
                y + 0.5D,
                z + 0.5D,
                sound,
                0.8F,
                0.9F + villager.getRNG()
                    .nextFloat() * 0.2F);
        }
        villager.worldObj.setEntityState(villager, (byte) 14);
        syncToTracking(villager);
        VillagerTradesBackport.debug(
            "Villager {} restocked trades ({}/{})",
            villager.getEntityId(),
            data.getRestocksToday(),
            Config.restocksPerDay);
        return true;
    }

    public static String workSoundFor(VillagerProfession profession) {
        if (profession == null) {
            return null;
        }
        switch (profession) {
            case ARMORER:
            case TOOLSMITH:
            case WEAPONSMITH:
                return "random.anvil_use";
            case BUTCHER:
                return "mob.cow.say";
            case CARTOGRAPHER:
            case LIBRARIAN:
                return "random.click";
            case CLERIC:
                return "random.fizz";
            case FARMER:
                return "step.grass";
            case FISHERMAN:
                return "random.splash";
            case FLETCHER:
                return "random.bow";
            case LEATHERWORKER:
            case SHEPHERD:
                return "step.cloth";
            case MASON:
                return "dig.stone";
            default:
                return "random.click";
        }
    }

    public static void updateSpecialPrices(EntityVillager villager, EntityPlayer player) {
        if (villager == null || player == null || !isCustomizableVillager(villager)) {
            return;
        }
        MerchantRecipeList recipes = villager.getRecipes(player);
        if (recipes == null) {
            return;
        }
        int reputation = 0;
        if (Config.enableReputation) {
            reputation = getData(villager).getGossip()
                .getReputation(player.getUniqueID());
        }
        double heroModifier = com.marrybye.villagertradesbackport.common.potion.ModPotions
            .getHeroOfVillageModifier(player);
        boolean hunterDiscount = NeorismCompat.hasHunterDiscount(villager, player);
        for (Object obj : recipes) {
            if (!(obj instanceof MerchantRecipe) || !(obj instanceof ITradeOffer)) {
                continue;
            }
            ITradeOffer offer = (ITradeOffer) obj;
            offer.resetSpecialPriceDiff();
            if (reputation != 0) {
                offer.addToSpecialPriceDiff(-(int) Math.floor(reputation * (double) offer.getPriceMultiplier()));
            }
            if (heroModifier > 0.0D) {
                int costReduction = (int) Math.floor(heroModifier * offer.getBaseCostCount());
                offer.addToSpecialPriceDiff(-Math.max(costReduction, 1));
            }
            if (hunterDiscount && ((MerchantRecipe) obj).getItemToBuy()
                .getItem() == Items.emerald) {
                offer.addToSpecialPriceDiff(-NeorismCompat.getHunterDiscount(offer.getBaseCostCount()));
            }
        }
    }

    public static void captureVillagerForZombie(EntityZombie zombie, EntityVillager villager) {
        if (zombie == null || villager == null || zombie.worldObj == null || zombie.worldObj.isRemote) {
            return;
        }
        if (!isCustomizableVillager(villager)) {
            return;
        }
        NBTTagCompound wrapper = new NBTTagCompound();
        VillagerDataIEEP data = getData(villager);
        wrapper.setTag("Data", data.writeSnapshot());
        MerchantRecipeList offers = ((AccessorEntityVillager) villager).getBuyingList();
        if (offers != null) {
            wrapper.setTag("Offers", offers.getRecipiesAsTags());
        }
        if (villager.hasCustomNameTag()) {
            wrapper.setString("CustomName", villager.getCustomNameTag());
        }
        zombie.getEntityData()
            .setTag("VTB_VillagerSnapshot", wrapper);
        onVillagerDeath(villager);
        VillagerTradesBackport
            .debug("Saved villager {} snapshot on zombie {}", villager.getEntityId(), zombie.getEntityId());
    }

    public static void applyZombieSnapshotOnCure(EntityVillager cured, EntityZombie zombie) {
        if (cured == null || zombie == null || cured.worldObj == null || cured.worldObj.isRemote) {
            return;
        }
        NBTTagCompound zombieData = zombie.getEntityData();
        if (zombieData.hasKey("VTB_VillagerSnapshot", 10)) {
            NBTTagCompound wrapper = zombieData.getCompoundTag("VTB_VillagerSnapshot");
            VillagerDataIEEP data = getData(cured);
            data.readSnapshot(wrapper.getCompoundTag("Data"));
            data.setManaged(true);
            if (data.getRawBiomeType() == null) {
                data.setBiomeType(VillagerBiomeType.fromEntity(cured));
            }
            if (wrapper.hasKey("Offers", 10)) {
                MerchantRecipeList offers = new MerchantRecipeList(wrapper.getCompoundTag("Offers"));
                ((AccessorEntityVillager) cured).setBuyingList(offers);
            } else if (!data.getProfession()
                .isRealProfession()) {
                    ((AccessorEntityVillager) cured).setBuyingList(new MerchantRecipeList());
                }
            if (wrapper.hasKey("CustomName")) {
                cured.setCustomNameTag(wrapper.getString("CustomName"));
            }
            cured.setProfession(
                data.getProfession()
                    .getVanillaProfession());
            VillageNamesCompat.onVillagerDataChanged(cured);
            VillagerTradesBackport.debug(
                "Restored villager {} from zombie snapshot (profession={}, xp={})",
                cured.getEntityId(),
                data.getProfession(),
                data.getXp());
        }
        String curingUuid = zombieData.getString("VTB_CuringPlayer");
        if (curingUuid != null && !curingUuid.isEmpty()) {
            try {
                java.util.UUID playerId = java.util.UUID.fromString(curingUuid);
                VillagerDataIEEP curedData = getData(cured);
                curedData.getGossip()
                    .add(
                        playerId,
                        com.marrybye.villagertradesbackport.common.reputation.GossipType.MAJOR_POSITIVE,
                        com.marrybye.villagertradesbackport.common.reputation.GossipType.REPUTATION_CHANGE_PER_EVERLASTING_MEMORY);
                curedData.getGossip()
                    .add(
                        playerId,
                        com.marrybye.villagertradesbackport.common.reputation.GossipType.MINOR_POSITIVE,
                        com.marrybye.villagertradesbackport.common.reputation.GossipType.REPUTATION_CHANGE_PER_EVENT);
                @SuppressWarnings("unchecked")
                List<EntityVillager> nearby = cured.worldObj
                    .getEntitiesWithinAABB(EntityVillager.class, cured.boundingBox.expand(16.0D, 8.0D, 16.0D));
                for (EntityVillager other : nearby) {
                    if (other != cured && other.isEntityAlive() && isCustomizableVillager(other)) {
                        getData(other).getGossip()
                            .add(
                                playerId,
                                com.marrybye.villagertradesbackport.common.reputation.GossipType.MINOR_POSITIVE,
                                com.marrybye.villagertradesbackport.common.reputation.GossipType.REPUTATION_CHANGE_PER_EVENT);
                    }
                }
                VillagerTradesBackport
                    .debug("Zombie villager {} cured by {}; reputation applied", cured.getEntityId(), playerId);
            } catch (IllegalArgumentException e) {
                VillagerTradesBackport.debug("Invalid curing player UUID '{}': {}", curingUuid, e.toString());
            }
        }
        VillageNamesCompat.onVillagerDataChanged(cured);
        syncToTracking(cured);
    }

    public static void addGossipToNearbyVillagers(EntityVillager center, EntityPlayer player,
        com.marrybye.villagertradesbackport.common.reputation.GossipType type, int amount, double radius) {
        if (center == null || player == null
            || center.worldObj == null
            || center.worldObj.isRemote
            || !Config.enableReputation) {
            return;
        }
        @SuppressWarnings("unchecked")
        List<EntityVillager> nearby = center.worldObj.getEntitiesWithinAABB(
            EntityVillager.class,
            center.boundingBox.expand(radius, Math.max(4.0D, radius / 2.0D), radius));
        for (EntityVillager other : nearby) {
            if (other.isEntityAlive() && isCustomizableVillager(other)) {
                getData(other).getGossip()
                    .add(player.getUniqueID(), type, amount);
            }
        }
    }

    public static PacketSyncVillagerData createSyncPacket(EntityVillager villager) {
        VillagerDataIEEP data = getData(villager);
        return new PacketSyncVillagerData(
            villager.getEntityId(),
            data.getProfession()
                .ordinal(),
            data.getLevel(),
            data.getBiomeType()
                .ordinal(),
            data.isManaged(),
            data.hasJobSite());
    }

    public static void sendDataTo(EntityVillager villager, EntityPlayerMP player) {
        if (villager == null || player == null || villager.worldObj == null || villager.worldObj.isRemote) {
            return;
        }
        ModNetwork.sendVillagerData(player, createSyncPacket(villager));
    }

    public static void syncToTracking(EntityVillager villager) {
        if (villager == null || villager.worldObj == null || villager.worldObj.isRemote) {
            return;
        }
        if (!(villager.worldObj instanceof WorldServer)) {
            return;
        }
        WorldServer world = (WorldServer) villager.worldObj;
        PacketSyncVillagerData payload = createSyncPacket(villager);
        try {
            net.minecraft.network.Packet packet = ModNetwork.INSTANCE.getPacketFrom(payload);
            if (packet != null) {
                world.getEntityTracker()
                    .func_151247_a(villager, packet);
            }
        } catch (Throwable t) {
            VillagerTradesBackport
                .debug("Failed to broadcast villager data for {}: {}", villager.getEntityId(), t.toString());
        }
    }

}
