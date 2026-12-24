package com.marrybye.villagertradesbackport.api;

import java.util.UUID;

import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

/**
 * Entry point for other mods. Everything here works on the logical server, unless noted otherwise.
 * <p>
 * Professions and buildings are added with {@link VillagerProfession#builder(String)} and
 * {@link VillageBuilding#builder(net.minecraft.util.ResourceLocation)}. {@link VillageRaidEvent} and
 * {@link VillagerPriceEvent} are fired on the Forge event bus.
 */
public final class VillageApi {

    private static VillageBackend backend;

    private VillageApi() {}

    static VillageBackend backend() {
        if (backend == null) {
            throw new IllegalStateException("Villager Trades Backport is not initialized yet");
        }
        return backend;
    }

    /** Called once by the mod itself. */
    public static void install(VillageBackend implementation) {
        if (backend != null) {
            throw new IllegalStateException("The API is already installed");
        }
        backend = implementation;
    }

    // --- Raids ---

    /** The raid at this position, including one that was just won, or null. */
    public static VillageRaid getRaid(World world, double x, double z) {
        return backend().getRaid(world, x, z);
    }

    /** Whether a raid is being prepared or fought here, no matter which mod it belongs to. */
    public static boolean isUnderRaid(World world, double x, double z) {
        VillageRaid raid = getRaid(world, x, z);
        return raid != null && raid.isOngoing();
    }

    /**
     * Puts a village under raid: villagers warn each other with the bell, run into the houses and hide until the raid
     * is over. They can still be attacked. Nothing else happens, so the attackers and the outcome stay up to the
     * caller.
     * <p>
     * Call it again at least every {@link VillageRaid#TIMEOUT_TICKS} ticks while the raid goes on; a raid that is not
     * refreshed ends by itself, for example when its chunk was unloaded. The same source and center continue the same
     * raid.
     *
     * @param source mod id of the caller
     * @param radius distance from the center that belongs to the raid, in blocks
     * @param active false while the attackers are still on their way
     * @return false when another raid is running here or an event handler refused it
     */
    public static boolean raid(World world, String source, int x, int y, int z, int radius, boolean active) {
        return backend().raid(world, source, x, y, z, radius, active);
    }

    /**
     * Ends a raid of {@link #raid}.
     *
     * @param won whether the villagers have a reason to celebrate
     */
    public static void endRaid(World world, String source, int x, int y, int z, boolean won) {
        backend().endRaid(world, source, x, y, z, won);
    }

    /**
     * Starts an illager raid as Bad Omen does.
     *
     * @param omenLevel from 1 to 5
     * @return false when raids are turned off, another raid is running here or an event handler refused it
     */
    public static boolean startIllagerRaid(World world, int x, int y, int z, int omenLevel) {
        return backend().startIllagerRaid(world, x, y, z, omenLevel);
    }

    /** Lets all villagers within 32 blocks hide for a short time, as the sound of a bell does. */
    public static void alarmVillagers(World world, double x, double y, double z) {
        backend().alarmVillagers(world, x, y, z);
    }

    // --- Reputation ---

    /** What the villager thinks of the player. Below 0 prices rise, above 0 they fall. */
    public static int getReputation(EntityVillager villager, UUID player) {
        return backend().getReputation(villager, player);
    }

    /**
     * Raises or lowers one kind of gossip about the player. A negative amount takes gossip of this kind away, so use a
     * negative type to make the player disliked.
     */
    public static void addReputation(EntityVillager villager, UUID player, GossipType type, int amount) {
        backend().addReputation(villager, player, type, amount);
    }

    /** {@link #addReputation} for all villagers in range. */
    public static void addReputation(World world, double x, double y, double z, double radius, UUID player,
        GossipType type, int amount) {
        backend().addReputation(world, x, y, z, radius, player, type, amount);
    }

    // --- Villagers ---

    /** Profession of the villager, or null when it does not take part in the modern trading system. Both sides. */
    public static VillagerProfession getProfession(EntityVillager villager) {
        return backend().getProfession(villager);
    }

    /** Gives the villager a profession with new offers of the first level. */
    public static void setProfession(EntityVillager villager, VillagerProfession profession) {
        backend().setProfession(villager, profession);
    }

    /** Level from 1 to 5. Both sides. */
    public static int getLevel(EntityVillager villager) {
        return backend().getLevel(villager);
    }

    /** Recalculates the prices for this customer, for example after a reason for a discount appeared. */
    public static void updatePrices(EntityVillager villager, EntityPlayer customer) {
        backend().updatePrices(villager, customer);
    }

    /** Keeps villagers of this class out of the modern trading system. Call it on both sides while loading. */
    public static void excludeVillagers(Class<? extends EntityVillager> type) {
        backend().excludeVillagers(type);
    }
}
