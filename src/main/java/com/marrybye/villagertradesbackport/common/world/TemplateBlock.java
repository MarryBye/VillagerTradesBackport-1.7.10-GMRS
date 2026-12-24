package com.marrybye.villagertradesbackport.common.world;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFlowerPot;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;
import com.marrybye.villagertradesbackport.common.banner.BannerData;
import com.marrybye.villagertradesbackport.common.banner.ModBanners;
import com.marrybye.villagertradesbackport.common.block.BlockBell;
import com.marrybye.villagertradesbackport.common.block.ModBlocks;
import com.marrybye.villagertradesbackport.common.block.modern.ModernBlocks;

import cpw.mods.fml.common.registry.GameRegistry;

/** Block state of 26.4 and its counterpart in 1.7.10. */
final class TemplateBlock {

    private static final Set<String> ATTACHED = new HashSet<String>(
        Arrays.asList(
            "torch",
            "wall_torch",
            "ladder",
            "rail",
            "lever",
            "redstone_wire",
            "vine",
            "wheat",
            "carrots",
            "potatoes",
            "beetroots",
            "melon_stem",
            "pumpkin_stem",
            "attached_pumpkin_stem",
            "attached_melon_stem",
            "brown_mushroom",
            "red_mushroom",
            "lily_pad",
            "cobweb",
            "cactus",
            "snow",
            "short_grass",
            "tall_grass",
            "fern",
            "large_fern",
            "dead_bush",
            "dandelion",
            "poppy",
            "oxeye_daisy",
            "lantern",
            "bell",
            "campfire"));
    private static final String[] ATTACHED_KINDS = { "_sapling", "_door", "_trapdoor", "_carpet", "_banner", "_button",
        "_pressure_plate", "_wall_sign", "_bed" };
    private static final int OAK = 0;
    private static final Block[] WOOD_STAIRS = { Blocks.oak_stairs, Blocks.spruce_stairs, Blocks.birch_stairs,
        Blocks.jungle_stairs, Blocks.acacia_stairs, Blocks.dark_oak_stairs };
    /** Slabs in the order of their metadata. */
    private static final List<String> STONE_SLABS = Arrays
        .asList("smooth_stone", "sandstone", "", "cobblestone", "brick", "stone_brick", "nether_brick", "quartz");
    /** Unknown blocks that were already logged. */
    private static final Set<String> REPORTED = new HashSet<String>();
    /** Metadata of stairs by direction: south, west, north, east. */
    private static final int[] STAIRS = { 2, 1, 3, 0 };
    /** Metadata of ladders, chests and wall banners by direction. */
    private static final int[] WALL = { 3, 4, 2, 5 };
    /** Metadata of torches and levers on walls by direction. */
    private static final int[] TORCH = { 3, 2, 4, 1 };
    /** Metadata of doors by direction. */
    private static final int[] DOOR = { 1, 2, 3, 0 };
    /** Metadata of trapdoors by direction. */
    private static final int[] TRAPDOOR = { 1, 2, 0, 3 };
    /** Metadata bits of vines by direction. */
    private static final int[] VINE = { 1, 2, 4, 8 };
    /** Metadata of curved rails by the bits of the two connected directions. */
    private static final Map<Integer, Integer> RAIL_CURVES = new HashMap<Integer, Integer>();
    private static final Map<String, Block> SIMPLE = new HashMap<String, Block>();

