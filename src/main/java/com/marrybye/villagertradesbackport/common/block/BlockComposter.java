package com.marrybye.villagertradesbackport.common.block;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.common.item.ModCreativeTab;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * 1.14 composter: levels 0..7 fill with compostable items, level 8 is ready to harvest bone meal.
 */
public class BlockComposter extends Block {

    public static int renderId = -1;

    private static final Map<Item, Float> COMPOST_CHANCES = new HashMap<Item, Float>();
    private static final Map<Item, Integer> COMPOST_META = new HashMap<Item, Integer>();

    static {
        add(Items.wheat_seeds, 0.3F);
        add(Items.pumpkin_seeds, 0.3F);
        add(Items.melon_seeds, 0.3F);
        add(Items.apple, 0.65F);
        add(Items.bread, 0.85F);
        add(Items.baked_potato, 0.85F);
        add(Items.carrot, 0.65F);
        add(Items.potato, 0.65F);
        add(Items.poisonous_potato, 0.65F);
        add(Items.cookie, 0.85F);
        add(Items.cake, 1.0F);
        add(Items.melon, 0.65F);
        add(Items.mushroom_stew, 0.85F);
        add(Items.wheat, 0.65F);
        add(Items.sugar, 0.3F);
        add(Items.reeds, 0.5F);
        add(Items.pumpkin_pie, 1.0F);
        add(Items.fish, 0.3F);
        add(Items.rotten_flesh, 0.3F);
        add(Items.egg, 0.3F);
        add(Items.dye, 0.3F, 3);
        addItem(Item.getItemFromBlock(Blocks.sapling), 0.3F, -1);
        addItem(Item.getItemFromBlock(Blocks.leaves), 0.3F, -1);
        addItem(Item.getItemFromBlock(Blocks.leaves2), 0.3F, -1);
        addItem(Item.getItemFromBlock(Blocks.tallgrass), 0.3F, -1);
        addItem(Item.getItemFromBlock(Blocks.yellow_flower), 0.65F, -1);
        addItem(Item.getItemFromBlock(Blocks.red_flower), 0.65F, -1);
        addItem(Item.getItemFromBlock(Blocks.red_mushroom), 0.65F, -1);
        addItem(Item.getItemFromBlock(Blocks.brown_mushroom), 0.65F, -1);
        addItem(Item.getItemFromBlock(Blocks.cactus), 0.5F, -1);
        addItem(Item.getItemFromBlock(Blocks.deadbush), 0.3F, -1);
        addItem(Item.getItemFromBlock(Blocks.hay_block), 0.85F, -1);
        addItem(Item.getItemFromBlock(Blocks.melon_block), 0.65F, -1);
        addItem(Item.getItemFromBlock(Blocks.pumpkin), 0.3F, -1);
        addItem(Item.getItemFromBlock(Blocks.double_plant), 0.65F, -1);
        addItem(Item.getItemFromBlock(Blocks.waterlily), 0.65F, -1);
    }

    /** Lets the composter take an item. */
    public static void addCompost(Item item, float chance) {
        add(item, chance);
    }

    private static void add(Item item, float chance) {
        COMPOST_CHANCES.put(item, chance);
    }

    private static void add(Item item, float chance, int meta) {
        COMPOST_CHANCES.put(item, chance);
        COMPOST_META.put(item, meta);
    }

    private static void addItem(Item item, float chance, int meta) {
        if (item != null) {
            COMPOST_CHANCES.put(item, chance);
            if (meta >= 0) {
                COMPOST_META.put(item, meta);
            }
        }
    }

    @SideOnly(Side.CLIENT)
    public IIcon topIcon;
    @SideOnly(Side.CLIENT)
    public IIcon sideIcon;
    @SideOnly(Side.CLIENT)
    public IIcon bottomIcon;
    @SideOnly(Side.CLIENT)
    public IIcon readyIcon;
    @SideOnly(Side.CLIENT)
    public IIcon compostIcon;

    public BlockComposter() {
        super(Material.wood);
        this.setHardness(2.0F);
        this.setResistance(2.0F);
        this.setStepSound(soundTypeWood);
        this.setBlockName("villagertradesbackport.composter");
        this.setCreativeTab(ModCreativeTab.INSTANCE);
        this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        int meta = world.getBlockMetadata(x, y, z);
        if (meta >= 8) {
            if (!world.isRemote) {
                world.setBlockMetadataWithNotify(x, y, z, 0, 2);
                EntityItem item = new EntityItem(world, x + 0.5D, y + 1.0D, z + 0.5D, new ItemStack(Items.dye, 1, 15));
                world.spawnEntityInWorld(item);
                world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "random.pop", 0.6F, 1.0F);
            }
            return true;
        }
        ItemStack held = player.getHeldItem();
        if (held == null) {
            return false;
        }
        float chance = getCompostChance(held);
        if (chance <= 0.0F) {
            return false;
        }
        if (!world.isRemote) {
            if (world.rand.nextFloat() < chance) {
                world.setBlockMetadataWithNotify(x, y, z, meta + 1, 2);
                world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "dig.wood", 0.7F, 1.1F);
            } else {
                world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "dig.wood", 0.5F, 0.9F);
            }
            if (!player.capabilities.isCreativeMode) {
                held.stackSize--;
                if (held.stackSize <= 0) {
                    player.setCurrentItemOrArmor(0, null);
                }
            }
        }
        return true;
    }

    public static float getCompostChance(ItemStack stack) {
        if (stack == null) {
            return 0.0F;
        }
        Integer requiredMeta = COMPOST_META.get(stack.getItem());
        if (requiredMeta != null && requiredMeta >= 0 && stack.getItemDamage() != requiredMeta) {
            return 0.0F;
        }
        Float chance = COMPOST_CHANCES.get(stack.getItem());
        if (chance == null && Block.getBlockFromItem(stack.getItem()) != Blocks.air) {
            chance = COMPOST_CHANCES.get(Item.getItemFromBlock(Block.getBlockFromItem(stack.getItem())));
        }
        return chance != null ? chance : 0.0F;
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        return world.getBlockMetadata(x, y, z);
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        if (meta >= 8 && !world.isRemote) {
            EntityItem item = new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D, new ItemStack(Items.dye, 1, 15));
            world.spawnEntityInWorld(item);
        }
        super.breakBlock(world, x, y, z, block, meta);
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @Override
    public int getRenderType() {
        return renderId;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
        return true;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        if (side == 1) {
            return meta >= 8 ? this.readyIcon : this.topIcon;
        }
        if (side == 0) {
            return this.bottomIcon;
        }
        return this.sideIcon;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        this.topIcon = register.registerIcon("villagertradesbackport:composter_top");
        this.sideIcon = register.registerIcon("villagertradesbackport:composter_side");
        this.bottomIcon = register.registerIcon("villagertradesbackport:composter_bottom");
        this.readyIcon = register.registerIcon("villagertradesbackport:composter_ready");
        this.compostIcon = register.registerIcon("villagertradesbackport:composter_compost");
    }
}
