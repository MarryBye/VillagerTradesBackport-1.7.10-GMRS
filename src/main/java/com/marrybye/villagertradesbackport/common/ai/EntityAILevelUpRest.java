package com.marrybye.villagertradesbackport.common.ai;

import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.passive.EntityVillager;

import com.marrybye.villagertradesbackport.common.raid.VillageRaids;
import com.marrybye.villagertradesbackport.common.trade.VillagerTradeManager;

/**
 * Keeps a villager standing still and out of its normal work/wander routines while the level-up regeneration effect
 * is active. Afterwards the villager becomes available again with its new offers.
 */
public class EntityAILevelUpRest extends EntityAIBase {

    private final EntityVillager villager;

    public EntityAILevelUpRest(EntityVillager villager) {
        this.villager = villager;
        this.setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        if (this.villager == null || this.villager.worldObj == null || this.villager.worldObj.isRemote) {
            return false;
        }
        return VillagerTradeManager.isTradeLocked(this.villager) && !VillageRaids.isUnderRaid(this.villager)
            && VillagerTradeManager.isCustomizableVillager(this.villager);
    }

    @Override
    public boolean continueExecuting() {
        return this.shouldExecute();
    }

    @Override
    public void startExecuting() {
        this.holdStill();
    }

    @Override
    public void updateTask() {
        this.holdStill();
    }

    @Override
    public void resetTask() {
        if (this.villager.getNavigator() != null) {
            this.villager.getNavigator()
                .clearPathEntity();
        }
    }

    private void holdStill() {
        if (this.villager.getNavigator() != null) {
            this.villager.getNavigator()
                .clearPathEntity();
        }
        this.villager.moveForward = 0.0F;
        this.villager.moveStrafing = 0.0F;
        this.villager.motionX = 0.0D;
        this.villager.motionZ = 0.0D;
    }

    @Override
    public boolean isInterruptible() {
        return false;
    }
}
