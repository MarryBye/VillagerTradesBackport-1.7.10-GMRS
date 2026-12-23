package com.marrybye.villagertradesbackport.common.container;

import net.minecraft.block.Block;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.common.block.ModBlocks;
import com.marrybye.villagertradesbackport.common.trade.SmithingRecipes;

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
    protected boolean isStationBlock(Block block) {
        return block == ModBlocks.smithingTable;
    }

    @Override
    public boolean acceptsInput(int slot, ItemStack stack) {
        return slot == 0 ? SmithingRecipes.isUpgradeable(stack) : SmithingRecipes.isUpgradeMaterial(stack);
    }

    @Override
    public void updateResult() {
        this.setResult(SmithingRecipes.getResult(this.getInput(0), this.getInput(1)));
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
