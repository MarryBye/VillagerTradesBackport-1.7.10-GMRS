package com.marrybye.villagertradesbackport.common.network;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.ContainerMerchant;

import com.marrybye.villagertradesbackport.common.container.ContainerVillager;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public class PacketSelectTrade implements IMessage {

    private int tradeIndex;
    private boolean shiftClick;

    public PacketSelectTrade() {}

    public PacketSelectTrade(int tradeIndex) {
        this(tradeIndex, false);
    }

    public PacketSelectTrade(int tradeIndex, boolean shiftClick) {
        this.tradeIndex = tradeIndex;
        this.shiftClick = shiftClick;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.tradeIndex = buf.readInt();
        this.shiftClick = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.tradeIndex);
        buf.writeBoolean(this.shiftClick);
    }

    public static class Handler implements IMessageHandler<PacketSelectTrade, IMessage> {

        @Override
        public IMessage onMessage(PacketSelectTrade message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            if (player != null && player.openContainer instanceof ContainerMerchant) {
                ContainerMerchant container = (ContainerMerchant) player.openContainer;
                if (message.tradeIndex >= 0) {
                    if (container instanceof ContainerVillager) {
                        ContainerVillager villagerContainer = (ContainerVillager) container;
                        if (villagerContainer.getMerchant() == null) {
                            return null;
                        }
                        net.minecraft.village.MerchantRecipeList trades = villagerContainer.getMerchant()
                            .getRecipes(player);
                        if (trades == null || message.tradeIndex >= trades.size()) {
                            return null;
                        }
                        net.minecraft.village.MerchantRecipe recipe = (net.minecraft.village.MerchantRecipe) trades
                            .get(message.tradeIndex);
                        if (recipe == null || recipe.isRecipeDisabled()) {
                            return null;
                        }
                        if (villagerContainer.getMerchant() instanceof net.minecraft.entity.passive.EntityVillager
                            && com.marrybye.villagertradesbackport.common.trade.VillagerTradeManager.isTradeLocked(
                                (net.minecraft.entity.passive.EntityVillager) villagerContainer.getMerchant())) {
                            return null;
                        }
                        container.setCurrentRecipeIndex(message.tradeIndex);
                        villagerContainer.moveAroundItems(message.tradeIndex, message.shiftClick);
                    } else {
                        container.setCurrentRecipeIndex(message.tradeIndex);
                    }
                } else if (container instanceof ContainerVillager) {
                    ((ContainerVillager) container).sendSyncPacket(player);
                }
            }
            return null;
        }
    }
}
