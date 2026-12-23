package com.marrybye.villagertradesbackport.common.item;

import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** Saves its holder from death, see {@link TotemHandler}. */
public class ItemTotem extends Item {

    public ItemTotem() {
        this.setUnlocalizedName("villagertradesbackport.totem_of_undying");
        this.setTextureName("villagertradesbackport:totem_of_undying");
        this.setMaxStackSize(1);
        this.setCreativeTab(ModCreativeTab.INSTANCE);
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.uncommon;
    }
}
