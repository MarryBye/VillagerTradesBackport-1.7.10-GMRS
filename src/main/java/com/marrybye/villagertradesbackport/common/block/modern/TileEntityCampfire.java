package com.marrybye.villagertradesbackport.common.block.modern;

import java.util.Random;

import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;

/** The food on a campfire. */
public class TileEntityCampfire extends TileEntity {

    public static final int SLOTS = 4;
    private static final int COOKING_TICKS = 600;
    /** Distance of the food from the middle of the block. */
    public static final float DISTANCE = 0.3125F;

    private final ItemStack[] items = new ItemStack[SLOTS];
    private final int[] progress = new int[SLOTS];

    /** Result of cooking, or null when it is no food. 1.7.10 has no recipes for campfires, but those of furnaces. */
    static ItemStack getResult(ItemStack stack) {
        ItemStack result = FurnaceRecipes.smelting()
            .getSmeltingResult(stack);
        return result != null && result.getItem() instanceof ItemFood ? result : null;
    }

    public ItemStack getItem(int slot) {
        return this.items[slot];
    }

    /** Puts one item on the fire. */
    boolean add(ItemStack stack) {
        for (int slot = 0; slot < SLOTS; ++slot) {
            if (this.items[slot] == null) {
                this.items[slot] = stack.copy();
                this.items[slot].stackSize = 1;
                this.progress[slot] = 0;
                this.sync();
                return true;
            }
        }
        return false;
    }

    void dropAll() {
        for (int slot = 0; slot < SLOTS; ++slot) {
            if (this.items[slot] != null) {
                BlockCampfire.drop(this.worldObj, this.xCoord, this.yCoord, this.zCoord, this.items[slot]);
                this.items[slot] = null;
            }
        }
        this.sync();
    }

    private void sync() {
        this.markDirty();
        this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
    }

    @Override
    public void updateEntity() {
        boolean lit = BlockCampfire.isLit(this.getBlockMetadata());
        if (this.worldObj.isRemote) {
            if (lit) {
                this.spawnSmoke(this.worldObj.rand);
            }
            return;
        }
        for (int slot = 0; slot < SLOTS; ++slot) {
            if (this.items[slot] == null) {
                continue;
            }
            if (!lit) {
                this.progress[slot] = Math.max(0, this.progress[slot] - 2);
            } else if (++this.progress[slot] >= COOKING_TICKS) {
                ItemStack result = getResult(this.items[slot]);
                BlockCampfire.drop(
                    this.worldObj,
                    this.xCoord,
                    this.yCoord,
                    this.zCoord,
                    result != null ? result.copy() : this.items[slot]);
                this.items[slot] = null;
                this.sync();
            }
        }
    }

    private void spawnSmoke(Random random) {
        if (random.nextFloat() < 0.11F) {
            for (int i = 0; i < random.nextInt(2) + 2; ++i) {
                this.worldObj.spawnParticle(
                    "largesmoke",
                    this.xCoord + 0.5D + random.nextDouble() / 3.0D * (random.nextBoolean() ? 1 : -1),
                    this.yCoord + random.nextDouble() + random.nextDouble(),
                    this.zCoord + 0.5D + random.nextDouble() / 3.0D * (random.nextBoolean() ? 1 : -1),
                    0.0D,
                    0.07D,
                    0.0D);
            }
        }
        for (int slot = 0; slot < SLOTS; ++slot) {
            if (this.items[slot] == null || random.nextFloat() >= 0.2F) {
                continue;
            }
            int direction = slot + this.getBlockMetadata() & 3;
            int clockwise = direction + 1 & 3;
            for (int i = 0; i < 4; ++i) {
                this.worldObj.spawnParticle(
                    "smoke",
                    this.xCoord + 0.5D + (Direction.offsetX[clockwise] - Direction.offsetX[direction]) * DISTANCE,
                    this.yCoord + 0.5D,
                    this.zCoord + 0.5D + (Direction.offsetZ[clockwise] - Direction.offsetZ[direction]) * DISTANCE,
                    0.0D,
                    5.0E-4D,
                    0.0D);
            }
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        NBTTagList list = tag.getTagList("Items", 10);
        for (int slot = 0; slot < SLOTS; ++slot) {
            this.items[slot] = null;
        }
        for (int i = 0; i < list.tagCount(); ++i) {
            NBTTagCompound entry = list.getCompoundTagAt(i);
            int slot = entry.getByte("Slot") & 3;
            this.items[slot] = ItemStack.loadItemStackFromNBT(entry);
            this.progress[slot] = entry.getInteger("Progress");
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        NBTTagList list = new NBTTagList();
        for (int slot = 0; slot < SLOTS; ++slot) {
            if (this.items[slot] != null) {
                NBTTagCompound entry = new NBTTagCompound();
                this.items[slot].writeToNBT(entry);
                entry.setByte("Slot", (byte) slot);
                entry.setInteger("Progress", this.progress[slot]);
                list.appendTag(entry);
            }
        }
        tag.setTag("Items", list);
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        this.writeToNBT(tag);
        return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 0, tag);
    }

    @Override
    public void onDataPacket(NetworkManager manager, S35PacketUpdateTileEntity packet) {
        this.readFromNBT(packet.func_148857_g());
    }
}
