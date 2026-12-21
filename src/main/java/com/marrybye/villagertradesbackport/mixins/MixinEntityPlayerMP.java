package com.marrybye.villagertradesbackport.mixins;

import net.minecraft.entity.IMerchant;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerMerchant;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.villagertradesbackport.Config;
import com.marrybye.villagertradesbackport.common.container.ContainerVillager;

@Mixin(EntityPlayerMP.class)
public abstract class MixinEntityPlayerMP {

    @Redirect(
        method = "displayGUIMerchant",
        at = @At(value = "NEW", target = "net/minecraft/inventory/ContainerMerchant"))
    private ContainerMerchant villagertrades$redirectContainerMerchant(InventoryPlayer inv, IMerchant merchant,
        World world) {
        if (!Config.enableTrading) {
            return new ContainerMerchant(inv, merchant, world);
        }
        return new ContainerVillager(inv, merchant, world);
    }

    @Inject(method = "displayGUIMerchant", at = @At("HEAD"))
    private void villagertrades$beforeDisplayGUIMerchant(IMerchant merchant, String title, CallbackInfo ci) {
        EntityPlayerMP player = (EntityPlayerMP) (Object) this;
        if (Config.enableTrading && merchant instanceof net.minecraft.entity.passive.EntityVillager) {
            net.minecraft.entity.passive.EntityVillager villager = (net.minecraft.entity.passive.EntityVillager) merchant;
            if (com.marrybye.villagertradesbackport.common.trade.VillagerTradeManager
                .isCustomizableVillager(villager)) {
                com.marrybye.villagertradesbackport.common.trade.VillagerTradeManager.ensureInitialized(villager);
                com.marrybye.villagertradesbackport.common.trade.VillagerTradeManager
                    .updateSpecialPrices(villager, player);
            }
        }
    }

    @Inject(method = "displayGUIMerchant", at = @At("TAIL"))
    private void villagertrades$afterDisplayGUIMerchant(IMerchant merchant, String title, CallbackInfo ci) {
        EntityPlayerMP player = (EntityPlayerMP) (Object) this;
        if (Config.enableTrading && player.openContainer instanceof ContainerVillager) {
            ((ContainerVillager) player.openContainer).sendSyncPacket(player);
        }
    }
}
