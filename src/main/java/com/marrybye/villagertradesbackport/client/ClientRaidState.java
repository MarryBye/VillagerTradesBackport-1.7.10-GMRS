package com.marrybye.villagertradesbackport.client;

import com.marrybye.villagertradesbackport.common.network.PacketSyncRaidBar;
import com.marrybye.villagertradesbackport.common.raid.Raid;

/** Last raid bar sent by the server. */
public final class ClientRaidState {

    /** Null while no bar is shown. */
    public static Raid.Status status;
    public static float progress;
    public static int remainingRaiders;

    private ClientRaidState() {}

    public static void update(PacketSyncRaidBar message) {
        status = message.getStatus();
        progress = message.getProgress();
        remainingRaiders = message.getRemainingRaiders();
    }

    /** Forgets the bar when the player leaves the world. */
    public static void clear() {
        status = null;
    }
}
