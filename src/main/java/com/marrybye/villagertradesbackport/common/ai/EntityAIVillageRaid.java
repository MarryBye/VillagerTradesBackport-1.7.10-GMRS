package com.marrybye.villagertradesbackport.common.ai;

import java.util.List;

import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Items;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.api.VillageRaid;
import com.marrybye.villagertradesbackport.common.block.BlockBell;
import com.marrybye.villagertradesbackport.common.block.TileEntityBell;
import com.marrybye.villagertradesbackport.common.data.VillagerDataIEEP;
import com.marrybye.villagertradesbackport.common.raid.VillageLocator;
import com.marrybye.villagertradesbackport.common.raid.VillageRaids;

/**
 * What villagers do around a raid, port of the PRE_RAID, RAID and HIDE activities of 26.4 VillagerGoalPackages: they
 * gather at the bell and ring it while the attackers are on their way, hide in the houses during the raid and
 * celebrate outside after a victory. A bell without a raid sends them into the houses for a short time.
 */
public class EntityAIVillageRaid extends EntityAIBase {

    /** Walking speed of villagers here; the factors below are those of 26.4. */
    private static final double SPEED = 0.6D;
    private static final double GATHER_SPEED = SPEED * 1.5D;
    private static final double RAID_HIDE_SPEED = SPEED * 1.4D;
    private static final double BELL_HIDE_SPEED = SPEED * 1.25D;

    private static final int RAID_HIDE_RADIUS = 24;
    private static final int BELL_HIDE_RADIUS = 32;
    private static final double MEETING_POINT_RADIUS = 48.0D;
    private static final double BELL_RING_DISTANCE = 3.0D;
    /** The sound of a bell is forgotten after this time. */
    private static final int BELL_MEMORY_TICKS = 300;
    /** Time in the hiding place after which a villager calms down when there is no raid. */
    private static final int HIDDEN_TICKS = 300;
    private static final int CHECK_INTERVAL = 20;
    /** Time after which a villager looks for another house when it cannot get into this one. */
    private static final int GIVE_UP_TICKS = 300;

    private enum Mode {
        GATHER,
        HIDE_FROM_RAID,
        HIDE_FROM_BELL,
        CELEBRATE
    }

    private final EntityVillager villager;
    private Mode mode;
    private int nextCheck;
    private int nextStep;
    private int[] shelter;
    private int shelterTicks;
    private int hiddenTicks;

    public EntityAIVillageRaid(EntityVillager villager) {
        this.villager = villager;
        this.setMutexBits(1);
    }

    private Mode chooseMode() {
        World world = this.villager.worldObj;
        VillageRaid raid = VillageRaids.get(world, this.villager.posX, this.villager.posZ);
        if (raid != null) {
            switch (raid.getPhase()) {
                case PREPARING:
                    // Without a bell there is nothing to gather at.
                    return this.findBell() != null ? Mode.GATHER : Mode.HIDE_FROM_RAID;
                case ACTIVE:
                    return Mode.HIDE_FROM_RAID;
                case WON:
                    return Mode.CELEBRATE;
                default:
                    break;
            }
        }
        VillagerDataIEEP data = VillagerDataIEEP.get(this.villager);
        long sinceBell = world.getTotalWorldTime() - data.getHeardBellTick();
        return data.getHeardBellTick() > 0L && sinceBell >= 0L && sinceBell < BELL_MEMORY_TICKS ? Mode.HIDE_FROM_BELL
            : null;
    }

    private TileEntityBell findBell() {
        return VillageRaids.findBell(
            this.villager.worldObj,
            this.villager.posX,
            this.villager.posY,
            this.villager.posZ,
            MEETING_POINT_RADIUS);
    }

