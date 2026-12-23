package com.marrybye.villagertradesbackport.common.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.Item;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Creative tab with every block and item of this mod. */
public final class ModCreativeTab extends CreativeTabs {

    public static final CreativeTabs INSTANCE = new ModCreativeTab();

    private ModCreativeTab() {
        super(VillagerTradesBackport.MODID);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public Item getTabIconItem() {
        return Items.emerald;
    }
}
