package com.marrybye.villagertradesbackport.api;

import java.util.Random;

import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.village.MerchantRecipe;

/** Creates one offer of a profession. Use {@link TradeOffers} for offers with stock, experience and demand. */
@FunctionalInterface
public interface TradeGenerator {

    /**
     * @param biome clothes of the villager
     * @param level level that is being unlocked, from 1 to 5
     * @return the offer, or null when there is none this time
     */
    MerchantRecipe generate(EntityVillager villager, VillagerBiomeType biome, int level, Random random);
}
