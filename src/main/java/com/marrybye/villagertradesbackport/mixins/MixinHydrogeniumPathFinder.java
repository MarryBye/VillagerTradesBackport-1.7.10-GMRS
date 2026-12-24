package com.marrybye.villagertradesbackport.mixins;

import net.minecraft.block.Block;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.marrybye.villagertradesbackport.common.block.WoodenBlocks;

/** Hydrogenium replaces the method that {@link MixinPathFinder} changes. */
@Pseudo
@Mixin(targets = "com.marrybye.hydrogenium.common.ai.PathFinderHelper", remap = false)
public abstract class MixinHydrogeniumPathFinder {

    @Redirect(
        method = "getVerticalOffset",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;getBlock(III)Lnet/minecraft/block/Block;",
            ordinal = 0,
            remap = true),
        require = 0)
    private static Block villagertradesbackport$normalizeWood(World world, int x, int y, int z) {
        return WoodenBlocks.toVanilla(world.getBlock(x, y, z));
    }
}
