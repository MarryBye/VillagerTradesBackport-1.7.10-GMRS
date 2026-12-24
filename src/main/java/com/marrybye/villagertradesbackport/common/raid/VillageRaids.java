package com.marrybye.villagertradesbackport.common.raid;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.villagertradesbackport.api.VillageRaid;
import com.marrybye.villagertradesbackport.api.VillageRaidEvent;
import com.marrybye.villagertradesbackport.common.block.TileEntityBell;
import com.marrybye.villagertradesbackport.common.data.VillagerDataIEEP;

/** The state "under raid" of villages, no matter whether illagers or another mod attack them. */
public final class VillageRaids {

    private static final double HEAR_RADIUS = 32.0D;
    private static final int BELL_REFRESH_TICKS = 100;

    private static final Map<World, State> STATES = new WeakHashMap<World, State>();

    private static final class State {

        final List<DeclaredRaid> raids = new ArrayList<DeclaredRaid>();
        List<TileEntityBell> bells = Collections.emptyList();
        long bellsUntil = Long.MIN_VALUE;
    }

    /** A raid of another mod. It is not saved, because its mod declares it again after loading. */
    private static final class DeclaredRaid implements VillageRaid {

        final String source;
        final int x;
        final int y;
        final int z;
        int radius;
        Phase phase;
        long until;

        DeclaredRaid(String source, int x, int y, int z) {
            this.source = source;
            this.x = x;
            this.y = y;
            this.z = z;
        }

        boolean is(String source, int x, int y, int z) {
            return this.x == x && this.y == y && this.z == z && this.source.equals(source);
        }

        double getDistanceSq(double x, double z) {
            double dx = this.x + 0.5D - x;
            double dz = this.z + 0.5D - z;
            return dx * dx + dz * dz;
        }

        @Override
        public String getSource() {
            return this.source;
        }

        @Override
        public Phase getPhase() {
            return this.phase;
        }

        @Override
        public int getCenterX() {
            return this.x;
        }

        @Override
        public int getCenterY() {
            return this.y;
        }

        @Override
        public int getCenterZ() {
            return this.z;
        }

        @Override
        public int getRadius() {
            return this.radius;
        }
    }

    private VillageRaids() {}

    private static State state(World world) {
        return STATES.computeIfAbsent(world, key -> new State());
    }

    /** A raid that is going on is preferred to one that is over. */
    public static VillageRaid get(World world, double x, double z) {
        if (world == null || world.isRemote) {
            return null;
        }
        VillageRaid over = null;
        RaidManager manager = RaidManager.get(world);
        if (manager != null) {
            Raid raid = manager.getRaidAt(x, z);
            if (raid != null) {
                return raid;
            }
            over = manager.getFinishedRaidAt(x, z);
        }
        State state = STATES.get(world);
        if (state != null) {
            for (DeclaredRaid raid : state.raids) {
                if (raid.getDistanceSq(x, z) < (double) raid.radius * raid.radius) {
                    if (raid.isOngoing()) {
                        return raid;
                    }
                    over = raid;
                }
            }
        }
        return over;
    }

    public static boolean isUnderRaid(World world, double x, double z) {
        VillageRaid raid = get(world, x, z);
        return raid != null && raid.isOngoing();
    }

    public static boolean isUnderRaid(EntityVillager villager) {
        return isUnderRaid(villager.worldObj, villager.posX, villager.posZ);
    }