    static {
        RAIL_CURVES.put(1 << Orientation.SOUTH | 1 << Orientation.EAST, 6);
        RAIL_CURVES.put(1 << Orientation.SOUTH | 1 << Orientation.WEST, 7);
        RAIL_CURVES.put(1 << Orientation.NORTH | 1 << Orientation.WEST, 8);
        RAIL_CURVES.put(1 << Orientation.NORTH | 1 << Orientation.EAST, 9);

        SIMPLE.put("air", Blocks.air);
        SIMPLE.put("cave_air", Blocks.air);
        SIMPLE.put("grass_block", Blocks.grass);
        SIMPLE.put("gravel", Blocks.gravel);
        SIMPLE.put("sand", Blocks.sand);
        SIMPLE.put("clay", Blocks.clay);
        SIMPLE.put("bricks", Blocks.brick_block);
        SIMPLE.put("stone", Blocks.stone);
        SIMPLE.put("stone_bricks", Blocks.stonebrick);
        SIMPLE.put("sandstone", Blocks.sandstone);
        SIMPLE.put("packed_ice", Blocks.packed_ice);
        SIMPLE.put("snow_block", Blocks.snow);
        SIMPLE.put("terracotta", Blocks.hardened_clay);
        SIMPLE.put("cactus", Blocks.cactus);
        SIMPLE.put("dead_bush", Blocks.deadbush);
        SIMPLE.put("dandelion", Blocks.yellow_flower);
        SIMPLE.put("poppy", Blocks.red_flower);
        SIMPLE.put("brewing_stand", Blocks.brewing_stand);
        SIMPLE.put("cobblestone", Blocks.cobblestone);
        SIMPLE.put("mossy_cobblestone", Blocks.mossy_cobblestone);
        SIMPLE.put("cobblestone_wall", Blocks.cobblestone_wall);
        SIMPLE.put("oak_fence", Blocks.fence);
        SIMPLE.put("cobweb", Blocks.web);
        SIMPLE.put("obsidian", Blocks.obsidian);
        SIMPLE.put("diamond_block", Blocks.diamond_block);
        SIMPLE.put("lapis_block", Blocks.lapis_block);
        SIMPLE.put("bookshelf", Blocks.bookshelf);
        SIMPLE.put("cauldron", Blocks.cauldron);
        SIMPLE.put("lily_pad", Blocks.waterlily);
        SIMPLE.put("dirt", Blocks.dirt);
        SIMPLE.put("brown_mushroom", Blocks.brown_mushroom);
        SIMPLE.put("red_mushroom", Blocks.red_mushroom);
        SIMPLE.put("pumpkin", Blocks.pumpkin);
        SIMPLE.put("melon", Blocks.melon_block);
        SIMPLE.put("redstone_wire", Blocks.redstone_wire);
        SIMPLE.put("tnt", Blocks.tnt);
        SIMPLE.put("iron_bars", Blocks.iron_bars);
        SIMPLE.put("glass", Blocks.glass);
        SIMPLE.put("glass_pane", Blocks.glass_pane);
        SIMPLE.put("crafting_table", Blocks.crafting_table);
        SIMPLE.put("spawner", Blocks.mob_spawner);
    }

    /** Mod of the block; "minecraft" stands for 26.4. */
    private final String domain;
    final String name;
    private final Map<String, String> properties = new HashMap<String, String>();

    private TemplateBlock(String id) {
        int split = id.indexOf(':');
        this.domain = split < 0 ? "minecraft" : id.substring(0, split);
        this.name = id.substring(split + 1);
    }

    TemplateBlock(NBTTagCompound tag) {
        this(tag.getString("id"));
        NBTTagCompound values = tag.getCompoundTag("properties");
        for (Object key : values.func_150296_c()) {
            this.properties.put((String) key, values.getString((String) key));
        }
    }

    /** Reads a state in the notation of commands: {@code minecraft:oak_stairs[facing=east,half=bottom]}. */
    static TemplateBlock parse(String state) {
        int start = state.indexOf('[');
        if (start < 0) {
            return new TemplateBlock(state);
        }
        Map<String, String> properties = new HashMap<String, String>();
        for (String property : state.substring(start + 1, state.length() - 1)
            .split(",")) {
            int split = property.indexOf('=');
            properties.put(property.substring(0, split), property.substring(split + 1));
        }
        return create(state.substring(0, start), properties);
    }

    static TemplateBlock create(String id, Map<String, String> properties) {
        TemplateBlock block = new TemplateBlock(id);
        block.properties.putAll(properties);
        return block;
    }

