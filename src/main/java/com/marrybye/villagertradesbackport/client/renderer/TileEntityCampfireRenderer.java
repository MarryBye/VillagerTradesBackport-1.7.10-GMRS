package com.marrybye.villagertradesbackport.client.renderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.villagertradesbackport.common.block.modern.TileEntityCampfire;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Draws the food on campfires. */
@SideOnly(Side.CLIENT)
public class TileEntityCampfireRenderer extends TileEntitySpecialRenderer {

    private static final float SIZE = 0.375F;
    private static final float HEIGHT = 0.44921875F;

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        TileEntityCampfire campfire = (TileEntityCampfire) tile;
        int facing = campfire.getBlockMetadata() & 3;
        for (int slot = 0; slot < TileEntityCampfire.SLOTS; ++slot) {
            ItemStack stack = campfire.getItem(slot);
            IIcon icon = stack != null ? stack.getIconIndex() : null;
            if (icon != null) {
                GL11.glPushMatrix();
                GL11.glTranslated(x + 0.5D, y + HEIGHT, z + 0.5D);
                GL11.glRotatef(-90.0F * (slot + facing & 3), 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
                GL11.glTranslatef(-TileEntityCampfire.DISTANCE, -TileEntityCampfire.DISTANCE, 0.0F);
                GL11.glScalef(SIZE, SIZE, SIZE);
                this.renderFlat(stack, icon);
                GL11.glPopMatrix();
            }
        }
    }

    private void renderFlat(ItemStack stack, IIcon icon) {
        TextureManager textures = Minecraft.getMinecraft()
            .getTextureManager();
        textures.bindTexture(textures.getResourceLocation(stack.getItemSpriteNumber()));
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glTranslatef(-0.5F, -0.5F, 0.03125F);
        ItemRenderer.renderItemIn2D(
            Tessellator.instance,
            icon.getMaxU(),
            icon.getMinV(),
            icon.getMinU(),
            icon.getMaxV(),
            icon.getIconWidth(),
            icon.getIconHeight(),
            0.0625F);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
    }
}