    /** Starts or refreshes a raid of another mod. */
    public static boolean declare(World world, String source, int x, int y, int z, int radius, boolean active) {
        if (world == null || world.isRemote || source == null) {
            return false;
        }
        State state = state(world);
        DeclaredRaid raid = null;
        for (DeclaredRaid known : state.raids) {
            if (known.is(source, x, y, z)) {
                raid = known;
            }
        }
        if (raid == null || !raid.isOngoing()) {
            if (isUnderRaid(world, x + 0.5D, z + 0.5D)) {
                return false;
            }
            DeclaredRaid started = new DeclaredRaid(source, x, y, z);
            started.radius = radius;
            started.phase = active ? VillageRaid.Phase.ACTIVE : VillageRaid.Phase.PREPARING;
            if (MinecraftForge.EVENT_BUS.post(new VillageRaidEvent.Start(world, started))) {
                return false;
            }
            state.raids.remove(raid);
            state.raids.add(started);
            raid = started;
        }
        raid.radius = radius;
        raid.phase = active ? VillageRaid.Phase.ACTIVE : VillageRaid.Phase.PREPARING;
        raid.until = world.getTotalWorldTime() + VillageRaid.TIMEOUT_TICKS;
        return true;
    }

    public static void end(World world, String source, int x, int y, int z, boolean won) {
        State state = STATES.get(world);
        if (state == null) {
            return;
        }
        for (DeclaredRaid raid : new ArrayList<DeclaredRaid>(state.raids)) {
            if (raid.is(source, x, y, z) && raid.isOngoing()) {
                finish(world, state, raid, won);
            }
        }
    }

    private static void finish(World world, State state, DeclaredRaid raid, boolean won) {
        raid.phase = won ? VillageRaid.Phase.WON : VillageRaid.Phase.LOST;
        if (won) {
            raid.until = world.getTotalWorldTime() + RaidManager.CELEBRATION_TICKS;
        } else {
            state.raids.remove(raid);
        }
        MinecraftForge.EVENT_BUS.post(new VillageRaidEvent.End(world, raid));
    }

    public static void tick(World world) {
        State state = STATES.get(world);
        if (state == null || state.raids.isEmpty()) {
            return;
        }
        List<DeclaredRaid> expired = new ArrayList<DeclaredRaid>();
        for (Iterator<DeclaredRaid> iterator = state.raids.iterator(); iterator.hasNext();) {
            DeclaredRaid raid = iterator.next();
            if (world.getTotalWorldTime() > raid.until) {
                iterator.remove();
                if (raid.isOngoing()) {
                    expired.add(raid);
                }
            }
        }
        for (DeclaredRaid raid : expired) {
            finish(world, state, raid, false);
        }
    }

    public static void onWorldUnload(World world) {
        STATES.remove(world);
    }

    /** 26.4 BellBlockEntity: everyone in hearing distance remembers the bell. */
    @SuppressWarnings("unchecked")
    public static void alarm(World world, double x, double y, double z) {
        if (world == null || world.isRemote) {
            return;
        }
        List<EntityVillager> villagers = world.getEntitiesWithinAABB(
            EntityVillager.class,
            AxisAlignedBB.getBoundingBox(x, y, z, x, y, z)
                .expand(HEAR_RADIUS, HEAR_RADIUS, HEAR_RADIUS));
        for (EntityVillager villager : villagers) {
            if (villager.isEntityAlive() && villager.getDistanceSq(x, y, z) < HEAR_RADIUS * HEAR_RADIUS) {
                VillagerDataIEEP.get(villager)
                    .setHeardBellTick(world.getTotalWorldTime());
            }
        }
    }

    /** The nearest loaded bell, or null. */
    public static TileEntityBell findBell(World world, double x, double y, double z, double radius) {
        State state = state(world);
        long now = world.getTotalWorldTime();
        if (now >= state.bellsUntil || now < state.bellsUntil - BELL_REFRESH_TICKS) {
            state.bellsUntil = now + BELL_REFRESH_TICKS;
            state.bells = new ArrayList<TileEntityBell>();
            for (Object tile : world.loadedTileEntityList) {
                if (tile instanceof TileEntityBell) {
                    state.bells.add((TileEntityBell) tile);
                }
            }
        }
        TileEntityBell nearest = null;
        double best = radius * radius;
        for (TileEntityBell bell : state.bells) {
            double distance = bell.getDistanceFrom(x, y, z);
            if (!bell.isInvalid() && distance < best) {
                best = distance;
                nearest = bell;
            }
        }
        return nearest;
    }
}
