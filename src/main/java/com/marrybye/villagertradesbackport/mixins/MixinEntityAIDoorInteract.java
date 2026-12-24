package com.marrybye.villagertradesbackport.mixins;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIDoorInteract;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.villagertradesbackport.common.block.WoodenBlocks;

/** Lets creatures open doors of all woods. */
@Mixin(EntityAIDoorInteract.class)
public abstract class MixinEntityAIDoorInteract {

    @Shadow
    protected EntityLiving theEntity;

    @Inject(method = "func_151503_a", at = @At("HEAD"), cancellable = true)
    private void villagertradesbackport$acceptAllWoods(int x, int y, int z, CallbackInfoReturnable<BlockDoor> cir) {
        Block block = this.theEntity.worldObj.getBlock(x, y, z);
        cir.setReturnValue(WoodenBlocks.isWoodenDoor(block) ? (BlockDoor) block : null);
    }
}
