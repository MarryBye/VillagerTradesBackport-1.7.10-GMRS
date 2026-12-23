package com.marrybye.villagertradesbackport.common.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;
import com.marrybye.villagertradesbackport.common.inventory.ModGuiHandler;
import com.marrybye.villagertradesbackport.common.item.ModCreativeTab;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockBarrel extends BlockContainer {

    @SideOnly(Side.CLIENT)
    private IIcon topIcon;
    @SideOnly(Side.CLIENT)
    private IIcon bottomIcon;
    @SideOnly(Side.CLIENT)
    private IIcon sideIcon;

    public BlockBarrel() {
        super(Material.wood);
        this.setHardness(2.5F);
        this.setResistance(2.5F);
        this.setStepSound(soundTypeWood);
        this.setBlockName("villagertradesbackport.barrel");
        this.setCreativeTab(ModCreativeTab.INSTANCE);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityBarrel();
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
        return side;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (!world.isRemote) {
            player.openGui(VillagerTradesBackport.instance, ModGuiHandler.GUI_BARREL, world, x, y, z);
        }
        return true;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityBarrel) {
            ((TileEntityBarrel) tile).dropContents();
        }
        super.breakBlock(world, x, y, z, block, meta);
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        // meta 0..5 stores the side the barrel was placed against (top, bottom, four walls).
        int orientation = meta & 7;
        if (orientation == 0) {
            if (side == 1) return this.topIcon;
            if (side == 0) return this.bottomIcon;
            return this.sideIcon;
        }
        if (orientation == 1) {
            if (side == 0) return this.topIcon;
            if (side == 1) return this.bottomIcon;
            return this.sideIcon;
        }
        if (side == orientation) {
            return this.topIcon;
        }
        if (side == opposite(orientation)) {
            return this.bottomIcon;
        }
        return this.sideIcon;
    }

    private static int opposite(int side) {
        switch (side) {
            case 0:
                return 1;
            case 1:
                return 0;
            case 2:
                return 3;
            case 3:
                return 2;
            case 4:
                return 5;
            default:
                return 4;
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        this.topIcon = register.registerIcon("villagertradesbackport:barrel_top");
        this.bottomIcon = register.registerIcon("villagertradesbackport:barrel_bottom");
        this.sideIcon = register.registerIcon("villagertradesbackport:barrel_side");
    }
}
