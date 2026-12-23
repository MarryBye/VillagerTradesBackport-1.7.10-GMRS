package com.marrybye.villagertradesbackport.common.ai;

import java.util.List;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;

import com.marrybye.villagertradesbackport.common.banner.BannerData;
import com.marrybye.villagertradesbackport.common.entity.EntityRaider;
import com.marrybye.villagertradesbackport.common.entity.RaiderData;
import com.marrybye.villagertradesbackport.common.raid.Raid;

/** When the captain of a wave is dead, another raider picks up its banner and takes over. */
public class EntityAIRaidBanner extends EntityAIBase {

    private final EntityCreature mob;
    private EntityItem banner;
    private int nextSearch;

    public EntityAIRaidBanner(EntityCreature mob) {
        this.mob = mob;
        this.setMutexBits(1);
    }

    private boolean canTakeOver() {
        Raid raid = RaiderData.getRaid(this.mob);
        return raid != null && raid.active
            && raid.isOngoing()
            && !(this.mob instanceof EntityRaider && !((EntityRaider) this.mob).canBeLeader())
            && !this.mob.isRiding()
            && !raid.hasLeader(RaiderData.getWave(this.mob));
    }

    @Override
    public boolean shouldExecute() {
        if (this.mob.ticksExisted < this.nextSearch) {
            return false;
        }
        this.nextSearch = this.mob.ticksExisted + 20;
        if (!this.canTakeOver()) {
            return false;
        }
        double range = this.mob.getNavigator()
            .getPathSearchRange();
        @SuppressWarnings("unchecked")
        List<EntityItem> items = this.mob.worldObj
            .getEntitiesWithinAABB(EntityItem.class, this.mob.boundingBox.expand(range, 8.0D, range));
        for (EntityItem item : items) {
            if (item.isEntityAlive() && BannerData.isOminousBanner(item.getEntityItem())
                && this.mob.getNavigator()
                    .tryMoveToEntityLiving(item, 1.15D)) {
                this.banner = item;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean continueExecuting() {
        return this.banner != null && this.banner.isEntityAlive()
            && !this.mob.getNavigator()
                .noPath()
            && this.canTakeOver();
    }

    @Override
    public void resetTask() {
        this.banner = null;
    }

    @Override
    public void updateTask() {
        if (this.banner == null || this.mob.getDistanceSqToEntity(this.banner) > 2.0D + this.mob.width) {
            return;
        }
        Raid raid = RaiderData.getRaid(this.mob);
        if (raid == null) {
            return;
        }
        ItemStack stack = this.banner.getEntityItem();
        if (--stack.stackSize <= 0) {
            this.banner.setDead();
        }
        RaiderData.setLeader(this.mob, true);
        raid.setLeader(this.mob.getUniqueID());
    }
}
