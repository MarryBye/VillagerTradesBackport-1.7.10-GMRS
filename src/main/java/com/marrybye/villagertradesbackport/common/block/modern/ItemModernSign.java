package com.marrybye.villagertradesbackport.common.block.modern;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.Facing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;
import com.marrybye.villagertradesbackport.common.item.ModCreativeTab;

/** Places a sign on the ground or on a wall. */
public class ItemModernSign extends Item {

    private final Block standing;
    private final Block wall;

    ItemModernSign(String wood, Block standing, Block wall) {
        this.standing = standing;
        this.wall = wall;
        this.setMaxStackSize(16);
        this.setUnlocalizedName(VillagerTradesBackport.MODID + "." + wood + "_sign");
        this.setTextureName(VillagerTradesBackport.MODID + ":" + wood + "_sign");
        this.setCreativeTab(ModCreativeTab.INSTANCE);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        if (side == 0 || !world.getBlock(x, y, z)
            .getMaterial()
            .isSolid()) {
            return false;
        }
        x += Facing.offsetsXForSide[side];
        y += Facing.offsetsYForSide[side];
        z += Facing.offsetsZForSide[side];
        if (!player.canPlayerEdit(x, y, z, side, stack) || !this.standing.canPlaceBlockAt(world, x, y, z)) {
            return false;
        }
        if (world.isRemote) {
            return true;
        }
        if (side == 1) {
            int rotation = MathHelper.floor_double((player.rotationYaw + 180.0F) * 16.0F / 360.0F + 0.5D) & 15;
            world.setBlock(x, y, z, this.standing, rotation, 3);
        } else {
            world.setBlock(x, y, z, this.wall, side, 3);
        }
        --stack.stackSize;
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntitySign) {
            player.func_146100_a(tile);
        }
        return true;
    }
}
