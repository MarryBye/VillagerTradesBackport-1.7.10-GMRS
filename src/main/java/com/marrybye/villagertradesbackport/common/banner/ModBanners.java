package com.marrybye.villagertradesbackport.common.banner;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.oredict.RecipeSorter;
import net.minecraftforge.oredict.ShapedOreRecipe;

import cpw.mods.fml.common.registry.GameRegistry;

/** Banner block and item. When Et Futurum Requiem provides banners, those are used everywhere instead. */
public final class ModBanners {

    /** Own block, or null when Et Futurum Requiem banners are used. */
    public static BlockBanner ownBlock;
    private static Block block;
    private static Item item;

    private ModBanners() {}

    public static void init() {
        block = GameRegistry.findBlock("etfuturum", "banner");
        if (block == null) {
            ownBlock = new BlockBanner();
            block = ownBlock;
            GameRegistry.registerBlock(ownBlock, ItemBanner.class, "banner");
            GameRegistry.registerTileEntity(TileEntityBanner.class, "vtb_banner");
            for (int color = 0; color < 16; ++color) {
                GameRegistry.addRecipe(
                    new ShapedOreRecipe(
                        new ItemStack(ownBlock, 1, color),
                        "###",
                        "###",
                        " | ",
                        '#',
                        new ItemStack(Blocks.wool, 1, color),
                        '|',
                        "stickWood"));
            }
            RecipeSorter.register(
                "villagertradesbackport:banner_duplicate",
                RecipeBannerDuplicate.class,
                RecipeSorter.Category.SHAPELESS,
                "after:minecraft:shapeless");
            GameRegistry.addRecipe(new RecipeBannerDuplicate());
        }
        item = Item.getItemFromBlock(block);
    }

    public static Block getBlock() {
        return block;
    }

    public static Item getItem() {
        return item;
    }

    /** Et Futurum Requiem follows Minecraft 1.8 and does not know the globe. */
    public static boolean supports(BannerPattern pattern) {
        return ownBlock != null || pattern != BannerPattern.GLOBE;
    }

    /**
     * Places a banner. Both supported banner blocks use the same metadata (rotation 0-15 when standing, facing 2-5 on a
     * wall) and the same tile entity tags.
     */
    public static void place(World world, int x, int y, int z, boolean standing, int meta, int baseColor,
        List<BannerData.Layer> layers) {
        world.setBlock(x, y, z, block, meta, 2);
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile == null) {
            return;
        }
        NBTTagCompound tag = new NBTTagCompound();
        tile.writeToNBT(tag);
        tag.setInteger("Base", baseColor);
        tag.setBoolean("IsStanding", standing);
        tag.setTag("Patterns", BannerData.writeLayers(layers));
        tile.readFromNBT(tag);
        tile.markDirty();
        world.markBlockForUpdate(x, y, z);
    }
}
