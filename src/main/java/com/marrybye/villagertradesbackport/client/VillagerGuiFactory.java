package com.marrybye.villagertradesbackport.client;

import com.marrybye.configui.client.ConfigUiFactory;
import com.marrybye.villagertradesbackport.VillagerTradesBackport;

public class VillagerGuiFactory extends ConfigUiFactory {

    public VillagerGuiFactory() {
        super(VillagerTradesBackport.MODID, VillagerConfigScreen.class);
    }
}
