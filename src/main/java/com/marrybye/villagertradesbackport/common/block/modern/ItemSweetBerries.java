package com.marrybye.villagertradesbackport.common.block.modern;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** Berries that can be eaten or planted. */
public class ItemSweetBerries extends ItemFood {

    private final Block bush;

    ItemSweetBerries(Block bush) {
        super(2, 0.1F, false);
        this.bush = bush;
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        if (side != 1 || !player.canPlayerEdit(x, y + 1, z, side, stack)
            || !world.isAirBlock(x, y + 1, z)
            || !this.bush.canPlaceBlockAt(world, x, y + 1, z)) {
            return false;
        }
        world.setBlock(x, y + 1, z, this.bush, 0, 3);
        world.playSoundEffect(
            x + 0.5D,
            y + 1.5D,
            z + 0.5D,
            this.bush.stepSound.func_150496_b(),
            1.0F,
            this.bush.stepSound.getPitch() * 0.8F);
        --stack.stackSize;
        return true;
    }
}
