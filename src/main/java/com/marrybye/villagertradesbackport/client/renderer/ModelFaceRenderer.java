package com.marrybye.villagertradesbackport.client.renderer;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Small textured cuboid helper for block models ported from the 26.4 model JSON files. Box coordinates are given in
 * model pixels from 0 to 16, and faces without explicit UVs use the same automatic projection rules as modern block
 * models. The offset is added directly to every vertex so the geometry can be appended to the shared world tessellator
 * without GL translation.
 */
@SideOnly(Side.CLIENT)
public final class ModelFaceRenderer {

    private ModelFaceRenderer() {}

    public static void appendBox(Tessellator tess, double fromX, double fromY, double fromZ, double toX, double toY,
        double toZ, IIcon down, IIcon up, IIcon north, IIcon south, IIcon west, IIcon east) {
        appendBox(tess, fromX, fromY, fromZ, toX, toY, toZ, down, up, north, south, west, east, 0.0D, 0.0D, 0.0D);
    }

    public static void appendBox(Tessellator tess, double fromX, double fromY, double fromZ, double toX, double toY,
        double toZ, IIcon down, IIcon up, IIcon north, IIcon south, IIcon west, IIcon east, double ox, double oy,
        double oz) {
        double minX = fromX / 16.0D;
        double minY = fromY / 16.0D;
        double minZ = fromZ / 16.0D;
        double maxX = toX / 16.0D;
        double maxY = toY / 16.0D;
        double maxZ = toZ / 16.0D;
        if (down != null) {
            renderFaceDown(
                tess,
                minX,
                minY,
                minZ,
                maxX,
                maxY,
                maxZ,
                down,
                fromX,
                16.0D - toZ,
                toX,
                16.0D - fromZ,
                ox,
                oy,
                oz);
        }
        if (up != null) {
            renderFaceUp(tess, minX, minY, minZ, maxX, maxY, maxZ, up, fromX, fromZ, toX, toZ, ox, oy, oz);
        }
        if (north != null) {
            renderFaceNorth(
                tess,
                minX,
                minY,
                minZ,
                maxX,
                maxY,
                maxZ,
                north,
                16.0D - toX,
                16.0D - toY,
                16.0D - fromX,
                16.0D - fromY,
                ox,
                oy,
                oz);
        }
        if (south != null) {
            renderFaceSouth(
                tess,
                minX,
                minY,
                minZ,
                maxX,
                maxY,
                maxZ,
                south,
                fromX,
                16.0D - toY,
                toX,
                16.0D - fromY,
                ox,
                oy,
                oz);
        }
        if (west != null) {
            renderFaceWest(
                tess,
                minX,
                minY,
                minZ,
                maxX,
                maxY,
                maxZ,
                west,
                fromZ,
                16.0D - toY,
                toZ,
                16.0D - fromY,
                ox,
                oy,
                oz);
        }
        if (east != null) {
            renderFaceEast(
                tess,
                minX,
                minY,
                minZ,
                maxX,
                maxY,
                maxZ,
                east,
                16.0D - toZ,
                16.0D - toY,
                16.0D - fromZ,
                16.0D - fromY,
                ox,
                oy,
                oz);
        }
    }

    public static void renderFaceDown(Tessellator tess, double minX, double minY, double minZ, double maxX, double maxY,
        double maxZ, IIcon icon, double u1, double v1, double u2, double v2, double ox, double oy, double oz) {
        tess.setNormal(0.0F, -1.0F, 0.0F);
        tess.setColorOpaque_F(0.5F, 0.5F, 0.5F);
        double minU = icon.getInterpolatedU(u1);
        double maxU = icon.getInterpolatedU(u2);
        double minV = icon.getInterpolatedV(v1);
        double maxV = icon.getInterpolatedV(v2);
        tess.addVertexWithUV(minX + ox, minY + oy, maxZ + oz, minU, maxV);
        tess.addVertexWithUV(minX + ox, minY + oy, minZ + oz, minU, minV);
        tess.addVertexWithUV(maxX + ox, minY + oy, minZ + oz, maxU, minV);
        tess.addVertexWithUV(maxX + ox, minY + oy, maxZ + oz, maxU, maxV);
    }

