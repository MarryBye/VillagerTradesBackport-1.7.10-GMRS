package com.marrybye.villagertradesbackport.client.renderer;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import org.lwjgl.opengl.GL11;

import com.marrybye.villagertradesbackport.common.block.BlockComposter;
import com.marrybye.villagertradesbackport.common.block.ModBlocks;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Renders the 26.4 composter cuboid frame and its compost contents. */
@SideOnly(Side.CLIENT)
public class ComposterBlockRenderer implements ISimpleBlockRenderingHandler {

    @Override
    public int getRenderId() {
        return BlockComposter.renderId;
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId,
        RenderBlocks renderer) {
        Tessellator tessellator = Tessellator.instance;
        tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
        appendComposterGeometry(tessellator, world.getBlockMetadata(x, y, z), x, y, z);
        return true;
    }

    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
        renderComposter(metadata, -0.5D, -0.5D, -0.5D);
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return true;
    }

    /** Item rendering entry point; starts and flushes its own tessellation pass. */
    public static void renderComposter(int meta, double x, double y, double z) {
        GL11.glPushMatrix();
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glTranslatef((float) x, (float) y, (float) z);
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(TextureMap.locationBlocksTexture);

        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        appendComposterGeometry(tessellator, meta, 0.0D, 0.0D, 0.0D);
        tessellator.draw();
        GL11.glPopMatrix();
    }

    private static void appendComposterGeometry(Tessellator tessellator, int meta, double ox, double oy, double oz) {
        BlockComposter block = ModBlocks.composter;
        IIcon fallback = Blocks.planks.getIcon(0, 0);
        IIcon top = block != null && block.topIcon != null ? block.topIcon : fallback;
        IIcon side = block != null && block.sideIcon != null ? block.sideIcon : fallback;
        IIcon bottom = block != null && block.bottomIcon != null ? block.bottomIcon : fallback;
        IIcon ready = block != null && block.readyIcon != null ? block.readyIcon : bottom;
        IIcon compost = block != null && block.compostIcon != null ? block.compostIcon : bottom;

        // 26.4 composter.json: floor, four 2px-wide outer walls, and an open 12x12 centre.
        ModelFaceRenderer
            .appendBox(tessellator, 0, 0, 0, 16, 2, 16, bottom, bottom, null, null, null, null, ox, oy, oz);
        ModelFaceRenderer.appendBox(tessellator, 0, 0, 0, 2, 16, 16, null, top, side, side, side, side, ox, oy, oz);
        ModelFaceRenderer.appendBox(tessellator, 14, 0, 0, 16, 16, 16, null, top, side, side, side, side, ox, oy, oz);
        ModelFaceRenderer.appendBox(tessellator, 2, 0, 0, 14, 16, 2, null, top, side, side, null, null, ox, oy, oz);
        ModelFaceRenderer.appendBox(tessellator, 2, 0, 14, 14, 16, 16, null, top, side, side, null, null, ox, oy, oz);

        // 26.4 composter_contents1..7 and composter_contents_ready only add the top face.
        if (meta >= 1) {
            int height = meta >= 8 ? 15 : 2 * meta + 1;
            IIcon contents = meta >= 8 ? ready : compost;
            ModelFaceRenderer
                .appendBox(tessellator, 2, 0, 2, 14, height, 14, null, contents, null, null, null, null, ox, oy, oz);
        }
    }
}
