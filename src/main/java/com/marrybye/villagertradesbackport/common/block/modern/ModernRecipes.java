package com.marrybye.villagertradesbackport.common.block.modern;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.RecipeSorter;
import net.minecraftforge.oredict.ShapedOreRecipe;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;

import cpw.mods.fml.common.registry.GameRegistry;

/** Recipes of 26.4 for the own blocks of newer versions. */
final class ModernRecipes {

    private static final int ANY = OreDictionary.WILDCARD_VALUE;
    private static final int CHARCOAL = 1;
    private static final int LIME_DYE = 10;
    private static final int RED_DYE = 1;

    /** The recipes of 1.7.10 take any planks and any wool, so those for a certain one have to come first. */
    public static final class PreciseRecipe extends ShapedRecipes {

        PreciseRecipe(int width, int height, ItemStack[] ingredients, ItemStack output) {
            super(width, height, ingredients, output);
        }
    }

    private ModernRecipes() {}

    static void init() {
        RecipeSorter.register(
            VillagerTradesBackport.MODID + ":precise",
            PreciseRecipe.class,
            RecipeSorter.Category.SHAPED,
            "before:minecraft:shaped");
        RecipeSorter.register(
            VillagerTradesBackport.MODID + ":dye_bed",
            RecipeDyeBed.class,
            RecipeSorter.Category.SHAPELESS,
            "after:minecraft:shapeless");
        addWoods();
        addStones();
        for (int color = 0; color < ModernBlocks.COLORS.length; ++color) {
            ItemStack wool = new ItemStack(Blocks.wool, 1, color);
            addPrecise(
                ModernBlocks.COLORS[color] + "_bed",
                1,
                new String[] { "###", "XXX" },
                wool,
                new ItemStack(Blocks.planks, 1, ANY));
            smelt(
                new ItemStack(Blocks.stained_hardened_clay, 1, color),
                ModernBlocks.COLORS[color] + "_glazed_terracotta");
        }
        GameRegistry.addRecipe(new RecipeDyeBed());
        addOthers();
    }

    private static void addWoods() {
        for (int i = 0; i < ModernBlocks.WOODS.length; ++i) {
            String wood = ModernBlocks.WOODS[i];
            ItemStack planks = new ItemStack(Blocks.planks, 1, i);
            ItemStack stick = new ItemStack(Items.stick);
            addPrecise(wood + "_fence", 3, new String[] { "#X#", "#X#" }, planks, stick);
            addPrecise(wood + "_fence_gate", 1, new String[] { "X#X", "X#X" }, planks, stick);
            addPrecise(wood + "_door", 3, new String[] { "##", "##", "##" }, planks, null);
            addPrecise(wood + "_trapdoor", 2, new String[] { "###", "###" }, planks, null);
            addPrecise(wood + "_button", 1, new String[] { "#" }, planks, null);
            addPrecise(wood + "_pressure_plate", 1, new String[] { "##" }, planks, null);
            addPrecise(wood + "_sign", 3, new String[] { "###", "###", " X " }, planks, stick);

            ItemStack log = new ItemStack(
                i < ModernBlocks.FIRST_LOGS ? Blocks.log : Blocks.log2,
                1,
                i % ModernBlocks.FIRST_LOGS);
            addSquare(log, wood + "_wood", 3);
            ItemStack stripped = ModernBlocks.getStack("stripped_" + wood + "_log", 1);
            addSquare(stripped, "stripped_" + wood + "_wood", 3);
            for (ItemStack pillar : new ItemStack[] { stripped, ModernBlocks.getStack(wood + "_wood", 1),
                ModernBlocks.getStack("stripped_" + wood + "_wood", 1) }) {
                if (pillar != null) {
                    GameRegistry.addShapelessRecipe(new ItemStack(Blocks.planks, 4, i), pillar);
                    GameRegistry.addSmelting(pillar, new ItemStack(Items.coal, 1, CHARCOAL), 0.15F);
                    OreDictionary.registerOre("logWood", pillar);
                }
            }
        }
    }

