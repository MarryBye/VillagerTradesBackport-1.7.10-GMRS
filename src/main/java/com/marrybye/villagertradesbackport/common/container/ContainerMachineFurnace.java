package com.marrybye.villagertradesbackport.common.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityFurnace;

import com.marrybye.villagertradesbackport.common.block.TileEntityMachineFurnace;

public class ContainerMachineFurnace extends Container {

    private final TileEntityMachineFurnace tile;
    private int lastCookTime = -1;
    private int lastBurnTime = -1;
    private int lastItemBurnTime = -1;
    private int lastTotalCookTime = -1;
    private int clientCookTime;
    private int clientTotalCookTime = TileEntityMachineFurnace.COOK_TIME;
    private int clientBurnTime;
    private int clientItemBurnTime;

    public ContainerMachineFurnace(InventoryPlayer playerInv, TileEntityMachineFurnace tile) {
        this.tile = tile;
        this.addSlotToContainer(new Slot(tile, 0, 56, 17));
        this.addSlotToContainer(new Slot(tile, 1, 56, 53));
        this.addSlotToContainer(new Slot(tile, 2, 116, 35) {

            @Override
            public boolean isItemValid(ItemStack stack) {
                return false;
            }
        });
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
    public void addCraftingToCrafters(ICrafting crafter) {
        super.addCraftingToCrafters(crafter);
        crafter.sendProgressBarUpdate(this, 0, this.tile.getCookTime());
        crafter.sendProgressBarUpdate(this, 1, this.tile.getBurnTime());
        crafter.sendProgressBarUpdate(this, 2, this.tile.getCurrentItemBurnTime());
        crafter.sendProgressBarUpdate(this, 3, this.tile.getTotalCookTime());
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        for (int i = 0; i < this.crafters.size(); ++i) {
            ICrafting crafter = (ICrafting) this.crafters.get(i);
            if (this.lastCookTime != this.tile.getCookTime()) {
                crafter.sendProgressBarUpdate(this, 0, this.tile.getCookTime());
            }
            if (this.lastBurnTime != this.tile.getBurnTime()) {
                crafter.sendProgressBarUpdate(this, 1, this.tile.getBurnTime());
            }
            if (this.lastItemBurnTime != this.tile.getCurrentItemBurnTime()) {
                crafter.sendProgressBarUpdate(this, 2, this.tile.getCurrentItemBurnTime());
            }
            if (this.lastTotalCookTime != this.tile.getTotalCookTime()) {
                crafter.sendProgressBarUpdate(this, 3, this.tile.getTotalCookTime());
            }
        }
        this.lastCookTime = this.tile.getCookTime();
        this.lastBurnTime = this.tile.getBurnTime();
        this.lastItemBurnTime = this.tile.getCurrentItemBurnTime();
        this.lastTotalCookTime = this.tile.getTotalCookTime();
    }

    @Override
    public void updateProgressBar(int id, int data) {
        if (id == 0) {
            this.clientCookTime = data;
        } else if (id == 1) {
            this.clientBurnTime = data;
        } else if (id == 2) {
            this.clientItemBurnTime = data;
        } else if (id == 3) {
            this.clientTotalCookTime = data;
        }
    }

    public int getCookProgressScaled(int scale) {
        int total = this.clientTotalCookTime > 0 ? this.clientTotalCookTime : TileEntityMachineFurnace.COOK_TIME;
        return this.clientCookTime * scale / total;
    }

    public int getBurnTimeRemainingScaled(int scale) {
        if (this.clientItemBurnTime == 0) {
            this.clientItemBurnTime = TileEntityMachineFurnace.COOK_TIME;
        }
        return this.clientBurnTime * scale / this.clientItemBurnTime;
    }

    public boolean isBurning() {
        return this.clientBurnTime > 0;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return this.tile.isUseableByPlayer(player);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        ItemStack result = null;
        Slot slot = (Slot) this.inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack stack = slot.getStack();
            result = stack.copy();
            if (index == 2) {
                if (!this.mergeItemStack(stack, 3, 39, true)) {
                    return null;
                }
                slot.onSlotChange(stack, result);
            } else if (index != 1 && index != 0) {
                if (this.tile.isItemValidForSlot(0, stack)) {
                    if (!this.mergeItemStack(stack, 0, 1, false)) {
                        return null;
                    }
                } else if (TileEntityFurnace.isItemFuel(stack)) {
                    if (!this.mergeItemStack(stack, 1, 2, false)) {
                        return null;
                    }
                } else if (index >= 3 && index < 30) {
                    if (!this.mergeItemStack(stack, 30, 39, false)) {
                        return null;
                    }
                } else if (index >= 30 && index < 39 && !this.mergeItemStack(stack, 3, 30, false)) {
                    return null;
                }
            } else if (!this.mergeItemStack(stack, 3, 39, false)) {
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
