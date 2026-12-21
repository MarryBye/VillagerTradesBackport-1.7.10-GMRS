package com.marrybye.villagertradesbackport.common.container;

import net.minecraft.block.Block;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapData;

import com.marrybye.villagertradesbackport.common.block.ModBlocks;

public class ContainerCartographyTable extends AbstractContainerStation {

    public static final String LOCK_TAG = "VTB_MapLocked";

    public ContainerCartographyTable(InventoryPlayer playerInv, World world, int x, int y, int z) {
        super(playerInv, world, x, y, z);
    }

    public static boolean isLockedMap(ItemStack stack) {
        return stack != null && stack.hasTagCompound()
            && stack.getTagCompound()
                .getBoolean(LOCK_TAG);
    }

    @Override
    public int getInputCount() {
        return 2;
    }

    @Override
    public int getInputX(int slot) {
        return 15;
    }

    @Override
    public int getInputY(int slot) {
        return slot == 0 ? 15 : 52;
    }

    @Override
    public int getResultX() {
        return 145;
    }

    @Override
    public int getResultY() {
        return 39;
    }

    @Override
    public Block getStationBlock() {
        return ModBlocks.cartographyTable;
    }

    @Override
    public boolean acceptsInput(int slot, ItemStack stack) {
        if (stack == null) {
            return false;
        }
        if (slot == 0) {
            return stack.getItem() == Items.filled_map;
        }
        return stack.getItem() == Items.paper || stack.getItem() == Items.map
            || stack.getItem() == net.minecraft.item.Item.getItemFromBlock(net.minecraft.init.Blocks.glass_pane);
    }

    @Override
    public void updateResult() {
        ItemStack mapStack = this.getInput(0);
        ItemStack additional = this.getInput(1);
        if (mapStack == null || additional == null || mapStack.getItem() != Items.filled_map) {
            this.setResult(null);
            return;
        }
        boolean locked = isLockedMap(mapStack);
        if (additional.getItem() == Items.map) {
            ItemStack copy = mapStack.copy();
            copy.stackSize = 2;
            this.setResult(copy);
            return;
        }
        if (locked) {
            this.setResult(null);
            return;
        }
        boolean glassPane = additional.getItem()
            == net.minecraft.item.Item.getItemFromBlock(net.minecraft.init.Blocks.glass_pane);
        if (glassPane) {
            ItemStack copy = mapStack.copy();
            copy.stackSize = 1;
            NBTTagCompound tag = copy.getTagCompound();
            if (tag == null) {
                tag = new NBTTagCompound();
                copy.setTagCompound(tag);
            }
            tag.setBoolean(LOCK_TAG, true);
            this.setResult(copy);
            return;
        }
        if (additional.getItem() == Items.paper) {
            MapData data = this.worldObj == null ? null
                : (MapData) this.worldObj.loadItemData(MapData.class, "map_" + mapStack.getItemDamage());
            if (!this.worldObj.isRemote && (data == null || data.scale >= 4)) {
                this.setResult(null);
                return;
            }
            ItemStack copy = mapStack.copy();
            copy.stackSize = 1;
            this.setResult(copy);
            return;
        }
        this.setResult(null);
    }

    @Override
    protected void consumeInputs() {
        ItemStack mapStack = this.getInput(0);
        ItemStack additional = this.getInput(1);
        if (!this.worldObj.isRemote && mapStack != null
            && additional != null
            && mapStack.getItem() == Items.filled_map
            && additional.getItem() == Items.paper
            && !isLockedMap(mapStack)) {
            MapData data = (MapData) this.worldObj.loadItemData(MapData.class, "map_" + mapStack.getItemDamage());
            if (data != null && data.scale < 4) {
                data.scale = (byte) (data.scale + 1);
                data.markDirty();
            }
        }
        super.consumeInputs();
    }

    @Override
    protected void playCraftSound() {
        this.worldObj
            .playSoundEffect(this.xCoord + 0.5D, this.yCoord + 0.5D, this.zCoord + 0.5D, "random.click", 0.8F, 1.0F);
    }
}
