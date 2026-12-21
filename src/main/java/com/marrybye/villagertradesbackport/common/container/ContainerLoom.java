package com.marrybye.villagertradesbackport.common.container;

import net.minecraft.block.Block;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.common.block.ModBlocks;
import com.marrybye.villagertradesbackport.common.compat.ModCompatItems;

public class ContainerLoom extends AbstractContainerStation {

    public ContainerLoom(InventoryPlayer playerInv, World world, int x, int y, int z) {
        super(playerInv, world, x, y, z);
    }

    @Override
    public int getInputCount() {
        return 2;
    }

    @Override
    public int getInputX(int slot) {
        return slot == 0 ? 13 : 33;
    }

    @Override
    public int getInputY(int slot) {
        return 26;
    }

    @Override
    public int getResultX() {
        return 143;
    }

    @Override
    public int getResultY() {
        return 57;
    }

    @Override
    public Block getStationBlock() {
        return ModBlocks.loom;
    }

    private static boolean isBanner(ItemStack stack) {
        if (stack == null) {
            return false;
        }
        Item banner = ModCompatItems.getItem("etfuturum", "banner");
        return banner != null && stack.getItem() == banner;
    }

    @Override
    public boolean acceptsInput(int slot, ItemStack stack) {
        if (stack == null) {
            return false;
        }
        if (slot == 0) {
            return Block.getBlockFromItem(stack.getItem()) == Blocks.wool || isBanner(stack);
        }
        return stack.getItem() == Items.dye && stack.getItemDamage() >= 0 && stack.getItemDamage() < 16;
    }

    @Override
    public void updateResult() {
        ItemStack base = this.getInput(0);
        ItemStack dye = this.getInput(1);
        if (base == null || dye == null || dye.getItem() != Items.dye) {
            this.setResult(null);
            return;
        }
        int color = dye.getItemDamage() & 15;
        if (Block.getBlockFromItem(base.getItem()) == Blocks.wool) {
            this.setResult(new ItemStack(Blocks.wool, 1, color));
            return;
        }
        if (isBanner(base)) {
            this.setResult(new ItemStack(base.getItem(), 1, color));
            return;
        }
        this.setResult(null);
    }

    @Override
    protected void playCraftSound() {
        this.worldObj
            .playSoundEffect(this.xCoord + 0.5D, this.yCoord + 0.5D, this.zCoord + 0.5D, "random.click", 0.8F, 1.0F);
    }
}
