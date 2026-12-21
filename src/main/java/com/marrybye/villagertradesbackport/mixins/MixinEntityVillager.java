package com.marrybye.villagertradesbackport.mixins;

import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.villagertradesbackport.Config;
import com.marrybye.villagertradesbackport.common.data.VillagerDataIEEP;
import com.marrybye.villagertradesbackport.common.trade.VillagerProfession;
import com.marrybye.villagertradesbackport.common.trade.VillagerTradeManager;

@Mixin(EntityVillager.class)
public abstract class MixinEntityVillager {

    @Inject(method = "addDefaultEquipmentAndRecipies", at = @At("HEAD"), cancellable = true)
    private void onAddDefaultEquipmentAndRecipies(int count, CallbackInfo ci) {
        EntityVillager villager = (EntityVillager) (Object) this;
        if (!Config.enableTrading) {
            return;
        }
        if (VillagerTradeManager.isCustomizableVillager(villager)) {
            if (!villager.worldObj.isRemote) {
                VillagerTradeManager.ensureInitialized(villager);
            }
            AccessorEntityVillager acc = (AccessorEntityVillager) villager;
            acc.setNeedsInitilization(false);
            if (acc.getBuyingList() == null) {
                VillagerProfession prof = VillagerTradeManager.getProfession(villager);
                if (prof != null && prof.isRealProfession()) {
                    VillagerTradeManager.initVillagerTrades(villager);
                } else {
                    acc.setBuyingList(new MerchantRecipeList());
                }
            }
            ci.cancel();
        }
    }

    @Inject(method = "interact", at = @At("HEAD"), cancellable = true)
    private void onInteract(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
        EntityVillager villager = (EntityVillager) (Object) this;
        if (villager.worldObj == null || villager.worldObj.isRemote) {
            return;
        }
        if (!Config.enableTrading || !VillagerTradeManager.isCustomizableVillager(villager)) {
            return;
        }
        if (villager.isChild()) {
            return;
        }
        VillagerTradeManager.ensureInitialized(villager);
        if (VillagerTradeManager.isTradeLocked(villager)) {
            villager.worldObj.playSoundAtEntity(villager, "mob.villager.no", 1.0F, 1.0F);
            cir.setReturnValue(true);
            return;
        }
        VillagerDataIEEP data = VillagerTradeManager.getData(villager);
        VillagerProfession prof = data.getProfession();
        if (!prof.isRealProfession()) {
            ItemStack held = player.inventory.getCurrentItem();
            boolean spawnEgg = held != null && held.getItem() == net.minecraft.init.Items.spawn_egg;
            if (held != null && !spawnEgg) {
                // Let EntityPlayer.interactWith run the vanilla item interaction (name tag, lead, modded items).
                cir.setReturnValue(false);
                return;
            }
            if (spawnEgg) {
                cir.setReturnValue(false);
                return;
            }
            ((AccessorEntityVillager) villager).setBuyingList(new MerchantRecipeList());
            villager.worldObj.playSoundAtEntity(villager, "mob.villager.no", 1.0F, 1.0F);
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "useRecipe", at = @At("TAIL"))
    private void onUseRecipe(MerchantRecipe recipe, CallbackInfo ci) {
        EntityVillager villager = (EntityVillager) (Object) this;
        if (!villager.worldObj.isRemote && VillagerTradeManager.isCustomizableVillager(villager)) {
            ((AccessorEntityVillager) villager).setNeedsInitilization(false);
            VillagerTradeManager.onTradeUsed(villager, recipe, villager.getCustomer());
        }
    }
}
