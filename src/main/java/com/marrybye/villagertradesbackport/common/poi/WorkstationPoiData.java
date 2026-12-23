package com.marrybye.villagertradesbackport.common.poi;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.block.Block;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;
import com.marrybye.villagertradesbackport.common.data.VillagerDataIEEP;
import com.marrybye.villagertradesbackport.common.trade.VillagerProfession;
import com.marrybye.villagertradesbackport.common.trade.WorkstationRegistry;

/**
 * Per-dimension workstation point-of-interest index. Entries are grouped by chunk, persisted in world data, kept
 * current by place/break events, verified lazily without loading chunks and filled in by an incremental section
 * scanner for pre-generated villages.
 */
public class WorkstationPoiData extends WorldSavedData {

    private static final String DATA_PREFIX = "vtb_poi_";
    private static final int SCAN_INTERVAL = 2;
    /** Scanned sections are looked at again after this time, so blocks set without a place event are still found. */
    private static final long RESCAN_TICKS = 6000L;
    private static final int OWNER_CHECK_INTERVAL = 600;
    /** Loaded area around a workstation in which its owner is expected; matches the villager search radius. */
    private static final int OWNER_CHECK_RADIUS = 48;
    private static final int OWNER_MISSES_BEFORE_RELEASE = 3;

    private final Map<Long, PoiEntry> entriesByPos = new HashMap<Long, PoiEntry>();
    private final Map<Long, List<PoiEntry>> entriesByChunk = new HashMap<Long, List<PoiEntry>>();
    private final transient Map<Long, Long> scannedSections = new HashMap<Long, Long>();
    private final transient Map<Long, Integer> ownerMisses = new HashMap<Long, Integer>();
    private final transient Set<Long> queuedChunks = new HashSet<Long>();
    private final transient Deque<ScanRequest> scanQueue = new ArrayDeque<ScanRequest>();
    private final transient Set<Long> pendingBlockChecks = new HashSet<Long>();
    private transient int scanCooldown;
    private transient int ownerCheckCooldown = OWNER_CHECK_INTERVAL;
    private transient int registryRevision = WorkstationRegistry.getRevision();

    public WorkstationPoiData(String name) {
        super(name);
    }

    public static WorkstationPoiData get(World world) {
        if (world == null || world.isRemote || world.perWorldStorage == null) {
            return null;
        }
        String name = DATA_PREFIX + world.provider.dimensionId;
        WorldSavedData data = world.perWorldStorage.loadData(WorkstationPoiData.class, name);
        if (!(data instanceof WorkstationPoiData)) {
            WorkstationPoiData created = new WorkstationPoiData(name);
            world.perWorldStorage.setData(name, created);
            return created;
        }
        return (WorkstationPoiData) data;
    }

    public static long posKey(int x, int y, int z) {
        return ((long) (x & 0x3FFFFFF) << 38) | ((long) (z & 0x3FFFFFF) << 12) | (y & 0xFFF);
    }

    private static long chunkKey(int cx, int cz) {
        return ((long) cx << 32) ^ (cz & 0xFFFFFFFFL);
    }

    private static int posKeyX(long key) {
        int value = (int) ((key >>> 38) & 0x3FFFFFF);
        if ((value & 0x2000000) != 0) {
            value |= ~0x3FFFFFF;
        }
        return value;
    }

    private static int posKeyZ(long key) {
        int value = (int) ((key >>> 12) & 0x3FFFFFF);
        if ((value & 0x2000000) != 0) {
            value |= ~0x3FFFFFF;
        }
        return value;
    }

    private static int posKeyY(long key) {
        return (int) (key & 0xFFF);
    }

    private void putEntry(PoiEntry entry) {
        long key = posKey(entry.x, entry.y, entry.z);
        PoiEntry old = this.entriesByPos.put(key, entry);
        if (old != null && old != entry) {
            long oldChunk = chunkKey(old.x >> 4, old.z >> 4);
            List<PoiEntry> list = this.entriesByChunk.get(oldChunk);
            if (list != null) {
                list.remove(old);
            }
        }
        long chunk = chunkKey(entry.x >> 4, entry.z >> 4);
        List<PoiEntry> list = this.entriesByChunk.get(chunk);
        if (list == null) {
            list = new ArrayList<PoiEntry>();
            this.entriesByChunk.put(chunk, list);
        }
        if (!list.contains(entry)) {
            list.add(entry);
        }
    }

