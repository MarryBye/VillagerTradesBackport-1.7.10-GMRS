package com.marrybye.villagertradesbackport.common.block.modern;

import net.minecraft.block.BlockFence;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Fence of a wood other than oak. */
public class BlockModernFence extends BlockFence {

    private final int wood;

    BlockModernFence(String name, int wood) {
        super("planks", Material.wood);
        this.wood = wood;
        this.setHardness(2.0F);
        this.setResistance(5.0F);
        this.setStepSound(soundTypeWood);
        ModernBlocks.setup(this, name + "_fence");
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return Blocks.planks.getIcon(side, this.wood);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {}
}
