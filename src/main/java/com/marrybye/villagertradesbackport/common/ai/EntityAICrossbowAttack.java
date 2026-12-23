package com.marrybye.villagertradesbackport.common.ai;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;

import com.marrybye.villagertradesbackport.common.entity.EntityPillager;
import com.marrybye.villagertradesbackport.common.item.CrossbowShooting;
import com.marrybye.villagertradesbackport.common.item.ModItems;

/** Port of 26.4 RangedCrossbowAttackGoal: approach, draw, wait 1-2 seconds, shoot. */
public class EntityAICrossbowAttack extends EntityAIBase {

    private enum State {
        UNCHARGED,
        CHARGING,
        CHARGED,
        READY
    }

    private final EntityPillager mob;
    private final double speed;
    private final float radiusSq;
    private State state = State.UNCHARGED;
    private int seeTime;
    private int attackDelay;
    private int pathDelay;
    private int drawTicks;

    public EntityAICrossbowAttack(EntityPillager mob, double speed, float radius) {
        this.mob = mob;
        this.speed = speed;
        this.radiusSq = radius * radius;
        this.setMutexBits(3);
    }

    private boolean hasValidTarget() {
        EntityLivingBase target = this.mob.getAttackTarget();
        return target != null && target.isEntityAlive();
    }

    @Override
    public boolean shouldExecute() {
        return this.hasValidTarget() && ModItems.isCrossbow(this.mob.getHeldItem());
    }

    @Override
    public void startExecuting() {
        this.mob.setAggressive(true);
        this.state = CrossbowShooting.isCharged(this.mob.getHeldItem()) ? State.READY : State.UNCHARGED;
    }

    @Override
    public void resetTask() {
        this.mob.setAggressive(false);
        this.mob.setAttackTarget(null);
        this.mob.setChargingCrossbow(false);
        this.seeTime = 0;
        this.attackDelay = 0;
        this.state = State.UNCHARGED;
    }

    @Override
    public void updateTask() {
        EntityLivingBase target = this.mob.getAttackTarget();
        if (target == null) {
            return;
        }
        boolean canSee = this.mob.getEntitySenses()
            .canSee(target);
        if (canSee != this.seeTime > 0) {
            this.seeTime = 0;
        }
        this.seeTime += canSee ? 1 : -1;

        boolean mustMove = (this.mob.getDistanceSqToEntity(target) > this.radiusSq || this.seeTime < 5)
            && this.attackDelay == 0;
        if (mustMove) {
            if (--this.pathDelay <= 0) {
                this.mob.getNavigator()
                    .tryMoveToEntityLiving(target, this.state == State.UNCHARGED ? this.speed : this.speed * 0.5D);
                this.pathDelay = 20 + this.mob.getRNG()
                    .nextInt(21);
            }
        } else {
            this.pathDelay = 0;
            this.mob.getNavigator()
                .clearPathEntity();
        }
        this.mob.getLookHelper()
            .setLookPositionWithEntity(target, 30.0F, 30.0F);

        switch (this.state) {
            case UNCHARGED:
                if (!mustMove) {
                    this.state = State.CHARGING;
                    this.drawTicks = 0;
                    this.mob.setChargingCrossbow(true);
                }
                break;
            case CHARGING:
                int duration = CrossbowShooting.getChargeDuration(this.mob.getHeldItem());
                CrossbowShooting.playDrawSounds(this.mob, this.mob.getHeldItem(), ++this.drawTicks, duration);
                if (this.drawTicks >= duration) {
                    CrossbowShooting.setCharged(this.mob.getHeldItem(), true);
                    CrossbowShooting.playLoadedSound(this.mob);
                    this.state = State.CHARGED;
                    this.attackDelay = 20 + this.mob.getRNG()
                        .nextInt(20);
                    this.mob.setChargingCrossbow(false);
                }
                break;
            case CHARGED:
                if (--this.attackDelay <= 0) {
                    this.attackDelay = 0;
                    this.state = State.READY;
                }
                break;
            default:
                if (canSee) {
                    this.mob.attackEntityWithRangedAttack(target, 1.0F);
                    this.state = State.UNCHARGED;
                }
                break;
        }
    }
}
