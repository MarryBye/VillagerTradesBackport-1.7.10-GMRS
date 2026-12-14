package com.marrybye.villagertradesbackport;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

public class Config {

    private static final String CATEGORY_GENERAL = "general";

    public static Configuration configuration;

    /** Master switch for the modern trading system. When false, villagers keep vanilla trades. */
    public static boolean enableTrading = true;

    /** Level villagers up from trade XP and unlock new tiers. */
    public static boolean enableLeveling = true;

    /** Spawn player experience orbs when a trade is used. */
    public static boolean enablePlayerXp = true;

    /** Let unemployed villagers claim workstations and lose a profession when the workstation breaks. */
    public static boolean enableWorkstationClaiming = true;

    /** Restock trades during work hours. */
    public static boolean enableRestocking = true;

    /** How many times a villager may restock per in-game day. */
    public static int restocksPerDay = 2;

    /** Write diagnostic messages to the log (off by default). */
    public static boolean debugLogging = false;

    public static void synchronizeConfiguration(File configFile) {
        configuration = new Configuration(configFile);
        configuration.load();

        enableTrading = configuration.getBoolean(
            "enableTrading",
            CATEGORY_GENERAL,
            enableTrading,
            "Master switch for the modern trading system. When false, villagers keep vanilla trades.");

        enableLeveling = configuration.getBoolean(
            "enableLeveling",
            CATEGORY_GENERAL,
            enableLeveling,
            "Level villagers up from trade XP and unlock new tiers.");

        enablePlayerXp = configuration.getBoolean(
            "enablePlayerXp",
            CATEGORY_GENERAL,
            enablePlayerXp,
            "Spawn player experience orbs when a trade is used.");

        enableWorkstationClaiming = configuration.getBoolean(
            "enableWorkstationClaiming",
            CATEGORY_GENERAL,
            enableWorkstationClaiming,
            "Let unemployed villagers claim workstations and lose a profession when the workstation breaks.");

        enableRestocking = configuration
            .getBoolean("enableRestocking", CATEGORY_GENERAL, enableRestocking, "Restock trades during work hours.");

        restocksPerDay = configuration.getInt(
            "restocksPerDay",
            CATEGORY_GENERAL,
            restocksPerDay,
            1,
            10,
            "How many times a villager may restock per in-game day.");

        debugLogging = configuration.getBoolean(
            "debugLogging",
            CATEGORY_GENERAL,
            debugLogging,
            "Write diagnostic messages to the log (off by default).");

        if (configuration.hasChanged()) {
            configuration.save();
        }
    }

    public static void save() {
        if (configuration == null) {
            return;
        }

        configuration.get(CATEGORY_GENERAL, "enableTrading", true, "Master switch for the modern trading system.")
            .set(enableTrading);
        configuration.get(CATEGORY_GENERAL, "enableLeveling", true, "Level villagers up from trade XP.")
            .set(enableLeveling);
        configuration.get(CATEGORY_GENERAL, "enablePlayerXp", true, "Spawn player experience orbs on trade use.")
            .set(enablePlayerXp);
        configuration.get(CATEGORY_GENERAL, "enableWorkstationClaiming", true, "Let villagers claim workstations.")
            .set(enableWorkstationClaiming);
        configuration.get(CATEGORY_GENERAL, "enableRestocking", true, "Restock trades during work hours.")
            .set(enableRestocking);
        configuration.get(CATEGORY_GENERAL, "restocksPerDay", 2, "Restocks per in-game day.")
            .set(restocksPerDay);
        configuration.get(CATEGORY_GENERAL, "debugLogging", false, "Write diagnostic messages to the log.")
            .set(debugLogging);

        configuration.save();
    }
}
