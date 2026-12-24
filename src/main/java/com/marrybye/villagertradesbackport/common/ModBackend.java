package com.marrybye.villagertradesbackport.common;

import java.util.List;
import java.util.UUID;

import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.Config;
import com.marrybye.villagertradesbackport.api.GossipType;
import com.marrybye.villagertradesbackport.api.VillageBackend;
import com.marrybye.villagertradesbackport.api.VillageRaid;
import com.marrybye.villagertradesbackport.api.VillagerProfession;
import com.marrybye.villagertradesbackport.common.raid.RaidManager;
import com.marrybye.villagertradesbackport.common.raid.VillageRaids;
import com.marrybye.villagertradesbackport.common.reputation.VillagerGossipManager;
import com.marrybye.villagertradesbackport.common.trade.ITradeOffer;
import com.marrybye.villagertradesbackport.common.trade.TradeOfferFactory;
import com.marrybye.villagertradesbackport.common.trade.VillagerTradeManager;

/** Connects the public API with the mod. */
public final class ModBackend implements VillageBackend {

    @Override
    public VillageRaid getRaid(World world, double x, double z) {
        return VillageRaids.get(world, x, z);
    }

    @Override
    public boolean raid(World world, String source, int x, int y, int z, int radius, boolean active) {
        return VillageRaids.declare(world, source, x, y, z, radius, active);
    }

    @Override
    public void endRaid(World world, String source, int x, int y, int z, boolean won) {
        VillageRaids.end(world, source, x, y, z, won);
    }

    @Override
    public boolean startIllagerRaid(World world, int x, int y, int z, int omenLevel) {
        RaidManager manager = RaidManager.get(world);
        return manager != null && Config.enableRaids
            && world.difficultySetting != EnumDifficulty.PEACEFUL
            && manager.startRaid(world, x, y, z, omenLevel) != null;
    }

    @Override
    public void alarmVillagers(World world, double x, double y, double z) {
        VillageRaids.alarm(world, x, y, z);
    }

    @Override
    public int getReputation(EntityVillager villager, UUID player) {
        return Config.enableReputation && VillagerTradeManager.isCustomizableVillager(villager)
            ? VillagerTradeManager.getData(villager)
                .getGossip()
                .getReputation(player)
            : 0;
    }

    @Override
    public void addReputation(EntityVillager villager, UUID player, GossipType type, int amount) {
        if (!Config.enableReputation || villager.worldObj.isRemote
            || !VillagerTradeManager.isCustomizableVillager(villager)) {
            return;
        }
        VillagerGossipManager gossip = VillagerTradeManager.getData(villager)
            .getGossip();
        gossip.add(player, type, amount);
        EntityPlayer customer = villager.getCustomer();
        if (customer != null && customer.getUniqueID()
            .equals(player)) {
            VillagerTradeManager.updateSpecialPrices(villager, customer);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void addReputation(World world, double x, double y, double z, double radius, UUID player, GossipType type,
        int amount) {
        List<EntityVillager> villagers = world.getEntitiesWithinAABB(
            EntityVillager.class,
            AxisAlignedBB.getBoundingBox(x, y, z, x, y, z)
                .expand(radius, radius, radius));
        for (EntityVillager villager : villagers) {
            if (villager.isEntityAlive() && villager.getDistanceSq(x, y, z) <= radius * radius) {
                this.addReputation(villager, player, type, amount);
            }
        }
    }

    @Override
    public VillagerProfession getProfession(EntityVillager villager) {
        return VillagerTradeManager.getProfession(villager);
    }

    @Override
    public void setProfession(EntityVillager villager, VillagerProfession profession) {
        if (villager.worldObj.isRemote || !VillagerTradeManager.isCustomizableVillager(villager)) {
            return;
        }
        VillagerTradeManager.handleJobSiteLost(villager);
        VillagerTradeManager.setProfession(villager, profession);
        VillagerTradeManager.initVillagerTrades(villager);
        VillagerTradeManager.syncToTracking(villager);
    }

    @Override
    public int getLevel(EntityVillager villager) {
        return VillagerTradeManager.getData(villager)
            .getLevel();
    }

    @Override
    public void updatePrices(EntityVillager villager, EntityPlayer customer) {
        if (!villager.worldObj.isRemote) {
            VillagerTradeManager.updateSpecialPrices(villager, customer);
        }
    }

    @Override
    public void excludeVillagers(Class<? extends EntityVillager> type) {
        VillagerTradeManager.exclude(type);
    }

    @Override
    public MerchantRecipe createOffer(ItemStack price, ItemStack second, ItemStack result, int maxUses, int villagerXp,
        float priceMultiplier) {
        return TradeOfferFactory.buildRecipe(price, second, result, maxUses, villagerXp, priceMultiplier);
    }

    @Override
    public int getBasePrice(MerchantRecipe offer) {
        return ((ITradeOffer) offer).getBaseCostCount();
    }

    @Override
    public void addToPrice(MerchantRecipe offer, int amount) {
        ((ITradeOffer) offer).addToSpecialPriceDiff(amount);
    }
}
