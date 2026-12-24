package com.marrybye.villagertradesbackport.mixins;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.structure.MapGenStructure;
import net.minecraft.world.gen.structure.MapGenVillage;
import net.minecraft.world.gen.structure.StructureStart;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.villagertradesbackport.Config;
import com.marrybye.villagertradesbackport.common.world.ModernVillage;

/**
 * Replaces the villages of every chunk generator, also of flat worlds and of generators that do not offer their
 * structures to the events of Forge.
 */
@Mixin(MapGenVillage.class)
public abstract class MixinMapGenVillage extends MapGenStructure {

    /**
     * Modern villages follow the ground, so they need the terrain of other chunks. They are planned when a chunk is
     * decorated and not while it is generated.
     */
    @Override
    public void func_151539_a(IChunkProvider provider, World world, int chunkX, int chunkZ, Block[] blocks) {
        if (!Config.enableModernVillages) {
            super.func_151539_a(provider, world, chunkX, chunkZ, blocks);
        }
    }

    @Override
    public boolean generateStructuresInChunk(World world, Random random, int chunkX, int chunkZ) {
        if (Config.enableModernVillages) {
            // Terrain generated for the plan uses the same random numbers.
            long seed = random.nextLong();
            super.func_151539_a(null, world, chunkX, chunkZ, null);
            random.setSeed(seed);
        }
        return super.generateStructuresInChunk(world, random, chunkX, chunkZ);
    }

    @Inject(method = "getStructureStart", at = @At("HEAD"), cancellable = true)
    private void villagertrades$createModernVillage(int chunkX, int chunkZ,
        CallbackInfoReturnable<StructureStart> cir) {
        if (Config.enableModernVillages) {
            cir.setReturnValue(new ModernVillage(this.worldObj, this.rand, chunkX, chunkZ));
        }
    }
}