    boolean isAir() {
        return "air".equals(this.name) || "jigsaw".equals(this.name);
    }

    boolean isMarker() {
        return "structure_block".equals(this.name);
    }

    boolean isJigsaw() {
        return "jigsaw".equals(this.name);
    }

    /** Leaves the world as it is. */
    boolean isVoid() {
        return "structure_void".equals(this.name);
    }

    boolean isDoor() {
        return this.name.endsWith("_door");
    }

    boolean hasProperties(Map<String, String> expected) {
        for (Map.Entry<String, String> property : expected.entrySet()) {
            if (!this.is(property.getKey(), property.getValue())) {
                return false;
            }
        }
        return true;
    }

    String getProperty(String property) {
        return this.properties.get(property);
    }

    boolean needsSupport() {
        if (ATTACHED.contains(this.name)) {
            return true;
        }
        for (String kind : ATTACHED_KINDS) {
            if (this.name.endsWith(kind)) {
                return true;
            }
        }
        return false;
    }

    private boolean is(String property, String value) {
        return value.equals(this.properties.get(property));
    }

    /** The properties of a state can be left out where they have their default. */
    private int getInt(String property) {
        String value = this.properties.get(property);
        return value != null ? Integer.parseInt(value) : 0;
    }

    private int getFacing(int mirror, int rotation) {
        int facing = this.properties.containsKey("facing") ? Orientation.byName(this.properties.get("facing"))
            : Orientation.NORTH;
        return Orientation.transform(facing, mirror, rotation);
    }

    /** Block of a newer version, or the fallback without one. */
    private static Block findModern(String name, Block fallback) {
        ModernBlocks.Variant modern = ModernBlocks.find(name);
        return modern != null ? modern.block : fallback;
    }

    /** Places a block of a newer version if there is one. */
    private static boolean placeModern(World world, int x, int y, int z, String name, int bits) {
        ModernBlocks.Variant modern = ModernBlocks.find(name);
        if (modern == null) {
            return false;
        }
        set(world, x, y, z, modern.block, modern.meta | bits);
        return true;
    }

    void place(World world, int x, int y, int z, int mirror, int rotation, NBTTagCompound tileData) {
        if (!"minecraft".equals(this.domain)) {
            Block block = GameRegistry.findBlock(this.domain, this.name);
            if (block != null) {
                set(world, x, y, z, block, this.getInt("meta"));
            } else {
                this.reportUnknown();
            }
            return;
        }
        if (this.name.endsWith("_wall_banner")) {
            int color = BannerData.getColorByName(this.name.substring(0, this.name.length() - "_wall_banner".length()));
            ModBanners.place(
                world,
                x,
                y,
                z,
                false,
                WALL[this.getFacing(mirror, rotation)],
                color,
                BannerData.readModernLayers(tileData));
            return;
        }
        if (this.name.startsWith("potted_")) {
            this.placePot(world, x, y, z);
            return;
        }
        Block block = SIMPLE.get(this.name);
        if (block != null) {
            world.setBlock(x, y, z, block, 0, 2);
            if (block == Blocks.mob_spawner) {
                TileEntity tile = world.getTileEntity(x, y, z);
                if (tile instanceof TileEntityMobSpawner) {
                    ((TileEntityMobSpawner) tile).func_145881_a()
                        .setEntityName("Spider");
                }
            }
            return;
        }
        this.placeWithMetadata(world, x, y, z, mirror, rotation);
    }

