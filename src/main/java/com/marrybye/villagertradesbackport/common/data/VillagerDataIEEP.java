package com.marrybye.villagertradesbackport.common.data;

import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.IExtendedEntityProperties;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;
import com.marrybye.villagertradesbackport.api.VillagerBiomeType;
import com.marrybye.villagertradesbackport.api.VillagerProfession;
import com.marrybye.villagertradesbackport.common.reputation.VillagerGossipManager;

/**
 * Persistent, network-synchronized state of a villager managed by this mod. Replaces the old getEntityData() tags
 * (VTB_ProfessionName and friends), which Forge 1.7.10 never syncs to clients.
 */
public class VillagerDataIEEP implements IExtendedEntityProperties {

    public static final String IDENTIFIER = "VillagerTradesBackport";
    public static final String NBT_KEY = "VillagerTradesBackport";
    public static final int SCHEMA_VERSION = 2;

    private EntityVillager villager;

    /** True once this villager was initialized or migrated by the mod. */
    private boolean managed;

    private VillagerProfession profession = VillagerProfession.NONE;
    private int xp;
    private int level = 1;
    private VillagerBiomeType biomeType;

    private boolean hasJobSite;
    private int jobSiteX;
    private int jobSiteY;
    private int jobSiteZ;
    private int jobSiteDimension = Integer.MIN_VALUE;

    private long lastRestockDay = -1L;
    private int restocksToday;
    private long lastRestockTick;
    /** World total time until which the villager rests after a career level up. */
    private long tradeLockUntil;

    private long lastGossipDecayTick;
    private final VillagerGossipManager gossip = new VillagerGossipManager();
    /** Transient runtime flag: AI goals are re-added whenever a villager instance is created or loaded. */
    private transient boolean aiTasksAdded;
    private transient long nextHeroGiftTick;
    /** World total time of the last bell in hearing distance, or 0. */
    private transient long heardBellTick;

    public long getNextHeroGiftTick() {
        return this.nextHeroGiftTick;
    }

    public void setNextHeroGiftTick(long nextHeroGiftTick) {
        this.nextHeroGiftTick = nextHeroGiftTick;
    }

    public boolean areAiTasksAdded() {
        return this.aiTasksAdded;
    }

    public void setAiTasksAdded(boolean added) {
        this.aiTasksAdded = added;
    }

    public static VillagerDataIEEP get(EntityVillager villager) {
        IExtendedEntityProperties props = villager.getExtendedProperties(IDENTIFIER);
        if (props instanceof VillagerDataIEEP) {
            return (VillagerDataIEEP) props;
        }
        VillagerDataIEEP data = new VillagerDataIEEP();
        villager.registerExtendedProperties(IDENTIFIER, data);
        data.init(villager, villager.worldObj);
        return data;
    }

    @Override
    public void init(Entity entity, World world) {
        if (entity instanceof EntityVillager) {
            this.villager = (EntityVillager) entity;
        }
    }

    public EntityVillager getVillager() {
        return this.villager;
    }

    public boolean isManaged() {
        return this.managed;
    }

    public void setManaged(boolean managed) {
        this.managed = managed;
    }

    public VillagerProfession getProfession() {
        return this.profession != null ? this.profession : VillagerProfession.NONE;
    }

    public void setProfession(VillagerProfession profession) {
        this.profession = profession != null ? profession : VillagerProfession.NONE;
    }

    public int getXp() {
        return this.xp;
    }

    public void setXp(int xp) {
        this.xp = Math.max(0, xp);
        int computed = computeLevel(this.xp);
        this.level = computed;
    }

    public int getLevel() {
        return this.level;
    }

    public void setLevel(int level) {
        this.level = Math.max(1, Math.min(5, level));
    }

    public static int computeLevel(int xp) {
        if (xp < 10) return 1;
        if (xp < 70) return 2;
        if (xp < 150) return 3;
        if (xp < 250) return 4;
        return 5;
    }

    public VillagerBiomeType getBiomeType() {
        return this.biomeType != null ? this.biomeType : VillagerBiomeType.PLAINS;
    }

    public VillagerBiomeType getRawBiomeType() {
        return this.biomeType;
    }

    public void setBiomeType(VillagerBiomeType biomeType) {
        this.biomeType = biomeType;
    }

    public boolean hasJobSite() {
        return this.hasJobSite;
    }

