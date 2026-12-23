package com.marrybye.villagertradesbackport.common.item;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.block.BlockDispenser;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import com.marrybye.villagertradesbackport.common.banner.BannerPattern;
import com.marrybye.villagertradesbackport.common.banner.ItemLoomPattern;

import cpw.mods.fml.common.registry.GameRegistry;

/** Items of the illager update. Crossbow and totem are left to Et Futurum Requiem when it has them. */
public final class ModItems {

    private static final String ET_FUTURUM = "etfuturum";

    private static Item crossbow;
    private static Item totem;
    public static ItemIllagerEgg spawnEgg;
    private static final Map<BannerPattern, ItemLoomPattern> LOOM_PATTERNS = new EnumMap<BannerPattern, ItemLoomPattern>(
        BannerPattern.class);

    private ModItems() {}

    public static void init() {
        crossbow = GameRegistry.findItem(ET_FUTURUM, "crossbow");
        if (crossbow == null) {
            crossbow = new ItemCrossbow();
            GameRegistry.registerItem(crossbow, "crossbow");
            GameRegistry.addRecipe(
                new ShapedOreRecipe(
                    new ItemStack(crossbow),
                    "#&#",
                    "~$~",
                    " # ",
                    '#',
                    "stickWood",
                    '&',
                    "ingotIron",
                    '~',
                    Items.string,
                    '$',
                    Blocks.tripwire_hook));
        }
        totem = GameRegistry.findItem(ET_FUTURUM, "totem_of_undying");
        if (totem == null) {
            totem = new ItemTotem();
            GameRegistry.registerItem(totem, "totem_of_undying");
        }
        spawnEgg = new ItemIllagerEgg();
        GameRegistry.registerItem(spawnEgg, "spawn_egg");
        BlockDispenser.dispenseBehaviorRegistry.putObject(spawnEgg, new ItemIllagerEgg.DispenserBehavior());

        for (BannerPattern pattern : BannerPattern.values()) {
            if (!pattern.needsItem()) {
                continue;
            }
            ItemLoomPattern item = new ItemLoomPattern(pattern);
            GameRegistry.registerItem(item, pattern.getItemName());
            LOOM_PATTERNS.put(pattern, item);
            ItemStack ingredient = pattern.getIngredient();
            if (ingredient != null) {
                GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(item), Items.paper, ingredient));
            }
        }
    }

    public static boolean isCrossbow(ItemStack stack) {
        return stack != null && stack.getItem() == crossbow;
    }

    public static boolean isTotem(ItemStack stack) {
        return stack != null && stack.getItem() == totem;
    }

    /** Et Futurum Requiem saves the holder of its own totem itself. */
    public static boolean isForeignTotem(ItemStack stack) {
        return isTotem(stack) && !(totem instanceof ItemTotem);
    }

    public static Item getCrossbow() {
        return crossbow;
    }

    public static ItemStack createCrossbow(int count) {
        return new ItemStack(crossbow, count);
    }

    public static ItemStack createTotem() {
        return new ItemStack(totem);
    }

    public static ItemStack createLoomPattern(BannerPattern pattern) {
        return new ItemStack(LOOM_PATTERNS.get(pattern));
    }
}
