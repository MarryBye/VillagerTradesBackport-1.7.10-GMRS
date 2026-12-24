package com.marrybye.villagertradesbackport.api;

import java.util.List;

import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.village.MerchantRecipe;

import cpw.mods.fml.common.eventhandler.Event;

/**
 * Fired on the Forge event bus of the server whenever a villager calculates its prices for a customer, after demand,
 * reputation and the Hero of the Village effect. The changes only last for this customer.
 */
public class VillagerPriceEvent extends Event {

    public final EntityVillager villager;
    public final EntityPlayer customer;
    /** Offers of the villager; do not change the items in them. */
    public final List<MerchantRecipe> offers;

    public VillagerPriceEvent(EntityVillager villager, EntityPlayer customer, List<MerchantRecipe> offers) {
        this.villager = villager;
        this.customer = customer;
        this.offers = offers;
    }

    /** Amount of the first price before all changes. */
    public int getBasePrice(MerchantRecipe offer) {
        return VillageApi.backend()
            .getBasePrice(offer);
    }

    /** Makes the first price higher, or lower with a negative amount. It never drops below one item. */
    public void addToPrice(MerchantRecipe offer, int amount) {
        VillageApi.backend()
            .addToPrice(offer, amount);
    }
}
