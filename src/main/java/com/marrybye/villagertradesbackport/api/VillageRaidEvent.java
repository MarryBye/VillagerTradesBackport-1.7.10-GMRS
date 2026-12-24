package com.marrybye.villagertradesbackport.api;

import net.minecraft.world.World;

import cpw.mods.fml.common.eventhandler.Cancelable;
import cpw.mods.fml.common.eventhandler.Event;

/** Fired on the Forge event bus of the server for illager raids and for raids of other mods. */
public class VillageRaidEvent extends Event {

    public final World world;
    public final VillageRaid raid;

    protected VillageRaidEvent(World world, VillageRaid raid) {
        this.world = world;
        this.raid = raid;
    }

    /** Before a raid starts. Canceling prevents it. */
    @Cancelable
    public static class Start extends VillageRaidEvent {

        public Start(World world, VillageRaid raid) {
            super(world, raid);
        }
    }

    /** After a raid was won, lost or broken off; {@link VillageRaid#getPhase()} tells which. */
    public static class End extends VillageRaidEvent {

        public End(World world, VillageRaid raid) {
            super(world, raid);
        }
    }
}
