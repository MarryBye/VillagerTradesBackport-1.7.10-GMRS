package com.marrybye.villagertradesbackport.common.ai;

import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;

import com.marrybye.villagertradesbackport.common.entity.EntityRaider;
import com.marrybye.villagertradesbackport.common.entity.RaiderData;

/** Patrols first stare at their target and only attack once it comes close, see 26.4 Raider.HoldGroundAttackGoal. */
public class EntityAIHoldGround extends EntityAIBase {

    private final EntityRaider raider;
    private final float hostileRadiusSq;

    public EntityAIHoldGround(EntityRaider raider, float hostileRadius) {
        this.raider = raider;
        this.hostileRadiusSq = hostileRadius * hostileRadius;
        this.setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        return this.raider.getAttackTarget() != null && RaiderData.isPatrolling(this.raider)
            && !this.raider.isAggressive()
            && !(this.raider.getAITarget() instanceof EntityPlayer)
            && RaiderData.getRaid(this.raider) == null;
    }

    @Override
    public void startExecuting() {
        this.raider.getNavigator()
            .clearPathEntity();
        for (EntityRaider other : this.getCompanions()) {
            other.setAttackTarget(this.raider.getAttackTarget());
        }
    }

    @Override
    public void resetTask() {
        EntityLivingBase target = this.raider.getAttackTarget();
        if (target == null) {
            return;
        }
        for (EntityRaider other : this.getCompanions()) {
            other.setAttackTarget(target);
            other.setAggressive(true);
        }
        this.raider.setAggressive(true);
    }

    @Override
    public void updateTask() {
        EntityLivingBase target = this.raider.getAttackTarget();
        if (target == null) {
            return;
        }
        if (this.raider.getDistanceSqToEntity(target) <= this.hostileRadiusSq) {
            this.raider.setAggressive(true);
            return;
        }
        this.raider.getLookHelper()
            .setLookPositionWithEntity(target, 30.0F, 30.0F);
        if (this.raider.getRNG()
            .nextInt(50) == 0) {
            this.raider.playLivingSound();
        }
    }

    @SuppressWarnings("unchecked")
    private List<EntityRaider> getCompanions() {
        return this.raider.worldObj
            .getEntitiesWithinAABB(EntityRaider.class, this.raider.boundingBox.expand(8.0D, 8.0D, 8.0D));
    }
}
