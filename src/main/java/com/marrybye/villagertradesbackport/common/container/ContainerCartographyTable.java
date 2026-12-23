package com.marrybye.villagertradesbackport.common.container;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapData;

import com.marrybye.villagertradesbackport.common.block.ModBlocks;
import com.marrybye.villagertradesbackport.common.inventory.ModGuiHandler;

public class ContainerCartographyTable extends AbstractContainerStation {

    public static final String LOCK_TAG = "VTB_MapLocked";
    private static final String SCALE_TAG = "VTB_MapScaling";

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
    protected boolean isStationBlock(Block block) {
        return ModBlocks.isStation(block, ModBlocks.cartographyTable, ModGuiHandler.GUI_CARTOGRAPHY_TABLE);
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
            // Keeps the preview from stacking with other copies of the map; removed when the result is taken.
            if (!copy.hasTagCompound()) {
                copy.setTagCompound(new NBTTagCompound());
            }
            copy.getTagCompound()
                .setBoolean(SCALE_TAG, true);
            this.setResult(copy);
            return;
        }
        this.setResult(null);
    }

    @Override
    public ItemStack slotClick(int slotId, int clickedButton, int mode, EntityPlayer player) {
        // A hotbar swap hands out a copy made before the result is finished, so it would keep the old map id.
        if (slotId == this.resultSlotIndex && mode == 2) {
            return null;
        }
        return super.slotClick(slotId, clickedButton, mode, player);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        // A new map id is only assigned when the result certainly fits.
        if (index == this.resultSlotIndex && this.playerInv.getFirstEmptyStack() < 0) {
            return null;
        }
        return super.transferStackInSlot(player, index);
    }

    /**
     * Scaling and locking write to a new map, like ItemMap.onCreated does for scaled maps, so the original map and all
     * of its copies keep their contents.
     */
    @Override
    protected void finishResult(ItemStack stack) {
        ItemStack additional = this.getInput(1);
        if (this.worldObj.isRemote || additional == null || additional.getItem() == Items.map) {
            return;
        }
        MapData source = Items.filled_map.getMapData(stack, this.worldObj);
        int id = this.worldObj.getUniqueDataId("map");
        MapData target = new MapData("map_" + id);
        target.xCenter = source.xCenter;
        target.zCenter = source.zCenter;
        target.dimension = source.dimension;
        if (additional.getItem() == Items.paper) {
            target.scale = (byte) Math.min(4, source.scale + 1);
            stack.getTagCompound()
                .removeTag(SCALE_TAG);
            if (stack.getTagCompound()
                .hasNoTags()) {
                stack.setTagCompound(null);
            }
        } else {
            target.scale = source.scale;
            System.arraycopy(source.colors, 0, target.colors, 0, source.colors.length);
        }
        target.markDirty();
        this.worldObj.setItemData("map_" + id, target);
        stack.setItemDamage(id);
        this.requestFullSync();
    }

    @Override
    protected void playCraftSound() {
        this.worldObj
            .playSoundEffect(this.xCoord + 0.5D, this.yCoord + 0.5D, this.zCoord + 0.5D, "random.click", 0.8F, 1.0F);
    }
}
