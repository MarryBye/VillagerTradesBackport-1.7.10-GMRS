package com.marrybye.villagertradesbackport.client.renderer.banner;

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.villagertradesbackport.common.banner.TileEntityBanner;

public class TileEntityBannerRenderer extends TileEntitySpecialRenderer {

    /** Rotation of a wall banner by block metadata: north, south, west, east. */
    private static final float[] WALL_ANGLES = { 0.0F, 0.0F, 180.0F, 0.0F, 90.0F, 270.0F };

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        TileEntityBanner banner = (TileEntityBanner) tile;
        int meta = tile.getBlockMetadata();
        float angle = banner.isStanding() ? meta * 22.5F : meta < WALL_ANGLES.length ? WALL_ANGLES[meta] : 0.0F;
        long time = tile.getWorldObj() != null ? tile.getWorldObj()
            .getTotalWorldTime() : 0L;
        float phase = (Math.floorMod(tile.xCoord * 7 + tile.yCoord * 9 + tile.zCoord * 13 + time, 100L) + partialTicks)
            / 100.0F;
        GL11.glPushMatrix();
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glTranslatef((float) x + 0.5F, (float) y, (float) z + 0.5F);
        GL11.glRotatef(-angle, 0.0F, 1.0F, 0.0F);
        BannerRenderer.render(banner.getBaseColor(), banner.getLayers(), banner.isStanding(), phase);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();
    }
}
