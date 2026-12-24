package com.marrybye.villagertradesbackport.common.ai;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.village.MerchantRecipeList;

import com.marrybye.villagertradesbackport.Config;
import com.marrybye.villagertradesbackport.api.VillagerProfession;
import com.marrybye.villagertradesbackport.common.data.VillagerDataIEEP;
import com.marrybye.villagertradesbackport.common.raid.VillageRaids;
import com.marrybye.villagertradesbackport.common.trade.VillagerTradeManager;
import com.marrybye.villagertradesbackport.common.trade.WorkstationRegistry;
import com.marrybye.villagertradesbackport.mixins.AccessorEntityVillager;

/**
 * During work hours a villager walks to its claimed workstation and restocks its trades up to the configured number
 * of times per day (with the 1.14+ 2400-tick cooldown between restocks). Also drives light gossip sharing and the
 * Hero of the Village gift check while idle.
 */
public class EntityAIWorkAtStation extends EntityAIBase {

    private static final double WORK_DISTANCE_SQ = 6.25D;
    /** Villagers that fled farther than this return even without anything to restock. */
    private static final double FAR_FROM_WORK_SQ = 32.0D * 32.0D;
    private static final long WORK_START = 2000L;
    private static final long WORK_END = 9000L;
    private static final long RESTOCK_COOLDOWN = 2400L;

    private final EntityVillager villager;
    private int nextAttemptTick;
    /** Only walking back to the workplace, not restocking. */
    private boolean returning;
    private int ticksTrying;
    private int stuckTicks;
    private int jobX;
    private int jobY;
    private int jobZ;

    public EntityAIWorkAtStation(EntityVillager villager) {
        this.villager = villager;
        this.setMutexBits(3);
    }

    private void scheduleRetry(int min, int max) {
        this.nextAttemptTick = this.villager.ticksExisted + min
            + this.villager.getRNG()
                .nextInt(Math.max(1, max - min + 1))
            + (this.villager.getEntityId() & 31);
    }

    @Override
    public boolean shouldExecute() {
        if (this.villager.worldObj == null || this.villager.worldObj.isRemote) {
            return false;
        }
        if (!Config.enableTrading) {
            return false;
        }
        if (!VillagerTradeManager.isCustomizableVillager(this.villager) || this.villager.isChild()
            || this.villager.isTrading()
            || !this.villager.isEntityAlive()
            || VillageRaids.isUnderRaid(this.villager)) {
            return false;
        }
        if (VillagerTradeManager.isTradeLocked(this.villager)) {
            return false;
        }
        if (this.villager.ticksExisted < this.nextAttemptTick) {
            return false;
        }
        VillagerTradeManager.ensureInitialized(this.villager);
        VillagerDataIEEP data = VillagerTradeManager.getData(this.villager);
        if (!data.isManaged()) {
            this.scheduleRetry(120, 200);
            return false;
        }
        long worldTime = this.villager.worldObj.getWorldTime();
        VillagerTradeManager.handleDailyReset(this.villager);
        VillagerTradeManager.maybeDecayGossip(this.villager, worldTime);

        if (Config.enableGossipSharing && this.villager.getRNG()
            .nextInt(40) == 0) {
            this.tryShareGossip();
        }
        VillagerTradeManager.tryGiveHeroGift(this.villager);

        VillagerProfession profession = data.getProfession();
        if (!profession.isRealProfession() || !data.hasJobSite() && WorkstationRegistry.hasWorkstation(profession)) {
            this.scheduleRetry(100, 200);
            return false;
        }
        if (!Config.enableRestocking) {
            this.scheduleRetry(100, 200);
            return false;
        }
        this.returning = data.hasJobSite() && this.isFarFromWork(data);
        if (!this.returning && data.getRestocksToday() >= Config.restocksPerDay) {
            this.scheduleRetry(200, 320);
            return false;
        }
        long dayTime = worldTime % 24000L;
        if (dayTime < WORK_START || dayTime > WORK_END) {
            this.scheduleRetry(60, 100);
            return false;
        }
        if (!this.returning && data.getRestocksToday() > 0
            && worldTime <= data.getLastRestockTick() + RESTOCK_COOLDOWN) {
            this.scheduleRetry(60, 100);
            return false;
        }
        MerchantRecipeList buyList = ((AccessorEntityVillager) this.villager).getBuyingList();
        if (!this.returning && (buyList == null || !VillagerTradeManager.needsRestock(buyList))) {
            this.scheduleRetry(160, 260);
            return false;
        }
        if (!data.hasJobSite()) {
            VillagerTradeManager.restock(this.villager);
            this.scheduleRetry(200, 320);
            return false;
        }
        if (!data.isJobSiteInCurrentDimension()) {
            VillagerTradeManager.handleJobSiteLost(this.villager);
            return false;
        }
        int x = data.getJobSiteX();
        int y = data.getJobSiteY();
        int z = data.getJobSiteZ();
        if (!this.villager.worldObj.blockExists(x, y, z)) {
            this.scheduleRetry(60, 100);
            return false;
        }
        Block block = this.villager.worldObj.getBlock(x, y, z);
        int meta = this.villager.worldObj.getBlockMetadata(x, y, z);
        if (WorkstationRegistry.getProfession(block, meta) != profession) {
            VillagerTradeManager.handleJobSiteLost(this.villager);
            return false;
        }
        this.jobX = x;
        this.jobY = y;
        this.jobZ = z;
        this.ticksTrying = 0;
        this.stuckTicks = 0;
        return true;
    }

