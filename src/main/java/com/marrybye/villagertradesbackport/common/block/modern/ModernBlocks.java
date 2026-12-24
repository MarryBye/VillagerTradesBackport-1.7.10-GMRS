package com.marrybye.villagertradesbackport.common.block.modern;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemSeeds;
import net.minecraft.item.ItemSoup;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.villagertradesbackport.Config;
import com.marrybye.villagertradesbackport.VillagerTradesBackport;
import com.marrybye.villagertradesbackport.common.block.BlockComposter;
import com.marrybye.villagertradesbackport.common.item.ModCreativeTab;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;

/**
 * Blocks of 26.4 that its villages are made of and that 1.7.10 does not have. They are known by their names of 26.4,
 * and each of them can be replaced by the one of Et Futurum Requiem.
 */
public final class ModernBlocks {

    /** A block together with the metadata of its variant. */
    public static final class Variant {

        public final Block block;
        public final int meta;

        Variant(Block block, int meta) {
            this.block = block;
            this.meta = meta;
        }

        /** The same variant with more metadata bits, such as an axis. */
        public Variant withBits(int bits) {
            return new Variant(this.block, this.meta | bits);
        }

        public ItemStack toStack(int count) {
            return new ItemStack(this.block, count, this.meta);
        }
    }

    /** Woods in the order of the plank metadata. */
    public static final String[] WOODS = { "oak", "spruce", "birch", "jungle", "acacia", "dark_oak" };
    /** Dyes in the order of the wool metadata. */
    public static final String[] COLORS = { "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink",
        "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black" };
    static final String[] STONES = { "granite", "polished_granite", "diorite", "polished_diorite", "andesite",
        "polished_andesite" };
    static final String[] SLABS = { "granite", "polished_granite", "diorite", "polished_diorite", "andesite",
        "polished_andesite", "smooth_sandstone", "mossy_cobblestone" };
    static final String[] WALLS = { "sandstone", "granite", "diorite", "andesite" };
    /** Number of woods whose logs are in the first of the two log blocks. */
    static final int FIRST_LOGS = 4;
    private static final int RED = 14;
    /** Render type of the blocks with model files, the client sets it. */
    public static int modelRenderId;
    private static final boolean ET_FUTURUM_LOADED = Loader.isModLoaded("etfuturum");

    private static final Map<String, Variant> OWN = new LinkedHashMap<String, Variant>();
    /** Items of blocks that have no item of their own, and items without a block. */
    private static final Map<String, Item> ITEMS = new HashMap<String, Item>();
    /** Names and metadata in Et Futurum Requiem. */
    private static final Map<String, String> FOREIGN_NAMES = new HashMap<String, String>();
    private static final Map<String, Integer> FOREIGN_META = new HashMap<String, Integer>();

    static {
        for (int i = 0; i < WOODS.length; ++i) {
            String wood = WOODS[i];
            String suffix = i < FIRST_LOGS ? "" : "2";
            foreign("stripped_" + wood + "_log", "log" + suffix + "_stripped", i % FIRST_LOGS);
            foreign("stripped_" + wood + "_wood", "wood" + suffix + "_stripped", i % FIRST_LOGS);
            foreign(wood + "_wood", "bark" + suffix, i % FIRST_LOGS);
            if (i > 0) {
                for (String kind : new String[] { "fence", "fence_gate", "door", "trapdoor", "button", "pressure_plate",
                    "sign", "wall_sign" }) {
                    foreign(wood + "_" + kind, kind + "_" + wood, 0);
                }
            }
        }
        for (int i = 0; i < STONES.length; ++i) {
            foreign(STONES[i], "stone", i + 1);
            foreign(STONES[i] + "_slab", "stone_slab_2", i);
        }
        foreign("mossy_cobblestone_slab", "stone_slab", 1);
        foreign("sandstone_wall", "stone_wall", 2);
        foreign("granite_wall", "stone_wall_2", 0);
        foreign("diorite_wall", "stone_wall_2", 1);
        foreign("andesite_wall", "stone_wall_2", 2);
        foreign("dirt_path", "grass_path", 0);
    }

