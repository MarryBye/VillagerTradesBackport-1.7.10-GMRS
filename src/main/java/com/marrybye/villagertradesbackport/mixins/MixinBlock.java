package com.marrybye.villagertradesbackport.mixins;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;
import com.marrybye.villagertradesbackport.common.block.ModBlocks;

/** Gives the decorative workstations of Et Futurum Requiem the screens of this mod when they replace its blocks. */
@Mixin(Block.class)
public abstract class MixinBlock {

    @Inject(method = "onBlockActivated", at = @At("HEAD"), cancellable = true)
    private void villagertradesbackport$openStation(World world, int x, int y, int z, EntityPlayer player, int side,
        float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
        int gui = ModBlocks.getReplacedStationGui((Block) (Object) this);
        if (gui == 0) {
            return;
        }
        if (!world.isRemote) {
            player.openGui(VillagerTradesBackport.instance, gui, world, x, y, z);
        }
        cir.setReturnValue(true);
    }
}
