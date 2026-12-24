package com.marrybye.villagertradesbackport.common.raid;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;

import com.marrybye.villagertradesbackport.Config;
import com.marrybye.villagertradesbackport.api.VillageRaid;
import com.marrybye.villagertradesbackport.api.VillagerBiomeType;

/** Persistent state of one raid. */
public class Raid implements VillageRaid {

    public enum Status {
        ONGOING,
        VICTORY,
        LOSS,
        STOPPED
    }

    /** One living raider. The last known state is kept while its chunk is not loaded. */
    static final class Member {

        final int wave;
        float health;
        double x;
        double z;
        /** Seconds the raider was missing although the chunk it was last seen in is loaded. */
        int missedChecks;
        /** Seconds the raider stood outside the village without a target or a player near it. */
        int idleChecks;

        Member(int wave) {
            this.wave = wave;
        }

        void update(EntityLivingBase entity) {
            this.health = entity.getHealth();
            this.x = entity.posX;
            this.z = entity.posZ;
            this.missedChecks = 0;
        }

        int chunkX() {
            return MathHelper.floor_double(this.x) >> 4;
        }

        int chunkZ() {
            return MathHelper.floor_double(this.z) >> 4;
        }
    }

    static final int WAVE_COOLDOWN = 300;
    static final int MAX_OMEN_LEVEL = 5;

    public final int id;
    public int centerX;
    public int centerY;
    public int centerZ;
    public int omenLevel;
    public int totalWaves;
    public int groupsSpawned;
    int cooldownTicks = WAVE_COOLDOWN;
    int postRaidTicks;
    int celebrationTicks;
    long ticksActive;
    /** Whether the raid center is loaded; a raid without loaded chunks is frozen. */
    public boolean active;
    float totalHealth;
    Status status = Status.ONGOING;
    transient int[] nextSpawnPos;
    /** Clothes of the raiders, chosen with the first wave. */
    VillagerBiomeType style;

    final Map<UUID, Member> members = new HashMap<UUID, Member>();
    /** Captain of each wave. */
    private final Map<Integer, UUID> leaders = new HashMap<Integer, UUID>();
    final Set<UUID> heroes = new HashSet<UUID>();

    private Raid(int id, int centerX, int centerY, int centerZ, int omenLevel, int totalWaves) {
        this.id = id;
        this.centerX = centerX;
        this.centerY = centerY;
        this.centerZ = centerZ;
        this.omenLevel = Math.max(1, Math.min(MAX_OMEN_LEVEL, omenLevel));
        this.totalWaves = Math.max(1, totalWaves);
    }

    Raid(int id, int centerX, int centerY, int centerZ, int omenLevel, EnumDifficulty difficulty) {
        this(id, centerX, centerY, centerZ, omenLevel, getWaveCount(difficulty, omenLevel));
    }

    /** Raises the omen level of a running raid. Waves are only ever added. */
    void absorbOmen(int level, EnumDifficulty difficulty) {
        this.omenLevel = Math.min(MAX_OMEN_LEVEL, this.omenLevel + level);
        this.totalWaves = Math.max(this.totalWaves, getWaveCount(difficulty, this.omenLevel));
    }

    /** Regular waves of a raid. 26.4 ignores the omen level here and always sends all waves of the difficulty. */
    static int getWaveCount(EnumDifficulty difficulty, int omenLevel) {
        int waves = getMaxWaveCount(difficulty);
        if (!Config.raidWavesByOmenLevel) {
            return waves;
        }
        int level = Math.max(1, Math.min(MAX_OMEN_LEVEL, omenLevel));
        return (waves * level + MAX_OMEN_LEVEL - 1) / MAX_OMEN_LEVEL;
    }

    private static int getMaxWaveCount(EnumDifficulty difficulty) {
        switch (difficulty) {
            case EASY:
                return Config.raidWavesEasy;
            case NORMAL:
                return Config.raidWavesNormal;
            case HARD:
                return Config.raidWavesHard;
            default:
                return 0;
        }
    }

    /** Chance that a raider gets enchanted equipment, by Bad Omen level. */
    public float getEnchantOdds() {
        switch (this.omenLevel) {
            case 2:
                return 0.1F;
            case 3:
                return 0.25F;
            case 4:
                return 0.5F;
            case 5:
                return 0.75F;
            default:
                return 0.0F;
        }
    }

    public Status getStatus() {
        return this.status;
    }

    @Override
    public boolean isOngoing() {
        return this.status == Status.ONGOING;
    }

    public boolean isLoss() {
        return this.status == Status.LOSS;
    }

    public boolean isOver() {
        return this.status == Status.VICTORY || this.status == Status.LOSS;
    }

    @Override
    public String getSource() {
        return ILLAGERS;
    }

    @Override
    public Phase getPhase() {
        switch (this.status) {
            case ONGOING:
                return this.groupsSpawned == 0 || this.members.isEmpty() && this.hasMoreWaves() ? Phase.PREPARING
                    : Phase.ACTIVE;
            case VICTORY:
                return Phase.WON;
            default:
                return Phase.LOST;
        }
    }

    @Override
    public int getCenterX() {
        return this.centerX;
    }

    @Override
    public int getCenterY() {
        return this.centerY;
    }

    @Override
    public int getCenterZ() {
        return this.centerZ;
    }

    @Override
    public int getRadius() {
        return RaidManager.RAID_RADIUS;
    }