    private void placeWithMetadata(World world, int x, int y, int z, int mirror, int rotation) {
        if (this.name.endsWith("_stairs")) {
            set(
                world,
                x,
                y,
                z,
                this.getStairs(),
                STAIRS[this.getFacing(mirror, rotation)] | (this.is("half", "top") ? 4 : 0));
        } else if (this.name.endsWith("_slab")) {
            this.placeSlab(world, x, y, z);
        } else if (this.name.endsWith("_wool")) {
            set(world, x, y, z, Blocks.wool, this.getColor("_wool"));
        } else if (this.name.endsWith("_carpet")) {
            set(world, x, y, z, Blocks.carpet, this.getColor("_carpet"));
        } else if (this.name.endsWith("_stained_glass_pane")) {
            set(world, x, y, z, Blocks.stained_glass_pane, this.getColor("_stained_glass_pane"));
        } else if (this.name.endsWith("_stained_glass")) {
            set(world, x, y, z, Blocks.stained_glass, this.getColor("_stained_glass"));
        } else if (this.name.endsWith("_glazed_terracotta")) {
            if (!placeModern(world, x, y, z, this.name, this.getFacing(mirror, rotation))) {
                set(world, x, y, z, Blocks.stained_hardened_clay, this.getColor("_glazed_terracotta"));
            }
        } else if (this.name.endsWith("_terracotta")) {
            set(world, x, y, z, Blocks.stained_hardened_clay, this.getColor("_terracotta"));
        } else if (this.name.endsWith("_bed")) {
            // The red bed is the one of 1.7.10.
            set(
                world,
                x,
                y,
                z,
                findModern(this.name, Blocks.bed),
                this.getFacing(mirror, rotation) | (this.is("part", "head") ? 8 : 0));
        } else if (this.name.endsWith("_trapdoor")) {
            set(
                world,
                x,
                y,
                z,
                findModern(this.name, Blocks.trapdoor),
                TRAPDOOR[this.getFacing(mirror, rotation)] | (this.is("open", "true") ? 4 : 0)
                    | (this.is("half", "top") ? 8 : 0));
        } else if (this.name.endsWith("_door")) {
            this.placeDoor(world, x, y, z, mirror, rotation);
        } else if (this.getWood() >= 0) {
            this.placeWood(world, x, y, z, mirror, rotation);
        } else if (!this.placeStation(world, x, y, z, mirror, rotation)) {
            this.placeSpecial(world, x, y, z, mirror, rotation);
        }
    }

    /** Index of the wood the block is made of, or -1. */
    private int getWood() {
        String type = this.name.startsWith("stripped_") ? this.name.substring("stripped_".length()) : this.name;
        for (int i = ModernBlocks.WOODS.length - 1; i >= 0; --i) {
            if (type.startsWith(ModernBlocks.WOODS[i] + "_")) {
                return i;
            }
        }
        return -1;
    }

    private void placeWood(World world, int x, int y, int z, int mirror, int rotation) {
        int wood = this.getWood();
        boolean stripped = this.name.startsWith("stripped_");
        String kind = this.name
            .substring(ModernBlocks.WOODS[wood].length() + 1 + (stripped ? "stripped_".length() : 0));
        switch (kind) {
            case "planks":
                set(world, x, y, z, Blocks.planks, wood);
                break;
            case "log":
                if (!stripped || !placeModern(world, x, y, z, this.name, this.getAxis(rotation))) {
                    set(world, x, y, z, wood < 4 ? Blocks.log : Blocks.log2, wood & 3 | this.getAxis(rotation));
                }
                break;
            case "wood":
                if (!placeModern(world, x, y, z, this.name, this.getAxis(rotation))) {
                    // Logs with bark on all sides.
                    set(world, x, y, z, wood < 4 ? Blocks.log : Blocks.log2, wood & 3 | 12);
                }
                break;
            case "leaves":
                set(world, x, y, z, wood < 4 ? Blocks.leaves : Blocks.leaves2, wood & 3 | 4);
                break;
            case "sapling":
                set(world, x, y, z, Blocks.sapling, wood);
                break;
            case "fence":
                set(world, x, y, z, findModern(this.name, Blocks.fence), 0);
                break;
            case "fence_gate":
                set(
                    world,
                    x,
                    y,
                    z,
                    findModern(this.name, Blocks.fence_gate),
                    this.getFacing(mirror, rotation) | (this.is("open", "true") ? 4 : 0));
                break;
            case "button":
                set(
                    world,
                    x,
                    y,
                    z,
                    findModern(this.name, Blocks.wooden_button),
                    TORCH[this.getFacing(mirror, rotation)]);
                break;
            case "pressure_plate":
                set(world, x, y, z, findModern(this.name, Blocks.wooden_pressure_plate), 0);
                break;
            case "wall_sign":
                set(world, x, y, z, findModern(this.name, Blocks.wall_sign), WALL[this.getFacing(mirror, rotation)]);
                break;
            default:
                this.reportUnknown();
        }
    }

