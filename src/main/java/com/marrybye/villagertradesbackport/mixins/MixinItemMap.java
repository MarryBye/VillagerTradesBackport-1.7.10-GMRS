package com.marrybye.villagertradesbackport.mixins;

import net.minecraft.entity.Entity;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.villagertradesbackport.common.container.ContainerCartographyTable;

@Mixin(ItemMap.class)
public abstract class MixinItemMap {

    @Inject(method = "onUpdate", at = @At("HEAD"), cancellable = true)
    private void villagertrades$onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean isSelected,
        CallbackInfo ci) {
        if (ContainerCartographyTable.isLockedMap(stack)) {
            ci.cancel();
        }
    }
}
