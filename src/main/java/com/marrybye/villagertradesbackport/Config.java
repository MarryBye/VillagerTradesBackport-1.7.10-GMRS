package com.marrybye.villagertradesbackport;

import java.io.File;
import java.util.EnumMap;
import java.util.Map;

import net.minecraftforge.common.config.Configuration;

import com.marrybye.villagertradesbackport.common.trade.VillagerProfession;

public class Config {

    private static final String CATEGORY_GENERAL = "general";
    private static final String CATEGORY_WORKSTATIONS = "workstations";
    private static final String CATEGORY_BLOCKS = "blocks";
    private static final String CATEGORY_WORKSTATION_BLOCKS = "workstation_blocks";
    private static final String CATEGORY_SKINS = "skins";
    private static final String CATEGORY_REPUTATION = "reputation";
    private static final String CATEGORY_RAIDS = "raids";
    private static final String CATEGORY_POTIONS = "potions";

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

    /** Enable the optional 1.20.2+ Villager Trade Rebalance librarian biome tables. */
    public static boolean enableTradeRebalance = false;

    // --- Own workstation blocks ---
    public static boolean enableLectern = true;
    public static boolean enableGrindstone = true;
    public static boolean enableComposter = true;
    public static boolean enableBlastFurnace = true;
    public static boolean enableSmoker = true;
    public static boolean enableBarrel = true;
    public static boolean enableStonecutter = true;
    public static boolean enableCartographyTable = true;
    public static boolean enableLoom = true;
    public static boolean enableSmithingTable = true;
    public static boolean enableFletchingTable = true;

    /** Disable every own workstation block when the matching Et Futurum Requiem block is installed. */
    public static boolean disableOwnBlocksWithEtFuturum = false;

    /** Per-profession workstation block lists in modid:blockname or modid:blockname@meta format. */
    public static final Map<VillagerProfession, String[]> workstationOverrides = new EnumMap<VillagerProfession, String[]>(
        VillagerProfession.class);

    // --- Skins ---
    public static boolean enableModernVillagerSkins = true;
    public static boolean delegateSkinsToVillageNames = false;

    // --- Reputation ---
    public static boolean enableReputation = true;
    public static boolean enableGossipSharing = true;

    // --- Raids ---
    public static boolean enableRaids = true;
    public static int raidWavesMin = 3;
    public static int raidWavesMax = 7;
    public static int raidEnemiesPerWave = 4;
    public static String[] raidEnemyPool = new String[] { "minecraft:zombie", "minecraft:skeleton",
        "minecraft:spider" };
    public static String[] badOmenSourceEntities = new String[] { "minecraft:zombie" };

    // --- Potions ---
    public static int badOmenPotionId = -1;
    public static int heroOfVillagePotionId = -1;

    private static final Map<VillagerProfession, String[]> DEFAULT_WORKSTATIONS = new EnumMap<VillagerProfession, String[]>(
        VillagerProfession.class);