    /** Metadata bits of logs and hay bales. */
    private int getAxis(int rotation) {
        if (!this.is("axis", "x") && !this.is("axis", "z")) {
            return 0;
        }
        boolean turned = (rotation & 1) == 1;
        return this.is("axis", "x") != turned ? 4 : 8;
    }

    /** Workstations and other blocks of this mod, which Et Futurum Requiem can replace. */
    private boolean placeStation(World world, int x, int y, int z, int mirror, int rotation) {
        int facing = Orientation.byName(String.valueOf(this.properties.get("facing")));
        int direction = facing < 0 ? Orientation.NORTH : Orientation.transform(facing, mirror, rotation);
        switch (this.name) {
            case "lectern":
                station(world, x, y, z, ModBlocks.lectern, WALL[direction], 0, Blocks.bookshelf);
                return true;
            case "grindstone": {
                int[] walls = { 5, 6, 4, 7 };
                int own = this.is("face", "wall") ? walls[direction]
                    : (direction & 1) + (this.is("face", "ceiling") ? 2 : 0);
                station(world, x, y, z, ModBlocks.grindstone, own, 0, Blocks.stone);
                return true;
            }
            case "composter":
                station(world, x, y, z, ModBlocks.composter, this.getInt("level"), this.getInt("level"), Blocks.planks);
                return true;
            case "blast_furnace":
                station(world, x, y, z, ModBlocks.blastFurnace, direction + 2 & 3, WALL[direction], Blocks.furnace);
                return true;
            case "smoker":
                station(world, x, y, z, ModBlocks.smoker, direction + 2 & 3, WALL[direction], Blocks.furnace);
                return true;
            case "barrel": {
                boolean up = this.is("facing", "up");
                boolean down = this.is("facing", "down");
                station(
                    world,
                    x,
                    y,
                    z,
                    ModBlocks.barrel,
                    up ? 0 : down ? 1 : WALL[direction],
                    up ? 1 : down ? 0 : WALL[direction],
                    Blocks.planks);
                return true;
            }
            case "stonecutter":
                station(world, x, y, z, ModBlocks.stonecutter, direction, WALL[direction] - 2, Blocks.stone);
                return true;
            case "loom":
                station(world, x, y, z, ModBlocks.loom, direction, WALL[direction] - 2, Blocks.planks);
                return true;
            case "cartography_table":
                station(world, x, y, z, ModBlocks.cartographyTable, 0, 0, Blocks.crafting_table);
                return true;
            case "smithing_table":
                station(world, x, y, z, ModBlocks.smithingTable, 0, 0, Blocks.crafting_table);
                return true;
            case "fletching_table":
                station(world, x, y, z, ModBlocks.fletchingTable, 0, 0, Blocks.crafting_table);
                return true;
            case "bell":
                if (ModBlocks.bell != null) {
                    set(
                        world,
                        x,
                        y,
                        z,
                        ModBlocks.bell,
                        BlockBell.getMeta(this.properties.get("attachment"), direction));
                }
                return true;
            default:
                return false;
        }
    }

    private void station(World world, int x, int y, int z, Block own, int ownMeta, int modernMeta, Block fallback) {
        if (own != null) {
            set(world, x, y, z, own, ownMeta);
            return;
        }
        Block modern = findModern(this.name, null);
        if (modern != null) {
            set(world, x, y, z, modern, modernMeta);
        } else {
            set(world, x, y, z, fallback, fallback == Blocks.furnace ? modernMeta : 0);
        }
    }

