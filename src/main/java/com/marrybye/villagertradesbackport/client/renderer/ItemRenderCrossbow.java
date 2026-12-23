package com.marrybye.villagertradesbackport.client.renderer;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.IItemRenderer;

import org.lwjgl.opengl.GL11;

import com.marrybye.villagertradesbackport.common.item.CrossbowShooting;
import com.marrybye.villagertradesbackport.common.item.ItemCrossbow;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Crossbow held like in 26.4: pointing forward, turned while it is drawn and centred once it is loaded. */
public class ItemRenderCrossbow implements IItemRenderer {

    private static float partialTicks;

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        partialTicks = event.renderTickTime;
    }

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return false;
    }

    /** Ticks for which the entity has been drawing this crossbow. */
    private static int getDrawTicks(EntityLivingBase holder, ItemStack stack) {
        if (!(holder instanceof EntityPlayer) || ((EntityPlayer) holder).getItemInUse() == null) {
            return 0;
        }
        EntityPlayer player = (EntityPlayer) holder;
        return player.getItemInUse()
            .getItem() == stack.getItem() ? player.getItemInUseDuration() : 0;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
        EntityLivingBase holder = data.length > 1 && data[1] instanceof EntityLivingBase ? (EntityLivingBase) data[1]
            : null;
        int drawTicks = getDrawTicks(holder, stack);
        GL11.glPushMatrix();
        if (type == ItemRenderType.EQUIPPED) {
            HeldItemTransforms.undoThirdPerson();
            HeldItemTransforms.moveToHand();
            HeldItemTransforms.applyCrossbowDisplay();
        } else {
            HeldItemTransforms.undoFirstPerson();
            if (CrossbowShooting.isCharged(stack)) {
                if (holder == null || holder.getSwingProgress(1.0F) < 0.001F) {
                    GL11.glTranslatef(-0.641864F, 0.0F, 0.0F);
                    GL11.glRotatef(10.0F, 0.0F, 1.0F, 0.0F);
                }
            } else if (drawTicks > 0) {
                applyDrawing(stack, drawTicks);
            }
            HeldItemTransforms.applyDisplay(-90.0F, 0.0F, -55.0F, 1.13F, 3.2F, 1.13F, 0.68F);
        }
        HeldItemTransforms.renderSprite(stack, ((ItemCrossbow) stack.getItem()).getDrawIcon(stack, drawTicks));
        GL11.glPopMatrix();
    }

    private static void applyDrawing(ItemStack stack, int drawTicks) {
        GL11.glTranslatef(-0.4785682F, -0.094387F, 0.05731531F);
        GL11.glRotatef(-11.935F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(65.3F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-9.785F, 0.0F, 0.0F, 1.0F);
        float held = drawTicks + partialTicks;
        float power = Math.min(1.0F, held / CrossbowShooting.getChargeDuration(stack));
        if (power > 0.1F) {
            GL11.glTranslatef(0.0F, MathHelper.sin((held - 0.1F) * 1.3F) * (power - 0.1F) * 0.004F, 0.0F);
        }
        GL11.glTranslatef(0.0F, 0.0F, power * 0.04F);
        GL11.glScalef(1.0F, 1.0F, 1.0F + power * 0.2F);
        GL11.glRotatef(-45.0F, 0.0F, 1.0F, 0.0F);
    }
}
