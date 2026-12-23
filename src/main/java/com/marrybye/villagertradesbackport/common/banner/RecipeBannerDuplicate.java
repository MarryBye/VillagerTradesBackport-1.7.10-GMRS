package com.marrybye.villagertradesbackport.common.banner;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

/** A patterned banner and a blank one of the same colour give two patterned ones. */
public class RecipeBannerDuplicate implements IRecipe {

    private static ItemStack findPattern(InventoryCrafting grid) {
        ItemStack patterned = null;
        ItemStack blank = null;
        for (int slot = 0; slot < grid.getSizeInventory(); ++slot) {
            ItemStack stack = grid.getStackInSlot(slot);
            if (stack == null) {
                continue;
            }
            if (!BannerData.isBanner(stack)) {
                return null;
            }
            int layers = BannerData.getLayers(stack)
                .size();
            if (layers == 0 && blank == null) {
                blank = stack;
            } else if (layers > 0 && layers <= BannerData.MAX_LAYERS && patterned == null) {
                patterned = stack;
            } else {
                return null;
            }
        }
        if (patterned == null || blank == null
            || BannerData.getBaseColor(patterned) != BannerData.getBaseColor(blank)) {
            return null;
        }
        return patterned;
    }

    @Override
    public boolean matches(InventoryCrafting grid, World world) {
        return findPattern(grid) != null;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting grid) {
        ItemStack pattern = findPattern(grid);
        if (pattern == null) {
            return null;
        }
        ItemStack result = pattern.copy();
        result.stackSize = 2;
        return result;
    }

    @Override
    public int getRecipeSize() {
        return 2;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return null;
    }
}