    private static void addStones() {
        ItemStack granite = ModernBlocks.getStack("granite", 1);
        ItemStack diorite = ModernBlocks.getStack("diorite", 1);
        ItemStack andesite = ModernBlocks.getStack("andesite", 2);
        if (diorite != null) {
            ItemStack two = diorite.copy();
            two.stackSize = 2;
            GameRegistry.addShapedRecipe(two, "CQ", "QC", 'C', Blocks.cobblestone, 'Q', Items.quartz);
            if (granite != null) {
                GameRegistry.addShapelessRecipe(granite, diorite, Items.quartz);
            }
            if (andesite != null) {
                GameRegistry.addShapelessRecipe(andesite, diorite, Blocks.cobblestone);
            }
        }
        for (String name : new String[] { "granite", "diorite", "andesite" }) {
            addSquare(ModernBlocks.getStack(name, 1), "polished_" + name, 4);
        }
        for (String name : ModernBlocks.SLABS) {
            ItemStack full = getFull(name);
            if (full != null) {
                add(ModernBlocks.getStack(name + "_slab", 6), "###", '#', full);
                add(ModernBlocks.getStack(name + "_stairs", 4), "#  ", "## ", "###", '#', full);
            }
        }
        for (String name : ModernBlocks.WALLS) {
            ItemStack full = getFull(name);
            if (full != null) {
                add(ModernBlocks.getStack(name + "_wall", 6), "###", "###", '#', full);
            }
        }
        smelt(new ItemStack(Blocks.stone), "smooth_stone");
        smelt(new ItemStack(Blocks.sandstone), "smooth_sandstone");
    }

    private static ItemStack getFull(String name) {
        ModernBlocks.Variant full = ModernBlocks.find(name);
        if (full != null) {
            return full.toStack(1);
        }
        Block block = "sandstone".equals(name) ? Blocks.sandstone
            : "mossy_cobblestone".equals(name) ? Blocks.mossy_cobblestone : null;
        return block != null ? new ItemStack(block) : null;
    }

    private static void addOthers() {
        add(ModernBlocks.getStack("blue_ice", 1), "###", "###", "###", '#', Blocks.packed_ice);
        ItemStack lantern = ModernBlocks.getStack("lantern", 1);
        if (lantern != null) {
            // 1.7.10 has no iron nuggets, but other mods can add them.
            GameRegistry
                .addRecipe(new ShapedOreRecipe(lantern, "XXX", "X#X", "XXX", 'X', "nuggetIron", '#', Blocks.torch));
            GameRegistry.addShapelessRecipe(lantern, Items.iron_ingot, Blocks.torch);
        }
        ItemStack campfire = ModernBlocks.getStack("campfire", 1);
        if (campfire != null) {
            GameRegistry.addRecipe(
                new ShapedOreRecipe(
                    campfire,
                    " S ",
                    "SCS",
                    "LLL",
                    'S',
                    Items.stick,
                    'C',
                    new ItemStack(Items.coal, 1, ANY),
                    'L',
                    "logWood"));
        }
        Item beetroot = ModernBlocks.getItem("beetroot");
        if (beetroot != null) {
            add(ModernBlocks.getStack("beetroot_soup", 1), "OOO", "OOO", " B ", 'O', beetroot, 'B', Items.bowl);
            GameRegistry.addShapelessRecipe(new ItemStack(Items.dye, 1, RED_DYE), beetroot);
            OreDictionary.registerOre("cropBeetroot", beetroot);
        }
        ItemStack pickle = ModernBlocks.getStack("sea_pickle", 1);
        if (pickle != null) {
            GameRegistry.addSmelting(pickle, new ItemStack(Items.dye, 1, LIME_DYE), 0.1F);
        }
    }

    private static void add(ItemStack output, Object... recipe) {
        if (output != null) {
            GameRegistry.addShapedRecipe(output, recipe);
        }
    }

    /** Four blocks in a square. */
    private static void addSquare(ItemStack input, String output, int count) {
        if (input != null) {
            add(ModernBlocks.getStack(output, count), "##", "##", '#', input);
        }
    }

    private static void smelt(ItemStack input, String output) {
        ItemStack result = ModernBlocks.getStack(output, 1);
        if (result != null) {
            GameRegistry.addSmelting(input, result, 0.1F);
        }
    }

    private static void addPrecise(String output, int count, String[] pattern, ItemStack main, ItemStack other) {
        ItemStack result = ModernBlocks.getStack(output, count);
        if (result == null) {
            return;
        }
        int width = pattern[0].length();
        ItemStack[] ingredients = new ItemStack[width * pattern.length];
        for (int i = 0; i < ingredients.length; ++i) {
            char symbol = pattern[i / width].charAt(i % width);
            ingredients[i] = symbol == '#' ? main : symbol == 'X' ? other : null;
        }
        GameRegistry.addRecipe(new PreciseRecipe(width, pattern.length, ingredients, result));
    }
}
