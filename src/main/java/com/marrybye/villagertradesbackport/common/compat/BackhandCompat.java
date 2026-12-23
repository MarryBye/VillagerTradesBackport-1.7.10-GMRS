package com.marrybye.villagertradesbackport.common.compat;

import java.lang.reflect.Method;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;

import cpw.mods.fml.common.Loader;

/** Optional access to the off-hand slot of Backhand. */
public final class BackhandCompat {

    private static Method getter;
    private static Method setter;

    private BackhandCompat() {}

    public static void init() {
        if (!Loader.isModLoaded("backhand")) {
            return;
        }
        try {
            Class<?> utils = Class.forName("xonin.backhand.api.core.BackhandUtils");
            getter = utils.getMethod("getOffhandItem", EntityPlayer.class);
            setter = utils.getMethod("setPlayerOffhandItem", EntityPlayer.class, ItemStack.class);
        } catch (ReflectiveOperationException e) {
            getter = null;
            setter = null;
            VillagerTradesBackport.LOG.warn("Backhand is installed but its off-hand API was not found", e);
        }
    }

    public static ItemStack getOffhandItem(EntityPlayer player) {
        if (getter == null || setter == null) {
            return null;
        }
        try {
            return (ItemStack) getter.invoke(null, player);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    public static void setOffhandItem(EntityPlayer player, ItemStack stack) {
        try {
            setter.invoke(null, player, stack);
        } catch (ReflectiveOperationException e) {
            VillagerTradesBackport.LOG.warn("Could not change the off-hand slot", e);
        }
    }
}
