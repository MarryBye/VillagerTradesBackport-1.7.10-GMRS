package com.marrybye.villagertradesbackport.common.block.modern;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

/** The most slippery ice. Only silk touch gets it. */
public class BlockBlueIce extends Block {

    BlockBlueIce() {
        super(Material.packedIce);
        this.slipperiness = 0.989F;
        this.setHardness(2.8F);
        this.setStepSound(soundTypeGlass);
        this.setHarvestLevel("pickaxe", 0);
        ModernBlocks.setup(this, "blue_ice");
    }

    @Override
    public int quantityDropped(Random random) {
        return 0;
    }
}
