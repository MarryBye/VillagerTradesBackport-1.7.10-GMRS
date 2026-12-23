package com.marrybye.villagertradesbackport.common.entity;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.WorldServer;

/**
 * What the raiders of a style do besides the usual damage, which is the same for all of them. It comes with everything
 * that hurts: bolts, axes, fangs, and the horns and the roar of a ravager.
 */
public final class RaiderAbilities {

    static final int FIRE_SECONDS = 4;
    private static final int SLOWNESS_TICKS = 80;
    private static final int POISON_TICKS = 80;
    private static final int WEAKNESS_TICKS = 120;
    private static final int HASTE_TICKS = 100;
    private static final double HASTE_RANGE = 8.0D;
    private static final double SHOVE = 1.2D;

    private RaiderAbilities() {}

    /** Called when a raider has hurt somebody, before the knockback of the hit. */
    public static void onHit(EntityRaider raider, EntityLivingBase target) {
        if (target.worldObj.isRemote || RaiderData.isIllagerFriend(target)) {
            return;
        }
        switch (raider.getStyle()) {
            case DESERT:
                target.setFire(FIRE_SECONDS);
                break;
            case SNOW:
                target.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, SLOWNESS_TICKS, 1));
                spawnParticles(target, "snowshovel");
                break;
            case SWAMP:
                target.addPotionEffect(new PotionEffect(Potion.poison.id, POISON_TICKS, 0));
                break;
            case JUNGLE:
                target.addPotionEffect(new PotionEffect(Potion.weakness.id, WEAKNESS_TICKS, 0));
                break;
            case SAVANNA:
                cheer(raider);
                break;
            case TAIGA:
                shove(raider, target);
                break;
            default:
                break;
        }
    }

    /** A hit spurs on everybody who fights next to the raider. */
    @SuppressWarnings("unchecked")
    private static void cheer(EntityRaider raider) {
        List<EntityRaider> comrades = raider.worldObj
            .getEntitiesWithinAABB(EntityRaider.class, raider.boundingBox.expand(HASTE_RANGE, 4.0D, HASTE_RANGE));
        for (EntityRaider comrade : comrades) {
            if (comrade.isEntityAlive()) {
                comrade.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, HASTE_TICKS, 0));
            }
        }
    }

    /** The ordinary knockback follows and halves this speed. */
    private static void shove(Entity raider, EntityLivingBase target) {
        double resistance = target.getEntityAttribute(SharedMonsterAttributes.knockbackResistance)
            .getAttributeValue();
        double x = target.posX - raider.posX;
        double z = target.posZ - raider.posZ;
        double distance = Math.sqrt(x * x + z * z);
        if (distance < 0.01D || target.getRNG()
            .nextDouble() < resistance) {
            return;
        }
        target.addVelocity(x / distance * SHOVE, 0.0D, z / distance * SHOVE);
        target.velocityChanged = true;
        spawnParticles(target, "cloud");
    }

    private static void spawnParticles(EntityLivingBase target, String name) {
        ((WorldServer) target.worldObj).func_147487_a(
            name,
            target.posX,
            target.boundingBox.minY + target.height * 0.5D,
            target.posZ,
            8,
            target.width * 0.5D,
            target.height * 0.3D,
            target.width * 0.5D,
            0.02D);
    }
}
