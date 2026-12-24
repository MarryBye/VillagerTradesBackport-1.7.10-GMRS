package com.marrybye.villagertradesbackport.common.block.modern;

import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

/** Item of a block with named variants. */
public class ItemBlockVariants extends ItemBlock {

    public ItemBlockVariants(Block block) {
        super(block);
        this.setHasSubtypes(true);
    }

    @Override
    public int getMetadata(int damage) {
        return damage;
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return ModernBlocks.getKey(((IVariantNames) this.field_150939_a).getVariantName(stack.getItemDamage()));
    }
}