    private ModernBlocks() {}

    private static void foreign(String name, String blockName, int meta) {
        FOREIGN_NAMES.put(name, blockName);
        FOREIGN_META.put(name, meta);
    }

    /** The block with a name of 26.4, or null when neither this mod nor Et Futurum Requiem has it. */
    public static Variant find(String name) {
        Variant own = OWN.get(name);
        return own != null ? own : findForeign(name);
    }

    /** The block of {@link #find} without its metadata. */
    public static Block findBlock(String name) {
        Variant variant = find(name);
        return variant != null ? variant.block : null;
    }

    private static Variant findForeign(String name) {
        if (!ET_FUTURUM_LOADED) {
            return null;
        }
        String blockName = FOREIGN_NAMES.get(name);
        Block block = GameRegistry.findBlock("etfuturum", blockName != null ? blockName : name);
        return block == null ? null : new Variant(block, blockName != null ? FOREIGN_META.get(name) : 0);
    }

    /** The double slab of {@link #find}. */
    public static Variant findDoubleSlab(String name) {
        Variant slab = find(name);
        if (slab == null) {
            return null;
        }
        if (slab.block instanceof BlockModernSlab) {
            return new Variant(((BlockModernSlab) slab.block).getOther(), slab.meta);
        }
        String single = FOREIGN_NAMES.get(name);
        Block block = GameRegistry.findBlock("etfuturum", "double_" + (single != null ? single : name));
        return block != null ? new Variant(block, slab.meta) : null;
    }

    /** Whether the mod itself has the block or item. */
    public static boolean isOwn(String name) {
        return OWN.containsKey(name) || ITEMS.containsKey(name);
    }

    /** Item of an own block or an own item, or null. */
    public static ItemStack getStack(String name, int count) {
        Item item = ITEMS.get(name);
        if (item != null) {
            return new ItemStack(item, count);
        }
        Variant own = OWN.get(name);
        return own != null && Item.getItemFromBlock(own.block) != null ? own.toStack(count) : null;
    }

    /** Items of the own beds. */
    public static List<Item> getBeds() {
        List<Item> beds = new ArrayList<Item>();
        for (Item item : ITEMS.values()) {
            if (item instanceof ItemModernBed) {
                beds.add(item);
            }
        }
        return beds;
    }

    static Item getItem(String name) {
        return ITEMS.get(name);
    }

    private static boolean isNeeded(String name) {
        return !(Config.disableOwnBlocksWithEtFuturum && findForeign(name) != null);
    }

    private static boolean isAnyNeeded(String prefix, String[] names, int from, int to, String suffix) {
        for (int i = from; i < to; ++i) {
            if (isNeeded(prefix + names[i] + suffix)) {
                return true;
            }
        }
        return false;
    }

    public static void init() {
        if (!Config.enableModernBlocks) {
            return;
        }
        registerWoods();
        registerStones();
        for (int color = 0; color < COLORS.length; ++color) {
            String bed = COLORS[color] + "_bed";
            // The bed of 1.7.10 is the red one.
            if (color != RED && isNeeded(bed)) {
                BlockModernBed block = new BlockModernBed(bed);
                registerWithItem(bed, block, new ItemModernBed(block));
            }
            String glazed = COLORS[color] + "_glazed_terracotta";
            if (isNeeded(glazed)) {
                register(glazed, new BlockGlazedTerracotta(glazed));
            }
        }
        if (isNeeded("dirt_path")) {
            register("dirt_path", new BlockDirtPath());
        }
        if (isNeeded("blue_ice")) {
            register("blue_ice", new BlockBlueIce());
        }
        if (isNeeded("lantern")) {
            register("lantern", new BlockLantern());
        }
        if (isNeeded("campfire")) {
            register("campfire", new BlockCampfire());
            GameRegistry.registerTileEntity(TileEntityCampfire.class, "vtb_campfire");
        }
        if (isNeeded("sea_pickle")) {
            register("sea_pickle", new BlockSeaPickle(), ItemSeaPickle.class);
        }
        registerPlants();
        setFireInfo();
        ModernRecipes.init();
        MinecraftForge.EVENT_BUS.register(new ModernToolHandler());
        VillagerTradesBackport.debug("Registered {} blocks of newer versions", OWN.size());
    }

