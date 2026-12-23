package com.marrybye.villagertradesbackport.common.block;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraftforge.oredict.OreDictionary;

public class TileEntityMachineFurnace extends TileEntity implements ISidedInventory {

    private static Set<Item> ingotItems;

    public static void initRecipeCache() {
        ingotItems = new HashSet<Item>();
        ingotItems.add(Items.iron_ingot);
        ingotItems.add(Items.gold_ingot);
        try {
            for (String name : OreDictionary.getOreNames()) {
                if (name != null && name.startsWith("ingot")) {
                    for (ItemStack stack : OreDictionary.getOres(name)) {
                        if (stack != null && stack.getItem() != null) {
                            ingotItems.add(stack.getItem());
                        }
                    }
                }
            }
        } catch (Throwable t) {
            com.marrybye.villagertradesbackport.VillagerTradesBackport
                .debug("Ore dictionary ingot scan failed: {}", t.toString());
        }
    }

    public static final int COOK_TIME = 100;
    private BlockFurnaceMachine.FurnaceKind kind;
    private final ItemStack[] slots = new ItemStack[3];
    private int cookTime;
    private int burnTime;
    private int currentItemBurnTime;
    private boolean active;

    public TileEntityMachineFurnace() {
        this.kind = BlockFurnaceMachine.FurnaceKind.BLAST_FURNACE;
    }

    public TileEntityMachineFurnace(BlockFurnaceMachine.FurnaceKind kind) {
        this.kind = kind;
    }

    public BlockFurnaceMachine.FurnaceKind getKind() {
        return this.kind;
    }

    public int getCookTime() {
        return this.cookTime;
    }

    public int getTotalCookTime() {
        return COOK_TIME;
    }

    public int getBurnTime() {
        return this.burnTime;
    }

    public int getCurrentItemBurnTime() {
        return this.currentItemBurnTime;
    }

    public boolean isActive() {
        return this.active;
    }

    private boolean isValidSmelt(ItemStack input) {
        if (input == null || input.getItem() == null) {
            return false;
        }
        ItemStack result = FurnaceRecipes.smelting()
            .getSmeltingResult(input);
        if (result == null || result.getItem() == null) {
            return false;
        }
        if (this.kind == BlockFurnaceMachine.FurnaceKind.SMOKER) {
            return result.getItem() instanceof ItemFood;
        }
        if (ingotItems == null) {
            initRecipeCache();
        }
        return ingotItems.contains(result.getItem());
    }

    private boolean canSmelt() {
        if (!this.isValidSmelt(this.slots[0])) {
            return false;
        }
        ItemStack result = FurnaceRecipes.smelting()
            .getSmeltingResult(this.slots[0]);
        if (result == null) {
            return false;
        }
        if (this.slots[2] == null) {
            return true;
        }
        if (!this.slots[2].isItemEqual(result)) {
            return false;
        }
        int total = this.slots[2].stackSize + result.stackSize;
        return total <= Math.min(this.getInventoryStackLimit(), this.slots[2].getMaxStackSize());
    }

    private void smeltItem() {
        if (!this.canSmelt()) {
            return;
        }
        ItemStack result = FurnaceRecipes.smelting()
            .getSmeltingResult(this.slots[0])
            .copy();
        if (this.slots[2] == null) {
            this.slots[2] = result;
        } else if (this.slots[2].isItemEqual(result)) {
            this.slots[2].stackSize += result.stackSize;
        }
        this.slots[0].stackSize--;
        if (this.slots[0].stackSize <= 0) {
            this.slots[0] = null;
        }
        this.markDirty();
    }

    @Override
    public void updateEntity() {
        if (this.worldObj == null || this.worldObj.isRemote) {
            return;
        }
        boolean changed = false;
        if (this.burnTime > 0) {
            --this.burnTime;
        }
        if (this.burnTime == 0 && this.canSmelt()) {
            // Twice the speed at half the burn time, so one fuel item smelts as much as in a furnace.
            int fuel = TileEntityFurnace.getItemBurnTime(this.slots[1]) / 2;
            if (fuel > 0) {
                this.burnTime = fuel;
                this.currentItemBurnTime = fuel;
                if (this.slots[1] != null) {
                    --this.slots[1].stackSize;
                    if (this.slots[1].stackSize <= 0) {
                        this.slots[1] = this.slots[1].getItem()
                            .getContainerItem(this.slots[1]);
                    }
                }
                changed = true;
            }
        }
        if (this.burnTime > 0 && this.canSmelt()) {
            ++this.cookTime;
            if (this.cookTime >= COOK_TIME) {
                this.cookTime = 0;
                this.smeltItem();
                changed = true;
            }
        } else if (this.cookTime > 0) {
            this.cookTime = 0;
            changed = true;
        }
        boolean nowActive = this.burnTime > 0;
        if (nowActive != this.active) {
            this.active = nowActive;
            this.updateLitMetadata(nowActive);
            changed = true;
        }
        if (changed) {
            this.markDirty();
        }
    }

