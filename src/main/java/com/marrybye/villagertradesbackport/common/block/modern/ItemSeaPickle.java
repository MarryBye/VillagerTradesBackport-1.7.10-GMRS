package com.marrybye.villagertradesbackport.common.block.modern;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Facing;
import net.minecraft.world.World;

/** Adds sea pickles to those that are already there. */
public class ItemSeaPickle extends ItemBlock {

    public ItemSeaPickle(Block block) {
        super(block);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        return this.add(stack, player, world, x, y, z, side) || this.add(
            stack,
            player,
            world,
            x + Facing.offsetsXForSide[side],
            y + Facing.offsetsYForSide[side],
            z + Facing.offsetsZForSide[side],
            side) || super.onItemUse(stack, player, world, x, y, z, side, hitX, hitY, hitZ);
    }

    private boolean add(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side) {
        int meta = world.getBlockMetadata(x, y, z);
        if (world.getBlock(x, y, z) != this.field_150939_a || meta >= BlockSeaPickle.MOST
            || !player.canPlayerEdit(x, y, z, side, stack)) {
            return false;
        }
        world.setBlockMetadataWithNotify(x, y, z, meta + 1, 3);
        --stack.stackSize;
        return true;
    }

    /** The client asks this before it uses the item. */
    @Override
    public boolean func_150936_a(World world, int x, int y, int z, int side, EntityPlayer player, ItemStack stack) {
        return world.getBlock(x, y, z) == this.field_150939_a
            || super.func_150936_a(world, x, y, z, side, player, stack);
    }
}
