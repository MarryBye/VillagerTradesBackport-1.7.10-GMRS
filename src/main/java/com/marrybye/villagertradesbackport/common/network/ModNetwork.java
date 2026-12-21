package com.marrybye.villagertradesbackport.common.network;

import net.minecraft.entity.player.EntityPlayerMP;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

public class ModNetwork {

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
            PacketSelectStonecutterRecipe.Handler.class,
            PacketSelectStonecutterRecipe.class,
            packetId++,
            Side.SERVER);
        INSTANCE.registerMessage(PacketSyncRaidBar.Handler.class, PacketSyncRaidBar.class, packetId++, Side.CLIENT);
    }

    public static void sendRaidBarToDimension(IMessage message, int dimensionId) {
        INSTANCE.sendToDimension(message, dimensionId);
    }

    public static void sendSelectTrade(int tradeIndex) {
        INSTANCE.sendToServer(new PacketSelectTrade(tradeIndex));
    }

    public static void sendSelectTrade(int tradeIndex, boolean shiftClick) {
        INSTANCE.sendToServer(new PacketSelectTrade(tradeIndex, shiftClick));
    }

    public static void sendSelectStonecutterRecipe(int recipeIndex) {
        INSTANCE.sendToServer(new PacketSelectStonecutterRecipe(recipeIndex));
    }

    public static void sendSyncTradeState(EntityPlayerMP player, PacketSyncTradeState message) {
        INSTANCE.sendTo(message, player);
    }

    public static void sendVillagerData(EntityPlayerMP player, PacketSyncVillagerData message) {
        INSTANCE.sendTo(message, player);
    }

    public static void sendVillagerDataToAllAround(IMessage message, int dimension, double x, double y, double z,
        double range) {
        INSTANCE.sendToAllAround(message, new NetworkRegistry.TargetPoint(dimension, x, y, z, range));
    }
}
