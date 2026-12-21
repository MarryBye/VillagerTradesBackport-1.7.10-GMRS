package com.marrybye.villagertradesbackport;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.villagertradesbackport.common.block.ModBlocks;
import com.marrybye.villagertradesbackport.common.compat.VillageNamesCompat;
import com.marrybye.villagertradesbackport.common.event.VillagerEventHandler;
import com.marrybye.villagertradesbackport.common.inventory.ModGuiHandler;
import com.marrybye.villagertradesbackport.common.network.ModNetwork;
import com.marrybye.villagertradesbackport.common.network.PacketSyncTradeState;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.NetworkRegistry;

public class CommonProxy {

    public void preInit(FMLPreInitializationEvent event) {
        Config.synchronizeConfiguration(event.getSuggestedConfigurationFile());
        com.marrybye.villagertradesbackport.common.potion.ModPotions.init();
        ModNetwork.init();
        ModBlocks.init();

        VillagerTradesBackport.debug(
            "Configuration loaded from {} (trading={}, leveling={}, playerXp={}, workstations={}, restocking={}, "
                + "restocksPerDay={}, debugLogging={})",
            event.getSuggestedConfigurationFile(),
            Config.enableTrading,
            Config.enableLeveling,
            Config.enablePlayerXp,
            Config.enableWorkstationClaiming,
            Config.enableRestocking,
            Config.restocksPerDay,
            Config.debugLogging);
        VillagerTradesBackport.LOG.info("Villager Trades Backport " + Tags.VERSION);
    }

    public void init(FMLInitializationEvent event) {
        NetworkRegistry.INSTANCE.registerGuiHandler(VillagerTradesBackport.instance, new ModGuiHandler());
        VillagerEventHandler handler = new VillagerEventHandler();
        MinecraftForge.EVENT_BUS.register(handler);
        cpw.mods.fml.common.FMLCommonHandler.instance()
            .bus()
            .register(handler);
    }

    public void postInit(FMLPostInitializationEvent event) {
        com.marrybye.villagertradesbackport.common.compat.ModCompatItems.postInit();
        com.marrybye.villagertradesbackport.common.trade.ProfessionTrades.warmUp();
        com.marrybye.villagertradesbackport.common.block.TileEntityMachineFurnace.initRecipeCache();
        com.marrybye.villagertradesbackport.common.trade.StonecutterRecipes.init();
        com.marrybye.villagertradesbackport.common.trade.WorkstationRegistry.rebuild();
        VillageNamesCompat.init();
    }

    /** Client-only packet handler hook; no-op on the dedicated server. */
    public void handleSyncTradeState(PacketSyncTradeState message) {}

    /** Client-only villager state packet hook; no-op on the dedicated server. */
    public void handleSyncVillagerData(
        com.marrybye.villagertradesbackport.common.network.PacketSyncVillagerData message) {}

    /** Client-only raid bar packet hook; no-op on the dedicated server. */
    public void handleSyncRaidBar(com.marrybye.villagertradesbackport.common.network.PacketSyncRaidBar message) {}

    /** Client-only GUI factory hook; returns null on the dedicated server. */
    public Object createClientGui(int id, EntityPlayer player, World world, int x, int y, int z) {
        return null;
    }
}
