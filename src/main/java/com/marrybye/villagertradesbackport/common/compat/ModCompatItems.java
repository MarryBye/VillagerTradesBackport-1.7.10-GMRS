package com.marrybye.villagertradesbackport.common.compat;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

import com.marrybye.villagertradesbackport.common.banner.ModBanners;
import com.marrybye.villagertradesbackport.common.block.ModBlocks;
import com.marrybye.villagertradesbackport.common.block.modern.ModernBlocks;
import com.marrybye.villagertradesbackport.common.item.ModItems;

import cpw.mods.fml.common.registry.GameRegistry;

public class ModCompatItems {

    private static final Object MISSING = new Object();
    private static final Map<String, Object> BLOCK_CACHE = new HashMap<String, Object>();
    private static final Map<String, Object> ITEM_CACHE = new HashMap<String, Object>();
    private static boolean cacheReady = false;
    private static final Random RANDOM = new Random();
    private static final Potion[] TIPPED_ARROW_POTIONS = new Potion[] { Potion.poison, Potion.weakness,
        Potion.moveSlowdown, Potion.harm, Potion.heal, Potion.regeneration, Potion.fireResistance, Potion.nightVision,
        Potion.invisibility, Potion.jump, Potion.digSpeed, Potion.damageBoost, Potion.waterBreathing,
        Potion.moveSpeed };

    public static void postInit() {
        BLOCK_CACHE.clear();
        ITEM_CACHE.clear();
        cacheReady = true;
    }

    private static Object lookup(String modId, String name, boolean block) {
        String key = modId + ":" + name;
        Map<String, Object> cache = block ? BLOCK_CACHE : ITEM_CACHE;
        if (cacheReady && cache.containsKey(key)) {
            Object cached = cache.get(key);
            return cached == MISSING ? null : cached;
        }
        Object resolved = block ? GameRegistry.findBlock(modId, name) : GameRegistry.findItem(modId, name);
        if (cacheReady) {
            cache.put(key, resolved != null ? resolved : MISSING);
        }
        return resolved;
    }

    public static Block getBlock(String modId, String name, Block fallback) {
        Object block = lookup(modId, name, true);
        return block instanceof Block ? (Block) block : fallback;
    }

    public static Item getItem(String modId, String name) {
        Object item = lookup(modId, name, false);
        return item instanceof Item ? (Item) item : null;
    }

    public static ItemStack getItemStack(String modId, String name, int count, int meta, ItemStack fallback) {
        Item item = getItem(modId, name);
        if (item != null) {
            return new ItemStack(item, count, meta);
        }
        Block block = getBlock(modId, name, null);
        if (block != null) {
            return new ItemStack(block, count, meta);
        }
        return fallback != null ? fallback.copy() : null;
    }

    /** Item of a newer version: that of this mod, that of Et Futurum Requiem, or the fallback. */
    public static ItemStack getModern(String name, int count, ItemStack fallback) {
        ItemStack own = ModernBlocks.getStack(name, count);
        if (own != null) {
            return own;
        }
        ModernBlocks.Variant modern = ModernBlocks.find(name);
        return modern != null && Item.getItemFromBlock(modern.block) != null ? modern.toStack(count)
            : getItemStack("etfuturum", name, count, 0, fallback);
    }

    public static ItemStack getNeorismItem(String name, int count, int meta) {
        return getItemStack("neorism", name, count, meta, null);
    }

    public static ItemStack getOceansItem(String name, int count, int meta) {
        return getItemStack("oceansandcaves", name, count, meta, null);
    }

    public static ItemStack getSweetBerries(int count) {
        return getModern("sweet_berries", count, new ItemStack(Items.apple, count));
    }

    public static ItemStack getSuspiciousStew(int count) {
        return getItemStack("etfuturum", "suspicious_stew", count, 0, new ItemStack(Items.mushroom_stew, count));
    }

    public static ItemStack getRawRabbit(int count) {
        return getItemStack("etfuturum", "rabbit_raw", count, 0, new ItemStack(Items.chicken, count));
    }

