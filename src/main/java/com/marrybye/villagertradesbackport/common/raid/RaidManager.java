package com.marrybye.villagertradesbackport.common.raid;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.play.server.S29PacketSoundEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.villagertradesbackport.Config;
import com.marrybye.villagertradesbackport.VillagerTradesBackport;
import com.marrybye.villagertradesbackport.api.VillageRaidEvent;
import com.marrybye.villagertradesbackport.api.VillagerBiomeType;
import com.marrybye.villagertradesbackport.common.entity.EntityEvoker;
import com.marrybye.villagertradesbackport.common.entity.EntityPillager;
import com.marrybye.villagertradesbackport.common.entity.EntityRaider;
import com.marrybye.villagertradesbackport.common.entity.EntityVindicator;
import com.marrybye.villagertradesbackport.common.entity.ModEntities;
import com.marrybye.villagertradesbackport.common.entity.RaiderData;
import com.marrybye.villagertradesbackport.common.entity.RaiderStyle;
import com.marrybye.villagertradesbackport.common.network.ModNetwork;
import com.marrybye.villagertradesbackport.common.network.PacketSyncRaidBar;
import com.marrybye.villagertradesbackport.common.potion.ModPotions;

/**
 * All raids of one dimension, port of 26.4 Raids and Raid. Raids are saved and freeze while the village is unloaded.
 */
public class RaidManager extends WorldSavedData {

    private static final String DATA_PREFIX = "vtb_raids_";
    static final int CELEBRATION_TICKS = 600;
    private static final int POST_RAID_TICKS = 40;
    private static final long RAID_TIMEOUT = 48000L;
    /** A raid belongs to everyone within this distance of its center. */
    static final int RAID_RADIUS = 96;
    private static final double RAID_RADIUS_SQ = RAID_RADIUS * RAID_RADIUS;
    /** Raiders farther away than this leave the raid. */
    private static final double MAX_RAIDER_DISTANCE_SQ = 12544.0D;
    private static final int VILLAGE_RADIUS = 64;
    private static final int MISSED_CHECKS_LIMIT = 30;
    /** 26.4 lets raiders go that did nothing outside the village for 2400 ticks and 30 more checks. */
    private static final int IDLE_CHECKS_LIMIT = 150;
    /** A player within this distance can still find the raider. */
    private static final double IDLE_PLAYER_DISTANCE = 32.0D;
    private static final int LOW_RAIDER_COUNT = 2;

    private final Map<Integer, Raid> raids = new HashMap<Integer, Raid>();
    private int nextId = 1;
    /** Players that currently see a raid bar. */
    private final Set<UUID> barViewers = new HashSet<UUID>();
    final PatrolSpawner patrolSpawner = new PatrolSpawner();

    public RaidManager(String name) {
        super(name);
    }

    public static RaidManager get(World world) {
        if (world == null || world.isRemote || world.perWorldStorage == null) {
            return null;
        }
        String name = DATA_PREFIX + world.provider.dimensionId;
        WorldSavedData data = world.perWorldStorage.loadData(RaidManager.class, name);
        if (!(data instanceof RaidManager)) {
            RaidManager created = new RaidManager(name);
            world.perWorldStorage.setData(name, created);
            return created;
        }
        return (RaidManager) data;
    }

    public Collection<Raid> getRaids() {
        return Collections.unmodifiableCollection(this.raids.values());
    }

    public Raid getRaid(int id) {
        return this.raids.get(id);
    }

    /** The nearest running raid whose area contains the position. */
    public Raid getRaidAt(double x, double z) {
        return this.getNearestRaid(x, z, true);
    }

    /** The nearest raid that is over but not forgotten yet. */
    public Raid getFinishedRaidAt(double x, double z) {
        return this.getNearestRaid(x, z, false);
    }

    private Raid getNearestRaid(double x, double z, boolean ongoing) {
        Raid nearest = null;
        double best = RAID_RADIUS_SQ;
        for (Raid raid : this.raids.values()) {
            double distance = raid.getDistanceSq(x, z);
            if (raid.isOngoing() == ongoing && distance < best) {
                best = distance;
                nearest = raid;
            }
        }
        return nearest;
    }

