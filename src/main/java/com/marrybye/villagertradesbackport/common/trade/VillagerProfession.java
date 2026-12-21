package com.marrybye.villagertradesbackport.common.trade;

import cpw.mods.fml.common.Loader;

public enum VillagerProfession {

    ARMORER("Armorer", 3, 1, "armorer"),
    BUTCHER("Butcher", 4, 1, "butcher"),
    CARTOGRAPHER("Cartographer", 1, 2, "cartographer"),
    CLERIC("Cleric", 2, 1, "cleric"),
    FARMER("Farmer", 0, 1, "farmer"),
    FISHERMAN("Fisherman", 0, 2, "fisherman"),
    FLETCHER("Fletcher", 0, 4, "fletcher"),
    LEATHERWORKER("Leatherworker", 4, 2, "leatherworker"),
    LIBRARIAN("Librarian", 1, 1, "librarian"),
    MASON("Mason", 3, 4, "mason"),
    SHEPHERD("Shepherd", 0, 3, "shepherd"),
    TOOLSMITH("Toolsmith", 3, 3, "toolsmith"),
    WEAPONSMITH("Weaponsmith", 3, 2, "weaponsmith"),
    NITWIT("Nitwit", 5, 1, "nitwit"),
    NONE("Unemployed", 0, 0, "unemployed");

    private final String title;
    private final int vanillaProfession;
    private final int careerId;
    private final String assetName;

    private static final boolean VILLAGE_NAMES_LOADED = Loader.isModLoaded("VillageNames");

    VillagerProfession(String title, int vanillaProfession, int careerId, String assetName) {
        this.title = title;
        this.vanillaProfession = vanillaProfession;
        this.careerId = careerId;
        this.assetName = assetName;
    }

    public String getTitle() {
        return this.title;
    }

    public String getAssetName() {
        return this.assetName;
    }

    /** Vanilla 1.7.10 profession ID that is safe to store in EntityVillager's profession data watcher. */
    public int getVanillaProfession() {
        if (this == NITWIT) {
            return VILLAGE_NAMES_LOADED ? 5 : 3;
        }
        return this.vanillaProfession;
    }

    public int getCareerId() {
        return this.careerId;
    }

    public boolean isRealProfession() {
        return this != NITWIT && this != NONE;
    }

    public static VillagerProfession fromName(String name) {
        if (name != null) {
            for (VillagerProfession profession : values()) {
                if (profession.name()
                    .equalsIgnoreCase(name)) {
                    return profession;
                }
            }
        }
        return NONE;
    }

    /** Legacy 1.7.10 profession 0..4 mapping used when migrating existing villagers. */
    public static VillagerProfession fromVanillaProfession(int profession) {
        switch (profession) {
            case 0:
                return FARMER;
            case 1:
                return LIBRARIAN;
            case 2:
                return CLERIC;
            case 3:
                return WEAPONSMITH;
            case 4:
                return BUTCHER;
            default:
                return NONE;
        }
    }
}
