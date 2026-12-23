package com.marrybye.villagertradesbackport.common.ai;

import java.util.List;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

import com.marrybye.villagertradesbackport.common.entity.EntityRaider;
import com.marrybye.villagertradesbackport.common.entity.RaiderData;
import com.marrybye.villagertradesbackport.common.raid.Raid;
import com.marrybye.villagertradesbackport.common.raid.RaidManager;
import com.marrybye.villagertradesbackport.common.raid.VillageLocator;

/** Walks to the raided village and recruits raiders met on the way, see 26.4 PathfindToRaidGoal. */
public class EntityAIRaidMove extends EntityAIBase {

    private final EntityCreature mob;
    private int recruitTick;

    public EntityAIRaidMove(EntityCreature mob) {
        this.mob = mob;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        return this.mob.getAttackTarget() == null && !this.mob.isRiding() && this.isOutsideVillage();
    }

    @Override
    public boolean continueExecuting() {
        return this.isOutsideVillage();
    }

    private boolean isOutsideVillage() {
        return RaiderData.hasActiveRaid(this.mob) && !VillageLocator.isVillage(
            this.mob.worldObj,
            MathHelper.floor_double(this.mob.posX),
            MathHelper.floor_double(this.mob.posY),
            MathHelper.floor_double(this.mob.posZ));
    }

    @Override
    public void updateTask() {
        Raid raid = RaiderData.getRaid(this.mob);
        if (raid == null) {
            return;
        }
        if (this.mob.ticksExisted > this.recruitTick) {
            this.recruitTick = this.mob.ticksExisted + 20;
            this.recruitNearby(raid);
        }
        if (this.mob.getNavigator()
            .noPath()) {
            Vec3 step = RandomPositionGenerator.findRandomTargetBlockTowards(
                this.mob,
                15,
                4,
                Vec3.createVectorHelper(raid.centerX + 0.5D, raid.centerY, raid.centerZ + 0.5D));
            if (step != null) {
                this.mob.getNavigator()
                    .tryMoveToXYZ(step.xCoord, step.yCoord, step.zCoord, 1.0D);
            }
        }
    }

    private void recruitNearby(Raid raid) {
        RaidManager manager = RaidManager.get(this.mob.worldObj);
        @SuppressWarnings("unchecked")
        List<EntityRaider> nearby = this.mob.worldObj
            .getEntitiesWithinAABB(EntityRaider.class, this.mob.boundingBox.expand(16.0D, 16.0D, 16.0D));
        for (EntityRaider raider : nearby) {
            if (raider.isEntityAlive() && RaiderData.getRaid(raider) == null) {
                manager.joinRaid(raid, raider, raid.groupsSpawned);
            }
        }
    }
}
