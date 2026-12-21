package com.marrybye.villagertradesbackport.mixins;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.villagertradesbackport.common.trade.VillagerTradeManager;

@Mixin(EntityZombie.class)
public abstract class MixinEntityZombie {

    @Unique
    private EntityVillager villagertrades$capturedVillager;

    @Inject(method = "onKillEntity", at = @At("HEAD"))
    private void villagertrades$beforeKill(EntityLivingBase target, CallbackInfo ci) {
        this.villagertrades$capturedVillager = null;
        EntityZombie self = (EntityZombie) (Object) this;
        if (self.worldObj != null && !self.worldObj.isRemote && target instanceof EntityVillager) {
            this.villagertrades$capturedVillager = (EntityVillager) target;
            VillagerTradeManager.onVillagerDeath((EntityVillager) target);
        }
    }

    @Redirect(
        method = "onKillEntity",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;spawnEntityInWorld(Lnet/minecraft/entity/Entity;)Z"))
    private boolean villagertrades$captureZombieSpawn(World world, Entity entity) {
        if (entity instanceof EntityZombie && this.villagertrades$capturedVillager != null) {
            VillagerTradeManager.captureVillagerForZombie((EntityZombie) entity, this.villagertrades$capturedVillager);
        }
        this.villagertrades$capturedVillager = null;
        return world.spawnEntityInWorld(entity);
    }

    @Inject(method = "interact", at = @At("HEAD"))
    private void villagertrades$storeCuringPlayer(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
        EntityZombie self = (EntityZombie) (Object) this;
        if (self.worldObj == null || self.worldObj.isRemote) {
            return;
        }
        ItemStack held = player.getCurrentEquippedItem();
        if (held != null && held.getItem() == Items.golden_apple
            && held.getItemDamage() == 0
            && self.isVillager()
            && self.isPotionActive(Potion.weakness)) {
            self.getEntityData()
                .setString(
                    "VTB_CuringPlayer",
                    player.getUniqueID()
                        .toString());
        }
    }

    @Redirect(
        method = "convertToVillager",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;spawnEntityInWorld(Lnet/minecraft/entity/Entity;)Z"))
    private boolean villagertrades$restoreVillagerOnCure(World world, Entity entity) {
        if (entity instanceof EntityVillager) {
            VillagerTradeManager.applyZombieSnapshotOnCure((EntityVillager) entity, (EntityZombie) (Object) this);
        }
        return world.spawnEntityInWorld(entity);
    }
}
