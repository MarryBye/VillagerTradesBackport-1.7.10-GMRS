package com.marrybye.villagertradesbackport.api;

import net.minecraft.item.ItemStack;
import net.minecraft.village.MerchantRecipe;

/** Creates offers with the properties of the modern trading system. */
public final class TradeOffers {

    private TradeOffers() {}

    /**
     * An offer that is always the same.
     *
     * @param second          second price, or null
     * @param maxUses         how often it can be used until the villager restocks
     * @param villagerXp      experience the villager gets for one use
     * @param priceMultiplier how strongly demand and reputation change the price; 0.05 for goods and 0.2 for gear
     */
    public static TradeGenerator fixed(ItemStack price, ItemStack second, ItemStack result, int maxUses, int villagerXp,
        float priceMultiplier) {
        return (villager, biome, level, random) -> create(price, second, result, maxUses, villagerXp, priceMultiplier);
    }

    public static MerchantRecipe create(ItemStack price, ItemStack second, ItemStack result, int maxUses,
        int villagerXp, float priceMultiplier) {
        return VillageApi.backend()
            .createOffer(
                price.copy(),
                second == null ? null : second.copy(),
                result.copy(),
                maxUses,
                villagerXp,
                priceMultiplier);
    }
}