    public int getJobSiteX() {
        return this.jobSiteX;
    }

    public int getJobSiteY() {
        return this.jobSiteY;
    }

    public int getJobSiteZ() {
        return this.jobSiteZ;
    }

    public int getJobSiteDimension() {
        return this.jobSiteDimension;
    }

    public boolean isJobSiteInCurrentDimension() {
        return this.hasJobSite && (this.jobSiteDimension == Integer.MIN_VALUE || this.villager == null
            || this.jobSiteDimension == this.villager.dimension);
    }

    public void setJobSite(int x, int y, int z, int dimension) {
        this.hasJobSite = true;
        this.jobSiteX = x;
        this.jobSiteY = y;
        this.jobSiteZ = z;
        this.jobSiteDimension = dimension;
    }

    public void clearJobSite() {
        this.hasJobSite = false;
        this.jobSiteX = 0;
        this.jobSiteY = 0;
        this.jobSiteZ = 0;
        this.jobSiteDimension = Integer.MIN_VALUE;
    }

    public boolean isJobSiteAt(int x, int y, int z) {
        return this.hasJobSite && this.jobSiteX == x
            && this.jobSiteY == y
            && this.jobSiteZ == z
            && (this.jobSiteDimension == Integer.MIN_VALUE || this.villager == null
                || this.jobSiteDimension == this.villager.dimension);
    }

    public long getLastRestockDay() {
        return this.lastRestockDay;
    }

    public void setLastRestockDay(long day) {
        this.lastRestockDay = day;
    }

    public int getRestocksToday() {
        return this.restocksToday;
    }

    public void setRestocksToday(int restocksToday) {
        this.restocksToday = Math.max(0, restocksToday);
    }

    public long getLastRestockTick() {
        return this.lastRestockTick;
    }

    public void setLastRestockTick(long lastRestockTick) {
        this.lastRestockTick = lastRestockTick;
    }

    public long getTradeLockUntil() {
        return this.tradeLockUntil;
    }

    public void setTradeLockUntil(long tradeLockUntil) {
        this.tradeLockUntil = Math.max(0L, tradeLockUntil);
    }

    public long getLastGossipDecayTick() {
        return this.lastGossipDecayTick;
    }

    public void setLastGossipDecayTick(long tick) {
        this.lastGossipDecayTick = tick;
    }

    public long getHeardBellTick() {
        return this.heardBellTick;
    }

    public void setHeardBellTick(long tick) {
        this.heardBellTick = tick;
    }

    public VillagerGossipManager getGossip() {
        return this.gossip;
    }

    /**
     * Copies legacy VTB_* tags from the old entity data storage into this IEEP and removes the old tags.
     * Returns true when any legacy key was found.
     */
    public boolean migrateLegacyTags(EntityVillager villager) {
        NBTTagCompound old = villager.getEntityData();
        if (old == null) {
            return false;
        }
        boolean found = false;
        if (old.hasKey("VTB_ProfessionName")) {
            found = true;
            this.setProfession(VillagerProfession.fromName(old.getString("VTB_ProfessionName")));
        }
        if (old.hasKey("VTB_Xp")) {
            found = true;
            this.setXp(old.getInteger("VTB_Xp"));
        } else if (old.hasKey("VTB_Level")) {
            found = true;
            int oldLevel = Math.max(1, Math.min(5, old.getInteger("VTB_Level")));
            int mappedXp;
            switch (oldLevel) {
                case 2:
                    mappedXp = 10;
                    break;
                case 3:
                    mappedXp = 70;
                    break;
                case 4:
                    mappedXp = 150;
                    break;
                case 5:
                    mappedXp = 250;
                    break;
                default:
                    mappedXp = 0;
                    break;
            }
            this.setXp(mappedXp);
        }
        if (old.hasKey("VTB_HasJobSite")) {
            found = true;
            if (old.getBoolean("VTB_HasJobSite")) {
                this.setJobSite(
                    old.getInteger("VTB_JobSiteX"),
                    old.getInteger("VTB_JobSiteY"),
                    old.getInteger("VTB_JobSiteZ"),
                    villager.dimension);
            }
        }
        if (old.hasKey("VTB_LastDay")) {
            found = true;
            this.lastRestockDay = old.getLong("VTB_LastDay");
        }
        if (old.hasKey("VTB_RestocksToday")) {
            found = true;
            this.restocksToday = old.getInteger("VTB_RestocksToday");
        }
        if (found) {
            old.removeTag("VTB_ProfessionName");
            old.removeTag("VTB_Xp");
            old.removeTag("VTB_Level");
            old.removeTag("VTB_HasJobSite");
            old.removeTag("VTB_JobSiteX");
            old.removeTag("VTB_JobSiteY");
            old.removeTag("VTB_JobSiteZ");
            old.removeTag("VTB_LastDay");
            old.removeTag("VTB_RestocksToday");
            VillagerTradesBackport.debug("Migrated legacy villager data for entity {}", villager.getEntityId());
        }
        return found;
    }

