package com.marrybye.villagertradesbackport.common.block.modern;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.client.renderer.BlockModels;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Up to four sea pickles on land, where they do not glow. Metadata: number of pickles minus one. */
public class BlockSeaPickle extends Block implements IModelBlock {

    static final int MOST = 3;
    private static final String[] MODELS = { "dead_sea_pickle", "two_dead_sea_pickles", "three_dead_sea_pickles",
        "four_dead_sea_pickles" };
    /** Distance of the bounds from the sides and their height, in pixels. */
    private static final int[] MARGIN = { 6, 3, 2, 2 };
    private static final int[] HEIGHT = { 6, 6, 6, 7 };

    BlockSeaPickle() {
        super(Material.plants);
        this.setHardness(0.0F);
        this.setStepSound(soundTypeGrass);
        ModernBlocks.setup(this, "sea_pickle");
        this.setShape(0);
    }

    private void setShape(int meta) {
        float margin = MARGIN[meta & MOST] / 16.0F;
        this.setBlockBounds(margin, 0.0F, margin, 1.0F - margin, HEIGHT[meta & MOST] / 16.0F, 1.0F - margin);
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        this.setShape(world.getBlockMetadata(x, y, z));
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        this.setBlockBoundsBasedOnState(world, x, y, z);
        return super.getCollisionBoundingBoxFromPool(world, x, y, z);
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return super.canPlaceBlockAt(world, x, y, z) && this.canBlockStay(world, x, y, z);
    }

    @Override
    public boolean canBlockStay(World world, int x, int y, int z) {
        return World.doesBlockHaveSolidTopSurface(world, x, y - 1, z);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (!this.canBlockStay(world, x, y, z)) {
            this.dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
            world.setBlockToAir(x, y, z);
        }
    }

    @Override
    public int quantityDropped(int meta, int fortune, Random random) {
        return (meta & MOST) + 1;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public String getModel(int meta) {
        return MODELS[meta & MOST];
    }

    @Override
    public int getModelRotation(int meta) {
        return 0;
    }

    @Override
    public int getRenderType() {
        return ModernBlocks.modelRenderId;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public String getItemIconName() {
        return this.getTextureName();
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        super.registerBlockIcons(register);
        for (String model : MODELS) {
            BlockModels.load(register, model);
        }
    }
}
