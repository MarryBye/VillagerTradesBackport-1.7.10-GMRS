package com.marrybye.villagertradesbackport.common.banner;

import java.util.Collections;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

public class TileEntityBanner extends TileEntity {

    private int baseColor;
    private boolean standing = true;
    private List<BannerData.Layer> layers = Collections.emptyList();
    private String customName;

    public int getBaseColor() {
        return this.baseColor;
    }

    public boolean isStanding() {
        return this.standing;
    }

    public List<BannerData.Layer> getLayers() {
        return this.layers;
    }

    void setFromStack(ItemStack stack, boolean standing) {
        this.baseColor = BannerData.getBaseColor(stack);
        this.layers = BannerData.getLayers(stack);
        this.customName = stack.hasDisplayName() ? stack.getDisplayName() : null;
        this.standing = standing;
        this.markDirty();
    }

    ItemStack toStack() {
        ItemStack stack = BannerData.create(1, this.baseColor, this.layers);
        if (this.customName != null) {
            stack.setStackDisplayName(this.customName);
        }
        return stack;
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("Base", this.baseColor);
        tag.setBoolean("IsStanding", this.standing);
        tag.setTag("Patterns", BannerData.writeLayers(this.layers));
        if (this.customName != null) {
            tag.setString("CustomName", this.customName);
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.baseColor = tag.getInteger("Base") & 15;
        this.standing = tag.getBoolean("IsStanding");
        this.layers = BannerData.readLayers(tag.getTagList("Patterns", 10));
        this.customName = tag.hasKey("CustomName") ? tag.getString("CustomName") : null;
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        this.writeToNBT(tag);
        return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 0, tag);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
        this.readFromNBT(packet.func_148857_g());
    }

    @Override
    public boolean canUpdate() {
        return false;
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return AxisAlignedBB.getBoundingBox(
            this.xCoord,
            this.yCoord - 1,
            this.zCoord,
            this.xCoord + 1,
            this.yCoord + 2,
            this.zCoord + 1);
    }
}
