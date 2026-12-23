package com.marrybye.villagertradesbackport.common.ai;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.util.Vec3;

import com.marrybye.villagertradesbackport.common.entity.RaiderData;
import com.marrybye.villagertradesbackport.common.raid.VillageLocator;

/** Goes from house to house while no enemy is in sight, see 26.4 Raider.RaiderMoveThroughVillageGoal. */
public class EntityAIRaidSearchVillage extends EntityAIBase {

    private final EntityCreature mob;
    private final double speed;
    private final Deque<int[]> visited = new ArrayDeque<int[]>();
    private int[] goal;
    private int nextSearch;
    private boolean stuck;

    public EntityAIRaidSearchVillage(EntityCreature mob, double speed) {
        this.mob = mob;
        this.speed = speed;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        if (this.mob.getAttackTarget() != null || this.mob.isRiding()
            || this.mob.ticksExisted < this.nextSearch
            || !RaiderData.hasActiveRaid(this.mob)) {
            return false;
        }
        this.nextSearch = this.mob.ticksExisted + 20;
        List<int[]> houses = VillageLocator.findHouses(this.mob.worldObj, this.mob.posX, this.mob.posY, this.mob.posZ);
        houses.removeIf(this::wasVisited);
        if (houses.isEmpty()) {
            this.visited.clear();
            return false;
        }
        this.goal = houses.get(
            this.mob.getRNG()
                .nextInt(houses.size()));
        return true;
    }

    private boolean wasVisited(int[] house) {
        for (int[] old : this.visited) {
            if (Arrays.equals(old, house)) {
                return true;
            }
        }
        return false;
    }

    private boolean isCloseTo(double distance) {
        return this.mob.getDistanceSq(this.goal[0] + 0.5D, this.goal[1], this.goal[2] + 0.5D) < distance * distance;
    }

    @Override
    public void startExecuting() {
        this.stuck = false;
        this.mob.getNavigator()
            .tryMoveToXYZ(this.goal[0] + 0.5D, this.goal[1], this.goal[2] + 0.5D, this.speed);
    }

    @Override
    public boolean continueExecuting() {
        return this.mob.getAttackTarget() == null && !this.stuck
            && !this.isCloseTo(this.mob.width + 1.0D)
            && RaiderData.hasActiveRaid(this.mob);
    }

    @Override
    public void resetTask() {
        if (this.stuck || this.isCloseTo(this.mob.width + 1.0D)) {
            this.visited.add(this.goal);
            if (this.visited.size() > 2) {
                this.visited.removeFirst();
            }
        }
    }

    @Override
    public void updateTask() {
        if (!this.mob.getNavigator()
            .noPath()) {
            return;
        }
        Vec3 target = Vec3.createVectorHelper(this.goal[0] + 0.5D, this.goal[1], this.goal[2] + 0.5D);
        Vec3 step = RandomPositionGenerator.findRandomTargetBlockTowards(this.mob, 16, 7, target);
        if (step == null || !this.mob.getNavigator()
            .tryMoveToXYZ(step.xCoord, step.yCoord, step.zCoord, this.speed)) {
            this.stuck = true;
        }
    }
}