    private static void setFireInfo() {
        for (Map.Entry<String, Variant> entry : OWN.entrySet()) {
            String name = entry.getKey();
            Block block = entry.getValue().block;
            if (block instanceof BlockWoodPillar) {
                Blocks.fire.setFireInfo(block, 5, 5);
            } else if (block instanceof BlockModernFence || block instanceof BlockModernFenceGate) {
                Blocks.fire.setFireInfo(block, 5, 20);
            } else if ("sweet_berry_bush".equals(name)) {
                Blocks.fire.setFireInfo(block, 60, 100);
            }
        }
    }

    private static void registerWoods() {
        boolean hasSigns = false;
        for (int i = 1; i < WOODS.length; ++i) {
            String wood = WOODS[i];
            if (isNeeded(wood + "_fence")) {
                register(wood + "_fence", new BlockModernFence(wood, i));
            }
            if (isNeeded(wood + "_fence_gate")) {
                register(wood + "_fence_gate", new BlockModernFenceGate(wood, i));
            }
            if (isNeeded(wood + "_door")) {
                BlockModernDoor door = new BlockModernDoor(wood);
                registerWithItem(wood + "_door", door, new ItemModernDoor(wood, door));
            }
            if (isNeeded(wood + "_trapdoor")) {
                register(wood + "_trapdoor", new BlockModernTrapdoor(wood));
            }
            if (isNeeded(wood + "_button")) {
                register(wood + "_button", new BlockModernButton(wood, i));
            }
            if (isNeeded(wood + "_pressure_plate")) {
                register(wood + "_pressure_plate", new BlockModernPressurePlate(wood, i));
            }
            if (isNeeded(wood + "_wall_sign")) {
                BlockModernSign standing = new BlockModernSign(wood, i, true);
                BlockModernSign wall = new BlockModernSign(wood, i, false);
                GameRegistry.registerBlock(wall, null, wood + "_wall_sign");
                OWN.put(wood + "_wall_sign", new Variant(wall, 0));
                registerWithItem(wood + "_sign", standing, new ItemModernSign(wood, standing, wall));
                hasSigns = true;
            }
        }
        if (hasSigns) {
            GameRegistry.registerTileEntity(TileEntityModernSign.class, "vtb_sign");
        }
        registerPillars("stripped_", "_log");
        registerPillars("stripped_", "_wood");
        registerPillars("", "_wood");
    }

    private static void registerPillars(String prefix, String suffix) {
        for (int part = 0; part < 2; ++part) {
            int from = part * FIRST_LOGS;
            int to = part == 0 ? FIRST_LOGS : WOODS.length;
            if (isAnyNeeded(prefix, WOODS, from, to, suffix)) {
                String[] names = new String[to - from];
                for (int i = from; i < to; ++i) {
                    names[i - from] = prefix + WOODS[i] + suffix;
                }
                registerVariants(
                    prefix + suffix.substring(1) + (part == 0 ? "" : "2"),
                    new BlockWoodPillar(names, from, prefix.isEmpty(), "_log".equals(suffix)),
                    ItemBlockVariants.class,
                    names);
            }
        }
    }

