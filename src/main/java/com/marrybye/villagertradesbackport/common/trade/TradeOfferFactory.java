package com.marrybye.villagertradesbackport.common.trade;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.village.MerchantRecipe;

import com.marrybye.villagertradesbackport.Config;
import com.marrybye.villagertradesbackport.api.TradeGenerator;
import com.marrybye.villagertradesbackport.mixins.AccessorMerchantRecipe;

public class TradeOfferFactory {

    public static TradeGenerator create(ItemStack buy1, ItemStack sell, int maxUses, int xp, float mult) {
        return (villager, biome, level, random) -> buildRecipe(buy1.copy(), null, sell.copy(), maxUses, xp, mult);
    }

    public static TradeGenerator create(ItemStack buy1, ItemStack buy2, ItemStack sell, int maxUses, int xp,
        float mult) {
        return (villager, biome, level,
            random) -> buildRecipe(buy1.copy(), buy2 != null ? buy2.copy() : null, sell.copy(), maxUses, xp, mult);
    }

    public static TradeGenerator randomEmeraldSell(int minEmeralds, int maxEmeralds, ItemStack sellStack, int maxUses,
        int xp, float mult) {
        return (villager, biome, level, random) -> {
            int cost = minEmeralds + (maxEmeralds > minEmeralds ? random.nextInt(maxEmeralds - minEmeralds + 1) : 0);
            return buildRecipe(new ItemStack(Items.emerald, cost), null, sellStack.copy(), maxUses, xp, mult);
        };
    }

    public static TradeGenerator dyedLeatherGear(int emeralds, Item gearItem, int maxUses, int xp, float mult) {
        return dyedLeatherGear(emeralds, emeralds, gearItem, maxUses, xp, mult);
    }

    public static TradeGenerator dyedLeatherGear(int minEmeralds, int maxEmeralds, Item gearItem, int maxUses, int xp,
        float mult) {
        return (villager, biome, level, random) -> {
            int cost = minEmeralds + (maxEmeralds > minEmeralds ? random.nextInt(maxEmeralds - minEmeralds + 1) : 0);
            ItemStack gear = new ItemStack(gearItem);
            int r = random.nextInt(256);
            int g = random.nextInt(256);
            int b = random.nextInt(256);
            int color = (r << 16) | (g << 8) | b;
            NBTTagCompound tag = gear.getTagCompound();
            if (tag == null) {
                tag = new NBTTagCompound();
                gear.setTagCompound(tag);
            }
            NBTTagCompound display = tag.getCompoundTag("display");
            display.setInteger("color", color);
            tag.setTag("display", display);
            return buildRecipe(new ItemStack(Items.emerald, cost), null, gear, maxUses, xp, mult);
        };
    }

    public static TradeGenerator enchantedGear(int minEmeralds, int maxEmeralds, Item gearItem, int minEnchantLvl,
        int maxEnchantLvl, int maxUses, int xp, float mult) {
        return enchantedGear(
            minEmeralds,
            maxEmeralds,
            new ItemStack(gearItem),
            minEnchantLvl,
            maxEnchantLvl,
            maxUses,
            xp,
            mult);
    }

    public static TradeGenerator enchantedGear(int minEmeralds, int maxEmeralds, ItemStack gearStack, int minEnchantLvl,
        int maxEnchantLvl, int maxUses, int xp, float mult) {
        return (villager, biome, level, random) -> {
            int cost = minEmeralds + (maxEmeralds > minEmeralds ? random.nextInt(maxEmeralds - minEmeralds + 1) : 0);
            int enchantLvl = minEnchantLvl
                + (maxEnchantLvl > minEnchantLvl ? random.nextInt(maxEnchantLvl - minEnchantLvl + 1) : 0);
            ItemStack gear = gearStack.copy();
            EnchantmentHelper.addRandomEnchantment(random, gear, enchantLvl);
            return buildRecipe(new ItemStack(Items.emerald, cost), null, gear, maxUses, xp, mult);
        };
    }

    public static TradeGenerator enchantedBook(int maxUses, int xp, float mult) {
        return (villager, biome, level, random) -> {
            if (Config.enableTradeRebalance) {
                if (level == 4) {
                    return null;
                }
                if (level <= 3) {
                    return TradeRebalance.generateBiomeCommonBook(random, biome, level, maxUses, xp, mult);
                }
            }
            return TradeRebalance.generateNormalBook(random, maxUses, xp, mult);
        };
    }

    public static TradeGenerator rebalanceMasterBook() {
        return (villager, biome, level,
            random) -> Config.enableTradeRebalance ? TradeRebalance.generateMasterBook(random, biome) : null;
    }

    public static MerchantRecipe buildRecipe(ItemStack buy1, ItemStack buy2, ItemStack sell, int maxUses, int xp,
        float mult) {
        MerchantRecipe recipe = new MerchantRecipe(buy1, buy2, sell);
        ((AccessorMerchantRecipe) recipe).setMaxTradeUses(maxUses);
        ((AccessorMerchantRecipe) recipe).setToolUses(0);
        ITradeOffer offer = (ITradeOffer) recipe;
        offer.setVillagerXp(xp);
        offer.setPriceMultiplier(mult);
        offer.setBaseCostCount(buy1 != null ? buy1.stackSize : 1);
        offer.setDemand(0);
        offer.resetSpecialPriceDiff();
        return recipe;
    }
}
