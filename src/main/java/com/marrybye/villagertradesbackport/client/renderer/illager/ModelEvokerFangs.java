package com.marrybye.villagertradesbackport.client.renderer.illager;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.util.MathHelper;

/** Geometry and animation of 26.4 EvokerFangsModel. */
public class ModelEvokerFangs extends ModelBase {

    private static final float PI = (float) Math.PI;

    private final ModelRenderer base;
    private final ModelRenderer upperJaw;
    private final ModelRenderer lowerJaw;

    public ModelEvokerFangs() {
        this.textureWidth = 64;
        this.textureHeight = 32;
        this.base = new ModelRenderer(this, 0, 0);
        this.base.addBox(0.0F, 0.0F, 0.0F, 10, 12, 10);
        this.upperJaw = new ModelRenderer(this, 40, 0);
        this.upperJaw.addBox(0.0F, 0.0F, 0.0F, 4, 14, 8);
        this.upperJaw.setRotationPoint(6.5F, 0.0F, 1.0F);
        this.base.addChild(this.upperJaw);
        this.lowerJaw = new ModelRenderer(this, 40, 0);
        this.lowerJaw.addBox(0.0F, 0.0F, 0.0F, 4, 14, 8);
        this.lowerJaw.setRotationPoint(3.5F, 0.0F, 9.0F);
        this.lowerJaw.rotateAngleY = PI;
        this.base.addChild(this.lowerJaw);
    }

    /** Vertical offset of the whole model in pixels for the given size. */
    static float getRootY(float size) {
        return 24.0F - 20.0F * size;
    }

    void render(float progress, float scale) {
        float bite = Math.min(progress * 2.0F, 1.0F);
        bite = 1.0F - bite * bite * bite;
        this.upperJaw.rotateAngleZ = PI - bite * 0.35F * PI;
        this.lowerJaw.rotateAngleZ = PI + bite * 0.35F * PI;
        this.base.setRotationPoint(-5.0F, 24.0F - (progress + MathHelper.sin(progress * 2.7F)) * 7.2F, -5.0F);
        this.base.render(scale);
    }
}
