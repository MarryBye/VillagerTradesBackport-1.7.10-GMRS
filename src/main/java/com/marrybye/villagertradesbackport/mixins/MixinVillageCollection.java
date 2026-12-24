package com.marrybye.villagertradesbackport.mixins;

import net.minecraft.village.VillageCollection;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.villagertradesbackport.common.block.WoodenBlocks;

/** Villages are founded around doors of all woods. */
@Mixin(VillageCollection.class)
public abstract class MixinVillageCollection {

    @Shadow
    private World worldObj;

    @Inject(method = "isWoodenDoorAt", at = @At("HEAD"), cancellable = true)
    private void villagertradesbackport$acceptAllWoods(int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(WoodenBlocks.isWoodenDoor(this.worldObj.getBlock(x, y, z)));
    }
}
