package com.marrybye.villagertradesbackport.common.block;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.ShapedOreRecipe;

import com.marrybye.villagertradesbackport.Config;
import com.marrybye.villagertradesbackport.VillagerTradesBackport;
import com.marrybye.villagertradesbackport.common.inventory.ModGuiHandler;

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
    public static BlockBell bell;

    private static final boolean ET_FUTURUM_LOADED = Loader.isModLoaded("etfuturum");

    public static void init() {
        if (shouldRegister(Config.enableLectern, "lectern")) {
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

        if (shouldRegister(Config.enableGrindstone, "grindstone")) {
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

        if (shouldRegister(Config.enableComposter, "composter")) {
            composter = new BlockComposter();
            GameRegistry.registerBlock(composter, "composter");
            GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(composter), "# #", "# #", "###", '#', "slabWood"));
        }

        if (shouldRegister(Config.enableBlastFurnace, "blast_furnace")) {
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

        if (shouldRegister(Config.enableSmoker, "smoker")) {
            smoker = new BlockSmoker();
            GameRegistry.registerBlock(smoker, "smoker");
            GameRegistry.addRecipe(
                new ShapedOreRecipe(new ItemStack(smoker), " # ", "#X#", " # ", '#', "logWood", 'X', Blocks.furnace));
        }

        if (blastFurnace != null || smoker != null) {
            GameRegistry.registerTileEntity(TileEntityMachineFurnace.class, "vtb_machine_furnace");
        }

        if (shouldRegister(Config.enableBarrel, "barrel")) {
            barrel = new BlockBarrel();
            GameRegistry.registerBlock(barrel, "barrel");
            GameRegistry.registerTileEntity(TileEntityBarrel.class, "vtb_barrel");
            GameRegistry.addRecipe(
                new ShapedOreRecipe(new ItemStack(barrel), "PSP", "P P", "PSP", 'P', "plankWood", 'S', "slabWood"));
        }

        if (shouldRegister(Config.enableStonecutter, "stonecutter")) {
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

        if (shouldRegister(Config.enableCartographyTable, "cartography_table")) {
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

        if (shouldRegister(Config.enableLoom, "loom")) {
            loom = new BlockLoom();
            GameRegistry.registerBlock(loom, "loom");
            GameRegistry
                .addRecipe(new ShapedOreRecipe(new ItemStack(loom), "@@", "##", '@', Items.string, '#', "plankWood"));
        }

        if (shouldRegister(Config.enableSmithingTable, "smithing_table")) {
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

        if (shouldRegister(Config.enableFletchingTable, "fletching_table")) {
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

        // Like in 26.4 there is no recipe, bells come from villagers.
        if (shouldRegister(Config.enableBell, "bell")) {
            bell = new BlockBell();
            GameRegistry.registerBlock(bell, "bell");
            GameRegistry.registerTileEntity(TileEntityBell.class, "vtb_bell");
        }

        VillagerTradesBackport.debug(
            "Registered own workstation blocks (disableOwnBlocksWithEtFuturum={})",
            Config.disableOwnBlocksWithEtFuturum);
    }

    /**
     * Only blocks that Et Futurum Requiem really provides are replaced: it has no lectern or grindstone, and its other
     * workstations can be turned off in its own config. That mod registers its blocks before this one.
     */
    private static boolean shouldRegister(boolean enabled, String name) {
        return enabled && !(Config.disableOwnBlocksWithEtFuturum && ET_FUTURUM_LOADED
            && GameRegistry.findBlock("etfuturum", name) != null);
    }

    /**
     * Et Futurum Requiem has a stonecutter, a cartography table and a loom without any use. When they replace the own
     * blocks, they open the screens of this mod.
     *
     * @return the GUI id of such a block, or 0
     */
    public static int getReplacedStationGui(Block block) {
        if (block == null || !ET_FUTURUM_LOADED) {
            return 0;
        }
        if (stonecutter == null && Config.enableStonecutter
            && block == GameRegistry.findBlock("etfuturum", "stonecutter")) {
            return ModGuiHandler.GUI_STONECUTTER;
        }
        if (cartographyTable == null && Config.enableCartographyTable
            && block == GameRegistry.findBlock("etfuturum", "cartography_table")) {
            return ModGuiHandler.GUI_CARTOGRAPHY_TABLE;
        }
        if (loom == null && Config.enableLoom && block == GameRegistry.findBlock("etfuturum", "loom")) {
            return ModGuiHandler.GUI_LOOM;
        }
        return 0;
    }

    /** Whether the block shows the given screen: the own block, or the one that replaces it. */
    public static boolean isStation(Block block, Block own, int gui) {
        return own != null ? block == own : getReplacedStationGui(block) == gui;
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
