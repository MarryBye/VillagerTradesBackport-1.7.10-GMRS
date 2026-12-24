package com.marrybye.villagertradesbackport.api;

/** A raid on a village, either by illagers or declared by another mod. */
public interface VillageRaid {

    /** Source of the illager raids of this mod. */
    String ILLAGERS = "villagertradesbackport";

    /** A raid of another mod ends when it was not refreshed for this long. */
    int TIMEOUT_TICKS = 200;

    enum Phase {
        /** The attackers are on their way; villagers gather at the bell. */
        PREPARING,
        /** Villagers hide. */
        ACTIVE,
        /** The village survived and celebrates. */
        WON,
        LOST
    }

    /** Mod id of the mod that runs the raid. */
    String getSource();

    Phase getPhase();

    default boolean isOngoing() {
        return this.getPhase() == Phase.PREPARING || this.getPhase() == Phase.ACTIVE;
    }

    int getCenterX();

    int getCenterY();

    int getCenterZ();

    /** Distance from the center that belongs to the raid, in blocks. */
    int getRadius();
}
