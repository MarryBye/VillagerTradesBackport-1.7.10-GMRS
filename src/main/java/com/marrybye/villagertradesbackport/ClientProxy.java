package com.marrybye.villagertradesbackport;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.mbui.api.MbUiRegistry;
import com.marrybye.villagertradesbackport.client.ClientGuiEventHandler;
import com.marrybye.villagertradesbackport.client.VillagerConfigProvider;
import com.marrybye.villagertradesbackport.client.gui.GuiGrindstone;
import com.marrybye.villagertradesbackport.client.gui.GuiLoom;
import com.marrybye.villagertradesbackport.client.renderer.BellBlockRenderer;
import com.marrybye.villagertradesbackport.client.renderer.GlowRenderer;
import com.marrybye.villagertradesbackport.client.renderer.ItemRenderBed;
import com.marrybye.villagertradesbackport.client.renderer.ItemRenderCrossbow;
import com.marrybye.villagertradesbackport.client.renderer.ItemRenderGrindstone;
import com.marrybye.villagertradesbackport.client.renderer.ItemRenderLectern;
import com.marrybye.villagertradesbackport.client.renderer.ModelBlockRenderer;
import com.marrybye.villagertradesbackport.client.renderer.TileEntityBellRenderer;
import com.marrybye.villagertradesbackport.client.renderer.TileEntityCampfireRenderer;
import com.marrybye.villagertradesbackport.client.renderer.TileEntityGrindstoneRenderer;
import com.marrybye.villagertradesbackport.client.renderer.TileEntityLecternRenderer;
import com.marrybye.villagertradesbackport.client.renderer.TileEntityModernSignRenderer;
import com.marrybye.villagertradesbackport.client.renderer.TotemAnimation;
import com.marrybye.villagertradesbackport.client.renderer.banner.ItemRenderBanner;
import com.marrybye.villagertradesbackport.client.renderer.banner.TileEntityBannerRenderer;
import com.marrybye.villagertradesbackport.client.renderer.illager.RenderEvokerFangs;
import com.marrybye.villagertradesbackport.client.renderer.illager.RenderIllager;
import com.marrybye.villagertradesbackport.client.renderer.illager.RenderRavager;
import com.marrybye.villagertradesbackport.client.renderer.illager.RenderVex;
import com.marrybye.villagertradesbackport.common.banner.ModBanners;
import com.marrybye.villagertradesbackport.common.banner.TileEntityBanner;
import com.marrybye.villagertradesbackport.common.block.BlockBell;
import com.marrybye.villagertradesbackport.common.block.ModBlocks;
import com.marrybye.villagertradesbackport.common.block.TileEntityBell;
import com.marrybye.villagertradesbackport.common.block.TileEntityGrindstone;
import com.marrybye.villagertradesbackport.common.block.TileEntityLectern;
import com.marrybye.villagertradesbackport.common.block.modern.ModernBlocks;
import com.marrybye.villagertradesbackport.common.block.modern.TileEntityCampfire;
import com.marrybye.villagertradesbackport.common.block.modern.TileEntityModernSign;
import com.marrybye.villagertradesbackport.common.container.ContainerVillager;
import com.marrybye.villagertradesbackport.common.entity.EntityEvoker;
import com.marrybye.villagertradesbackport.common.entity.EntityEvokerFangs;
import com.marrybye.villagertradesbackport.common.entity.EntityPillager;
import com.marrybye.villagertradesbackport.common.entity.EntityRavager;
import com.marrybye.villagertradesbackport.common.entity.EntityVex;
import com.marrybye.villagertradesbackport.common.entity.EntityVindicator;
import com.marrybye.villagertradesbackport.common.inventory.ModGuiHandler;
import com.marrybye.villagertradesbackport.common.item.ItemCrossbow;
import com.marrybye.villagertradesbackport.common.item.ModItems;
import com.marrybye.villagertradesbackport.common.network.PacketGlow;
import com.marrybye.villagertradesbackport.common.network.PacketSyncTradeState;
import com.marrybye.villagertradesbackport.common.network.PacketTotemUsed;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class ClientProxy extends CommonProxy {

    private final TotemAnimation totemAnimation = new TotemAnimation();
    private final GlowRenderer glowRenderer = new GlowRenderer();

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

        this.registerIllagerRenderers();
        ModernBlocks.modelRenderId = RenderingRegistry.getNextAvailableRenderId();
        RenderingRegistry.registerBlockHandler(new ModelBlockRenderer());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCampfire.class, new TileEntityCampfireRenderer());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityModernSign.class, new TileEntityModernSignRenderer());
        ItemRenderBed bedRenderer = new ItemRenderBed();
        for (Item bed : ModernBlocks.getBeds()) {
            MinecraftForgeClient.registerItemRenderer(bed, bedRenderer);
        }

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

        MinecraftForge.EVENT_BUS.register(this.glowRenderer);
        if (ModBlocks.bell != null) {
            BlockBell.renderId = RenderingRegistry.getNextAvailableRenderId();
            RenderingRegistry.registerBlockHandler(new BellBlockRenderer());
            ClientRegistry.bindTileEntitySpecialRenderer(TileEntityBell.class, new TileEntityBellRenderer());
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

    /** Renderers of the illagers, the banner, the crossbow and the totem animation. */
    private void registerIllagerRenderers() {
        RenderingRegistry.registerEntityRenderingHandler(EntityPillager.class, new RenderIllager("pillager"));
        RenderingRegistry.registerEntityRenderingHandler(EntityVindicator.class, new RenderIllager("vindicator"));
        RenderingRegistry.registerEntityRenderingHandler(EntityEvoker.class, new RenderIllager("evoker"));
        RenderingRegistry.registerEntityRenderingHandler(EntityVex.class, new RenderVex());
        RenderingRegistry.registerEntityRenderingHandler(EntityRavager.class, new RenderRavager());
        RenderingRegistry.registerEntityRenderingHandler(EntityEvokerFangs.class, new RenderEvokerFangs());
        if (ModBanners.ownBlock != null) {
            ClientRegistry.bindTileEntitySpecialRenderer(TileEntityBanner.class, new TileEntityBannerRenderer());
            MinecraftForgeClient.registerItemRenderer(ModBanners.getItem(), new ItemRenderBanner());
        }
        if (ModItems.getCrossbow() instanceof ItemCrossbow) {
            ItemRenderCrossbow crossbowRenderer = new ItemRenderCrossbow();
            MinecraftForgeClient.registerItemRenderer(ModItems.getCrossbow(), crossbowRenderer);
            FMLCommonHandler.instance()
                .bus()
                .register(crossbowRenderer);
        }
        MinecraftForge.EVENT_BUS.register(this.totemAnimation);
        FMLCommonHandler.instance()
            .bus()
            .register(this.totemAnimation);
    }

    @Override
    public void handleTotemUsed(PacketTotemUsed message) {
        World world = Minecraft.getMinecraft().theWorld;
        Entity entity = world != null ? world.getEntityByID(message.getEntityId()) : null;
        if (entity != null && message.getTotem() != null) {
            this.totemAnimation.start(entity, message.getTotem());
        }
    }

    @Override
    public void handleGlow(PacketGlow message) {
        World world = Minecraft.getMinecraft().theWorld;
        if (world != null) {
            this.glowRenderer.add(world, message.getEntityIds(), message.getTicks());
        }
    }

    @Override
    public void postInit(cpw.mods.fml.common.event.FMLPostInitializationEvent event) {
        super.postInit(event);
        if (Config.enableModernVillagerSkins) {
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
            return new GuiLoom(player.inventory, world, x, y, z);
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
        com.marrybye.villagertradesbackport.api.VillagerProfession profession = com.marrybye.villagertradesbackport.api.VillagerProfession
            .fromName(message.getProfession());
        com.marrybye.villagertradesbackport.api.VillagerBiomeType[] biomes = com.marrybye.villagertradesbackport.api.VillagerBiomeType
            .values();
        com.marrybye.villagertradesbackport.api.VillagerBiomeType biome = message.getBiomeOrdinal() >= 0
            && message.getBiomeOrdinal() < biomes.length ? biomes[message.getBiomeOrdinal()]
                : com.marrybye.villagertradesbackport.api.VillagerBiomeType.PLAINS;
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
