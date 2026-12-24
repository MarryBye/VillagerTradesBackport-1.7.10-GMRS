package com.marrybye.villagertradesbackport.common.block.modern;

import net.minecraft.block.Block;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/** Trapdoor of a wood other than oak. Like all trapdoors of 26.4 it needs no block to hold on to. */
public class BlockModernTrapdoor extends BlockTrapDoor {

    /** Metadata by the direction the player looks to. */
    private static final int[] FACING = { 0, 3, 1, 2 };
    private static final int PLACED_ON_FLOOR_OR_CEILING = 4;

    BlockModernTrapdoor(String wood) {
        super(Material.wood);
        this.setHardness(3.0F);
        this.setStepSound(soundTypeWood);
        this.disableStats();
        ModernBlocks.setup(this, wood + "_trapdoor");
    }

    @Override
    public boolean canPlaceBlockOnSide(World world, int x, int y, int z, int side) {
        return true;
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
        // The direction follows in onBlockPlacedBy, open trapdoors are never placed.
        return side == 0 ? PLACED_ON_FLOOR_OR_CEILING | 8
            : side == 1 ? PLACED_ON_FLOOR_OR_CEILING
                : super.onBlockPlaced(world, x, y, z, side, hitX, hitY, hitZ, meta);
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        int meta = world.getBlockMetadata(x, y, z);
        if ((meta & PLACED_ON_FLOOR_OR_CEILING) != 0) {
            int direction = MathHelper.floor_double(placer.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
            meta = meta & 8 | FACING[direction];
        }
        world.setBlockMetadataWithNotify(x, y, z, world.isBlockIndirectlyGettingPowered(x, y, z) ? meta | 4 : meta, 2);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (!world.isRemote) {
            boolean powered = world.isBlockIndirectlyGettingPowered(x, y, z);
            if (powered || neighbor.canProvidePower()) {
                this.func_150120_a(world, x, y, z, powered);
            }
        }
    }
}
