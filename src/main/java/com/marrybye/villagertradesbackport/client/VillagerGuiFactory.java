package com.marrybye.villagertradesbackport.client;

import com.marrybye.mbui.client.MbUiFactory;
import com.marrybye.villagertradesbackport.VillagerTradesBackport;

public class VillagerGuiFactory extends MbUiFactory {

    public VillagerGuiFactory() {
        super(VillagerTradesBackport.MODID, VillagerConfigScreen.class);
    }
}
