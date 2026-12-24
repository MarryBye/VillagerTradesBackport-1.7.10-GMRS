package com.marrybye.villagertradesbackport.common.trade;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

import com.marrybye.villagertradesbackport.common.compat.ModCompatItems;

/**
 * Stonecutter recipes for the blocks of 1.7.10 and those of newer versions that are present.
 */
public final class StonecutterRecipes {

    private static final Map<String, List<ItemStack>> RECIPES = new HashMap<String, List<ItemStack>>();
    private static boolean initialized = false;

    private StonecutterRecipes() {}

    public static synchronized void init() {
        RECIPES.clear();
        add(new ItemStack(Blocks.stone), new ItemStack(Blocks.stonebrick, 1, 0));
        add(new ItemStack(Blocks.stone), new ItemStack(Blocks.stone_slab, 2, 0));
        add(new ItemStack(Blocks.stone), new ItemStack(Blocks.stone_slab, 2, 5));
        add(new ItemStack(Blocks.stone), new ItemStack(Blocks.stone_brick_stairs, 1, 0));

        add(new ItemStack(Blocks.cobblestone), new ItemStack(Blocks.stone_slab, 2, 3));
        add(new ItemStack(Blocks.cobblestone), new ItemStack(Blocks.stone_stairs));
        add(new ItemStack(Blocks.cobblestone), new ItemStack(Blocks.cobblestone_wall, 1, 0));
        add(new ItemStack(Blocks.cobblestone), new ItemStack(Blocks.stonebrick, 1, 0));

        add(new ItemStack(Blocks.stonebrick, 1, 0), new ItemStack(Blocks.stone_slab, 2, 5));
        add(new ItemStack(Blocks.stonebrick, 1, 0), new ItemStack(Blocks.stone_brick_stairs));
        add(new ItemStack(Blocks.stonebrick, 1, 0), new ItemStack(Blocks.stonebrick, 1, 3));
        add(new ItemStack(Blocks.stonebrick, 1, 0), new ItemStack(Blocks.stonebrick, 1, 1));
        add(new ItemStack(Blocks.stonebrick, 1, 0), new ItemStack(Blocks.stonebrick, 1, 2));

        add(new ItemStack(Blocks.sandstone, 1, 0), new ItemStack(Blocks.sandstone, 1, 1));
        add(new ItemStack(Blocks.sandstone, 1, 0), new ItemStack(Blocks.sandstone, 1, 2));
        add(new ItemStack(Blocks.sandstone, 1, 0), new ItemStack(Blocks.stone_slab, 2, 1));
        add(new ItemStack(Blocks.sandstone, 1, 0), new ItemStack(Blocks.sandstone_stairs));

        add(new ItemStack(Blocks.brick_block), new ItemStack(Blocks.stone_slab, 2, 4));
        add(new ItemStack(Blocks.brick_block), new ItemStack(Blocks.brick_stairs));
        add(new ItemStack(Blocks.nether_brick), new ItemStack(Blocks.stone_slab, 2, 6));
        add(new ItemStack(Blocks.nether_brick), new ItemStack(Blocks.nether_brick_stairs));
        add(new ItemStack(Blocks.quartz_block, 1, 0), new ItemStack(Blocks.stone_slab, 2, 7));
        add(new ItemStack(Blocks.quartz_block, 1, 0), new ItemStack(Blocks.quartz_stairs));
        add(new ItemStack(Blocks.quartz_block, 1, 0), new ItemStack(Blocks.quartz_block, 1, 2));
        add(new ItemStack(Blocks.quartz_block, 1, 0), new ItemStack(Blocks.quartz_block, 1, 1));

        for (String stone : new String[] { "granite", "diorite", "andesite" }) {
            String polished = "polished_" + stone;
            ItemStack base = getModern(stone, 1);
            add(base, getModern(stone + "_slab", 2));
            add(base, getModern(stone + "_stairs", 1));
            add(base, getModern(stone + "_wall", 1));
            add(base, getModern(polished, 1));
            for (ItemStack input : new ItemStack[] { base, getModern(polished, 1) }) {
                add(input, getModern(polished + "_slab", 2));
                add(input, getModern(polished + "_stairs", 1));
            }
        }
        add(new ItemStack(Blocks.sandstone), getModern("sandstone_wall", 1));
        ItemStack smoothSandstone = getModern("smooth_sandstone", 1);
        add(smoothSandstone, getModern("smooth_sandstone_slab", 2));
        add(smoothSandstone, getModern("smooth_sandstone_stairs", 1));
        add(getModern("smooth_stone", 1), new ItemStack(Blocks.stone_slab, 2, 0));
        ItemStack mossy = new ItemStack(Blocks.mossy_cobblestone);
        add(mossy, getModern("mossy_cobblestone_slab", 2));
        add(mossy, getModern("mossy_cobblestone_stairs", 1));
        add(mossy, new ItemStack(Blocks.cobblestone_wall, 1, 1));
        initialized = true;
    }

    private static ItemStack getModern(String name, int count) {
        return ModCompatItems.getModern(name, count, null);
    }

    private static void add(ItemStack input, ItemStack output) {
        if (input == null || output == null) {
            return;
        }
        String key = key(input);
        List<ItemStack> list = RECIPES.get(key);
        if (list == null) {
            list = new ArrayList<ItemStack>();
            RECIPES.put(key, list);
        }
        for (ItemStack existing : list) {
            if (existing.getItem() == output.getItem() && existing.getItemDamage() == output.getItemDamage()
                && existing.stackSize == output.stackSize) {
                return;
            }
        }
        list.add(output.copy());
    }

    private static String key(ItemStack stack) {
        if (stack == null || stack.getItem() == null) {
            return "";
        }
        return stack.getItem()
            .getUnlocalizedName() + "@"
            + stack.getItemDamage();
    }

    public static boolean hasRecipes(ItemStack input) {
        return !getRecipes(input).isEmpty();
    }

    public static List<ItemStack> getRecipes(ItemStack input) {
        if (!initialized) {
            init();
        }
        if (input == null) {
            return Collections.emptyList();
        }
        List<ItemStack> list = RECIPES.get(key(input));
        return list != null ? list : Collections.emptyList();
    }
}
