package com.marrybye.villagertradesbackport.common.raid;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.Config;

/** Difficulty/omen wave count rules and configurable enemy pool resolution. */
public final class RaidWaveConfig {

    private RaidWaveConfig() {}

    public static int getTotalWaves(World world, int omenLevel) {
        int base;
        EnumDifficulty difficulty = world != null ? world.difficultySetting : EnumDifficulty.NORMAL;
        if (difficulty == EnumDifficulty.PEACEFUL) {
            base = 0;
        } else if (difficulty == EnumDifficulty.EASY) {
            base = 3;
        } else if (difficulty == EnumDifficulty.NORMAL) {
            base = 5;
        } else {
            base = 7;
        }
        if (omenLevel > 1) {
            base++;
        }
        int min = Math.max(3, Config.raidWavesMin);
        int max = Math.max(min, Config.raidWavesMax);
        base = Math.max(min, Math.min(max, base));
        if (difficulty == EnumDifficulty.PEACEFUL) {
            return 0;
        }
        return base;
    }

    public static List<String> getEnemyPool() {
        List<String> pool = new ArrayList<String>();
        if (Config.raidEnemyPool != null) {
            for (String entry : Config.raidEnemyPool) {
                if (entry != null && !entry.trim()
                    .isEmpty()) {
                    pool.add(entry.trim());
                }
            }
        }
        if (pool.isEmpty()) {
            pool.add("minecraft:zombie");
            pool.add("minecraft:skeleton");
            pool.add("minecraft:spider");
        }
        return pool;
    }

    public static Entity createRaider(World world, String key, int fallbackIndex) {
        Entity entity = createFromKey(world, key);
        if (entity instanceof EntityLivingBase && !(entity instanceof net.minecraft.entity.passive.EntityVillager)) {
            return entity;
        }
        switch (fallbackIndex % 3) {
            case 0:
                return new EntityZombie(world);
            case 1:
                return new EntitySkeleton(world);
            default:
                return new EntitySpider(world);
        }
    }

    public static Entity createFromKey(World world, String key) {
        if (world == null || key == null) {
            return null;
        }
        String trimmed = key.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        try {
            if (trimmed.startsWith("minecraft:")) {
                String name = trimmed.substring("minecraft:".length());
                String mapped = mapVanillaName(name);
                Entity entity = EntityList.createEntityByName(mapped, world);
                if (entity != null) {
                    return entity;
                }
            }
            Entity entity = EntityList.createEntityByName(trimmed, world);
            if (entity != null) {
                return entity;
            }
            int colon = trimmed.indexOf(':');
            if (colon >= 0 && colon < trimmed.length() - 1) {
                String shortName = trimmed.substring(colon + 1);
                entity = EntityList.createEntityByName(shortName, world);
                if (entity != null) {
                    return entity;
                }
                if (shortName.length() > 0) {
                    entity = EntityList
                        .createEntityByName(Character.toUpperCase(shortName.charAt(0)) + shortName.substring(1), world);
                    if (entity != null) {
                        return entity;
                    }
                }
            }
        } catch (Throwable t) {
            com.marrybye.villagertradesbackport.VillagerTradesBackport
                .debug("Failed to create raid enemy '{}': {}", trimmed, t.toString());
        }
        return null;
    }

    private static String mapVanillaName(String name) {
        String lower = name.toLowerCase();
        if ("zombie".equals(lower)) return "Zombie";
        if ("skeleton".equals(lower)) return "Skeleton";
        if ("spider".equals(lower)) return "Spider";
        if ("cave_spider".equals(lower)) return "CaveSpider";
        if ("zombie_pigman".equals(lower)) return "PigZombie";
        if ("witch".equals(lower)) return "Witch";
        if ("creeper".equals(lower)) return "Creeper";
        if ("slime".equals(lower)) return "Slime";
        if ("zombie_villager".equals(lower)) return "Zombie";
        if ("husk".equals(lower)) return "Zombie";
        if ("stray".equals(lower)) return "Skeleton";
        if ("drowned".equals(lower)) return "Zombie";
        if ("pillager".equals(lower) || "vindicator".equals(lower)
            || "evoker".equals(lower)
            || "illusioner".equals(lower)
            || "ravager".equals(lower)
            || "vex".equals(lower)
            || "evocation_illager".equals(lower)
            || "vindication_illager".equals(lower)) {
            return "Zombie";
        }
        return name;
    }
}
