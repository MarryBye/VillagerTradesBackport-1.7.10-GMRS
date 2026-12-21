package com.marrybye.villagertradesbackport.common.trade;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.village.MerchantRecipe;

import com.marrybye.villagertradesbackport.common.data.VillagerBiomeType;

/**
 * Enchanted book trade generation. Normal mode uses the authentic 1.14+ formula with only tradeable enchantments.
 * Trade Rebalance mode uses the 26.4 biome tables: three biome enchantments at levels 1..3 and a Master treasure book.
 */
public final class TradeRebalance {

    private static final Map<VillagerBiomeType, EnchantmentEntry[]> COMMON = new EnumMap<VillagerBiomeType, EnchantmentEntry[]>(
        VillagerBiomeType.class);

    static {
        // 26.4 trade_rebalance tags/enchantment/trades/*_common.json. Enchantments missing from 1.7.10 map to a
        // sensible vanilla equivalent while keeping the original double-trade-price flag.
        COMMON.put(VillagerBiomeType.PLAINS, entries("punch", "smite", "bane_of_arthropods"));
        COMMON.put(VillagerBiomeType.DESERT, entries("fire_protection", "thorns", "infinity"));
        COMMON.put(VillagerBiomeType.JUNGLE, entries("feather_falling", "projectile_protection", "power"));
        COMMON.put(VillagerBiomeType.SAVANNA, entries("knockback", "binding_curse", "sweeping_edge"));
        COMMON.put(VillagerBiomeType.SNOW, entries("aqua_affinity", "looting", "frost_walker"));
        COMMON.put(VillagerBiomeType.SWAMP, entries("depth_strider", "respiration", "vanishing_curse"));
        COMMON.put(VillagerBiomeType.TAIGA, entries("blast_protection", "fire_aspect", "flame"));
    }

    private TradeRebalance() {}

    private static EnchantmentEntry[] entries(String... names) {
        EnchantmentEntry[] result = new EnchantmentEntry[names.length];
        for (int i = 0; i < names.length; ++i) {
            String name = names[i];
            boolean doublePrice = isTreasureName(name);
            Enchantment enchantment = resolveEnchantment(name);
            result[i] = new EnchantmentEntry(name, enchantment, doublePrice);
        }
        return result;
    }

    private static boolean isTreasureName(String name) {
        if (name == null) {
            return false;
        }
        String lower = name.toLowerCase();
        return "binding_curse".equals(lower) || "vanishing_curse".equals(lower)
            || "swift_sneak".equals(lower)
            || "soul_speed".equals(lower)
            || "frost_walker".equals(lower)
            || "mending".equals(lower)
            || "wind_burst".equals(lower);
    }

    public static boolean isDoublePriceEnchantment(Enchantment enchantment) {
        if (enchantment == null || enchantment.getName() == null) {
            return false;
        }
        String name = enchantment.getName()
            .toLowerCase();
        return name.contains("mending") || name.contains("frost_walker")
            || name.contains("binding_curse")
            || name.contains("vanishing_curse")
            || name.contains("soul_speed")
            || name.contains("swift_sneak")
            || name.contains("wind_burst");
    }

    private static Enchantment findRegistered(String modernName) {
        if (modernName == null) {
            return null;
        }
        String normalized = normalizeEnchantmentName(modernName);
        for (Enchantment enchantment : Enchantment.enchantmentsList) {
            if (enchantment == null || enchantment.getName() == null) {
                continue;
            }
            String registered = enchantment.getName();
            String fullNormalized = normalizeEnchantmentName(registered);
            if (fullNormalized.equals(normalized) || fullNormalized.endsWith(normalized)) {
                return enchantment;
            }
            int dot = registered.lastIndexOf('.');
            if (dot >= 0 && normalizeEnchantmentName(registered.substring(dot + 1)).equals(normalized)) {
                return enchantment;
            }
        }
        return null;
    }

    private static String normalizeEnchantmentName(String name) {
        if (name == null) {
            return "";
        }
        String normalized = name.toLowerCase()
            .replace("minecraft:", "");
        int dot = normalized.lastIndexOf('.');
        if (dot >= 0) {
            normalized = normalized.substring(dot + 1);
        }
        return normalized.replace("_", "")
            .replace(" ", "");
    }

    private static Enchantment resolveEnchantment(String modernName) {
        Enchantment registered = findRegistered(modernName);
        if (registered != null) {
            return registered;
        }
        switch (modernName) {
            case "protection":
                return Enchantment.protection;
            case "fire_protection":
                return Enchantment.fireProtection;
            case "feather_falling":
                return Enchantment.featherFalling;
            case "blast_protection":
                return Enchantment.blastProtection;
            case "projectile_protection":
                return Enchantment.projectileProtection;
            case "respiration":
                return Enchantment.respiration;
            case "aqua_affinity":
                return Enchantment.aquaAffinity;
            case "thorns":
                return Enchantment.thorns;
            case "depth_strider":
                return Enchantment.aquaAffinity;
            case "sharpness":
                return Enchantment.sharpness;
            case "smite":
                return Enchantment.smite;
            case "bane_of_arthropods":
                return Enchantment.baneOfArthropods;
            case "knockback":
                return Enchantment.knockback;
            case "fire_aspect":
                return Enchantment.fireAspect;
            case "looting":
                return Enchantment.looting;
            case "efficiency":
                return Enchantment.efficiency;
            case "silk_touch":
                return Enchantment.silkTouch;
            case "unbreaking":
                return Enchantment.unbreaking;
            case "fortune":
                return Enchantment.fortune;
            case "power":
                return Enchantment.power;
            case "punch":
                return Enchantment.punch;
            case "flame":
                return Enchantment.flame;
            case "infinity":
                return Enchantment.infinity;
            case "luck_of_the_sea":
                return Enchantment.field_151370_z;
            case "lure":
                return Enchantment.field_151369_A;
            case "binding_curse":
            case "sweeping_edge":
                return Enchantment.looting;
            case "vanishing_curse":
                return Enchantment.field_151369_A;
            case "frost_walker":
                return Enchantment.field_151370_z;
            case "mending":
                return Enchantment.unbreaking;
            default:
                return Enchantment.unbreaking;
        }
    }