    private Block getStairs() {
        int wood = this.getWood();
        if (wood >= 0) {
            return WOOD_STAIRS[wood];
        }
        switch (this.name) {
            case "sandstone_stairs":
                return Blocks.sandstone_stairs;
            case "smooth_sandstone_stairs":
                return findModern(this.name, Blocks.sandstone_stairs);
            case "brick_stairs":
                return Blocks.brick_stairs;
            case "stone_brick_stairs":
                return Blocks.stone_brick_stairs;
            case "nether_brick_stairs":
                return Blocks.nether_brick_stairs;
            case "quartz_stairs":
                return Blocks.quartz_stairs;
            default:
                return findModern(this.name, Blocks.stone_stairs);
        }
    }

    private void reportUnknown() {
        if (REPORTED.add(this.domain + ":" + this.name)) {
            VillagerTradesBackport.LOG.error("Structures use the unknown block {}:{}", this.domain, this.name);
        }
    }

    private void placeSpecial(World world, int x, int y, int z, int mirror, int rotation) {
        switch (this.name) {
            case "hay_block":
                set(world, x, y, z, Blocks.hay_block, this.getAxis(rotation));
                break;
            case "dirt_path":
                set(world, x, y, z, findModern(this.name, Blocks.gravel), 0);
                break;
            case "cut_sandstone":
                set(world, x, y, z, Blocks.sandstone, 2);
                break;
            case "chiseled_sandstone":
                set(world, x, y, z, Blocks.sandstone, 1);
                break;
            case "smooth_sandstone":
                if (!placeModern(world, x, y, z, this.name, 0)) {
                    set(world, x, y, z, Blocks.sandstone, 2);
                }
                break;
            case "smooth_stone":
                if (!placeModern(world, x, y, z, this.name, 0)) {
                    // The smooth double slab shows its top on all sides.
                    set(world, x, y, z, Blocks.double_stone_slab, 8);
                }
                break;
            case "granite":
            case "diorite":
            case "andesite":
            case "polished_granite":
            case "polished_diorite":
            case "polished_andesite":
                if (!placeModern(world, x, y, z, this.name, 0)) {
                    set(world, x, y, z, Blocks.stone, 0);
                }
                break;
            case "blue_ice":
                set(world, x, y, z, findModern(this.name, Blocks.packed_ice), 0);
                break;
            case "snow":
                set(world, x, y, z, Blocks.snow_layer, Math.max(1, this.getInt("layers")) - 1);
                break;
            case "short_grass":
                set(world, x, y, z, Blocks.tallgrass, 1);
                break;
            case "fern":
                set(world, x, y, z, Blocks.tallgrass, 2);
                break;
            case "tall_grass":
                set(world, x, y, z, Blocks.double_plant, this.is("half", "upper") ? 8 : 2);
                break;
            case "large_fern":
                set(world, x, y, z, Blocks.double_plant, this.is("half", "upper") ? 8 : 3);
                break;
            case "oxeye_daisy":
                set(world, x, y, z, Blocks.red_flower, 8);
                break;
            case "jack_o_lantern":
                set(world, x, y, z, Blocks.lit_pumpkin, this.getFacing(mirror, rotation));
                break;
            case "lantern": {
                boolean hanging = this.is("hanging", "true");
                if (!placeModern(world, x, y, z, this.name, hanging ? 1 : 0)) {
                    set(world, x, y, z, hanging ? Blocks.glowstone : Blocks.torch, hanging ? 0 : 5);
                }
                break;
            }
            case "campfire": {
                boolean lit = !this.is("lit", "false");
                if (!placeModern(world, x, y, z, this.name, this.getFacing(mirror, rotation) | (lit ? 0 : 4)) && lit) {
                    set(world, x, y, z, Blocks.torch, 5);
                }
                break;
            }
            case "sea_pickle":
                placeModern(world, x, y, z, this.name, Math.max(1, this.getInt("pickles")) - 1);
                break;
            case "furnace":
                set(world, x, y, z, Blocks.furnace, WALL[this.getFacing(mirror, rotation)]);
                break;
            case "stone_button":
                set(world, x, y, z, Blocks.stone_button, TORCH[this.getFacing(mirror, rotation)]);
                break;
            case "sandstone_wall":
            case "granite_wall":
            case "diorite_wall":
            case "andesite_wall":
                if (!placeModern(world, x, y, z, this.name, 0)) {
                    set(world, x, y, z, Blocks.cobblestone_wall, 0);
                }
                break;
            case "carrots":
                set(world, x, y, z, Blocks.carrots, this.getInt("age"));
                break;
            case "potatoes":
                set(world, x, y, z, Blocks.potatoes, this.getInt("age"));
                break;
            case "beetroots":
                set(world, x, y, z, findModern(this.name, Blocks.carrots), this.getInt("age"));
                break;
            case "melon_stem":
                set(world, x, y, z, Blocks.melon_stem, this.getInt("age"));
                break;
            case "pumpkin_stem":
                set(world, x, y, z, Blocks.pumpkin_stem, this.getInt("age"));
                break;
            case "mossy_cobblestone_wall":
                set(world, x, y, z, Blocks.cobblestone_wall, 1);
                break;
            case "carved_pumpkin":
                set(world, x, y, z, Blocks.pumpkin, this.getFacing(mirror, rotation));
                break;
            case "ladder":
                set(world, x, y, z, Blocks.ladder, WALL[this.getFacing(mirror, rotation)]);
                break;
            case "chest":
                set(world, x, y, z, Blocks.chest, WALL[this.getFacing(mirror, rotation)]);
                break;
            case "trapped_chest":
                set(world, x, y, z, Blocks.trapped_chest, WALL[this.getFacing(mirror, rotation)]);
                break;
            case "rail":
                set(world, x, y, z, Blocks.rail, this.getRailShape(mirror, rotation));
                break;
            case "torch":
                set(world, x, y, z, Blocks.torch, 5);
                break;
            case "wall_torch":
                set(world, x, y, z, Blocks.torch, TORCH[this.getFacing(mirror, rotation)]);
                break;
            case "lever":
                set(world, x, y, z, Blocks.lever, TORCH[this.getFacing(mirror, rotation)]);
                break;
            case "vine": {
                int sides = 0;
                for (int direction : Orientation.HORIZONTAL) {
                    if (this.is(DIRECTION_NAMES[direction], "true")) {
                        sides |= VINE[Orientation.transform(direction, mirror, rotation)];
                    }
                }
                set(world, x, y, z, Blocks.vine, sides);
                break;
            }
            case "water_cauldron":
                set(world, x, y, z, Blocks.cauldron, this.getInt("level"));
                break;
            case "farmland":
                set(world, x, y, z, Blocks.farmland, this.getInt("moisture"));
                break;
            case "wheat":
                set(world, x, y, z, Blocks.wheat, this.getInt("age"));
                break;
            case "attached_pumpkin_stem":
                set(world, x, y, z, Blocks.pumpkin_stem, 7);
                break;
            case "attached_melon_stem":
                set(world, x, y, z, Blocks.melon_stem, 7);
                break;
            case "water": {
                int level = this.getInt("level");
                set(world, x, y, z, level == 0 ? Blocks.water : Blocks.flowing_water, level);
                break;
            }
            case "lava":
                set(world, x, y, z, Blocks.lava, 0);
                break;
            case "damaged_anvil":
                set(world, x, y, z, Blocks.anvil, 8 | this.getFacing(mirror, rotation) & 1);
                break;
            case "coarse_dirt":
                set(world, x, y, z, Blocks.dirt, 1);
                break;
            case "infested_cobblestone":
                set(world, x, y, z, Blocks.monster_egg, 1);
                break;
            default: {
                Block block = findModern(this.name, GameRegistry.findBlock("minecraft", this.name));
                if (block != null) {
                    set(world, x, y, z, block, 0);
                } else {
                    this.reportUnknown();
                }
            }
        }
    }

