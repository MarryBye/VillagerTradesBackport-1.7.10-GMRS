package com.marrybye.villagertradesbackport.client.renderer.illager;

import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.villagertradesbackport.common.entity.EntityEvokerFangs;

public class RenderEvokerFangs extends Render {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        "villagertradesbackport",
        "textures/entity/illager/evoker_fangs.png");

    private final ModelEvokerFangs model = new ModelEvokerFangs();

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        float progress = ((EntityEvokerFangs) entity).getAnimationProgress(partialTicks);
        if (progress <= 0.0F) {
            return;
        }
        float size = progress > 0.9F ? (1.0F - progress) / 0.1F : 1.0F;
        if (size <= 0.0F) {
            return;
        }
        GL11.glPushMatrix();
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glTranslated(x, y, z);
        GL11.glRotatef(90.0F - entity.rotationYaw, 0.0F, 1.0F, 0.0F);
        GL11.glScalef(-1.0F, -1.0F, 1.0F);
        GL11.glTranslatef(0.0F, -1.501F + ModelEvokerFangs.getRootY(size) / 16.0F, 0.0F);
        GL11.glScalef(size, size, size);
        this.bindEntityTexture(entity);
        this.model.render(progress, 0.0625F);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glPopMatrix();
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }
}
