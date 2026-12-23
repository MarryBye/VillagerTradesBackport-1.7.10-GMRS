package com.marrybye.villagertradesbackport.common.world;

import java.util.Random;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import com.marrybye.villagertradesbackport.common.item.ModItems;

/** Loot tables chests/woodland_mansion and chests/pillager_outpost of 26.4 without the items 1.7.10 does not have. */
final class StructureLoot {

    private static final class Entry {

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

    private static final Entry[] MANSION_TREASURE = { entry(Items.lead, 20), entry(Items.golden_apple, 15),
        new Entry(new ItemStack(Items.golden_apple, 1, 1), 2, 1, 1), entry(Items.record_13, 15),
        entry(Items.record_cat, 15), entry(Items.chainmail_chestplate, 10), entry(Items.diamond_hoe, 15),
        entry(Items.diamond_chestplate, 5), entry(Items.book, 10) };
    private static final Entry[] MANSION_SUPPLIES = { entry(Items.iron_ingot, 10, 1, 4),
        entry(Items.gold_ingot, 5, 1, 4), entry(Items.bread, 20), entry(Items.wheat, 20, 1, 4), entry(Items.bucket, 10),
        entry(Items.redstone, 15, 1, 4), entry(Items.coal, 15, 1, 4), entry(Items.melon_seeds, 10, 2, 4),
        entry(Items.pumpkin_seeds, 10, 2, 4) };
    private static final Entry[] MANSION_REMAINS = { entry(Items.bone, 10, 1, 8), entry(Items.gunpowder, 10, 1, 8),
        entry(Items.rotten_flesh, 10, 1, 8), entry(Items.string, 10, 1, 8) };

    private static final Entry[] OUTPOST_FOOD = { entry(Items.wheat, 7, 3, 5), entry(Items.potato, 5, 2, 5),
        entry(Items.carrot, 5, 3, 5) };
    private static final Entry[] OUTPOST_LOGS = { new Entry(new ItemStack(Blocks.log2, 1, 1), 1, 2, 3) };
    private static final Entry[] OUTPOST_SUPPLIES = { entry(Items.experience_bottle, 7), entry(Items.string, 4, 1, 6),
        entry(Items.arrow, 4, 2, 7), new Entry(new ItemStack(Blocks.tripwire_hook), 3, 1, 3),
        entry(Items.iron_ingot, 3, 1, 3), entry(Items.book, 1) };

    private StructureLoot() {}

    private static Entry entry(Item item, int weight) {
        return entry(item, weight, 1, 1);
    }

    private static Entry entry(Item item, int weight, int min, int max) {
        return new Entry(new ItemStack(item), weight, min, max);
    }

    static void fillMansionChest(IInventory chest, Random random) {
        roll(chest, random, MANSION_TREASURE, 1 + random.nextInt(3));
        roll(chest, random, MANSION_SUPPLIES, 1 + random.nextInt(4));
        roll(chest, random, MANSION_REMAINS, 3);
    }

    static void fillOutpostChest(IInventory chest, Random random) {
        if (random.nextBoolean()) {
            put(chest, random, ModItems.createCrossbow(1));
        }
        roll(chest, random, OUTPOST_FOOD, 2 + random.nextInt(2));
        roll(chest, random, OUTPOST_LOGS, 1 + random.nextInt(3));
        roll(chest, random, OUTPOST_SUPPLIES, 2 + random.nextInt(2));
    }

    private static void roll(IInventory chest, Random random, Entry[] pool, int rolls) {
        int total = 0;
        for (Entry entry : pool) {
            total += entry.weight;
        }
        for (int i = 0; i < rolls; ++i) {
            int pick = random.nextInt(total);
            for (Entry entry : pool) {
                pick -= entry.weight;
                if (pick < 0) {
                    put(chest, random, create(entry, random));
                    break;
                }
            }
        }
    }

    private static ItemStack create(Entry entry, Random random) {
        if (entry.stack.getItem() == Items.book) {
            Enchantment[] enchantments = Enchantment.enchantmentsBookList;
            Enchantment enchantment = enchantments[random.nextInt(enchantments.length)];
            int levels = enchantment.getMaxLevel() - enchantment.getMinLevel() + 1;
            return Items.enchanted_book.getEnchantedItemStack(
                new EnchantmentData(enchantment, enchantment.getMinLevel() + random.nextInt(levels)));
        }
        ItemStack stack = entry.stack.copy();
        stack.stackSize = entry.min + random.nextInt(entry.max - entry.min + 1);
        return stack;
    }

    private static void put(IInventory chest, Random random, ItemStack stack) {
        int size = chest.getSizeInventory();
        int offset = random.nextInt(size);
        for (int i = 0; i < size; ++i) {
            int slot = (offset + i) % size;
            if (chest.getStackInSlot(slot) == null) {
                chest.setInventorySlotContents(slot, stack);
                return;
            }
        }
    }

    /** Fills a chest with the fixed items of a template. */
    static void fillTemplateItems(IInventory chest, NBTTagCompound tile) {
        NBTTagList items = tile.getTagList("Items", 10);
        for (int i = 0; i < items.tagCount(); ++i) {
            NBTTagCompound tag = items.getCompoundTagAt(i);
            ItemStack stack = createTemplateItem(tag.getString("id"), tag.getInteger("count"));
            int slot = tag.getInteger("Slot");
            if (stack != null && slot < chest.getSizeInventory()) {
                chest.setInventorySlotContents(slot, stack);
            }
        }
    }

    private static ItemStack createTemplateItem(String id, int count) {
        switch (id) {
            case "minecraft:allium":
                return new ItemStack(Blocks.red_flower, count, 2);
            case "minecraft:dark_oak_sapling":
                return new ItemStack(Blocks.sapling, count, 5);
            case "minecraft:ender_pearl":
                return new ItemStack(Items.ender_pearl, count);
            case "minecraft:iron_axe": {
                ItemStack axe = new ItemStack(Items.iron_axe, count);
                axe.addEnchantment(Enchantment.efficiency, 1);
                return axe;
            }
            default:
                return null;
        }
    }
}
