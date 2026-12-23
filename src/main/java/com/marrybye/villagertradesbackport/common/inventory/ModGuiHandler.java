package com.marrybye.villagertradesbackport.common.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;
import com.marrybye.villagertradesbackport.common.block.ModBlocks;
import com.marrybye.villagertradesbackport.common.block.TileEntityBarrel;
import com.marrybye.villagertradesbackport.common.block.TileEntityMachineFurnace;
import com.marrybye.villagertradesbackport.common.container.ContainerBarrel;
import com.marrybye.villagertradesbackport.common.container.ContainerCartographyTable;
import com.marrybye.villagertradesbackport.common.container.ContainerLoom;
import com.marrybye.villagertradesbackport.common.container.ContainerMachineFurnace;
import com.marrybye.villagertradesbackport.common.container.ContainerSmithingTable;
import com.marrybye.villagertradesbackport.common.container.ContainerStonecutter;

import cpw.mods.fml.common.network.IGuiHandler;

public class ModGuiHandler implements IGuiHandler {

    public static final int GUI_GRINDSTONE = 1;
    public static final int GUI_BLAST_FURNACE = 2;
    public static final int GUI_SMOKER = 3;
    public static final int GUI_BARREL = 4;
    public static final int GUI_STONECUTTER = 5;
    public static final int GUI_CARTOGRAPHY_TABLE = 6;
    public static final int GUI_LOOM = 7;
    public static final int GUI_SMITHING_TABLE = 8;

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (id == GUI_GRINDSTONE) {
            if (ModBlocks.grindstone == null || world.getBlock(x, y, z) != ModBlocks.grindstone) {
                return null;
            }
            return new ContainerGrindstone(player.inventory, world, x, y, z);
        }
        if (id == GUI_BLAST_FURNACE || id == GUI_SMOKER) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityMachineFurnace) {
                TileEntityMachineFurnace furnace = (TileEntityMachineFurnace) tile;
                boolean expectedBlast = id == GUI_BLAST_FURNACE;
                if ((furnace.getKind()
                    == com.marrybye.villagertradesbackport.common.block.BlockFurnaceMachine.FurnaceKind.BLAST_FURNACE)
                    == expectedBlast) {
                    return new ContainerMachineFurnace(player.inventory, furnace);
                }
            }
            return null;
        }
        if (id == GUI_BARREL) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityBarrel) {
                return new ContainerBarrel(player.inventory, (TileEntityBarrel) tile, x, y, z);
            }
            return null;
        }
        if (id == GUI_STONECUTTER) {
            if (!ModBlocks.isStation(world.getBlock(x, y, z), ModBlocks.stonecutter, GUI_STONECUTTER)) {
                return null;
            }
            return new ContainerStonecutter(player.inventory, world, x, y, z);
        }
        if (id == GUI_CARTOGRAPHY_TABLE) {
            if (!ModBlocks.isStation(world.getBlock(x, y, z), ModBlocks.cartographyTable, GUI_CARTOGRAPHY_TABLE)) {
                return null;
            }
            return new ContainerCartographyTable(player.inventory, world, x, y, z);
        }
        if (id == GUI_LOOM) {
            if (!ModBlocks.isStation(world.getBlock(x, y, z), ModBlocks.loom, GUI_LOOM)) {
                return null;
            }
            return new ContainerLoom(player.inventory, world, x, y, z);
        }
        if (id == GUI_SMITHING_TABLE) {
            if (ModBlocks.smithingTable == null || world.getBlock(x, y, z) != ModBlocks.smithingTable) {
                return null;
            }
            return new ContainerSmithingTable(player.inventory, world, x, y, z);
        }
        return null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return VillagerTradesBackport.proxy.createClientGui(id, player, world, x, y, z);
    }
}