    private void removeEntryKey(long key) {
        PoiEntry removed = this.entriesByPos.remove(key);
        if (removed != null) {
            long chunk = chunkKey(removed.x >> 4, removed.z >> 4);
            List<PoiEntry> list = this.entriesByChunk.get(chunk);
            if (list != null) {
                list.remove(removed);
                if (list.isEmpty()) {
                    this.entriesByChunk.remove(chunk);
                }
            }
            this.markDirty();
        }
    }

    /** Updates one block position from the world state. Returns the previous entry if any. */
    public PoiEntry onBlockChanged(World world, int x, int y, int z) {
        if (world == null || world.isRemote || !world.blockExists(x, y, z)) {
            return null;
        }
        Block block = world.getBlock(x, y, z);
        int meta = world.getBlockMetadata(x, y, z);
        VillagerProfession profession = WorkstationRegistry.getProfession(block, meta);
        long key = posKey(x, y, z);
        PoiEntry existing = this.entriesByPos.get(key);
        if (profession == null || !profession.isRealProfession()) {
            if (existing != null) {
                this.removeEntryKey(key);
            }
            return existing;
        }
        if (existing == null) {
            PoiEntry entry = new PoiEntry(x, y, z, profession, null);
            this.putEntry(entry);
            this.markDirty();
            return null;
        }
        if (existing.profession != profession) {
            existing.profession = profession;
            this.markDirty();
        }
        return null;
    }

    public PoiEntry removePoi(int x, int y, int z) {
        long key = posKey(x, y, z);
        PoiEntry removed = this.entriesByPos.get(key);
        if (removed != null) {
            this.removeEntryKey(key);
        }
        return removed;
    }

    public PoiEntry getPoiAt(World world, int x, int y, int z) {
        PoiEntry entry = this.entriesByPos.get(posKey(x, y, z));
        if (entry == null) {
            return null;
        }
        if (!this.verify(world, entry)) {
            this.removeEntryKey(posKey(x, y, z));
            return null;
        }
        return entry;
    }

    private boolean verify(World world, PoiEntry entry) {
        if (world == null || world.isRemote) {
            return true;
        }
        if (!world.blockExists(entry.x, entry.y, entry.z)) {
            return true;
        }
        Block block = world.getBlock(entry.x, entry.y, entry.z);
        int meta = world.getBlockMetadata(entry.x, entry.y, entry.z);
        VillagerProfession actual = WorkstationRegistry.getProfession(block, meta);
        return actual != null && actual == entry.profession;
    }

    public boolean claim(PoiEntry entry, UUID villagerId) {
        if (entry == null || villagerId == null) {
            return false;
        }
        PoiEntry stored = this.entriesByPos.get(posKey(entry.x, entry.y, entry.z));
        if (stored == null) {
            return false;
        }
        if (stored.ownerVillagerId != null && !stored.ownerVillagerId.equals(villagerId)) {
            return false;
        }
        stored.ownerVillagerId = villagerId;
        this.markDirty();
        return true;
    }

    public void release(PoiEntry entry, UUID villagerId) {
        if (entry == null) {
            return;
        }
        PoiEntry stored = this.entriesByPos.get(posKey(entry.x, entry.y, entry.z));
        if (stored != null
            && (villagerId == null || stored.ownerVillagerId == null || stored.ownerVillagerId.equals(villagerId))) {
            stored.ownerVillagerId = null;
            this.markDirty();
        }
    }

    public boolean releaseOwner(UUID villagerId) {
        if (villagerId == null) {
            return false;
        }
        boolean changed = false;
        for (PoiEntry entry : this.entriesByPos.values()) {
            if (villagerId.equals(entry.ownerVillagerId)) {
                entry.ownerVillagerId = null;
                changed = true;
            }
        }
        if (changed) {
            this.markDirty();
        }
        return changed;
    }

