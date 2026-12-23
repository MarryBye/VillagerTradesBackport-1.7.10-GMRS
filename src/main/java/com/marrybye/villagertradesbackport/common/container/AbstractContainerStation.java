package com.marrybye.villagertradesbackport.common.container;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * Shared slot layout, result pickup, shift-click and input drop handling for the small crafting workstations
 * (stonecutter, cartography table, loom and smithing table).
 */
public abstract class AbstractContainerStation extends Container {

    protected final InventoryPlayer playerInv;
    protected final World worldObj;
    protected final int xCoord;
    protected final int yCoord;
    protected final int zCoord;
    protected final int inputCount;
    protected final IInventory inputSlots;
    protected final IInventory outputSlot;
    protected final int resultSlotIndex;
    protected final int firstPlayerSlotIndex;
    private boolean fullSyncRequested;

    protected AbstractContainerStation(InventoryPlayer playerInv, World world, int x, int y, int z) {
        this.playerInv = playerInv;
        this.worldObj = world;
        this.xCoord = x;
        this.yCoord = y;
        this.zCoord = z;
        this.inputCount = this.getInputCount();
        this.inputSlots = new InventoryBasic("Station", true, this.inputCount) {

            @Override
            public void markDirty() {
                super.markDirty();
                AbstractContainerStation.this.onCraftMatrixChanged(this);
            }
        };
        this.outputSlot = new InventoryBasic("Result", false, 1);

        for (int i = 0; i < this.inputCount; ++i) {
            final int slotIndex = i;
            this.addSlotToContainer(new Slot(this.inputSlots, i, this.getInputX(i), this.getInputY(i)) {

                @Override
                public boolean isItemValid(ItemStack stack) {
                    return AbstractContainerStation.this.acceptsInput(slotIndex, stack);
                }
            });
        }
        this.resultSlotIndex = this.inventorySlots.size();
        this.addSlotToContainer(new Slot(this.outputSlot, 0, this.getResultX(), this.getResultY()) {

            @Override
            public boolean isItemValid(ItemStack stack) {
                return false;
            }

            @Override
            public void onPickupFromSlot(EntityPlayer player, ItemStack stack) {
                // Shift-clicks finish the result before merging it and arrive here with an empty stack.
                if (stack != null && stack.stackSize > 0) {
                    AbstractContainerStation.this.finishResult(stack);
                }
                AbstractContainerStation.this.consumeInputs();
                if (!AbstractContainerStation.this.worldObj.isRemote) {
                    AbstractContainerStation.this.playCraftSound();
                }
                AbstractContainerStation.this.updateResult();
                super.onPickupFromSlot(player, stack);
            }
        });

        this.firstPlayerSlotIndex = this.inventorySlots.size();
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlotToContainer(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; ++col) {
            this.addSlotToContainer(new Slot(playerInv, col, 8 + col * 18, 142));
        }
    }

    protected abstract int getInputCount();

    protected abstract int getInputX(int slot);

    protected abstract int getInputY(int slot);

    protected abstract int getResultX();

    protected abstract int getResultY();

    protected abstract boolean isStationBlock(Block block);

    protected abstract boolean acceptsInput(int slot, ItemStack stack);

    protected abstract void updateResult();

    protected void consumeInputs() {
        for (int i = 0; i < this.inputCount; ++i) {
            ItemStack stack = this.inputSlots.getStackInSlot(i);
            if (stack != null) {
                this.inputSlots.decrStackSize(i, 1);
            }
        }
    }

    /**
     * Applies changes that must happen once per crafted item instead of on every preview, while the inputs are still
     * present. Runs on both sides.
     */
    protected void finishResult(ItemStack stack) {}

    /** Sends all slots and the cursor again after a server-only change that the client could not predict. */
    protected void requestFullSync() {
        this.fullSyncRequested = true;
    }

    @Override
    public ItemStack slotClick(int slotId, int clickedButton, int mode, EntityPlayer player) {
        ItemStack clicked = super.slotClick(slotId, clickedButton, mode, player);
        // Only after the whole click: consuming the inputs already triggers detectAndSendChanges in between.
        if (this.fullSyncRequested) {
            this.fullSyncRequested = false;
            if (player instanceof EntityPlayerMP && ((EntityPlayerMP) player).playerNetServerHandler != null) {
                ((EntityPlayerMP) player).sendContainerToPlayer(this);
            }
        }
        return clicked;
    }

    protected void playCraftSound() {}

    protected void setResult(ItemStack result) {
        this.outputSlot.setInventorySlotContents(0, result);
    }

    public ItemStack getInput(int slot) {
        return this.inputSlots.getStackInSlot(slot);
    }

    @Override
    public void onCraftMatrixChanged(IInventory inventory) {
        if (inventory == this.inputSlots) {
            this.updateResult();
        }
        super.onCraftMatrixChanged(inventory);
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        if (this.worldObj == null || this.worldObj.isRemote) {
            return true;
        }
        if (!this.isStationBlock(this.worldObj.getBlock(this.xCoord, this.yCoord, this.zCoord))) {
            return false;
        }
        return player.getDistanceSq(this.xCoord + 0.5D, this.yCoord + 0.5D, this.zCoord + 0.5D) <= 64.0D;
    }

    @Override
    public void onContainerClosed(EntityPlayer player) {
        super.onContainerClosed(player);
        if (!this.worldObj.isRemote) {
            for (int i = 0; i < this.inputCount; ++i) {
                ItemStack stack = this.inputSlots.getStackInSlotOnClosing(i);
                if (stack != null) {
                    player.dropPlayerItemWithRandomChoice(stack, false);
                }
            }
        }
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        ItemStack result = null;
        Slot slot = (Slot) this.inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack stack = slot.getStack();
            result = stack.copy();
            if (index == this.resultSlotIndex) {
                this.finishResult(stack);
                result = stack.copy();
                if (!this.mergeItemStack(stack, this.firstPlayerSlotIndex, this.firstPlayerSlotIndex + 36, true)) {
                    return null;
                }
                slot.onSlotChange(stack, result);
            } else if (index < this.inputCount) {
                if (!this.mergeItemStack(stack, this.firstPlayerSlotIndex, this.firstPlayerSlotIndex + 36, false)) {
                    return null;
                }
            } else {
                boolean moved = false;
                for (int i = 0; i < this.inputCount; ++i) {
                    if (this.acceptsInput(i, stack) && this.mergeItemStack(stack, i, i + 1, false)) {
                        moved = true;
                        break;
                    }
                }
                if (!moved) {
                    if (index >= this.firstPlayerSlotIndex && index < this.firstPlayerSlotIndex + 27) {
                        if (!this.mergeItemStack(
                            stack,
                            this.firstPlayerSlotIndex + 27,
                            this.firstPlayerSlotIndex + 36,
                            false)) {
                            return null;
                        }
                    } else if (!this
                        .mergeItemStack(stack, this.firstPlayerSlotIndex, this.firstPlayerSlotIndex + 27, false)) {
                            return null;
                        }
                }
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
