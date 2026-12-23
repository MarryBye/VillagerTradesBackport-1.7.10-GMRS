package com.marrybye.villagertradesbackport.common.item;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import com.marrybye.villagertradesbackport.Config;
import com.marrybye.villagertradesbackport.common.compat.BackhandCompat;
import com.marrybye.villagertradesbackport.common.network.ModNetwork;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Totem of Undying: cancels a death, see 26.4 LivingEntity.checkTotemDeathProtection. */
public class TotemHandler {

    /** Holders of an Et Futurum Requiem totem that are being hurt right now. */
    private final Map<Integer, ItemStack> foreignTotems = new HashMap<Integer, ItemStack>();

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onDeath(LivingDeathEvent event) {
        EntityLivingBase entity = event.entityLiving;
        if (entity.worldObj.isRemote || event.source != null && event.source.canHarmInCreative()) {
            return;
        }
        ItemStack totem = takeTotem(entity);
        if (totem == null) {
            return;
        }
        event.setCanceled(true);
        entity.setHealth(1.0F);
        entity.clearActivePotions();
        entity.addPotionEffect(new PotionEffect(Potion.regeneration.id, 900, 1));
        entity.addPotionEffect(new PotionEffect(Potion.field_76444_x.id, 100, 1));
        entity.addPotionEffect(new PotionEffect(Potion.fireResistance.id, 800, 0));
        ModNetwork.sendTotemUsed(entity, totem);
    }

    /** Removes one totem from the hands (or the inventory when allowed) and returns a copy of it. */
    private static ItemStack takeTotem(EntityLivingBase entity) {
        ItemStack held = entity.getHeldItem();
        if (ModItems.isTotem(held)) {
            ItemStack used = held.copy();
            if (entity instanceof EntityPlayer) {
                IInventory inventory = ((EntityPlayer) entity).inventory;
                inventory.decrStackSize(((EntityPlayer) entity).inventory.currentItem, 1);
            } else if (entity instanceof EntityLiving) {
                entity.setCurrentItemOrArmor(0, null);
            }
            return used;
        }
        if (!(entity instanceof EntityPlayer)) {
            return null;
        }
        EntityPlayer player = (EntityPlayer) entity;
        ItemStack offhand = BackhandCompat.getOffhandItem(player);
        if (ModItems.isTotem(offhand)) {
            ItemStack used = offhand.copy();
            BackhandCompat.setOffhandItem(player, null);
            return used;
        }
        if (Config.totemFromInventory) {
            for (int slot = 0; slot < player.inventory.mainInventory.length; ++slot) {
                if (ModItems.isTotem(player.inventory.mainInventory[slot])) {
                    return player.inventory.decrStackSize(slot, 1);
                }
            }
        }
        return null;
    }

    /** Et Futurum Requiem uses its totem while the damage is dealt; remember it to add the animation it lacks. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void beforeForeignTotem(LivingHurtEvent event) {
        if (!event.entityLiving.worldObj.isRemote && ModItems.isForeignTotem(event.entityLiving.getHeldItem())) {
            this.foreignTotems.put(
                event.entityLiving.getEntityId(),
                event.entityLiving.getHeldItem()
                    .copy());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public void afterForeignTotem(LivingHurtEvent event) {
        if (event.entityLiving.worldObj.isRemote || this.foreignTotems.isEmpty()) {
            return;
        }
        ItemStack before = this.foreignTotems.remove(event.entityLiving.getEntityId());
        ItemStack held = event.entityLiving.getHeldItem();
        if (before != null && (!ModItems.isTotem(held) || held.stackSize <= 0)) {
            ModNetwork.sendTotemUsed(event.entityLiving, before);
        }
    }
}