    /** Every workstation with an owner within the horizontal radius. */
    public List<PoiEntry> getClaimedNear(int x, int z, int radius) {
        List<PoiEntry> result = new ArrayList<PoiEntry>();
        for (int cx = (x - radius) >> 4; cx <= (x + radius) >> 4; ++cx) {
            for (int cz = (z - radius) >> 4; cz <= (z + radius) >> 4; ++cz) {
                List<PoiEntry> list = this.entriesByChunk.get(chunkKey(cx, cz));
                if (list == null) {
                    continue;
                }
                for (PoiEntry entry : list) {
                    int dx = entry.x - x;
                    int dz = entry.z - z;
                    if (entry.isClaimed() && dx * dx + dz * dz <= radius * radius) {
                        result.add(entry);
                    }
                }
            }
        }
        return result;
    }

    public PoiEntry findNearestUnclaimed(World world, double x, double y, double z, int radius,
        VillagerProfession required, UUID selfId, Set<Long> excluded) {
        if (world == null || world.isRemote) {
            return null;
        }
        int minChunkX = ((int) Math.floor(x - radius)) >> 4;
        int maxChunkX = ((int) Math.floor(x + radius)) >> 4;
        int minChunkZ = ((int) Math.floor(z - radius)) >> 4;
        int maxChunkZ = ((int) Math.floor(z + radius)) >> 4;
        double bestDistanceSq = (double) radius * radius;
        PoiEntry best = null;
        int sampleY = Math.max(0, Math.min(255, (int) Math.floor(y)));
        for (int cx = minChunkX; cx <= maxChunkX; ++cx) {
            for (int cz = minChunkZ; cz <= maxChunkZ; ++cz) {
                long chunk = chunkKey(cx, cz);
                List<PoiEntry> list = this.entriesByChunk.get(chunk);
                if (list == null || list.isEmpty()) {
                    continue;
                }
                if (!world.blockExists(cx << 4, sampleY, cz << 4)) {
                    continue;
                }
                Iterator<PoiEntry> iterator = list.iterator();
                while (iterator.hasNext()) {
                    PoiEntry entry = iterator.next();
                    if (entry.ownerVillagerId != null && !entry.ownerVillagerId.equals(selfId)) {
                        continue;
                    }
                    if (required != null && entry.profession != required) {
                        continue;
                    }
                    if (excluded.contains(posKey(entry.x, entry.y, entry.z))) {
                        continue;
                    }
                    if (!world.blockExists(entry.x, entry.y, entry.z)) {
                        continue;
                    }
                    Block block = world.getBlock(entry.x, entry.y, entry.z);
                    int meta = world.getBlockMetadata(entry.x, entry.y, entry.z);
                    VillagerProfession actual = WorkstationRegistry.getProfession(block, meta);
                    if (actual == null || actual != entry.profession) {
                        iterator.remove();
                        this.entriesByPos.remove(posKey(entry.x, entry.y, entry.z));
                        this.markDirty();
                        continue;
                    }
                    double dx = entry.x + 0.5D - x;
                    double dy = entry.y + 0.5D - y;
                    double dz = entry.z + 0.5D - z;
                    double distanceSq = dx * dx + dy * dy + dz * dz;
                    if (distanceSq <= bestDistanceSq) {
                        bestDistanceSq = distanceSq;
                        best = entry;
                    }
                }
            }
        }
        return best;
    }

    /** Queues a chunk section around the search centre for an incremental background scan. */
    public void requestScanAround(World world, double x, double y, double z, int radius) {
        if (world == null || world.isRemote) {
            return;
        }
        int ySection = Math.max(0, Math.min(15, ((int) Math.floor(y)) >> 4));
        int minChunkX = ((int) Math.floor(x - radius)) >> 4;
        int maxChunkX = ((int) Math.floor(x + radius)) >> 4;
        int minChunkZ = ((int) Math.floor(z - radius)) >> 4;
        int maxChunkZ = ((int) Math.floor(z + radius)) >> 4;
        if (this.scanQueue.size() > 128) {
            return;
        }
        int centerX = ((int) Math.floor(x)) >> 4;
        int centerZ = ((int) Math.floor(z)) >> 4;
        // Prefer the current chunk first, then the surrounding chunks.
        this.enqueueChunk(world, centerX, centerZ, ySection);
        for (int cx = minChunkX; cx <= maxChunkX; ++cx) {
            for (int cz = minChunkZ; cz <= maxChunkZ; ++cz) {
                if (cx == centerX && cz == centerZ) {
                    continue;
                }
                this.enqueueChunk(world, cx, cz, ySection);
                if (this.scanQueue.size() > 128) {
                    return;
                }
            }
        }
    }

