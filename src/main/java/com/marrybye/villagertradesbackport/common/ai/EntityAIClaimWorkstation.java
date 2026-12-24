package com.marrybye.villagertradesbackport.common.ai;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.passive.EntityVillager;

import com.marrybye.villagertradesbackport.Config;
import com.marrybye.villagertradesbackport.api.VillagerProfession;
import com.marrybye.villagertradesbackport.common.data.VillagerDataIEEP;
import com.marrybye.villagertradesbackport.common.poi.PoiEntry;
import com.marrybye.villagertradesbackport.common.poi.WorkstationPoiData;
import com.marrybye.villagertradesbackport.common.raid.VillageRaids;
import com.marrybye.villagertradesbackport.common.trade.VillagerTradeManager;
import com.marrybye.villagertradesbackport.common.trade.WorkstationRegistry;

/**
 * Moves an adult unemployed villager (or a villager keeping a locked profession after its workstation broke) to a
 * nearby free workstation from the POI index and claims it.
 */
public class EntityAIClaimWorkstation extends EntityAIBase {

    private static final double SEARCH_RADIUS = 40.0D;
    private static final double CLAIM_DISTANCE_SQ = 6.25D;
    private static final int UNREACHABLE_RETRY_TICKS = 2400;

    private final EntityVillager villager;
    private PoiEntry target;
    private int nextAttemptTick;
    private int ticksTrying;
    private int stuckTicks;
    /** Workstations this villager failed to reach, with the tick at which it may try them again. */
    private final Map<Long, Integer> unreachable = new HashMap<Long, Integer>();

    public EntityAIClaimWorkstation(EntityVillager villager) {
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
        if (!Config.enableTrading || !Config.enableWorkstationClaiming) {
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
            this.scheduleRetry(80, 160);
            return false;
        }
        if (data.hasJobSite()) {
            if (!data.isJobSiteInCurrentDimension()) {
                VillagerTradeManager.handleJobSiteLost(this.villager);
            } else {
                int jx = data.getJobSiteX();
                int jy = data.getJobSiteY();
                int jz = data.getJobSiteZ();
                if (!this.villager.worldObj.blockExists(jx, jy, jz)) {
                    this.scheduleRetry(40, 80);
                    return false;
                }
                Block block = this.villager.worldObj.getBlock(jx, jy, jz);
                int meta = this.villager.worldObj.getBlockMetadata(jx, jy, jz);
                VillagerProfession actual = WorkstationRegistry.getProfession(block, meta);
                if (actual == null || actual != data.getProfession()
                    || !VillagerTradeManager.confirmJobSiteOwnership(this.villager)) {
                    VillagerTradeManager.handleJobSiteLost(this.villager);
                } else {
                    this.scheduleRetry(160, 260);
                    return false;
                }
            }
        }
        VillagerProfession profession = data.getProfession();
        if (profession == VillagerProfession.NITWIT) {
            this.scheduleRetry(160, 260);
            return false;
        }
        if (profession.isRealProfession() && !WorkstationRegistry.hasWorkstation(profession)) {
            // Working without a workstation, for example a villager of another mod.
            this.scheduleRetry(160, 260);
            return false;
        }
        boolean resetFreshProfession = profession.isRealProfession() && data.getXp() == 0;
        VillagerProfession required = profession.isRealProfession() && !resetFreshProfession ? profession : null;
        WorkstationPoiData poi = WorkstationPoiData.get(this.villager.worldObj);
        if (poi == null) {
            this.scheduleRetry(80, 160);
            return false;
        }
        PoiEntry entry = poi.findNearestUnclaimed(
            this.villager.worldObj,
            this.villager.posX,
            this.villager.posY,
            this.villager.posZ,
            (int) SEARCH_RADIUS,
            required,
            this.villager.getUniqueID(),
            this.getUnreachable());
        if (entry == null) {
            poi.requestScanAround(
                this.villager.worldObj,
                this.villager.posX,
                this.villager.posY,
                this.villager.posZ,
                (int) SEARCH_RADIUS);
            this.scheduleRetry(80, 160);
            return false;
        }
        // A fresh 1.7.10 villager (0 XP) switches to the workstation profession only when it actually claims one;
        // otherwise it keeps its original profession and trades (important for legacy worlds).
        this.target = entry;
        this.ticksTrying = 0;
        this.stuckTicks = 0;
        return true;
    }

    @Override
    public void startExecuting() {
        if (this.target == null) {
            return;
        }
        if (this.isWithinClaimRange()) {
            this.tryClaimCurrentTarget();
            return;
        }
        if (!this.tryMoveToTarget()) {
            this.giveUpTarget();
        }
    }