    private boolean isFinalWave() {
        return this.groupsSpawned == this.totalWaves;
    }

    private boolean hasBonusWave() {
        return this.omenLevel >= (Config.raidWavesByOmenLevel ? MAX_OMEN_LEVEL : 2);
    }

    boolean isBonusWaveNext() {
        return this.isFinalWave() && this.hasBonusWave();
    }

    boolean hasMoreWaves() {
        return this.groupsSpawned < this.totalWaves || this.isBonusWaveNext();
    }

    boolean shouldSpawnGroup() {
        return this.cooldownTicks == 0 && this.members.isEmpty() && this.hasMoreWaves();
    }

    public int getRaidersAlive() {
        return this.members.size();
    }

    float getHealthFraction() {
        if (this.totalHealth <= 0.0F) {
            return 0.0F;
        }
        float health = 0.0F;
        for (Member member : this.members.values()) {
            health += member.health;
        }
        return Math.max(0.0F, Math.min(1.0F, health / this.totalHealth));
    }

    public boolean hasLeader(int wave) {
        UUID leader = this.leaders.get(wave);
        return leader != null && this.members.containsKey(leader);
    }

    public void setLeader(UUID raider) {
        Member member = this.members.get(raider);
        if (member != null) {
            this.leaders.put(member.wave, raider);
        }
    }

    public double getDistanceSq(double x, double z) {
        double dx = this.centerX + 0.5D - x;
        double dz = this.centerZ + 0.5D - z;
        return dx * dx + dz * dz;
    }

    void writeToNBT(NBTTagCompound tag) {
        tag.setInteger("Id", this.id);
        tag.setInteger("CenterX", this.centerX);
        tag.setInteger("CenterY", this.centerY);
        tag.setInteger("CenterZ", this.centerZ);
        tag.setInteger("OmenLevel", this.omenLevel);
        tag.setInteger("TotalWaves", this.totalWaves);
        tag.setInteger("GroupsSpawned", this.groupsSpawned);
        tag.setInteger("CooldownTicks", this.cooldownTicks);
        tag.setInteger("PostRaidTicks", this.postRaidTicks);
        tag.setInteger("CelebrationTicks", this.celebrationTicks);
        tag.setLong("TicksActive", this.ticksActive);
        tag.setFloat("TotalHealth", this.totalHealth);
        tag.setString("Status", this.status.name());
        if (this.style != null) {
            tag.setString("Style", this.style.name());
        }
        NBTTagList raiders = new NBTTagList();
        for (Map.Entry<UUID, Member> entry : this.members.entrySet()) {
            NBTTagCompound raider = writeUuid(entry.getKey());
            Member member = entry.getValue();
            raider.setInteger("Wave", member.wave);
            raider.setFloat("Health", member.health);
            raider.setDouble("X", member.x);
            raider.setDouble("Z", member.z);
            raider.setBoolean(
                "Leader",
                entry.getKey()
                    .equals(this.leaders.get(member.wave)));
            raiders.appendTag(raider);
        }
        tag.setTag("Raiders", raiders);
        NBTTagList heroList = new NBTTagList();
        for (UUID hero : this.heroes) {
            heroList.appendTag(writeUuid(hero));
        }
        tag.setTag("Heroes", heroList);
    }

    static Raid readFromNBT(NBTTagCompound tag) {
        Raid raid = new Raid(
            tag.getInteger("Id"),
            tag.getInteger("CenterX"),
            tag.getInteger("CenterY"),
            tag.getInteger("CenterZ"),
            tag.getInteger("OmenLevel"),
            tag.getInteger("TotalWaves"));
        raid.groupsSpawned = tag.getInteger("GroupsSpawned");
        raid.cooldownTicks = tag.getInteger("CooldownTicks");
        raid.postRaidTicks = tag.getInteger("PostRaidTicks");
        raid.celebrationTicks = tag.getInteger("CelebrationTicks");
        raid.ticksActive = tag.getLong("TicksActive");
        raid.totalHealth = tag.getFloat("TotalHealth");
        for (Status status : Status.values()) {
            if (status.name()
                .equals(tag.getString("Status"))) {
                raid.status = status;
            }
        }
        if (tag.hasKey("Style")) {
            raid.style = VillagerBiomeType.fromName(tag.getString("Style"));
        }
        NBTTagList raiders = tag.getTagList("Raiders", 10);
        for (int i = 0; i < raiders.tagCount(); ++i) {
            NBTTagCompound raider = raiders.getCompoundTagAt(i);
            Member member = new Member(raider.getInteger("Wave"));
            member.health = raider.getFloat("Health");
            member.x = raider.getDouble("X");
            member.z = raider.getDouble("Z");
            UUID uuid = readUuid(raider);
            raid.members.put(uuid, member);
            if (raider.getBoolean("Leader")) {
                raid.leaders.put(member.wave, uuid);
            }
        }
        NBTTagList heroList = tag.getTagList("Heroes", 10);
        for (int i = 0; i < heroList.tagCount(); ++i) {
            raid.heroes.add(readUuid(heroList.getCompoundTagAt(i)));
        }
        return raid;
    }

    private static NBTTagCompound writeUuid(UUID uuid) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setLong("Most", uuid.getMostSignificantBits());
        tag.setLong("Least", uuid.getLeastSignificantBits());
        return tag;
    }

    private static UUID readUuid(NBTTagCompound tag) {
        return new UUID(tag.getLong("Most"), tag.getLong("Least"));
    }
}
