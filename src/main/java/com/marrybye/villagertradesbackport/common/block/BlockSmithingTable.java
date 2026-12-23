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
import com.marrybye.villagertradesbackport.common.trade.SmithingRecipes;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockSmithingTable extends Block {

    @SideOnly(Side.CLIENT)
    private IIcon topIcon;
    @SideOnly(Side.CLIENT)
    private IIcon frontIcon;
    @SideOnly(Side.CLIENT)
    private IIcon sideIcon;
    @SideOnly(Side.CLIENT)
    private IIcon bottomIcon;

    public BlockSmithingTable() {
        super(Material.wood);
        this.setHardness(2.5F);
        this.setResistance(2.5F);
        this.setStepSound(soundTypeWood);
        this.setBlockName("villagertradesbackport.smithing_table");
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
        // Without netherite there is nothing to smith, so the block stays inert like the 1.14 smithing table.
        if (!SmithingRecipes.hasRecipes()) {
            return false;
        }
        if (!world.isRemote) {
            player.openGui(VillagerTradesBackport.instance, ModGuiHandler.GUI_SMITHING_TABLE, world, x, y, z);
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
            return this.bottomIcon;
        }
        int facing = (meta & 3) == 0 ? 3 : (meta & 3) == 1 ? 4 : (meta & 3) == 2 ? 2 : 5;
        return side == facing ? this.frontIcon : this.sideIcon;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        this.topIcon = register.registerIcon("villagertradesbackport:smithing_table_top");
        this.frontIcon = register.registerIcon("villagertradesbackport:smithing_table_front");
        this.sideIcon = register.registerIcon("villagertradesbackport:smithing_table_side");
        this.bottomIcon = register.registerIcon("villagertradesbackport:smithing_table_bottom");
    }
}