    static {
        DEFAULT_WORKSTATIONS.put(
            VillagerProfession.ARMORER,
            new String[] { "villagertradesbackport:blast_furnace", "minecraft:furnace", "minecraft:lit_furnace",
                "etfuturum:blast_furnace", "etfuturum:lit_blast_furnace" });
        DEFAULT_WORKSTATIONS.put(
            VillagerProfession.BUTCHER,
            new String[] { "villagertradesbackport:smoker", "etfuturum:smoker", "etfuturum:lit_smoker" });
        DEFAULT_WORKSTATIONS.put(
            VillagerProfession.CARTOGRAPHER,
            new String[] { "villagertradesbackport:cartography_table", "etfuturum:cartography_table" });
        DEFAULT_WORKSTATIONS.put(VillagerProfession.CLERIC, new String[] { "minecraft:brewing_stand" });
        DEFAULT_WORKSTATIONS.put(
            VillagerProfession.FARMER,
            new String[] { "villagertradesbackport:composter", "minecraft:hay_block", "etfuturum:composter" });
        DEFAULT_WORKSTATIONS
            .put(VillagerProfession.FISHERMAN, new String[] { "villagertradesbackport:barrel", "etfuturum:barrel" });
        DEFAULT_WORKSTATIONS.put(
            VillagerProfession.FLETCHER,
            new String[] { "villagertradesbackport:fletching_table", "etfuturum:fletching_table" });
        DEFAULT_WORKSTATIONS.put(VillagerProfession.LEATHERWORKER, new String[] { "minecraft:cauldron" });
        DEFAULT_WORKSTATIONS
            .put(VillagerProfession.LIBRARIAN, new String[] { "villagertradesbackport:lectern", "etfuturum:lectern" });
        DEFAULT_WORKSTATIONS.put(
            VillagerProfession.MASON,
            new String[] { "villagertradesbackport:stonecutter", "etfuturum:stonecutter" });
        DEFAULT_WORKSTATIONS
            .put(VillagerProfession.SHEPHERD, new String[] { "villagertradesbackport:loom", "etfuturum:loom" });
        DEFAULT_WORKSTATIONS.put(
            VillagerProfession.TOOLSMITH,
            new String[] { "villagertradesbackport:smithing_table", "etfuturum:smithing_table" });
        DEFAULT_WORKSTATIONS.put(
            VillagerProfession.WEAPONSMITH,
            new String[] { "villagertradesbackport:grindstone", "etfuturum:grindstone" });
        for (VillagerProfession prof : VillagerProfession.values()) {
            if (prof.isRealProfession()) {
                String[] defaults = DEFAULT_WORKSTATIONS.get(prof);
                workstationOverrides.put(prof, defaults != null ? defaults.clone() : new String[0]);
            }
        }
    }

    public static String[] getDefaultWorkstations(VillagerProfession profession) {
        String[] defaults = DEFAULT_WORKSTATIONS.get(profession);
        return defaults != null ? defaults.clone() : new String[0];
    }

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
        debugLogging = configuration.getBoolean(
            "debugLogging",
            CATEGORY_GENERAL,
            debugLogging,
            "Write diagnostic messages to the log (off by default).");
        enableTradeRebalance = configuration.getBoolean(
            "enableTradeRebalance",
            CATEGORY_GENERAL,
            enableTradeRebalance,
            "Use the Trade Rebalance librarian enchanted book tables split by biome.");

        enableWorkstationClaiming = configuration.getBoolean(
            "enableWorkstationClaiming",
            CATEGORY_WORKSTATIONS,
            enableWorkstationClaiming,
            "Let unemployed villagers claim workstations and lose a profession when the workstation breaks.");
        enableRestocking = configuration.getBoolean(
            "enableRestocking",
            CATEGORY_WORKSTATIONS,
            enableRestocking,
            "Restock trades during work hours.");
        restocksPerDay = configuration.getInt(
            "restocksPerDay",
            CATEGORY_WORKSTATIONS,
            restocksPerDay,
            1,
            10,
            "How many times a villager may restock per in-game day.");

        enableLectern = blockFlag("enableLectern", enableLectern);
        enableGrindstone = blockFlag("enableGrindstone", enableGrindstone);
        enableComposter = blockFlag("enableComposter", enableComposter);
        enableBlastFurnace = blockFlag("enableBlastFurnace", enableBlastFurnace);
        enableSmoker = blockFlag("enableSmoker", enableSmoker);
        enableBarrel = blockFlag("enableBarrel", enableBarrel);
        enableStonecutter = blockFlag("enableStonecutter", enableStonecutter);
        enableCartographyTable = blockFlag("enableCartographyTable", enableCartographyTable);
        enableLoom = blockFlag("enableLoom", enableLoom);
        enableSmithingTable = blockFlag("enableSmithingTable", enableSmithingTable);
        enableFletchingTable = blockFlag("enableFletchingTable", enableFletchingTable);
        disableOwnBlocksWithEtFuturum = configuration.getBoolean(
            "disableOwnBlocksWithEtFuturum",
            CATEGORY_BLOCKS,
            disableOwnBlocksWithEtFuturum,
            "Skip registering our own workstation blocks when Et Futurum Requiem provides the same block.");