    public void tick(World world) {
        this.patrolSpawner.tick(world);
        if (!Config.enableRaids && !this.raids.isEmpty()) {
            this.raids.clear();
            this.markDirty();
        }
        List<Raid> ended = new ArrayList<Raid>();
        Iterator<Raid> iterator = this.raids.values()
            .iterator();
        while (iterator.hasNext()) {
            Raid raid = iterator.next();
            boolean ongoing = raid.isOngoing();
            if (this.tickRaid(world, raid)) {
                this.markDirty();
            }
            if (ongoing && !raid.isOngoing()) {
                ended.add(raid);
            }
            if (raid.status == Raid.Status.STOPPED) {
                iterator.remove();
                VillagerTradesBackport.debug("Raid {} removed", raid.id);
            }
        }
        for (Raid raid : ended) {
            MinecraftForge.EVENT_BUS.post(new VillageRaidEvent.End(world, raid));
        }
        if (world.getTotalWorldTime() % 10L == 0L && (!this.raids.isEmpty() || !this.barViewers.isEmpty())) {
            this.syncBars(world);
        }
    }

    /** @return whether the raid changed and has to be saved */
    private boolean tickRaid(World world, Raid raid) {
        if (raid.isOver()) {
            if (++raid.celebrationTicks >= CELEBRATION_TICKS) {
                raid.status = Raid.Status.STOPPED;
            }
            return true;
        }
        if (world.difficultySetting == EnumDifficulty.PEACEFUL) {
            raid.status = Raid.Status.STOPPED;
            return true;
        }
        // Mobs stand still while nobody is in the dimension, so the raid waits as well.
        raid.active = !world.playerEntities.isEmpty() && world.blockExists(raid.centerX, 64, raid.centerZ);
        if (!raid.active) {
            return false;
        }
        if (++raid.ticksActive >= RAID_TIMEOUT) {
            raid.status = Raid.Status.STOPPED;
            return true;
        }
        if (raid.ticksActive % 20L == 0L) {
            this.updateMembers(world, raid);
            if (this.isVillageDestroyed(world, raid)) {
                raid.status = raid.groupsSpawned > 0 ? Raid.Status.LOSS : Raid.Status.STOPPED;
                VillagerTradesBackport.debug("Raid {} found no villagers left", raid.id);
                return true;
            }
        }
        if (raid.members.isEmpty() && raid.hasMoreWaves()) {
            if (raid.cooldownTicks <= 0) {
                if (raid.groupsSpawned > 0) {
                    raid.cooldownTicks = Raid.WAVE_COOLDOWN;
                    return true;
                }
            } else {
                if (raid.nextSpawnPos == null && raid.cooldownTicks % 5 == 0) {
                    raid.nextSpawnPos = this.findSpawnPos(world, raid, 8);
                }
                raid.cooldownTicks--;
            }
        }
        if (raid.shouldSpawnGroup()) {
            int[] pos = raid.nextSpawnPos;
            for (int attempt = 0; pos == null && attempt <= 5; ++attempt) {
                pos = this.findSpawnPos(world, raid, 20);
            }
            if (pos == null) {
                raid.status = Raid.Status.STOPPED;
                VillagerTradesBackport.debug("Raid {} found no place for its next wave", raid.id);
                return true;
            }
            this.spawnWave(world, raid, pos);
            this.playHorn(world, raid, pos);
        }
        if (raid.groupsSpawned > 0 && !raid.hasMoreWaves() && raid.members.isEmpty()) {
            if (raid.postRaidTicks++ >= POST_RAID_TICKS) {
                this.finishVictory(world, raid);
            }
        }
        return true;
    }

    /** Villagers in unloaded chunks may still live, so an incomplete area never counts as destroyed. */
    private boolean isVillageDestroyed(World world, Raid raid) {
        return world.checkChunksExist(
            raid.centerX - VILLAGE_RADIUS,
            0,
            raid.centerZ - VILLAGE_RADIUS,
            raid.centerX + VILLAGE_RADIUS,
            255,
            raid.centerZ + VILLAGE_RADIUS)
            && !VillageLocator.hasVillagers(world, raid.centerX, raid.centerY, raid.centerZ, VILLAGE_RADIUS);
    }

    private void finishVictory(World world, Raid raid) {
        raid.status = Raid.Status.VICTORY;
        for (UUID hero : raid.heroes) {
            EntityPlayer player = world.func_152378_a(hero);
            if (player != null && player.isEntityAlive()) {
                ModPotions.applyHeroOfTheVillage(player, raid.omenLevel);
            }
        }
        world.playSoundEffect(
            raid.centerX + 0.5D,
            raid.centerY + 0.5D,
            raid.centerZ + 0.5D,
            "fireworks.twinkle",
            1.0F,
            1.0F);
        VillagerTradesBackport.debug("Raid {} won by {} heroes", raid.id, raid.heroes.size());
    }

