package com.marrybye.villagertradesbackport.common.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.marrybye.villagertradesbackport.common.block.ModBlocks;
import com.marrybye.villagertradesbackport.common.block.TileEntityBarrel;

public class ContainerBarrel extends Container {

    private final TileEntityBarrel barrel;
    private final int xCoord;
    private final int yCoord;
    private final int zCoord;

    public ContainerBarrel(InventoryPlayer playerInv, TileEntityBarrel barrel, int x, int y, int z) {
        this.barrel = barrel;
        this.xCoord = x;
        this.yCoord = y;
        this.zCoord = z;

        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlotToContainer(new Slot(barrel, col + row * 9, 8 + col * 18, 18 + row * 18));
            }
        }
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlotToContainer(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; ++col) {
            this.addSlotToContainer(new Slot(playerInv, col, 8 + col * 18, 142));
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        if (this.barrel.getWorldObj() == null || this.barrel.getWorldObj().isRemote) {
            return true;
        }
        if (this.barrel.getWorldObj()
            .getBlock(this.xCoord, this.yCoord, this.zCoord) != ModBlocks.barrel) {
            return false;
        }
        return this.barrel.isUseableByPlayer(player);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        ItemStack result = null;
        Slot slot = (Slot) this.inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack stack = slot.getStack();
            result = stack.copy();
            if (index < 27) {
                if (!this.mergeItemStack(stack, 27, 63, true)) {
                    return null;
                }
            } else if (!this.mergeItemStack(stack, 0, 27, false)) {
                return null;
            }
            if (stack.stackSize == 0) {
                slot.putStack(null);
            } else {
                slot.onSlotChanged();
            }
            if (stack.stackSize == result.stackSize) {
                return null;
            }
            slot.onPickupFromSlot(player, stack);
        }
        return result;
    }
}