    private boolean isFarFromWork(VillagerDataIEEP data) {
        return data.isJobSiteInCurrentDimension()
            && this.villager.getDistanceSq(data.getJobSiteX(), data.getJobSiteY(), data.getJobSiteZ())
                > FAR_FROM_WORK_SQ;
    }

    private void tryShareGossip() {
        List<?> nearby = this.villager.worldObj
            .getEntitiesWithinAABB(EntityVillager.class, this.villager.boundingBox.expand(4.0D, 3.0D, 4.0D));
        for (Object obj : nearby) {
            if (!(obj instanceof EntityVillager) || obj == this.villager) {
                continue;
            }
            EntityVillager other = (EntityVillager) obj;
            if (other.isEntityAlive() && VillagerTradeManager.isCustomizableVillager(other)) {
                if (VillagerTradeManager.shareGossip(this.villager, other)) {
                    return;
                }
            }
        }
    }

    @Override
    public void startExecuting() {
        if (!this.tryMoveToWorkstation()) {
            this.scheduleRetry(60, 120);
        }
    }

    private boolean tryMoveToWorkstation() {
        if (this.villager.getNavigator() == null) {
            return false;
        }
        if (this.villager.getDistanceSq(this.jobX + 0.5D, this.jobY + 0.5D, this.jobZ + 0.5D) <= WORK_DISTANCE_SQ) {
            return true;
        }
        if (VillagerPath.moveCloser(this.villager, this.jobX, this.jobY, this.jobZ, 0.6D)) {
            return true;
        }
        int[][] neighbours = new int[][] { { this.jobX + 1, this.jobY, this.jobZ },
            { this.jobX - 1, this.jobY, this.jobZ }, { this.jobX, this.jobY, this.jobZ + 1 },
            { this.jobX, this.jobY, this.jobZ - 1 }, { this.jobX + 1, this.jobY + 1, this.jobZ },
            { this.jobX - 1, this.jobY + 1, this.jobZ }, { this.jobX, this.jobY + 1, this.jobZ + 1 },
            { this.jobX, this.jobY + 1, this.jobZ - 1 } };
        for (int[] pos : neighbours) {
            if (!this.villager.worldObj.blockExists(pos[0], pos[1], pos[2])) {
                continue;
            }
            if (!this.villager.worldObj.getBlock(pos[0], pos[1], pos[2])
                .isAir(this.villager.worldObj, pos[0], pos[1], pos[2])) {
                continue;
            }
            if (!this.villager.worldObj.getBlock(pos[0], pos[1] + 1, pos[2])
                .isAir(this.villager.worldObj, pos[0], pos[1] + 1, pos[2])) {
                continue;
            }
            if (this.villager.getNavigator()
                .tryMoveToXYZ(pos[0] + 0.5D, pos[1], pos[2] + 0.5D, 0.6D)) {
                return true;
            }
        }
        return this.villager.getNavigator()
            .tryMoveToXYZ(this.jobX + 0.5D, this.jobY + 1, this.jobZ + 0.5D, 0.6D);
    }

    @Override
    public boolean continueExecuting() {
        if (this.villager.worldObj == null || this.villager.worldObj.isRemote
            || !this.villager.isEntityAlive()
            || this.villager.isChild()
            || this.villager.isTrading()
            || VillagerTradeManager.isTradeLocked(this.villager)
            || VillageRaids.isUnderRaid(this.villager)) {
            return false;
        }
        if (this.returning && VillagerPath.isInRange(this.villager, this.jobX, this.jobY, this.jobZ)) {
            return false;
        }
        if (this.villager.getDistanceSq(this.jobX + 0.5D, this.jobY + 0.5D, this.jobZ + 0.5D) <= WORK_DISTANCE_SQ) {
            VillagerTradeManager.restockAtWorkstation(this.villager, this.jobX, this.jobY, this.jobZ);
            return false;
        }
        if (++this.ticksTrying > 600) {
            return false;
        }
        if (this.villager.getNavigator()
            .noPath()) {
            if (VillagerPath.moveCloser(this.villager, this.jobX, this.jobY, this.jobZ, 0.6D)) {
                return true;
            }
            if (++this.stuckTicks > 80) {
                return false;
            }
            if (this.stuckTicks % 20 == 0) {
                this.tryMoveToWorkstation();
            }
        } else {
            this.stuckTicks = 0;
        }
        return true;
    }

    @Override
    public void resetTask() {
        if (this.villager.getNavigator() != null) {
            this.villager.getNavigator()
                .clearPathEntity();
        }
        this.scheduleRetry(40, 80);
    }

    @Override
    public boolean isInterruptible() {
        return true;
    }
}