    private static final String[] DIRECTION_NAMES = { "south", "west", "north", "east" };

    private static void set(World world, int x, int y, int z, Block block, int meta) {
        world.setBlock(x, y, z, block, meta, 2);
    }

    private int getColor(String suffix) {
        return BannerData.getColorByName(this.name.substring(0, this.name.length() - suffix.length()));
    }

    private void placeSlab(World world, int x, int y, int z) {
        boolean isDouble = this.is("type", "double");
        int half = this.is("type", "top") ? 8 : 0;
        int wood = this.getWood();
        if (wood >= 0) {
            set(world, x, y, z, isDouble ? Blocks.double_wooden_slab : Blocks.wooden_slab, wood | half);
            return;
        }
        String type = this.name.substring(0, this.name.length() - "_slab".length());
        ModernBlocks.Variant modern = isDouble ? ModernBlocks.findDoubleSlab(this.name) : ModernBlocks.find(this.name);
        if (modern != null) {
            set(world, x, y, z, modern.block, modern.meta | (isDouble ? 0 : half));
            return;
        }
        int kind = type.endsWith("sandstone") ? 1 : STONE_SLABS.indexOf(type);
        set(world, x, y, z, isDouble ? Blocks.double_stone_slab : Blocks.stone_slab, Math.max(0, kind) | half);
    }

