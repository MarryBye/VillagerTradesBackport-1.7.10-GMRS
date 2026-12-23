package com.marrybye.villagertradesbackport.client.renderer;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import org.lwjgl.opengl.GL11;

import com.marrybye.villagertradesbackport.client.ClientRaidState;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Particles around the saved entity and the totem that floats up in front of the player who used it. */
public class TotemAnimation {

    private static final int DURATION = 40;
    private static final int EMITTER_LIFE = 30;
    private static final int PARTICLES_PER_TICK = 16;

    private static final class Emitter {

        private final Entity entity;
        private int age;

        private Emitter(Entity entity) {
            this.entity = entity;
        }
    }

    private final Random random = new Random();
    private final List<Emitter> emitters = new ArrayList<Emitter>();
    private ItemStack totem;
    private int ticksLeft;
    private float offsetX;
    private float offsetY;

    public void start(Entity entity, ItemStack stack) {
        entity.worldObj.playSound(
            entity.posX,
            entity.posY,
            entity.posZ,
            "villagertradesbackport:item.totem.use",
            1.0F,
            1.0F,
            false);
        this.emitters.add(new Emitter(entity));
        if (entity == Minecraft.getMinecraft().thePlayer) {
            this.totem = stack;
            this.ticksLeft = DURATION;
            this.offsetX = this.random.nextFloat() * 2.0F - 1.0F;
            this.offsetY = this.random.nextFloat() * 2.0F - 1.0F;
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null) {
            this.emitters.clear();
            this.totem = null;
            ClientRaidState.clear();
            return;
        }
        if (mc.isGamePaused()) {
            return;
        }
        if (this.totem != null && --this.ticksLeft <= 0) {
            this.totem = null;
        }
        Iterator<Emitter> iterator = this.emitters.iterator();
        while (iterator.hasNext()) {
            Emitter emitter = iterator.next();
            this.emit(mc, emitter.entity);
            if (++emitter.age >= EMITTER_LIFE || emitter.entity.worldObj != mc.theWorld) {
                iterator.remove();
            }
        }
    }

    /** 26.4 TrackingEmitter. */
    private void emit(Minecraft mc, Entity entity) {
        double feet = entity.boundingBox.minY;
        for (int i = 0; i < PARTICLES_PER_TICK; ++i) {
            double x = this.random.nextFloat() * 2.0F - 1.0F;
            double y = this.random.nextFloat() * 2.0F - 1.0F;
            double z = this.random.nextFloat() * 2.0F - 1.0F;
            if (x * x + y * y + z * z > 1.0D) {
                continue;
            }
            mc.effectRenderer.addEffect(
                new TotemParticle(
                    mc.theWorld,
                    entity.posX + entity.width * x / 4.0D,
                    feet + entity.height * (0.5D + y / 4.0D),
                    entity.posZ + entity.width * z / 4.0D,
                    x,
                    y + 0.2D,
                    z));
        }
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL || this.totem == null) {
            return;
        }
        float time = (DURATION - this.ticksLeft + event.partialTicks) / DURATION;
        float squared = time * time;
        float cubed = time * squared;
        float eased = 10.25F * cubed * squared - 24.95F * squared * squared
            + 25.5F * cubed
            - 13.8F * squared
            + 4.0F * time;
        float angle = eased * (float) Math.PI;
        float drift = MathHelper.abs(MathHelper.sin(angle * 2.0F));
        float width = event.resolution.getScaledWidth();
        float height = event.resolution.getScaledHeight();
        float size = 50.0F + 175.0F * MathHelper.sin(angle);

        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushMatrix();
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(true);
        GL11.glDisable(GL11.GL_CULL_FACE);
        RenderHelper.enableGUIStandardItemLighting();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glTranslatef(
            width / 2.0F + this.offsetX * (width / 4.0F) * drift,
            height / 2.0F + this.offsetY * (height / 4.0F) * drift,
            500.0F);
        GL11.glScalef(size, -size, size);
        GL11.glRotatef(900.0F * MathHelper.abs(MathHelper.sin(angle)), 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(6.0F * MathHelper.cos(time * 8.0F), 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(6.0F * MathHelper.cos(time * 8.0F), 0.0F, 0.0F, 1.0F);
        GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
        HeldItemTransforms.renderSprite(
            this.totem,
            this.totem.getItem()
                .getIcon(this.totem, 0));
        RenderHelper.disableStandardItemLighting();
        GL11.glPopMatrix();
        GL11.glPopAttrib();
    }
}