    private void enqueueChunk(World world, int cx, int cz, int ySection) {
        long chunk = chunkKey(cx, cz);
        if (this.queuedChunks.contains(chunk)) {
            return;
        }
        if (!world.blockExists(cx << 4, ySection << 4, cz << 4)) {
            return;
        }
        if (this.isChunkFullyScanned(world, chunk)) {
            return;
        }
        this.queuedChunks.add(chunk);
        this.scanQueue.add(new ScanRequest(cx, cz, ySection));
    }

    private boolean isSectionScanned(World world, long chunk, int section) {
        Long scannedAt = this.scannedSections.get((chunk << 4) | section);
        return scannedAt != null && world.getTotalWorldTime() - scannedAt < RESCAN_TICKS;
    }

    private boolean isChunkFullyScanned(World world, long chunk) {
        for (int section = 0; section < 16; ++section) {
            if (!this.isSectionScanned(world, chunk, section)) {
                return false;
            }
        }
        return true;
    }

    public void queueBlockCheck(int x, int y, int z) {
        this.pendingBlockChecks.add(posKey(x, y, z));
    }

    /** Called once per server world tick from the event handler. */
    public void tick(World world) {
        if (world == null || world.isRemote) {
            return;
        }
        if (!this.pendingBlockChecks.isEmpty()) {
            List<Long> keys = new ArrayList<Long>(this.pendingBlockChecks);
            this.pendingBlockChecks.clear();
            for (Long key : keys) {
                int x = posKeyX(key);
                int y = posKeyY(key);
                int z = posKeyZ(key);
                if (world.blockExists(x, y, z)) {
                    this.onBlockChanged(world, x, y, z);
                }
            }
        }
        if (this.registryRevision != WorkstationRegistry.getRevision()) {
            this.registryRevision = WorkstationRegistry.getRevision();
            this.scannedSections.clear();
        }
        if (--this.ownerCheckCooldown <= 0) {
            this.ownerCheckCooldown = OWNER_CHECK_INTERVAL;
            this.releaseStaleOwners(world);
            this.dropExpiredScans(world);
        }
        if (this.scanCooldown > 0) {
            --this.scanCooldown;
            return;
        }
        ScanRequest request = this.scanQueue.poll();
        if (request == null) {
            return;
        }
        this.scanCooldown = SCAN_INTERVAL;
        this.queuedChunks.remove(chunkKey(request.chunkX, request.chunkZ));
        this.scanOneSection(world, request);
    }

    /**
     * Frees workstations whose owner no longer exists. Villagers can vanish without a death event, for example through
     * a dimension change or when another mod replaces the entity.
     */
    private void releaseStaleOwners(World world) {
        Map<UUID, EntityVillager> loaded = null;
        for (Map.Entry<Long, PoiEntry> mapEntry : this.entriesByPos.entrySet()) {
            PoiEntry entry = mapEntry.getValue();
            if (entry.ownerVillagerId == null) {
                this.ownerMisses.remove(mapEntry.getKey());
                continue;
            }
            if (loaded == null) {
                loaded = new HashMap<UUID, EntityVillager>();
                for (Object entity : world.loadedEntityList) {
                    if (entity instanceof EntityVillager && ((EntityVillager) entity).isEntityAlive()) {
                        loaded.put(((EntityVillager) entity).getUniqueID(), (EntityVillager) entity);
                    }
                }
            }
            EntityVillager owner = loaded.get(entry.ownerVillagerId);
            if (owner != null) {
                this.ownerMisses.remove(mapEntry.getKey());
                if (!VillagerDataIEEP.get(owner)
                    .isJobSiteAt(entry.x, entry.y, entry.z)) {
                    this.releaseStale(entry);
                }
                continue;
            }
            if (!world.checkChunksExist(
                entry.x - OWNER_CHECK_RADIUS,
                entry.y,
                entry.z - OWNER_CHECK_RADIUS,
                entry.x + OWNER_CHECK_RADIUS,
                entry.y,
                entry.z + OWNER_CHECK_RADIUS)) {
                continue;
            }
            Integer misses = this.ownerMisses.get(mapEntry.getKey());
            int count = misses == null ? 1 : misses + 1;
            if (count >= OWNER_MISSES_BEFORE_RELEASE) {
                this.ownerMisses.remove(mapEntry.getKey());
                this.releaseStale(entry);
            } else {
                this.ownerMisses.put(mapEntry.getKey(), count);
            }
        }
    }

