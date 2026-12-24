package com.marrybye.villagertradesbackport.client;

import net.minecraft.util.StatCollector;

import com.marrybye.mbui.api.MbConfigCategory;
import com.marrybye.mbui.api.MbConfigScreenBuilder;
import com.marrybye.mbui.api.MbConfigScreenProvider;
import com.marrybye.mbui.ui.UiIcons;
import com.marrybye.villagertradesbackport.Config;
import com.marrybye.villagertradesbackport.VillagerTradesBackport;
import com.marrybye.villagertradesbackport.api.VillagerProfession;

public class VillagerConfigProvider implements MbConfigScreenProvider {

    @Override
    public String getModId() {
        return VillagerTradesBackport.MODID;
    }

    @Override
    public String getTitleKey() {
        return "config.villagertradesbackport.title";
    }

    @Override
    public void build(MbConfigScreenBuilder builder) {
        MbConfigCategory general = builder
            .category("general", "config.villagertradesbackport.category.general", UiIcons.EMERALD);
        builder.bool(
            general,
            "config.villagertradesbackport.enableTrading",
            "config.villagertradesbackport.enableTrading.tooltip",
            () -> Config.enableTrading,
            value -> Config.enableTrading = value,
            true);
        builder.bool(
            general,
            "config.villagertradesbackport.enableLeveling",
            "config.villagertradesbackport.enableLeveling.tooltip",
            () -> Config.enableLeveling,
            value -> Config.enableLeveling = value,
            true);
        builder.bool(
            general,
            "config.villagertradesbackport.enablePlayerXp",
            "config.villagertradesbackport.enablePlayerXp.tooltip",
            () -> Config.enablePlayerXp,
            value -> Config.enablePlayerXp = value,
            true);
        builder.bool(
            general,
            "config.villagertradesbackport.enableTradeRebalance",
            "config.villagertradesbackport.enableTradeRebalance.tooltip",
            () -> Config.enableTradeRebalance,
            value -> Config.enableTradeRebalance = value,
            false);
        builder.bool(
            general,
            "config.villagertradesbackport.totemFromInventory",
            "config.villagertradesbackport.totemFromInventory.tooltip",
            () -> Config.totemFromInventory,
            value -> Config.totemFromInventory = value,
            false);
        builder.bool(
            general,
            "config.villagertradesbackport.debugLogging",
            "config.villagertradesbackport.debugLogging.tooltip",
            () -> Config.debugLogging,
            value -> Config.debugLogging = value,
            false);

        MbConfigCategory workstations = builder
            .category("workstations", "config.villagertradesbackport.category.workstations", UiIcons.CRAFTING_TABLE);
        builder.bool(
            workstations,
            "config.villagertradesbackport.enableWorkstationClaiming",
            "config.villagertradesbackport.enableWorkstationClaiming.tooltip",
            () -> Config.enableWorkstationClaiming,
            value -> Config.enableWorkstationClaiming = value,
            true);
        builder.bool(
            workstations,
            "config.villagertradesbackport.enableRestocking",
            "config.villagertradesbackport.enableRestocking.tooltip",
            () -> Config.enableRestocking,
            value -> Config.enableRestocking = value,
            true);
        builder.integer(
            workstations,
            "config.villagertradesbackport.restocksPerDay",
            "config.villagertradesbackport.restocksPerDay.tooltip",
            () -> Config.restocksPerDay,
            value -> Config.restocksPerDay = value,
            2,
            1,
            10);

        MbConfigCategory blocks = builder
            .category(workstations, "blocks", "config.villagertradesbackport.category.blocks", UiIcons.CRAFTING_TABLE);
        blockFlag(
            builder,
            blocks,
            "enableLectern",
            "config.villagertradesbackport.block.lectern",
            () -> Config.enableLectern,
            v -> Config.enableLectern = v);
        blockFlag(
            builder,
            blocks,
            "enableGrindstone",
            "config.villagertradesbackport.block.grindstone",
            () -> Config.enableGrindstone,
            v -> Config.enableGrindstone = v);
        blockFlag(
            builder,
            blocks,
            "enableComposter",
            "config.villagertradesbackport.block.composter",
            () -> Config.enableComposter,
            v -> Config.enableComposter = v);
        blockFlag(
            builder,
            blocks,
            "enableBlastFurnace",
            "config.villagertradesbackport.block.blast_furnace",
            () -> Config.enableBlastFurnace,
            v -> Config.enableBlastFurnace = v);
        blockFlag(
            builder,
            blocks,
            "enableSmoker",
            "config.villagertradesbackport.block.smoker",
            () -> Config.enableSmoker,
            v -> Config.enableSmoker = v);
        blockFlag(
            builder,
            blocks,
            "enableBarrel",
            "config.villagertradesbackport.block.barrel",
            () -> Config.enableBarrel,
            v -> Config.enableBarrel = v);
        blockFlag(
            builder,
            blocks,
            "enableStonecutter",
            "config.villagertradesbackport.block.stonecutter",
            () -> Config.enableStonecutter,
            v -> Config.enableStonecutter = v);
        blockFlag(
            builder,
            blocks,
            "enableCartographyTable",
            "config.villagertradesbackport.block.cartography_table",
            () -> Config.enableCartographyTable,
            v -> Config.enableCartographyTable = v);
        blockFlag(
            builder,
            blocks,
            "enableLoom",
            "config.villagertradesbackport.block.loom",
            () -> Config.enableLoom,
            v -> Config.enableLoom = v);
        blockFlag(
            builder,
            blocks,
            "enableSmithingTable",
            "config.villagertradesbackport.block.smithing_table",
            () -> Config.enableSmithingTable,
            v -> Config.enableSmithingTable = v);
        blockFlag(
            builder,
            blocks,
            "enableFletchingTable",
            "config.villagertradesbackport.block.fletching_table",
            () -> Config.enableFletchingTable,
            v -> Config.enableFletchingTable = v);
        blockFlag(
            builder,
            blocks,
            "enableBell",
            "config.villagertradesbackport.block.bell",
            () -> Config.enableBell,
            v -> Config.enableBell = v);
        blockFlag(
            builder,
            blocks,
            "enableModernBlocks",
            "config.villagertradesbackport.block.modern_blocks",
            () -> Config.enableModernBlocks,
            v -> Config.enableModernBlocks = v);
        builder.bool(
            blocks,
            "config.villagertradesbackport.disableOwnBlocksWithEtFuturum",
            "config.villagertradesbackport.disableOwnBlocksWithEtFuturum.tooltip",
            () -> Config.disableOwnBlocksWithEtFuturum,
            value -> Config.disableOwnBlocksWithEtFuturum = value,
            true);

        MbConfigCategory overrides = builder.category(
            workstations,
            "workstation_blocks",
            "config.villagertradesbackport.category.workstation_blocks",
            UiIcons.BOOK);
        for (VillagerProfession profession : VillagerProfession.values()) {
            if (!profession.isRealProfession()) {
                continue;
            }
            String key = profession.getAssetName();
            String label = "config.villagertradesbackport.workstation." + key;
            if (!StatCollector.canTranslate(label)) {
                label = ProfessionNames.get(profession);
            }
            String tooltip = "config.villagertradesbackport.workstation.tooltip";
            String defaultValue = joinCsv(profession.getDefaultWorkstations());
            builder.string(overrides, label, tooltip, joinedEntry(profession), value -> {
                String[] split = splitCsv(value);
                Config.workstationOverrides.put(profession, split);
            }, defaultValue);
        }

        MbConfigCategory skins = builder
            .category("skins", "config.villagertradesbackport.category.skins", UiIcons.VISIBILITY);
        builder.bool(
            skins,
            "config.villagertradesbackport.enableModernVillagerSkins",
            "config.villagertradesbackport.enableModernVillagerSkins.tooltip",
            () -> Config.enableModernVillagerSkins,
            value -> Config.enableModernVillagerSkins = value,
            true);

        MbConfigCategory reputation = builder
            .category("reputation", "config.villagertradesbackport.category.reputation", UiIcons.STAR);
        builder.bool(
            reputation,
            "config.villagertradesbackport.enableReputation",
            "config.villagertradesbackport.enableReputation.tooltip",
            () -> Config.enableReputation,
            value -> Config.enableReputation = value,
            true);
        builder.bool(
            reputation,
            "config.villagertradesbackport.enableGossipSharing",
            "config.villagertradesbackport.enableGossipSharing.tooltip",
            () -> Config.enableGossipSharing,
            value -> Config.enableGossipSharing = value,
            true);

        MbConfigCategory raids = builder
            .category("raids", "config.villagertradesbackport.category.raids", UiIcons.DIAMOND_SWORD);
        builder.bool(
            raids,
            "config.villagertradesbackport.enableRaids",
            "config.villagertradesbackport.enableRaids.tooltip",
            () -> Config.enableRaids,
            value -> Config.enableRaids = value,
            true);
        builder.bool(
            raids,
            "config.villagertradesbackport.raidWavesByOmenLevel",
            "config.villagertradesbackport.raidWavesByOmenLevel.tooltip",
            () -> Config.raidWavesByOmenLevel,
            value -> Config.raidWavesByOmenLevel = value,
            true);
        builder.integer(
            raids,
            "config.villagertradesbackport.raidWavesEasy",
            "config.villagertradesbackport.raidWavesEasy.tooltip",
            () -> Config.raidWavesEasy,
            value -> Config.raidWavesEasy = value,
            3,
            1,
            7);
        builder.integer(
            raids,
            "config.villagertradesbackport.raidWavesNormal",
            "config.villagertradesbackport.raidWavesNormal.tooltip",
            () -> Config.raidWavesNormal,
            value -> Config.raidWavesNormal = value,
            5,
            1,
            7);
        builder.integer(
            raids,
            "config.villagertradesbackport.raidWavesHard",
            "config.villagertradesbackport.raidWavesHard.tooltip",
            () -> Config.raidWavesHard,
            value -> Config.raidWavesHard = value,
            7,
            1,
            7);
        builder.integer(
            raids,
            "config.villagertradesbackport.raidSizePercent",
            "config.villagertradesbackport.raidSizePercent.tooltip",
            () -> Config.raidSizePercent,
            value -> Config.raidSizePercent = value,
            100,
            25,
            400);
        builder.bool(
            raids,
            "config.villagertradesbackport.enablePatrols",
            "config.villagertradesbackport.enablePatrols.tooltip",
            () -> Config.enablePatrols,
            value -> Config.enablePatrols = value,
            true);
        builder.bool(
            raids,
            "config.villagertradesbackport.enableRaiderStyles",
            "config.villagertradesbackport.enableRaiderStyles.tooltip",
            () -> Config.enableRaiderStyles,
            value -> Config.enableRaiderStyles = value,
            true);
        builder.integer(
            raids,
            "config.villagertradesbackport.illagerBadOmenChance",
            "config.villagertradesbackport.illagerBadOmenChance.tooltip",
            () -> Config.illagerBadOmenChance,
            value -> Config.illagerBadOmenChance = value,
            10,
            0,
            100);
        builder.string(
            raids,
            "config.villagertradesbackport.badOmenSourceEntities",
            "config.villagertradesbackport.badOmenSourceEntities.tooltip",
            () -> joinCsv(Config.badOmenSourceEntities),
            value -> Config.badOmenSourceEntities = splitCsv(value),
            "");

        MbConfigCategory structures = builder
            .category("structures", "config.villagertradesbackport.category.structures", UiIcons.MAP);
        builder.bool(
            structures,
            "config.villagertradesbackport.enableModernVillages",
            "config.villagertradesbackport.enableModernVillages.tooltip",
            () -> Config.enableModernVillages,
            value -> Config.enableModernVillages = value,
            true);
        builder.bool(
            structures,
            "config.villagertradesbackport.enableLegacyBuildings",
            "config.villagertradesbackport.enableLegacyBuildings.tooltip",
            () -> Config.enableLegacyBuildings,
            value -> Config.enableLegacyBuildings = value,
            true);
        builder.bool(
            structures,
            "config.villagertradesbackport.enableMansions",
            "config.villagertradesbackport.enableMansions.tooltip",
            () -> Config.enableMansions,
            value -> Config.enableMansions = value,
            true);
        builder.integer(
            structures,
            "config.villagertradesbackport.mansionSpacing",
            "config.villagertradesbackport.mansionSpacing.tooltip",
            () -> Config.mansionSpacing,
            value -> Config.mansionSpacing = value,
            80,
            30,
            500);
        builder.bool(
            structures,
            "config.villagertradesbackport.enableOutposts",
            "config.villagertradesbackport.enableOutposts.tooltip",
            () -> Config.enableOutposts,
            value -> Config.enableOutposts = value,
            true);
        builder.integer(
            structures,
            "config.villagertradesbackport.outpostSpacing",
            "config.villagertradesbackport.outpostSpacing.tooltip",
            () -> Config.outpostSpacing,
            value -> Config.outpostSpacing = value,
            16,
            12,
            500);
        builder.integer(
            structures,
            "config.villagertradesbackport.outpostPillagerLimit",
            "config.villagertradesbackport.outpostPillagerLimit.tooltip",
            () -> Config.outpostPillagerLimit,
            value -> Config.outpostPillagerLimit = value,
            10,
            1,
            70);

        MbConfigCategory potions = builder
            .category("potions", "config.villagertradesbackport.category.potions", UiIcons.NETHER_WART);
        builder.integer(
            potions,
            "config.villagertradesbackport.badOmenPotionId",
            "config.villagertradesbackport.badOmenPotionId.tooltip",
            () -> Config.badOmenPotionId,
            value -> Config.badOmenPotionId = value,
            -1,
            -1,
            127);
        builder.integer(
            potions,
            "config.villagertradesbackport.heroOfVillagePotionId",
            "config.villagertradesbackport.heroOfVillagePotionId.tooltip",
            () -> Config.heroOfVillagePotionId,
            value -> Config.heroOfVillagePotionId = value,
            -1,
            -1,
            127);

        MbConfigCategory enchantments = builder
            .category("enchantments", "config.villagertradesbackport.category.enchantments", UiIcons.BOOK_ENCHANTED);
        builder.integer(
            enchantments,
            "config.villagertradesbackport.quickChargeEnchantmentId",
            "config.villagertradesbackport.quickChargeEnchantmentId.tooltip",
            () -> Config.quickChargeEnchantmentId,
            value -> Config.quickChargeEnchantmentId = value,
            -1,
            -1,
            255);
        builder.integer(
            enchantments,
            "config.villagertradesbackport.multishotEnchantmentId",
            "config.villagertradesbackport.multishotEnchantmentId.tooltip",
            () -> Config.multishotEnchantmentId,
            value -> Config.multishotEnchantmentId = value,
            -1,
            -1,
            255);

        builder.onSave(Config::save);
    }

    private static void blockFlag(MbConfigScreenBuilder builder, MbConfigCategory category, String id, String labelKey,
        java.util.function.Supplier<Boolean> getter, java.util.function.Consumer<Boolean> setter) {
        builder.bool(category, labelKey, labelKey + ".tooltip", getter, setter, true);
    }

    private static java.util.function.Supplier<String> joinedEntry(VillagerProfession profession) {
        return () -> {
            String[] values = Config.workstationOverrides.get(profession);
            if (values == null) {
                values = profession.getDefaultWorkstations();
            }
            return joinCsv(values);
        };
    }

    private static String joinCsv(String[] values) {
        if (values == null || values.length == 0) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < values.length; ++i) {
            String entry = values[i] == null ? "" : values[i].trim();
            if (entry.isEmpty()) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append(',');
            }
            builder.append(entry);
        }
        return builder.toString();
    }

    private static String[] splitCsv(String value) {
        if (value == null || value.trim()
            .isEmpty()) {
            return new String[0];
        }
        String[] parts = value.split(",");
        java.util.List<String> result = new java.util.ArrayList<String>();
        for (String part : parts) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return result.toArray(new String[result.size()]);
    }
}
