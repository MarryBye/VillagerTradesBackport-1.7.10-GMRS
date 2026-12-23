package com.marrybye.villagertradesbackport.common.entity;

import java.util.List;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAvoidEntity;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.common.data.VillagerBiomeType;
import com.marrybye.villagertradesbackport.common.item.ModItems;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Spell casting illager, port of 26.4 Evoker and SpellcasterIllager. */
public class EntityEvoker extends EntityIllager {

    private enum Spell {

        NONE(0.0D, 0.0D, 0.0D),
        SUMMON_VEX(0.7D, 0.7D, 0.8D),
        FANGS(0.4D, 0.3D, 0.35D),
        WOLOLO(0.7D, 0.5D, 0.2D);

        final double red;
        final double green;
        final double blue;

        Spell(double red, double green, double blue) {
            this.red = red;
            this.green = green;
            this.blue = blue;
        }
    }

    private static final int WATCHER_SPELL = 17;
    /** Wool metadata of blue and red. */
    private static final int BLUE = 11;
    private static final int RED = 14;

    private int spellTicks;
    private EntitySheep wololoTarget;

    public EntityEvoker(World world) {
        this(world, VillagerBiomeType.PLAINS);
    }

    protected EntityEvoker(World world, VillagerBiomeType style) {
        super(world, style);
        this.experienceValue = 10;
        this.tasks.addTask(1, new CastingSpellGoal());
        this.tasks.addTask(2, new EntityAIAvoidEntity(this, EntityPlayer.class, 8.0F, 0.6D, 1.0D));
        this.tasks.addTask(4, new SummonGoal());
        this.tasks.addTask(5, new FangsGoal());
        this.tasks.addTask(6, new WololoGoal());
        this.tasks.addTask(8, new EntityAIWander(this, 0.6D));
        this.tasks.addTask(9, new EntityAIWatchClosest(this, EntityPlayer.class, 3.0F, 1.0F));
        this.tasks.addTask(10, new EntityAIWatchClosest(this, EntityLiving.class, 8.0F));
        this.addTargetTasks(false);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(0.5D);
        this.getEntityAttribute(SharedMonsterAttributes.followRange)
            .setBaseValue(12.0D);
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth)
            .setBaseValue(24.0D);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(WATCHER_SPELL, Byte.valueOf((byte) 0));
    }

    private Spell getSpell() {
        int id = this.dataWatcher.getWatchableObjectByte(WATCHER_SPELL);
        return id > 0 && id < Spell.values().length ? Spell.values()[id] : Spell.NONE;
    }

    private void setSpell(Spell spell) {
        this.dataWatcher.updateObject(WATCHER_SPELL, Byte.valueOf((byte) spell.ordinal()));
    }

    public boolean isCastingSpell() {
        return this.worldObj.isRemote ? this.getSpell() != Spell.NONE : this.spellTicks > 0;
    }

    @Override
    public ArmPose getArmPose() {
        return this.isCastingSpell() ? ArmPose.SPELLCASTING : super.getArmPose();
    }

    @Override
    protected void updateAITasks() {
        super.updateAITasks();
        if (this.spellTicks > 0) {
            this.spellTicks--;
        }
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.worldObj.isRemote && this.isCastingSpell()) {
            this.spawnSpellParticles(this.getSpell());
        }
    }

    @SideOnly(Side.CLIENT)
    private void spawnSpellParticles(Spell spell) {
        float angle = this.renderYawOffset * (float) (Math.PI / 180.0D)
            + MathHelper.cos(this.ticksExisted * 0.6662F) * 0.25F;
        double cos = MathHelper.cos(angle) * 0.6D;
        double sin = MathHelper.sin(angle) * 0.6D;
        double y = this.boundingBox.minY + 1.8D;
        this.worldObj
            .spawnParticle("mobSpell", this.posX + cos, y, this.posZ + sin, spell.red, spell.green, spell.blue);
        this.worldObj
            .spawnParticle("mobSpell", this.posX - cos, y, this.posZ - sin, spell.red, spell.green, spell.blue);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("SpellTicks", this.spellTicks);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.spellTicks = tag.getInteger("SpellTicks");
    }

    @Override
    protected String getSoundName() {
        return "evoker";
    }

    /** 26.4 loot table: always one totem, plus 0-1 emerald and looting for player kills. */
    @Override
    protected void dropFewItems(boolean killedByPlayer, int looting) {
        this.entityDropItem(ModItems.createTotem(), 0.0F);
        if (killedByPlayer) {
            EntityVindicator.dropEmeralds(this, looting);
        }
    }

    private void summonFangs() {
        EntityLivingBase target = this.getAttackTarget();
        double targetY = target.boundingBox.minY;
        double minY = Math.min(targetY, this.boundingBox.minY);
        double maxY = Math.max(targetY, this.boundingBox.minY) + 1.0D;
        float angle = (float) Math.atan2(target.posZ - this.posZ, target.posX - this.posX);
        if (this.getDistanceSqToEntity(target) < 9.0D) {
            for (int i = 0; i < 5; ++i) {
                float ring = angle + i * (float) Math.PI * 0.4F;
                this.spawnFangs(1.5D, ring, minY, maxY, 0);
            }
            for (int i = 0; i < 8; ++i) {
                float ring = angle + i * (float) Math.PI * 2.0F / 8.0F + (float) Math.PI * 2.0F / 5.0F;
                this.spawnFangs(2.5D, ring, minY, maxY, 3);
            }
        } else {
            for (int i = 0; i < 16; ++i) {
                this.spawnFangs(1.25D * (i + 1), angle, minY, maxY, i);
            }
        }
    }

    private void spawnFangs(double reach, float angle, double minY, double maxY, int delay) {
        double x = this.posX + MathHelper.cos(angle) * reach;
        double z = this.posZ + MathHelper.sin(angle) * reach;
        int blockX = MathHelper.floor_double(x);
        int blockZ = MathHelper.floor_double(z);
        int lowest = MathHelper.floor_double(minY) - 1;
        for (int y = MathHelper.floor_double(maxY); y >= lowest; --y) {
            if (!World.doesBlockHaveSolidTopSurface(this.worldObj, blockX, y - 1, blockZ)) {
                continue;
            }
            double top = 0.0D;
            if (!this.worldObj.isAirBlock(blockX, y, blockZ)) {
                AxisAlignedBB box = this.worldObj.getBlock(blockX, y, blockZ)
                    .getCollisionBoundingBoxFromPool(this.worldObj, blockX, y, blockZ);
                if (box != null) {
                    top = box.maxY - y;
                }
            }
            this.worldObj.spawnEntityInWorld(new EntityEvokerFangs(this.worldObj, x, y + top, z, angle, delay, this));
            return;
        }
    }

    private void summonVexes() {
        for (int i = 0; i < 3; ++i) {
            int x = MathHelper.floor_double(this.posX) - 2 + this.rand.nextInt(5);
            int y = MathHelper.floor_double(this.boundingBox.minY) + 1;
            int z = MathHelper.floor_double(this.posZ) - 2 + this.rand.nextInt(5);
            EntityVex vex = new EntityVex(this.worldObj);
            vex.setLocationAndAngles(x + 0.5D, y, z + 0.5D, 0.0F, 0.0F);
            vex.onSpawnWithEgg(null);
            vex.setEvoker(this);
            vex.setBoundOrigin(x, y, z);
            vex.setLimitedLife(20 * (30 + this.rand.nextInt(90)));
            this.worldObj.spawnEntityInWorld(vex);
        }
    }

    /** Stands still and faces the target while a spell is being cast. */
    private class CastingSpellGoal extends EntityAIBase {

        CastingSpellGoal() {
            this.setMutexBits(3);
        }

        @Override
        public boolean shouldExecute() {
            return EntityEvoker.this.spellTicks > 0;
        }

        @Override
        public void startExecuting() {
            EntityEvoker.this.getNavigator()
                .clearPathEntity();
        }

        @Override
        public void resetTask() {
            EntityEvoker.this.setSpell(Spell.NONE);
        }

        @Override
        public void updateTask() {
            EntityLivingBase target = EntityEvoker.this.getAttackTarget();
            if (target == null) {
                target = EntityEvoker.this.wololoTarget;
            }
            if (target != null) {
                EntityEvoker.this.getLookHelper()
                    .setLookPositionWithEntity(target, 10.0F, EntityEvoker.this.getVerticalFaceSpeed());
            }
        }
    }

    private abstract class UseSpellGoal extends EntityAIBase {

        private final Spell spell;
        private final int warmupTime;
        private final int castingTime;
        private final int interval;
        private final String prepareSound;
        protected int warmup;
        protected int nextUse;

        UseSpellGoal(Spell spell, int warmupTime, int castingTime, int interval, String prepareSound) {
            this.spell = spell;
            this.warmupTime = warmupTime;
            this.castingTime = castingTime;
            this.interval = interval;
            this.prepareSound = prepareSound;
        }

        protected boolean hasTarget() {
            EntityLivingBase target = EntityEvoker.this.getAttackTarget();
            return target != null && target.isEntityAlive();
        }

        protected boolean isReady() {
            return !EntityEvoker.this.isCastingSpell() && EntityEvoker.this.ticksExisted >= this.nextUse;
        }

        @Override
        public boolean shouldExecute() {
            return this.hasTarget() && this.isReady();
        }

        @Override
        public boolean continueExecuting() {
            return this.hasTarget() && this.warmup > 0;
        }

        @Override
        public void startExecuting() {
            this.warmup = this.warmupTime;
            EntityEvoker.this.spellTicks = this.castingTime;
            this.nextUse = EntityEvoker.this.ticksExisted + this.interval;
            EntityEvoker.this.playSound(EntityEvoker.this.sound(this.prepareSound), 1.0F, 1.0F);
            EntityEvoker.this.setSpell(this.spell);
        }

        @Override
        public void updateTask() {
            if (--this.warmup == 0) {
                this.cast();
                EntityEvoker.this.playSound(EntityEvoker.this.sound("cast_spell"), 1.0F, 1.0F);
            }
        }

        protected abstract void cast();
    }

    private class SummonGoal extends UseSpellGoal {

        SummonGoal() {
            super(Spell.SUMMON_VEX, 20, 100, 340, "prepare_summon");
        }

        @Override
        public boolean shouldExecute() {
            if (!super.shouldExecute()) {
                return false;
            }
            int vexes = EntityEvoker.this.worldObj
                .getEntitiesWithinAABB(EntityVex.class, EntityEvoker.this.boundingBox.expand(16.0D, 16.0D, 16.0D))
                .size();
            return EntityEvoker.this.rand.nextInt(8) + 1 > vexes;
        }

        @Override
        protected void cast() {
            EntityEvoker.this.summonVexes();
        }
    }

    private class FangsGoal extends UseSpellGoal {

        FangsGoal() {
            super(Spell.FANGS, 20, 40, 100, "prepare_attack");
        }

        @Override
        protected void cast() {
            EntityEvoker.this.summonFangs();
        }
    }

    /** Turns blue sheep red. */
    private class WololoGoal extends UseSpellGoal {

        WololoGoal() {
            super(Spell.WOLOLO, 40, 60, 140, "prepare_wololo");
        }

        @Override
        public boolean shouldExecute() {
            if (EntityEvoker.this.getAttackTarget() != null || !this.isReady()
                || !EntityEvoker.this.worldObj.getGameRules()
                    .getGameRuleBooleanValue("mobGriefing")) {
                return false;
            }
            @SuppressWarnings("unchecked")
            List<EntitySheep> sheep = EntityEvoker.this.worldObj.selectEntitiesWithinAABB(
                EntitySheep.class,
                EntityEvoker.this.boundingBox.expand(16.0D, 4.0D, 16.0D),
                entity -> ((EntitySheep) entity).isEntityAlive() && ((EntitySheep) entity).getFleeceColor() == BLUE);
            if (sheep.isEmpty()) {
                return false;
            }
            EntityEvoker.this.wololoTarget = sheep.get(EntityEvoker.this.rand.nextInt(sheep.size()));
            return true;
        }

        @Override
        public boolean continueExecuting() {
            return EntityEvoker.this.wololoTarget != null && this.warmup > 0;
        }

        @Override
        public void resetTask() {
            EntityEvoker.this.wololoTarget = null;
        }

        @Override
        protected void cast() {
            EntitySheep sheep = EntityEvoker.this.wololoTarget;
            if (sheep != null && sheep.isEntityAlive()) {
                sheep.setFleeceColor(RED);
            }
        }
    }

    public static final class Desert extends EntityEvoker {

        public Desert(World world) {
            super(world, VillagerBiomeType.DESERT);
        }
    }

    public static final class Jungle extends EntityEvoker {

        public Jungle(World world) {
            super(world, VillagerBiomeType.JUNGLE);
        }
    }

    public static final class Savanna extends EntityEvoker {

        public Savanna(World world) {
            super(world, VillagerBiomeType.SAVANNA);
        }
    }

    public static final class Snow extends EntityEvoker {

        public Snow(World world) {
            super(world, VillagerBiomeType.SNOW);
        }
    }

    public static final class Swamp extends EntityEvoker {

        public Swamp(World world) {
            super(world, VillagerBiomeType.SWAMP);
        }
    }

    public static final class Taiga extends EntityEvoker {

        public Taiga(World world) {
            super(world, VillagerBiomeType.TAIGA);
        }
    }
}
