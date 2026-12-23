package com.marrybye.villagertradesbackport.common.banner;

import java.util.ArrayList;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.villagertradesbackport.common.item.ModCreativeTab;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Standing (metadata is the rotation) and wall (metadata is the facing) banner. */
public class BlockBanner extends BlockContainer {

    public BlockBanner() {
        super(Material.wood);
        this.setBlockName("villagertradesbackport.banner");
        this.setCreativeTab(ModCreativeTab.INSTANCE);
        this.setHardness(1.0F);
        this.setStepSound(soundTypeWood);
        this.disableStats();
        this.setBlockBounds(0.25F, 0.0F, 0.25F, 0.75F, 1.0F, 0.75F);
    }

    private static TileEntityBanner getTile(IBlockAccess world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(x, y, z);
        return tile instanceof TileEntityBanner ? (TileEntityBanner) tile : null;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityBanner();
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        TileEntityBanner tile = getTile(world, x, y, z);
        if (tile == null || tile.isStanding()) {
            this.setBlockBounds(0.25F, 0.0F, 0.25F, 0.75F, 1.0F, 0.75F);
            return;
        }
        float height = 0.78125F;
        switch (world.getBlockMetadata(x, y, z)) {
            case 2:
                this.setBlockBounds(0.0F, 0.0F, 0.875F, 1.0F, height, 1.0F);
                break;
            case 3:
                this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, height, 0.125F);
                break;
            case 4:
                this.setBlockBounds(0.875F, 0.0F, 0.0F, 1.0F, height, 1.0F);
                break;
            default:
                this.setBlockBounds(0.0F, 0.0F, 0.0F, 0.125F, height, 1.0F);
                break;
        }
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null;
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        TileEntityBanner tile = getTile(world, x, y, z);
        boolean supported;
        if (tile == null || tile.isStanding()) {
            supported = world.getBlock(x, y - 1, z)
                .getMaterial()
                .isSolid();
        } else {
            ForgeDirection wall = ForgeDirection.getOrientation(world.getBlockMetadata(x, y, z))
                .getOpposite();
            supported = world.getBlock(x + wall.offsetX, y, z + wall.offsetZ)
                .getMaterial()
                .isSolid();
        }
        if (!supported) {
            this.dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
            world.setBlockToAir(x, y, z);
        }
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<ItemStack>();
        TileEntityBanner tile = getTile(world, x, y, z);
        if (tile != null) {
            drops.add(tile.toStack());
        }
        return drops;
    }

    /** Keeps the tile entity until {@link #harvestBlock} has read the patterns. */
    @Override
    public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
        return willHarvest || super.removedByPlayer(world, player, x, y, z, false);
    }

    @Override
    public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta) {
        super.harvestBlock(world, player, x, y, z, meta);
        world.setBlockToAir(x, y, z);
    }

    @Override
    public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
        TileEntityBanner tile = getTile(world, x, y, z);
        return tile != null ? tile.toStack() : null;
    }

    @Override
    public boolean getBlocksMovement(IBlockAccess world, int x, int y, int z) {
        return true;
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
    public int getRenderType() {
        return -1;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {}

    /** Only used for breaking particles. */
    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return Blocks.planks.getIcon(side, 0);
    }
}
