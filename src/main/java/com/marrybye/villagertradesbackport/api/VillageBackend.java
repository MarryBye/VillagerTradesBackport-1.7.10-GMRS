package com.marrybye.villagertradesbackport.api;

import java.util.UUID;

import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.world.World;

/** Implementation behind {@link VillageApi}. Not for use by other mods. */
public interface VillageBackend {

    VillageRaid getRaid(World world, double x, double z);

    boolean raid(World world, String source, int x, int y, int z, int radius, boolean active);

    void endRaid(World world, String source, int x, int y, int z, boolean won);

    boolean startIllagerRaid(World world, int x, int y, int z, int omenLevel);

    void alarmVillagers(World world, double x, double y, double z);

    int getReputation(EntityVillager villager, UUID player);

    void addReputation(EntityVillager villager, UUID player, GossipType type, int amount);

    void addReputation(World world, double x, double y, double z, double radius, UUID player, GossipType type,
        int amount);

    VillagerProfession getProfession(EntityVillager villager);

    void setProfession(EntityVillager villager, VillagerProfession profession);

    int getLevel(EntityVillager villager);

    void updatePrices(EntityVillager villager, EntityPlayer customer);

    void excludeVillagers(Class<? extends EntityVillager> type);

    MerchantRecipe createOffer(ItemStack price, ItemStack second, ItemStack result, int maxUses, int villagerXp,
        float priceMultiplier);

    int getBasePrice(MerchantRecipe offer);

    void addToPrice(MerchantRecipe offer, int amount);
}
