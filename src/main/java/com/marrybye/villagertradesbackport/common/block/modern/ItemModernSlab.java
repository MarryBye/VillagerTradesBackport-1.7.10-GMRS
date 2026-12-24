package com.marrybye.villagertradesbackport.common.block.modern;

import net.minecraft.block.Block;
import net.minecraft.item.ItemSlab;

/** Item of {@link BlockModernSlab}. The registry looks for a constructor with these very types. */
public class ItemModernSlab extends ItemSlab {

    public ItemModernSlab(Block block, BlockModernSlab single, BlockModernSlab full, Boolean isDouble) {
        super(block, single, full, isDouble);
    }
}
