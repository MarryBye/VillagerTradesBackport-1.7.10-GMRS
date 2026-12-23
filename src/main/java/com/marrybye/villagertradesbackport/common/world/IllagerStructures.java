package com.marrybye.villagertradesbackport.common.world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.structure.MapGenStructureIO;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;
import net.minecraftforge.event.world.WorldEvent;

import com.marrybye.villagertradesbackport.Config;
import com.marrybye.villagertradesbackport.common.data.VillagerBiomeType;
import com.marrybye.villagertradesbackport.common.entity.EntityPillager;
import com.marrybye.villagertradesbackport.common.entity.ModEntities;
import com.marrybye.villagertradesbackport.common.entity.RaiderStyle;

import cpw.mods.fml.common.IWorldGenerator;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/**
 * Generates mansions and outposts in the overworld. They are placed before trees and other decorations like vanilla
 * structures; chunk generators without population events are served after their own population.
 */
public final class IllagerStructures implements IWorldGenerator {

    private static final int OVERWORLD = 0;
    /** Guards this far outside of the camp still count as its garrison. */
    private static final double GUARD_RANGE = 32.0D;
    /** A garrison gets one new guard in this time, no matter how many other monsters are around. */
    private static final int GUARD_INTERVAL = 200;
    private static final int GUARD_TRIES = 24;
    private static final double MIN_PLAYER_DISTANCE = 24.0D;
    private static final double MAX_PLAYER_DISTANCE = 128.0D;

    private static final class Generators {

        private final MapGenMansion mansions;
        private final MapGenOutpost outposts;
        /** Chunks handled by the event whose late generator call is still to come. */
        private final Set<Long> handled = new HashSet<Long>();

        private Generators(World world) {
            this.mansions = new MapGenMansion(world);
            this.outposts = new MapGenOutpost(world);
        }

        private void generate(int chunkX, int chunkZ) {
            this.mansions.generate(chunkX, chunkZ);
            this.outposts.generate(chunkX, chunkZ);
        }
    }

    private static final IllagerStructures INSTANCE = new IllagerStructures();

    private final Map<World, Generators> generators = new HashMap<World, Generators>();

    private IllagerStructures() {}

    public static void init() {
        MapGenStructureIO.registerStructure(MapGenMansion.Start.class, "VTB_Mansion");
        MapGenStructureIO.registerStructure(MapGenOutpost.Start.class, "VTB_Outpost");
        MapGenStructureIO.func_143031_a(TemplatePiece.class, "VTB_Piece");
        GameRegistry.registerWorldGenerator(INSTANCE, 0);
        MinecraftForge.EVENT_BUS.register(INSTANCE);
    }

    /** Generators of a world, or null where these structures do not occur. */
    private Generators getGenerators(World world) {
        if (world.provider.dimensionId != OVERWORLD || !(world instanceof WorldServer)
            || world.getWorldInfo()
                .getTerrainType() == WorldType.FLAT
            || !world.getWorldInfo()
                .isMapFeaturesEnabled()) {
            return null;
        }
        Generators found = this.generators.get(world);
        if (found == null) {
            found = new Generators(world);
            this.generators.put(world, found);
        }
        return found;
    }

    private static long key(int chunkX, int chunkZ) {
        return (long) chunkX << 32 | chunkZ & 0xFFFFFFFFL;
    }