    /** Refreshes the known state of loaded raiders and drops those that are gone. */
    private void updateMembers(World world, Raid raid) {
        if (raid.members.isEmpty()) {
            return;
        }
        Set<UUID> missing = new HashSet<UUID>(raid.members.keySet());
        for (Object loaded : world.loadedEntityList) {
            if (!(loaded instanceof EntityLivingBase)) {
                continue;
            }
            EntityLivingBase entity = (EntityLivingBase) loaded;
            Raid.Member member = raid.members.get(entity.getUniqueID());
            if (member == null) {
                continue;
            }
            missing.remove(entity.getUniqueID());
            if (!entity.isEntityAlive() || raid.getDistanceSq(entity.posX, entity.posZ) >= MAX_RAIDER_DISTANCE_SQ) {
                this.removeMember(raid, entity);
            } else {
                member.update(entity);
                member.idleChecks = this.isIdleOutside(world, entity) ? member.idleChecks + 1 : 0;
                if (member.idleChecks > IDLE_CHECKS_LIMIT) {
                    this.removeMember(raid, entity);
                    RaiderData.setLeftRaid(entity, raid.id);
                    VillagerTradesBackport.debug("Raid {} goes on without a raider that got stuck", raid.id);
                }
            }
        }
        for (UUID uuid : missing) {
            Raid.Member member = raid.members.get(uuid);
            if (world.getChunkProvider()
                .chunkExists(member.chunkX(), member.chunkZ()) && ++member.missedChecks > MISSED_CHECKS_LIMIT) {
                raid.members.remove(uuid);
            }
        }
    }

    /** A raider without a way to the village would hold up the next wave until the raid times out. */
    private boolean isIdleOutside(World world, EntityLivingBase entity) {
        return entity instanceof EntityLiving && ((EntityLiving) entity).getAttackTarget() == null
            && !VillageLocator.isVillage(
                world,
                MathHelper.floor_double(entity.posX),
                MathHelper.floor_double(entity.posY),
                MathHelper.floor_double(entity.posZ))
            && world.getClosestPlayerToEntity(entity, IDLE_PLAYER_DISTANCE) == null;
    }

    private void removeMember(Raid raid, EntityLivingBase entity) {
        raid.members.remove(entity.getUniqueID());
        RaiderData.leaveRaid(entity);
    }

    /** Adds a raider that is already in the world, for example a patrol that walked into the raid. */
    public void joinRaid(Raid raid, EntityLivingBase raider, int wave) {
        if (RaiderData.hasLeftRaid(raider, raid.id)) {
            return;
        }
        Raid.Member member = new Raid.Member(wave);
        member.update(raider);
        raid.members.put(raider.getUniqueID(), member);
        raid.totalHealth += raider.getHealth();
        RaiderData.joinRaid(raider, raid.id, wave);
        if (RaiderData.isLeader(raider) && !raid.hasLeader(wave)) {
            raid.setLeader(raider.getUniqueID());
        }
        this.markDirty();
    }

    private void spawnWave(World world, Raid raid, int[] pos) {
        boolean bonusWave = raid.isBonusWaveNext();
        int wave = raid.groupsSpawned + 1;
        raid.totalHealth = 0.0F;
        boolean leaderSet = false;
        if (raid.style == null) {
            raid.style = RaiderStyle.ofVillage(world, raid.centerX, raid.centerY, raid.centerZ, VILLAGE_RADIUS);
        }
        VillagerBiomeType style = raid.style;
        for (RaiderType type : RaiderType.values()) {
            int count = this
                .scaleCount(type.getSpawnCount(wave, raid.totalWaves, bonusWave, world.difficultySetting, world.rand));
            int riders = 0;
            for (int i = 0; i < count; ++i) {
                EntityCreature raider = type.create(world, style);
                boolean leader = !leaderSet && raider instanceof EntityRaider && ((EntityRaider) raider).canBeLeader();
                this.spawnRaider(world, raid, wave, raider, pos, leader);
                leaderSet |= leader;
                if (type == RaiderType.RAVAGER) {
                    EntityRaider rider = this.createRider(world, style, wave, riders++);
                    if (rider != null) {
                        this.spawnRaider(world, raid, wave, rider, pos, false);
                        rider.mountEntity(raider);
                    }
                }
            }
        }
        raid.nextSpawnPos = null;
        raid.groupsSpawned++;
        VillagerTradesBackport.debug(
            "Raid {} spawned wave {} with {} raiders dressed for {}",
            raid.id,
            raid.groupsSpawned,
            raid.members.size(),
            style);
    }

