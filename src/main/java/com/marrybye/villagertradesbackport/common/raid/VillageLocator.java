package com.marrybye.villagertradesbackport.common.raid;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.BlockBed;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.village.Village;
import net.minecraft.village.VillageDoorInfo;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.common.data.VillagerDataIEEP;
import com.marrybye.villagertradesbackport.common.poi.PoiEntry;
import com.marrybye.villagertradesbackport.common.poi.WorkstationPoiData;
import com.marrybye.villagertradesbackport.common.trade.VillagerTradeManager;

/**
 * Answers "is this a village" for raids. Villages of 1.7.10 are groups of doors; claimed workstations count as well, so
 * that villages without doors work too.
 */
public final class VillageLocator {

    /** Radius around a claimed workstation that belongs to the village (two chunk sections). */
    private static final int WORKSTATION_RADIUS = 32;
    private static final int HOUSE_RADIUS = 48;
    private static final int BED_RADIUS = 24;

    private VillageLocator() {}

    public static boolean isVillage(World world, int x, int y, int z) {
        return isCloseToVillage(world, x, y, z, 0);
    }

    public static boolean isCloseToVillage(World world, int x, int y, int z, int distance) {
        if (world.villageCollectionObj != null
            && world.villageCollectionObj.findNearestVillage(x, y, z, distance) != null) {
            return true;
        }
        WorkstationPoiData poi = WorkstationPoiData.get(world);
        return poi != null && !poi.getClaimedNear(x, z, WORKSTATION_RADIUS + distance)
            .isEmpty();
    }

    /** Places behind the doors of nearby houses where villagers can hide. */
    public static List<int[]> findShelters(World world, double x, double y, double z, int radius) {
        List<int[]> shelters = new ArrayList<int[]>();
        int blockX = MathHelper.floor_double(x);
        int blockY = MathHelper.floor_double(y);
        int blockZ = MathHelper.floor_double(z);
        Village village = world.villageCollectionObj == null ? null
            : world.villageCollectionObj.findNearestVillage(blockX, blockY, blockZ, radius);
        if (village == null) {
            return shelters;
        }
        int[] nearest = null;
        int best = Integer.MAX_VALUE;
        @SuppressWarnings("unchecked")
        List<VillageDoorInfo> doors = village.getVillageDoorInfoList();
        for (VillageDoorInfo door : doors) {
            int[] inside = { door.getInsidePosX(), door.getInsidePosY(), door.getInsidePosZ() };
            if (world.canBlockSeeTheSky(inside[0], inside[1], inside[2])) {
                continue;
            }
            int distance = door.getDistanceSquared(blockX, blockY, blockZ);
            if (distance <= radius * radius) {
                shelters.add(inside);
            } else if (distance < best) {
                best = distance;
                nearest = inside;
            }
        }
        if (shelters.isEmpty() && nearest != null) {
            shelters.add(nearest);
        }
        return shelters;
    }

    /** Positions raiders search one after another: house doors and claimed workstations. */
    public static List<int[]> findHouses(World world, double x, double y, double z) {
        List<int[]> houses = new ArrayList<int[]>();
        int blockX = MathHelper.floor_double(x);
        int blockY = MathHelper.floor_double(y);
        int blockZ = MathHelper.floor_double(z);
        Village village = world.villageCollectionObj == null ? null
            : world.villageCollectionObj.findNearestVillage(blockX, blockY, blockZ, HOUSE_RADIUS);
        if (village != null) {
            @SuppressWarnings("unchecked")
            List<VillageDoorInfo> doors = village.getVillageDoorInfoList();
            for (VillageDoorInfo door : doors) {
                if (door.getDistanceSquared(blockX, blockY, blockZ) <= HOUSE_RADIUS * HOUSE_RADIUS) {
                    houses.add(new int[] { door.getInsidePosX(), door.getInsidePosY(), door.getInsidePosZ() });
                }
            }
        }
        WorkstationPoiData poi = WorkstationPoiData.get(world);
        if (poi != null) {
            for (PoiEntry entry : poi.getClaimedNear(blockX, blockZ, HOUSE_RADIUS)) {
                houses.add(new int[] { entry.x, entry.y, entry.z });
            }
        }
        return houses;
    }

    /** Center of the village a player stands in, or null. */
    public static int[] findVillageCenter(World world, int x, int y, int z) {
        if (world.villageCollectionObj != null) {
            Village village = world.villageCollectionObj.findNearestVillage(x, y, z, 0);
            if (village != null && hasVillagers(world, x, y, z, village.getVillageRadius() + 32)) {
                ChunkCoordinates center = village.getCenter();
                return new int[] { center.posX, center.posY, center.posZ };
            }
        }
        double sumX = 0.0D;
        double sumY = 0.0D;
        double sumZ = 0.0D;
        int employed = 0;
        boolean anyVillager = false;
        for (EntityVillager villager : getVillagers(world, x, y, z, WORKSTATION_RADIUS)) {
            if (!villager.isEntityAlive()) {
                continue;
            }
            anyVillager = true;
            VillagerDataIEEP data = VillagerTradeManager.getData(villager);
            if (data.hasJobSite()) {
                sumX += villager.posX;
                sumY += villager.posY;
                sumZ += villager.posZ;
                employed++;
            }
        }
        if (employed > 0) {
            return new int[] { MathHelper.floor_double(sumX / employed), MathHelper.floor_double(sumY / employed),
                MathHelper.floor_double(sumZ / employed) };
        }
        return anyVillager && hasBed(world, x, y, z) ? new int[] { x, y, z } : null;
    }

    public static boolean hasVillagers(World world, int x, int y, int z, int radius) {
        for (EntityVillager villager : getVillagers(world, x, y, z, radius)) {
            if (villager.isEntityAlive()) {
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    private static List<EntityVillager> getVillagers(World world, int x, int y, int z, int radius) {
        return world.getEntitiesWithinAABB(
            EntityVillager.class,
            AxisAlignedBB.getBoundingBox(x - radius, y - 48, z - radius, x + radius + 1, y + 48, z + radius + 1));
    }

    private static boolean hasBed(World world, int x, int y, int z) {
        for (int dx = -BED_RADIUS; dx <= BED_RADIUS; ++dx) {
            for (int dz = -BED_RADIUS; dz <= BED_RADIUS; ++dz) {
                if (!world.blockExists(x + dx, y, z + dz)) {
                    continue;
                }
                for (int dy = -6; dy <= 6; ++dy) {
                    if (world.getBlock(x + dx, y + dy, z + dz) instanceof BlockBed) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
