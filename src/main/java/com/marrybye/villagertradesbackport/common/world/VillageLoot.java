package com.marrybye.villagertradesbackport.common.world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.marrybye.villagertradesbackport.common.block.ModBlocks;
import com.marrybye.villagertradesbackport.common.compat.ModCompatItems;

/** Loot tables of the village chests of 26.4 without the items that 1.7.10 and the installed mods do not have. */
final class VillageLoot {

    private static final class Entry {

        /** Item, or null for nothing. */
        private final ItemStack stack;
        private final int weight;
        private final int min;
        private final int max;

        private Entry(ItemStack stack, int weight, int min, int max) {
            this.stack = stack;
            this.weight = weight;
            this.min = min;
            this.max = max;
        }
    }

    private static final class Pool {

        private final List<Entry> entries = new ArrayList<Entry>();
        private int minRolls;
        private int maxRolls;
        private int totalWeight;
    }

    private static final Map<String, ItemStack> RENAMED = new HashMap<String, ItemStack>();
    private static final Map<String, List<Pool>> CACHE = new HashMap<String, List<Pool>>();

    static {
        RENAMED.put("dandelion", new ItemStack(Blocks.yellow_flower));
        RENAMED.put("poppy", new ItemStack(Blocks.red_flower));
        RENAMED.put("oak_sapling", new ItemStack(Blocks.sapling));
        RENAMED.put("spruce_sapling", new ItemStack(Blocks.sapling, 1, 1));
        RENAMED.put("acacia_sapling", new ItemStack(Blocks.sapling, 1, 4));
        RENAMED.put("spruce_log", new ItemStack(Blocks.log, 1, 1));
        RENAMED.put("spruce_sign", new ItemStack(Items.sign));
        RENAMED.put("short_grass", new ItemStack(Blocks.tallgrass, 1, 1));
        RENAMED.put("fern", new ItemStack(Blocks.tallgrass, 1, 2));
        RENAMED.put("tall_grass", new ItemStack(Blocks.double_plant, 1, 2));
        RENAMED.put("large_fern", new ItemStack(Blocks.double_plant, 1, 3));
        RENAMED.put("dead_bush", new ItemStack(Blocks.deadbush));
        RENAMED.put("white_wool", new ItemStack(Blocks.wool));
        RENAMED.put("gray_wool", new ItemStack(Blocks.wool, 1, 7));
        RENAMED.put("light_gray_wool", new ItemStack(Blocks.wool, 1, 8));
        RENAMED.put("brown_wool", new ItemStack(Blocks.wool, 1, 12));
        RENAMED.put("black_wool", new ItemStack(Blocks.wool, 1, 15));
        RENAMED.put("green_dye", new ItemStack(Items.dye, 1, 2));
        RENAMED.put("lapis_lazuli", new ItemStack(Items.dye, 1, 4));
        RENAMED.put("yellow_dye", new ItemStack(Items.dye, 1, 11));
        RENAMED.put("cod", new ItemStack(Items.fish));
        RENAMED.put("salmon", new ItemStack(Items.fish, 1, 1));
        RENAMED.put("stone_bricks", new ItemStack(Blocks.stonebrick));
        RENAMED.put("snow_block", new ItemStack(Blocks.snow));
        RENAMED.put("map", new ItemStack(Items.map));
    }

    private VillageLoot() {}

    /** @param table name of the loot table without its folder */
    static void fill(IInventory chest, Random random, String table) {
        List<Pool> pools = CACHE.get(table);
        if (pools == null) {
            pools = read(JsonData.read("loot/village/" + table));
            CACHE.put(table, pools);
        }
        for (Pool pool : pools) {
            int rolls = pool.minRolls + random.nextInt(pool.maxRolls - pool.minRolls + 1);
            for (int i = 0; i < rolls && pool.totalWeight > 0; ++i) {
                roll(chest, random, pool);
            }
        }
    }

    private static void roll(IInventory chest, Random random, Pool pool) {
        int pick = random.nextInt(pool.totalWeight);
        for (Entry entry : pool.entries) {
            pick -= entry.weight;
            if (pick < 0) {
                if (entry.stack != null) {
                    ItemStack stack = entry.stack.copy();
                    stack.stackSize = entry.min + random.nextInt(entry.max - entry.min + 1);
                    StructureLoot.put(chest, random, stack);
                }
                return;
            }
        }
    }

    private static List<Pool> read(JsonObject table) {
        List<Pool> pools = new ArrayList<Pool>();
        for (JsonElement element : table.getAsJsonArray("pools")) {
            JsonObject json = element.getAsJsonObject();
            Pool pool = new Pool();
            int[] rolls = readRange(json.get("rolls"));
            pool.minRolls = rolls[0];
            pool.maxRolls = rolls[1];
            for (JsonElement choice : json.getAsJsonArray("entries")) {
                JsonObject entry = choice.getAsJsonObject();
                boolean isNothing = "empty".equals(
                    JsonData.stripDomain(
                        entry.get("type")
                            .getAsString()));
                ItemStack stack = isNothing ? null
                    : findItem(
                        JsonData.stripDomain(
                            entry.get("name")
                                .getAsString()));
                if (stack == null && !isNothing) {
                    continue;
                }
                int weight = entry.has("weight") ? entry.get("weight")
                    .getAsInt() : 1;
                int[] count = entry.has("modifier") ? readRange(
                    entry.getAsJsonObject("modifier")
                        .get("count"))
                    : new int[] { 1, 1 };
                pool.entries.add(new Entry(stack, weight, count[0], count[1]));
                pool.totalWeight += weight;
            }
            pools.add(pool);
        }
        return pools;
    }

    private static int[] readRange(JsonElement number) {
        if (number.isJsonPrimitive()) {
            return new int[] { number.getAsInt(), number.getAsInt() };
        }
        JsonObject range = number.getAsJsonObject();
        return new int[] { range.get("min")
            .getAsInt(),
            range.get("max")
                .getAsInt() };
    }

    private static ItemStack findItem(String name) {
        ItemStack renamed = RENAMED.get(name);
        if (renamed != null) {
            return renamed;
        }
        if ("barrel".equals(name) && ModBlocks.barrel != null) {
            return new ItemStack(ModBlocks.barrel);
        }
        if ("mutton".equals(name)) {
            return ModCompatItems.getItemStack("etfuturum", "mutton_raw", 1, 0, null);
        }
        Object item = Item.itemRegistry.getObject("minecraft:" + name);
        return item instanceof Item ? new ItemStack((Item) item) : ModCompatItems.getModern(name, 1, null);
    }
}
