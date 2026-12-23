package com.marrybye.villagertradesbackport.common.potion;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

import com.marrybye.villagertradesbackport.Config;
import com.marrybye.villagertradesbackport.VillagerTradesBackport;

import cpw.mods.fml.relauncher.ReflectionHelper;

/**
 * Registers the Bad Omen and Hero of the Village potion effects with safe, configurable free slot allocation. The
 * 1.7.10 potion array has 32 slots; a free slot is picked first and the array is expanded only if every slot is used.
 */
public final class ModPotions {

    public static PotionBadOmen badOmen;
    public static PotionHeroOfTheVillage heroOfVillage;

    private static boolean initialized;

    private ModPotions() {}

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        try {
            int badId = allocateId("badOmen", Config.badOmenPotionId);
            if (badId >= 0) {
                badOmen = new PotionBadOmen(badId);
                Config.badOmenPotionId = badId;
            } else {
                VillagerTradesBackport.LOG.error("Could not allocate a potion id for Bad Omen");
            }
            int heroId = allocateId("heroOfTheVillage", Config.heroOfVillagePotionId);
            if (heroId >= 0) {
                heroOfVillage = new PotionHeroOfTheVillage(heroId);
                Config.heroOfVillagePotionId = heroId;
            } else {
                VillagerTradesBackport.LOG.error("Could not allocate a potion id for Hero of the Village");
            }
            Config.saveAllocatedIds();
            VillagerTradesBackport.debug(
                "Registered potions: badOmen={}, heroOfVillage={}",
                badOmen != null ? badOmen.id : -1,
                heroOfVillage != null ? heroOfVillage.id : -1);
        } catch (Throwable t) {
            VillagerTradesBackport.LOG.error("Failed to register mod potions", t);
        }
    }

    private static int allocateId(String name, int preferred) {
        Potion[] types = Potion.potionTypes;
        // Id 0 is unused in vanilla on purpose and means "no effect", so it is never assigned.
        if (preferred > 0) {
            if (preferred >= types.length) {
                ensureCapacity(preferred + 1);
                types = Potion.potionTypes;
            }
            if (preferred < types.length) {
                if (types[preferred] == null) {
                    return preferred;
                }
                VillagerTradesBackport.LOG.warn(
                    "Configured potion id {} for {} is already occupied by {}",
                    preferred,
                    name,
                    types[preferred] != null ? types[preferred].getName() : "unknown");
            }
        }
        for (int i = 1; i < types.length; ++i) {
            if (types[i] == null) {
                return i;
            }
        }
        int oldLength = types.length;
        ensureCapacity(oldLength + 8);
        types = Potion.potionTypes;
        for (int i = oldLength; i < types.length; ++i) {
            if (types[i] == null) {
                return i;
            }
        }
        return -1;
    }

    private static void ensureCapacity(int minimum) {
        Potion[] types = Potion.potionTypes;
        if (types.length >= minimum) {
            return;
        }
        int newLength = Math.max(minimum, types.length + 8);
        Potion[] expanded = Arrays.copyOf(types, newLength);
        Field field = ReflectionHelper.findField(Potion.class, "potionTypes", "field_76425_a");
        try {
            try {
                Field modifiers = Field.class.getDeclaredField("modifiers");
                modifiers.setAccessible(true);
                modifiers.setInt(field, field.getModifiers() & ~Modifier.FINAL);
            } catch (Throwable ignored) {
                // Newer JVMs restrict the modifiers field; Unsafe below handles the final static field.
            }
            field.set(null, expanded);
        } catch (Throwable reflectionFailure) {
            try {
                Field unsafeField = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
                unsafeField.setAccessible(true);
                sun.misc.Unsafe unsafe = (sun.misc.Unsafe) unsafeField.get(null);
                Object base = unsafe.staticFieldBase(field);
                long offset = unsafe.staticFieldOffset(field);
                unsafe.putObjectVolatile(base, offset, expanded);
            } catch (Throwable unsafeFailure) {
                VillagerTradesBackport.LOG
                    .error("Failed to expand Potion.potionTypes array: {}", unsafeFailure.toString());
            }
        }
    }

    public static double getHeroOfVillageModifier(EntityPlayer player) {
        if (player == null || heroOfVillage == null) {
            return 0.0D;
        }
        PotionEffect effect = player.getActivePotionEffect(heroOfVillage);
        if (effect == null) {
            return 0.0D;
        }
        return 0.3D + 0.0625D * effect.getAmplifier();
    }

    public static boolean hasHeroOfTheVillage(EntityLivingBase entity) {
        return entity != null && heroOfVillage != null && entity.isPotionActive(heroOfVillage);
    }

    public static int getBadOmenLevel(EntityLivingBase entity) {
        if (entity == null || badOmen == null) {
            return 0;
        }
        PotionEffect effect = entity.getActivePotionEffect(badOmen);
        return effect == null ? 0 : effect.getAmplifier() + 1;
    }

    public static void applyBadOmen(EntityPlayer player) {
        if (player == null || badOmen == null) {
            return;
        }
        int amplifier = 0;
        PotionEffect existing = player.getActivePotionEffect(badOmen);
        if (existing != null) {
            amplifier = Math.min(4, existing.getAmplifier() + 1);
        }
        player.addPotionEffect(new PotionEffect(badOmen.id, 120000, amplifier));
    }

    public static void applyHeroOfTheVillage(EntityPlayer player, int level) {
        if (player == null || heroOfVillage == null) {
            return;
        }
        int amplifier = Math.max(0, Math.min(4, level - 1));
        player.addPotionEffect(new PotionEffect(heroOfVillage.id, 48000, amplifier));
    }
}
