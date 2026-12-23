package com.marrybye.villagertradesbackport.common.block;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;
import com.marrybye.villagertradesbackport.common.item.ModCreativeTab;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public abstract class BlockFurnaceMachine extends BlockContainer {

    public enum FurnaceKind {
        BLAST_FURNACE,
        SMOKER
    }

    protected final FurnaceKind kind;
    protected final String guiIdName;

    @SideOnly(Side.CLIENT)
    protected IIcon frontIcon;
    @SideOnly(Side.CLIENT)
    protected IIcon frontOnIcon;
    @SideOnly(Side.CLIENT)
    protected IIcon sideIcon;
    @SideOnly(Side.CLIENT)
    protected IIcon topIcon;
    @SideOnly(Side.CLIENT)
    protected IIcon bottomIcon;

    protected BlockFurnaceMachine(FurnaceKind kind, String guiIdName) {
        super(Material.rock);
        this.kind = kind;
        this.guiIdName = guiIdName;
        this.setHardness(3.5F);
        this.setResistance(3.5F);
        this.setStepSound(soundTypeStone);
        this.setCreativeTab(ModCreativeTab.INSTANCE);
    }

    public FurnaceKind getKind() {
        return this.kind;
    }

    public String getGuiIdName() {
        return this.guiIdName;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityMachineFurnace(this.kind);
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
        int code = MathHelper.floor_double((double) (player.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
        // 0=north, 1=east, 2=south, 3=west: the front faces the player who placed the block.
        world.setBlockMetadataWithNotify(x, y, z, code, 2);
    }

    public static int getFacingSide(int meta) {
        switch (meta & 3) {
            case 0:
                return 2; // north
            case 1:
                return 5; // east
            case 2:
                return 3; // south
            default:
                return 4; // west
        }
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (!world.isRemote) {
            int guiId = this.kind == FurnaceKind.BLAST_FURNACE
                ? com.marrybye.villagertradesbackport.common.inventory.ModGuiHandler.GUI_BLAST_FURNACE
                : com.marrybye.villagertradesbackport.common.inventory.ModGuiHandler.GUI_SMOKER;
            player.openGui(VillagerTradesBackport.instance, guiId, world, x, y, z);
        }
        return true;
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityMachineFurnace) {
            ((TileEntityMachineFurnace) tile).dropContents();
        }
        super.breakBlock(world, x, y, z, block, meta);
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        return (world.getBlockMetadata(x, y, z) & 4) != 0 ? 13 : 0;
    }

    @Override
    public int quantityDropped(Random random) {
        return 1;
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return Item.getItemFromBlock(this);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        boolean lit = (meta & 4) != 0;
        if (side == 1) {
            return this.topIcon;
        }
        if (side == 0) {
            return this.bottomIcon;
        }
        if (side == getFacingSide(meta)) {
            return lit ? this.frontOnIcon : this.frontIcon;
        }
        return this.sideIcon;
    }

    @SideOnly(Side.CLIENT)
    protected abstract void registerIconsInternal(IIconRegister register);

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        registerIconsInternal(register);
    }
}