        for (VillagerProfession prof : VillagerProfession.values()) {
            if (!prof.isRealProfession()) {
                continue;
            }
            String key = prof.getAssetName();
            String[] defaults = getDefaultWorkstations(prof);
            String[] loaded = configuration.getStringList(
                key,
                CATEGORY_WORKSTATION_BLOCKS,
                defaults,
                "Workstation blocks for " + prof.getTitle()
                    + " in modid:blockname or modid:blockname@meta format. Empty entries are ignored.");
            workstationOverrides.put(prof, loaded != null ? loaded : new String[0]);
        }

        enableModernVillagerSkins = configuration.getBoolean(
            "enableModernVillagerSkins",
            CATEGORY_SKINS,
            enableModernVillagerSkins,
            "Render managed villagers with modern biome, profession and level layers.");
        delegateSkinsToVillageNames = configuration.getBoolean(
            "delegateSkinsToVillageNames",
            CATEGORY_SKINS,
            delegateSkinsToVillageNames,
            "When Village Names is installed, let it render modern villager skins instead of this mod's renderer.");

        enableReputation = configuration.getBoolean(
            "enableReputation",
            CATEGORY_REPUTATION,
            enableReputation,
            "Enable gossip-based discounts, price penalties and zombie villager curing reputation.");
        enableGossipSharing = configuration.getBoolean(
            "enableGossipSharing",
            CATEGORY_REPUTATION,
            enableGossipSharing,
            "Let nearby villagers occasionally share gossip with each other.");

        enableRaids = configuration.getBoolean(
            "enableRaids",
            CATEGORY_RAIDS,
            enableRaids,
            "Enable village raids and the Hero of the Village effect.");
        raidWavesMin = configuration
            .getInt("raidWavesMin", CATEGORY_RAIDS, raidWavesMin, 3, 7, "Minimum raid wave count.");
        raidWavesMax = configuration
            .getInt("raidWavesMax", CATEGORY_RAIDS, raidWavesMax, 3, 7, "Maximum raid wave count.");
        if (raidWavesMax < raidWavesMin) {
            raidWavesMax = raidWavesMin;
        }
        raidEnemiesPerWave = configuration
            .getInt("raidEnemiesPerWave", CATEGORY_RAIDS, raidEnemiesPerWave, 1, 20, "Raiders spawned per wave.");
        raidEnemyPool = configuration.getStringList(
            "raidEnemyPool",
            CATEGORY_RAIDS,
            raidEnemyPool,
            "Entity registry names used as raid wave enemies; modded raiders are supported.");
        badOmenSourceEntities = configuration.getStringList(
            "badOmenSourceEntities",
            CATEGORY_RAIDS,
            badOmenSourceEntities,
            "Entity registry names that grant Bad Omen to the killer.");

        badOmenPotionId = configuration.getInt(
            "badOmenPotionId",
            CATEGORY_POTIONS,
            badOmenPotionId,
            -1,
            127,
            "Potion id for Bad Omen, or -1 to auto-select a free id.");
        heroOfVillagePotionId = configuration.getInt(
            "heroOfVillagePotionId",
            CATEGORY_POTIONS,
            heroOfVillagePotionId,
            -1,
            127,
            "Potion id for Hero of the Village, or -1 to auto-select a free id.");

