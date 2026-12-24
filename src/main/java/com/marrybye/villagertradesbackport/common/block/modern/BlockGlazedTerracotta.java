package com.marrybye.villagertradesbackport.common.block.modern;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.client.renderer.BlockModels;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Terracotta with a pattern that is turned to the player. Metadata: south, west, north, east. */
public class BlockGlazedTerracotta extends Block implements IModelBlock {

    private final String name;

    BlockGlazedTerracotta(String name) {
        super(Material.rock);
        this.name = name;
        this.setHardness(1.4F);
        this.setStepSound(soundTypePiston);
        ModernBlocks.setup(this, name);
    }

    /** The pattern looks at the player. */
    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        int looking = MathHelper.floor_double(placer.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
        world.setBlockMetadataWithNotify(x, y, z, looking + 2 & 3, 2);
    }

    @Override
    public String getModel(int meta) {
        return this.name;
    }

    @Override
    public int getModelRotation(int meta) {
        return meta & 3;
    }

    @Override
    public int getRenderType() {
        return ModernBlocks.modelRenderId;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        super.registerBlockIcons(register);
        BlockModels.load(register, this.name);
    }
}
