package com.marrybye.villagertradesbackport.common.ai;

import java.util.List;

import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.util.MathHelper;

import com.marrybye.villagertradesbackport.common.entity.EntityRaider;
import com.marrybye.villagertradesbackport.common.entity.RaiderData;

/** Witches of a raid throw healing and regeneration potions at other raiders, see 26.4 Witch.performRangedAttack. */
public class EntityAIWitchHeal extends EntityAIBase {

    private static final int COOLDOWN = 200;
    private static final double RANGE = 10.0D;
    /** Splash potions of Healing and Regeneration. */
    private static final int HEALING = 16389;
    private static final int REGENERATION = 16385;

    private final EntityWitch witch;
    private int cooldown;

    public EntityAIWitchHeal(EntityWitch witch) {
        this.witch = witch;
    }

    @Override
    public boolean shouldExecute() {
        return --this.cooldown <= 0 && !this.witch.getAggressive() && RaiderData.hasActiveRaid(this.witch);
    }

    @Override
    public boolean continueExecuting() {
        return false;
    }

    @Override
    public void startExecuting() {
        this.cooldown = COOLDOWN;
        @SuppressWarnings("unchecked")
        List<EntityRaider> raiders = this.witch.worldObj
            .getEntitiesWithinAABB(EntityRaider.class, this.witch.boundingBox.expand(RANGE, 4.0D, RANGE));
        raiders.removeIf(raider -> !raider.isEntityAlive() || !this.witch.canEntityBeSeen(raider));
        if (raiders.isEmpty()) {
            return;
        }
        EntityRaider target = raiders.get(
            this.witch.getRNG()
                .nextInt(raiders.size()));
        EntityPotion potion = new EntityPotion(
            this.witch.worldObj,
            this.witch,
            target.getHealth() <= 4.0F ? HEALING : REGENERATION);
        potion.rotationPitch -= -20.0F;
        double x = target.posX + target.motionX - this.witch.posX;
        double y = target.posY + target.getEyeHeight() - 1.1D - this.witch.posY;
        double z = target.posZ + target.motionZ - this.witch.posZ;
        float distance = MathHelper.sqrt_double(x * x + z * z);
        potion.setThrowableHeading(x, y + distance * 0.2F, z, distance <= 2.0F ? 0.45F : 0.75F, 8.0F);
        this.witch.worldObj.spawnEntityInWorld(potion);
    }
}
