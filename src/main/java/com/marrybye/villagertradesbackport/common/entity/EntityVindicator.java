package com.marrybye.villagertradesbackport.common.entity;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBreakDoor;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIOpenDoor;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.common.ai.EntityAIHoldGround;
import com.marrybye.villagertradesbackport.common.ai.EntityAIRaiderMelee;
import com.marrybye.villagertradesbackport.common.data.VillagerBiomeType;
import com.marrybye.villagertradesbackport.common.raid.Raid;

/** Axe illager, port of 26.4 Vindicator. */
public class EntityVindicator extends EntityIllager {

    private boolean johnny;

    public EntityVindicator(World world) {
        this(world, VillagerBiomeType.PLAINS);
    }

    protected EntityVindicator(World world, VillagerBiomeType style) {
        super(world, style);
        this.getNavigator()
            .setBreakDoors(true);
        this.tasks.addTask(2, new EntityAIBreakDoor(this) {

            @Override
            public boolean shouldExecute() {
                EnumDifficulty difficulty = EntityVindicator.this.worldObj.difficultySetting;
                return (difficulty == EnumDifficulty.NORMAL || difficulty == EnumDifficulty.HARD)
                    && RaiderData.hasActiveRaid(EntityVindicator.this)
                    && EntityVindicator.this.rand.nextInt(10) == 0
                    && super.shouldExecute();
            }

            @Override
            public boolean continueExecuting() {
                return RaiderData.hasActiveRaid(EntityVindicator.this) && super.continueExecuting();
            }
        });
        this.tasks.addTask(3, new EntityAIOpenDoor(this, false) {

            @Override
            public boolean shouldExecute() {
                return RaiderData.hasActiveRaid(EntityVindicator.this) && super.shouldExecute();
            }
        });
        this.tasks.addTask(4, new EntityAIHoldGround(this, 10.0F));
        this.tasks.addTask(5, new EntityAIRaiderMelee(this, 1.0D, false));
        this.tasks.addTask(8, new EntityAIWander(this, 0.6D));
        this.tasks.addTask(9, new EntityAIWatchClosest(this, EntityPlayer.class, 3.0F, 1.0F));
        this.tasks.addTask(10, new EntityAIWatchClosest(this, EntityLiving.class, 8.0F));
        this.addTargetTasks(true);
        this.targetTasks.addTask(
            4,
            new EntityAINearestAttackableTarget(
                this,
                EntityLivingBase.class,
                0,
                true,
                true,
                entity -> !RaiderData.isIllagerFriend(entity)) {

                @Override
                public boolean shouldExecute() {
                    return EntityVindicator.this.johnny && super.shouldExecute();
                }
            });
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .setBaseValue(0.35D);
        this.getEntityAttribute(SharedMonsterAttributes.followRange)
            .setBaseValue(12.0D);
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth)
            .setBaseValue(24.0D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage)
            .setBaseValue(5.0D);
    }

    @Override
    public ArmPose getArmPose() {
        return this.isAggressive() ? ArmPose.ATTACKING : super.getArmPose();
    }

    @Override
    protected void equipOnSpawn() {
        this.setCurrentItemOrArmor(0, new ItemStack(Items.iron_axe));
    }

    @Override
    public void applyRaidBuffs(Raid raid, int wave) {
        ItemStack axe = new ItemStack(Items.iron_axe);
        if (this.rand.nextFloat() <= raid.getEnchantOdds()) {
            axe.addEnchantment(Enchantment.sharpness, wave > 5 ? 2 : 1);
        }
        this.setCurrentItemOrArmor(0, axe);
    }

    @Override
    public void setCustomNameTag(String name) {
        super.setCustomNameTag(name);
        if ("Johnny".equals(name)) {
            this.johnny = true;
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        if (this.johnny) {
            tag.setBoolean("Johnny", true);
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.johnny = tag.getBoolean("Johnny");
    }

    @Override
    protected String getSoundName() {
        return "vindicator";
    }

    @Override
    protected Item getDropItem() {
        return Items.emerald;
    }

    /** 26.4 loot table: 0-1 emerald plus 0-1 per looting level, only for player kills. */
    @Override
    protected void dropFewItems(boolean killedByPlayer, int looting) {
        if (killedByPlayer) {
            dropEmeralds(this, looting);
        }
    }

    static void dropEmeralds(EntityRaider raider, int looting) {
        int count = raider.getRNG()
            .nextInt(2);
        for (int i = 0; i < looting; ++i) {
            count += raider.getRNG()
                .nextInt(2);
        }
        if (count > 0) {
            raider.dropItem(Items.emerald, count);
        }
    }

    public static final class Desert extends EntityVindicator {

        public Desert(World world) {
            super(world, VillagerBiomeType.DESERT);
        }
    }

    public static final class Jungle extends EntityVindicator {

        public Jungle(World world) {
            super(world, VillagerBiomeType.JUNGLE);
        }
    }

    public static final class Savanna extends EntityVindicator {

        public Savanna(World world) {
            super(world, VillagerBiomeType.SAVANNA);
        }
    }

    public static final class Snow extends EntityVindicator {

        public Snow(World world) {
            super(world, VillagerBiomeType.SNOW);
        }
    }

    public static final class Swamp extends EntityVindicator {

        public Swamp(World world) {
            super(world, VillagerBiomeType.SWAMP);
        }
    }

    public static final class Taiga extends EntityVindicator {

        public Taiga(World world) {
            super(world, VillagerBiomeType.TAIGA);
        }
    }
}