    private void updateLitMetadata(boolean lit) {
        if (this.worldObj == null) {
            return;
        }
        Block block = this.worldObj.getBlock(this.xCoord, this.yCoord, this.zCoord);
        if (!(block instanceof BlockFurnaceMachine)) {
            return;
        }
        int meta = this.worldObj.getBlockMetadata(this.xCoord, this.yCoord, this.zCoord);
        int newMeta = (meta & 3) | (lit ? 4 : 0);
        if (newMeta != meta) {
            this.worldObj.setBlockMetadataWithNotify(this.xCoord, this.yCoord, this.zCoord, newMeta, 2);
            this.worldObj.func_147451_t(this.xCoord, this.yCoord, this.zCoord);
        }
    }

    public void dropContents() {
        if (this.worldObj == null || this.worldObj.isRemote) {
            return;
        }
        for (int i = 0; i < this.slots.length; ++i) {
            if (this.slots[i] != null) {
                EntityItem item = new EntityItem(
                    this.worldObj,
                    this.xCoord + 0.5D,
                    this.yCoord + 0.5D,
                    this.zCoord + 0.5D,
                    this.slots[i]);
                this.worldObj.spawnEntityInWorld(item);
                this.slots[i] = null;
            }
        }
    }

    @Override
    public int getSizeInventory() {
        return this.slots.length;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return slot >= 0 && slot < this.slots.length ? this.slots[slot] : null;
    }

    @Override
    public ItemStack decrStackSize(int slot, int amount) {
        if (slot >= 0 && slot < this.slots.length && this.slots[slot] != null) {
            if (this.slots[slot].stackSize <= amount) {
                ItemStack stack = this.slots[slot];
                this.slots[slot] = null;
                this.markDirty();
                return stack;
            }
            ItemStack part = this.slots[slot].splitStack(amount);
            if (this.slots[slot].stackSize <= 0) {
                this.slots[slot] = null;
            }
            this.markDirty();
            return part;
        }
        return null;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        if (slot >= 0 && slot < this.slots.length) {
            ItemStack stack = this.slots[slot];
            this.slots[slot] = null;
            return stack;
        }
        return null;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        if (slot >= 0 && slot < this.slots.length) {
            this.slots[slot] = stack;
            if (stack != null && stack.stackSize > this.getInventoryStackLimit()) {
                stack.stackSize = this.getInventoryStackLimit();
            }
            this.markDirty();
        }
    }

    @Override
    public String getInventoryName() {
        return "container.villagertradesbackport." + this.kind.name()
            .toLowerCase();
    }

    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return this.worldObj != null && this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord) == this
            && player.getDistanceSq(this.xCoord + 0.5D, this.yCoord + 0.5D, this.zCoord + 0.5D) <= 64.0D;
    }

    @Override
    public void openInventory() {}

    @Override
    public void closeInventory() {}

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        if (slot == 0) {
            return this.isValidSmelt(stack);
        }
        if (slot == 1) {
            return TileEntityFurnace.getItemBurnTime(stack) > 0;
        }
        return false;
    }

    @Override
    public int[] getAccessibleSlotsFromSide(int side) {
        // Same as the vanilla furnace: input from the top, fuel from the sides, output and empty buckets below.
        return side == 1 ? new int[] { 0 } : side == 0 ? new int[] { 2, 1 } : new int[] { 1 };
    }

    @Override
    public boolean canInsertItem(int slot, ItemStack stack, int side) {
        return this.isItemValidForSlot(slot, stack);
    }

    @Override
    public boolean canExtractItem(int slot, ItemStack stack, int side) {
        return slot == 2 || (slot == 1 && side == 0 && stack != null && stack.getItem() == Items.bucket);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        NBTTagList list = tag.getTagList("Items", 10);
        for (int i = 0; i < list.tagCount(); ++i) {
            NBTTagCompound entry = list.getCompoundTagAt(i);
            int slot = entry.getByte("Slot") & 255;
            if (slot >= 0 && slot < this.slots.length) {
                this.slots[slot] = ItemStack.loadItemStackFromNBT(entry);
            }
        }
        this.cookTime = tag.getInteger("CookTime");
        this.burnTime = tag.getInteger("BurnTime");
        this.currentItemBurnTime = tag.getInteger("BurnTimeTotal");
        this.active = tag.getBoolean("Active");
        if (tag.hasKey("MachineKind")) {
            try {
                this.kind = BlockFurnaceMachine.FurnaceKind.valueOf(tag.getString("MachineKind"));
            } catch (IllegalArgumentException ignored) {
                this.kind = BlockFurnaceMachine.FurnaceKind.BLAST_FURNACE;
            }
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < this.slots.length; ++i) {
            if (this.slots[i] != null) {
                NBTTagCompound entry = new NBTTagCompound();
                entry.setByte("Slot", (byte) i);
                this.slots[i].writeToNBT(entry);
                list.appendTag(entry);
            }
        }
        tag.setTag("Items", list);
        tag.setInteger("CookTime", this.cookTime);
        tag.setInteger("BurnTime", this.burnTime);
        tag.setInteger("BurnTimeTotal", this.currentItemBurnTime);
        tag.setBoolean("Active", this.active);
        tag.setString(
            "MachineKind",
            this.kind != null ? this.kind.name() : BlockFurnaceMachine.FurnaceKind.BLAST_FURNACE.name());
    }
}
