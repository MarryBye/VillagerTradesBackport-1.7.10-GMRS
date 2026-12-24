package com.marrybye.villagertradesbackport.common.block.modern;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;
import com.marrybye.villagertradesbackport.common.item.ModCreativeTab;

/** Places both halves of a bed. */
public class ItemModernBed extends Item {

    private final BlockModernBed bed;

    ItemModernBed(BlockModernBed bed) {
        this.bed = bed;
        this.setMaxStackSize(1);
        this.setUnlocalizedName(VillagerTradesBackport.MODID + "." + bed.getName());
        // The renderer draws the block instead.
        this.setTextureName("bed");
        this.setCreativeTab(ModCreativeTab.INSTANCE);
    }

    public BlockModernBed getBed() {
        return this.bed;
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        if (world.isRemote) {
            return true;
        }
        if (side != 1) {
            return false;
        }
        ++y;
        int direction = MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
        int headX = x + Direction.offsetX[direction];
        int headZ = z + Direction.offsetZ[direction];
        if (!canPlace(stack, player, world, x, y, z) || !canPlace(stack, player, world, headX, y, headZ)) {
            return false;
        }
        world.setBlock(x, y, z, this.bed, direction, 3);
        if (world.getBlock(x, y, z) == this.bed) {
            world.setBlock(headX, y, headZ, this.bed, direction | 8, 3);
        }
        Block.SoundType sound = this.bed.stepSound;
        world.playSoundEffect(
            x + 0.5D,
            y + 0.5D,
            z + 0.5D,
            sound.func_150496_b(),
            (sound.getVolume() + 1.0F) / 2.0F,
            sound.getPitch() * 0.8F);
        --stack.stackSize;
        return true;
    }

    private static boolean canPlace(ItemStack stack, EntityPlayer player, World world, int x, int y, int z) {
        return player.canPlayerEdit(x, y, z, 1, stack) && world.isAirBlock(x, y, z)
            && World.doesBlockHaveSolidTopSurface(world, x, y - 1, z);
    }
}
