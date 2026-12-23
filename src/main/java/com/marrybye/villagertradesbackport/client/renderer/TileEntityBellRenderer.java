package com.marrybye.villagertradesbackport.client.renderer;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.ForgeDirection;

import org.lwjgl.opengl.GL11;

import com.marrybye.villagertradesbackport.common.block.TileEntityBell;

/** The swinging part of the bell, 26.4 BellModel. */
public class TileEntityBellRenderer extends TileEntitySpecialRenderer {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        "villagertradesbackport",
        "textures/entity/bell/bell_body.png");

    private final ModelRenderer body;

    public TileEntityBellRenderer() {
        ModelBase model = new ModelBase() {};
        model.textureWidth = 32;
        model.textureHeight = 32;
        this.body = new ModelRenderer(model, 0, 0);
        this.body.addBox(-3.0F, -6.0F, -3.0F, 6, 7, 6);
        this.body.setRotationPoint(8.0F, 12.0F, 8.0F);
        ModelRenderer base = new ModelRenderer(model, 0, 13);
        base.addBox(4.0F, 4.0F, 4.0F, 8, 2, 8);
        base.setRotationPoint(-8.0F, -12.0F, -8.0F);
        this.body.addChild(base);
    }

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        TileEntityBell bell = (TileEntityBell) tile;
        this.body.rotateAngleX = 0.0F;
        this.body.rotateAngleZ = 0.0F;
        ForgeDirection swing = bell.getSwing();
        if (swing != null) {
            float ticks = bell.getSwingTicks() + partialTicks;
            float angle = MathHelper.sin(ticks / (float) Math.PI) / (4.0F + ticks / 3.0F);
            this.body.rotateAngleX = angle * swing.offsetZ;
            this.body.rotateAngleZ = -angle * swing.offsetX;
        }
        this.bindTexture(TEXTURE);
        GL11.glPushMatrix();
        GL11.glTranslated(x, y, z);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.body.render(0.0625F);
        GL11.glPopMatrix();
    }
}
