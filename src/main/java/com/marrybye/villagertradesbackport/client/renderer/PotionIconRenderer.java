package com.marrybye.villagertradesbackport.client.renderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class PotionIconRenderer {

    private PotionIconRenderer() {}

    public static void drawIcon(Minecraft mc, ResourceLocation texture, int x, int y) {
        if (mc == null || texture == null) {
            return;
        }
        mc.getTextureManager()
            .bindTexture(texture);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(x, y + 18, 0.0D, 0.0D, 1.0D);
        tessellator.addVertexWithUV(x + 18, y + 18, 0.0D, 1.0D, 1.0D);
        tessellator.addVertexWithUV(x + 18, y, 0.0D, 1.0D, 0.0D);
        tessellator.addVertexWithUV(x, y, 0.0D, 0.0D, 0.0D);
        tessellator.draw();
    }
}
