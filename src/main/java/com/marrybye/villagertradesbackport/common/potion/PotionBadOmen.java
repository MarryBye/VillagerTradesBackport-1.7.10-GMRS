package com.marrybye.villagertradesbackport.common.potion;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;

public class PotionBadOmen extends Potion {

    protected PotionBadOmen(int id) {
        super(id, true, 745784);
        this.setPotionName("potion.villagertradesbackport.badOmen");
    }

    @Override
    public boolean isReady(int duration, int amplifier) {
        return false;
    }

    @Override
    public void performEffect(EntityLivingBase entity, int amplifier) {}

    @Override
    public boolean hasStatusIcon() {
        return false;
    }
}
