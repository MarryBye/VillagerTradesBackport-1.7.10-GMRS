package com.marrybye.villagertradesbackport.common.block;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.villagertradesbackport.common.entity.RaiderData;
import com.marrybye.villagertradesbackport.common.network.ModNetwork;
import com.marrybye.villagertradesbackport.common.raid.VillageRaids;

/** 26.4 BellBlockEntity: a ringing bell makes nearby raiders glow and warns the villagers. */
public class TileEntityBell extends TileEntity {

    private static final int EVENT_RING = 1;
    private static final int SHAKE_TICKS = 50;
    private static final int TICKS_BEFORE_RESONATION = 5;
    private static final int RESONATION_TICKS = 40;
    private static final int GLOW_TICKS = 60;
    private static final double HEAR_RADIUS = 32.0D;
    private static final double HIGHLIGHT_RADIUS = 48.0D;
    private static final int PARTICLE_COLOR = 16700985;

    private boolean powered;
    private long lastRing = -1L;
    private int ticks;
    private boolean shaking;
    private ForgeDirection swing = ForgeDirection.NORTH;
    private boolean resonating;
    private int resonationTicks;
    private List<EntityLivingBase> nearby = new ArrayList<EntityLivingBase>();

    /** @return whether a redstone signal has just arrived */
    boolean updatePower(boolean signal) {
        boolean rising = signal && !this.powered;
        if (signal != this.powered) {
            this.powered = signal;
            this.markDirty();
        }
        return rising;
    }

    /** An arrow reports the same hit more than once. */
    boolean wasRungNow() {
        return this.lastRing == this.worldObj.getTotalWorldTime();
    }

    void ring(ForgeDirection side) {
        this.lastRing = this.worldObj.getTotalWorldTime();
        this.worldObj
            .addBlockEvent(this.xCoord, this.yCoord, this.zCoord, this.getBlockType(), EVENT_RING, side.ordinal());
    }

    /** Side that was hit while the bell swings, otherwise null. */
    public ForgeDirection getSwing() {
        return this.shaking ? this.swing : null;
    }

    public int getSwingTicks() {
        return this.ticks;
    }

    @Override
    public boolean receiveClientEvent(int id, int value) {
        if (id != EVENT_RING) {
            return super.receiveClientEvent(id, value);
        }
        this.findNearbyEntities();
        VillageRaids.alarm(this.worldObj, this.xCoord + 0.5D, this.yCoord + 0.5D, this.zCoord + 0.5D);
        this.resonationTicks = 0;
        this.swing = ForgeDirection.getOrientation(value);
        this.ticks = 0;
        this.shaking = true;
        return true;
    }

    @Override
    public void updateEntity() {
        if (this.shaking && ++this.ticks >= SHAKE_TICKS) {
            this.shaking = false;
            this.ticks = 0;
        }
        if (this.ticks >= TICKS_BEFORE_RESONATION && this.resonationTicks == 0 && this.areRaidersNearby()) {
            this.resonating = true;
            if (!this.worldObj.isRemote) {
                this.worldObj.playSoundEffect(
                    this.xCoord + 0.5D,
                    this.yCoord + 0.5D,
                    this.zCoord + 0.5D,
                    "villagertradesbackport:block.bell.resonate",
                    1.0F,
                    1.0F);
            }
        }
        if (this.resonating) {
            if (this.resonationTicks < RESONATION_TICKS) {
                this.resonationTicks++;
            } else {
                this.resonating = false;
                this.showRaiders();
            }
        }
        if (!this.shaking && !this.resonating && !this.nearby.isEmpty()) {
            this.nearby.clear();
        }
    }

    @SuppressWarnings("unchecked")
    private void findNearbyEntities() {
        this.nearby = new ArrayList<EntityLivingBase>(
            this.worldObj.getEntitiesWithinAABB(
                EntityLivingBase.class,
                AxisAlignedBB
                    .getBoundingBox(
                        this.xCoord,
                        this.yCoord,
                        this.zCoord,
                        this.xCoord + 1.0D,
                        this.yCoord + 1.0D,
                        this.zCoord + 1.0D)
                    .expand(HIGHLIGHT_RADIUS, HIGHLIGHT_RADIUS, HIGHLIGHT_RADIUS)));
    }

    private boolean isWithin(EntityLivingBase entity, double radius) {
        return entity.getDistanceSq(this.xCoord + 0.5D, this.yCoord + 0.5D, this.zCoord + 0.5D) < radius * radius;
    }

    private boolean isRaiderWithin(EntityLivingBase entity, double radius) {
        return entity.isEntityAlive() && RaiderData.isRaider(entity) && this.isWithin(entity, radius);
    }

    private boolean areRaidersNearby() {
        for (EntityLivingBase entity : this.nearby) {
            if (this.isRaiderWithin(entity, HEAR_RADIUS)) {
                return true;
            }
        }
        return false;
    }

    private void showRaiders() {
        List<EntityLivingBase> raiders = new ArrayList<EntityLivingBase>();
        int inRange = 0;
        for (EntityLivingBase entity : this.nearby) {
            if (this.isWithin(entity, HIGHLIGHT_RADIUS)) {
                inRange++;
            }
            if (this.isRaiderWithin(entity, HIGHLIGHT_RADIUS)) {
                raiders.add(entity);
            }
        }
        if (this.worldObj.isRemote) {
            this.spawnParticles(raiders, Math.max(3, Math.min(15, (inRange - 21) / -2)));
        } else if (!raiders.isEmpty()) {
            ModNetwork.sendGlow(this, raiders, GLOW_TICKS);
        }
    }

    /** Sparks at the bell point towards every raider. */
    private void spawnParticles(List<EntityLivingBase> raiders, int count) {
        int color = PARTICLE_COLOR;
        for (EntityLivingBase raider : raiders) {
            double dx = raider.posX - this.xCoord;
            double dz = raider.posZ - this.zCoord;
            double distance = Math.max(0.01D, Math.sqrt(dx * dx + dz * dz));
            for (int i = 0; i < count; ++i) {
                color += 5;
                this.worldObj.spawnParticle(
                    "mobSpell",
                    this.xCoord + 0.5D + dx / distance,
                    this.yCoord + 0.5D,
                    this.zCoord + 0.5D + dz / distance,
                    (color >> 16 & 255) / 255.0D,
                    (color >> 8 & 255) / 255.0D,
                    (color & 255) / 255.0D);
            }
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.powered = tag.getBoolean("Powered");
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setBoolean("Powered", this.powered);
    }
}
