package com.marrybye.villagertradesbackport.common.raid;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.village.Village;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

import com.marrybye.villagertradesbackport.Config;
import com.marrybye.villagertradesbackport.VillagerTradesBackport;
import com.marrybye.villagertradesbackport.common.compat.ModCompatItems;
import com.marrybye.villagertradesbackport.common.data.VillagerDataIEEP;
import com.marrybye.villagertradesbackport.common.network.ModNetwork;
import com.marrybye.villagertradesbackport.common.network.PacketSyncRaidBar;
import com.marrybye.villagertradesbackport.common.potion.ModPotions;
import com.marrybye.villagertradesbackport.common.trade.VillagerTradeManager;

/**
 * Per-dimension persistent raid manager. Handles Bad Omen village triggers, wave spawning from the configurable
 * enemy pool, raider tracking, victory/defeat, Hero of the Village rewards and the raid bar broadcast.
 */
public class RaidManager extends WorldSavedData {

    private static final String DATA_PREFIX = "vtb_raids_";
    private static final int CELEBRATION_TICKS = 600;
    private static final int POST_RAID_TICKS = 40;
    private static final int WAVE_COOLDOWN = 300;

    private final Map<Integer, Raid> raids = new HashMap<Integer, Raid>();
    private int nextId = 1;
    private transient int broadcastCounter;
    private transient boolean hadVisibleBar;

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

    public List<Raid> getRaids() {
        return new ArrayList<Raid>(this.raids.values());
    }

    public void tick(World world) {
        if (world == null || world.isRemote) {
            return;
        }
        if (!Config.enableRaids) {
            if (!this.raids.isEmpty()) {
                this.raids.clear();
                this.sendHidden(world);
                this.markDirty();
            }
            return;
        }
        if (this.raids.isEmpty()) {
            if (this.hadVisibleBar) {
                this.sendHidden(world);
                this.hadVisibleBar = false;
            }
            return;
        }
        Iterator<Map.Entry<Integer, Raid>> iterator = this.raids.entrySet()
            .iterator();
        boolean changed = false;
        while (iterator.hasNext()) {
            Raid raid = iterator.next()
                .getValue();
            boolean keep = this.tickRaid(world, raid);
            if (!keep) {
                iterator.remove();
                changed = true;
            }
        }
        if (changed || ++this.broadcastCounter % 10 == 0) {
            this.broadcastPrimary(world);
            if (changed) {
                this.markDirty();
            }
        }
        if (this.broadcastCounter % 10 == 0) {
            this.markDirty();
        }
    }

    private boolean tickRaid(World world, Raid raid) {
        if (raid.isStopped()) {
            return false;
        }
        if (raid.isOver()) {
            raid.celebrationTicks++;
            if (raid.celebrationTicks >= CELEBRATION_TICKS) {
                return false;
            }
            return true;
        }
        if (world.difficultySetting == EnumDifficulty.PEACEFUL) {
            raid.status = Raid.Status.STOPPED;
            return false;
        }
        if (!world.blockExists(raid.centerX, raid.centerY, raid.centerZ)) {
            return true;
        }
        raid.ticksActive++;
        if (raid.ticksActive >= 48000L) {
            raid.status = Raid.Status.STOPPED;
            return false;
        }
        int alive = this.countAliveRaiders(world, raid);
        if (raid.ticksActive % 20L == 0L && raid.groupsSpawned > 0) {
            if (!this.hasVillagersNear(world, raid.centerX, raid.centerY, raid.centerZ, 64.0D)) {
                this.markLoss(world, raid);
                return true;
            }
        }
        if (raid.waveActive && alive == 0) {
            raid.waveActive = false;
            if (raid.groupsSpawned < raid.totalWaves) {
                raid.raidCooldownTicks = WAVE_COOLDOWN;
            }
            this.broadcastPrimary(world);
        }
        if (raid.raidCooldownTicks > 0) {
            raid.raidCooldownTicks--;
            if (raid.raidCooldownTicks > 0) {
                return true;
            }
        }
        if (!raid.waveActive && alive == 0 && raid.hasMoreWaves()) {
            if (raid.spawnFailures > 40) {
                raid.status = Raid.Status.STOPPED;
                return false;
            }
            if (this.spawnWave(world, raid)) {
                raid.spawnFailures = 0;
            } else {
                raid.spawnFailures++;
            }
            this.broadcastPrimary(world);
            return true;
        }
        if (!raid.waveActive && alive == 0 && !raid.hasMoreWaves()) {
            raid.postRaidTicks++;
            if (raid.postRaidTicks >= POST_RAID_TICKS) {
                this.markVictory(world, raid);
            }
        }
        return true;
    }

