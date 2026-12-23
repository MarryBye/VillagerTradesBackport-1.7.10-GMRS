package com.marrybye.villagertradesbackport.common.trade;

import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/**
 * Decides whether an offered stack can pay for a trade. Vanilla 1.7.10 only compares the item, which lets any dye, wool
 * colour or fish pay for every other one. Follows the 26.4 ItemCost rule: the variant (metadata) has to match, wear of
 * damageable items is ignored, and NBT is only compared when the trade itself asks for it.
 */
public final class TradeItemMatcher {

    private TradeItemMatcher() {}

    public static boolean matches(ItemStack required, ItemStack offered) {
        if (required == null || offered == null || required.getItem() != offered.getItem()) {
            return false;
        }
        int meta = required.getItemDamage();
        if (meta != OreDictionary.WILDCARD_VALUE && !required.getItem()
            .isDamageable() && meta != offered.getItemDamage()) {
            return false;
        }
        return !required.hasTagCompound() || required.getTagCompound()
            .equals(offered.getTagCompound());
    }

    /** Same as {@link #matches} but also requires enough items to pay the price. */
    public static boolean covers(ItemStack required, ItemStack offered) {
        return matches(required, offered) && offered.stackSize >= required.stackSize;
    }
}
