package com.marrybye.villagertradesbackport.common.ai;

import java.util.List;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAITarget;

import com.marrybye.villagertradesbackport.common.entity.EntityRaider;
import com.marrybye.villagertradesbackport.common.entity.RaiderData;

/** Fights back and calls every raider nearby, but ignores hits from other raiders. */
public class EntityAIRaiderHurtByTarget extends EntityAITarget {

    private int lastRevengeTime;

    public EntityAIRaiderHurtByTarget(EntityCreature mob) {
        super(mob, false);
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        EntityLivingBase attacker = this.taskOwner.getAITarget();
        return this.taskOwner.func_142015_aE() != this.lastRevengeTime && !RaiderData.isIllagerFriend(attacker)
            && this.isSuitableTarget(attacker, false);
    }

    @Override
    public void startExecuting() {
        EntityLivingBase attacker = this.taskOwner.getAITarget();
        this.taskOwner.setAttackTarget(attacker);
        this.lastRevengeTime = this.taskOwner.func_142015_aE();
        double range = this.getTargetDistance();
        @SuppressWarnings("unchecked")
        List<EntityRaider> helpers = this.taskOwner.worldObj
            .getEntitiesWithinAABB(EntityRaider.class, this.taskOwner.boundingBox.expand(range, 10.0D, range));
        for (EntityRaider helper : helpers) {
            if (helper != this.taskOwner && helper.getAttackTarget() == null && !helper.isOnSameTeam(attacker)) {
                helper.setAttackTarget(attacker);
            }
        }
        super.startExecuting();
    }
}
