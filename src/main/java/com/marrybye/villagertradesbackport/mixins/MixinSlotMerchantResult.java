package com.marrybye.villagertradesbackport.mixins;

import net.minecraft.inventory.SlotMerchantResult;
import net.minecraft.item.ItemStack;
import net.minecraft.village.MerchantRecipe;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.villagertradesbackport.common.trade.TradeItemMatcher;

/** Rejects the payment when an input is a different variant of the requested item or is too small. */
@Mixin(SlotMerchantResult.class)
public abstract class MixinSlotMerchantResult {

    @Inject(method = "func_75230_a", at = @At("HEAD"), cancellable = true)
    private void villagertrades$checkPayment(MerchantRecipe recipe, ItemStack first, ItemStack second,
        CallbackInfoReturnable<Boolean> cir) {
        if (!TradeItemMatcher.covers(recipe.getItemToBuy(), first)
            || (recipe.hasSecondItemToBuy() && !TradeItemMatcher.covers(recipe.getSecondItemToBuy(), second))) {
            cir.setReturnValue(false);
        }
    }
}
