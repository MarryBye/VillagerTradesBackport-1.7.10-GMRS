package com.marrybye.villagertradesbackport.common.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;

import cpw.mods.fml.common.registry.EntityRegistry;

/** Registers the illager entities with mod-local ids and lists those that have a spawn egg. */
public final class ModEntities {

    /** One spawn egg; its position in the list is the item damage, so entries are only ever appended. */
    public static final class Egg {

        private final Class<? extends EntityLiving> entityClass;
        public final String name;
        public final int baseColor;
        public final int spotColor;

        private Egg(Class<? extends EntityLiving> entityClass, String name, int baseColor, int spotColor) {
            this.entityClass = entityClass;
            this.name = name;
            this.baseColor = baseColor;
            this.spotColor = spotColor;
        }

        /** Name under which Forge stores the entity, also used by mob spawners. */
        public String getEntityId() {
            return VillagerTradesBackport.MODID + "." + this.name;
        }

        public EntityLiving create(World world) {
            try {
                return this.entityClass.getConstructor(World.class)
                    .newInstance(world);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Cannot create " + this.name, e);
            }
        }
    }

    private static final List<Egg> EGGS = new ArrayList<Egg>();
    private static int nextId;

    private ModEntities() {}

    public static void init() {
        registerWithEgg(EntityPillager.class, "pillager", 5451574, 9804699);
        registerWithEgg(EntityVindicator.class, "vindicator", 9804699, 2580065);
        registerWithEgg(EntityEvoker.class, "evoker", 9804699, 1973274);
        registerWithEgg(EntityRavager.class, "ravager", 7697520, 5984329);
        registerWithEgg(EntityVex.class, "vex", 8032420, 15265265);
        register(EntityEvokerFangs.class, "evoker_fangs", 96, 2, false);
    }

    private static void registerWithEgg(Class<? extends EntityLiving> entityClass, String name, int baseColor,
        int spotColor) {
        register(entityClass, name, 128, 3, true);
        EGGS.add(new Egg(entityClass, name, baseColor, spotColor));
    }

    private static void register(Class<? extends Entity> entityClass, String name, int range, int interval,
        boolean sendVelocity) {
        EntityRegistry.registerModEntity(
            entityClass,
            name,
            nextId++,
            VillagerTradesBackport.instance,
            range,
            interval,
            sendVelocity);
    }

    public static List<Egg> getEggs() {
        return Collections.unmodifiableList(EGGS);
    }
}
