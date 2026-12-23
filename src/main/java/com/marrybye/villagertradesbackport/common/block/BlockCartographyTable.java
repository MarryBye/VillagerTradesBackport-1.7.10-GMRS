package com.marrybye.villagertradesbackport.common.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;
import com.marrybye.villagertradesbackport.common.inventory.ModGuiHandler;
import com.marrybye.villagertradesbackport.common.item.ModCreativeTab;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockCartographyTable extends Block {

    @SideOnly(Side.CLIENT)
    private IIcon topIcon;
    @SideOnly(Side.CLIENT)
    private IIcon side1Icon;
    @SideOnly(Side.CLIENT)
    private IIcon side2Icon;
    @SideOnly(Side.CLIENT)
    private IIcon side3Icon;

    public BlockCartographyTable() {
        super(Material.wood);
        this.setHardness(2.5F);
        this.setResistance(2.5F);
        this.setStepSound(soundTypeWood);
        this.setBlockName("villagertradesbackport.cartography_table");
        this.setCreativeTab(ModCreativeTab.INSTANCE);
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
        int code = MathHelper.floor_double((double) (player.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
        world.setBlockMetadataWithNotify(x, y, z, code, 2);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (!world.isRemote) {
            player.openGui(VillagerTradesBackport.instance, ModGuiHandler.GUI_CARTOGRAPHY_TABLE, world, x, y, z);
        }
        return true;
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        if (side == 1) {
            return this.topIcon;
        }
        if (side == 0) {
            return this.side1Icon;
        }
        int facing = (meta & 3) == 0 ? 3 : (meta & 3) == 1 ? 4 : (meta & 3) == 2 ? 2 : 5;
        if (side == facing) {
            return this.side2Icon;
        }
        return side == 2 || side == 3 ? this.side3Icon : this.side1Icon;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        this.topIcon = register.registerIcon("villagertradesbackport:cartography_table_top");
        this.side1Icon = register.registerIcon("villagertradesbackport:cartography_table_side1");
        this.side2Icon = register.registerIcon("villagertradesbackport:cartography_table_side2");
        this.side3Icon = register.registerIcon("villagertradesbackport:cartography_table_side3");
    }
}
