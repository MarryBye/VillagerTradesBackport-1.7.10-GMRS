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

    /** Locked maps stop drawing, but still register their holder so that the contents reach the client. */
    @Inject(
        method = "onUpdate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/item/ItemMap;updateMapData(Lnet/minecraft/world/World;Lnet/minecraft/entity/Entity;Lnet/minecraft/world/storage/MapData;)V"),
        cancellable = true)
    private void villagertrades$onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean isSelected,
        CallbackInfo ci) {
        if (ContainerCartographyTable.isLockedMap(stack)) {
            ci.cancel();
        }
    }
}
