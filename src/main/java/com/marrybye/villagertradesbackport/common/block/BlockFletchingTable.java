package com.marrybye.villagertradesbackport.common.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.common.item.ModCreativeTab;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockFletchingTable extends Block {

    @SideOnly(Side.CLIENT)
    private IIcon topIcon;
    @SideOnly(Side.CLIENT)
    private IIcon frontIcon;
    @SideOnly(Side.CLIENT)
    private IIcon sideIcon;

    public BlockFletchingTable() {
        super(Material.wood);
        this.setHardness(2.5F);
        this.setResistance(2.5F);
        this.setStepSound(soundTypeWood);
        this.setBlockName("villagertradesbackport.fletching_table");
        this.setCreativeTab(ModCreativeTab.INSTANCE);
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
        int code = MathHelper.floor_double((double) (player.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
        world.setBlockMetadataWithNotify(x, y, z, code, 2);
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
            return this.sideIcon;
        }
        int facing = (meta & 3) == 0 ? 3 : (meta & 3) == 1 ? 4 : (meta & 3) == 2 ? 2 : 5;
        return side == facing ? this.frontIcon : this.sideIcon;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        this.topIcon = register.registerIcon("villagertradesbackport:fletching_table_top");
        this.frontIcon = register.registerIcon("villagertradesbackport:fletching_table_front");
        this.sideIcon = register.registerIcon("villagertradesbackport:fletching_table_side");
    }
}