    private void placeDoor(World world, int x, int y, int z, int mirror, int rotation) {
        Block block = this.name.startsWith("iron") ? Blocks.iron_door : findModern(this.name, Blocks.wooden_door);
        if (this.is("half", "upper")) {
            boolean right = this.is("hinge", "right") != (mirror != Orientation.MIRROR_NONE);
            set(world, x, y, z, block, 8 | (right ? 1 : 0));
        } else {
            set(world, x, y, z, block, DOOR[this.getFacing(mirror, rotation)] | (this.is("open", "true") ? 4 : 0));
        }
    }

    private int getRailShape(int mirror, int rotation) {
        String shape = this.properties.get("shape");
        int connections = 0;
        for (String side : shape.split("_")) {
            connections |= 1 << Orientation.transform(Orientation.byName(side), mirror, rotation);
        }
        Integer curve = RAIL_CURVES.get(connections);
        return curve != null ? curve : (connections & 1 << Orientation.EAST) != 0 ? 1 : 0;
    }

    private void placePot(World world, int x, int y, int z) {
        world.setBlock(x, y, z, Blocks.flower_pot, 0, 2);
        TileEntity tile = world.getTileEntity(x, y, z);
        if (!(tile instanceof TileEntityFlowerPot)) {
            return;
        }
        Block plant = Blocks.red_flower;
        int meta = 0;
        switch (this.name) {
            case "potted_blue_orchid":
                meta = 1;
                break;
            case "potted_allium":
                meta = 2;
                break;
            case "potted_azure_bluet":
                meta = 3;
                break;
            case "potted_red_tulip":
                meta = 4;
                break;
            case "potted_white_tulip":
                meta = 6;
                break;
            case "potted_oxeye_daisy":
                meta = 8;
                break;
            case "potted_dandelion":
                plant = Blocks.yellow_flower;
                break;
            case "potted_cactus":
                plant = Blocks.cactus;
                break;
            case "potted_dead_bush":
                plant = Blocks.deadbush;
                break;
            case "potted_spruce_sapling":
                plant = Blocks.sapling;
                meta = 1;
                break;
            case "potted_birch_sapling":
                plant = Blocks.sapling;
                meta = 2;
                break;
            default:
                break;
        }
        ((TileEntityFlowerPot) tile).func_145964_a(Item.getItemFromBlock(plant), meta);
    }
}
