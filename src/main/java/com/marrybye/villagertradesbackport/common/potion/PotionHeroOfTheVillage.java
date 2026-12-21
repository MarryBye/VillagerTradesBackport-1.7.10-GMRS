package com.marrybye.villagertradesbackport.common.potion;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;

public class PotionHeroOfTheVillage extends Potion {

    protected PotionHeroOfTheVillage(int id) {
        super(id, false, 4521796);
        this.setPotionName("potion.villagertradesbackport.heroOfTheVillage");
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