    public static void renderFaceUp(Tessellator tess, double minX, double minY, double minZ, double maxX, double maxY,
        double maxZ, IIcon icon, double u1, double v1, double u2, double v2, double ox, double oy, double oz) {
        tess.setNormal(0.0F, 1.0F, 0.0F);
        tess.setColorOpaque_F(1.0F, 1.0F, 1.0F);
        double minU = icon.getInterpolatedU(u1);
        double maxU = icon.getInterpolatedU(u2);
        double minV = icon.getInterpolatedV(v1);
        double maxV = icon.getInterpolatedV(v2);
        tess.addVertexWithUV(minX + ox, maxY + oy, minZ + oz, minU, minV);
        tess.addVertexWithUV(minX + ox, maxY + oy, maxZ + oz, minU, maxV);
        tess.addVertexWithUV(maxX + ox, maxY + oy, maxZ + oz, maxU, maxV);
        tess.addVertexWithUV(maxX + ox, maxY + oy, minZ + oz, maxU, minV);
    }

    public static void renderFaceNorth(Tessellator tess, double minX, double minY, double minZ, double maxX,
        double maxY, double maxZ, IIcon icon, double u1, double v1, double u2, double v2, double ox, double oy,
        double oz) {
        tess.setNormal(0.0F, 0.0F, -1.0F);
        tess.setColorOpaque_F(0.8F, 0.8F, 0.8F);
        double minU = icon.getInterpolatedU(u1);
        double maxU = icon.getInterpolatedU(u2);
        double minV = icon.getInterpolatedV(v1);
        double maxV = icon.getInterpolatedV(v2);
        tess.addVertexWithUV(maxX + ox, minY + oy, minZ + oz, minU, maxV);
        tess.addVertexWithUV(minX + ox, minY + oy, minZ + oz, maxU, maxV);
        tess.addVertexWithUV(minX + ox, maxY + oy, minZ + oz, maxU, minV);
        tess.addVertexWithUV(maxX + ox, maxY + oy, minZ + oz, minU, minV);
    }

    public static void renderFaceSouth(Tessellator tess, double minX, double minY, double minZ, double maxX,
        double maxY, double maxZ, IIcon icon, double u1, double v1, double u2, double v2, double ox, double oy,
        double oz) {
        tess.setNormal(0.0F, 0.0F, 1.0F);
        tess.setColorOpaque_F(0.8F, 0.8F, 0.8F);
        double minU = icon.getInterpolatedU(u1);
        double maxU = icon.getInterpolatedU(u2);
        double minV = icon.getInterpolatedV(v1);
        double maxV = icon.getInterpolatedV(v2);
        tess.addVertexWithUV(minX + ox, minY + oy, maxZ + oz, minU, maxV);
        tess.addVertexWithUV(maxX + ox, minY + oy, maxZ + oz, maxU, maxV);
        tess.addVertexWithUV(maxX + ox, maxY + oy, maxZ + oz, maxU, minV);
        tess.addVertexWithUV(minX + ox, maxY + oy, maxZ + oz, minU, minV);
    }

    public static void renderFaceWest(Tessellator tess, double minX, double minY, double minZ, double maxX, double maxY,
        double maxZ, IIcon icon, double u1, double v1, double u2, double v2, double ox, double oy, double oz) {
        tess.setNormal(-1.0F, 0.0F, 0.0F);
        tess.setColorOpaque_F(0.6F, 0.6F, 0.6F);
        double minU = icon.getInterpolatedU(u1);
        double maxU = icon.getInterpolatedU(u2);
        double minV = icon.getInterpolatedV(v1);
        double maxV = icon.getInterpolatedV(v2);
        tess.addVertexWithUV(minX + ox, minY + oy, minZ + oz, minU, maxV);
        tess.addVertexWithUV(minX + ox, minY + oy, maxZ + oz, maxU, maxV);
        tess.addVertexWithUV(minX + ox, maxY + oy, maxZ + oz, maxU, minV);
        tess.addVertexWithUV(minX + ox, maxY + oy, minZ + oz, minU, minV);
    }

    public static void renderFaceEast(Tessellator tess, double minX, double minY, double minZ, double maxX, double maxY,
        double maxZ, IIcon icon, double u1, double v1, double u2, double v2, double ox, double oy, double oz) {
        tess.setNormal(1.0F, 0.0F, 0.0F);
        tess.setColorOpaque_F(0.6F, 0.6F, 0.6F);
        double minU = icon.getInterpolatedU(u1);
        double maxU = icon.getInterpolatedU(u2);
        double minV = icon.getInterpolatedV(v1);
        double maxV = icon.getInterpolatedV(v2);
        tess.addVertexWithUV(maxX + ox, minY + oy, maxZ + oz, minU, maxV);
        tess.addVertexWithUV(maxX + ox, minY + oy, minZ + oz, maxU, maxV);
        tess.addVertexWithUV(maxX + ox, maxY + oy, minZ + oz, maxU, minV);
        tess.addVertexWithUV(maxX + ox, maxY + oy, maxZ + oz, minU, minV);
    }
}
