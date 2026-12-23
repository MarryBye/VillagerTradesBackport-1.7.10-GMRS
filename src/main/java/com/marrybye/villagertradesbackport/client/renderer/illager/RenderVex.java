package com.marrybye.villagertradesbackport.client.renderer.illager;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.villagertradesbackport.client.renderer.HeldItemTransforms;
import com.marrybye.villagertradesbackport.common.entity.EntityVex;

public class RenderVex extends RenderLiving {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        "villagertradesbackport",
        "textures/entity/illager/vex.png");
    private static final ResourceLocation CHARGING_TEXTURE = new ResourceLocation(
        "villagertradesbackport",
        "textures/entity/illager/vex_charging.png");

    private final ModelVex model;

    public RenderVex() {
        super(new ModelVex(), 0.3F);
        this.model = (ModelVex) this.mainModel;
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return ((EntityVex) entity).isCharging() ? CHARGING_TEXTURE : TEXTURE;
    }

    /** The wings are translucent. */
    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
        GL11.glEnable(GL11.GL_BLEND);
        OpenGlHelper.glBlendFunc(770, 771, 1, 0);
    }

    @Override
    protected void renderEquippedItems(EntityLivingBase entity, float partialTicks) {
        GL11.glDisable(GL11.GL_BLEND);
        ItemStack held = entity.getHeldItem();
        if (held == null) {
            return;
        }
        GL11.glPushMatrix();
        this.model.root.postRender(0.0625F);
        this.model.body.postRender(0.0625F);
        this.model.rightArm.postRender(0.0625F);
        GL11.glScalef(0.55F, 0.55F, 0.55F);
        GL11.glTranslatef(0.046875F, -0.15625F, 0.078125F);
        HeldItemTransforms.moveToHand();
        HeldItemTransforms.applyHandheldDisplay();
        HeldItemTransforms.renderSprite(
            held,
            held.getItem()
                .getIcon(held, 0));
        GL11.glPopMatrix();
    }
}
