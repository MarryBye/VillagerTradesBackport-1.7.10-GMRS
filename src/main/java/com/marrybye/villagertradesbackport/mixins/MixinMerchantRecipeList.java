package com.marrybye.villagertradesbackport.mixins;

import java.util.ArrayList;

import net.minecraft.item.ItemStack;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.villagertradesbackport.common.trade.TradeItemMatcher;

/** Makes trade lookup respect item variants instead of comparing only the item type. */
@Mixin(MerchantRecipeList.class)
public abstract class MixinMerchantRecipeList {

    @Inject(method = "canRecipeBeUsed", at = @At("HEAD"), cancellable = true)
    private void villagertrades$matchVariants(ItemStack first, ItemStack second, int index,
        CallbackInfoReturnable<MerchantRecipe> cir) {
        ArrayList<?> recipes = (ArrayList<?>) (Object) this;
        if (index > 0 && index < recipes.size()) {
            MerchantRecipe selected = (MerchantRecipe) recipes.get(index);
            cir.setReturnValue(villagertrades$isPaid(selected, first, second) ? selected : null);
            return;
        }
        for (Object entry : recipes) {
            MerchantRecipe recipe = (MerchantRecipe) entry;
            if (villagertrades$isPaid(recipe, first, second)) {
                cir.setReturnValue(recipe);
                return;
            }
        }
        cir.setReturnValue(null);
    }

    @Unique
    private static boolean villagertrades$isPaid(MerchantRecipe recipe, ItemStack first, ItemStack second) {
        if (!TradeItemMatcher.covers(recipe.getItemToBuy(), first)) {
            return false;
        }
        return recipe.hasSecondItemToBuy() ? TradeItemMatcher.covers(recipe.getSecondItemToBuy(), second)
            : second == null;
    }
}
