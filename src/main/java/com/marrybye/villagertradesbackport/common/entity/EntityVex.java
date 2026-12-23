package com.marrybye.villagertradesbackport.common.entity;

import java.util.UUID;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.common.ai.EntityAIRaiderHurtByTarget;

/** Flying helper of evokers, port of 26.4 Vex: moves through blocks and starves when its time runs out. */
public class EntityVex extends EntityMob {

    private static final int WATCHER_CHARGING = 16;

    private EntityLivingBase evoker;
    private UUID evokerId;
    private int[] boundOrigin;
    private boolean limitedLife;
    private int lifeTicks;

    private boolean hasDestination;
    private double destinationX;
    private double destinationY;
    private double destinationZ;
    private double destinationSpeed;

    public EntityVex(World world) {
        super(world);
        this.setSize(0.4F, 0.8F);
        this.experienceValue = 3;
        this.noClip = true;
        this.tasks.addTask(4, new ChargeGoal());
        this.tasks.addTask(8, new RandomMoveGoal());
        this.tasks.addTask(9, new EntityAIWatchClosest(this, EntityPlayer.class, 3.0F, 1.0F));
        this.tasks.addTask(10, new EntityAIWatchClosest(this, EntityLiving.class, 8.0F));
        this.targetTasks.addTask(1, new EntityAIRaiderHurtByTarget(this));
        this.targetTasks.addTask(2, new CopyEvokerTargetGoal());
        this.targetTasks.addTask(3, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth)
            .setBaseValue(14.0D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage)
            .setBaseValue(4.0D);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(WATCHER_CHARGING, Byte.valueOf((byte) 0));
    }

    public boolean isCharging() {
        return this.dataWatcher.getWatchableObjectByte(WATCHER_CHARGING) != 0;
    }

    private void setCharging(boolean charging) {
        this.dataWatcher.updateObject(WATCHER_CHARGING, Byte.valueOf((byte) (charging ? 1 : 0)));
    }

    public void setEvoker(EntityLivingBase evoker) {
        this.evoker = evoker;
        this.evokerId = evoker.getUniqueID();
    }

    private EntityLivingBase getEvoker() {
        if (this.evoker == null && this.evokerId != null && this.ticksExisted % 20 == 1) {
            for (Object loaded : this.worldObj.loadedEntityList) {
                if (loaded instanceof EntityLivingBase && this.evokerId.equals(((Entity) loaded).getUniqueID())) {
                    this.evoker = (EntityLivingBase) loaded;
                    break;
                }
            }
        }
        return this.evoker != null && this.evoker.isEntityAlive() ? this.evoker : null;
    }

    public void setBoundOrigin(int x, int y, int z) {
        this.boundOrigin = new int[] { x, y, z };
    }

    public void setLimitedLife(int ticks) {
        this.limitedLife = true;
        this.lifeTicks = ticks;
    }

    private void flyTo(double x, double y, double z, double speed) {
        this.hasDestination = true;
        this.destinationX = x;
        this.destinationY = y;
        this.destinationZ = z;
        this.destinationSpeed = speed;
    }

    @Override
    protected boolean isAIEnabled() {
        return true;
    }

    @Override
    public void onUpdate() {
        this.noClip = true;
        super.onUpdate();
        if (!this.worldObj.isRemote && this.limitedLife && --this.lifeTicks <= 0) {
            this.lifeTicks = 20;
            this.attackEntityFrom(DamageSource.starve, 1.0F);
        }
    }

    @Override
    protected void updateAITasks() {
        super.updateAITasks();
        if (!this.hasDestination) {
            return;
        }
        double dx = this.destinationX - this.posX;
        double dy = this.destinationY - this.boundingBox.minY;
        double dz = this.destinationZ - this.posZ;
        double distance = MathHelper.sqrt_double(dx * dx + dy * dy + dz * dz);
        if (distance < this.boundingBox.getAverageEdgeLength()) {
            this.hasDestination = false;
            this.motionX *= 0.5D;
            this.motionY *= 0.5D;
            this.motionZ *= 0.5D;
            return;
        }
        double push = this.destinationSpeed * 0.05D / distance;
        this.motionX += dx * push;
        this.motionY += dy * push;
        this.motionZ += dz * push;
        EntityLivingBase target = this.getAttackTarget();
        double lookX = target != null ? target.posX - this.posX : this.motionX;
        double lookZ = target != null ? target.posZ - this.posZ : this.motionZ;
        this.rotationYaw = -((float) Math.atan2(lookX, lookZ)) * (float) (180.0D / Math.PI);
        this.renderYawOffset = this.rotationYaw;
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        this.moveEntity(this.motionX, this.motionY, this.motionZ);
        this.motionX *= 0.91D;
        this.motionY *= 0.98D;
        this.motionZ *= 0.91D;
    }

    @Override
    protected void fall(float distance) {}

    @Override
    protected void updateFallState(double distance, boolean onGround) {}

    @Override
    protected void func_145780_a(int x, int y, int z, Block block) {}

    @Override
    public boolean isOnLadder() {
        return false;
    }

    @Override
    public boolean isEntityInsideOpaqueBlock() {
        return false;
    }

    @Override
    public float getBrightness(float partialTicks) {
        return 1.0F;
    }

    @Override
    public int getBrightnessForRender(float partialTicks) {
        return 15728880;
    }

    @Override
    public boolean isOnSameTeam(EntityLivingBase other) {
        return super.isOnSameTeam(other)
            || this.getTeam() == null && other.getTeam() == null && RaiderData.isIllagerFriend(other);
    }

