package com.marrybye.villagertradesbackport.common.item;

import java.util.Random;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

import com.marrybye.villagertradesbackport.common.data.VillagerBiomeType;
import com.marrybye.villagertradesbackport.common.entity.EntityRaider;

/** Charging and shooting shared by players and pillagers, port of 26.4 CrossbowItem. */
public final class CrossbowShooting {

    private static final String CHARGED = "Charged";
    private static final String SOUND = "villagertradesbackport:item.crossbow.";
    private static final int CHARGE_TICKS = 25;
    private static final int QUICK_CHARGE_TICKS = 5;
    private static final float START_SOUND = 0.2F;
    private static final float MIDDLE_SOUND = 0.5F;
    private static final float MULTISHOT_ANGLE = 10.0F;

    private CrossbowShooting() {}

    public static boolean isCharged(ItemStack stack) {
        return stack != null && stack.hasTagCompound()
            && stack.getTagCompound()
                .getBoolean(CHARGED);
    }

    public static void setCharged(ItemStack stack, boolean charged) {
        if (!stack.hasTagCompound()) {
            stack.setTagCompound(new NBTTagCompound());
        }
        stack.getTagCompound()
            .setBoolean(CHARGED, charged);
    }

    private static int getLevel(net.minecraft.enchantment.Enchantment enchantment, ItemStack stack) {
        return enchantment == null ? 0 : EnchantmentHelper.getEnchantmentLevel(enchantment.effectId, stack);
    }

    public static int getChargeDuration(ItemStack stack) {
        return Math.max(1, CHARGE_TICKS - QUICK_CHARGE_TICKS * getLevel(ModEnchantments.quickCharge, stack));
    }

    /** Call once for every tick the crossbow is being drawn. */
    public static void playDrawSounds(EntityLivingBase shooter, ItemStack stack, int ticks, int duration) {
        int quickCharge = Math.min(3, getLevel(ModEnchantments.quickCharge, stack));
        if (ticks == MathHelper.ceiling_float_int(duration * START_SOUND)) {
            play(shooter, quickCharge > 0 ? "quick_charge_" + quickCharge : "loading_start", 0.5F, 1.0F);
        }
        if (quickCharge == 0 && ticks == MathHelper.ceiling_float_int(duration * MIDDLE_SOUND)) {
            play(shooter, "loading_middle", 0.5F, 1.0F);
        }
    }

    public static void playLoadedSound(EntityLivingBase shooter) {
        play(
            shooter,
            "loading_end",
            1.0F,
            1.0F / (shooter.getRNG()
                .nextFloat() * 0.5F + 1.0F) + 0.2F);
    }

    private static void play(EntityLivingBase shooter, String event, float volume, float pitch) {
        shooter.worldObj.playSoundAtEntity(shooter, SOUND + event, volume, pitch);
    }

    /** Fires the loaded crossbow of a mob at its target. */
    public static void shootAt(EntityLivingBase shooter, ItemStack stack, EntityLivingBase target, float power) {
        double x = target.posX - shooter.posX;
        double z = target.posZ - shooter.posZ;
        double y = target.boundingBox.minY + target.height / 3.0D
            - (shooter.posY + shooter.getEyeHeight() - 0.1D)
            + Math.sqrt(x * x + z * z) * 0.2D;
        float inaccuracy = 14 - shooter.worldObj.difficultySetting.getDifficultyId() * 4;
        shoot(
            shooter,
            stack,
            Vec3.createVectorHelper(x, y, z)
                .normalize(),
            power,
            inaccuracy);
    }

    /** Fires in the direction the shooter looks. */
    public static void shootForward(EntityLivingBase shooter, ItemStack stack, float power) {
        shoot(shooter, stack, shooter.getLookVec(), power, 1.0F);
    }

    private static void shoot(EntityLivingBase shooter, ItemStack stack, Vec3 direction, float power,
        float inaccuracy) {
        setCharged(stack, false);
        int projectiles = getLevel(ModEnchantments.multishot, stack) > 0 ? 3 : 1;
        for (int i = 0; i < projectiles; ++i) {
            // Order of 26.4: the middle arrow first, then the two side arrows.
            float angle = i == 0 ? 0.0F : i == 1 ? -MULTISHOT_ANGLE : MULTISHOT_ANGLE;
            EntityArrow arrow = new EntityArrow(shooter.worldObj, shooter, 0.0F);
            Vec3 shot = rotateSideways(direction, angle);
            arrow.setThrowableHeading(shot.xCoord, shot.yCoord, shot.zCoord, power, inaccuracy);
            arrow.setIsCritical(shooter instanceof EntityPlayer);
            if (shooter instanceof EntityRaider && ((EntityRaider) shooter).getStyle() == VillagerBiomeType.DESERT) {
                arrow.setFire(100);
            }
            if (i > 0 || shooter instanceof EntityPlayer && ((EntityPlayer) shooter).capabilities.isCreativeMode) {
                arrow.canBePickedUp = shooter instanceof EntityPlayer ? 2 : 0;
            }
            shooter.worldObj.spawnEntityInWorld(arrow);
            play(shooter, "shoot", 1.0F, getShotPitch(shooter.getRNG(), i));
        }
        if (shooter instanceof EntityPlayer) {
            stack.damageItem(projectiles, shooter);
        }
    }

    private static float getShotPitch(Random random, int index) {
        if (index == 0) {
            return 1.0F;
        }
        return 1.0F / (random.nextFloat() * 0.5F + 1.8F) + ((index & 1) == 1 ? 0.63F : 0.43F);
    }

    /** Turns the vector around the axis that points up from the shooter's view (Rodrigues' formula). */
    private static Vec3 rotateSideways(Vec3 direction, float degrees) {
        if (degrees == 0.0F) {
            return direction;
        }
        Vec3 right = direction.crossProduct(Vec3.createVectorHelper(0.0D, 1.0D, 0.0D));
        if (right.lengthVector() < 1.0E-4D) {
            right = Vec3.createVectorHelper(1.0D, 0.0D, 0.0D);
        }
        // The axis is perpendicular to the direction, so only the sine and cosine terms remain.
        Vec3 side = right.normalize();
        double radians = degrees * Math.PI / 180.0D;
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);
        return Vec3.createVectorHelper(
            direction.xCoord * cos - side.xCoord * sin,
            direction.yCoord * cos - side.yCoord * sin,
            direction.zCoord * cos - side.zCoord * sin);
    }
}