    private int scaleCount(int count) {
        return count <= 0 ? 0 : Math.max(1, Math.round(count * Config.raidSizePercent / 100.0F));
    }

    private EntityRaider createRider(World world, VillagerBiomeType style, int wave, int index) {
        if (wave == 5) {
            return ModEntities.create(EntityPillager.class, style, world);
        }
        if (wave >= 7) {
            return index == 0 ? ModEntities.create(EntityEvoker.class, style, world)
                : ModEntities.create(EntityVindicator.class, style, world);
        }
        return null;
    }

    private void spawnRaider(World world, Raid raid, int wave, EntityCreature raider, int[] pos, boolean leader) {
        raider.setLocationAndAngles(pos[0] + 0.5D, pos[1] + 1.0D, pos[2] + 0.5D, world.rand.nextFloat() * 360.0F, 0.0F);
        if (raider instanceof EntityRaider) {
            ((EntityRaider) raider).setSpawnReason(EntityRaider.SpawnReason.RAID);
        }
        raider.onSpawnWithEgg(null);
        if (raider instanceof EntityRaider) {
            ((EntityRaider) raider).applyRaidBuffs(raid, wave);
        }
        if (leader) {
            RaiderData.setLeader(raider, true);
        }
        this.joinRaid(raid, raider, wave);
        if (!world.spawnEntityInWorld(raider)) {
            raid.members.remove(raider.getUniqueID());
        }
    }

    /** 26.4 Raid.findRandomSpawnPos: closer to the village the longer the raiders search. */
    private int[] findSpawnPos(World world, Raid raid, int tries) {
        Random random = world.rand;
        int secondsLeft = raid.cooldownTicks / 20;
        float howFar = 0.22F * secondsLeft - 0.24F;
        int scatter = MathHelper.floor_float(howFar);
        float startAngle = random.nextFloat() * (float) Math.PI * 2.0F;
        for (int i = 0; i < tries; ++i) {
            float angle = startAngle + (float) Math.PI * i / 8.0F;
            int x = raid.centerX + MathHelper.floor_float(MathHelper.cos(angle) * 32.0F * howFar)
                + random.nextInt(3) * scatter;
            int z = raid.centerZ + MathHelper.floor_float(MathHelper.sin(angle) * 32.0F * howFar)
                + random.nextInt(3) * scatter;
            if (!world.checkChunksExist(x - 10, 0, z - 10, x + 10, 255, z + 10)) {
                continue;
            }
            int y = world.getHeightValue(x, z);
            if (y <= 0 || Math.abs(y - raid.centerY) > 96
                || secondsLeft > 7 && VillageLocator.isVillage(world, x, y, z)
                || !World.doesBlockHaveSolidTopSurface(world, x, y - 1, z)
                || world.getBlock(x, y, z)
                    .getMaterial()
                    .isLiquid()) {
                continue;
            }
            return new int[] { x, y, z };
        }
        return null;
    }

    /** Players near the raid hear the horn from the direction of the new wave. */
    private void playHorn(World world, Raid raid, int[] pos) {
        for (Object loaded : world.playerEntities) {
            if (!(loaded instanceof EntityPlayerMP)) {
                continue;
            }
            EntityPlayerMP player = (EntityPlayerMP) loaded;
            double dx = pos[0] + 0.5D - player.posX;
            double dz = pos[2] + 0.5D - player.posZ;
            double distance = Math.max(0.01D, Math.sqrt(dx * dx + dz * dz));
            if (distance > 64.0D && raid.getDistanceSq(player.posX, player.posZ) >= RAID_RADIUS_SQ) {
                continue;
            }
            player.playerNetServerHandler.sendPacket(
                new S29PacketSoundEffect(
                    "villagertradesbackport:event.raid.horn",
                    player.posX + 13.0D / distance * dx,
                    player.posY,
                    player.posZ + 13.0D / distance * dz,
                    64.0F,
                    1.0F));
        }
    }

    /** @return whether the dead entity belonged to a raid */
    public boolean onRaiderDied(EntityLivingBase dead, DamageSource source) {
        Raid raid = this.raids.get(RaiderData.getRaidId(dead));
        if (raid == null || raid.members.remove(dead.getUniqueID()) == null) {
            return false;
        }
        Entity killer = source != null ? source.getEntity() : null;
        if (killer instanceof EntityPlayer) {
            raid.heroes.add(killer.getUniqueID());
        }
        this.markDirty();
        return true;
    }

