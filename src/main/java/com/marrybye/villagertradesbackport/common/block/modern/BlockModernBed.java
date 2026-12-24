package com.marrybye.villagertradesbackport.common.block.modern;

import java.util.Random;

import net.minecraft.block.BlockBed;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.client.renderer.BlockModels;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Bed of a color other than red. */
public class BlockModernBed extends BlockBed implements IModelBlock {

    private final String name;

    BlockModernBed(String name) {
        this.name = name;
        this.setHardness(0.2F);
        this.setStepSound(soundTypeWood);
        this.disableStats();
        ModernBlocks.setup(this, name)
            .setCreativeTab(null);
    }

    public String getName() {
        return this.name;
    }

    @Override
    public boolean isBed(IBlockAccess world, int x, int y, int z, EntityLivingBase player) {
        return true;
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return isBlockHeadOfBed(meta) ? null : ModernBlocks.getItem(this.name);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public Item getItem(World world, int x, int y, int z) {
        return ModernBlocks.getItem(this.name);
    }

    @Override
    public String getModel(int meta) {
        return this.name + (isBlockHeadOfBed(meta) ? "_head" : "_foot");
    }

    @Override
    public int getModelRotation(int meta) {
        return getDirection(meta) + 2 & 3;
    }

    @Override
    public int getRenderType() {
        return ModernBlocks.modelRenderId;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return Blocks.planks.getIcon(side, 0);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        BlockModels.load(register, this.name + "_foot");
        BlockModels.load(register, this.name + "_head");
    }
}
