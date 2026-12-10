package com.marrybye.villagertradesbackport.client;

import com.marrybye.configui.api.ConfigCategory;
import com.marrybye.configui.api.ConfigScreenBuilder;
import com.marrybye.configui.api.ConfigScreenProvider;
import com.marrybye.villagertradesbackport.Config;
import com.marrybye.villagertradesbackport.VillagerTradesBackport;

public class VillagerConfigProvider implements ConfigScreenProvider {

    @Override
    public String getModId() {
        return VillagerTradesBackport.MODID;
    }

    @Override
    public String getTitleKey() {
        return "config.villagertradesbackport.title";
    }

    @Override
    public void build(ConfigScreenBuilder builder) {
        ConfigCategory general = builder.category("general", "config.villagertradesbackport.category.general");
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

        ConfigCategory workstations = builder
            .category("workstations", "config.villagertradesbackport.category.workstations");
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
        builder.onReset(Config::save);
    }
}
