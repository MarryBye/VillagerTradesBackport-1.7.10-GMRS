package com.marrybye.villagertradesbackport.client.renderer.illager;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

import com.marrybye.villagertradesbackport.common.entity.EntityRavager;

/** Geometry and animation of 26.4 RavagerModel. */
public class ModelRavager extends ModelBase {

    private static final float PI = (float) Math.PI;

    private final ModelRenderer neck;
    private final ModelRenderer head;
    private final ModelRenderer mouth;
    private final ModelRenderer body;
    private final ModelRenderer rightHindLeg;
    private final ModelRenderer leftHindLeg;
    private final ModelRenderer rightFrontLeg;
    private final ModelRenderer leftFrontLeg;

    public ModelRavager() {
        this.textureWidth = 128;
        this.textureHeight = 128;

        this.neck = new ModelRenderer(this, 68, 73);
        this.neck.addBox(-5.0F, -1.0F, -18.0F, 10, 10, 18);
        this.neck.setRotationPoint(0.0F, -7.0F, 5.5F);
        this.head = new ModelRenderer(this, 0, 0);
        this.head.addBox(-8.0F, -20.0F, -14.0F, 16, 20, 16);
        this.head.addBox(-2.0F, -6.0F, -18.0F, 4, 8, 4);
        this.head.setRotationPoint(0.0F, 16.0F, -17.0F);
        this.neck.addChild(this.head);
        this.head.addChild(this.createHorn(-10.0F, false));
        this.head.addChild(this.createHorn(8.0F, true));
        this.mouth = new ModelRenderer(this, 0, 36);
        this.mouth.addBox(-8.0F, 0.0F, -16.0F, 16, 3, 16);
        this.mouth.setRotationPoint(0.0F, -2.0F, 2.0F);
        this.head.addChild(this.mouth);

        this.body = new ModelRenderer(this, 0, 55);
        this.body.addBox(-7.0F, -10.0F, -7.0F, 14, 16, 20);
        this.body.setTextureOffset(0, 91)
            .addBox(-6.0F, 6.0F, -7.0F, 12, 13, 18);
        this.body.setRotationPoint(0.0F, 1.0F, 2.0F);
        this.body.rotateAngleX = PI / 2.0F;

        this.rightHindLeg = this.createLeg(96, -8.0F, 18.0F, false);
        this.leftHindLeg = this.createLeg(96, 8.0F, 18.0F, true);
        this.rightFrontLeg = this.createLeg(64, -8.0F, -5.0F, false);
        this.leftFrontLeg = this.createLeg(64, 8.0F, -5.0F, true);
    }

    private ModelRenderer createHorn(float x, boolean mirror) {
        ModelRenderer horn = new ModelRenderer(this, 74, 55);
        horn.mirror = mirror;
        horn.addBox(0.0F, -14.0F, -2.0F, 2, 14, 4);
        horn.setRotationPoint(x, -14.0F, -8.0F);
        horn.rotateAngleX = 1.0995574F;
        return horn;
    }

    private ModelRenderer createLeg(int u, float x, float z, boolean mirror) {
        ModelRenderer leg = new ModelRenderer(this, u, 0);
        leg.mirror = mirror;
        leg.addBox(-4.0F, 0.0F, -4.0F, 8, 37, 8);
        leg.setRotationPoint(x, -13.0F, z);
        return leg;
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch,
        float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, age, headYaw, headPitch, scale, entity);
        this.neck.render(scale);
        this.body.render(scale);
        this.rightHindLeg.render(scale);
        this.leftHindLeg.render(scale);
        this.rightFrontLeg.render(scale);
        this.leftFrontLeg.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch,
        float scale, Entity entity) {
        this.head.rotateAngleX = headPitch / (180.0F / PI);
        this.head.rotateAngleY = headYaw / (180.0F / PI);
        float legSwing = 0.4F * limbSwingAmount;
        this.rightHindLeg.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F) * legSwing;
        this.leftHindLeg.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F + PI) * legSwing;
        this.rightFrontLeg.rotateAngleX = this.leftHindLeg.rotateAngleX;
        this.leftFrontLeg.rotateAngleX = this.rightHindLeg.rotateAngleX;
    }

    @Override
    public void setLivingAnimations(EntityLivingBase entity, float limbSwing, float limbSwingAmount,
        float partialTicks) {
        EntityRavager ravager = (EntityRavager) entity;
        float attack = ravager.getAttackTick() > 0 ? ravager.getAttackTick() - partialTicks : 0.0F;
        float stunned = ravager.getStunnedTick() > 0 ? ravager.getStunnedTick() - partialTicks : 0.0F;
        float roar = ravager.getRoarTick() > 0 ? (20.0F - ravager.getRoarTick() + partialTicks) / 20.0F : 0.0F;
        this.neck.rotationPointX = 0.0F;
        this.neck.rotateAngleX = stunned > 0.0F ? 0.21991149F : 0.0F;
        if (attack > 0.0F) {
            float bend = (1.0F + triangleWave(attack, 10.0F)) * 0.5F;
            float reach = bend * bend * bend * 12.0F;
            this.neck.rotationPointZ = -6.5F + reach;
            this.neck.rotationPointY = -7.0F - reach * MathHelper.sin(this.neck.rotateAngleX);
            this.mouth.rotateAngleX = attack > 5.0F ? MathHelper.sin((-4.0F + attack) / 4.0F) * PI * 0.4F
                : PI / 20.0F * MathHelper.sin(PI * attack / 10.0F);
            return;
        }
        this.neck.rotationPointY = -7.0F + MathHelper.sin(this.neck.rotateAngleX);
        this.neck.rotationPointZ = 5.5F;
        this.mouth.rotateAngleX = PI * (stunned > 0.0F ? 0.05F : 0.01F);
        if (stunned > 0.0F) {
            this.neck.rotationPointX = MathHelper.sin(stunned / 4.0F) * 3.0F;
        } else if (roar > 0.0F) {
            this.mouth.rotateAngleX = PI / 2.0F * MathHelper.sin(roar * PI * 0.25F);
        }
    }

    private static float triangleWave(float value, float period) {
        return (Math.abs(value % period - period * 0.5F) - period * 0.25F) / (period * 0.25F);
    }
}
