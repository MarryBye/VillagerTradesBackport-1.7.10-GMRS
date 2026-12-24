package com.marrybye.villagertradesbackport.common.block.modern;

import net.minecraft.block.BlockButtonWood;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Button of a wood other than oak. */
public class BlockModernButton extends BlockButtonWood {

    private final int wood;

    BlockModernButton(String name, int wood) {
        this.wood = wood;
        this.setHardness(0.5F);
        this.setStepSound(soundTypeWood);
        ModernBlocks.setup(this, name + "_button");
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return Blocks.planks.getIcon(side, this.wood);
    }
}
