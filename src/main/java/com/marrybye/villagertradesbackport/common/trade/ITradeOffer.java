package com.marrybye.villagertradesbackport.common.trade;

import net.minecraft.item.ItemStack;

public interface ITradeOffer {

    int getVillagerXp();

    void setVillagerXp(int xp);

    float getPriceMultiplier();

    void setPriceMultiplier(float priceMultiplier);

    int getBaseCostCount();

    void setBaseCostCount(int count);

    int getDemand();

    void setDemand(int demand);

    int getSpecialPriceDiff();

    void setSpecialPriceDiff(int diff);

    void addToSpecialPriceDiff(int diff);

    void resetSpecialPriceDiff();

    int getAdjustedCostCount();

    ItemStack getAdjustedBuyItem();

    void updateDemand();
}
