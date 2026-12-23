package com.marrybye.villagertradesbackport.client.renderer.illager;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import com.marrybye.villagertradesbackport.common.entity.EntityVex;

/** Geometry and animation of 26.4 VexModel. */
public class ModelVex extends ModelBase {

    private static final float PI = (float) Math.PI;
    private static final float RADIANS = PI / 180.0F;

    public final ModelRenderer root;
    public final ModelRenderer body;
    public final ModelRenderer rightArm;
    private final ModelRenderer head;
    private final ModelRenderer leftArm;
    private final ModelRenderer rightWing;
    private final ModelRenderer leftWing;

    public ModelVex() {
        this.textureWidth = 32;
        this.textureHeight = 32;
        this.root = new ModelRenderer(this);
        this.root.setRotationPoint(0.0F, -2.5F, 0.0F);

        this.head = new ModelRenderer(this, 0, 0);
        this.head.addBox(-2.5F, -5.0F, -2.5F, 5, 5, 5);
        this.head.setRotationPoint(0.0F, 20.0F, 0.0F);
        this.root.addChild(this.head);

        this.body = new ModelRenderer(this, 0, 10);
        this.body.addBox(-1.5F, 0.0F, -1.0F, 3, 4, 2);
        this.body.setTextureOffset(0, 16)
            .addBox(-1.5F, 1.0F, -1.0F, 3, 5, 2, -0.2F);
        this.body.setRotationPoint(0.0F, 20.0F, 0.0F);
        this.root.addChild(this.body);

        this.rightArm = new ModelRenderer(this, 23, 0);
        this.rightArm.addBox(-1.25F, -0.5F, -1.0F, 2, 4, 2, -0.1F);
        this.rightArm.setRotationPoint(-1.75F, 0.25F, 0.0F);
        this.body.addChild(this.rightArm);
        this.leftArm = new ModelRenderer(this, 23, 6);
        this.leftArm.addBox(-0.75F, -0.5F, -1.0F, 2, 4, 2, -0.1F);
        this.leftArm.setRotationPoint(1.75F, 0.25F, 0.0F);
        this.body.addChild(this.leftArm);

        this.leftWing = new ModelRenderer(this, 16, 14);
        this.leftWing.mirror = true;
        this.leftWing.addBox(0.0F, 0.0F, 0.0F, 0, 5, 8);
        this.leftWing.setRotationPoint(0.5F, 1.0F, 1.0F);
        this.body.addChild(this.leftWing);
        this.rightWing = new ModelRenderer(this, 16, 14);
        this.rightWing.addBox(0.0F, 0.0F, 0.0F, 0, 5, 8);
        this.rightWing.setRotationPoint(-0.5F, 1.0F, 1.0F);
        this.body.addChild(this.rightWing);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch,
        float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, age, headYaw, headPitch, scale, entity);
        this.root.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch,
        float scale, Entity entity) {
        this.head.rotateAngleY = headYaw * RADIANS;
        this.head.rotateAngleX = headPitch * RADIANS;
        float bob = MathHelper.cos(age * 5.5F * RADIANS) * 0.1F;
        this.setAngles(this.rightArm, 0.0F, 0.0F, PI / 5.0F + bob);
        this.setAngles(this.leftArm, 0.0F, 0.0F, -(PI / 5.0F + bob));
        EntityVex vex = (EntityVex) entity;
        if (!vex.isCharging()) {
            this.body.rotateAngleX = PI / 20.0F;
        } else {
            this.body.rotateAngleX = 0.0F;
            if (vex.getHeldItem() != null) {
                this.setAngles(this.rightArm, PI * 7.0F / 6.0F, PI / 12.0F, -0.47123888F - bob);
            } else {
                this.setAngles(this.rightArm, -1.2217305F, PI / 12.0F, -0.47123888F - bob);
                this.setAngles(this.leftArm, -1.2217305F, -PI / 12.0F, 0.47123888F + bob);
            }
        }
        float flap = 1.0995574F + MathHelper.cos(age * 45.836624F * RADIANS) * RADIANS * 16.2F;
        this.setAngles(this.leftWing, 0.47123888F, flap, -0.47123888F);
        this.setAngles(this.rightWing, 0.47123888F, -flap, 0.47123888F);
    }

    private void setAngles(ModelRenderer part, float x, float y, float z) {
        part.rotateAngleX = x;
        part.rotateAngleY = y;
        part.rotateAngleZ = z;
    }
}
