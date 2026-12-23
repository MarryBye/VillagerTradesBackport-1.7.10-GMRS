package com.marrybye.villagertradesbackport.common.entity;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.common.ai.EntityAIRaiderMelee;
import com.marrybye.villagertradesbackport.common.data.VillagerBiomeType;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Raid beast, port of 26.4 Ravager. */
public class EntityRavager extends EntityRaider {

    private static final byte STATE_ATTACK = 4;
    private static final byte STATE_STUNNED = 39;
    private static final byte STATE_ROAR = 69;
    private static final double BASE_SPEED = 0.3D;
    private static final double ATTACK_SPEED = 0.35D;

    private int attackTick;
    private int stunnedTick;
    private int roarTick;

    public EntityRavager(World world) {
        this(world, VillagerBiomeType.PLAINS);
    }

    protected EntityRavager(World world, VillagerBiomeType style) {
        super(world, style);
        this.setSize(1.95F, 2.2F);
        this.stepHeight = 1.0F;
        this.experienceValue = 20;
        this.tasks.addTask(4, new EntityAIRaiderMelee(this, 1.0D, true));
        this.tasks.addTask(5, new EntityAIWander(this, 0.4D));
        this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 6.0F));
        this.tasks.addTask(10, new EntityAIWatchClosest(this, EntityLiving.class, 8.0F));
        this.addTargetTasks(true);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth)
            .setBaseValue(100.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(BASE_SPEED);
        this.getEntityAttribute(SharedMonsterAttributes.knockbackResistance)
            .setBaseValue(0.75D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage)
            .setBaseValue(12.0D);
        this.getEntityAttribute(SharedMonsterAttributes.followRange)
            .setBaseValue(32.0D);
    }

    public int getAttackTick() {
        return this.attackTick;
    }

    public int getStunnedTick() {
        return this.stunnedTick;
    }

    public int getRoarTick() {
        return this.roarTick;
    }

    @Override
    public boolean canBeLeader() {
        return false;
    }

    @Override
    public double getMountedYOffset() {
        return 2.1D;
    }

    private boolean isImmobile() {
        return this.attackTick > 0 || this.stunnedTick > 0 || this.roarTick > 0;
    }

    @Override
    protected boolean isMovementBlocked() {
        return super.isMovementBlocked() || this.isImmobile();
    }

    @Override
    public boolean canEntityBeSeen(Entity target) {
        return this.stunnedTick <= 0 && this.roarTick <= 0 && super.canEntityBeSeen(target);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!this.isEntityAlive()) {
            return;
        }
        if (!this.worldObj.isRemote) {
            this.updateSpeed();
            if (this.isCollidedHorizontally) {
                this.breakLeaves();
            }
        }
        if (this.roarTick > 0 && --this.roarTick == 10 && !this.worldObj.isRemote) {
            this.roar();
        }
        if (this.attackTick > 0) {
            this.attackTick--;
        }
        if (this.stunnedTick > 0) {
            this.stunnedTick--;
            if (this.worldObj.isRemote) {
                this.spawnStunParticle();
            }
            if (this.stunnedTick == 0) {
                if (!this.worldObj.isRemote) {
                    this.playSound(this.sound("roar"), 1.0F, 1.0F);
                }
                this.roarTick = 20;
            }
        }
    }

    private void updateSpeed() {
        double speed = 0.0D;
        if (!this.isImmobile()) {
            double current = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
                .getBaseValue();
            speed = current + 0.1D * ((this.getAttackTarget() != null ? ATTACK_SPEED : BASE_SPEED) - current);
        }
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(speed);
    }

    private void breakLeaves() {
        if (!this.worldObj.getGameRules()
            .getGameRuleBooleanValue("mobGriefing")) {
            return;
        }
        boolean destroyed = false;
        AxisAlignedBB box = this.boundingBox.expand(0.2D, 0.2D, 0.2D);
        for (int x = MathHelper.floor_double(box.minX); x <= MathHelper.floor_double(box.maxX); ++x) {
            for (int y = MathHelper.floor_double(box.minY); y <= MathHelper.floor_double(box.maxY); ++y) {
                for (int z = MathHelper.floor_double(box.minZ); z <= MathHelper.floor_double(box.maxZ); ++z) {
                    Block block = this.worldObj.getBlock(x, y, z);
                    if (block.isLeaves(this.worldObj, x, y, z)) {
                        destroyed |= this.worldObj.func_147480_a(x, y, z, true);
                    }
                }
            }
        }
        if (!destroyed && this.onGround) {
            this.jump();
        }
    }

    private void spawnStunParticle() {
        if (this.rand.nextInt(6) != 0) {
            return;
        }
        float yaw = this.renderYawOffset * (float) (Math.PI / 180.0D);
        this.worldObj.spawnParticle(
            "mobSpell",
            this.posX - this.width * Math.sin(yaw) + this.rand.nextDouble() * 0.6D - 0.3D,
            this.boundingBox.minY + this.height - 0.3D,
            this.posZ + this.width * Math.cos(yaw) + this.rand.nextDouble() * 0.6D - 0.3D,
            0.49803922D,
            0.5137255D,
            0.57254905D);
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        this.attackTick = 10;
        this.worldObj.setEntityState(this, STATE_ATTACK);
        this.playSound(this.sound("attack"), 1.0F, 1.0F);
        boolean blocked = target instanceof EntityPlayer && ((EntityPlayer) target).isBlocking();
        boolean hurt = super.attackEntityAsMob(target);
        if (blocked) {
            this.onAttackBlocked((EntityPlayer) target);
        } else if (hurt) {
            // Attack knockback attribute of 1.5 levels.
            float yaw = this.rotationYaw * (float) (Math.PI / 180.0D);
            target.addVelocity(-MathHelper.sin(yaw) * 0.75D, 0.1D, MathHelper.cos(yaw) * 0.75D);
            syncVelocity(target);
        }
        return hurt;
    }

    private void onAttackBlocked(EntityPlayer defender) {
        if (this.roarTick != 0) {
            return;
        }
        if (this.rand.nextDouble() < 0.5D) {
            this.stunnedTick = 40;
            this.playSound(this.sound("stunned"), 1.0F, 1.0F);
            this.worldObj.setEntityState(this, STATE_STUNNED);
            defender.applyEntityCollision(this);
        } else {
            this.strongKnockback(defender);
        }
        syncVelocity(defender);
    }

    private void roar() {
        @SuppressWarnings("unchecked")
        List<EntityLivingBase> nearby = this.worldObj
            .getEntitiesWithinAABB(EntityLivingBase.class, this.boundingBox.expand(4.0D, 4.0D, 4.0D));
        for (EntityLivingBase entity : nearby) {
            if (entity instanceof EntityRavager || !entity.isEntityAlive()) {
                continue;
            }
            if (!(entity instanceof EntityIllager)) {
                entity.attackEntityFrom(DamageSource.causeMobDamage(this), 6.0F);
            }
            this.strongKnockback(entity);
            syncVelocity(entity);
        }
        this.worldObj.setEntityState(this, STATE_ROAR);
    }

    private void strongKnockback(Entity entity) {
        double dx = entity.posX - this.posX;
        double dz = entity.posZ - this.posZ;
        double distance = Math.max(dx * dx + dz * dz, 0.001D);
        entity.addVelocity(dx / distance * 4.0D, 0.2D, dz / distance * 4.0D);
    }

    /** Players move on their own client, so a push has to be sent to them. */
    private static void syncVelocity(Entity entity) {
        if (entity instanceof EntityPlayerMP && ((EntityPlayerMP) entity).playerNetServerHandler != null) {
            ((EntityPlayerMP) entity).playerNetServerHandler.sendPacket(new S12PacketEntityVelocity(entity));
            entity.velocityChanged = false;
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleHealthUpdate(byte id) {
        if (id == STATE_ATTACK) {
            this.attackTick = 10;
        } else if (id == STATE_STUNNED) {
            this.stunnedTick = 40;
        } else if (id == STATE_ROAR) {
            for (int i = 0; i < 40; ++i) {
                this.worldObj.spawnParticle(
                    "explode",
                    this.posX,
                    this.boundingBox.minY + this.height * 0.5D,
                    this.posZ,
                    this.rand.nextGaussian() * 0.2D,
                    this.rand.nextGaussian() * 0.2D,
                    this.rand.nextGaussian() * 0.2D);
            }
        } else {
            super.handleHealthUpdate(id);
        }
    }

    @Override
    protected String getSoundName() {
        return "ravager";
    }

    @Override
    protected void func_145780_a(int x, int y, int z, Block block) {
        this.playSound(this.sound("step"), 0.15F, 1.0F);
    }

    @Override
    protected void dropFewItems(boolean killedByPlayer, int looting) {
        this.dropItem(Items.saddle, 1);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("AttackTick", this.attackTick);
        tag.setInteger("StunTick", this.stunnedTick);
        tag.setInteger("RoarTick", this.roarTick);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.attackTick = tag.getInteger("AttackTick");
        this.stunnedTick = tag.getInteger("StunTick");
        this.roarTick = tag.getInteger("RoarTick");
    }

    public static final class Desert extends EntityRavager {

        public Desert(World world) {
            super(world, VillagerBiomeType.DESERT);
        }
    }

    public static final class Jungle extends EntityRavager {

        public Jungle(World world) {
            super(world, VillagerBiomeType.JUNGLE);
        }
    }

    public static final class Savanna extends EntityRavager {

        public Savanna(World world) {
            super(world, VillagerBiomeType.SAVANNA);
        }
    }

    public static final class Snow extends EntityRavager {

        public Snow(World world) {
            super(world, VillagerBiomeType.SNOW);
        }
    }

    public static final class Swamp extends EntityRavager {

        public Swamp(World world) {
            super(world, VillagerBiomeType.SWAMP);
        }
    }

    public static final class Taiga extends EntityRavager {

        public Taiga(World world) {
            super(world, VillagerBiomeType.TAIGA);
        }
    }
}
