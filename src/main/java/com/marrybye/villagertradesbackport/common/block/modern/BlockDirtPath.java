package com.marrybye.villagertradesbackport.common.block.modern;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Path that a shovel makes of grass and dirt. It turns to dirt below a solid block. */
public class BlockDirtPath extends Block {

    @SideOnly(Side.CLIENT)
    private IIcon top;

    BlockDirtPath() {
        super(Material.ground);
        this.useNeighborBrightness = true;
        this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.9375F, 1.0F);
        this.setLightOpacity(255);
        this.setHardness(0.65F);
        this.setStepSound(soundTypeGrass);
        this.setHarvestLevel("shovel", 0);
        ModernBlocks.setup(this, "dirt_path");
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
        boolean isBesidePath = side > 1 && world.getBlock(x, y, z) == this;
        return !isBesidePath && super.shouldSideBeRendered(world, x, y, z, side);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (isCovered(world, x, y, z)) {
            world.setBlock(x, y, z, Blocks.dirt);
        }
    }

    private static boolean isCovered(World world, int x, int y, int z) {
        Block above = world.getBlock(x, y + 1, z);
        return above.getMaterial()
            .isSolid() && !(above instanceof BlockFenceGate);
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return Item.getItemFromBlock(Blocks.dirt);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return side == 1 ? this.top : side == 0 ? Blocks.dirt.getIcon(0, 0) : this.blockIcon;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        this.top = register.registerIcon(this.getTextureName() + "_top");
        this.blockIcon = register.registerIcon(this.getTextureName() + "_side");
    }
}
