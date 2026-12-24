package com.marrybye.villagertradesbackport.common.reputation;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import com.marrybye.villagertradesbackport.api.GossipType;

/**
 * Per-villager gossip storage and reputation calculation. Mirrors the 1.14+ GossipContainer rules: values are clamped
 * to the type maximum, discarded below 2, decayed once per Minecraft day and transferred between villagers with the
 * per-transfer decay.
 */
public class VillagerGossipManager {

    public static final int DISCARD_THRESHOLD = 2;

    private final Map<UUID, EnumMap<GossipType, Integer>> gossips = new HashMap<UUID, EnumMap<GossipType, Integer>>();

    public void add(UUID target, GossipType type, int amount) {
        if (target == null || type == null) {
            return;
        }
        EnumMap<GossipType, Integer> map = this.gossips.get(target);
        if (map == null) {
            map = new EnumMap<GossipType, Integer>(GossipType.class);
            this.gossips.put(target, map);
        }
        int oldValue = map.containsKey(type) ? map.get(type) : 0;
        int sum = oldValue + amount;
        int newValue = sum > type.max ? Math.max(type.max, oldValue) : sum;
        if (newValue < DISCARD_THRESHOLD) {
            map.remove(type);
        } else {
            map.put(type, newValue);
        }
        if (map.isEmpty()) {
            this.gossips.remove(target);
        }
    }

    public void remove(UUID target, GossipType type) {
        EnumMap<GossipType, Integer> map = this.gossips.get(target);
        if (map != null) {
            map.remove(type);
            if (map.isEmpty()) {
                this.gossips.remove(target);
            }
        }
    }

    public int getReputation(UUID target) {
        if (target == null) {
            return 0;
        }
        EnumMap<GossipType, Integer> map = this.gossips.get(target);
        if (map == null) {
            return 0;
        }
        int total = 0;
        for (Map.Entry<GossipType, Integer> entry : map.entrySet()) {
            total += entry.getKey().weight * entry.getValue();
        }
        return total;
    }

    public int getValue(UUID target, GossipType type) {
        EnumMap<GossipType, Integer> map = this.gossips.get(target);
        if (map == null) {
            return 0;
        }
        Integer value = map.get(type);
        return value != null ? value : 0;
    }

    public boolean isEmpty() {
        return this.gossips.isEmpty();
    }

    public void decay() {
        Iterator<Map.Entry<UUID, EnumMap<GossipType, Integer>>> iterator = this.gossips.entrySet()
            .iterator();
        while (iterator.hasNext()) {
            EnumMap<GossipType, Integer> map = iterator.next()
                .getValue();
            Iterator<Map.Entry<GossipType, Integer>> entries = map.entrySet()
                .iterator();
            while (entries.hasNext()) {
                Map.Entry<GossipType, Integer> entry = entries.next();
                int newValue = entry.getValue() - entry.getKey().decayPerDay;
                if (newValue < DISCARD_THRESHOLD) {
                    entries.remove();
                } else {
                    entry.setValue(newValue);
                }
            }
            if (map.isEmpty()) {
                iterator.remove();
            }
        }
    }

    /**
     * Transfers up to maxCount weighted gossip topics from the source villager. Returns the number of topics
     * considered for transfer.
     */
    public int transferFrom(VillagerGossipManager source, Random random, int maxCount) {
        if (source == null || source.gossips.isEmpty()) {
            return 0;
        }
        List<GossipEntry> entries = new ArrayList<GossipEntry>();
        for (Map.Entry<UUID, EnumMap<GossipType, Integer>> byPlayer : source.gossips.entrySet()) {
            for (Map.Entry<GossipType, Integer> byType : byPlayer.getValue()
                .entrySet()) {
                entries.add(new GossipEntry(byPlayer.getKey(), byType.getKey(), byType.getValue()));
            }
        }
        if (entries.isEmpty()) {
            return 0;
        }
        int totalWeight = 0;
        for (GossipEntry entry : entries) {
            totalWeight += Math.abs(entry.weightedValue());
        }
        if (totalWeight <= 0) {
            return 0;
        }
        List<GossipEntry> chosen = new ArrayList<GossipEntry>();
        for (int i = 0; i < maxCount; ++i) {
            int pick = random.nextInt(totalWeight);
            int running = 0;
            for (GossipEntry entry : entries) {
                running += Math.abs(entry.weightedValue());
                if (pick < running) {
                    if (!chosen.contains(entry)) {
                        chosen.add(entry);
                    }
                    break;
                }
            }
        }
        for (GossipEntry entry : chosen) {
            int decayed = entry.value - entry.type.decayPerTransfer;
            if (decayed >= DISCARD_THRESHOLD) {
                mergeForTransfer(entry.target, entry.type, decayed);
            }
        }
        return chosen.size();
    }

