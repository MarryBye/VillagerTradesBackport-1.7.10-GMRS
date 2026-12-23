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
    private static final String CATEGORY_STRUCTURES = "structures";
    private static final String CATEGORY_ENCHANTMENTS = "enchantments";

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
    public static boolean enableBell = true;

    /** Disable every own workstation block when the matching Et Futurum Requiem block is installed. */
    public static boolean disableOwnBlocksWithEtFuturum = true;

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
    /** Let the Bad Omen level decide how many of the waves come; off is 26.4, where only the difficulty counts. */
    public static boolean raidWavesByOmenLevel = true;
    /** Regular waves per difficulty. */
    public static int raidWavesEasy = 3;
    public static int raidWavesNormal = 5;
    public static int raidWavesHard = 7;
    /** Size of every wave in percent of the vanilla composition. */
    public static int raidSizePercent = 100;
    /** Send pillager patrols to players from the sixth day on. */
    public static boolean enablePatrols = true;
    /** Dress raiders for the climate or the attacked village, with the abilities of these clothes. */
    public static boolean enableRaiderStyles = true;
    /** Chance in percent that an ordinary illager killed outside a raid gives Bad Omen; captains always do. */
    public static int illagerBadOmenChance = 10;
    public static String[] badOmenSourceEntities = new String[0];

    // --- Illager structures ---
    public static boolean enableMansions = true;
    /** Average distance between woodland mansions in chunks. */
    public static int mansionSpacing = 80;
    public static boolean enableOutposts = true;
    /** Average distance between pillager outposts in chunks. */
    public static int outpostSpacing = 16;
    /** Pillagers around an outpost at which no further ones spawn. */
    public static int outpostPillagerLimit = 10;

    // --- Totem of Undying ---
    /** Let a totem anywhere in the inventory save the player instead of only one held in a hand. */
    public static boolean totemFromInventory = false;

    // --- Enchantments ---
    public static int quickChargeEnchantmentId = -1;
    public static int multishotEnchantmentId = -1;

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
        enableBell = blockFlag("enableBell", enableBell);
        disableOwnBlocksWithEtFuturum = configuration.getBoolean(
            "disableOwnBlocksWithEtFuturum",
            CATEGORY_BLOCKS,
            disableOwnBlocksWithEtFuturum,
            "Skip registering our own workstation blocks when Et Futurum Requiem provides the same block (requires restart). Skipped blocks disappear from existing worlds.");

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
        raidWavesByOmenLevel = configuration.getBoolean(
            "raidWavesByOmenLevel",
            CATEGORY_RAIDS,
            raidWavesByOmenLevel,
            "Bad Omen I to V brings 20, 40, 60, 80 or 100 percent of the raid waves (rounded up) and the bonus wave comes at level V only. When off, every raid has all waves and the bonus wave from level II on, as in vanilla.");
        raidWavesEasy = wavesOption("raidWavesEasy", raidWavesEasy, "easy");
        raidWavesNormal = wavesOption("raidWavesNormal", raidWavesNormal, "normal");
        raidWavesHard = wavesOption("raidWavesHard", raidWavesHard, "hard");
        raidSizePercent = configuration.getInt(
            "raidSizePercent",
            CATEGORY_RAIDS,
            raidSizePercent,
            25,
            400,
            "Size of every raid wave in percent of the vanilla composition.");
        enablePatrols = configuration.getBoolean(
            "enablePatrols",
            CATEGORY_RAIDS,
            enablePatrols,
            "Send pillager patrols to players in the overworld from the sixth day on.");
        enableRaiderStyles = configuration.getBoolean(
            "enableRaiderStyles",
            CATEGORY_RAIDS,
            enableRaiderStyles,
            "Patrols, outposts, mansions and raids have illagers and ravagers dressed for the biome or the village, with their own abilities. When off, only the vanilla ones appear; spawn eggs always work.");
        illagerBadOmenChance = configuration.getInt(
            "illagerBadOmenChance",
            CATEGORY_RAIDS,
            illagerBadOmenChance,
            0,
            100,
            "Chance in percent that an illager killed outside a raid gives Bad Omen. Captains always give it.");
        badOmenSourceEntities = configuration.getStringList(
            "badOmenSourceEntities",
            CATEGORY_RAIDS,
            badOmenSourceEntities,
            "Additional entity registry names that always grant Bad Omen to the killer.");

        enableMansions = configuration.getBoolean(
            "enableMansions",
            CATEGORY_STRUCTURES,
            enableMansions,
            "Generate woodland mansions in roofed forests.");
        mansionSpacing = configuration.getInt(
            "mansionSpacing",
            CATEGORY_STRUCTURES,
            mansionSpacing,
            30,
            500,
            "Average distance between woodland mansions in chunks.");
        enableOutposts = configuration
            .getBoolean("enableOutposts", CATEGORY_STRUCTURES, enableOutposts, "Generate pillager outposts.");
        outpostSpacing = configuration.getInt(
            "outpostSpacing",
            CATEGORY_STRUCTURES,
            outpostSpacing,
            12,
            500,
            "Average distance between pillager outposts in chunks.");
        outpostPillagerLimit = configuration.getInt(
            "outpostPillagerLimit",
            CATEGORY_STRUCTURES,
            outpostPillagerLimit,
            1,
            70,
            "No more pillagers spawn in an outpost while this many are around it.");
        totemFromInventory = configuration.getBoolean(
            "totemFromInventory",
            CATEGORY_GENERAL,
            totemFromInventory,
            "Let a Totem of Undying work from any inventory slot instead of only from a hand.");
        quickChargeEnchantmentId = enchantmentIdOption("quickChargeEnchantmentId", quickChargeEnchantmentId);
        multishotEnchantmentId = enchantmentIdOption("multishotEnchantmentId", multishotEnchantmentId);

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

    private static int wavesOption(String name, int current, String difficulty) {
        return configuration
            .getInt(name, CATEGORY_RAIDS, current, 1, 7, "Regular raid waves on " + difficulty + " difficulty.");
    }

    private static int enchantmentIdOption(String name, int current) {
        return configuration
            .getInt(name, CATEGORY_ENCHANTMENTS, current, -1, 255, "Enchantment id, or -1 to auto-select a free id.");
    }

    /** Stores automatically selected ids so that they stay the same when the mod set changes. */
    public static void saveAllocatedIds() {
        if (configuration == null) {
            return;
        }
        configuration.get(CATEGORY_POTIONS, "badOmenPotionId", -1)
            .set(badOmenPotionId);
        configuration.get(CATEGORY_POTIONS, "heroOfVillagePotionId", -1)
            .set(heroOfVillagePotionId);
        configuration.get(CATEGORY_ENCHANTMENTS, "quickChargeEnchantmentId", -1)
            .set(quickChargeEnchantmentId);
        configuration.get(CATEGORY_ENCHANTMENTS, "multishotEnchantmentId", -1)
            .set(multishotEnchantmentId);
        if (configuration.hasChanged()) {
            configuration.save();
        }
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
        configuration.get(CATEGORY_BLOCKS, "enableBell", true)
            .set(enableBell);
        configuration.get(CATEGORY_BLOCKS, "disableOwnBlocksWithEtFuturum", true)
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
        configuration.get(CATEGORY_RAIDS, "raidWavesByOmenLevel", true)
            .set(raidWavesByOmenLevel);
        configuration.get(CATEGORY_RAIDS, "raidWavesEasy", 3)
            .set(raidWavesEasy);
        configuration.get(CATEGORY_RAIDS, "raidWavesNormal", 5)
            .set(raidWavesNormal);
        configuration.get(CATEGORY_RAIDS, "raidWavesHard", 7)
            .set(raidWavesHard);
        configuration.get(CATEGORY_RAIDS, "raidSizePercent", 100)
            .set(raidSizePercent);
        configuration.get(CATEGORY_RAIDS, "enablePatrols", true)
            .set(enablePatrols);
        configuration.get(CATEGORY_RAIDS, "enableRaiderStyles", true)
            .set(enableRaiderStyles);
        configuration.get(CATEGORY_RAIDS, "illagerBadOmenChance", 10)
            .set(illagerBadOmenChance);
        configuration.get(CATEGORY_STRUCTURES, "enableMansions", true)
            .set(enableMansions);
        configuration.get(CATEGORY_STRUCTURES, "mansionSpacing", 80)
            .set(mansionSpacing);
        configuration.get(CATEGORY_STRUCTURES, "enableOutposts", true)
            .set(enableOutposts);
        configuration.get(CATEGORY_STRUCTURES, "outpostSpacing", 16)
            .set(outpostSpacing);
        configuration.get(CATEGORY_STRUCTURES, "outpostPillagerLimit", 10)
            .set(outpostPillagerLimit);
        configuration.get(CATEGORY_GENERAL, "totemFromInventory", false)
            .set(totemFromInventory);
        configuration.get(CATEGORY_RAIDS, "badOmenSourceEntities", new String[0])
            .setValues(badOmenSourceEntities != null ? badOmenSourceEntities : new String[0]);
        configuration.get(CATEGORY_POTIONS, "badOmenPotionId", -1)
            .set(badOmenPotionId);
        configuration.get(CATEGORY_POTIONS, "heroOfVillagePotionId", -1)
            .set(heroOfVillagePotionId);
        configuration.get(CATEGORY_ENCHANTMENTS, "quickChargeEnchantmentId", -1)
            .set(quickChargeEnchantmentId);
        configuration.get(CATEGORY_ENCHANTMENTS, "multishotEnchantmentId", -1)
            .set(multishotEnchantmentId);

        configuration.save();
        com.marrybye.villagertradesbackport.common.trade.WorkstationRegistry.rebuild();
    }
}
