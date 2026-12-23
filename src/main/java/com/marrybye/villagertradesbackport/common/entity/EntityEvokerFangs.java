package com.marrybye.villagertradesbackport.common.entity;

import java.util.List;
import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Jaws summoned by evokers, port of 26.4 EvokerFangs. */
public class EntityEvokerFangs extends Entity {

    private static final float DAMAGE = 6.0F;

    private int warmup;
    private int life = 22;
    private boolean sentAttack;
    private boolean attackStarted;
    private UUID ownerId;
    private EntityLivingBase owner;

    public EntityEvokerFangs(World world) {
        super(world);
        this.setSize(0.5F, 0.8F);
    }

    public EntityEvokerFangs(World world, double x, double y, double z, float angle, int warmup,
        EntityLivingBase owner) {
        this(world);
        this.warmup = warmup;
        this.owner = owner;
        this.ownerId = owner.getUniqueID();
        this.setLocationAndAngles(x, y, z, angle * (float) (180.0D / Math.PI), 0.0F);
    }

    @Override
    protected void entityInit() {}

    private EntityLivingBase getOwner() {
        if (this.owner == null && this.ownerId != null) {
            for (Object loaded : this.worldObj.loadedEntityList) {
                if (loaded instanceof EntityLivingBase && this.ownerId.equals(((Entity) loaded).getUniqueID())) {
                    this.owner = (EntityLivingBase) loaded;
                    break;
                }
            }
        }
        return this.owner;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.worldObj.isRemote) {
            if (this.attackStarted && --this.life == 14) {
                this.spawnBiteParticles();
            }
            return;
        }
        if (--this.warmup >= 0) {
            return;
        }
        if (this.warmup == -8) {
            @SuppressWarnings("unchecked")
            List<EntityLivingBase> targets = this.worldObj
                .getEntitiesWithinAABB(EntityLivingBase.class, this.boundingBox.expand(0.2D, 0.0D, 0.2D));
            for (EntityLivingBase target : targets) {
                this.bite(target);
            }
        }
        if (!this.sentAttack) {
            this.worldObj.setEntityState(this, (byte) 4);
            this.sentAttack = true;
        }
        if (--this.life < 0) {
            this.setDead();
        }
    }

    private void bite(EntityLivingBase target) {
        EntityLivingBase caster = this.getOwner();
        if (!target.isEntityAlive() || target == caster) {
            return;
        }
        if (caster == null) {
            target.attackEntityFrom(DamageSource.magic, DAMAGE);
        } else if (!caster.isOnSameTeam(target)) {
            target.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, caster), DAMAGE);
        }
    }

    private void spawnBiteParticles() {
        for (int i = 0; i < 12; ++i) {
            this.worldObj.spawnParticle(
                "crit",
                this.posX + (this.rand.nextDouble() * 2.0D - 1.0D) * this.width * 0.5D,
                this.posY + 1.05D + this.rand.nextDouble(),
                this.posZ + (this.rand.nextDouble() * 2.0D - 1.0D) * this.width * 0.5D,
                (this.rand.nextDouble() * 2.0D - 1.0D) * 0.3D,
                0.3D + this.rand.nextDouble() * 0.3D,
                (this.rand.nextDouble() * 2.0D - 1.0D) * 0.3D);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleHealthUpdate(byte id) {
        super.handleHealthUpdate(id);
        if (id == 4) {
            this.attackStarted = true;
            this.worldObj.playSound(
                this.posX,
                this.posY,
                this.posZ,
                EntityRaider.SOUND_PREFIX + "evoker_fangs.attack",
                1.0F,
                this.rand.nextFloat() * 0.2F + 0.85F,
                false);
        }
    }

    /** Bite animation from 0 (hidden) to 1 (gone). */
    public float getAnimationProgress(float partialTicks) {
        if (!this.attackStarted) {
            return 0.0F;
        }
        int remaining = this.life - 2;
        return remaining <= 0 ? 1.0F : 1.0F - (remaining - partialTicks) / 20.0F;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        this.warmup = tag.getInteger("Warmup");
        if (tag.hasKey("OwnerMost")) {
            this.ownerId = new UUID(tag.getLong("OwnerMost"), tag.getLong("OwnerLeast"));
        }
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        tag.setInteger("Warmup", this.warmup);
        if (this.ownerId != null) {
            tag.setLong("OwnerMost", this.ownerId.getMostSignificantBits());
            tag.setLong("OwnerLeast", this.ownerId.getLeastSignificantBits());
        }
    }
}
