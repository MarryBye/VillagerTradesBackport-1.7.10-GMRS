package com.marrybye.villagertradesbackport.common.entity;

import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.common.data.VillagerBiomeType;

/** Humanoid illager with the arm poses of 26.4 AbstractIllager. */
public abstract class EntityIllager extends EntityRaider {

    public enum ArmPose {
        CROSSED,
        ATTACKING,
        SPELLCASTING,
        CROSSBOW_HOLD,
        CROSSBOW_CHARGE,
        CELEBRATING,
        NEUTRAL
    }

    protected EntityIllager(World world, VillagerBiomeType style) {
        super(world, style);
        this.setSize(0.6F, 1.95F);
    }

    public ArmPose getArmPose() {
        return this.isCelebrating() ? ArmPose.CELEBRATING : ArmPose.CROSSED;
    }

    @Override
    public double getYOffset() {
        return super.getYOffset() - 0.45D;
    }
}
