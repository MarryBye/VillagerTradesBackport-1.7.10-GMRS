package com.marrybye.villagertradesbackport.common.network;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/**
 * Minimal binary state packet for a managed villager: entity id, profession, level, biome, managed and job site flags.
 */
public class PacketSyncVillagerData implements IMessage {

    private int entityId;
    private String profession;
    private int level;
    private int biomeOrdinal;
    private boolean managed;
    private boolean hasJobSite;

    public PacketSyncVillagerData() {}

    public PacketSyncVillagerData(int entityId, String profession, int level, int biomeOrdinal, boolean managed,
        boolean hasJobSite) {
        this.entityId = entityId;
        this.profession = profession;
        this.level = level;
        this.biomeOrdinal = biomeOrdinal;
        this.managed = managed;
        this.hasJobSite = hasJobSite;
    }

    public int getEntityId() {
        return this.entityId;
    }

    public String getProfession() {
        return this.profession;
    }

    public int getLevel() {
        return this.level;
    }

    public int getBiomeOrdinal() {
        return this.biomeOrdinal;
    }

    public boolean isManaged() {
        return this.managed;
    }

    public boolean hasJobSite() {
        return this.hasJobSite;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.entityId = buf.readInt();
        this.profession = ByteBufUtils.readUTF8String(buf);
        this.level = buf.readUnsignedByte();
        this.biomeOrdinal = buf.readUnsignedByte();
        this.managed = buf.readBoolean();
        this.hasJobSite = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.entityId);
        ByteBufUtils.writeUTF8String(buf, this.profession);
        buf.writeByte(this.level & 0xFF);
        buf.writeByte(this.biomeOrdinal & 0xFF);
        buf.writeBoolean(this.managed);
        buf.writeBoolean(this.hasJobSite);
    }

    public static class Handler implements IMessageHandler<PacketSyncVillagerData, IMessage> {

        @Override
        public IMessage onMessage(PacketSyncVillagerData message, MessageContext ctx) {
            VillagerTradesBackport.proxy.handleSyncVillagerData(message);
            return null;
        }
    }
}
