package com.marrybye.villagertradesbackport.mixins;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.server.S3FPacketCustomPayload;
import net.minecraft.village.MerchantRecipeList;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.villagertradesbackport.client.gui.GuiVillager;
import com.marrybye.villagertradesbackport.common.container.ContainerVillager;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

@SideOnly(Side.CLIENT)
@Mixin(NetHandlerPlayClient.class)
public abstract class MixinNetHandlerPlayClient {

    @Inject(method = "handleCustomPayload", at = @At("HEAD"), cancellable = true)
    private void villagertrades$handleTradeList(S3FPacketCustomPayload packet, CallbackInfo ci) {
        if (packet == null || !"MC|TrList".equals(packet.func_149169_c())) {
            return;
        }
        ByteBuf bytebuf = Unpooled.wrappedBuffer(packet.func_149168_d());
        try {
            int windowId = bytebuf.readInt();
            Minecraft mc = Minecraft.getMinecraft();
            if (mc == null || mc.thePlayer == null) {
                return;
            }
            ContainerVillager container = null;
            EntityPlayer player = mc.thePlayer;
            Container open = player.openContainer;
            if (open instanceof ContainerVillager && open.windowId == windowId) {
                container = (ContainerVillager) open;
            } else {
                GuiScreen screen = mc.currentScreen;
                if (screen instanceof GuiVillager) {
                    ContainerVillager guiContainer = ((GuiVillager) screen).getContainer();
                    if (guiContainer != null && guiContainer.windowId == windowId) {
                        container = guiContainer;
                    }
                }
            }
            if (container == null) {
                return;
            }
            MerchantRecipeList recipes = MerchantRecipeList.func_151390_b(new PacketBuffer(bytebuf));
            if (container.getMerchant() != null) {
                container.getMerchant()
                    .setRecipes(recipes);
            }
            container.onTradeRecipesReplaced();
            ci.cancel();
        } catch (Exception e) {
            com.marrybye.villagertradesbackport.VillagerTradesBackport
                .debug("Failed to handle trade list payload: {}", e.toString());
        } finally {
            bytebuf.release();
        }
    }
}
