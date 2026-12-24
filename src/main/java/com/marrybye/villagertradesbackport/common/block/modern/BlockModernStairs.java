package com.marrybye.villagertradesbackport.common.block.modern;

import net.minecraft.block.BlockStairs;

/** Stairs of a stone of a newer version. */
public class BlockModernStairs extends BlockStairs {

    BlockModernStairs(String name, ModernBlocks.Variant full) {
        super(full.block, full.meta);
        this.useNeighborBrightness = true;
        ModernBlocks.setup(this, name);
    }
}
