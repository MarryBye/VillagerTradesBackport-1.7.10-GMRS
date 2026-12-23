package com.marrybye.villagertradesbackport.common.network;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.WorldServer;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

public class ModNetwork {

    /** Distance at which clients still know raiders. */
    private static final double GLOW_RANGE = 128.0D;
    public static final SimpleNetworkWrapper INSTANCE = NetworkRegistry.INSTANCE.newSimpleChannel("villagertrades");

    private static int packetId = 0;

    public static void init() {
        INSTANCE.registerMessage(PacketSelectTrade.Handler.class, PacketSelectTrade.class, packetId++, Side.SERVER);
        INSTANCE
            .registerMessage(PacketSyncTradeState.Handler.class, PacketSyncTradeState.class, packetId++, Side.CLIENT);
        INSTANCE.registerMessage(
            PacketSyncVillagerData.Handler.class,
            PacketSyncVillagerData.class,
            packetId++,
            Side.CLIENT);
        INSTANCE.registerMessage(
            PacketSelectStationRecipe.Handler.class,
            PacketSelectStationRecipe.class,
            packetId++,
            Side.SERVER);
        INSTANCE.registerMessage(PacketSyncRaidBar.Handler.class, PacketSyncRaidBar.class, packetId++, Side.CLIENT);
        INSTANCE.registerMessage(PacketTotemUsed.Handler.class, PacketTotemUsed.class, packetId++, Side.CLIENT);
        INSTANCE.registerMessage(PacketGlow.Handler.class, PacketGlow.class, packetId++, Side.CLIENT);
    }

    public static void sendRaidBar(EntityPlayerMP player, PacketSyncRaidBar message) {
        INSTANCE.sendTo(message, player);
    }

    /** Shows the totem effect to everyone who sees the entity, and to the entity itself. */
    public static void sendGlow(TileEntity source, List<? extends Entity> entities, int ticks) {
        int[] ids = new int[entities.size()];
        for (int i = 0; i < ids.length; ++i) {
            ids[i] = entities.get(i)
                .getEntityId();
        }
        INSTANCE.sendToAllAround(
            new PacketGlow(ids, ticks),
            new NetworkRegistry.TargetPoint(
                source.getWorldObj().provider.dimensionId,
                source.xCoord,
                source.yCoord,
                source.zCoord,
                GLOW_RANGE));
    }

    public static void sendTotemUsed(Entity entity, ItemStack totem) {
        Packet packet = INSTANCE.getPacketFrom(new PacketTotemUsed(entity.getEntityId(), totem));
        ((WorldServer) entity.worldObj).getEntityTracker()
            .func_151248_b(entity, packet);
    }

    public static void sendSelectTrade(int tradeIndex) {
        INSTANCE.sendToServer(new PacketSelectTrade(tradeIndex));
    }

    public static void sendSelectTrade(int tradeIndex, boolean shiftClick) {
        INSTANCE.sendToServer(new PacketSelectTrade(tradeIndex, shiftClick));
    }

    public static void sendSelectStationRecipe(int recipeIndex) {
        INSTANCE.sendToServer(new PacketSelectStationRecipe(recipeIndex));
    }

    public static void sendSyncTradeState(EntityPlayerMP player, PacketSyncTradeState message) {
        INSTANCE.sendTo(message, player);
    }

    public static void sendVillagerData(EntityPlayerMP player, PacketSyncVillagerData message) {
        INSTANCE.sendTo(message, player);
    }
}
