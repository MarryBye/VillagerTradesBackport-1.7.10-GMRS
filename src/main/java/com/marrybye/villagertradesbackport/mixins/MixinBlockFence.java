package com.marrybye.villagertradesbackport.mixins;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.villagertradesbackport.common.block.WoodenBlocks;

/** Connects fences and gates of different woods. */
@Mixin(BlockFence.class)
public abstract class MixinBlockFence {

    @Inject(method = "canConnectFenceTo", at = @At("HEAD"), cancellable = true)
    private void villagertradesbackport$connectAllWoods(IBlockAccess world, int x, int y, int z,
        CallbackInfoReturnable<Boolean> cir) {
        if (WoodenBlocks.connectsToFence((Block) (Object) this, world.getBlock(x, y, z))) {
            cir.setReturnValue(true);
        }
    }
}
