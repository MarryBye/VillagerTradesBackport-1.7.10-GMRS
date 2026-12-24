package com.marrybye.villagertradesbackport.common.legacy;

import java.util.Random;
import java.util.Set;
import java.util.TreeSet;

import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;

import com.google.common.collect.Multimap;
import com.marrybye.villagertradesbackport.VillagerTradesBackport;
import com.marrybye.villagertradesbackport.api.TradeGenerator;
import com.marrybye.villagertradesbackport.api.VillagerBiomeType;
import com.marrybye.villagertradesbackport.api.VillagerProfession;
import com.marrybye.villagertradesbackport.common.trade.TradeOfferFactory;

import cpw.mods.fml.common.registry.VillagerRegistry;
import cpw.mods.fml.relauncher.ReflectionHelper;

/**
 * Brings villagers that other mods registered with Forge into the modern system. Every villager number becomes a
 * profession of its own whose offers come from the trade handlers of its mod and are spread over the five levels.
 */
public final class LegacyVillagers {

    /** Experience for one use by level, as 26.4 gives for offers that sell and buy goods. */
    private static final int[] SELL_XP = { 1, 5, 10, 15, 30 };
    private static final int[] BUY_XP = { 2, 10, 20, 30, 30 };
    private static final int MAX_USES = 12;
    private static final float GOODS_MULTIPLIER = 0.05F;
    private static final float GEAR_MULTIPLIER = 0.2F;
    private static final int VANILLA_PROFESSIONS = 5;

    private LegacyVillagers() {}

    public static void register() {
        Set<Integer> withTrades = getNumbersWithTrades();
        Set<Integer> numbers = new TreeSet<Integer>(VillagerRegistry.getRegisteredVillagers());
        numbers.addAll(withTrades);
        for (int number : numbers) {
            VillagerProfession profession = VillagerProfession.fromLegacyId(number);
            if (profession == null) {
                profession = VillagerProfession.builder("legacy:" + number)
                    .title("Villager")
                    .legacyId(number)
                    .legacyLook()
                    .register();
                VillagerTradesBackport.debug("Villager number {} became a profession", number);
            } else if (number >= VANILLA_PROFESSIONS) {
                // The mod described this profession itself.
                continue;
            }
            if (withTrades.contains(number)) {
                TradeGenerator offers = new HandlerOffers(number);
                for (int level = 1; level <= VillagerProfession.MAX_LEVEL; ++level) {
                    profession.addTrade(level, offers);
                }
            }
        }
    }

    /** Forge has no getter for the trade handlers. */
    private static Set<Integer> getNumbersWithTrades() {
        Multimap<Integer, ?> handlers = ReflectionHelper
            .getPrivateValue(VillagerRegistry.class, VillagerRegistry.instance(), "tradeHandlers");
        return new TreeSet<Integer>(handlers.keySet());
    }

    /** One random offer out of what the trade handlers of a villager number suggest. */
    private static final class HandlerOffers implements TradeGenerator {

        private final int number;

        HandlerOffers(int number) {
            this.number = number;
        }

        @Override
        public MerchantRecipe generate(EntityVillager villager, VillagerBiomeType biome, int level, Random random) {
            MerchantRecipeList offers = new MerchantRecipeList();
            VillagerRegistry.manageVillagerTrades(offers, villager, this.number, random);
            if (offers.isEmpty()) {
                return null;
            }
            MerchantRecipe offer = (MerchantRecipe) offers.get(random.nextInt(offers.size()));
            ItemStack price = offer.getItemToBuy();
            ItemStack result = offer.getItemToSell();
            if (price == null || result == null) {
                return null;
            }
            boolean buysGoods = result.getItem() == Items.emerald;
            return TradeOfferFactory.buildRecipe(
                price.copy(),
                offer.hasSecondItemToBuy() ? offer.getSecondItemToBuy()
                    .copy() : null,
                result.copy(),
                MAX_USES,
                (buysGoods ? BUY_XP : SELL_XP)[level - 1],
                result.isItemStackDamageable() || result.isItemEnchanted() ? GEAR_MULTIPLIER : GOODS_MULTIPLIER);
        }
    }
}
