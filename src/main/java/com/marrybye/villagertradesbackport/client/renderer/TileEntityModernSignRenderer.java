package com.marrybye.villagertradesbackport.client.renderer;

import net.minecraft.block.Block;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;

import org.lwjgl.opengl.GL11;

import com.marrybye.villagertradesbackport.common.block.modern.BlockModernSign;
import com.marrybye.villagertradesbackport.common.block.modern.TileEntityModernSign;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Draws the board of a sign from its model and the text like 1.7.10. */
@SideOnly(Side.CLIENT)
public class TileEntityModernSignRenderer extends TileEntitySpecialRenderer {

    private static final float BOARD_SCALE = 2.0F / 3.0F;
    private static final float TEXT_SCALE = BOARD_SCALE / 60.0F;

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        TileEntityModernSign sign = (TileEntityModernSign) tile;
        Block block = tile.getWorldObj()
            .getBlock(tile.xCoord, tile.yCoord, tile.zCoord);
        if (!(block instanceof BlockModernSign)) {
            return;
        }
        BlockModernSign signBlock = (BlockModernSign) block;
        int meta = tile.getBlockMetadata();
        this.bindTexture(TextureMap.locationBlocksTexture);
        GL11.glPushMatrix();
        GL11.glTranslated(x, y, z);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        BlockModels.get(signBlock.getModel(meta))
            .render(signBlock.getModelRotation(meta));
        GL11.glPopMatrix();

        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5D, y + 0.5D, z + 0.5D);
        if (signBlock.standing) {
            GL11.glRotatef(-meta * 22.5F, 0.0F, 1.0F, 0.0F);
        } else {
            GL11.glRotatef(-90.0F * signBlock.getModelRotation(meta), 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(0.0F, -0.3125F, -0.4375F);
        }
        GL11.glTranslatef(0.0F, 0.5F * BOARD_SCALE, 0.07F * BOARD_SCALE);
        GL11.glScalef(TEXT_SCALE, -TEXT_SCALE, TEXT_SCALE);
        GL11.glNormal3f(0.0F, 0.0F, -TEXT_SCALE);
        GL11.glDepthMask(false);
        FontRenderer font = this.func_147498_b();
        for (int line = 0; line < sign.signText.length; ++line) {
            String text = line == sign.lineBeingEdited ? "> " + sign.signText[line] + " <" : sign.signText[line];
            font.drawString(text, -font.getStringWidth(text) / 2, line * 10 - sign.signText.length * 5, 0);
        }
        GL11.glDepthMask(true);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPopMatrix();
    }
}