    private void releaseStale(PoiEntry entry) {
        VillagerTradesBackport.debug("Released stale workstation at {}, {}, {}", entry.x, entry.y, entry.z);
        entry.ownerVillagerId = null;
        this.markDirty();
    }

    private void dropExpiredScans(World world) {
        long now = world.getTotalWorldTime();
        Iterator<Long> iterator = this.scannedSections.values()
            .iterator();
        while (iterator.hasNext()) {
            if (now - iterator.next() >= RESCAN_TICKS) {
                iterator.remove();
            }
        }
    }

    private void scanOneSection(World world, ScanRequest request) {
        long chunkKey = chunkKey(request.chunkX, request.chunkZ);
        if (!world.blockExists(request.chunkX << 4, 0, request.chunkZ << 4)) {
            return;
        }
        Chunk chunk = world.getChunkFromChunkCoords(request.chunkX, request.chunkZ);
        long now = world.getTotalWorldTime();
        ExtendedBlockStorage[] storages = chunk.getBlockStorageArray();
        for (int section = 0; section < 16; ++section) {
            if (chunk.isEmpty() || section >= storages.length || storages[section] == null) {
                this.scannedSections.put((chunkKey << 4) | section, now);
            }
        }
        int chosen = -1;
        for (int offset = 0; offset < 16; ++offset) {
            int up = request.ySection + offset;
            if (up < 16 && !this.isSectionScanned(world, chunkKey, up)) {
                chosen = up;
                break;
            }
            int down = request.ySection - offset;
            if (offset > 0 && down >= 0 && !this.isSectionScanned(world, chunkKey, down)) {
                chosen = down;
                break;
            }
        }
        if (chosen < 0) {
            return;
        }
        int baseX = request.chunkX << 4;
        int baseZ = request.chunkZ << 4;
        int baseY = chosen << 4;
        int found = 0;
        for (int y = baseY; y < baseY + 16 && y < 256; ++y) {
            for (int lx = 0; lx < 16; ++lx) {
                for (int lz = 0; lz < 16; ++lz) {
                    Block block = chunk.getBlock(lx, y, lz);
                    if (block == null || block == Blocks.air) {
                        continue;
                    }
                    int meta = chunk.getBlockMetadata(lx, y, lz);
                    VillagerProfession profession = WorkstationRegistry.getProfession(block, meta);
                    if (profession != null && profession.isRealProfession()) {
                        this.onBlockChanged(world, baseX + lx, y, baseZ + lz);
                        ++found;
                    }
                }
            }
        }
        this.scannedSections.put((chunkKey << 4) | chosen, now);
        if (found > 0) {
            VillagerTradesBackport.debug(
                "POI scan found {} workstations in chunk {},{} section {}",
                found,
                request.chunkX,
                request.chunkZ,
                chosen);
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        this.entriesByPos.clear();
        this.entriesByChunk.clear();
        NBTTagList list = tag.getTagList("Entries", 10);
        for (int i = 0; i < list.tagCount(); ++i) {
            PoiEntry entry = PoiEntry.readFromNBT(list.getCompoundTagAt(i));
            if (entry.profession != null && entry.profession.isRealProfession()) {
                this.putEntry(entry);
            }
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        NBTTagList list = new NBTTagList();
        for (PoiEntry entry : this.entriesByPos.values()) {
            NBTTagCompound entryTag = new NBTTagCompound();
            entry.writeToNBT(entryTag);
            list.appendTag(entryTag);
        }
        tag.setTag("Entries", list);
    }

    private static final class ScanRequest {

        final int chunkX;
        final int chunkZ;
        final int ySection;

        ScanRequest(int chunkX, int chunkZ, int ySection) {
            this.chunkX = chunkX;
            this.chunkZ = chunkZ;
            this.ySection = ySection;
        }
    }
}
