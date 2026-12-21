package com.marrybye.villagertradesbackport.common.trade;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.marrybye.villagertradesbackport.common.compat.ModCompatItems;

/**
 * 1.7.10 stonecutter recipes. Vanilla blocks cover the core stone set; Et Futurum Requiem provides granite,
 * diorite and andesite through etfuturum:stone metadata 1..6.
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
        add(new ItemStack(Blocks.stone), new ItemStack(Blocks.stone_slab, 2, 5));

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

        // Et Futurum Requiem stone variants.
        ItemStack granite = ModCompatItems.getGranite(1);
        ItemStack diorite = ModCompatItems.getDiorite(1);
        ItemStack andesite = ModCompatItems.getAndesite(1);
        addIfEfr(granite, ModCompatItems.getPolishedGranite(1));
        addIfEfr(diorite, ModCompatItems.getPolishedDiorite(1));
        addIfEfr(andesite, ModCompatItems.getPolishedAndesite(1));
        initialized = true;
    }

    private static void addIfEfr(ItemStack input, ItemStack output) {
        if (input != null && output != null && input.getItem() != Item.getItemFromBlock(Blocks.stone)) {
            add(input, output);
        }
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