    private Set<Long> getUnreachable() {
        Iterator<Integer> iterator = this.unreachable.values()
            .iterator();
        while (iterator.hasNext()) {
            if (this.villager.ticksExisted >= iterator.next()) {
                iterator.remove();
            }
        }
        return this.unreachable.keySet();
    }

    /** Skips the current target for a while so that the next attempt picks another workstation. */
    private void giveUpTarget() {
        this.unreachable.put(
            WorkstationPoiData.posKey(this.target.x, this.target.y, this.target.z),
            this.villager.ticksExisted + UNREACHABLE_RETRY_TICKS);
        this.target = null;
    }

    private boolean isWithinClaimRange() {
        return this.villager.getDistanceSq(this.target.x + 0.5D, this.target.y + 0.5D, this.target.z + 0.5D)
            <= CLAIM_DISTANCE_SQ;
    }

    private boolean tryClaimCurrentTarget() {
        WorkstationPoiData poi = WorkstationPoiData.get(this.villager.worldObj);
        if (poi == null) {
            return false;
        }
        PoiEntry current = poi.getPoiAt(this.villager.worldObj, this.target.x, this.target.y, this.target.z);
        if (current == null) {
            return false;
        }
        VillagerTradeManager.claimWorkstation(this.villager, current);
        this.target = null;
        return true;
    }

    /** Paths to a standable position next to the workstation instead of its solid block centre. */
    private boolean tryMoveToTarget() {
        if (this.target == null || this.villager.getNavigator() == null) {
            return false;
        }
        int x = this.target.x;
        int y = this.target.y;
        int z = this.target.z;
        if (VillagerPath.moveCloser(this.villager, x, y, z, 0.6D)) {
            return true;
        }
        int[][] neighbours = new int[][] { { x + 1, y, z }, { x - 1, y, z }, { x, y, z + 1 }, { x, y, z - 1 },
            { x + 1, y + 1, z }, { x - 1, y + 1, z }, { x, y + 1, z + 1 }, { x, y + 1, z - 1 } };
        for (int[] pos : neighbours) {
            if (!this.isStandable(pos[0], pos[1], pos[2])) {
                continue;
            }
            if (this.villager.getNavigator()
                .tryMoveToXYZ(pos[0] + 0.5D, pos[1], pos[2] + 0.5D, 0.6D)) {
                return true;
            }
        }
        return this.villager.getNavigator()
            .tryMoveToXYZ(x + 0.5D, y + 1, z + 0.5D, 0.6D);
    }

    private boolean isStandable(int x, int y, int z) {
        if (!this.villager.worldObj.blockExists(x, y - 1, z)) {
            return false;
        }
        if (!this.villager.worldObj.getBlock(x, y, z)
            .isAir(this.villager.worldObj, x, y, z)) {
            return false;
        }
        if (!this.villager.worldObj.getBlock(x, y + 1, z)
            .isAir(this.villager.worldObj, x, y + 1, z)) {
            return false;
        }
        return !this.villager.worldObj.getBlock(x, y - 1, z)
            .isAir(this.villager.worldObj, x, y - 1, z);
    }

    @Override
    public boolean continueExecuting() {
        if (this.target == null) {
            return false;
        }
        if (this.villager.worldObj == null || this.villager.worldObj.isRemote
            || !this.villager.isEntityAlive()
            || this.villager.isChild()
            || this.villager.isTrading()
            || VillagerTradeManager.isTradeLocked(this.villager)
            || VillageRaids.isUnderRaid(this.villager)) {
            return false;
        }
        WorkstationPoiData poi = WorkstationPoiData.get(this.villager.worldObj);
        if (poi == null) {
            return false;
        }
        PoiEntry current = poi.getPoiAt(this.villager.worldObj, this.target.x, this.target.y, this.target.z);
        if (current == null) {
            return false;
        }
        if (this.isWithinClaimRange()) {
            this.tryClaimCurrentTarget();
            return false;
        }
        if (++this.ticksTrying > 600) {
            this.giveUpTarget();
            return false;
        }
        if (this.villager.getNavigator()
            .noPath()) {
            if (VillagerPath.moveCloser(this.villager, this.target.x, this.target.y, this.target.z, 0.6D)) {
                return true;
            }
            if (++this.stuckTicks > 80) {
                this.giveUpTarget();
                return false;
            }
            if (this.stuckTicks % 20 == 0) {
                this.tryMoveToTarget();
            }
        } else {
            this.stuckTicks = 0;
        }
        return true;
    }

    @Override
    public void resetTask() {
        this.target = null;
        if (this.villager.getNavigator() != null) {
            this.villager.getNavigator()
                .clearPathEntity();
        }
        this.scheduleRetry(80, 160);
    }

    @Override
    public boolean isInterruptible() {
        return true;
    }
}
