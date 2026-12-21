package com.marrybye.villagertradesbackport.common.container;

import net.minecraft.block.Block;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.common.block.ModBlocks;

public class ContainerSmithingTable extends AbstractContainerStation {

    public ContainerSmithingTable(InventoryPlayer playerInv, World world, int x, int y, int z) {
        super(playerInv, world, x, y, z);
    }

    @Override
    public int getInputCount() {
        return 2;
    }

    @Override
    public int getInputX(int slot) {
        return slot == 0 ? 27 : 76;
    }

    @Override
    public int getInputY(int slot) {
        return 47;
    }

    @Override
    public int getResultX() {
        return 134;
    }

    @Override
    public int getResultY() {
        return 47;
    }

    @Override
    public Block getStationBlock() {
        return ModBlocks.smithingTable;
    }

    @Override
    public boolean acceptsInput(int slot, ItemStack stack) {
        if (slot == 0) {
            return stack != null && stack.isItemStackDamageable();
        }
        return stack != null;
    }

    @Override
    public void updateResult() {
        ItemStack first = this.getInput(0);
        ItemStack second = this.getInput(1);
        if (first == null || second == null || !first.isItemStackDamageable()) {
            this.setResult(null);
            return;
        }
        if (first.getItem() == second.getItem() && second.isItemStackDamageable()) {
            int max = first.getMaxDamage();
            int remaining = (max - first.getItemDamage()) + (max - second.getItemDamage()) + Math.max(1, max / 20);
            int newDamage = Math.max(0, max - remaining);
            ItemStack result = first.copy();
            result.stackSize = 1;
            result.setItemDamage(newDamage);
            this.setResult(result);
            return;
        }
        if (first.getItemDamage() > 0 && first.getItem()
            .getIsRepairable(first, second)) {
            int max = first.getMaxDamage();
            int newDamage = Math.max(0, first.getItemDamage() - Math.max(1, max / 4));
            ItemStack result = first.copy();
            result.stackSize = 1;
            result.setItemDamage(newDamage);
            this.setResult(result);
            return;
        }
        this.setResult(null);
    }

    @Override
    protected void playCraftSound() {
        this.worldObj.playSoundEffect(
            this.xCoord + 0.5D,
            this.yCoord + 0.5D,
            this.zCoord + 0.5D,
            "random.anvil_use",
            0.6F,
            1.0F);
    }
}
