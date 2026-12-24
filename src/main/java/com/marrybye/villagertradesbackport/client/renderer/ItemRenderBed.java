package com.marrybye.villagertradesbackport.client.renderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;

import org.lwjgl.opengl.GL11;

import com.marrybye.villagertradesbackport.common.block.modern.BlockModernBed;
import com.marrybye.villagertradesbackport.common.block.modern.ItemModernBed;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Beds of 26.4 have no picture, their items show the block. */
@SideOnly(Side.CLIENT)
public class ItemRenderBed implements IItemRenderer {

    private static final int HEAD = 8;

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return type != ItemRenderType.FIRST_PERSON_MAP;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return true;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        BlockModernBed bed = ((ItemModernBed) item.getItem()).getBed();
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(TextureMap.locationBlocksTexture);
        GL11.glPushMatrix();
        if (type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
            GL11.glTranslatef(0.5F, 0.5F, 0.5F);
        } else {
            GL11.glTranslatef(0.0F, 0.1F, 0.0F);
        }
        GL11.glScalef(0.6F, 0.6F, 0.6F);
        // The bed lies along the z axis, with the foot at the front.
        GL11.glTranslatef(-0.5F, -0.3F, 0.0F);
        BlockModels.get(bed.getModel(0))
            .render(0);
        GL11.glTranslatef(0.0F, 0.0F, -1.0F);
        BlockModels.get(bed.getModel(HEAD))
            .render(0);
        GL11.glPopMatrix();
    }
}