    public static ItemStack getRabbitFoot(int count) {
        return getItemStack("etfuturum", "rabbit_foot", count, 0, new ItemStack(Items.spider_eye, count));
    }

    public static ItemStack getRabbitHide(int count) {
        return getItemStack("etfuturum", "rabbit_hide", count, 0, new ItemStack(Items.leather, count));
    }

    public static ItemStack getRabbitStew(int count) {
        return getItemStack("etfuturum", "rabbit_stew", count, 0, new ItemStack(Items.mushroom_stew, count));
    }

    public static ItemStack getRawMutton(int count) {
        return getItemStack("etfuturum", "mutton_raw", count, 0, new ItemStack(Items.beef, count));
    }

    public static ItemStack getCookedMutton(int count) {
        return getItemStack("etfuturum", "mutton_cooked", count, 0, new ItemStack(Items.cooked_beef, count));
    }

    public static ItemStack getLantern(int count) {
        return getModern("lantern", count, new ItemStack(Blocks.torch, count * 4));
    }

    public static ItemStack getCampfire(int count) {
        return getModern("campfire", count, new ItemStack(Blocks.torch, count * 4));
    }

    public static ItemStack getCrossbow(int count) {
        return ModItems.createCrossbow(count);
    }

    public static ItemStack getBell(int count) {
        return ModBlocks.bell != null ? new ItemStack(ModBlocks.bell, count)
            : getItemStack("etfuturum", "bell", count, 0, new ItemStack(Blocks.gold_block, count));
    }

    public static ItemStack getBanner(int count, int colorMeta) {
        return new ItemStack(ModBanners.getItem(), count, colorMeta);
    }

    public static ItemStack getShield(int count) {
        return getItemStack("combatbackport", "shield", count, 0, new ItemStack(Items.iron_chestplate, count));
    }

    public static ItemStack getGranite(int count) {
        return getModern("granite", count, new ItemStack(Blocks.stone, count));
    }

    public static ItemStack getDiorite(int count) {
        return getModern("diorite", count, new ItemStack(Blocks.stone, count));
    }

    public static ItemStack getAndesite(int count) {
        return getModern("andesite", count, new ItemStack(Blocks.stone, count));
    }

    public static ItemStack getPolishedGranite(int count) {
        return getModern("polished_granite", count, new ItemStack(Blocks.stone, count));
    }

    public static ItemStack getPolishedDiorite(int count) {
        return getModern("polished_diorite", count, new ItemStack(Blocks.stone, count));
    }

    public static ItemStack getPolishedAndesite(int count) {
        return getModern("polished_andesite", count, new ItemStack(Blocks.stone, count));
    }

    public static ItemStack getBeetroot(int count) {
        return getModern("beetroot", count, new ItemStack(Items.carrot, count));
    }

    public static ItemStack getLeatherHorseArmor(int count) {
        return getItemStack("etfuturum", "leather_horse_armor", count, 0, new ItemStack(Items.lead, 2));
    }

    public static ItemStack getTippedArrow(int count) {
        ItemStack tipped = getItemStack("etfuturum", "tipped_arrow", count, 0, null);
        if (tipped == null) {
            return new ItemStack(Items.arrow, count);
        }
        Potion potion = TIPPED_ARROW_POTIONS[RANDOM.nextInt(TIPPED_ARROW_POTIONS.length)];
        int duration = 100 + RANDOM.nextInt(300);
        NBTTagCompound tag = tipped.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            tipped.setTagCompound(tag);
        }
        PotionEffect effect = new PotionEffect(potion.id, duration, 0);
        tag.setTag("Potion", effect.writeCustomPotionEffectToNBT(new NBTTagCompound()));
        return tipped;
    }

    /** Returns null when no installed mod provides scutes: leather would undercut the regular leather trade. */
    public static ItemStack getScute(int count) {
        return getItemStack("etfuturum", "scute", count, 0, null);
    }
}