        if (configuration.hasChanged()) {
            configuration.save();
        }
    }

    private static boolean blockFlag(String name, boolean current) {
        return configuration.getBoolean(
            name,
            CATEGORY_BLOCKS,
            current,
            "Register the " + name.replace("enable", "") + " workstation block.");
    }

    public static void save() {
        if (configuration == null) {
            return;
        }
        configuration.get(CATEGORY_GENERAL, "enableTrading", true)
            .set(enableTrading);
        configuration.get(CATEGORY_GENERAL, "enableLeveling", true)
            .set(enableLeveling);
        configuration.get(CATEGORY_GENERAL, "enablePlayerXp", true)
            .set(enablePlayerXp);
        configuration.get(CATEGORY_GENERAL, "debugLogging", false)
            .set(debugLogging);
        configuration.get(CATEGORY_GENERAL, "enableTradeRebalance", false)
            .set(enableTradeRebalance);

        configuration.get(CATEGORY_WORKSTATIONS, "enableWorkstationClaiming", true)
            .set(enableWorkstationClaiming);
        configuration.get(CATEGORY_WORKSTATIONS, "enableRestocking", true)
            .set(enableRestocking);
        configuration.get(CATEGORY_WORKSTATIONS, "restocksPerDay", 2)
            .set(restocksPerDay);

        configuration.get(CATEGORY_BLOCKS, "enableLectern", true)
            .set(enableLectern);
        configuration.get(CATEGORY_BLOCKS, "enableGrindstone", true)
            .set(enableGrindstone);
        configuration.get(CATEGORY_BLOCKS, "enableComposter", true)
            .set(enableComposter);
        configuration.get(CATEGORY_BLOCKS, "enableBlastFurnace", true)
            .set(enableBlastFurnace);
        configuration.get(CATEGORY_BLOCKS, "enableSmoker", true)
            .set(enableSmoker);
        configuration.get(CATEGORY_BLOCKS, "enableBarrel", true)
            .set(enableBarrel);
        configuration.get(CATEGORY_BLOCKS, "enableStonecutter", true)
            .set(enableStonecutter);
        configuration.get(CATEGORY_BLOCKS, "enableCartographyTable", true)
            .set(enableCartographyTable);
        configuration.get(CATEGORY_BLOCKS, "enableLoom", true)
            .set(enableLoom);
        configuration.get(CATEGORY_BLOCKS, "enableSmithingTable", true)
            .set(enableSmithingTable);
        configuration.get(CATEGORY_BLOCKS, "enableFletchingTable", true)
            .set(enableFletchingTable);
        configuration.get(CATEGORY_BLOCKS, "disableOwnBlocksWithEtFuturum", false)
            .set(disableOwnBlocksWithEtFuturum);

        for (VillagerProfession prof : VillagerProfession.values()) {
            if (!prof.isRealProfession()) {
                continue;
            }
            String key = prof.getAssetName();
            String[] defaults = getDefaultWorkstations(prof);
            String[] values = workstationOverrides.get(prof);
            if (values == null) {
                values = defaults;
            }
            configuration.get(CATEGORY_WORKSTATION_BLOCKS, key, defaults)
                .setValues(values);
        }

        configuration.get(CATEGORY_SKINS, "enableModernVillagerSkins", true)
            .set(enableModernVillagerSkins);
        configuration.get(CATEGORY_SKINS, "delegateSkinsToVillageNames", false)
            .set(delegateSkinsToVillageNames);
        configuration.get(CATEGORY_REPUTATION, "enableReputation", true)
            .set(enableReputation);
        configuration.get(CATEGORY_REPUTATION, "enableGossipSharing", true)
            .set(enableGossipSharing);

        configuration.get(CATEGORY_RAIDS, "enableRaids", true)
            .set(enableRaids);
        configuration.get(CATEGORY_RAIDS, "raidWavesMin", 3)
            .set(raidWavesMin);
        configuration.get(CATEGORY_RAIDS, "raidWavesMax", 7)
            .set(raidWavesMax);
        configuration.get(CATEGORY_RAIDS, "raidEnemiesPerWave", 4)
            .set(raidEnemiesPerWave);
        configuration
            .get(
                CATEGORY_RAIDS,
                "raidEnemyPool",
                new String[] { "minecraft:zombie", "minecraft:skeleton", "minecraft:spider" })
            .setValues(raidEnemyPool != null ? raidEnemyPool : new String[0]);
        configuration.get(CATEGORY_RAIDS, "badOmenSourceEntities", new String[] { "minecraft:zombie" })
            .setValues(badOmenSourceEntities != null ? badOmenSourceEntities : new String[0]);
        configuration.get(CATEGORY_POTIONS, "badOmenPotionId", -1)
            .set(badOmenPotionId);
        configuration.get(CATEGORY_POTIONS, "heroOfVillagePotionId", -1)
            .set(heroOfVillagePotionId);

        configuration.save();
        com.marrybye.villagertradesbackport.common.trade.WorkstationRegistry.rebuild();
    }
}
