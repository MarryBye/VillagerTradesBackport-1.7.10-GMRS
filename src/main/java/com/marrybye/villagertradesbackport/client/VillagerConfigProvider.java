package com.marrybye.villagertradesbackport.client;

import com.marrybye.mbui.api.MbConfigCategory;
import com.marrybye.mbui.api.MbConfigScreenBuilder;
import com.marrybye.mbui.api.MbConfigScreenProvider;
import com.marrybye.mbui.ui.UiIcons;
import com.marrybye.villagertradesbackport.Config;
import com.marrybye.villagertradesbackport.VillagerTradesBackport;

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

        builder.onSave(Config::save);
    }
}
