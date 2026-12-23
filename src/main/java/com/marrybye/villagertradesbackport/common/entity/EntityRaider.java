package com.marrybye.villagertradesbackport.common.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.common.ai.EntityAIPatrol;
import com.marrybye.villagertradesbackport.common.ai.EntityAIRaidBanner;
import com.marrybye.villagertradesbackport.common.ai.EntityAIRaidCelebrate;
import com.marrybye.villagertradesbackport.common.ai.EntityAIRaidMove;
import com.marrybye.villagertradesbackport.common.ai.EntityAIRaidSearchVillage;
import com.marrybye.villagertradesbackport.common.ai.EntityAIRaiderHurtByTarget;
import com.marrybye.villagertradesbackport.common.data.VillagerBiomeType;
import com.marrybye.villagertradesbackport.common.raid.Raid;
import com.marrybye.villagertradesbackport.common.raid.RaidManager;
import com.marrybye.villagertradesbackport.common.world.IllagerStructures;

/** Base of all 26.4 raiders this mod adds: patrol, raid and captain behaviour. */
public abstract class EntityRaider extends EntityMob {

    /** How the raider entered the world, see 26.4 PatrollingMonster.finalizeSpawn. */
    public enum SpawnReason {
        DEFAULT,
        PATROL,
        RAID,
        STRUCTURE
    }

    private static final int WATCHER_FLAGS = 16;
    private static final int FLAG_CELEBRATING = 1;
    private static final int FLAG_AGGRESSIVE = 2;
    protected static final int FLAG_ACTION = 4;
    private static final int FLAG_SECOND_LOOK = 8;
    private static final String SECOND_LOOK = "SecondLook";
    private static final float LEADER_CHANCE = 0.06F;
    public static final String SOUND_PREFIX = "villagertradesbackport:entity.";

    private SpawnReason spawnReason = SpawnReason.DEFAULT;

    private final VillagerBiomeType style;

    protected EntityRaider(World world, VillagerBiomeType style) {
        super(world);
        this.style = style;
        this.setState(FLAG_SECOND_LOOK, this.rand.nextBoolean());
        this.tasks.addTask(0, new EntityAISwimming(this));
        addRaidTasks(this, Integer.MAX_VALUE);
    }

    /**
     * Raid goals shared with vanilla witches.
     *
     * @param maxPriority largest priority number to use; witches wander with priority 2, which would block later goals
     */
    public static void addRaidTasks(EntityCreature mob, int maxPriority) {
        mob.tasks.addTask(1, new EntityAIRaidBanner(mob));
        mob.tasks.addTask(Math.min(3, maxPriority), new EntityAIRaidMove(mob));
        mob.tasks.addTask(Math.min(4, maxPriority), new EntityAIPatrol(mob, 0.7D, 0.595D));
        mob.tasks.addTask(Math.min(4, maxPriority), new EntityAIRaidSearchVillage(mob, 1.05D));
        mob.tasks.addTask(Math.min(5, maxPriority), new EntityAIRaidCelebrate(mob));
    }

    protected void addTargetTasks(boolean villagersNeedSight) {
        this.targetTasks.addTask(1, new EntityAIRaiderHurtByTarget(this));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
        this.targetTasks.addTask(
            3,
            new EntityAINearestAttackableTarget(
                this,
                EntityVillager.class,
                0,
                villagersNeedSight,
                false,
                entity -> !((EntityLivingBase) entity).isChild()));
        this.targetTasks.addTask(
            3,
            new EntityAINearestAttackableTarget(
                this,
                EntityIronGolem.class,
                0,
                true,
                false,
                entity -> !IllagerStructures.isCaged(entity)));
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(WATCHER_FLAGS, Byte.valueOf((byte) 0));
    }

    /** Not called getFlag: Entity.getFlag decides about invisibility, sneaking and fire. */
    protected boolean hasState(int state) {
        return (this.dataWatcher.getWatchableObjectByte(WATCHER_FLAGS) & state) != 0;
    }

    protected void setState(int state, boolean value) {
        byte flags = this.dataWatcher.getWatchableObjectByte(WATCHER_FLAGS);
        this.dataWatcher.updateObject(WATCHER_FLAGS, Byte.valueOf((byte) (value ? flags | state : flags & ~state)));
    }

    /** The clothes and the abilities of this kind of raider. */
    public final VillagerBiomeType getStyle() {
        return this.style;
    }

    /** Every kind has two textures by chance. */
    public final boolean hasSecondLook() {
        return this.hasState(FLAG_SECOND_LOOK);
    }

