package com.marrybye.villagertradesbackport.common.block.modern;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

/** Smooth stone and smooth sandstone. They show the top of the stone slab and of sandstone on all sides. */
public class BlockSmoothStone extends Block {

    BlockSmoothStone(String name) {
        super(Material.rock);
        this.setHardness(2.0F);
        this.setResistance(10.0F);
        this.setStepSound(soundTypePiston);
        ModernBlocks.setup(this, name)
            .setBlockTextureName("smooth_stone".equals(name) ? "stone_slab_top" : "sandstone_top");
    }
}
