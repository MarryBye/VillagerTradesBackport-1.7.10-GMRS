package com.marrybye.villagertradesbackport.client.renderer;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;

import org.lwjgl.opengl.GL11;

import com.marrybye.villagertradesbackport.common.block.BlockStonecutter;
import com.marrybye.villagertradesbackport.common.block.ModBlocks;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Renders the 26.4 stonecutter: 9px stone base and the animated saw blade plane in the centre. */
@SideOnly(Side.CLIENT)
public class StonecutterBlockRenderer implements ISimpleBlockRenderingHandler {

    @Override
    public int getRenderId() {
        return BlockStonecutter.renderId;
    }

    @Override
    public boolean renderWorldBlock(net.minecraft.world.IBlockAccess world, int x, int y, int z, Block block,
        int modelId, RenderBlocks renderer) {
        Tessellator tessellator = Tessellator.instance;
        tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
        appendStonecutterGeometry(tessellator, world.getBlockMetadata(x, y, z), x, y, z);
        return true;
    }

    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
        renderStonecutter(metadata, -0.5D, -0.5D, -0.5D);
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return true;
    }

    /** Item rendering entry point; starts and flushes its own tessellation pass. */
    public static void renderStonecutter(int meta, double x, double y, double z) {
        GL11.glPushMatrix();
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glTranslatef((float) x, (float) y, (float) z);
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(TextureMap.locationBlocksTexture);

        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        appendStonecutterGeometry(tessellator, meta, 0.0D, 0.0D, 0.0D);
        tessellator.draw();
        GL11.glPopMatrix();
    }

    private static void appendStonecutterGeometry(Tessellator tessellator, int meta, double ox, double oy, double oz) {
        BlockStonecutter block = ModBlocks.stonecutter;
        IIcon fallback = Blocks.stone.getIcon(0, 0);
        IIcon top = block != null && block.topIcon != null ? block.topIcon : fallback;
        IIcon side = block != null && block.sideIcon != null ? block.sideIcon : fallback;
        IIcon bottom = block != null && block.bottomIcon != null ? block.bottomIcon : fallback;
        IIcon saw = block != null && block.sawIcon != null ? block.sawIcon : fallback;

        // 26.4 stonecutter.json base: [0,0,0] to [16,9,16]; the cube is symmetric on all four sides.
        ModelFaceRenderer.appendBox(tessellator, 0, 0, 0, 16, 9, 16, bottom, top, side, side, side, side, ox, oy, oz);

        // 26.4 blockstate rotations: facing north 0, east 90, south 180, west 270. Converted to the GL rotation
        // used by the model, north maps to meta 0, east to 1, south to 2 and west to 3.
        int rotationSteps = (4 - (meta & 3)) & 3;
        // 26.4 saw blade: [1,9,8] to [15,16,8] with explicit UVs [1,9,15,16] and mirrored south UV.
        appendSawFace(tessellator, saw, false, rotationSteps, ox, oy, oz);
        appendSawFace(tessellator, saw, true, rotationSteps, ox, oy, oz);
    }

    private static void appendSawFace(Tessellator tessellator, IIcon saw, boolean southFace, int rotationSteps,
        double ox, double oy, double oz) {
        double minX = 1.0D / 16.0D;
        double maxX = 15.0D / 16.0D;
        double minY = 9.0D / 16.0D;
        double maxY = 1.0D;
        double planeZ = 8.0D / 16.0D;

        double uFirst = southFace ? 15.0D : 1.0D;
        double uSecond = southFace ? 1.0D : 15.0D;
        double minU = saw.getInterpolatedU(uFirst);
        double maxU = saw.getInterpolatedU(uSecond);
        double minV = saw.getInterpolatedV(9.0D);
        double maxV = saw.getInterpolatedV(16.0D);

        // The blade is a two-sided plane; the south UV is mirrored to keep the saw upright on both sides.
        double[] xs;
        double[] ys;
        double[] zs;
        double[] us;
        double[] vs;
        if (!southFace) {
            xs = new double[] { maxX, minX, minX, maxX };
            ys = new double[] { minY, minY, maxY, maxY };
            zs = new double[] { planeZ, planeZ, planeZ, planeZ };
            us = new double[] { minU, maxU, maxU, minU };
            vs = new double[] { maxV, maxV, minV, minV };
        } else {
            xs = new double[] { minX, maxX, maxX, minX };
            ys = new double[] { minY, minY, maxY, maxY };
            zs = new double[] { planeZ, planeZ, planeZ, planeZ };
            us = new double[] { minU, maxU, maxU, minU };
            vs = new double[] { maxV, maxV, minV, minV };
        }

        float normalX = 0.0F;
        float normalZ = southFace ? 1.0F : -1.0F;
        switch (rotationSteps) {
            case 1:
                normalX = normalZ;
                normalZ = 0.0F;
                break;
            case 2:
                normalX = 0.0F;
                normalZ = -normalZ;
                break;
            case 3:
                normalX = -normalZ;
                normalZ = 0.0F;
                break;
            default:
                break;
        }
        float shade = Math.abs(normalX) > 0.0F ? 0.6F : 0.8F;
        tessellator.setNormal(normalX, 0.0F, normalZ);
        tessellator.setColorOpaque_F(shade, shade, shade);

        for (int i = 0; i < 4; ++i) {
            double lx = xs[i];
            double lz = zs[i];
            double dx = lx - 0.5D;
            double dz = lz - 0.5D;
            double rx;
            double rz;
            switch (rotationSteps) {
                case 1:
                    rx = 0.5D + dz;
                    rz = 0.5D - dx;
                    break;
                case 2:
                    rx = 0.5D - dx;
                    rz = 0.5D - dz;
                    break;
                case 3:
                    rx = 0.5D - dz;
                    rz = 0.5D + dx;
                    break;
                default:
                    rx = lx;
                    rz = lz;
                    break;
            }
            tessellator.addVertexWithUV(rx + ox, ys[i] + oy, rz + oz, us[i], vs[i]);
        }
    }
}