    public boolean isCelebrating() {
        return this.hasState(FLAG_CELEBRATING);
    }

    public void setCelebrating(boolean celebrating) {
        this.setState(FLAG_CELEBRATING, celebrating);
    }

    public boolean isAggressive() {
        return this.hasState(FLAG_AGGRESSIVE);
    }

    public void setAggressive(boolean aggressive) {
        this.setState(FLAG_AGGRESSIVE, aggressive);
    }

    public boolean canBeLeader() {
        return true;
    }

    /** Equipment upgrades for later waves; called after the normal equipment is set. */
    public void applyRaidBuffs(Raid raid, int wave) {}

    /** Part of the sound event name, for example "pillager". */
    protected abstract String getSoundName();

    protected String sound(String event) {
        return SOUND_PREFIX + this.getSoundName() + "." + event;
    }

    public void playCelebrateSound() {
        this.playSound(this.sound("celebrate"), this.getSoundVolume(), this.getSoundPitch());
    }

    @Override
    protected String getLivingSound() {
        return this.sound("ambient");
    }

    @Override
    protected String getHurtSound() {
        return this.sound("hurt");
    }

    @Override
    protected String getDeathSound() {
        return this.sound("death");
    }

    @Override
    protected boolean isAIEnabled() {
        return true;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.worldObj.isRemote || !this.isEntityAlive()) {
            return;
        }
        Raid raid = RaiderData.getRaid(this);
        if (raid != null) {
            this.entityAge = 0;
        } else if (this.ticksExisted % 20 == 0) {
            // Patrols and outpost guards that meet a running raid take part in it.
            RaidManager raids = RaidManager.get(this.worldObj);
            Raid nearby = raids.getRaidAt(this.posX, this.posZ);
            if (nearby != null && nearby.active) {
                raids.joinRaid(nearby, this, nearby.groupsSpawned);
            }
        }
    }

    public void setSpawnReason(SpawnReason reason) {
        this.spawnReason = reason;
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        IEntityLivingData result = super.onSpawnWithEgg(data);
        this.equipOnSpawn();
        if (this.spawnReason == SpawnReason.DEFAULT && this.canBeLeader() && this.rand.nextFloat() < LEADER_CHANCE) {
            RaiderData.setLeader(this, true);
        }
        if (this.spawnReason == SpawnReason.PATROL) {
            RaiderData.setPatrolling(this, true);
        }
        return result;
    }

    protected void equipOnSpawn() {}

    /** Raid members never despawn, patrols only when far away. */
    @Override
    protected boolean canDespawn() {
        if (RaiderData.getRaid(this) != null) {
            return false;
        }
        if (RaiderData.isPatrolling(this)) {
            EntityPlayer player = this.worldObj.getClosestPlayerToEntity(this, -1.0D);
            return player == null || this.getDistanceSqToEntity(player) > 16384.0D;
        }
        return true;
    }

    /** Raiders walk in daylight, so bright places are as good as dark ones. */
    @Override
    public float getBlockPathWeight(int x, int y, int z) {
        return 0.0F;
    }

    @Override
    public boolean isOnSameTeam(EntityLivingBase other) {
        return super.isOnSameTeam(other)
            || this.getTeam() == null && other.getTeam() == null && RaiderData.isIllagerFriend(other);
    }

    @Override
    public void setAttackTarget(EntityLivingBase target) {
        boolean ignored = target != null && (RaiderData.isIllagerFriend(target) || IllagerStructures.isCaged(target));
        super.setAttackTarget(ignored ? null : target);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean(SECOND_LOOK, this.hasSecondLook());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        if (tag.hasKey(SECOND_LOOK)) {
            this.setState(FLAG_SECOND_LOOK, tag.getBoolean(SECOND_LOOK));
        }
    }

    /** The clothes of the desert do not catch fire from burning bolts, only from lava. */
    @Override
    public void setFire(int seconds) {
        if (this.style != VillagerBiomeType.DESERT || this.handleLavaMovement()) {
            super.setFire(seconds);
        }
    }

    @Override
    public boolean isPotionApplicable(PotionEffect effect) {
        return (this.style != VillagerBiomeType.SWAMP || effect.getPotionID() != Potion.poison.id)
            && super.isPotionApplicable(effect);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        Entity attacker = source.getEntity();
        boolean hurt = super.attackEntityFrom(source, amount);
        if (hurt && attacker != null && RaiderData.isIllagerFriend(attacker)) {
            // Friendly fire of other illagers must not start a fight.
            this.setRevengeTarget(null);
            this.entityToAttack = null;
        }
        return hurt;
    }
}
