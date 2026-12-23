package com.marrybye.villagertradesbackport.mixins;

import net.minecraft.entity.EntityLiving;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityLiving.class)
public interface AccessorEntityLiving {

    @Accessor("persistenceRequired")
    void setPersistenceRequired(boolean persistenceRequired);
}
