package com.marrybye.villagertradesbackport.common.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;

import com.marrybye.villagertradesbackport.common.entity.EntityRaider;
import com.marrybye.villagertradesbackport.common.entity.RaiderData;
import com.marrybye.villagertradesbackport.common.raid.Raid;

/** Raiders cheer and jump after they destroyed the village. */
public class EntityAIRaidCelebrate extends EntityAIBase {

    private final EntityCreature mob;

    public EntityAIRaidCelebrate(EntityCreature mob) {
        this.mob = mob;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        if (this.mob.getAttackTarget() != null) {
            return false;
        }
        Raid raid = RaiderData.getRaid(this.mob);
        return raid != null && raid.isLoss();
    }

    @Override
    public void startExecuting() {
        this.setCelebrating(true);
    }

    @Override
    public void resetTask() {
        this.setCelebrating(false);
    }

    private void setCelebrating(boolean celebrating) {
        if (this.mob instanceof EntityRaider) {
            ((EntityRaider) this.mob).setCelebrating(celebrating);
        }
    }

    @Override
    public void updateTask() {
        if (this.mob.getRNG()
            .nextInt(100) == 0) {
            if (this.mob instanceof EntityRaider) {
                ((EntityRaider) this.mob).playCelebrateSound();
            } else {
                this.mob.playLivingSound();
            }
        }
        if (!this.mob.isRiding() && this.mob.getRNG()
            .nextInt(50) == 0) {
            this.mob.getJumpHelper()
                .setJumping();
        }
    }
}
