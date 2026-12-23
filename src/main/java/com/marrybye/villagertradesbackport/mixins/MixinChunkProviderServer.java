package com.marrybye.villagertradesbackport.mixins;

import java.util.List;

import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.ChunkProviderServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.villagertradesbackport.common.world.IllagerStructures;

@Mixin(ChunkProviderServer.class)
public abstract class MixinChunkProviderServer {

    @Shadow
    public WorldServer worldObj;

    /** Forge's PotentialSpawns event hands out the shared list of the biome, which must not be emptied. */
    @Inject(method = "getPossibleCreatures", at = @At("HEAD"), cancellable = true)
    private void villagertrades$outpostSpawns(EnumCreatureType type, int x, int y, int z,
        CallbackInfoReturnable<List<BiomeGenBase.SpawnListEntry>> cir) {
        if (type != EnumCreatureType.monster) {
            return;
        }
        List<BiomeGenBase.SpawnListEntry> spawns = IllagerStructures.getMonsterSpawns(this.worldObj, x, y, z);
        if (spawns != null) {
            cir.setReturnValue(spawns);
        }
    }
}
