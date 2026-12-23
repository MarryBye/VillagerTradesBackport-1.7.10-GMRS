package com.marrybye.villagertradesbackport.common.compat;

import java.lang.reflect.Method;

import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;

import cpw.mods.fml.common.Loader;

/**
 * Soft bridge for the Neorism hunter discount. Neorism lowers the stack returned by MerchantRecipe.getItemToBuy, which
 * is a copy here, so the discount is applied through the special price instead. That also limits it to hunters who
 * trade in a village currently held by their faction.
 */
public final class NeorismCompat {

    /** Same values as Neorism's VillagerTradesBackportIntegration and VillageFactionHandler. */
    private static final double HUNTER_PRICE_FACTOR = 0.85D;
    private static final double TOTEM_RADIUS = 64.0D;

    private static boolean available = Loader.isModLoaded("neorism");
    private static Method isHunter;
    private static Method getNearbyTotem;
    private static Method getControllingFaction;
    private static int hunterFaction;

    private NeorismCompat() {}

    public static boolean hasHunterDiscount(EntityVillager villager, EntityPlayer player) {
        if (!available) {
            return false;
        }
        try {
            if (isHunter == null) {
                resolve();
            }
            if (!(Boolean) isHunter.invoke(null, player)) {
                return false;
            }
            Object totem = getNearbyTotem
                .invoke(null, villager.worldObj, villager.posX, villager.posY, villager.posZ, TOTEM_RADIUS);
            return totem != null && (Integer) getControllingFaction.invoke(totem) == hunterFaction;
        } catch (ReflectiveOperationException | LinkageError e) {
            available = false;
            VillagerTradesBackport.LOG.warn("Neorism hunter discount is unavailable: {}", e.toString());
            return false;
        }
    }

    /** Emeralds taken off the base price; single-emerald offers stay unchanged. */
    public static int getHunterDiscount(int basePrice) {
        return basePrice - Math.max(1, (int) Math.round(basePrice * HUNTER_PRICE_FACTOR));
    }

    private static void resolve() throws ReflectiveOperationException {
        Class<?> totem = Class.forName("com.marrybye.neorism.common.tileentity.TileEntityTotem");
        getControllingFaction = totem.getMethod("getControllingFactionId");
        hunterFaction = totem.getField("FACTION_HUNTER")
            .getInt(null);
        getNearbyTotem = Class.forName("com.marrybye.neorism.common.events.VillageFactionHandler")
            .getMethod("getNearbyTotem", World.class, double.class, double.class, double.class, double.class);
        isHunter = Class.forName("com.marrybye.neorism.common.util.Helper")
            .getMethod("isHunter", EntityPlayer.class);
    }
}
