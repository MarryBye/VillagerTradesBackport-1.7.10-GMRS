package com.marrybye.villagertradesbackport.common.raid;

import java.util.Random;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import com.marrybye.villagertradesbackport.Config;
import com.marrybye.villagertradesbackport.VillagerTradesBackport;
import com.marrybye.villagertradesbackport.common.data.VillagerBiomeType;
import com.marrybye.villagertradesbackport.common.entity.EntityPillager;
import com.marrybye.villagertradesbackport.common.entity.EntityRaider;
import com.marrybye.villagertradesbackport.common.entity.ModEntities;
import com.marrybye.villagertradesbackport.common.entity.RaiderData;
import com.marrybye.villagertradesbackport.common.entity.RaiderStyle;

/** Sends pillager patrols to players in the overworld, port of 26.4 PatrolSpawner. */
public class PatrolSpawner {

    /** Patrols start on the sixth day. */
    private static final long FIRST_PATROL_TIME = 120000L;

    private int nextTick;

    void tick(World world) {
        if (!Config.enablePatrols || world.provider.dimensionId != 0
            || world.difficultySetting == EnumDifficulty.PEACEFUL
            || !world.getGameRules()
                .getGameRuleBooleanValue("doMobSpawning")) {
            return;
        }
        if (--this.nextTick > 0) {
            return;
        }
        Random random = world.rand;
        this.nextTick = 12000 + random.nextInt(1200);
        if (!world.isDaytime() || world.getWorldTime() < FIRST_PATROL_TIME
            || random.nextInt(5) != 0
            || world.playerEntities.isEmpty()) {
            return;
        }
        EntityPlayer player = (EntityPlayer) world.playerEntities.get(random.nextInt(world.playerEntities.size()));
        this.spawnPatrolNear(world, player);
    }

    /** @return number of pillagers that appeared */
    public int spawnPatrolNear(World world, EntityPlayer player) {
        Random random = world.rand;
        int playerX = MathHelper.floor_double(player.posX);
        int playerY = MathHelper.floor_double(player.posY);
        int playerZ = MathHelper.floor_double(player.posZ);
        if (VillageLocator.isCloseToVillage(world, playerX, playerY, playerZ, 32)) {
            return 0;
        }
        int x = playerX + (24 + random.nextInt(24)) * (random.nextBoolean() ? -1 : 1);
        int z = playerZ + (24 + random.nextInt(24)) * (random.nextBoolean() ? -1 : 1);
        if (!world.checkChunksExist(x - 10, 0, z - 10, x + 10, 255, z + 10)) {
            return 0;
        }
        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        if (biome == BiomeGenBase.mushroomIsland || biome == BiomeGenBase.mushroomIslandShore) {
            return 0;
        }
        int size = (int) Math.ceil(getEffectiveDifficulty(world, x, z)) + 1;
        VillagerBiomeType style = RaiderStyle.at(world, x, z);
        int spawned = 0;
        for (int i = 0; i < size; ++i) {
            if (this.spawnMember(world, style, x, z, i == 0)) {
                spawned++;
            } else if (i == 0) {
                break;
            }
            x += random.nextInt(5) - random.nextInt(5);
            z += random.nextInt(5) - random.nextInt(5);
        }
        VillagerTradesBackport.debug("Pillager patrol of {} spawned near {}, {}", spawned, x, z);
        return spawned;
    }

    private boolean spawnMember(World world, VillagerBiomeType style, int x, int z, boolean leader) {
        int y = world.getHeightValue(x, z);
        if (y <= 0 || !World.doesBlockHaveSolidTopSurface(world, x, y - 1, z)
            || world.getSavedLightValue(EnumSkyBlock.Block, x, y, z) > 8) {
            return false;
        }
        EntityPillager pillager = ModEntities.create(EntityPillager.class, style, world);
        pillager.setLocationAndAngles(x + 0.5D, y, z + 0.5D, world.rand.nextFloat() * 360.0F, 0.0F);
        if (!world.getCollidingBoundingBoxes(pillager, pillager.boundingBox)
            .isEmpty() || world.isAnyLiquid(pillager.boundingBox)) {
            return false;
        }
        pillager.setSpawnReason(EntityRaider.SpawnReason.PATROL);
        if (leader) {
            RaiderData.findPatrolTarget(pillager);
        }
        pillager.onSpawnWithEgg(null);
        if (leader) {
            RaiderData.setLeader(pillager, true);
        }
        return world.spawnEntityInWorld(pillager);
    }

    /** 26.4 DifficultyInstance.calculateDifficulty. */
    private static float getEffectiveDifficulty(World world, int x, int z) {
        boolean hard = world.difficultySetting == EnumDifficulty.HARD;
        float globalScale = clamp((world.getWorldTime() - 72000.0F) / 1440000.0F, 1.0F) * 0.25F;
        float local = clamp(world.getChunkFromBlockCoords(x, z).inhabitedTime / 3600000.0F, 1.0F)
            * (hard ? 1.0F : 0.75F);
        local += clamp(world.getCurrentMoonPhaseFactor() * 0.25F, globalScale);
        if (world.difficultySetting == EnumDifficulty.EASY) {
            local *= 0.5F;
        }
        return world.difficultySetting.getDifficultyId() * (0.75F + globalScale + local);
    }

    private static float clamp(float value, float max) {
        return Math.max(0.0F, Math.min(max, value));
    }
}