    /** The mode is only looked up once a second, spread over the villagers. */
    private boolean updateMode() {
        if (this.villager.ticksExisted >= this.nextCheck) {
            this.nextCheck = this.villager.ticksExisted + CHECK_INTERVAL
                + this.villager.getRNG()
                    .nextInt(5);
            Mode current = this.chooseMode();
            if (current != this.mode) {
                this.mode = current;
                this.nextStep = 0;
                this.hiddenTicks = 0;
            }
        }
        return this.mode != null && !this.villager.isTrading();
    }

    @Override
    public boolean shouldExecute() {
        return this.updateMode();
    }

    @Override
    public boolean continueExecuting() {
        return this.updateMode();
    }

    @Override
    public void startExecuting() {
        this.nextStep = 0;
    }

    @Override
    public void resetTask() {
        this.villager.getNavigator()
            .clearPathEntity();
    }

    @Override
    public void updateTask() {
        switch (this.mode) {
            case GATHER:
                this.gather();
                break;
            case HIDE_FROM_RAID:
                this.hide(RAID_HIDE_RADIUS, RAID_HIDE_SPEED);
                break;
            case HIDE_FROM_BELL:
                this.hide(BELL_HIDE_RADIUS, BELL_HIDE_SPEED);
                if (this.hiddenTicks > HIDDEN_TICKS) {
                    VillagerDataIEEP.get(this.villager)
                        .setHeardBellTick(0L);
                }
                break;
            default:
                this.celebrate();
                break;
        }
    }

    /** 26.4 RingBell with a chance of 5 percent per tick, and a walk to the meeting point or around it. */
    private void gather() {
        TileEntityBell bell = this.findBell();
        if (bell == null) {
            return;
        }
        World world = this.villager.worldObj;
        double distance = bell.getDistanceFrom(this.villager.posX, this.villager.posY, this.villager.posZ);
        if (distance <= BELL_RING_DISTANCE * BELL_RING_DISTANCE && world.rand.nextFloat() > 0.95F) {
            BlockBell.ringBell(world, bell.xCoord, bell.yCoord, bell.zCoord);
        }
        if (!this.isTimeForStep()) {
            return;
        }
        if (world.rand.nextInt(8) < 2) {
            this.stroll(GATHER_SPEED);
        } else if (distance > BELL_RING_DISTANCE * BELL_RING_DISTANCE) {
            this.walkTo(bell.xCoord, bell.yCoord, bell.zCoord, GATHER_SPEED);
        }
    }

    /** 26.4 LocateHidingPlace; inside, villagers keep walking around as in InsideBrownianWalk. */
    private void hide(int radius, double speed) {
        if (this.shelter == null || ++this.shelterTicks > GIVE_UP_TICKS && !this.isInShelter()) {
            this.chooseShelter(radius);
        }
        if (this.shelter == null) {
            if (this.isTimeForStep()) {
                this.stroll(speed);
            }
            return;
        }
        if (this.isInShelter()) {
            this.hiddenTicks++;
            if (this.isTimeForStep()) {
                this.walkInside();
            }
        } else if (this.isTimeForStep()) {
            this.walkTo(this.shelter[0], this.shelter[1], this.shelter[2], speed);
        }
    }

    private void chooseShelter(int radius) {
        this.shelterTicks = 0;
        List<int[]> shelters = VillageLocator
            .findShelters(this.villager.worldObj, this.villager.posX, this.villager.posY, this.villager.posZ, radius);
        this.shelter = shelters.isEmpty() ? null
            : shelters.get(
                this.villager.getRNG()
                    .nextInt(shelters.size()));
    }

    private boolean isInShelter() {
        return this.shelter != null
            && this.villager.getDistanceSq(this.shelter[0] + 0.5D, this.shelter[1], this.shelter[2] + 0.5D) <= 9.0D
            && this.isUnderRoof(
                MathHelper.floor_double(this.villager.posX),
                MathHelper.floor_double(this.villager.boundingBox.minY),
                MathHelper.floor_double(this.villager.posZ));
    }

    private boolean isUnderRoof(int x, int y, int z) {
        return !this.villager.worldObj.canBlockSeeTheSky(x, y, z);
    }