    @SubscribeEvent
    public void onPopulate(PopulateChunkEvent.Pre event) {
        if (event.world.isRemote) {
            return;
        }
        Generators found = this.getGenerators(event.world);
        if (found != null && found.handled.add(key(event.chunkX, event.chunkZ))) {
            found.generate(event.chunkX, event.chunkZ);
        }
    }

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider generator,
        IChunkProvider provider) {
        Generators found = this.getGenerators(world);
        if (found != null && !found.handled.remove(key(chunkX, chunkZ))) {
            found.generate(chunkX, chunkZ);
        }
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        this.generators.remove(event.world);
    }

    /**
     * Only pillagers spawn as monsters in an outpost. The list of the biome is shared by the whole game, so it is
     * replaced and never changed.
     *
     * @return the monsters for this position, or null to keep the usual ones
     */
    public static List<BiomeGenBase.SpawnListEntry> getMonsterSpawns(World world, int x, int y, int z) {
        Generators found = Config.enableOutposts ? INSTANCE.getGenerators(world) : null;
        StructureBoundingBox outpost = found != null ? found.outposts.getBoxAt(x, y, z) : null;
        if (outpost == null) {
            return null;
        }
        List<BiomeGenBase.SpawnListEntry> spawns = new ArrayList<BiomeGenBase.SpawnListEntry>();
        if (needsGuard(world, outpost)) {
            spawns.add(
                new BiomeGenBase.SpawnListEntry(
                    ModEntities.getKind(EntityPillager.class, getStyle(world, outpost)),
                    1,
                    1,
                    1));
        }
        return spawns;
    }

    private static boolean needsGuard(World world, StructureBoundingBox outpost) {
        AxisAlignedBB area = AxisAlignedBB
            .getBoundingBox(outpost.minX, 0.0D, outpost.minZ, outpost.maxX + 1.0D, 256.0D, outpost.maxZ + 1.0D)
            .expand(GUARD_RANGE, 0.0D, GUARD_RANGE);
        return world.getEntitiesWithinAABB(EntityPillager.class, area)
            .size() < Config.outpostPillagerLimit;
    }

    /** The whole garrison is dressed for the biome in the middle of the outpost. */
    private static VillagerBiomeType getStyle(World world, StructureBoundingBox outpost) {
        return RaiderStyle.at(world, outpost.getCenterX(), outpost.getCenterZ());
    }

    /**
     * Keeps outposts manned. The natural spawner stops when the monsters in the caves below and in the land around
     * fill the mob cap, so an outpost would stay empty once its guards are dead.
     */
    public static void tick(World world) {
        if (world.getTotalWorldTime() % GUARD_INTERVAL != 0L || !Config.enableOutposts
            || world.difficultySetting == EnumDifficulty.PEACEFUL
            || !world.getGameRules()
                .getGameRuleBooleanValue("doMobSpawning")) {
            return;
        }
        Generators found = INSTANCE.getGenerators(world);
        if (found == null) {
            return;
        }
        for (StructureBoundingBox outpost : found.outposts.getBoxes()) {
            if (world
                .getClosestPlayer(outpost.getCenterX(), outpost.getCenterY(), outpost.getCenterZ(), MAX_PLAYER_DISTANCE)
                != null && world.checkChunksExist(outpost.minX, 0, outpost.minZ, outpost.maxX, 255, outpost.maxZ)
                && needsGuard(world, outpost)) {
                spawnGuard(world, outpost);
            }
        }
    }

    private static void spawnGuard(World world, StructureBoundingBox outpost) {
        EntityPillager guard = ModEntities.create(EntityPillager.class, getStyle(world, outpost), world);
        for (int i = 0; i < GUARD_TRIES; ++i) {
            int x = outpost.minX + world.rand.nextInt(outpost.getXSize());
            int z = outpost.minZ + world.rand.nextInt(outpost.getZSize());
            int y = outpost.minY + world.rand.nextInt(outpost.getYSize());
            while (y > outpost.minY && !World.doesBlockHaveSolidTopSurface(world, x, y - 1, z)) {
                --y;
            }
            if (!World.doesBlockHaveSolidTopSurface(world, x, y - 1, z)
                || world.getClosestPlayer(x + 0.5D, y, z + 0.5D, MIN_PLAYER_DISTANCE) != null) {
                continue;
            }
            guard.setLocationAndAngles(x + 0.5D, y, z + 0.5D, world.rand.nextFloat() * 360.0F, 0.0F);
            if (guard.getCanSpawnHere()) {
                guard.onSpawnWithEgg(null);
                world.spawnEntityInWorld(guard);
                return;
            }
        }
    }

    /** Iron golems held in an outpost are prisoners, not enemies, until they leave their cage. */
    public static boolean isCaged(Entity entity) {
        if (!(entity instanceof EntityIronGolem) || !(entity.worldObj instanceof WorldServer)) {
            return false;
        }
        Generators found = INSTANCE.getGenerators(entity.worldObj);
        return found != null && found.outposts.isInCage(
            MathHelper.floor_double(entity.posX),
            MathHelper.floor_double(entity.boundingBox.minY),
            MathHelper.floor_double(entity.posZ));
    }
}
