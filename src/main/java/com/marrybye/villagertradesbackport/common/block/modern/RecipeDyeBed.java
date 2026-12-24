package com.marrybye.villagertradesbackport.common.block.modern;

import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

/** Gives a bed another color. */
public class RecipeDyeBed implements IRecipe {

    private static final int LAST_COLOR = 15;

    @Override
    public boolean matches(InventoryCrafting grid, World world) {
        return this.getCraftingResult(grid) != null;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting grid) {
        Item bed = null;
        int color = -1;
        for (int i = 0; i < grid.getSizeInventory(); ++i) {
            ItemStack stack = grid.getStackInSlot(i);
            if (stack == null) {
                continue;
            }
            if (bed == null && (stack.getItem() == Items.bed || stack.getItem() instanceof ItemModernBed)) {
                bed = stack.getItem();
            } else if (color < 0 && stack.getItem() == Items.dye) {
                color = LAST_COLOR - stack.getItemDamage();
            } else {
                return null;
            }
        }
        if (bed == null || color < 0) {
            return null;
        }
        String name = ModernBlocks.COLORS[color] + "_bed";
        Item result = "red_bed".equals(name) ? Items.bed : ModernBlocks.getItem(name);
        return result != null && result != bed ? new ItemStack(result) : null;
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
