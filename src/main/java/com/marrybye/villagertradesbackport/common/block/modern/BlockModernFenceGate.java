package com.marrybye.villagertradesbackport.common.block.modern;

import net.minecraft.block.BlockFenceGate;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Fence gate of a wood other than oak. */
public class BlockModernFenceGate extends BlockFenceGate {

    private final int wood;

    BlockModernFenceGate(String name, int wood) {
        this.wood = wood;
        this.setHardness(2.0F);
        this.setResistance(5.0F);
        this.setStepSound(soundTypeWood);
        ModernBlocks.setup(this, name + "_fence_gate");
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
