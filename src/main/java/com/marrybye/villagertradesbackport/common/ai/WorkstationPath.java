package com.marrybye.villagertradesbackport.common.ai;

import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.Vec3;

/** Walking to a workstation that is out of reach for one path: paths of 1.7.10 end 16 blocks from the target. */
final class WorkstationPath {

    private static final double RANGE_SQ = 14.0D * 14.0D;
    private static final double SPEED = 0.6D;

    private WorkstationPath() {}

    static boolean isInRange(EntityVillager villager, int x, int y, int z) {
        return villager.getDistanceSq(x + 0.5D, y + 0.5D, z + 0.5D) <= RANGE_SQ;
    }

    /** @return whether the villager is far away and started the next leg of its way */
    static boolean moveCloser(EntityVillager villager, int x, int y, int z) {
        if (isInRange(villager, x, y, z)) {
            return false;
        }
        Vec3 step = RandomPositionGenerator
            .findRandomTargetBlockTowards(villager, 12, 6, Vec3.createVectorHelper(x + 0.5D, y, z + 0.5D));
        return step != null && villager.getNavigator()
            .tryMoveToXYZ(step.xCoord, step.yCoord, step.zCoord, SPEED);
    }
}
