package com.marrybye.villagertradesbackport.common.banner;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class ItemBanner extends ItemBlock {

    public ItemBanner(Block block) {
        super(block);
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.setMaxStackSize(16);
    }

    @Override
    public int getMetadata(int damage) {
        return 0;
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        if (world.getBlock(x, y, z) == Blocks.cauldron) {
            return this.wash(stack, player, world, x, y, z);
        }
        if (side == 0 || !world.getBlock(x, y, z)
            .getMaterial()
            .isSolid()) {
            return false;
        }
        ForgeDirection direction = ForgeDirection.getOrientation(side);
        int placeX = x + direction.offsetX;
        int placeY = y + direction.offsetY;
        int placeZ = z + direction.offsetZ;
        if (stack.stackSize <= 0 || !player.canPlayerEdit(placeX, placeY, placeZ, side, stack)
            || !world.canPlaceEntityOnSide(this.field_150939_a, placeX, placeY, placeZ, false, side, player, stack)) {
            return false;
        }
        boolean standing = side == 1;
        int meta = standing ? MathHelper.floor_double((player.rotationYaw + 180.0F) * 16.0F / 360.0F + 0.5D) & 15
            : side;
        if (!this.placeBlockAt(stack, player, world, placeX, placeY, placeZ, side, hitX, hitY, hitZ, meta)) {
            return false;
        }
        TileEntity tile = world.getTileEntity(placeX, placeY, placeZ);
        if (tile instanceof TileEntityBanner) {
            ((TileEntityBanner) tile).setFromStack(stack, standing);
            world.markBlockForUpdate(placeX, placeY, placeZ);
        }
        world.playSoundEffect(
            placeX + 0.5D,
            placeY + 0.5D,
            placeZ + 0.5D,
            this.field_150939_a.stepSound.func_150496_b(),
            (this.field_150939_a.stepSound.getVolume() + 1.0F) / 2.0F,
            this.field_150939_a.stepSound.getPitch() * 0.8F);
        --stack.stackSize;
        return true;
    }

    /** A filled cauldron washes off the topmost pattern. */
    private boolean wash(ItemStack stack, EntityPlayer player, World world, int x, int y, int z) {
        int water = world.getBlockMetadata(x, y, z);
        List<BannerData.Layer> layers = BannerData.getLayers(stack);
        if (water <= 0 || layers.isEmpty()) {
            return false;
        }
        if (world.isRemote) {
            return true;
        }
        ItemStack washed = stack.copy();
        washed.stackSize = 1;
        BannerData.setLayers(washed, layers.subList(0, layers.size() - 1));
        if (!player.capabilities.isCreativeMode) {
            --stack.stackSize;
            Blocks.cauldron.func_150024_a(world, x, y, z, water - 1);
        }
        if (!player.inventory.addItemStackToInventory(washed)) {
            player.dropPlayerItemWithRandomChoice(washed, false);
        }
        player.inventoryContainer.detectAndSendChanges();
        return true;
    }

    /** The vanilla check ignores that a banner needs no free side of its own. */
    @Override
    @SideOnly(Side.CLIENT)
    public boolean func_150936_a(World world, int x, int y, int z, int side, EntityPlayer player, ItemStack stack) {
        return true;
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return "item.villagertradesbackport.banner." + BannerData.getColorName(BannerData.getBaseColor(stack));
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        if (BannerData.isOminousBanner(stack)) {
            return EnumChatFormatting.GOLD
                + StatCollector.translateToLocal("item.villagertradesbackport.banner.ominous.name");
        }
        return super.getItemStackDisplayName(stack);
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return BannerData.isOminousBanner(stack) ? EnumRarity.uncommon : EnumRarity.common;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        if (BannerData.isOminousBanner(stack)) {
            return;
        }
        List<BannerData.Layer> layers = BannerData.getLayers(stack);
        for (int i = 0; i < Math.min(BannerData.MAX_LAYERS, layers.size()); ++i) {
            BannerData.Layer layer = layers.get(i);
            tooltip.add(
                EnumChatFormatting.GRAY + StatCollector.translateToLocal(
                    "item.villagertradesbackport.banner." + layer.pattern.getAssetName()
                        + "."
                        + BannerData.getColorName(layer.color)));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (int color = 0; color < 16; ++color) {
            list.add(new ItemStack(item, 1, color));
        }
        list.add(BannerData.createOminousBanner());
    }

    /** Banners are worn by raid captains; players may put them on their head as well. */
    @Override
    public boolean isValidArmor(ItemStack stack, int armorType, net.minecraft.entity.Entity entity) {
        return armorType == 0;
    }
}
