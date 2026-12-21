package com.marrybye.villagertradesbackport.client;

import com.marrybye.villagertradesbackport.common.network.PacketSyncRaidBar;

public final class ClientRaidState {

    public static boolean visible;
    public static int status;
    public static int currentWave;
    public static int totalWaves;
    public static int waveTotal;
    public static int remainingRaiders;
    public static int cooldownTicks;
    public static int omenLevel;

    private ClientRaidState() {}

    public static void update(PacketSyncRaidBar message) {
        if (message == null) {
            visible = false;
            return;
        }
        visible = message.isVisible();
        status = message.getStatus();
        currentWave = message.getCurrentWave();
        totalWaves = message.getTotalWaves();
        waveTotal = message.getWaveTotal();
        remainingRaiders = message.getRemainingRaiders();
        cooldownTicks = message.getCooldownTicks();
        omenLevel = message.getOmenLevel();
    }
}
