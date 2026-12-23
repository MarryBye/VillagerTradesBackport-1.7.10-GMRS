package com.marrybye.villagertradesbackport.common.item;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.item.ItemStack;

import com.marrybye.villagertradesbackport.Config;
import com.marrybye.villagertradesbackport.VillagerTradesBackport;

/** Quick Charge and Multishot of the crossbow. Values are those of the 26.4 enchantment definitions. */
public final class ModEnchantments {

    public static Enchantment quickCharge;
    public static Enchantment multishot;

    private ModEnchantments() {}

    public static void init() {
        int quickChargeId = findFreeId(Config.quickChargeEnchantmentId);
        if (quickChargeId > 0) {
            quickCharge = new CrossbowEnchantment(quickChargeId, "quick_charge", 5, 3, 12, 20);
            Config.quickChargeEnchantmentId = quickChargeId;
        }
        int multishotId = findFreeId(Config.multishotEnchantmentId);
        if (multishotId > 0) {
            multishot = new CrossbowEnchantment(multishotId, "multishot", 2, 1, 20, 0);
            Config.multishotEnchantmentId = multishotId;
        }
        if (quickCharge == null || multishot == null) {
            VillagerTradesBackport.LOG.error("No free enchantment id left for the crossbow enchantments");
        }
        Config.saveAllocatedIds();
    }

    /** The configured id when it is free, otherwise the highest free one. */
    private static int findFreeId(int preferred) {
        Enchantment[] enchantments = Enchantment.enchantmentsList;
        if (preferred > 0 && preferred < enchantments.length && enchantments[preferred] == null) {
            return preferred;
        }
        for (int id = enchantments.length - 1; id > 0; --id) {
            if (enchantments[id] == null) {
                return id;
            }
        }
        return -1;
    }

    /** Adds the enchantment unless it could not be registered. */
    public static void add(ItemStack stack, Enchantment enchantment, int level) {
        if (enchantment != null) {
            stack.addEnchantment(enchantment, level);
        }
    }

    private static final class CrossbowEnchantment extends Enchantment {

        private final int maxLevel;
        private final int minCost;
        private final int costPerLevel;

        CrossbowEnchantment(int id, String name, int weight, int maxLevel, int minCost, int costPerLevel) {
            super(id, weight, EnumEnchantmentType.bow);
            this.setName("villagertradesbackport." + name);
            this.maxLevel = maxLevel;
            this.minCost = minCost;
            this.costPerLevel = costPerLevel;
        }

        @Override
        public int getMaxLevel() {
            return this.maxLevel;
        }

        @Override
        public int getMinEnchantability(int level) {
            return this.minCost + (level - 1) * this.costPerLevel;
        }

        @Override
        public int getMaxEnchantability(int level) {
            return 50;
        }

        @Override
        public boolean canApply(ItemStack stack) {
            return ModItems.isCrossbow(stack);
        }

        @Override
        public boolean canApplyAtEnchantingTable(ItemStack stack) {
            return ModItems.isCrossbow(stack);
        }
    }
}
