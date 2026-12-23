package com.marrybye.villagertradesbackport.common.ai;

import java.util.List;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

import com.marrybye.villagertradesbackport.common.entity.EntityRaider;
import com.marrybye.villagertradesbackport.common.entity.RaiderData;

/** The captain walks towards a far away point and the patrol follows, see 26.4 LongDistancePatrolGoal. */
public class EntityAIPatrol extends EntityAIBase {

    private final EntityCreature mob;
    private final double speed;
    private final double leaderSpeed;
    private long cooldownUntil = -1L;

    public EntityAIPatrol(EntityCreature mob, double speed, double leaderSpeed) {
        this.mob = mob;
        this.speed = speed;
        this.leaderSpeed = leaderSpeed;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        return RaiderData.isPatrolling(this.mob) && this.mob.getAttackTarget() == null
            && !this.mob.isRiding()
            && RaiderData.getPatrolTarget(this.mob) != null
            && this.mob.worldObj.getTotalWorldTime() >= this.cooldownUntil;
    }

    @Override
    public void updateTask() {
        if (!this.mob.getNavigator()
            .noPath()) {
            return;
        }
        boolean leader = RaiderData.isLeader(this.mob);
        List<EntityRaider> companions = this.findCompanions();
        if (companions.isEmpty()) {
            RaiderData.setPatrolling(this.mob, false);
            return;
        }
        int[] target = RaiderData.getPatrolTarget(this.mob);
        double dx = target[0] + 0.5D - this.mob.posX;
        double dz = target[2] + 0.5D - this.mob.posZ;
        if (leader && dx * dx + dz * dz < 100.0D) {
            RaiderData.findPatrolTarget(this.mob);
            return;
        }
        // Walk in a slight arc around the straight line instead of directly at the target.
        Vec3 offset = Vec3.createVectorHelper(-dx, 0.0D, -dz);
        offset.rotateAroundY(90.0F);
        double wantedX = offset.xCoord * 0.4D + dx;
        double wantedZ = offset.zCoord * 0.4D + dz;
        double length = Math.max(1.0E-4D, Math.sqrt(wantedX * wantedX + wantedZ * wantedZ));
        int x = MathHelper.floor_double(this.mob.posX + wantedX / length * 10.0D);
        int z = MathHelper.floor_double(this.mob.posZ + wantedZ / length * 10.0D);
        int y = this.mob.worldObj.getHeightValue(x, z);
        if (!this.mob.getNavigator()
            .tryMoveToXYZ(x + 0.5D, y, z + 0.5D, leader ? this.leaderSpeed : this.speed)) {
            this.moveRandomly();
            this.cooldownUntil = this.mob.worldObj.getTotalWorldTime() + 200L;
        } else if (leader) {
            for (EntityRaider companion : companions) {
                RaiderData.setPatrolTarget(companion, x, y, z);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private List<EntityRaider> findCompanions() {
        return this.mob.worldObj.selectEntitiesWithinAABB(
            EntityRaider.class,
            this.mob.boundingBox.expand(16.0D, 16.0D, 16.0D),
            entity -> entity != this.mob && !RaiderData.hasActiveRaid(entity));
    }

    private void moveRandomly() {
        int x = MathHelper.floor_double(this.mob.posX) - 8
            + this.mob.getRNG()
                .nextInt(16);
        int z = MathHelper.floor_double(this.mob.posZ) - 8
            + this.mob.getRNG()
                .nextInt(16);
        this.mob.getNavigator()
            .tryMoveToXYZ(x + 0.5D, this.mob.worldObj.getHeightValue(x, z), z + 0.5D, this.speed);
    }
}