    private void markLoss(World world, Raid raid) {
        raid.status = Raid.Status.LOSS;
        raid.celebrationTicks = 0;
        this.broadcastPrimary(world);
        VillagerTradesBackport.debug("Raid {} in dimension {} lost", raid.id, world.provider.dimensionId);
    }

    private void markVictory(World world, Raid raid) {
        raid.status = Raid.Status.VICTORY;
        raid.celebrationTicks = 0;
        raid.heroesOfTheVillage.addAll(this.collectNearbyPlayers(world, raid, 64.0D));
        for (UUID heroId : raid.heroesOfTheVillage) {
            EntityPlayer player = this.findPlayer(world, heroId);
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
        world.playSoundEffect(
            raid.centerX + 0.5D,
            raid.centerY + 0.5D,
            raid.centerZ + 0.5D,
            "random.levelup",
            1.0F,
            1.0F);
        this.broadcastPrimary(world);
        VillagerTradesBackport.debug(
            "Raid {} in dimension {} won by {} heroes",
            raid.id,
            world.provider.dimensionId,
            raid.heroesOfTheVillage.size());
    }

    private boolean spawnWave(World world, Raid raid) {
        int[] spawn = this.findSpawnPos(world, raid);
        if (spawn == null) {
            return false;
        }
        List<String> pool = RaidWaveConfig.getEnemyPool();
        Random random = world.rand;
        int count = Math.max(1, Config.raidEnemiesPerWave);
        int spawned = 0;
        raid.waveTotal = 0;
        for (int i = 0; i < count; ++i) {
            String key = pool.get(random.nextInt(pool.size()));
            Entity entity = RaidWaveConfig.createRaider(world, key, i);
            if (!(entity instanceof EntityLivingBase)) {
                continue;
            }
            EntityLivingBase raider = (EntityLivingBase) entity;
            double offsetX = (random.nextDouble() - 0.5D) * 4.0D;
            double offsetZ = (random.nextDouble() - 0.5D) * 4.0D;
            raider.setPosition(spawn[0] + 0.5D + offsetX, spawn[1] + 0.5D, spawn[2] + 0.5D + offsetZ);
            boolean leader = (i == 0);
            this.equipRaider(raider, raid, leader, random);
            int amplifier = Math.min(2, (raid.groupsSpawned / 2) + (raid.omenLevel - 1) / 2);
            raider.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 12000, Math.min(1, amplifier)));
            raider.addPotionEffect(new PotionEffect(Potion.resistance.id, 12000, Math.min(1, amplifier / 2)));
            if (leader) {
                if (raider instanceof net.minecraft.entity.EntityLiving) {
                    ((net.minecraft.entity.EntityLiving) raider).setCustomNameTag("Raid Captain");
                }
                raider.getEntityData()
                    .setBoolean("VTB_RaidCaptain", true);
            }
            raider.getEntityData()
                .setBoolean("VTB_RaidRaider", true);
            if (world.spawnEntityInWorld(raider)) {
                raid.raiders.add(raider.getUniqueID());
                raid.waveTotal++;
                spawned++;
            }
        }
        if (spawned > 0) {
            raid.groupsSpawned++;
            raid.waveActive = true;
            raid.raidCooldownTicks = 0;
            raid.postRaidTicks = 0;
            world.playSoundEffect(spawn[0] + 0.5D, spawn[1] + 0.5D, spawn[2] + 0.5D, "random.explode", 0.6F, 0.8F);
            VillagerTradesBackport.debug(
                "Raid {} spawned wave {}/{} with {} raiders",
                raid.id,
                raid.groupsSpawned,
                raid.totalWaves,
                spawned);
            return true;
        }
        return false;
    }

    private void equipRaider(EntityLivingBase raider, Raid raid, boolean leader, Random random) {
        ItemStack weapon;
        if (raider instanceof EntitySkeleton) {
            weapon = new ItemStack(Items.bow);
        } else if (leader) {
            ItemStack banner = ModCompatItems.getBanner(1, 14);
            weapon = banner != null ? banner : new ItemStack(Items.iron_sword);
        } else {
            int tier = Math.min(2, raid.groupsSpawned / 2);
            weapon = new ItemStack(tier >= 2 ? Items.iron_sword : Items.stone_sword);
        }
        raider.setCurrentItemOrArmor(0, weapon);
        int armorTier = Math.min(3, raid.groupsSpawned / 2 + (raid.omenLevel - 1) / 2);
        if (armorTier > 0 || random.nextInt(2) == 0) {
            ItemStack boots;
            ItemStack leggings;
            ItemStack chest;
            ItemStack helmet;
            if (armorTier >= 3) {
                boots = new ItemStack(Items.iron_boots);
                leggings = new ItemStack(Items.iron_leggings);
                chest = new ItemStack(Items.iron_chestplate);
                helmet = new ItemStack(Items.iron_helmet);
            } else if (armorTier == 2) {
                boots = new ItemStack(Items.chainmail_boots);
                leggings = new ItemStack(Items.chainmail_leggings);
                chest = new ItemStack(Items.chainmail_chestplate);
                helmet = new ItemStack(Items.chainmail_helmet);
            } else {
                boots = new ItemStack(Items.leather_boots);
                leggings = new ItemStack(Items.leather_leggings);
                chest = new ItemStack(Items.leather_chestplate);
                helmet = new ItemStack(Items.leather_helmet);
            }
            raider.setCurrentItemOrArmor(1, boots);
            raider.setCurrentItemOrArmor(2, leggings);
            raider.setCurrentItemOrArmor(3, chest);
            raider.setCurrentItemOrArmor(4, helmet);
        }
    }

    private int[] findSpawnPos(World world, Raid raid) {
        for (int attempt = 0; attempt < 16; ++attempt) {
            double angle = world.rand.nextDouble() * Math.PI * 2.0D;
            double radius = 20.0D + world.rand.nextDouble() * 12.0D;
            int x = raid.centerX + (int) Math.round(Math.cos(angle) * radius);
            int z = raid.centerZ + (int) Math.round(Math.sin(angle) * radius);
            if (!world.blockExists(x, raid.centerY, z)) {
                continue;
            }
            int y = world.getHeightValue(x, z);
            if (y <= 0 || y >= 254) {
                continue;
            }
            Block below = world.getBlock(x, y - 1, z);
            if (below != null && below != Blocks.air
                && below.getMaterial()
                    .isSolid()) {
                return new int[] { x, y, z };
            }
        }
        if (world.blockExists(raid.centerX, raid.centerY, raid.centerZ)) {
            int y = world.getHeightValue(raid.centerX, raid.centerZ);
            if (y > 0 && y < 254) {
                return new int[] { raid.centerX, y, raid.centerZ };
            }
        }
        return null;
    }

    private int countAliveRaiders(World world, Raid raid) {
        if (raid.raiders.isEmpty()) {
            return 0;
        }
        Map<UUID, EntityLivingBase> aliveById = new HashMap<UUID, EntityLivingBase>();
        @SuppressWarnings("unchecked")
        List<Entity> loaded = world.loadedEntityList;
        for (Entity entity : loaded) {
            if (entity instanceof EntityLivingBase && entity.isEntityAlive()) {
                aliveById.put(entity.getUniqueID(), (EntityLivingBase) entity);
            }
        }
        Iterator<UUID> iterator = raid.raiders.iterator();
        int alive = 0;
        while (iterator.hasNext()) {
            UUID id = iterator.next();
            EntityLivingBase entity = aliveById.get(id);
            if (entity != null && entity.isEntityAlive()) {
                alive++;
            } else {
                iterator.remove();
            }
        }
        return alive;
    }

    private boolean hasVillagersNear(World world, double x, double y, double z, double radius) {
        @SuppressWarnings("unchecked")
        List<EntityVillager> villagers = world.getEntitiesWithinAABB(
            EntityVillager.class,
            AxisAlignedBB.getBoundingBox(x - radius, y - 32, z - radius, x + radius, y + 32, z + radius));
        for (EntityVillager villager : villagers) {
            if (villager.isEntityAlive()) {
                return true;
            }
        }
        return false;
    }

    private List<UUID> collectNearbyPlayers(World world, Raid raid, double radius) {
        List<UUID> ids = new ArrayList<UUID>();
        @SuppressWarnings("unchecked")
        List<EntityPlayer> players = world.getEntitiesWithinAABB(
            EntityPlayer.class,
            AxisAlignedBB.getBoundingBox(
                raid.centerX - radius,
                raid.centerY - 32,
                raid.centerZ - radius,
                raid.centerX + radius,
                raid.centerY + 32,
                raid.centerZ + radius));
        for (EntityPlayer player : players) {
            if (player.isEntityAlive()) {
                ids.add(player.getUniqueID());
            }
        }
        return ids;
    }

    private EntityPlayer findPlayer(World world, UUID id) {
        @SuppressWarnings("unchecked")
        List<EntityPlayer> players = world.playerEntities;
        for (EntityPlayer player : players) {
            if (id.equals(player.getUniqueID())) {
                return player;
            }
        }
        return null;
    }

    public boolean onRaiderKilled(World world, EntityLivingBase dead, DamageSource source) {
        if (world == null || world.isRemote || dead == null) {
            return false;
        }
        UUID deadId = dead.getUniqueID();
        for (Raid raid : this.raids.values()) {
            if (raid.isOngoing() && raid.raiders.contains(deadId)) {
                if (source != null) {
                    Entity killer = source.getEntity();
                    if (killer instanceof EntityPlayer) {
                        raid.addHero(killer.getUniqueID());
                    }
                }
                this.markDirty();
                return true;
            }
        }
        return false;
    }

    /** Called periodically from the player tick handler for players with Bad Omen. */
    public boolean tryTriggerRaid(EntityPlayerMP player) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote) {
            return false;
        }
        World world = player.worldObj;
        if (!Config.enableRaids || world.difficultySetting == EnumDifficulty.PEACEFUL || ModPotions.badOmen == null) {
            return false;
        }
        int omenLevel = ModPotions.getBadOmenLevel(player);
        if (omenLevel <= 0) {
            return false;
        }
        int[] center = this.findVillageCenter(player);
        if (center == null) {
            return false;
        }
        Raid existing = null;
        for (Raid raid : this.raids.values()) {
            if (raid.isOngoing()) {
                double dx = raid.centerX - center[0];
                double dz = raid.centerZ - center[2];
                if (dx * dx + dz * dz <= 96.0D * 96.0D) {
                    existing = raid;
                    break;
                }
            }
        }
        if (existing != null) {
            existing.omenLevel = Math.min(5, existing.omenLevel + omenLevel);
            existing.totalWaves = RaidWaveConfig.getTotalWaves(world, existing.omenLevel);
            player.removePotionEffect(ModPotions.badOmen.id);
            this.broadcastPrimary(world);
            this.markDirty();
            VillagerTradesBackport.debug("Extended raid {} to omen level {}", existing.id, existing.omenLevel);
            return true;
        }
        int totalWaves = RaidWaveConfig.getTotalWaves(world, omenLevel);
        if (totalWaves <= 0) {
            return false;
        }
        Raid raid = new Raid(this.nextId++, center[0], center[1], center[2], omenLevel, totalWaves);
        this.raids.put(raid.id, raid);
        player.removePotionEffect(ModPotions.badOmen.id);
        this.markDirty();
        this.broadcastPrimary(world);
        VillagerTradesBackport.debug(
            "Started raid {} at {}, {}, {} (omen={}, waves={})",
            raid.id,
            raid.centerX,
            raid.centerY,
            raid.centerZ,
            raid.omenLevel,
            raid.totalWaves);
        return true;
    }

    private int[] findVillageCenter(EntityPlayer player) {
        World world = player.worldObj;
        int px = MathHelper.floor_double(player.posX);
        int py = MathHelper.floor_double(player.posY);
        int pz = MathHelper.floor_double(player.posZ);
        if (world.villageCollectionObj != null) {
            @SuppressWarnings("unchecked")
            List<Village> villages = world.villageCollectionObj.getVillageList();
            for (Village village : villages) {
                if (village != null && village.isInRange(px, py, pz)) {
                    net.minecraft.util.ChunkCoordinates center = village.getCenter();
                    return new int[] { center.posX, center.posY, center.posZ };
                }
            }
        }
        @SuppressWarnings("unchecked")
        List<EntityVillager> nearby = world
            .getEntitiesWithinAABB(EntityVillager.class, player.boundingBox.expand(32.0D, 16.0D, 32.0D));
        double sumX = 0.0D;
        double sumY = 0.0D;
        double sumZ = 0.0D;
        int jobVillagers = 0;
        int anyVillagers = 0;
        for (EntityVillager villager : nearby) {
            if (!villager.isEntityAlive()) {
                continue;
            }
            anyVillagers++;
            VillagerDataIEEP data = VillagerTradeManager.getData(villager);
            if (data.hasJobSite()) {
                sumX += villager.posX;
                sumY += villager.posY;
                sumZ += villager.posZ;
                jobVillagers++;
            }
        }
        if (jobVillagers > 0) {
            return new int[] { MathHelper.floor_double(sumX / jobVillagers),
                MathHelper.floor_double(sumY / jobVillagers), MathHelper.floor_double(sumZ / jobVillagers) };
        }
        if (anyVillagers > 0 && this.hasNearbyBed(world, px, py, pz, 24)) {
            return new int[] { px, py, pz };
        }
        return null;
    }

    private boolean hasNearbyBed(World world, int x, int y, int z, int radius) {
        for (int dx = -radius; dx <= radius; dx += 2) {
            for (int dz = -radius; dz <= radius; dz += 2) {
                for (int dy = -6; dy <= 6; dy += 2) {
                    int bx = x + dx;
                    int by = y + dy;
                    int bz = z + dz;
                    if (!world.blockExists(bx, by, bz)) {
                        continue;
                    }
                    if (world.getBlock(bx, by, bz) == Blocks.bed) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void broadcastPrimary(World world) {
        Raid primary = null;
        for (Raid raid : this.raids.values()) {
            if (!raid.isStopped()) {
                if (primary == null || (!raid.isOver() && primary.isOver())) {
                    primary = raid;
                }
            }
        }
        if (primary == null) {
            this.sendHidden(world);
            return;
        }
        int alive = primary.isOngoing() ? this.countAliveRaiders(world, primary) : 0;
        PacketSyncRaidBar packet = new PacketSyncRaidBar(
            true,
            primary.status.ordinal(),
            primary.groupsSpawned,
            primary.totalWaves,
            primary.waveTotal,
            alive,
            primary.raidCooldownTicks,
            primary.omenLevel);
        ModNetwork.sendRaidBarToDimension(packet, world.provider.dimensionId);
        this.hadVisibleBar = true;
    }

    private void sendHidden(World world) {
        ModNetwork.sendRaidBarToDimension(PacketSyncRaidBar.hidden(), world.provider.dimensionId);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        this.raids.clear();
        NBTTagList list = tag.getTagList("Raids", 10);
        for (int i = 0; i < list.tagCount(); ++i) {
            Raid raid = Raid.readFromNBT(list.getCompoundTagAt(i));
            this.raids.put(raid.id, raid);
        }
        this.nextId = Math.max(1, tag.getInteger("NextId"));
        for (Raid raid : this.raids.values()) {
            if (raid.id >= this.nextId) {
                this.nextId = raid.id + 1;
            }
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
