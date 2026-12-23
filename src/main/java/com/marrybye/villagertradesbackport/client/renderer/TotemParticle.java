package com.marrybye.villagertradesbackport.client.renderer;

import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.World;

/** 26.4 TotemParticle on the firework spark sprites of 1.7.10. */
class TotemParticle extends EntityFX {

    private static final int FIRST_SPRITE = 160;
    private static final int SPRITES = 8;
    private static final float FRICTION = 0.6F;

    TotemParticle(World world, double x, double y, double z, double motionX, double motionY, double motionZ) {
        super(world, x, y, z);
        this.motionX = motionX;
        this.motionY = motionY;
        this.motionZ = motionZ;
        this.particleGravity = 1.25F;
        this.particleScale *= 0.75F;
        this.particleMaxAge = 60 + this.rand.nextInt(12);
        if (this.rand.nextInt(4) == 0) {
            this.setRBGColorF(
                0.6F + this.rand.nextFloat() * 0.2F,
                0.6F + this.rand.nextFloat() * 0.3F,
                this.rand.nextFloat() * 0.2F);
        } else {
            this.setRBGColorF(
                0.1F + this.rand.nextFloat() * 0.2F,
                0.4F + this.rand.nextFloat() * 0.3F,
                this.rand.nextFloat() * 0.2F);
        }
        this.updateSprite();
    }

    private void updateSprite() {
        this.setParticleTextureIndex(
            FIRST_SPRITE + SPRITES - 1 - Math.min(SPRITES - 1, this.particleAge * SPRITES / this.particleMaxAge));
    }

    @Override
    public void onUpdate() {
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        if (this.particleAge++ >= this.particleMaxAge) {
            this.setDead();
            return;
        }
        int half = this.particleMaxAge / 2;
        if (this.particleAge > half) {
            this.setAlphaF(1.0F - (float) (this.particleAge - half) / this.particleMaxAge);
        }
        this.updateSprite();
        this.motionY -= 0.04D * this.particleGravity;
        this.moveEntity(this.motionX, this.motionY, this.motionZ);
        this.motionX *= FRICTION;
        this.motionY *= FRICTION;
        this.motionZ *= FRICTION;
        if (this.onGround) {
            this.motionX *= 0.7D;
            this.motionZ *= 0.7D;
        }
    }

    @Override
    public int getBrightnessForRender(float partialTicks) {
        return 15728880;
    }

    @Override
    public float getBrightness(float partialTicks) {
        return 1.0F;
    }
}