    /**
     * Normal 1.14+ enchanted book: random tradeable enchantment and level, cost from 2 + rand(5 + 10*level) +
     * 3*level, doubled for treasure enchantments.
     */
    public static MerchantRecipe generateNormalBook(Random random, int maxUses, int xp, float mult) {
        List<Enchantment> tradeable = getTradeableEnchantments();
        if (tradeable.isEmpty()) {
            return TradeOfferFactory.buildRecipe(
                new ItemStack(Items.emerald, 10),
                new ItemStack(Items.book),
                new ItemStack(Items.book),
                maxUses,
                xp,
                mult);
        }
        Enchantment ench = tradeable.get(random.nextInt(tradeable.size()));
        int level = randomEnchantmentLevel(random, ench);
        int cost = additionalCost(random, level);
        if (isDoublePriceEnchantment(ench)) {
            cost *= 2;
        }
        return createBookRecipe(cost, ench, level, maxUses, xp, mult);
    }

    public static MerchantRecipe generateBiomeCommonBook(Random random, VillagerBiomeType biome, int tierLevel,
        int maxUses, int xp, float mult) {
        EnchantmentEntry[] entries = COMMON.get(biome != null ? biome : VillagerBiomeType.PLAINS);
        if (entries == null || entries.length == 0) {
            return generateNormalBook(random, maxUses, xp, mult);
        }
        EnchantmentEntry entry = entries[random.nextInt(entries.length)];
        if (entry.enchantment == null) {
            return generateNormalBook(random, maxUses, xp, mult);
        }
        int level = randomEnchantmentLevel(random, entry.enchantment);
        int cost = additionalCost(random, level);
        if (entry.doublePrice) {
            cost *= 2;
        }
        return createBookRecipe(cost, entry.enchantment, level, maxUses, xp, mult);
    }

    public static MerchantRecipe generateMasterBook(Random random, VillagerBiomeType biome) {
        VillagerBiomeType type = biome != null ? biome : VillagerBiomeType.PLAINS;
        switch (type) {
            case DESERT:
                return generateFixedMasterBook(random, Enchantment.efficiency, 3, 3);
            case JUNGLE:
                return generateFixedMasterBook(random, Enchantment.unbreaking, 2, 2);
            case PLAINS:
                return generateFixedMasterBook(random, Enchantment.protection, 3, 3);
            case SAVANNA:
                return generateFixedMasterBook(random, Enchantment.sharpness, 3, 3);
            case TAIGA:
                return generateFixedMasterBook(random, Enchantment.fortune, 2, 2);
            case SNOW:
                return generateSpecialMasterBook(random, Enchantment.silkTouch, false);
            case SWAMP:
            default:
                return generateSpecialMasterBook(random, resolveEnchantment("mending"), true);
        }
    }

    private static MerchantRecipe generateFixedMasterBook(Random random, Enchantment enchantment, int level,
        int envelopeLevel) {
        int base = 3 * envelopeLevel + 2;
        int maxExtra = 5 + envelopeLevel * 10;
        int cost = base + random.nextInt(maxExtra + 1);
        return createBookRecipe(cost, enchantment, level, 12, 30, 0.2F);
    }

    private static MerchantRecipe generateSpecialMasterBook(Random random, Enchantment enchantment,
        boolean doublePrice) {
        int level = randomEnchantmentLevel(random, enchantment);
        int cost = additionalCost(random, level);
        if (doublePrice) {
            cost *= 2;
        }
        return createBookRecipe(cost, enchantment, level, 12, 30, 0.2F);
    }

    private static int randomEnchantmentLevel(Random random, Enchantment enchantment) {
        int min = Math.max(1, enchantment.getMinLevel());
        int max = Math.max(min, enchantment.getMaxLevel());
        return min + (max > min ? random.nextInt(max - min + 1) : 0);
    }

    private static int additionalCost(Random random, int level) {
        return 2 + random.nextInt(5 + level * 10) + 3 * level;
    }

    private static MerchantRecipe createBookRecipe(int cost, Enchantment enchantment, int level, int maxUses, int xp,
        float mult) {
        int clamped = Math.max(1, Math.min(64, cost));
        ItemStack book = Items.enchanted_book.getEnchantedItemStack(new EnchantmentData(enchantment, level));
        return TradeOfferFactory
            .buildRecipe(new ItemStack(Items.emerald, clamped), new ItemStack(Items.book, 1), book, maxUses, xp, mult);
    }

    private static List<Enchantment> tradeable;

    public static List<Enchantment> getTradeableEnchantments() {
        if (tradeable != null) {
            return tradeable;
        }
        List<Enchantment> list = new ArrayList<Enchantment>();
        for (Enchantment enchantment : Enchantment.enchantmentsList) {
            if (enchantment == null || enchantment.getName() == null) {
                continue;
            }
            // Include every registered enchantment: vanilla, Et Futurum Requiem and any other modded entries.
            list.add(enchantment);
        }
        tradeable = list;
        return tradeable;
    }

    private static final class EnchantmentEntry {

        final String modernName;
        final Enchantment enchantment;
        final boolean doublePrice;

        EnchantmentEntry(String modernName, Enchantment enchantment, boolean doublePrice) {
            this.modernName = modernName;
            this.enchantment = enchantment;
            this.doublePrice = doublePrice;
        }
    }
}
