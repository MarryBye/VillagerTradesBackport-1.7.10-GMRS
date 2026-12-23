package com.marrybye.villagertradesbackport.common.network;

import net.minecraft.entity.player.EntityPlayerMP;

import com.marrybye.villagertradesbackport.common.container.ISelectableStation;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public class PacketSelectStationRecipe implements IMessage {

    private int recipeIndex;

    public PacketSelectStationRecipe() {}

    public PacketSelectStationRecipe(int recipeIndex) {
        this.recipeIndex = recipeIndex;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.recipeIndex = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.recipeIndex);
    }

    public static class Handler implements IMessageHandler<PacketSelectStationRecipe, IMessage> {

        @Override
        public IMessage onMessage(PacketSelectStationRecipe message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            if (player != null && player.openContainer instanceof ISelectableStation) {
                ((ISelectableStation) player.openContainer).setSelectedRecipe(message.recipeIndex);
            }
            return null;
        }
    }
}
