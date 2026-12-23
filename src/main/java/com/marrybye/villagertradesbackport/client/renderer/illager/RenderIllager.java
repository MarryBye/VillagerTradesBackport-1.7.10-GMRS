package com.marrybye.villagertradesbackport.client.renderer.illager;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.villagertradesbackport.client.renderer.HeldItemTransforms;
import com.marrybye.villagertradesbackport.client.renderer.banner.BannerRenderer;
import com.marrybye.villagertradesbackport.common.banner.BannerData;
import com.marrybye.villagertradesbackport.common.entity.EntityIllager;
import com.marrybye.villagertradesbackport.common.entity.EntityPillager;
import com.marrybye.villagertradesbackport.common.item.ItemCrossbow;
import com.marrybye.villagertradesbackport.common.item.ModItems;

/** Renders pillagers, vindicators and evokers with their weapon and the banner of a captain. */
public class RenderIllager extends RenderLiving {

    private static final int HEAD_SLOT = 4;
    private static final float SCALE = 0.9375F;

    private final ModelIllager model;
    private final ResourceLocation texture;

    public RenderIllager(String name) {
        super(new ModelIllager(), 0.5F);
        this.model = (ModelIllager) this.mainModel;
        this.texture = new ResourceLocation("villagertradesbackport", "textures/entity/illager/" + name + ".png");
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return this.texture;
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
        GL11.glScalef(SCALE, SCALE, SCALE);
    }

    @Override
    protected void renderEquippedItems(EntityLivingBase entity, float partialTicks) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        ItemStack hat = entity.getEquipmentInSlot(HEAD_SLOT);
        if (BannerData.isBanner(hat)) {
            GL11.glPushMatrix();
            this.model.head.postRender(0.0625F);
            BannerRenderer.renderOnHead(hat);
            GL11.glPopMatrix();
        }
        ItemStack held = entity.getHeldItem();
        if (held == null || ((EntityIllager) entity).getArmPose() == EntityIllager.ArmPose.CROSSED) {
            return;
        }
        GL11.glPushMatrix();
        this.model.rightArm.postRender(0.0625F);
        HeldItemTransforms.moveToHand();
        IIcon icon;
        if (ModItems.isCrossbow(held)) {
            HeldItemTransforms.applyCrossbowDisplay();
            icon = held.getItem() instanceof ItemCrossbow && entity instanceof EntityPillager
                ? ((ItemCrossbow) held.getItem()).getDrawIcon(held, ((EntityPillager) entity).getChargeTicks())
                : held.getItem()
                    .getIcon(held, 0);
        } else {
            HeldItemTransforms.applyHandheldDisplay();
            icon = held.getItem()
                .getIcon(held, 0);
        }
        HeldItemTransforms.renderSprite(held, icon);
        GL11.glPopMatrix();
    }
}
