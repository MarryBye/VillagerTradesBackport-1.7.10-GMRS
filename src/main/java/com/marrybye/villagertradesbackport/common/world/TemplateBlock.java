package com.marrybye.villagertradesbackport.common.world;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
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

import com.marrybye.villagertradesbackport.common.banner.BannerData;
import com.marrybye.villagertradesbackport.common.banner.ModBanners;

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
            "attached_pumpkin_stem",
            "attached_melon_stem",
            "dark_oak_sapling",
            "brown_mushroom",
            "red_mushroom",
            "lily_pad",
            "dark_oak_door",
            "iron_door",
            "cobweb"));
    /** Metadata of stairs by direction: south, west, north, east. */
    private static final int[] STAIRS = { 2, 1, 3, 0 };
    /** Metadata of ladders, chests and wall banners by direction. */
    private static final int[] WALL = { 3, 4, 2, 5 };
    /** Metadata of torches and levers on walls by direction. */
    private static final int[] TORCH = { 3, 2, 4, 1 };
    /** Metadata of doors by direction. */
    private static final int[] DOOR = { 1, 2, 3, 0 };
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
        SIMPLE.put("oak_planks", Blocks.planks);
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
        SIMPLE.put("hay_block", Blocks.hay_block);
        SIMPLE.put("crafting_table", Blocks.crafting_table);
        SIMPLE.put("spawner", Blocks.mob_spawner);
    }

    final String name;
    private final Map<String, String> properties = new HashMap<String, String>();

    TemplateBlock(NBTTagCompound tag) {
        String id = tag.getString("id");
        this.name = id.substring(id.indexOf(':') + 1);
        NBTTagCompound values = tag.getCompoundTag("properties");
        for (Object key : values.func_150296_c()) {
            this.properties.put((String) key, values.getString((String) key));
        }
    }

    boolean isAir() {
        return "air".equals(this.name) || "jigsaw".equals(this.name);
    }

    boolean isMarker() {
        return "structure_block".equals(this.name);
    }

    boolean needsSupport() {
        return ATTACHED.contains(this.name) || this.name.endsWith("_carpet") || this.name.endsWith("_banner");
    }

    private boolean is(String property, String value) {
        return value.equals(this.properties.get(property));
    }

    private int getInt(String property) {
        return Integer.parseInt(this.properties.get(property));
    }

    private int getFacing(int mirror, int rotation) {
        return Orientation.transform(Orientation.byName(this.properties.get("facing")), mirror, rotation);
    }

    /** Block of Et Futurum Requiem, or the fallback without that mod. */
    private static Block findModern(String name, Block fallback) {
        Block block = GameRegistry.findBlock("etfuturum", name);
        return block != null ? block : fallback;
    }

    void place(World world, int x, int y, int z, int mirror, int rotation, NBTTagCompound tileData) {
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
            Block block = this.name.startsWith("birch") ? Blocks.birch_stairs
                : this.name.startsWith("dark_oak") ? Blocks.dark_oak_stairs
                    : this.name.startsWith("oak") ? Blocks.oak_stairs : Blocks.stone_stairs;
            set(world, x, y, z, block, STAIRS[this.getFacing(mirror, rotation)] | (this.is("half", "top") ? 4 : 0));
        } else if (this.name.endsWith("_slab")) {
            this.placeSlab(world, x, y, z);
        } else if (this.name.endsWith("_wool")) {
            set(world, x, y, z, Blocks.wool, this.getColor("_wool"));
        } else if (this.name.endsWith("_carpet")) {
            set(world, x, y, z, Blocks.carpet, this.getColor("_carpet"));
        } else if (this.name.endsWith("_door")) {
            this.placeDoor(world, x, y, z, mirror, rotation);
        } else {
            this.placeSpecial(world, x, y, z, mirror, rotation);
        }
    }

    private void placeSpecial(World world, int x, int y, int z, int mirror, int rotation) {
        switch (this.name) {
            case "birch_planks":
                set(world, x, y, z, Blocks.planks, 2);
                break;
            case "dark_oak_planks":
                set(world, x, y, z, Blocks.planks, 5);
                break;
            case "dark_oak_log": {
                boolean alongX = this.is("axis", "x");
                boolean turned = (rotation & 1) == 1;
                set(world, x, y, z, Blocks.log2, 1 | (this.is("axis", "y") ? 0 : alongX != turned ? 4 : 8));
                break;
            }
            case "dark_oak_leaves":
                set(world, x, y, z, Blocks.leaves2, 1 | 4);
                break;
            case "dark_oak_sapling":
                set(world, x, y, z, Blocks.sapling, 5);
                break;
            case "dark_oak_fence":
                set(world, x, y, z, findModern("fence_dark_oak", Blocks.fence), 0);
                break;
            case "birch_fence":
                set(world, x, y, z, findModern("fence_birch", Blocks.fence), 0);
                break;
            case "dark_oak_fence_gate":
                set(
                    world,
                    x,
                    y,
                    z,
                    findModern("fence_gate_dark_oak", Blocks.fence_gate),
                    this.getFacing(mirror, rotation));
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
            case "polished_andesite": {
                Block stone = findModern("stone", Blocks.stone);
                set(world, x, y, z, stone, stone == Blocks.stone ? 0 : 6);
                break;
            }
            default:
                throw new IllegalStateException("Unknown template block " + this.name);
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
        if (this.name.contains("stone")) {
            int kind = this.name.startsWith("smooth_stone") ? 0 : 3;
            set(world, x, y, z, isDouble ? Blocks.double_stone_slab : Blocks.stone_slab, kind | half);
            return;
        }
        int wood = this.name.startsWith("birch") ? 2 : this.name.startsWith("dark_oak") ? 5 : 0;
        set(world, x, y, z, isDouble ? Blocks.double_wooden_slab : Blocks.wooden_slab, wood | half);
    }

    private void placeDoor(World world, int x, int y, int z, int mirror, int rotation) {
        Block block = this.name.startsWith("iron") ? Blocks.iron_door : findModern("door_dark_oak", Blocks.wooden_door);
        if (this.is("half", "upper")) {
            boolean right = this.is("hinge", "right") != (mirror != Orientation.MIRROR_NONE);
            set(world, x, y, z, block, 8 | (right ? 1 : 0));
        } else {
            set(world, x, y, z, block, DOOR[this.getFacing(mirror, rotation)]);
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
