package com.marrybye.villagertradesbackport.common.entity;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.common.ai.EntityAICrossbowAttack;
import com.marrybye.villagertradesbackport.common.ai.EntityAIHoldGround;
import com.marrybye.villagertradesbackport.common.data.VillagerBiomeType;
import com.marrybye.villagertradesbackport.common.item.CrossbowShooting;
import com.marrybye.villagertradesbackport.common.item.ModEnchantments;
import com.marrybye.villagertradesbackport.common.item.ModItems;
import com.marrybye.villagertradesbackport.common.raid.Raid;

/** Crossbow illager, port of 26.4 Pillager. */
public class EntityPillager extends EntityIllager implements IRangedAttackMob {

    /** 26.4 CrossbowItem.MOB_ARROW_POWER. */
    private static final float ARROW_POWER = 1.6F;

    private int chargeTicks;

    public EntityPillager(World world) {
        this(world, VillagerBiomeType.PLAINS);
    }

    protected EntityPillager(World world, VillagerBiomeType style) {
        super(world, style);
        this.tasks.addTask(2, new EntityAIHoldGround(this, 10.0F));
        this.tasks.addTask(3, new EntityAICrossbowAttack(this, 1.0D, 8.0F));
        this.tasks.addTask(8, new EntityAIWander(this, 0.6D));
        this.tasks.addTask(9, new EntityAIWatchClosest(this, EntityPlayer.class, 15.0F, 1.0F));
        this.tasks.addTask(10, new EntityAIWatchClosest(this, EntityLiving.class, 15.0F));
        this.addTargetTasks(false);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(0.35D);
        this.getEntityAttribute(SharedMonsterAttributes.followRange)
            .setBaseValue(32.0D);
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth)
            .setBaseValue(24.0D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage)
            .setBaseValue(5.0D);
    }

    public boolean isChargingCrossbow() {
        return this.hasState(FLAG_ACTION);
    }

    public void setChargingCrossbow(boolean charging) {
        this.setState(FLAG_ACTION, charging);
    }

    /** Ticks since the crossbow is being drawn, for the arm animation. */
    public int getChargeTicks() {
        return this.chargeTicks;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        this.chargeTicks = this.isChargingCrossbow() ? this.chargeTicks + 1 : 0;
    }

    @Override
    public ArmPose getArmPose() {
        if (this.isChargingCrossbow()) {
            return ArmPose.CROSSBOW_CHARGE;
        }
        if (this.isCelebrating()) {
            return ArmPose.CELEBRATING;
        }
        if (ModItems.isCrossbow(this.getHeldItem())) {
            return ArmPose.CROSSBOW_HOLD;
        }
        return this.isAggressive() ? ArmPose.ATTACKING : ArmPose.NEUTRAL;
    }

    @Override
    protected void equipOnSpawn() {
        this.setCurrentItemOrArmor(0, ModItems.createCrossbow(1));
    }

    /** 1.14 Pillager.applyWaveBonus: Quick Charge in late waves and Multishot. */
    @Override
    public void applyRaidBuffs(Raid raid, int wave) {
        if (this.rand.nextFloat() > raid.getEnchantOdds()) {
            return;
        }
        ItemStack crossbow = ModItems.createCrossbow(1);
        if (wave > 5) {
            ModEnchantments.add(crossbow, ModEnchantments.quickCharge, 2);
        } else if (wave > 3) {
            ModEnchantments.add(crossbow, ModEnchantments.quickCharge, 1);
        }
        ModEnchantments.add(crossbow, ModEnchantments.multishot, 1);
        this.setCurrentItemOrArmor(0, crossbow);
    }

    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase target, float power) {
        CrossbowShooting.shootAt(this, this.getHeldItem(), target, ARROW_POWER);
        this.entityAge = 0;
    }

    /** 26.4 spawns outpost guards one by one. */
    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    /** Outpost guards also spawn in daylight, only light from blocks keeps them away. */
    @Override
    public boolean getCanSpawnHere() {
        int x = MathHelper.floor_double(this.posX);
        int y = MathHelper.floor_double(this.boundingBox.minY);
        int z = MathHelper.floor_double(this.posZ);
        return this.worldObj.difficultySetting != EnumDifficulty.PEACEFUL
            && this.worldObj.getSavedLightValue(EnumSkyBlock.Block, x, y, z) <= 8
            && this.worldObj.checkNoEntityCollision(this.boundingBox)
            && this.worldObj.getCollidingBoundingBoxes(this, this.boundingBox)
                .isEmpty()
            && !this.worldObj.isAnyLiquid(this.boundingBox);
    }

    @Override
    protected String getSoundName() {
        return "pillager";
    }

    @Override
    protected Item getDropItem() {
        return Items.arrow;
    }

    /** The 26.4 loot table is empty; the crossbow and the banner drop as equipment. */
    @Override
    protected void dropFewItems(boolean killedByPlayer, int looting) {}

    public static final class Desert extends EntityPillager {

        public Desert(World world) {
            super(world, VillagerBiomeType.DESERT);
        }
    }

    public static final class Jungle extends EntityPillager {

        public Jungle(World world) {
            super(world, VillagerBiomeType.JUNGLE);
        }
    }

    public static final class Savanna extends EntityPillager {

        public Savanna(World world) {
            super(world, VillagerBiomeType.SAVANNA);
        }
    }

    public static final class Snow extends EntityPillager {

        public Snow(World world) {
            super(world, VillagerBiomeType.SNOW);
        }
    }

    public static final class Swamp extends EntityPillager {

        public Swamp(World world) {
            super(world, VillagerBiomeType.SWAMP);
        }
    }

    public static final class Taiga extends EntityPillager {

        public Taiga(World world) {
            super(world, VillagerBiomeType.TAIGA);
        }
    }
}
