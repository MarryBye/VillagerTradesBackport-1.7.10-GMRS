package com.marrybye.villagertradesbackport;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.mbui.api.MbUiRegistry;
import com.marrybye.villagertradesbackport.client.ClientGuiEventHandler;
import com.marrybye.villagertradesbackport.client.VillagerConfigProvider;
import com.marrybye.villagertradesbackport.client.gui.GuiGrindstone;
import com.marrybye.villagertradesbackport.client.renderer.ItemRenderGrindstone;
import com.marrybye.villagertradesbackport.client.renderer.ItemRenderLectern;
import com.marrybye.villagertradesbackport.client.renderer.TileEntityGrindstoneRenderer;
import com.marrybye.villagertradesbackport.client.renderer.TileEntityLecternRenderer;
import com.marrybye.villagertradesbackport.common.block.ModBlocks;
import com.marrybye.villagertradesbackport.common.block.TileEntityGrindstone;
import com.marrybye.villagertradesbackport.common.block.TileEntityLectern;
import com.marrybye.villagertradesbackport.common.container.ContainerVillager;
import com.marrybye.villagertradesbackport.common.inventory.ModGuiHandler;
import com.marrybye.villagertradesbackport.common.network.PacketSyncTradeState;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(new VillagerConfigProvider());
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        MinecraftForge.EVENT_BUS.register(new ClientGuiEventHandler());
        MinecraftForge.EVENT_BUS.register(new com.marrybye.villagertradesbackport.client.gui.GuiRaidBarOverlay());
        MinecraftForge.EVENT_BUS.register(new com.marrybye.villagertradesbackport.client.gui.GuiPotionOverlay());

        // Register Lectern TESR and 3D item renderer only when the block is enabled.
        if (ModBlocks.lectern != null) {
            TileEntityLecternRenderer lecternRenderer = new TileEntityLecternRenderer();
            ClientRegistry.bindTileEntitySpecialRenderer(TileEntityLectern.class, lecternRenderer);
            Item lecternItem = Item.getItemFromBlock(ModBlocks.lectern);
            if (lecternItem != null) {
                MinecraftForgeClient.registerItemRenderer(lecternItem, new ItemRenderLectern(lecternRenderer));
            }
        }

        // Register Grindstone TESR and 3D item renderer only when the block is enabled.
        if (ModBlocks.grindstone != null) {
            TileEntityGrindstoneRenderer grindstoneRenderer = new TileEntityGrindstoneRenderer();
            ClientRegistry.bindTileEntitySpecialRenderer(TileEntityGrindstone.class, grindstoneRenderer);
            Item grindstoneItem = Item.getItemFromBlock(ModBlocks.grindstone);
            if (grindstoneItem != null) {
                MinecraftForgeClient.registerItemRenderer(grindstoneItem, new ItemRenderGrindstone(grindstoneRenderer));
            }
        }

        // Composter and stonecutter use 26.4 cuboid models rendered by simple block render handlers.
        if (ModBlocks.composter != null) {
            com.marrybye.villagertradesbackport.common.block.BlockComposter.renderId = cpw.mods.fml.client.registry.RenderingRegistry
                .getNextAvailableRenderId();
            cpw.mods.fml.client.registry.RenderingRegistry
                .registerBlockHandler(new com.marrybye.villagertradesbackport.client.renderer.ComposterBlockRenderer());
            Item composterItem = Item.getItemFromBlock(ModBlocks.composter);
            if (composterItem != null) {
                MinecraftForgeClient.registerItemRenderer(
                    composterItem,
                    new com.marrybye.villagertradesbackport.client.renderer.ItemRenderComposter());
            }
        }
        if (ModBlocks.stonecutter != null) {
            com.marrybye.villagertradesbackport.common.block.BlockStonecutter.renderId = cpw.mods.fml.client.registry.RenderingRegistry
                .getNextAvailableRenderId();
            cpw.mods.fml.client.registry.RenderingRegistry.registerBlockHandler(
                new com.marrybye.villagertradesbackport.client.renderer.StonecutterBlockRenderer());
            Item stonecutterItem = Item.getItemFromBlock(ModBlocks.stonecutter);
            if (stonecutterItem != null) {
                MinecraftForgeClient.registerItemRenderer(
                    stonecutterItem,
                    new com.marrybye.villagertradesbackport.client.renderer.ItemRenderStonecutter());
            }
        }
    }

    @Override
    public void postInit(cpw.mods.fml.common.event.FMLPostInitializationEvent event) {
        super.postInit(event);
        boolean delegateToVN = Config.delegateSkinsToVillageNames
            && com.marrybye.villagertradesbackport.common.compat.VillageNamesCompat.isLoaded();
        if (Config.enableModernVillagerSkins && !delegateToVN) {
            net.minecraft.client.renderer.entity.Render previous = net.minecraft.client.renderer.entity.RenderManager.instance
                .getEntityClassRenderObject(net.minecraft.entity.passive.EntityVillager.class);
            if (!(previous instanceof com.marrybye.villagertradesbackport.client.renderer.villager.RenderModernVillager)) {
                cpw.mods.fml.client.registry.RenderingRegistry.registerEntityRenderingHandler(
                    net.minecraft.entity.passive.EntityVillager.class,
                    new com.marrybye.villagertradesbackport.client.renderer.villager.RenderModernVillager(previous));
            }
        }
    }

    @Override
    public void handleSyncTradeState(PacketSyncTradeState message) {
        if (message == null) {
            return;
        }
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null || !(player.openContainer instanceof ContainerVillager)) {
            return;
        }
        ((ContainerVillager) player.openContainer).applySyncState(message, player);
    }

    @Override
    public Object createClientGui(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (id == ModGuiHandler.GUI_GRINDSTONE) {
            return new GuiGrindstone(player.inventory, world, x, y, z);
        }
        if (id == ModGuiHandler.GUI_BLAST_FURNACE || id == ModGuiHandler.GUI_SMOKER) {
            net.minecraft.tileentity.TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof com.marrybye.villagertradesbackport.common.block.TileEntityMachineFurnace) {
                return new com.marrybye.villagertradesbackport.client.gui.GuiMachineFurnace(
                    player.inventory,
                    (com.marrybye.villagertradesbackport.common.block.TileEntityMachineFurnace) tile);
            }
            return null;
        }
        if (id == ModGuiHandler.GUI_BARREL) {
            net.minecraft.tileentity.TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof com.marrybye.villagertradesbackport.common.block.TileEntityBarrel) {
                return new com.marrybye.villagertradesbackport.client.gui.GuiBarrel(
                    player.inventory,
                    (com.marrybye.villagertradesbackport.common.block.TileEntityBarrel) tile,
                    x,
                    y,
                    z);
            }
            return null;
        }
        if (id == ModGuiHandler.GUI_STONECUTTER) {
            return new com.marrybye.villagertradesbackport.client.gui.GuiStonecutter(player.inventory, world, x, y, z);
        }
        if (id == ModGuiHandler.GUI_CARTOGRAPHY_TABLE) {
            return new com.marrybye.villagertradesbackport.client.gui.GuiStationContainer(
                new com.marrybye.villagertradesbackport.common.container.ContainerCartographyTable(
                    player.inventory,
                    world,
                    x,
                    y,
                    z),
                new net.minecraft.util.ResourceLocation(
                    "villagertradesbackport",
                    "textures/gui/container/cartography_table.png"),
                "container.villagertradesbackport.cartography_table");
        }
        if (id == ModGuiHandler.GUI_LOOM) {
            return new com.marrybye.villagertradesbackport.client.gui.GuiStationContainer(
                new com.marrybye.villagertradesbackport.common.container.ContainerLoom(
                    player.inventory,
                    world,
                    x,
                    y,
                    z),
                new net.minecraft.util.ResourceLocation("villagertradesbackport", "textures/gui/container/loom.png"),
                "container.villagertradesbackport.loom");
        }
        if (id == ModGuiHandler.GUI_SMITHING_TABLE) {
            return new com.marrybye.villagertradesbackport.client.gui.GuiStationContainer(
                new com.marrybye.villagertradesbackport.common.container.ContainerSmithingTable(
                    player.inventory,
                    world,
                    x,
                    y,
                    z),
                new net.minecraft.util.ResourceLocation(
                    "villagertradesbackport",
                    "textures/gui/container/smithing.png"),
                "container.villagertradesbackport.smithing_table");
        }
        return null;
    }

    @Override
    public void handleSyncRaidBar(com.marrybye.villagertradesbackport.common.network.PacketSyncRaidBar message) {
        com.marrybye.villagertradesbackport.client.ClientRaidState.update(message);
    }

    @Override
    public void handleSyncVillagerData(
        com.marrybye.villagertradesbackport.common.network.PacketSyncVillagerData message) {
        if (message == null) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null) {
            return;
        }
        net.minecraft.entity.Entity entity = mc.theWorld.getEntityByID(message.getEntityId());
        if (!(entity instanceof net.minecraft.entity.passive.EntityVillager)) {
            return;
        }
        net.minecraft.entity.passive.EntityVillager villager = (net.minecraft.entity.passive.EntityVillager) entity;
        com.marrybye.villagertradesbackport.common.trade.VillagerProfession[] professions = com.marrybye.villagertradesbackport.common.trade.VillagerProfession
            .values();
        com.marrybye.villagertradesbackport.common.trade.VillagerProfession profession = message.getProfessionOrdinal()
            >= 0 && message.getProfessionOrdinal() < professions.length ? professions[message.getProfessionOrdinal()]
                : com.marrybye.villagertradesbackport.common.trade.VillagerProfession.NONE;
        com.marrybye.villagertradesbackport.common.data.VillagerBiomeType[] biomes = com.marrybye.villagertradesbackport.common.data.VillagerBiomeType
            .values();
        com.marrybye.villagertradesbackport.common.data.VillagerBiomeType biome = message.getBiomeOrdinal() >= 0
            && message.getBiomeOrdinal() < biomes.length ? biomes[message.getBiomeOrdinal()]
                : com.marrybye.villagertradesbackport.common.data.VillagerBiomeType.PLAINS;
        com.marrybye.villagertradesbackport.common.data.VillagerDataIEEP data = com.marrybye.villagertradesbackport.common.trade.VillagerTradeManager
            .getData(villager);
        data.applyClientSync(
            profession,
            message.getLevel(),
            data.getXp(),
            biome,
            message.isManaged(),
            message.hasJobSite());
        if (villager.getProfession() != profession.getVanillaProfession()) {
            villager.setProfession(profession.getVanillaProfession());
        }
    }
}
