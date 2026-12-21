package com.marrybye.villagertradesbackport.common.raid;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

/** Persistent state of one active raid. */
public class Raid {

    public enum Status {
        ONGOING,
        VICTORY,
        LOSS,
        STOPPED
    }

    public final int id;
    public int centerX;
    public int centerY;
    public int centerZ;
    public int omenLevel = 1;
    public int totalWaves = 3;
    public int groupsSpawned;
    public int raidCooldownTicks = 300;
    public int postRaidTicks;
    public int celebrationTicks;
    public long ticksActive;
    public boolean waveActive;
    public int waveTotal;
    public int spawnFailures;
    public Status status = Status.ONGOING;

    public final Set<UUID> raiders = new HashSet<UUID>();
    public final Set<UUID> heroesOfTheVillage = new HashSet<UUID>();

    public Raid(int id, int centerX, int centerY, int centerZ, int omenLevel, int totalWaves) {
        this.id = id;
        this.centerX = centerX;
        this.centerY = centerY;
        this.centerZ = centerZ;
        this.omenLevel = Math.max(1, Math.min(5, omenLevel));
        this.totalWaves = Math.max(1, totalWaves);
    }

    public boolean isOngoing() {
        return this.status == Status.ONGOING;
    }

    public boolean isVictory() {
        return this.status == Status.VICTORY;
    }

    public boolean isLoss() {
        return this.status == Status.LOSS;
    }

    public boolean isStopped() {
        return this.status == Status.STOPPED;
    }

    public boolean isOver() {
        return this.status == Status.VICTORY || this.status == Status.LOSS;
    }

    public boolean hasMoreWaves() {
        return this.groupsSpawned < this.totalWaves;
    }

    public void addHero(UUID playerId) {
        if (playerId != null) {
            this.heroesOfTheVillage.add(playerId);
        }
    }

    public void writeToNBT(NBTTagCompound tag) {
        tag.setInteger("Id", this.id);
        tag.setInteger("CenterX", this.centerX);
        tag.setInteger("CenterY", this.centerY);
        tag.setInteger("CenterZ", this.centerZ);
        tag.setInteger("OmenLevel", this.omenLevel);
        tag.setInteger("TotalWaves", this.totalWaves);
        tag.setInteger("GroupsSpawned", this.groupsSpawned);
        tag.setInteger("CooldownTicks", this.raidCooldownTicks);
        tag.setInteger("PostRaidTicks", this.postRaidTicks);
        tag.setInteger("CelebrationTicks", this.celebrationTicks);
        tag.setLong("TicksActive", this.ticksActive);
        tag.setBoolean("WaveActive", this.waveActive);
        tag.setInteger("WaveTotal", this.waveTotal);
        tag.setInteger("SpawnFailures", this.spawnFailures);
        tag.setString("Status", this.status.name());
        tag.setTag("Raiders", writeUuidSet(this.raiders));
        tag.setTag("Heroes", writeUuidSet(this.heroesOfTheVillage));
    }

    public static Raid readFromNBT(NBTTagCompound tag) {
        Status status = Status.ONGOING;
        try {
            status = Status.valueOf(tag.getString("Status"));
        } catch (IllegalArgumentException e) {
            com.marrybye.villagertradesbackport.VillagerTradesBackport
                .debug("Unknown raid status '{}'; treating raid as ongoing", tag.getString("Status"));
        }
        Raid raid = new Raid(
            tag.getInteger("Id"),
            tag.getInteger("CenterX"),
            tag.getInteger("CenterY"),
            tag.getInteger("CenterZ"),
            tag.getInteger("OmenLevel"),
            tag.getInteger("TotalWaves"));
        raid.groupsSpawned = tag.getInteger("GroupsSpawned");
        raid.raidCooldownTicks = tag.getInteger("CooldownTicks");
        raid.postRaidTicks = tag.getInteger("PostRaidTicks");
        raid.celebrationTicks = tag.getInteger("CelebrationTicks");
        raid.ticksActive = tag.getLong("TicksActive");
        raid.waveActive = tag.getBoolean("WaveActive");
        raid.waveTotal = tag.getInteger("WaveTotal");
        raid.spawnFailures = tag.getInteger("SpawnFailures");
        raid.status = status;
        readUuidSet(tag.getTagList("Raiders", 10), raid.raiders);
        readUuidSet(tag.getTagList("Heroes", 10), raid.heroesOfTheVillage);
        return raid;
    }

    private static NBTTagList writeUuidSet(Set<UUID> ids) {
        NBTTagList list = new NBTTagList();
        for (UUID id : ids) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setLong("Most", id.getMostSignificantBits());
            tag.setLong("Least", id.getLeastSignificantBits());
            list.appendTag(tag);
        }
        return list;
    }

    private static void readUuidSet(NBTTagList list, Set<UUID> out) {
        out.clear();
        for (int i = 0; i < list.tagCount(); ++i) {
            NBTTagCompound tag = list.getCompoundTagAt(i);
            out.add(new UUID(tag.getLong("Most"), tag.getLong("Least")));
        }
    }
}
