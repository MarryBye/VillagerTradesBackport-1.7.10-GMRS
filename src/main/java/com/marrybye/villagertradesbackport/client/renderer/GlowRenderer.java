package com.marrybye.villagertradesbackport.client.renderer;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * White outline of glowing entities that is visible through walls. The entities are first drawn into the depth buffer
 * only, then their edges with thick lines: what remains visible is the part of the lines outside of the silhouettes.
 */
public class GlowRenderer {

    private static final float LINE_WIDTH = 4.0F;
    private static final float FULL_LIGHT = 240.0F;

    /** End of the glow in world time by entity id. */
    private final Map<Integer, Long> glowing = new HashMap<Integer, Long>();
    private World world;

    public void add(World world, int[] entityIds, int ticks) {
        if (this.world != world) {
            this.world = world;
            this.glowing.clear();
        }
        for (int id : entityIds) {
            this.glowing.put(id, world.getTotalWorldTime() + ticks);
        }
    }

    /** The depth buffer is cleared here, so everything else has to be drawn before. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onRenderWorldLast(RenderWorldLastEvent event) {
        if (this.glowing.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld != this.world) {
            this.glowing.clear();
            this.world = null;
            return;
        }
        List<Entity> entities = this.getEntities();
        if (!entities.isEmpty()) {
            this.renderOutlines(mc, entities, event.partialTicks);
        }
    }

    private List<Entity> getEntities() {
        List<Entity> entities = new ArrayList<Entity>();
        long now = this.world.getTotalWorldTime();
        Iterator<Map.Entry<Integer, Long>> iterator = this.glowing.entrySet()
            .iterator();
        while (iterator.hasNext()) {
            Map.Entry<Integer, Long> entry = iterator.next();
            Entity entity = this.world.getEntityByID(entry.getKey());
            if (entry.getValue() <= now) {
                iterator.remove();
            } else if (entity != null && !entity.isDead) {
                entities.add(entity);
            }
        }
        return entities;
    }

    private void renderOutlines(Minecraft mc, List<Entity> entities, float partialTicks) {
        mc.entityRenderer.enableLightmap(partialTicks);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushMatrix();
        try {
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, FULL_LIGHT, FULL_LIGHT);
            GL11.glDisable(GL11.GL_FOG);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_BLEND);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glDepthFunc(GL11.GL_LEQUAL);
            GL11.glDepthMask(true);
            GL11.glClear(GL11.GL_DEPTH_BUFFER_BIT);

            GL11.glColorMask(false, false, false, false);
            GL11.glDepthRange(0.0D, 0.0D);
            this.renderAll(entities, partialTicks);

            GL11.glColorMask(true, true, true, false);
            GL11.glDepthRange(0.1D, 1.0D);
            GL11.glPolygonMode(GL11.GL_FRONT_AND_BACK, GL11.GL_LINE);
            GL11.glLineWidth(LINE_WIDTH);
            useWhiteTexture();
            this.renderAll(entities, partialTicks);
        } finally {
            GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL11.GL_MODULATE);
            GL11.glPolygonMode(GL11.GL_FRONT_AND_BACK, GL11.GL_FILL);
            GL11.glLineWidth(1.0F);
            GL11.glDepthRange(0.0D, 1.0D);
            GL11.glColorMask(true, true, true, true);
            GL11.glPopMatrix();
            GL11.glPopAttrib();
            mc.entityRenderer.disableLightmap(partialTicks);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    /** Takes the color from a constant and only the transparency from the texture. */
    private static void useWhiteTexture() {
        FloatBuffer white = BufferUtils.createFloatBuffer(4);
        white.put(new float[] { 1.0F, 1.0F, 1.0F, 1.0F })
            .flip();
        GL11.glTexEnv(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_COLOR, white);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL13.GL_COMBINE);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_COMBINE_RGB, GL11.GL_REPLACE);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_SOURCE0_RGB, GL13.GL_CONSTANT);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_OPERAND0_RGB, GL11.GL_SRC_COLOR);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_COMBINE_ALPHA, GL11.GL_REPLACE);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_SOURCE0_ALPHA, GL11.GL_TEXTURE);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_OPERAND0_ALPHA, GL11.GL_SRC_ALPHA);
    }

    private void renderAll(List<Entity> entities, float partialTicks) {
        for (Entity entity : entities) {
            Render renderer = RenderManager.instance.getEntityRenderObject(entity);
            if (renderer == null) {
                continue;
            }
            double x = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * partialTicks;
            double y = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * partialTicks;
            double z = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * partialTicks;
            float yaw = entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * partialTicks;
            renderer.doRender(
                entity,
                x - RenderManager.renderPosX,
                y - RenderManager.renderPosY,
                z - RenderManager.renderPosZ,
                yaw,
                partialTicks);
        }
    }
}