    /** Called periodically for players with Bad Omen: starts or strengthens a raid when they stand in a village. */
    public boolean tryTriggerRaid(EntityPlayerMP player) {
        World world = player.worldObj;
        int omenLevel = ModPotions.getBadOmenLevel(player);
        if (!Config.enableRaids || omenLevel <= 0 || world.difficultySetting == EnumDifficulty.PEACEFUL) {
            return false;
        }
        Raid raid = this.getRaidAt(player.posX, player.posZ);
        if (raid == null) {
            if (VillageRaids.isUnderRaid(world, player.posX, player.posZ)) {
                // Another mod raids the village, so the omen waits until that is over.
                return false;
            }
            int[] center = VillageLocator.findVillageCenter(
                world,
                MathHelper.floor_double(player.posX),
                MathHelper.floor_double(player.posY),
                MathHelper.floor_double(player.posZ));
            if (center == null) {
                return false;
            }
            raid = this.startRaid(world, center[0], center[1], center[2], omenLevel);
            if (raid == null) {
                return false;
            }
        } else if (raid.groupsSpawned == 0 || raid.omenLevel < Raid.MAX_OMEN_LEVEL) {
            raid.absorbOmen(omenLevel, world.difficultySetting);
        } else {
            // The raid is already at its strongest, so the omen stays for the next village.
            return false;
        }
        player.removePotionEffect(ModPotions.badOmen.id);
        this.markDirty();
        VillagerTradesBackport.debug(
            "Raid {} at {}, {}, {} has omen level {} and {} regular waves",
            raid.id,
            raid.centerX,
            raid.centerY,
            raid.centerZ,
            raid.omenLevel,
            raid.totalWaves);
        return true;
    }

    /** @return the new raid, or null when another raid is running there or it was prevented */
    public Raid startRaid(World world, int x, int y, int z, int omenLevel) {
        if (VillageRaids.isUnderRaid(world, x + 0.5D, z + 0.5D)) {
            return null;
        }
        Raid raid = new Raid(this.nextId, x, y, z, omenLevel, world.difficultySetting);
        if (MinecraftForge.EVENT_BUS.post(new VillageRaidEvent.Start(world, raid))) {
            return null;
        }
        this.nextId++;
        this.raids.put(raid.id, raid);
        this.markDirty();
        return raid;
    }

    /** Every player near a raid sees the bar of the closest one. */
    private void syncBars(World world) {
        for (Object loaded : new ArrayList<Object>(world.playerEntities)) {
            if (!(loaded instanceof EntityPlayerMP)) {
                continue;
            }
            EntityPlayerMP player = (EntityPlayerMP) loaded;
            Raid nearest = null;
            double best = RAID_RADIUS_SQ;
            for (Raid raid : this.raids.values()) {
                double distance = raid.getDistanceSq(player.posX, player.posZ);
                if (distance < best) {
                    best = distance;
                    nearest = raid;
                }
            }
            if (nearest != null) {
                ModNetwork.sendRaidBar(player, this.createBar(nearest));
                this.barViewers.add(player.getUniqueID());
            } else if (this.barViewers.remove(player.getUniqueID())) {
                ModNetwork.sendRaidBar(player, PacketSyncRaidBar.hidden());
            }
        }
    }

    private PacketSyncRaidBar createBar(Raid raid) {
        int alive = raid.getRaidersAlive();
        float progress = 0.0F;
        if (raid.isOngoing()) {
            progress = alive > 0 ? raid.getHealthFraction()
                : (Raid.WAVE_COOLDOWN - raid.cooldownTicks) / (float) Raid.WAVE_COOLDOWN;
        }
        return new PacketSyncRaidBar(raid.getStatus(), progress, alive <= LOW_RAIDER_COUNT ? alive : 0);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        this.raids.clear();
        this.nextId = Math.max(1, tag.getInteger("NextId"));
        NBTTagList list = tag.getTagList("Raids", 10);
        for (int i = 0; i < list.tagCount(); ++i) {
            Raid raid = Raid.readFromNBT(list.getCompoundTagAt(i));
            this.raids.put(raid.id, raid);
            this.nextId = Math.max(this.nextId, raid.id + 1);
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        NBTTagList list = new NBTTagList();
        for (Raid raid : this.raids.values()) {
            NBTTagCompound raidTag = new NBTTagCompound();
            raid.writeToNBT(raidTag);
            list.appendTag(raidTag);
        }
        tag.setTag("Raids", list);
        tag.setInteger("NextId", this.nextId);
    }
}