    /** Applies a client-bound sync packet without touching server-side trade or world state. */
    public void applyClientSync(VillagerProfession profession, int level, int xp, VillagerBiomeType biomeType,
        boolean managed, boolean hasJobSite) {
        this.profession = profession != null ? profession : VillagerProfession.NONE;
        this.level = Math.max(1, Math.min(5, level));
        this.xp = Math.max(0, xp);
        this.biomeType = biomeType != null ? biomeType : VillagerBiomeType.PLAINS;
        this.managed = managed;
        this.hasJobSite = hasJobSite;
    }

    @Override
    public void saveNBTData(NBTTagCompound compound) {
        NBTTagCompound data = new NBTTagCompound();
        data.setInteger("Schema", SCHEMA_VERSION);
        data.setBoolean("Managed", this.managed);
        data.setString(
            "Profession",
            this.getProfession()
                .name());
        data.setInteger("Xp", this.xp);
        data.setInteger("Level", this.level);
        data.setString(
            "BiomeType",
            this.getBiomeType()
                .name());
        data.setBoolean("HasJobSite", this.hasJobSite);
        if (this.hasJobSite) {
            data.setInteger("JobSiteX", this.jobSiteX);
            data.setInteger("JobSiteY", this.jobSiteY);
            data.setInteger("JobSiteZ", this.jobSiteZ);
            data.setInteger("JobSiteDim", this.jobSiteDimension);
        }
        data.setLong("LastRestockDay", this.lastRestockDay);
        data.setInteger("RestocksToday", this.restocksToday);
        data.setLong("LastRestockTick", this.lastRestockTick);
        data.setLong("TradeLockUntil", this.tradeLockUntil);
        data.setLong("LastGossipDecay", this.lastGossipDecayTick);
        this.gossip.writeToNBT(data);
        compound.setTag(NBT_KEY, data);
    }

    @Override
    public void loadNBTData(NBTTagCompound compound) {
        if (!compound.hasKey(NBT_KEY, 10)) {
            return;
        }
        NBTTagCompound data = compound.getCompoundTag(NBT_KEY);
        this.managed = data.getBoolean("Managed");
        this.profession = VillagerProfession.fromName(data.getString("Profession"));
        this.xp = Math.max(0, data.getInteger("Xp"));
        this.level = data.hasKey("Level") ? Math.max(1, Math.min(5, data.getInteger("Level"))) : computeLevel(this.xp);
        if (data.hasKey("BiomeType")) {
            this.biomeType = VillagerBiomeType.fromName(data.getString("BiomeType"));
        }
        this.hasJobSite = data.getBoolean("HasJobSite");
        if (this.hasJobSite) {
            this.jobSiteX = data.getInteger("JobSiteX");
            this.jobSiteY = data.getInteger("JobSiteY");
            this.jobSiteZ = data.getInteger("JobSiteZ");
            this.jobSiteDimension = data.hasKey("JobSiteDim") ? data.getInteger("JobSiteDim") : Integer.MIN_VALUE;
        }
        this.lastRestockDay = data.getLong("LastRestockDay");
        this.restocksToday = data.getInteger("RestocksToday");
        this.lastRestockTick = data.getLong("LastRestockTick");
        this.tradeLockUntil = Math.max(0L, data.getLong("TradeLockUntil"));
        this.lastGossipDecayTick = data.getLong("LastGossipDecay");
        this.gossip.readFromNBT(data);
    }

    /**
     * Serializes the full villager state for zombie-villager preservation.
     */
    public NBTTagCompound writeSnapshot() {
        NBTTagCompound compound = new NBTTagCompound();
        this.saveNBTData(compound);
        return compound;
    }

    public void readSnapshot(NBTTagCompound compound) {
        this.loadNBTData(compound);
    }
}
