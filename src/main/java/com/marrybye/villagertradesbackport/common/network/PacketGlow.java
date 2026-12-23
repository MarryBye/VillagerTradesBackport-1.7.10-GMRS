package com.marrybye.villagertradesbackport.common.network;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Outlines entities through walls for a while, like the Glowing effect. */
public class PacketGlow implements IMessage {

    private int ticks;
    private int[] entityIds = new int[0];

    public PacketGlow() {}

    public PacketGlow(int[] entityIds, int ticks) {
        this.entityIds = entityIds;
        this.ticks = ticks;
    }

    public int[] getEntityIds() {
        return this.entityIds;
    }

    public int getTicks() {
        return this.ticks;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.ticks = buf.readInt();
        int count = Math.max(0, Math.min(buf.readInt(), buf.readableBytes() / 4));
        this.entityIds = new int[count];
        for (int i = 0; i < count; ++i) {
            this.entityIds[i] = buf.readInt();
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.ticks);
        buf.writeInt(this.entityIds.length);
        for (int id : this.entityIds) {
            buf.writeInt(id);
        }
    }

    public static class Handler implements IMessageHandler<PacketGlow, IMessage> {

        @Override
        public IMessage onMessage(PacketGlow message, MessageContext ctx) {
            VillagerTradesBackport.proxy.handleGlow(message);
            return null;
        }
    }
}