    private void walkInside() {
        int x = MathHelper.floor_double(this.villager.posX);
        int y = MathHelper.floor_double(this.villager.boundingBox.minY);
        int z = MathHelper.floor_double(this.villager.posZ);
        for (int attempt = 0; attempt < 6; ++attempt) {
            int nextX = x + this.villager.getRNG()
                .nextInt(3) - 1;
            int nextZ = z + this.villager.getRNG()
                .nextInt(3) - 1;
            if ((nextX != x || nextZ != z) && this.isUnderRoof(nextX, y, nextZ)
                && this.villager.worldObj.isAirBlock(nextX, y, nextZ)
                && World.doesBlockHaveSolidTopSurface(this.villager.worldObj, nextX, y - 1, nextZ)) {
                this.villager.getNavigator()
                    .tryMoveToXYZ(nextX + 0.5D, y, nextZ + 0.5D, SPEED);
                return;
            }
        }
    }

    /** 26.4 MoveToSkySeeingSpot and CelebrateVillagersSurvivedRaid. */
    private void celebrate() {
        World world = this.villager.worldObj;
        boolean outside = world.canBlockSeeTheSky(
            MathHelper.floor_double(this.villager.posX),
            MathHelper.floor_double(this.villager.posY + this.villager.getEyeHeight()),
            MathHelper.floor_double(this.villager.posZ));
        if (this.isTimeForStep()) {
            this.stroll(SPEED);
        }
        if (this.villager.getRNG()
            .nextInt(100) == 0) {
            world.playSoundAtEntity(this.villager, "mob.villager.yes", 1.0F, 1.0F);
        }
        if (outside && this.villager.getRNG()
            .nextInt(200) == 0) {
            world.spawnEntityInWorld(
                new EntityFireworkRocket(
                    world,
                    this.villager.posX,
                    this.villager.posY + this.villager.getEyeHeight(),
                    this.villager.posZ,
                    this.createFirework()));
        }
    }

    private ItemStack createFirework() {
        NBTTagCompound explosion = new NBTTagCompound();
        // Type 4 is the burst.
        explosion.setByte("Type", (byte) 4);
        explosion.setIntArray(
            "Colors",
            new int[] { ItemDye.field_150922_c[this.villager.getRNG()
                .nextInt(16)] });
        NBTTagList explosions = new NBTTagList();
        explosions.appendTag(explosion);
        NBTTagCompound fireworks = new NBTTagCompound();
        fireworks.setTag("Explosions", explosions);
        fireworks.setByte(
            "Flight",
            (byte) this.villager.getRNG()
                .nextInt(3));
        NBTTagCompound tag = new NBTTagCompound();
        tag.setTag("Fireworks", fireworks);
        ItemStack rocket = new ItemStack(Items.fireworks);
        rocket.setTagCompound(tag);
        return rocket;
    }

    /** A new step starts when the last path is done, after a short pause. */
    private boolean isTimeForStep() {
        if (!this.villager.getNavigator()
            .noPath() || this.villager.ticksExisted < this.nextStep) {
            return false;
        }
        this.nextStep = this.villager.ticksExisted + 10
            + this.villager.getRNG()
                .nextInt(this.isInShelter() ? 60 : 10);
        return true;
    }

    private void stroll(double speed) {
        Vec3 target = RandomPositionGenerator.findRandomTarget(this.villager, 10, 7);
        if (target != null) {
            this.villager.getNavigator()
                .tryMoveToXYZ(target.xCoord, target.yCoord, target.zCoord, speed);
        }
    }

    private void walkTo(int x, int y, int z, double speed) {
        if (!VillagerPath.moveCloser(this.villager, x, y, z, speed) && !this.villager.getNavigator()
            .tryMoveToXYZ(x + 0.5D, y, z + 0.5D, speed)) {
            this.stroll(speed);
        }
    }
}
