package com.marrybye.villagertradesbackport.client.renderer.illager;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import com.marrybye.villagertradesbackport.common.entity.EntityIllager;
import com.marrybye.villagertradesbackport.common.entity.EntityPillager;
import com.marrybye.villagertradesbackport.common.item.CrossbowShooting;

/** Geometry and poses of 26.4 IllagerModel. */
public class ModelIllager extends ModelBase {

    private static final float PI = (float) Math.PI;

    public final ModelRenderer head;
    public final ModelRenderer rightArm;
    private final ModelRenderer body;
    private final ModelRenderer crossedArms;
    private final ModelRenderer leftArm;
    private final ModelRenderer rightLeg;
    private final ModelRenderer leftLeg;

    public ModelIllager() {
        this.textureWidth = 64;
        this.textureHeight = 64;

        this.head = new ModelRenderer(this, 0, 0);
        this.head.addBox(-4.0F, -10.0F, -4.0F, 8, 10, 8);
        ModelRenderer nose = new ModelRenderer(this, 24, 0);
        nose.addBox(-1.0F, -1.0F, -6.0F, 2, 4, 2);
        nose.setRotationPoint(0.0F, -2.0F, 0.0F);
        this.head.addChild(nose);
        // Turbans, hoods and scarves; empty in the 26.4 textures.
        this.head.setTextureOffset(32, 0)
            .addBox(-4.0F, -10.0F, -4.0F, 8, 10, 8, 0.51F);
        this.head.setTextureOffset(0, 0);

        this.body = new ModelRenderer(this, 16, 20);
        this.body.addBox(-4.0F, 0.0F, -3.0F, 8, 12, 6);
        this.body.setTextureOffset(0, 38)
            .addBox(-4.0F, 0.0F, -3.0F, 8, 20, 6, 0.5F);

        this.crossedArms = new ModelRenderer(this, 44, 22);
        this.crossedArms.addBox(-8.0F, -2.0F, -2.0F, 4, 8, 4);
        this.crossedArms.setTextureOffset(40, 38)
            .addBox(-4.0F, 2.0F, -2.0F, 8, 4, 4);
        ModelRenderer leftShoulder = new ModelRenderer(this, 44, 22);
        leftShoulder.mirror = true;
        leftShoulder.addBox(4.0F, -2.0F, -2.0F, 4, 8, 4);
        this.crossedArms.addChild(leftShoulder);
        this.crossedArms.setRotationPoint(0.0F, 3.0F, -1.0F);
        this.crossedArms.rotateAngleX = -0.75F;

        this.rightLeg = new ModelRenderer(this, 0, 22);
        this.rightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4);
        this.rightLeg.setRotationPoint(-2.0F, 12.0F, 0.0F);
        this.leftLeg = new ModelRenderer(this, 0, 22);
        this.leftLeg.mirror = true;
        this.leftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4);
        this.leftLeg.setRotationPoint(2.0F, 12.0F, 0.0F);

        this.rightArm = new ModelRenderer(this, 40, 46);
        this.rightArm.addBox(-3.0F, -2.0F, -2.0F, 4, 12, 4);
        this.rightArm.setRotationPoint(-5.0F, 2.0F, 0.0F);
        this.leftArm = new ModelRenderer(this, 40, 46);
        this.leftArm.mirror = true;
        this.leftArm.addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4);
        this.leftArm.setRotationPoint(5.0F, 2.0F, 0.0F);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch,
        float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, age, headYaw, headPitch, scale, entity);
        this.head.render(scale);
        this.body.render(scale);
        this.rightLeg.render(scale);
        this.leftLeg.render(scale);
        this.crossedArms.render(scale);
        this.rightArm.render(scale);
        this.leftArm.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch,
        float scale, Entity entity) {
        this.head.rotateAngleY = headYaw / (180.0F / PI);
        this.head.rotateAngleX = headPitch / (180.0F / PI);
        if (this.isRiding) {
            setAngles(this.rightArm, -PI / 5.0F, 0.0F, 0.0F);
            setAngles(this.leftArm, -PI / 5.0F, 0.0F, 0.0F);
            setAngles(this.rightLeg, -1.4137167F, PI / 10.0F, 0.07853982F);
            setAngles(this.leftLeg, -1.4137167F, -PI / 10.0F, -0.07853982F);
        } else {
            float swing = MathHelper.cos(limbSwing * 0.6662F);
            float opposite = MathHelper.cos(limbSwing * 0.6662F + PI);
            setAngles(this.rightArm, opposite * limbSwingAmount, 0.0F, 0.0F);
            setAngles(this.leftArm, swing * limbSwingAmount, 0.0F, 0.0F);
            setAngles(this.rightLeg, swing * 1.4F * limbSwingAmount * 0.5F, 0.0F, 0.0F);
            setAngles(this.leftLeg, opposite * 1.4F * limbSwingAmount * 0.5F, 0.0F, 0.0F);
        }

        EntityIllager.ArmPose pose = entity instanceof EntityIllager ? ((EntityIllager) entity).getArmPose()
            : EntityIllager.ArmPose.CROSSED;
        switch (pose) {
            case ATTACKING:
                if (((EntityIllager) entity).getHeldItem() == null) {
                    this.poseBareHands(age);
                } else {
                    this.poseWeapon(age);
                }
                break;
            case SPELLCASTING: {
                float wave = MathHelper.cos(age * 0.6662F) * 0.25F;
                setAngles(this.rightArm, wave, 0.0F, PI * 0.75F);
                setAngles(this.leftArm, wave, 0.0F, -PI * 0.75F);
                break;
            }
            case CELEBRATING: {
                float wave = MathHelper.cos(age * 0.6662F) * 0.05F;
                setAngles(this.rightArm, wave, 0.0F, 2.670354F);
                setAngles(this.leftArm, wave, 0.0F, -PI * 0.75F);
                break;
            }
            case CROSSBOW_HOLD:
                poseCrossbowHold(this.rightArm, this.leftArm, this.head);
                break;
            case CROSSBOW_CHARGE: {
                EntityPillager pillager = (EntityPillager) entity;
                float partial = age - entity.ticksExisted;
                float duration = CrossbowShooting.getChargeDuration(pillager.getHeldItem());
                poseCrossbowCharge(this.rightArm, this.leftArm, (pillager.getChargeTicks() + partial) / duration);
                break;
            }
            default:
                break;
        }

        boolean crossed = pose == EntityIllager.ArmPose.CROSSED;
        this.crossedArms.showModel = crossed;
        this.rightArm.showModel = !crossed;
        this.leftArm.showModel = !crossed;
    }

    private static void setAngles(ModelRenderer part, float x, float y, float z) {
        part.rotateAngleX = x;
        part.rotateAngleY = y;
        part.rotateAngleZ = z;
    }

    /** AnimationUtils.animateZombieArms for an aggressive mob. */
    private void poseBareHands(float age) {
        float swing = MathHelper.sin(this.onGround * PI);
        float ease = MathHelper.sin((1.0F - (1.0F - this.onGround) * (1.0F - this.onGround)) * PI);
        float x = -PI / 1.5F + swing * 1.2F - ease * 0.4F;
        float y = 0.1F - swing * 0.6F;
        setAngles(this.rightArm, x, -y, 0.0F);
        setAngles(this.leftArm, x, y, 0.0F);
        this.bobArms(age);
    }

    /** AnimationUtils.swingWeaponDown. */
    private void poseWeapon(float age) {
        float swing = MathHelper.sin(this.onGround * PI);
        float ease = MathHelper.sin((1.0F - (1.0F - this.onGround) * (1.0F - this.onGround)) * PI);
        setAngles(
            this.rightArm,
            -1.8849558F + MathHelper.cos(age * 0.09F) * 0.15F + swing * 2.2F - ease * 0.4F,
            PI / 20.0F,
            0.0F);
        setAngles(this.leftArm, MathHelper.cos(age * 0.19F) * 0.5F + swing * 1.2F - ease * 0.4F, -PI / 20.0F, 0.0F);
        this.bobArms(age);
    }

    private void bobArms(float age) {
        float z = MathHelper.cos(age * 0.09F) * 0.05F + 0.05F;
        float x = MathHelper.sin(age * 0.067F) * 0.05F;
        this.rightArm.rotateAngleZ += z;
        this.rightArm.rotateAngleX += x;
        this.leftArm.rotateAngleZ -= z;
        this.leftArm.rotateAngleX -= x;
    }

    /** AnimationUtils.animateCrossbowHold, also used for players. */
    public static void poseCrossbowHold(ModelRenderer rightArm, ModelRenderer leftArm, ModelRenderer head) {
        rightArm.rotateAngleY = -0.3F + head.rotateAngleY;
        leftArm.rotateAngleY = 0.6F + head.rotateAngleY;
        rightArm.rotateAngleX = -PI / 2.0F + head.rotateAngleX + 0.1F;
        leftArm.rotateAngleX = -1.5F + head.rotateAngleX;
    }

    /**
     * AnimationUtils.animateCrossbowCharge, also used for players.
     *
     * @param progress share of the charge time that has passed
     */
    public static void poseCrossbowCharge(ModelRenderer rightArm, ModelRenderer leftArm, float progress) {
        float pull = MathHelper.clamp_float(progress, 0.0F, 1.0F);
        rightArm.rotateAngleY = -0.8F;
        rightArm.rotateAngleX = -0.97079635F;
        leftArm.rotateAngleY = 0.4F + pull * 0.45F;
        leftArm.rotateAngleX = rightArm.rotateAngleX + pull * (-PI / 2.0F - rightArm.rotateAngleX);
    }
}
