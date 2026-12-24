package com.marrybye.villagertradesbackport.mixins;

import net.minecraft.block.Block;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.marrybye.villagertradesbackport.common.block.WoodenBlocks;

/** Lets creatures walk through doors of all woods. */
@Mixin(PathFinder.class)
public abstract class MixinPathFinder {

    @Redirect(
        method = "func_82565_a",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;getBlock(III)Lnet/minecraft/block/Block;",
            ordinal = 0))
    private static Block villagertradesbackport$normalizeWood(World world, int x, int y, int z) {
        return WoodenBlocks.toVanilla(world.getBlock(x, y, z));
    }
}
