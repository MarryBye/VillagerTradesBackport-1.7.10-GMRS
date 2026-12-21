package com.marrybye.villagertradesbackport.common.network;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/**
 * Trade screen state packet bound to a container window id. It carries the villager progress and every offer's
 * usage, max uses, base cost, adjusted cost and villager XP so the client never mixes state between villagers.
 */
public class PacketSyncTradeState implements IMessage {

    private int windowId;
    private int level;
    private int xp;
    private int minXp;
    private int maxXp;
    private String professionTitle;
    private String customName;
    private int[] toolUses;
    private int[] maxTradeUses;
    private int[] baseCostCounts;
    private int[] adjustedCostCounts;
    private int[] villagerXps;

    public PacketSyncTradeState() {}

    public PacketSyncTradeState(int windowId, int level, int xp, int minXp, int maxXp, String professionTitle,
        String customName, int[] toolUses, int[] maxTradeUses, int[] baseCostCounts, int[] adjustedCostCounts,
        int[] villagerXps) {
        this.windowId = windowId;
        this.level = level;
        this.xp = xp;
        this.minXp = minXp;
        this.maxXp = maxXp;
        this.professionTitle = professionTitle != null ? professionTitle : "";
        this.customName = customName != null ? customName : "";
        this.toolUses = toolUses;
        this.maxTradeUses = maxTradeUses;
        this.baseCostCounts = baseCostCounts;
        this.adjustedCostCounts = adjustedCostCounts;
        this.villagerXps = villagerXps;
    }

    public int getWindowId() {
        return this.windowId;
    }

    public int getLevel() {
        return this.level;
    }

    public int getXp() {
        return this.xp;
    }

    public int getMinXp() {
        return this.minXp;
    }

    public int getMaxXp() {
        return this.maxXp;
    }

    public String getProfessionTitle() {
        return this.professionTitle;
    }

    public String getCustomName() {
        return this.customName;
    }

    public int[] getToolUses() {
        return this.toolUses;
    }

    public int[] getMaxTradeUses() {
        return this.maxTradeUses;
    }

    public int[] getBaseCostCounts() {
        return this.baseCostCounts;
    }

    public int[] getAdjustedCostCounts() {
        return this.adjustedCostCounts;
    }

    public int[] getVillagerXps() {
        return this.villagerXps;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.windowId = buf.readInt();
        this.level = buf.readInt();
        this.xp = buf.readInt();
        this.minXp = buf.readInt();
        this.maxXp = buf.readInt();
        this.professionTitle = ByteBufUtils.readUTF8String(buf);
        this.customName = ByteBufUtils.readUTF8String(buf);
        int size = buf.readInt();
        this.toolUses = new int[size];
        this.maxTradeUses = new int[size];
        this.baseCostCounts = new int[size];
        this.adjustedCostCounts = new int[size];
        this.villagerXps = new int[size];
        for (int i = 0; i < size; ++i) {
            this.toolUses[i] = buf.readInt();
            this.maxTradeUses[i] = buf.readInt();
            this.baseCostCounts[i] = buf.readInt();
            this.adjustedCostCounts[i] = buf.readInt();
            this.villagerXps[i] = buf.readInt();
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.windowId);
        buf.writeInt(this.level);
        buf.writeInt(this.xp);
        buf.writeInt(this.minXp);
        buf.writeInt(this.maxXp);
        ByteBufUtils.writeUTF8String(buf, this.professionTitle != null ? this.professionTitle : "");
        ByteBufUtils.writeUTF8String(buf, this.customName != null ? this.customName : "");
        int size = this.toolUses != null ? this.toolUses.length : 0;
        buf.writeInt(size);
        for (int i = 0; i < size; ++i) {
            buf.writeInt(this.toolUses[i]);
            buf.writeInt(this.maxTradeUses != null && i < this.maxTradeUses.length ? this.maxTradeUses[i] : 0);
            buf.writeInt(this.baseCostCounts != null && i < this.baseCostCounts.length ? this.baseCostCounts[i] : 0);
            buf.writeInt(
                this.adjustedCostCounts != null && i < this.adjustedCostCounts.length ? this.adjustedCostCounts[i] : 0);
            buf.writeInt(this.villagerXps != null && i < this.villagerXps.length ? this.villagerXps[i] : 0);
        }
    }

    public static class Handler implements IMessageHandler<PacketSyncTradeState, IMessage> {

        @Override
        public IMessage onMessage(PacketSyncTradeState message, MessageContext ctx) {
            VillagerTradesBackport.proxy.handleSyncTradeState(message);
            return null;
        }
    }
}
