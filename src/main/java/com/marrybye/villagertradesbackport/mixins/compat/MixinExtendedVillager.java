package com.marrybye.villagertradesbackport.mixins.compat;

import net.minecraft.entity.passive.EntityVillager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.villagertradesbackport.common.data.VillagerDataIEEP;
import com.marrybye.villagertradesbackport.common.trade.VillagerProfession;
import com.marrybye.villagertradesbackport.common.trade.VillagerTradeManager;

import astrotibs.villagenames.ieep.ExtendedVillager;

/**
 * Reads profession, career and level from our own IEEP on the server so Village Names never falls back to the old
 * profession 6 hack or stale entity data. Client values continue to be driven by the VN skin sync packet.
 */
@Mixin(value = ExtendedVillager.class, remap = false)
public abstract class MixinExtendedVillager {

    @Shadow
    private EntityVillager villager;

    @Inject(method = "getProfession", at = @At("HEAD"), cancellable = true)
    public void onGetProfession(CallbackInfoReturnable<Integer> cir) {
        if (this.villager == null || this.villager.worldObj == null || this.villager.worldObj.isRemote) {
            return;
        }
        if (VillagerTradeManager.isCustomizableVillager(this.villager)) {
            cir.setReturnValue(this.villager.getProfession());
        }
    }

    @Inject(method = "getCareer", at = @At("HEAD"), cancellable = true)
    public void onGetCareer(CallbackInfoReturnable<Integer> cir) {
        if (this.villager == null || this.villager.worldObj == null || this.villager.worldObj.isRemote) {
            return;
        }
        if (VillagerTradeManager.isCustomizableVillager(this.villager)) {
            VillagerProfession profession = VillagerTradeManager.getData(this.villager)
                .getProfession();
            cir.setReturnValue(
                profession.isRealProfession() || profession == VillagerProfession.NITWIT ? profession.getCareerId()
                    : 0);
        }
    }

    @Inject(method = "getProfessionLevel", at = @At("HEAD"), cancellable = true)
    public void onGetProfessionLevel(CallbackInfoReturnable<Integer> cir) {
        if (this.villager == null || this.villager.worldObj == null || this.villager.worldObj.isRemote) {
            return;
        }
        if (VillagerTradeManager.isCustomizableVillager(this.villager)) {
            VillagerDataIEEP data = VillagerTradeManager.getData(this.villager);
            cir.setReturnValue(
                data.getProfession()
                    .isRealProfession() ? data.getLevel() : 0);
        }
    }

    @Inject(method = "determineProfessionLevel", at = @At("HEAD"), cancellable = true)
    private static void onDetermineProfessionLevel(EntityVillager villager, CallbackInfoReturnable<Integer> cir) {
        if (villager == null || villager.worldObj == null || villager.worldObj.isRemote) {
            return;
        }
        if (VillagerTradeManager.isCustomizableVillager(villager)) {
            VillagerDataIEEP data = VillagerTradeManager.getData(villager);
            cir.setReturnValue(
                data.getProfession()
                    .isRealProfession() ? data.getLevel() : 0);
        }
    }
}