    private void mergeForTransfer(UUID target, GossipType type, int value) {
        EnumMap<GossipType, Integer> map = this.gossips.get(target);
        if (map == null) {
            map = new EnumMap<GossipType, Integer>(GossipType.class);
            this.gossips.put(target, map);
        }
        Integer oldValue = map.get(type);
        if (oldValue == null || value > oldValue) {
            map.put(type, Math.min(value, type.max));
        }
    }

    public void clear() {
        this.gossips.clear();
    }

    public void copyFrom(VillagerGossipManager other) {
        this.gossips.clear();
        if (other == null) {
            return;
        }
        for (Map.Entry<UUID, EnumMap<GossipType, Integer>> entry : other.gossips.entrySet()) {
            this.gossips.put(entry.getKey(), new EnumMap<GossipType, Integer>(entry.getValue()));
        }
    }

    public void writeToNBT(NBTTagCompound tag) {
        NBTTagList list = new NBTTagList();
        for (Map.Entry<UUID, EnumMap<GossipType, Integer>> byPlayer : this.gossips.entrySet()) {
            for (Map.Entry<GossipType, Integer> byType : byPlayer.getValue()
                .entrySet()) {
                NBTTagCompound entry = new NBTTagCompound();
                entry.setLong(
                    "UUIDMost",
                    byPlayer.getKey()
                        .getMostSignificantBits());
                entry.setLong(
                    "UUIDLeast",
                    byPlayer.getKey()
                        .getLeastSignificantBits());
                entry.setString("Type", byType.getKey().id);
                entry.setInteger("Value", byType.getValue());
                list.appendTag(entry);
            }
        }
        tag.setTag("Gossips", list);
    }

    public void readFromNBT(NBTTagCompound tag) {
        this.gossips.clear();
        if (tag == null || !tag.hasKey("Gossips", 9)) {
            return;
        }
        NBTTagList list = tag.getTagList("Gossips", 10);
        for (int i = 0; i < list.tagCount(); ++i) {
            NBTTagCompound entry = list.getCompoundTagAt(i);
            GossipType type = GossipType.fromId(entry.getString("Type"));
            if (type == null) {
                continue;
            }
            UUID player = new UUID(entry.getLong("UUIDMost"), entry.getLong("UUIDLeast"));
            int value = entry.getInteger("Value");
            if (value >= DISCARD_THRESHOLD) {
                EnumMap<GossipType, Integer> map = this.gossips.get(player);
                if (map == null) {
                    map = new EnumMap<GossipType, Integer>(GossipType.class);
                    this.gossips.put(player, map);
                }
                map.put(type, Math.min(value, type.max));
            }
        }
    }

    private static final class GossipEntry {

        final UUID target;
        final GossipType type;
        final int value;

        GossipEntry(UUID target, GossipType type, int value) {
            this.target = target;
            this.type = type;
            this.value = value;
        }

        int weightedValue() {
            return this.value * this.type.weight;
        }

        @Override
        public boolean equals(Object other) {
            if (!(other instanceof GossipEntry)) {
                return false;
            }
            GossipEntry entry = (GossipEntry) other;
            return this.target.equals(entry.target) && this.type == entry.type;
        }

        @Override
        public int hashCode() {
            return this.target.hashCode() * 31 + this.type.ordinal();
        }
    }
}
