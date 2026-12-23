package com.marrybye.villagertradesbackport.common.trade;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.oredict.OreDictionary;

import com.marrybye.villagertradesbackport.common.compat.ModCompatItems;

/**
 * Diamond to netherite upgrades of the smithing table (1.16-1.19 rules: no template). Netherite only exists when Et
 * Futurum Requiem provides it, so the list is empty without that mod.
 */
public final class SmithingRecipes {

    private static final String NETHERITE_INGOT = "ingotNetherite";
    private static final Map<Item, Item> UPGRADES = new HashMap<Item, Item>();

    private SmithingRecipes() {}

    /** Called in postInit, after every mod has registered its items. */
    public static void init() {
        UPGRADES.clear();
        add(Items.diamond_sword, "netherite_sword");
        add(Items.diamond_pickaxe, "netherite_pickaxe");
        add(Items.diamond_axe, "netherite_axe");
        add(Items.diamond_shovel, "netherite_shovel", "netherite_spade");
        add(Items.diamond_hoe, "netherite_hoe");
        add(Items.diamond_helmet, "netherite_helmet");
        add(Items.diamond_chestplate, "netherite_chestplate");
        add(Items.diamond_leggings, "netherite_leggings");
        add(Items.diamond_boots, "netherite_boots");
    }

    private static void add(Item base, String... resultNames) {
        for (String name : resultNames) {
            Item result = ModCompatItems.getItem("etfuturum", name);
            if (result != null) {
                UPGRADES.put(base, result);
                return;
            }
        }
    }

    public static boolean hasRecipes() {
        return !UPGRADES.isEmpty();
    }

    public static boolean isUpgradeable(ItemStack stack) {
        return stack != null && UPGRADES.containsKey(stack.getItem());
    }

    public static boolean isUpgradeMaterial(ItemStack stack) {
        if (stack == null) {
            return false;
        }
        for (ItemStack ingot : OreDictionary.getOres(NETHERITE_INGOT)) {
            if (OreDictionary.itemMatches(ingot, stack, false)) {
                return true;
            }
        }
        return false;
    }

    /** The upgrade keeps the damage, enchantments and name of the base item. */
    public static ItemStack getResult(ItemStack base, ItemStack material) {
        if (!isUpgradeable(base) || !isUpgradeMaterial(material)) {
            return null;
        }
        ItemStack result = new ItemStack(UPGRADES.get(base.getItem()), 1, base.getItemDamage());
        if (base.hasTagCompound()) {
            result.setTagCompound(
                (NBTTagCompound) base.getTagCompound()
                    .copy());
        }
        return result;
    }
}
