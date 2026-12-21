package com.marrybye.villagertradesbackport.common.network;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public class PacketSyncRaidBar implements IMessage {

    private boolean visible;
    private int status;
    private int currentWave;
    private int totalWaves;
    private int waveTotal;
    private int remainingRaiders;
    private int cooldownTicks;
    private int omenLevel;

    public PacketSyncRaidBar() {}

    public PacketSyncRaidBar(boolean visible, int status, int currentWave, int totalWaves, int waveTotal,
        int remainingRaiders, int cooldownTicks, int omenLevel) {
        this.visible = visible;
        this.status = status;
        this.currentWave = currentWave;
        this.totalWaves = totalWaves;
        this.waveTotal = waveTotal;
        this.remainingRaiders = remainingRaiders;
        this.cooldownTicks = cooldownTicks;
        this.omenLevel = omenLevel;
    }

    public static PacketSyncRaidBar hidden() {
        return new PacketSyncRaidBar(false, 0, 0, 0, 0, 0, 0, 0);
    }

    public boolean isVisible() {
        return this.visible;
    }

    public int getStatus() {
        return this.status;
    }

    public int getCurrentWave() {
        return this.currentWave;
    }

    public int getTotalWaves() {
        return this.totalWaves;
    }

    public int getWaveTotal() {
        return this.waveTotal;
    }

    public int getRemainingRaiders() {
        return this.remainingRaiders;
    }

    public int getCooldownTicks() {
        return this.cooldownTicks;
    }

    public int getOmenLevel() {
        return this.omenLevel;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.visible = buf.readBoolean();
        this.status = buf.readByte();
        this.currentWave = buf.readInt();
        this.totalWaves = buf.readInt();
        this.waveTotal = buf.readInt();
        this.remainingRaiders = buf.readInt();
        this.cooldownTicks = buf.readInt();
        this.omenLevel = buf.readByte();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(this.visible);
        buf.writeByte(this.status & 0xFF);
        buf.writeInt(this.currentWave);
        buf.writeInt(this.totalWaves);
        buf.writeInt(this.waveTotal);
        buf.writeInt(this.remainingRaiders);
        buf.writeInt(this.cooldownTicks);
        buf.writeByte(this.omenLevel & 0xFF);
    }

    public static class Handler implements IMessageHandler<PacketSyncRaidBar, IMessage> {

        @Override
        public IMessage onMessage(PacketSyncRaidBar message, MessageContext ctx) {
            VillagerTradesBackport.proxy.handleSyncRaidBar(message);
            return null;
        }
    }
}
