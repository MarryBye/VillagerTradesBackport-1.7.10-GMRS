package com.marrybye.villagertradesbackport.common.poi;

import java.util.UUID;

import net.minecraft.nbt.NBTTagCompound;

import com.marrybye.villagertradesbackport.common.trade.VillagerProfession;

public class PoiEntry {

    public final int x;
    public final int y;
    public final int z;
    public VillagerProfession profession;
    public UUID ownerVillagerId;

    public PoiEntry(int x, int y, int z, VillagerProfession profession, UUID ownerVillagerId) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.profession = profession;
        this.ownerVillagerId = ownerVillagerId;
    }

    public boolean isClaimed() {
        return this.ownerVillagerId != null;
    }

    public void writeToNBT(NBTTagCompound tag) {
        tag.setInteger("X", this.x);
        tag.setInteger("Y", this.y);
        tag.setInteger("Z", this.z);
        tag.setString("Profession", this.profession != null ? this.profession.name() : VillagerProfession.NONE.name());
        if (this.ownerVillagerId != null) {
            tag.setLong("OwnerMost", this.ownerVillagerId.getMostSignificantBits());
            tag.setLong("OwnerLeast", this.ownerVillagerId.getLeastSignificantBits());
        }
    }

    public static PoiEntry readFromNBT(NBTTagCompound tag) {
        VillagerProfession profession = VillagerProfession.fromName(tag.getString("Profession"));
        UUID owner = tag.hasKey("OwnerMost") && tag.hasKey("OwnerLeast")
            ? new UUID(tag.getLong("OwnerMost"), tag.getLong("OwnerLeast"))
            : null;
        return new PoiEntry(tag.getInteger("X"), tag.getInteger("Y"), tag.getInteger("Z"), profession, owner);
    }
}
