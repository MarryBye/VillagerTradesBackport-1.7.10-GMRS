package com.marrybye.villagertradesbackport.common.network;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;
import com.marrybye.villagertradesbackport.common.raid.Raid;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Boss bar of the raid a player stands in; hidden when the status is null. */
public class PacketSyncRaidBar implements IMessage {

    private Raid.Status status;
    private float progress;
    private int remainingRaiders;

    public PacketSyncRaidBar() {}

    /** @param remainingRaiders number shown in the title, 0 to show only "Raid" */
    public PacketSyncRaidBar(Raid.Status status, float progress, int remainingRaiders) {
        this.status = status;
        this.progress = progress;
        this.remainingRaiders = remainingRaiders;
    }

    public static PacketSyncRaidBar hidden() {
        return new PacketSyncRaidBar(null, 0.0F, 0);
    }

    public Raid.Status getStatus() {
        return this.status;
    }

    public float getProgress() {
        return this.progress;
    }

    public int getRemainingRaiders() {
        return this.remainingRaiders;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        int ordinal = buf.readByte();
        Raid.Status[] values = Raid.Status.values();
        this.status = ordinal >= 0 && ordinal < values.length ? values[ordinal] : null;
        this.progress = buf.readFloat();
        this.remainingRaiders = buf.readByte();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeByte(this.status != null ? this.status.ordinal() : -1);
        buf.writeFloat(this.progress);
        buf.writeByte(this.remainingRaiders);
    }

    public static class Handler implements IMessageHandler<PacketSyncRaidBar, IMessage> {

        @Override
        public IMessage onMessage(PacketSyncRaidBar message, MessageContext ctx) {
            VillagerTradesBackport.proxy.handleSyncRaidBar(message);
            return null;
        }
    }
}
