package com.marrybye.villagertradesbackport.common.network;

import net.minecraft.item.ItemStack;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Starts the particles, the sound and the floating item of a used Totem of Undying. */
public class PacketTotemUsed implements IMessage {

    private int entityId;
    private ItemStack totem;

    public PacketTotemUsed() {}

    public PacketTotemUsed(int entityId, ItemStack totem) {
        this.entityId = entityId;
        this.totem = totem;
    }

    public int getEntityId() {
        return this.entityId;
    }

    public ItemStack getTotem() {
        return this.totem;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.entityId = buf.readInt();
        this.totem = ByteBufUtils.readItemStack(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.entityId);
        ByteBufUtils.writeItemStack(buf, this.totem);
    }

    public static class Handler implements IMessageHandler<PacketTotemUsed, IMessage> {

        @Override
        public IMessage onMessage(PacketTotemUsed message, MessageContext ctx) {
            VillagerTradesBackport.proxy.handleTotemUsed(message);
            return null;
        }
    }
}
