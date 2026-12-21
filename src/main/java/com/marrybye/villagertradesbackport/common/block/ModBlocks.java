package com.marrybye.villagertradesbackport.common.block;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.ShapedOreRecipe;

import com.marrybye.villagertradesbackport.Config;
import com.marrybye.villagertradesbackport.VillagerTradesBackport;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;

public class ModBlocks {

    public static BlockLectern lectern;
    public static BlockGrindstone grindstone;
    public static BlockComposter composter;
    public static BlockBlastFurnace blastFurnace;
    public static BlockSmoker smoker;
    public static BlockBarrel barrel;
    public static BlockStonecutter stonecutter;
    public static BlockCartographyTable cartographyTable;
    public static BlockLoom loom;
    public static BlockSmithingTable smithingTable;
    public static BlockFletchingTable fletchingTable;

    private static final boolean ET_FUTURUM_LOADED = Loader.isModLoaded("etfuturum");

    public static void init() {
        boolean autoDisable = Config.disableOwnBlocksWithEtFuturum && ET_FUTURUM_LOADED;

        if (Config.enableLectern && !autoDisable) {
            lectern = new BlockLectern();
            GameRegistry.registerBlock(lectern, "lectern");
            GameRegistry.registerTileEntity(TileEntityLectern.class, "vtb_lectern");
            GameRegistry.addRecipe(
                new ShapedOreRecipe(
                    new ItemStack(lectern),
                    "SSS",
                    " B ",
                    " S ",
                    'S',
                    "slabWood",
                    'B',
                    Blocks.bookshelf));
        }

        if (Config.enableGrindstone && !autoDisable) {
            grindstone = new BlockGrindstone();
            GameRegistry.registerBlock(grindstone, "grindstone");
            GameRegistry.registerTileEntity(TileEntityGrindstone.class, "vtb_grindstone");
            GameRegistry.addRecipe(
                new ShapedOreRecipe(
                    new ItemStack(grindstone),
                    "I-I",
                    "# #",
                    'I',
                    Items.stick,
                    '-',
                    new ItemStack(Blocks.stone_slab, 1, 0),
                    '#',
                    "plankWood"));
        }

        if (Config.enableComposter && !autoDisable) {
            composter = new BlockComposter();
            GameRegistry.registerBlock(composter, "composter");
            GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(composter), "# #", "# #", "###", '#', "slabWood"));
        }

        if (Config.enableBlastFurnace && !autoDisable) {
            blastFurnace = new BlockBlastFurnace();
            GameRegistry.registerBlock(blastFurnace, "blast_furnace");
            GameRegistry.addRecipe(
                new ShapedOreRecipe(
                    new ItemStack(blastFurnace),
                    "III",
                    "IXI",
                    "###",
                    'I',
                    Items.iron_ingot,
                    'X',
                    Blocks.furnace,
                    '#',
                    Blocks.stone));
        }

        if (Config.enableSmoker && !autoDisable) {
            smoker = new BlockSmoker();
            GameRegistry.registerBlock(smoker, "smoker");
            GameRegistry.addRecipe(
                new ShapedOreRecipe(new ItemStack(smoker), " # ", "#X#", " # ", '#', "logWood", 'X', Blocks.furnace));
        }

        if (blastFurnace != null || smoker != null) {
            GameRegistry.registerTileEntity(TileEntityMachineFurnace.class, "vtb_machine_furnace");
        }

        if (Config.enableBarrel && !autoDisable) {
            barrel = new BlockBarrel();
            GameRegistry.registerBlock(barrel, "barrel");
            GameRegistry.registerTileEntity(TileEntityBarrel.class, "vtb_barrel");
            GameRegistry.addRecipe(
                new ShapedOreRecipe(new ItemStack(barrel), "PSP", "P P", "PSP", 'P', "plankWood", 'S', "slabWood"));
        }

        if (Config.enableStonecutter && !autoDisable) {
            stonecutter = new BlockStonecutter();
            GameRegistry.registerBlock(stonecutter, "stonecutter");
            GameRegistry.addRecipe(
                new ShapedOreRecipe(
                    new ItemStack(stonecutter),
                    " I ",
                    "###",
                    'I',
                    Items.iron_ingot,
                    '#',
                    Blocks.stone));
        }

        if (Config.enableCartographyTable && !autoDisable) {
            cartographyTable = new BlockCartographyTable();
            GameRegistry.registerBlock(cartographyTable, "cartography_table");
            GameRegistry.addRecipe(
                new ShapedOreRecipe(
                    new ItemStack(cartographyTable),
                    "@@",
                    "##",
                    "##",
                    '@',
                    Items.paper,
                    '#',
                    "plankWood"));
        }

        if (Config.enableLoom && !autoDisable) {
            loom = new BlockLoom();
            GameRegistry.registerBlock(loom, "loom");
            GameRegistry
                .addRecipe(new ShapedOreRecipe(new ItemStack(loom), "@@", "##", '@', Items.string, '#', "plankWood"));
        }

        if (Config.enableSmithingTable && !autoDisable) {
            smithingTable = new BlockSmithingTable();
            GameRegistry.registerBlock(smithingTable, "smithing_table");
            GameRegistry.addRecipe(
                new ShapedOreRecipe(
                    new ItemStack(smithingTable),
                    "@@",
                    "##",
                    "##",
                    '@',
                    Items.iron_ingot,
                    '#',
                    "plankWood"));
        }

        if (Config.enableFletchingTable && !autoDisable) {
            fletchingTable = new BlockFletchingTable();
            GameRegistry.registerBlock(fletchingTable, "fletching_table");
            GameRegistry.addRecipe(
                new ShapedOreRecipe(
                    new ItemStack(fletchingTable),
                    "@@",
                    "##",
                    "##",
                    '@',
                    Items.flint,
                    '#',
                    "plankWood"));
        }

        VillagerTradesBackport.debug("Registered own workstation blocks (autoDisableWithEFR={})", autoDisable);
    }

    public static boolean isOwnBlock(Block block) {
        if (block == null) {
            return false;
        }
        return block == lectern || block == grindstone
            || block == composter
            || block == blastFurnace
            || block == smoker
            || block == barrel
            || block == stonecutter
            || block == cartographyTable
            || block == loom
            || block == smithingTable
            || block == fletchingTable;
    }

    public static boolean isOwnBlockEnabled(Block block) {
        if (block == null) {
            return false;
        }
        if (block == lectern) return Config.enableLectern;
        if (block == grindstone) return Config.enableGrindstone;
        if (block == composter) return Config.enableComposter;
        if (block == blastFurnace) return Config.enableBlastFurnace;
        if (block == smoker) return Config.enableSmoker;
        if (block == barrel) return Config.enableBarrel;
        if (block == stonecutter) return Config.enableStonecutter;
        if (block == cartographyTable) return Config.enableCartographyTable;
        if (block == loom) return Config.enableLoom;
        if (block == smithingTable) return Config.enableSmithingTable;
        if (block == fletchingTable) return Config.enableFletchingTable;
        return false;
    }

    public static boolean isOwnBlockEnabledForName(String name) {
        if ("lectern".equals(name)) return Config.enableLectern;
        if ("grindstone".equals(name)) return Config.enableGrindstone;
        if ("composter".equals(name)) return Config.enableComposter;
        if ("blast_furnace".equals(name)) return Config.enableBlastFurnace;
        if ("smoker".equals(name)) return Config.enableSmoker;
        if ("barrel".equals(name)) return Config.enableBarrel;
        if ("stonecutter".equals(name)) return Config.enableStonecutter;
        if ("cartography_table".equals(name)) return Config.enableCartographyTable;
        if ("loom".equals(name)) return Config.enableLoom;
        if ("smithing_table".equals(name)) return Config.enableSmithingTable;
        if ("fletching_table".equals(name)) return Config.enableFletchingTable;
        return false;
    }

    public static String getEtFuturumAnalogName(Block block) {
        if (block == lectern) return "lectern";
        if (block == grindstone) return "grindstone";
        if (block == composter) return "composter";
        if (block == blastFurnace) return "blast_furnace";
        if (block == smoker) return "smoker";
        if (block == barrel) return "barrel";
        if (block == stonecutter) return "stonecutter";
        if (block == cartographyTable) return "cartography_table";
        if (block == loom) return "loom";
        if (block == smithingTable) return "smithing_table";
        if (block == fletchingTable) return "fletching_table";
        return null;
    }

    public static boolean hasEtFuturumAnalog(Block block) {
        String name = getEtFuturumAnalogName(block);
        return name != null && ET_FUTURUM_LOADED && GameRegistry.findBlock("etfuturum", name) != null;
    }
}
