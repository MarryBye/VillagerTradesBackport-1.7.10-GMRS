package com.marrybye.villagertradesbackport.common.block.modern;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Granite, diorite and andesite with their polished variants. */
public class BlockModernStone extends Block implements IVariantNames {

    private final String[] names;
    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    BlockModernStone(String[] names) {
        super(Material.rock);
        this.names = names;
        this.setHardness(1.5F);
        this.setResistance(10.0F);
        this.setStepSound(soundTypePiston);
        ModernBlocks.setup(this, names[0]);
    }

    @Override
    public String getVariantName(int meta) {
        return this.names[meta % this.names.length];
    }

    @Override
    public int damageDropped(int meta) {
        return meta;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int i = 0; i < this.names.length; ++i) {
            if (ModernBlocks.isOwn(this.names[i])) {
                list.add(new ItemStack(item, 1, i));
            }
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return this.icons[meta % this.icons.length];
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        this.icons = new IIcon[this.names.length];
        for (int i = 0; i < this.names.length; ++i) {
            this.icons[i] = register.registerIcon(VillagerTradesBackport.MODID + ":" + this.names[i]);
        }
    }
}
