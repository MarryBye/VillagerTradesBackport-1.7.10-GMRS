package com.marrybye.villagertradesbackport.common.raid;

import java.util.Random;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.common.data.VillagerBiomeType;
import com.marrybye.villagertradesbackport.common.entity.EntityEvoker;
import com.marrybye.villagertradesbackport.common.entity.EntityPillager;
import com.marrybye.villagertradesbackport.common.entity.EntityRavager;
import com.marrybye.villagertradesbackport.common.entity.EntityVindicator;
import com.marrybye.villagertradesbackport.common.entity.ModEntities;

/** Wave composition of 26.4 Raid.RaiderType. The index is the wave number; the bonus wave uses the last regular one. */
public enum RaiderType {

    VINDICATOR(0, 0, 2, 0, 1, 4, 2, 5),
    EVOKER(0, 0, 0, 0, 0, 1, 1, 2),
    PILLAGER(0, 4, 3, 3, 4, 4, 4, 2),
    WITCH(0, 0, 0, 0, 3, 0, 0, 1),
    RAVAGER(0, 0, 0, 1, 0, 1, 0, 2);

    private final int[] spawnsPerWave;

    RaiderType(int... spawnsPerWave) {
        this.spawnsPerWave = spawnsPerWave;
    }

    /** @param style clothes of the raiders; witches have only their own */
    public EntityCreature create(World world, VillagerBiomeType style) {
        switch (this) {
            case VINDICATOR:
                return ModEntities.create(EntityVindicator.class, style, world);
            case EVOKER:
                return ModEntities.create(EntityEvoker.class, style, world);
            case PILLAGER:
                return ModEntities.create(EntityPillager.class, style, world);
            case WITCH:
                return new EntityWitch(world);
            default:
                return ModEntities.create(EntityRavager.class, style, world);
        }
    }

    public int getSpawnCount(int wave, int totalWaves, boolean bonusWave, EnumDifficulty difficulty, Random random) {
        int index = Math.min(bonusWave ? totalWaves : wave, this.spawnsPerWave.length - 1);
        int bonus = this.getMaxBonus(wave, bonusWave, difficulty, random);
        return this.spawnsPerWave[index] + (bonus > 0 ? random.nextInt(bonus + 1) : 0);
    }

    private int getMaxBonus(int wave, boolean bonusWave, EnumDifficulty difficulty, Random random) {
        boolean easy = difficulty == EnumDifficulty.EASY;
        switch (this) {
            case VINDICATOR:
            case PILLAGER:
                return easy ? random.nextInt(2) : difficulty == EnumDifficulty.NORMAL ? 1 : 2;
            case WITCH:
                return !easy && wave > 2 && wave != 4 ? 1 : 0;
            case RAVAGER:
                return !easy && bonusWave ? 1 : 0;
            default:
                return 0;
        }
    }
}
