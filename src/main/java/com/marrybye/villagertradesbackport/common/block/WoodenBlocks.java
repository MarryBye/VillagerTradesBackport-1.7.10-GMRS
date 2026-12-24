package com.marrybye.villagertradesbackport.common.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.BlockWall;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;

/** 1.7.10 compares doors, gates and trapdoors with its own oak ones. This makes those of other woods equal to them. */
public final class WoodenBlocks {

    private WoodenBlocks() {}

    public static boolean isWoodenDoor(Block block) {
        return block instanceof BlockDoor && block.getMaterial() == Material.wood;
    }

    /** The block of 1.7.10 that behaves like the given one for walking creatures. */
    public static Block toVanilla(Block block) {
        if (isWoodenDoor(block)) {
            return Blocks.wooden_door;
        }
        if (block instanceof BlockFenceGate) {
            return Blocks.fence_gate;
        }
        return block instanceof BlockTrapDoor && block.getMaterial() == Material.wood ? Blocks.trapdoor : block;
    }

    /** Fences connect to gates and to fences of the same material. */
    public static boolean connectsToFence(Block fence, Block neighbor) {
        return neighbor instanceof BlockFenceGate
            || neighbor instanceof BlockFence && neighbor.getMaterial() == fence.getMaterial();
    }

    /** Walls connect to gates and to other walls. */
    public static boolean connectsToWall(Block neighbor) {
        return neighbor instanceof BlockFenceGate || neighbor instanceof BlockWall;
    }
}
