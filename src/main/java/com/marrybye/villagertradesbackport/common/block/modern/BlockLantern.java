package com.marrybye.villagertradesbackport.common.block.modern;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockWall;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.villagertradesbackport.client.renderer.BlockModels;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Lantern that stands or hangs. */
public class BlockLantern extends Block implements IModelBlock {

    private static final int HANGING = 1;

    BlockLantern() {
        super(Material.iron);
        this.setHardness(3.5F);
        this.setLightLevel(1.0F);
        this.setStepSound(soundTypeMetal);
        ModernBlocks.setup(this, "lantern");
        this.setShape(0);
    }

    private void setShape(int meta) {
        float bottom = (meta & HANGING) * 0.0625F;
        this.setBlockBounds(0.3125F, bottom, 0.3125F, 0.6875F, bottom + 0.5625F, 0.6875F);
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

    private static boolean hasSupport(World world, int x, int y, int z, int meta) {
        boolean hanging = (meta & HANGING) != 0;
        int supportY = hanging ? y + 1 : y - 1;
        Block support = world.getBlock(x, supportY, z);
        return support instanceof BlockFence || support instanceof BlockWall
            || support.isSideSolid(world, x, supportY, z, hanging ? ForgeDirection.DOWN : ForgeDirection.UP)
            || !hanging && support.canPlaceTorchOnTop(world, x, supportY, z);
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return super.canPlaceBlockAt(world, x, y, z)
            && (hasSupport(world, x, y, z, 0) || hasSupport(world, x, y, z, HANGING));
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
        int wanted = side == 0 ? HANGING : 0;
        return hasSupport(world, x, y, z, wanted) ? wanted : wanted ^ HANGING;
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        int meta = world.getBlockMetadata(x, y, z);
        if (!hasSupport(world, x, y, z, meta)) {
            this.dropBlockAsItem(world, x, y, z, meta, 0);
            world.setBlockToAir(x, y, z);
        }
    }

    @Override
    public int getMobilityFlag() {
        return 1;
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
        return (meta & HANGING) != 0 ? "lantern_hanging" : "lantern";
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
        BlockModels.load(register, "lantern");
        BlockModels.load(register, "lantern_hanging");
    }
}
