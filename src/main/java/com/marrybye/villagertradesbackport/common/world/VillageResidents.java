package com.marrybye.villagertradesbackport.common.world;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.Config;
import com.marrybye.villagertradesbackport.VillagerTradesBackport;
import com.marrybye.villagertradesbackport.api.VillagerProfession;
import com.marrybye.villagertradesbackport.common.trade.VillagerTradeManager;
import com.marrybye.villagertradesbackport.mixins.AccessorEntityLiving;

/** Villagers and animals of the village templates. */
final class VillageResidents {

    /** Coats of the ocelots that 1.7.10 has as cats. */
    private static final int BLACK_CAT = 1;
    private static final int RED_CAT = 2;
    private static final int SIAMESE_CAT = 3;
    private static final int VANILLA_PROFESSIONS = 5;

    private VillageResidents() {}

    static void spawn(World world, double x, double y, double z, NBTTagCompound tag) {
        EntityLiving entity = create(world, tag);
        if (entity == null) {
            return;
        }
        entity.setLocationAndAngles(x, y, z, world.rand.nextFloat() * 360.0F, 0.0F);
        if (!(entity instanceof EntityVillager)) {
            entity.onSpawnWithEgg(null);
        }
        finish(entity, tag);
        world.spawnEntityInWorld(entity);
    }

    private static EntityLiving create(World world, NBTTagCompound tag) {
        String id = JsonData.stripDomain(tag.getString("id"));
        switch (id) {
            case "villager":
                return new EntityVillager(world, world.rand.nextInt(VANILLA_PROFESSIONS));
            case "zombie_villager":
                return new EntityZombie(world);
            case "iron_golem":
                return new EntityIronGolem(world);
            case "cat":
                return new EntityOcelot(world);
            case "cow":
                return new EntityCow(world);
            case "horse":
                return new EntityHorse(world);
            case "pig":
                return new EntityPig(world);
            case "sheep":
                return new EntitySheep(world);
            case "camel":
            case "armor_stand":
                // Not in 1.7.10.
                return null;
            default:
                VillagerTradesBackport.LOG.error("Villages use the unknown entity {}", id);
                return null;
        }
    }

    private static void finish(Entity entity, NBTTagCompound tag) {
        if (entity instanceof EntityVillager) {
            EntityVillager villager = (EntityVillager) entity;
            if (tag.getInteger("Age") < 0) {
                villager.setGrowingAge(tag.getInteger("Age"));
            }
            boolean isNitwit = tag.getCompoundTag("VillagerData")
                .getString("profession")
                .endsWith("nitwit");
            if (isNitwit) {
                VillagerTradeManager.setProfession(villager, VillagerProfession.NITWIT);
            } else if (Config.enableWorkstationClaiming) {
                VillagerTradeManager.setProfession(villager, VillagerProfession.NONE);
            }
        } else if (entity instanceof EntityZombie) {
            EntityZombie zombie = (EntityZombie) entity;
            zombie.setVillager(true);
            zombie.setChild(false);
            ((AccessorEntityLiving) zombie).setPersistenceRequired(true);
        } else if (entity instanceof EntityHorse) {
            ((EntityHorse) entity).setHorseType(0);
        } else if (entity instanceof EntityOcelot) {
            String variant = JsonData.stripDomain(tag.getString("variant"));
            ((EntityOcelot) entity).setTameSkin(
                "siamese".equals(variant) || "white".equals(variant) || "ragdoll".equals(variant) ? SIAMESE_CAT
                    : "red".equals(variant) || "calico".equals(variant) || "persian".equals(variant) ? RED_CAT
                        : BLACK_CAT);
            ((AccessorEntityLiving) entity).setPersistenceRequired(true);
        }
    }
}
