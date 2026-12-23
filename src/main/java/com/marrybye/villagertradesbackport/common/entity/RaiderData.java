package com.marrybye.villagertradesbackport.common.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.nbt.NBTTagCompound;

import com.marrybye.villagertradesbackport.common.banner.BannerData;
import com.marrybye.villagertradesbackport.common.raid.Raid;
import com.marrybye.villagertradesbackport.common.raid.RaidManager;

/**
 * Raid and patrol state of one raider, stored in the persistent entity data so that illagers, ravagers and vanilla
 * witches share the same code. Server side only.
 */
public final class RaiderData {

    private static final String RAID_ID = "VTB_RaidId";
    private static final String LEFT_RAID_ID = "VTB_LeftRaidId";
    private static final String WAVE = "VTB_RaidWave";
    private static final String LEADER = "VTB_PatrolLeader";
    private static final String PATROLLING = "VTB_Patrolling";
    private static final String PATROL_TARGET = "VTB_PatrolTarget";

    private RaiderData() {}

    public static boolean isRaider(Entity entity) {
        return entity instanceof EntityRaider || entity instanceof EntityWitch;
    }

    /** Raiders and the vexes of evokers do not fight each other. */
    public static boolean isIllagerFriend(Entity entity) {
        return entity instanceof EntityRaider || entity instanceof EntityVex;
    }

    public static int getRaidId(Entity entity) {
        return entity.getEntityData()
            .getInteger(RAID_ID);
    }

    public static int getWave(Entity entity) {
        return entity.getEntityData()
            .getInteger(WAVE);
    }

    public static void joinRaid(Entity entity, int raidId, int wave) {
        NBTTagCompound data = entity.getEntityData();
        data.setInteger(RAID_ID, raidId);
        data.setInteger(WAVE, wave);
    }

    public static void leaveRaid(Entity entity) {
        entity.getEntityData()
            .removeTag(RAID_ID);
    }

    /** Remembers a raid that let the raider go, so that it does not join again a moment later. */
    public static void setLeftRaid(Entity entity, int raidId) {
        entity.getEntityData()
            .setInteger(LEFT_RAID_ID, raidId);
    }

    public static boolean hasLeftRaid(Entity entity, int raidId) {
        return entity.getEntityData()
            .getInteger(LEFT_RAID_ID) == raidId;
    }

    /** The raid of the entity while it is still running or celebrating; null otherwise. */
    public static Raid getRaid(Entity entity) {
        int id = getRaidId(entity);
        if (id <= 0 || entity.worldObj == null || entity.worldObj.isRemote) {
            return null;
        }
        RaidManager manager = RaidManager.get(entity.worldObj);
        return manager != null ? manager.getRaid(id) : null;
    }

    public static boolean hasActiveRaid(Entity entity) {
        Raid raid = getRaid(entity);
        return raid != null && raid.active && raid.isOngoing();
    }

    public static boolean isLeader(Entity entity) {
        return entity.getEntityData()
            .getBoolean(LEADER);
    }

    /** Makes the mob a captain with an ominous banner that always drops, or takes the rank away. */
    public static void setLeader(EntityLiving entity, boolean leader) {
        entity.getEntityData()
            .setBoolean(LEADER, leader);
        if (leader) {
            entity.setCurrentItemOrArmor(4, BannerData.createOminousBanner());
            entity.setEquipmentDropChance(4, 2.0F);
        }
    }

    /** A captain has to wear its banner: raiders that lost it no longer give Bad Omen. */
    public static boolean isCaptain(EntityLivingBase entity) {
        return isLeader(entity) && BannerData.isOminousBanner(entity.getEquipmentInSlot(4));
    }

    public static boolean isPatrolling(Entity entity) {
        return entity.getEntityData()
            .getBoolean(PATROLLING);
    }

    public static void setPatrolling(Entity entity, boolean patrolling) {
        entity.getEntityData()
            .setBoolean(PATROLLING, patrolling);
    }

    public static int[] getPatrolTarget(Entity entity) {
        int[] target = entity.getEntityData()
            .getIntArray(PATROL_TARGET);
        return target.length == 3 ? target : null;
    }

    public static void setPatrolTarget(Entity entity, int x, int y, int z) {
        entity.getEntityData()
            .setIntArray(PATROL_TARGET, new int[] { x, y, z });
        setPatrolling(entity, true);
    }

    /** 26.4 PatrollingMonster.findPatrolTarget: a random point up to 500 blocks away. */
    public static void findPatrolTarget(EntityLiving entity) {
        setPatrolTarget(
            entity,
            (int) Math.floor(entity.posX) - 500
                + entity.getRNG()
                    .nextInt(1000),
            (int) Math.floor(entity.posY),
            (int) Math.floor(entity.posZ) - 500
                + entity.getRNG()
                    .nextInt(1000));
    }
}
