package com.marrybye.villagertradesbackport.common.banner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

/**
 * Reads and writes banner stacks. The layout is the one of Et Futurum Requiem, which Combat Backport shields read too:
 * the base colour is the item damage (0 white to 15 black), layers are in {@code BlockEntityTag.Patterns}.
 */
public final class BannerData {

    public static final int MAX_LAYERS = 6;
    private static final int WHITE = 0;
    private static final int GRAY = 7;
    private static final int LIGHT_GRAY = 8;
    private static final int CYAN = 9;
    private static final int BLACK = 15;

    /** Names of the colours in wool order. */
    private static final String[] COLOR_NAMES = { "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink",
        "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black" };
    /** Texture tints of 26.4 DyeColor in wool order. */
    private static final int[] COLORS = { 0xF9FFFE, 0xF9801D, 0xC74EBD, 0x3AB3DA, 0xFED83D, 0x80C71F, 0xF38BAA,
        0x474F52, 0x9D9D97, 0x169C9C, 0x8932B8, 0x3C44AA, 0x835432, 0x5E7C16, 0xB02E26, 0x1D1D21 };

    /** One coloured pattern on a banner. */
    public static final class Layer {

        public final BannerPattern pattern;
        public final int color;

        public Layer(BannerPattern pattern, int color) {
            this.pattern = pattern;
            this.color = color & 15;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Layer && ((Layer) other).pattern == this.pattern
                && ((Layer) other).color == this.color;
        }

        @Override
        public int hashCode() {
            return this.pattern.hashCode() * 31 + this.color;
        }
    }

    private static final List<Layer> OMINOUS_LAYERS = createOminousLayers();

    private BannerData() {}

    private static List<Layer> createOminousLayers() {
        List<Layer> layers = new ArrayList<Layer>();
        layers.add(new Layer(BannerPattern.RHOMBUS, CYAN));
        layers.add(new Layer(BannerPattern.STRIPE_BOTTOM, LIGHT_GRAY));
        layers.add(new Layer(BannerPattern.STRIPE_CENTER, GRAY));
        layers.add(new Layer(BannerPattern.BORDER, LIGHT_GRAY));
        layers.add(new Layer(BannerPattern.STRIPE_MIDDLE, BLACK));
        layers.add(new Layer(BannerPattern.HALF_HORIZONTAL, LIGHT_GRAY));
        layers.add(new Layer(BannerPattern.CIRCLE, LIGHT_GRAY));
        layers.add(new Layer(BannerPattern.BORDER, BLACK));
        return Collections.unmodifiableList(layers);
    }

    public static String getColorName(int color) {
        return COLOR_NAMES[color & 15];
    }

    /** Colour in wool order by its 26.4 name, or -1. */
    public static int getColorByName(String name) {
        return Arrays.asList(COLOR_NAMES)
            .indexOf(name);
    }

    public static int getColor(int color) {
        return COLORS[color & 15];
    }

    public static boolean isBanner(ItemStack stack) {
        return stack != null && stack.getItem() == ModBanners.getItem();
    }

    public static int getBaseColor(ItemStack stack) {
        return stack.getItemDamage() & 15;
    }

    public static List<Layer> getLayers(ItemStack stack) {
        if (!stack.hasTagCompound()) {
            return Collections.emptyList();
        }
        return readLayers(
            stack.getTagCompound()
                .getCompoundTag("BlockEntityTag")
                .getTagList("Patterns", 10));
    }

    public static List<Layer> readLayers(NBTTagList list) {
        List<Layer> layers = new ArrayList<Layer>();
        for (int i = 0; i < list.tagCount(); ++i) {
            NBTTagCompound tag = list.getCompoundTagAt(i);
            BannerPattern pattern = BannerPattern.byId(tag.getString("Pattern"));
            if (pattern != null) {
                layers.add(new Layer(pattern, tag.getInteger("Color")));
            }
        }
        return layers;
    }

    /** Layers of a banner tile entity from a 26.4 structure file. */
    public static List<Layer> readModernLayers(NBTTagCompound tile) {
        List<Layer> layers = new ArrayList<Layer>();
        if (tile == null) {
            return layers;
        }
        NBTTagList list = tile.getTagList("patterns", 10);
        for (int i = 0; i < list.tagCount(); ++i) {
            NBTTagCompound tag = list.getCompoundTagAt(i);
            String name = tag.getString("pattern");
            String color = tag.getString("color");
            for (BannerPattern pattern : BannerPattern.values()) {
                if (name.equals("minecraft:" + pattern.getAssetName())) {
                    layers.add(new Layer(pattern, getColorByName(color)));
                }
            }
        }
        return layers;
    }

    public static NBTTagList writeLayers(List<Layer> layers) {
        NBTTagList list = new NBTTagList();
        for (Layer layer : layers) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setString("Pattern", layer.pattern.id);
            tag.setInteger("Color", layer.color);
            list.appendTag(tag);
        }
        return list;
    }

    public static ItemStack create(int count, int baseColor, List<Layer> layers) {
        ItemStack stack = new ItemStack(ModBanners.getItem(), count, baseColor);
        setLayers(stack, layers);
        return stack;
    }

    /** Replaces the layers and keeps other data such as a custom name. */
    public static void setLayers(ItemStack stack, List<Layer> layers) {
        if (layers.isEmpty()) {
            if (stack.hasTagCompound()) {
                stack.getTagCompound()
                    .removeTag("BlockEntityTag");
                if (stack.getTagCompound()
                    .hasNoTags()) {
                    stack.setTagCompound(null);
                }
            }
            return;
        }
        if (!stack.hasTagCompound()) {
            stack.setTagCompound(new NBTTagCompound());
        }
        NBTTagCompound blockTag = new NBTTagCompound();
        blockTag.setInteger("Base", getBaseColor(stack));
        blockTag.setTag("Patterns", writeLayers(layers));
        stack.getTagCompound()
            .setTag("BlockEntityTag", blockTag);
    }

    public static ItemStack createOminousBanner() {
        return create(1, WHITE, OMINOUS_LAYERS);
    }

    public static boolean isOminousBanner(ItemStack stack) {
        return isBanner(stack) && getBaseColor(stack) == WHITE && getLayers(stack).equals(OMINOUS_LAYERS);
    }

    /** Layers of the ominous banner, for banners that are placed by structures. */
    public static List<Layer> getOminousLayers() {
        return OMINOUS_LAYERS;
    }

}
