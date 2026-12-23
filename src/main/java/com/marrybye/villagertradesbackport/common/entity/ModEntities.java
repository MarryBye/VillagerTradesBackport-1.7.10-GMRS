package com.marrybye.villagertradesbackport.common.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;
import com.marrybye.villagertradesbackport.common.data.VillagerBiomeType;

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
            return ModEntities.create(this.entityClass, world);
        }
    }

    private static final List<Egg> EGGS = new ArrayList<Egg>();
    /** The kinds of a raider by the clothes they wear. */
    private static final Map<Class<? extends EntityRaider>, Map<VillagerBiomeType, Class<? extends EntityRaider>>> KINDS = new HashMap<Class<? extends EntityRaider>, Map<VillagerBiomeType, Class<? extends EntityRaider>>>();
    private static int nextId;

    private ModEntities() {}

    public static void init() {
        registerWithEgg(EntityPillager.class, "pillager", 5451574, 9804699);
        registerWithEgg(EntityVindicator.class, "vindicator", 9804699, 2580065);
        registerWithEgg(EntityEvoker.class, "evoker", 9804699, 1973274);
        registerWithEgg(EntityRavager.class, "ravager", 7697520, 5984329);
        registerWithEgg(EntityVex.class, "vex", 8032420, 15265265);
        register(EntityEvokerFangs.class, "evoker_fangs", 96, 2, false);
        registerKinds(
            EntityPillager.class,
            "pillager",
            5451574,
            EntityPillager.Desert.class,
            EntityPillager.Jungle.class,
            EntityPillager.Savanna.class,
            EntityPillager.Snow.class,
            EntityPillager.Swamp.class,
            EntityPillager.Taiga.class);
        registerKinds(
            EntityVindicator.class,
            "vindicator",
            9804699,
            EntityVindicator.Desert.class,
            EntityVindicator.Jungle.class,
            EntityVindicator.Savanna.class,
            EntityVindicator.Snow.class,
            EntityVindicator.Swamp.class,
            EntityVindicator.Taiga.class);
        registerKinds(
            EntityEvoker.class,
            "evoker",
            1973274,
            EntityEvoker.Desert.class,
            EntityEvoker.Jungle.class,
            EntityEvoker.Savanna.class,
            EntityEvoker.Snow.class,
            EntityEvoker.Swamp.class,
            EntityEvoker.Taiga.class);
        registerKinds(
            EntityRavager.class,
            "ravager",
            7697520,
            EntityRavager.Desert.class,
            EntityRavager.Jungle.class,
            EntityRavager.Savanna.class,
            EntityRavager.Snow.class,
            EntityRavager.Swamp.class,
            EntityRavager.Taiga.class);
    }

    /** One kind for every style of clothes but PLAINS, in the order of {@link VillagerBiomeType}. */
    @SafeVarargs
    private static <T extends EntityRaider> void registerKinds(Class<T> raider, String name, int baseColor,
        Class<? extends T>... kinds) {
        Map<VillagerBiomeType, Class<? extends EntityRaider>> byStyle = new EnumMap<VillagerBiomeType, Class<? extends EntityRaider>>(
            VillagerBiomeType.class);
        byStyle.put(VillagerBiomeType.PLAINS, raider);
        for (int i = 0; i < kinds.length; ++i) {
            VillagerBiomeType style = VillagerBiomeType.values()[i + 1];
            byStyle.put(style, kinds[i]);
            registerWithEgg(kinds[i], style.getTextureName() + "_" + name, baseColor, getEggColor(style));
        }
        KINDS.put(raider, byStyle);
    }

    private static int getEggColor(VillagerBiomeType style) {
        switch (style) {
            case DESERT:
                return 0xE8A33D;
            case JUNGLE:
                return 0x4F9A2A;
            case SAVANNA:
                return 0xB3262B;
            case SNOW:
                return 0xDDF1F5;
            case SWAMP:
                return 0x5D3F78;
            default:
                return 0x8A5A34;
        }
    }

    /** The kind of a raider that wears these clothes. */
    @SuppressWarnings("unchecked")
    public static <T extends EntityRaider> Class<? extends T> getKind(Class<T> raider, VillagerBiomeType style) {
        return (Class<? extends T>) KINDS.get(raider)
            .get(style);
    }

    public static <T extends EntityRaider> T create(Class<T> raider, VillagerBiomeType style, World world) {
        return create(getKind(raider, style), world);
    }

    private static <T> T create(Class<T> entityClass, World world) {
        try {
            return entityClass.getConstructor(World.class)
                .newInstance(world);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot create " + entityClass.getName(), e);
        }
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
