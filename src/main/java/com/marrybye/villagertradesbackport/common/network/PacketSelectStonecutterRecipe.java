package com.marrybye.villagertradesbackport.common.network;

import net.minecraft.entity.player.EntityPlayerMP;

import com.marrybye.villagertradesbackport.common.container.ContainerStonecutter;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public class PacketSelectStonecutterRecipe implements IMessage {

    private int recipeIndex;

    public PacketSelectStonecutterRecipe() {}

    public PacketSelectStonecutterRecipe(int recipeIndex) {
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

    public static class Handler implements IMessageHandler<PacketSelectStonecutterRecipe, IMessage> {

        @Override
        public IMessage onMessage(PacketSelectStonecutterRecipe message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            if (player != null && player.openContainer instanceof ContainerStonecutter) {
                ((ContainerStonecutter) player.openContainer).setSelectedRecipe(message.recipeIndex);
            }
            return null;
        }
    }
}
