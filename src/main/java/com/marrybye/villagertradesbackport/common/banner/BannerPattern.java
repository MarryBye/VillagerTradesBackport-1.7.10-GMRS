package com.marrybye.villagertradesbackport.common.banner;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

/**
 * Banner patterns in loom order. The ids are the short names of Minecraft 1.8, which Et Futurum Requiem and Combat
 * Backport store as well. Flow, Guster and Snout are left out because nothing in 1.7.10 could provide their items.
 */
public enum BannerPattern {

    SQUARE_BOTTOM_LEFT("bl"),
    SQUARE_BOTTOM_RIGHT("br"),
    SQUARE_TOP_LEFT("tl"),
    SQUARE_TOP_RIGHT("tr"),
    STRIPE_BOTTOM("bs"),
    STRIPE_TOP("ts"),
    STRIPE_LEFT("ls"),
    STRIPE_RIGHT("rs"),
    STRIPE_CENTER("cs"),
    STRIPE_MIDDLE("ms"),
    STRIPE_DOWNRIGHT("drs"),
    STRIPE_DOWNLEFT("dls"),
    SMALL_STRIPES("ss"),
    CROSS("cr"),
    STRAIGHT_CROSS("sc"),
    TRIANGLE_BOTTOM("bt"),
    TRIANGLE_TOP("tt"),
    TRIANGLES_BOTTOM("bts"),
    TRIANGLES_TOP("tts"),
    DIAGONAL_LEFT("ld"),
    DIAGONAL_UP_RIGHT("rd"),
    DIAGONAL_UP_LEFT("lud"),
    DIAGONAL_RIGHT("rud"),
    CIRCLE("mc"),
    RHOMBUS("mr"),
    HALF_VERTICAL("vh"),
    HALF_HORIZONTAL("hh"),
    HALF_VERTICAL_RIGHT("vhr"),
    HALF_HORIZONTAL_BOTTOM("hhb"),
    BORDER("bo"),
    GRADIENT("gra"),
    GRADIENT_UP("gru"),
    FLOWER("flo", "flower"),
    CREEPER("cre", "creeper"),
    SKULL("sku", "skull"),
    MOJANG("moj", "mojang"),
    GLOBE("glb", "globe"),
    BRICKS("bri", "field_masoned"),
    CURLY_BORDER("cbo", "bordure_indented");

    public final String id;
    /** Name part of the pattern item, or null when the loom offers the pattern without one. */
    private final String item;

    BannerPattern(String id) {
        this(id, null);
    }

    BannerPattern(String id, String item) {
        this.id = id;
        this.item = item;
    }

    public static BannerPattern byId(String id) {
        for (BannerPattern pattern : values()) {
            if (pattern.id.equals(id)) {
                return pattern;
            }
        }
        return null;
    }

    public String getAssetName() {
        return this.name()
            .toLowerCase(java.util.Locale.ROOT);
    }

    public boolean needsItem() {
        return this.item != null;
    }

    public String getItemName() {
        return this.item + "_banner_pattern";
    }

    /** Second ingredient besides paper; null for the globe, which only cartographers sell. */
    public ItemStack getIngredient() {
        switch (this) {
            case FLOWER:
                return new ItemStack(Blocks.red_flower, 1, 8);
            case CREEPER:
                return new ItemStack(Items.skull, 1, 4);
            case SKULL:
                return new ItemStack(Items.skull, 1, 1);
            case MOJANG:
                return new ItemStack(Items.golden_apple, 1, 1);
            case BRICKS:
                return new ItemStack(Blocks.brick_block);
            case CURLY_BORDER:
                return new ItemStack(Blocks.vine);
            default:
                return null;
        }
    }
}
