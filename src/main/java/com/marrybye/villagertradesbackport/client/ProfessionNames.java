package com.marrybye.villagertradesbackport.client;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import com.marrybye.villagertradesbackport.api.VillagerProfession;

import cpw.mods.fml.common.registry.VillagerRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Names of professions on the screen. */
@SideOnly(Side.CLIENT)
public final class ProfessionNames {

    private ProfessionNames() {}

    public static String get(VillagerProfession profession) {
        String key = "entity.Villager." + profession.getAssetName();
        if (StatCollector.canTranslate(key)) {
            return StatCollector.translateToLocal(key);
        }
        return profession.hasLegacyLook() ? fromSkin(profession) : profession.getTitle();
    }

    /** Mods of 1.7.10 only register a number and a skin, whose file name usually says what the villager does. */
    private static String fromSkin(VillagerProfession profession) {
        ResourceLocation skin = VillagerRegistry.getVillagerSkin(profession.getVanillaProfession(), null);
        if (skin == null) {
            return profession.getTitle();
        }
        String path = skin.getResourcePath();
        String name = path.substring(path.lastIndexOf('/') + 1)
            .replaceFirst("\\.png$", "")
            .replaceAll("(?i)villager", " ")
            .replaceAll("([a-z])([A-Z])", "$1 $2")
            .replace('_', ' ')
            .trim();
        return name.isEmpty() ? profession.getTitle() : Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }
}