    @Override
    public void setAttackTarget(EntityLivingBase target) {
        super.setAttackTarget(target != null && RaiderData.isIllagerFriend(target) ? null : target);
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        IEntityLivingData result = super.onSpawnWithEgg(data);
        this.setCurrentItemOrArmor(0, new ItemStack(Items.iron_sword));
        this.setEquipmentDropChance(0, 0.0F);
        return result;
    }

    @Override
    protected void dropFewItems(boolean killedByPlayer, int looting) {}

    @Override
    protected String getLivingSound() {
        return EntityRaider.SOUND_PREFIX + "vex.ambient";
    }

    @Override
    protected String getHurtSound() {
        return EntityRaider.SOUND_PREFIX + "vex.hurt";
    }

    @Override
    protected String getDeathSound() {
        return EntityRaider.SOUND_PREFIX + "vex.death";
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        if (this.boundOrigin != null) {
            tag.setIntArray("BoundPos", this.boundOrigin);
        }
        if (this.limitedLife) {
            tag.setInteger("LifeTicks", this.lifeTicks);
        }
        if (this.evokerId != null) {
            tag.setLong("OwnerMost", this.evokerId.getMostSignificantBits());
            tag.setLong("OwnerLeast", this.evokerId.getLeastSignificantBits());
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        int[] origin = tag.getIntArray("BoundPos");
        this.boundOrigin = origin.length == 3 ? origin : null;
        if (tag.hasKey("LifeTicks")) {
            this.setLimitedLife(tag.getInteger("LifeTicks"));
        }
        if (tag.hasKey("OwnerMost")) {
            this.evokerId = new UUID(tag.getLong("OwnerMost"), tag.getLong("OwnerLeast"));
        }
    }

    private class ChargeGoal extends EntityAIBase {

        ChargeGoal() {
            this.setMutexBits(1);
        }

        @Override
        public boolean shouldExecute() {
            EntityLivingBase target = EntityVex.this.getAttackTarget();
            return target != null && target.isEntityAlive()
                && !EntityVex.this.hasDestination
                && EntityVex.this.rand.nextInt(7) == 0
                && EntityVex.this.getDistanceSqToEntity(target) > 4.0D;
        }

        @Override
        public boolean continueExecuting() {
            EntityLivingBase target = EntityVex.this.getAttackTarget();
            return EntityVex.this.hasDestination && EntityVex.this.isCharging()
                && target != null
                && target.isEntityAlive();
        }

        @Override
        public void startExecuting() {
            this.chase(EntityVex.this.getAttackTarget());
            EntityVex.this.setCharging(true);
            EntityVex.this.playSound(EntityRaider.SOUND_PREFIX + "vex.charge", 1.0F, 1.0F);
        }

        @Override
        public void resetTask() {
            EntityVex.this.setCharging(false);
        }

        @Override
        public void updateTask() {
            EntityLivingBase target = EntityVex.this.getAttackTarget();
            if (EntityVex.this.boundingBox.intersectsWith(target.boundingBox)) {
                EntityVex.this.attackEntityAsMob(target);
                EntityVex.this.setCharging(false);
            } else if (EntityVex.this.getDistanceSqToEntity(target) < 9.0D) {
                this.chase(target);
            }
        }

        private void chase(EntityLivingBase target) {
            EntityVex.this.flyTo(target.posX, target.boundingBox.minY + target.height * 0.85D, target.posZ, 1.0D);
        }
    }

    private class RandomMoveGoal extends EntityAIBase {

        RandomMoveGoal() {
            this.setMutexBits(1);
        }

        @Override
        public boolean shouldExecute() {
            return !EntityVex.this.hasDestination && EntityVex.this.rand.nextInt(7) == 0;
        }

        @Override
        public boolean continueExecuting() {
            return false;
        }

        @Override
        public void startExecuting() {
            int[] origin = EntityVex.this.boundOrigin != null ? EntityVex.this.boundOrigin
                : new int[] { MathHelper.floor_double(EntityVex.this.posX),
                    MathHelper.floor_double(EntityVex.this.posY), MathHelper.floor_double(EntityVex.this.posZ) };
            for (int i = 0; i < 3; ++i) {
                int x = origin[0] + EntityVex.this.rand.nextInt(15) - 7;
                int y = origin[1] + EntityVex.this.rand.nextInt(11) - 5;
                int z = origin[2] + EntityVex.this.rand.nextInt(15) - 7;
                if (EntityVex.this.worldObj.isAirBlock(x, y, z)) {
                    EntityVex.this.flyTo(x + 0.5D, y + 0.5D, z + 0.5D, 0.25D);
                    if (EntityVex.this.getAttackTarget() == null) {
                        EntityVex.this.getLookHelper()
                            .setLookPosition(x + 0.5D, y + 0.5D, z + 0.5D, 180.0F, 20.0F);
                    }
                    break;
                }
            }
        }
    }

    private class CopyEvokerTargetGoal extends EntityAITarget {

        CopyEvokerTargetGoal() {
            super(EntityVex.this, false);
        }

        @Override
        public boolean shouldExecute() {
            EntityLivingBase owner = EntityVex.this.getEvoker();
            return owner instanceof EntityLiving
                && this.isSuitableTarget(((EntityLiving) owner).getAttackTarget(), false);
        }

        @Override
        public void startExecuting() {
            EntityVex.this.setAttackTarget(((EntityLiving) EntityVex.this.evoker).getAttackTarget());
            super.startExecuting();
        }
    }
}