    private static void registerStones() {
        if (isAnyNeeded("", STONES, 0, STONES.length, "")) {
            registerVariants("stone", new BlockModernStone(STONES), ItemBlockVariants.class, STONES);
        }
        for (String name : new String[] { "smooth_stone", "smooth_sandstone" }) {
            if (isNeeded(name)) {
                register(name, new BlockSmoothStone(name));
            }
        }
        for (String name : SLABS) {
            String stairs = name + "_stairs";
            Variant full = "mossy_cobblestone".equals(name) ? new Variant(Blocks.mossy_cobblestone, 0) : find(name);
            if (full != null && isNeeded(stairs)) {
                register(stairs, new BlockModernStairs(stairs, full));
            }
        }
        if (isAnyNeeded("", SLABS, 0, SLABS.length, "_slab")) {
            BlockModernSlab single = new BlockModernSlab(false);
            BlockModernSlab full = new BlockModernSlab(true);
            single.setOther(full);
            full.setOther(single);
            GameRegistry.registerBlock(single, ItemModernSlab.class, "stone_slab", single, full, Boolean.FALSE);
            GameRegistry.registerBlock(full, ItemModernSlab.class, "double_stone_slab", single, full, Boolean.TRUE);
            for (int i = 0; i < SLABS.length; ++i) {
                addVariant(SLABS[i] + "_slab", single, i);
            }
        }
        if (isAnyNeeded("", WALLS, 0, WALLS.length, "_wall")) {
            String[] names = new String[WALLS.length];
            for (int i = 0; i < names.length; ++i) {
                names[i] = WALLS[i] + "_wall";
            }
            registerVariants("stone_wall", new BlockModernWall(names), ItemBlockVariants.class, names);
        }
    }

    private static void registerPlants() {
        if (isNeeded("beetroots")) {
            BlockBeetroots beetroots = new BlockBeetroots();
            GameRegistry.registerBlock(beetroots, null, "beetroots");
            OWN.put("beetroots", new Variant(beetroots, 0));
            registerItem("beetroot", new ItemFood(1, 0.6F, false));
            registerItem("beetroot_seeds", new ItemSeeds(beetroots, Blocks.farmland));
            registerItem("beetroot_soup", new ItemSoup(6));
            BlockComposter.addCompost(ITEMS.get("beetroot_seeds"), 0.3F);
            BlockComposter.addCompost(ITEMS.get("beetroot"), 0.65F);
        }
        if (isNeeded("sweet_berry_bush")) {
            BlockSweetBerryBush bush = new BlockSweetBerryBush();
            GameRegistry.registerBlock(bush, null, "sweet_berry_bush");
            OWN.put("sweet_berry_bush", new Variant(bush, 0));
            registerItem("sweet_berries", new ItemSweetBerries(bush));
            BlockComposter.addCompost(ITEMS.get("sweet_berries"), 0.3F);
        }
        ItemStack pickle = getStack("sea_pickle", 1);
        if (pickle != null) {
            BlockComposter.addCompost(pickle.getItem(), 0.65F);
        }
    }

    private static void register(String name, Block block) {
        register(name, block, ItemBlock.class);
    }

    private static void register(String name, Block block, Class<? extends ItemBlock> item) {
        GameRegistry.registerBlock(block, item, name);
        OWN.put(name, new Variant(block, 0));
    }

    /** Registers a block that is placed by a separate item. */
    private static void registerWithItem(String name, Block block, Item item) {
        GameRegistry.registerBlock(block, null, name);
        OWN.put(name, new Variant(block, 0));
        GameRegistry.registerItem(item, "item_" + name);
        ITEMS.put(name, item);
    }

    private static void registerVariants(String id, Block block, Class<? extends ItemBlock> item, String[] names) {
        GameRegistry.registerBlock(block, item, id);
        for (int i = 0; i < names.length; ++i) {
            addVariant(names[i], block, i);
        }
    }

    private static void addVariant(String name, Block block, int meta) {
        if (isNeeded(name)) {
            OWN.put(name, new Variant(block, meta));
        }
    }

    private static void registerItem(String name, Item item) {
        item.setUnlocalizedName(VillagerTradesBackport.MODID + "." + name)
            .setTextureName(VillagerTradesBackport.MODID + ":" + name)
            .setCreativeTab(ModCreativeTab.INSTANCE);
        GameRegistry.registerItem(item, name);
        ITEMS.put(name, item);
    }

    /** Sets the names and the creative tab every block has. */
    static <T extends Block> T setup(T block, String name) {
        block.setBlockName(VillagerTradesBackport.MODID + "." + name)
            .setBlockTextureName(VillagerTradesBackport.MODID + ":" + name)
            .setCreativeTab(ModCreativeTab.INSTANCE);
        return block;
    }

    static String getKey(String name) {
        return "tile." + VillagerTradesBackport.MODID + "." + name;
    }
}
