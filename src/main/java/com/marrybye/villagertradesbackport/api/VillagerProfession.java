package com.marrybye.villagertradesbackport.api;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/**
 * A villager profession of the modern trading system. The constants are the 26.4 professions; other mods add their own
 * ones with {@link #builder(String)} during their pre-initialization or initialization.
 */
public final class VillagerProfession {

    private static final Map<String, VillagerProfession> REGISTRY = new LinkedHashMap<String, VillagerProfession>();
    private static final Map<Integer, VillagerProfession> BY_LEGACY_ID = new HashMap<Integer, VillagerProfession>();

    public static final int MAX_LEVEL = 5;

    public static final VillagerProfession ARMORER = builtin("ARMORER", "Armorer", 3).sound("random.anvil_use")
        .workstations(
            "villagertradesbackport:blast_furnace",
            "minecraft:furnace",
            "minecraft:lit_furnace",
            "etfuturum:blast_furnace",
            "etfuturum:lit_blast_furnace")
        .register();
    public static final VillagerProfession BUTCHER = builtin("BUTCHER", "Butcher", 4).sound("mob.cow.say")
        .workstations("villagertradesbackport:smoker", "etfuturum:smoker", "etfuturum:lit_smoker")
        .register();
    public static final VillagerProfession CARTOGRAPHER = builtin("CARTOGRAPHER", "Cartographer", 1)
        .workstations("villagertradesbackport:cartography_table", "etfuturum:cartography_table")
        .register();
    public static final VillagerProfession CLERIC = builtin("CLERIC", "Cleric", 2).sound("random.fizz")
        .workstations("minecraft:brewing_stand")
        .register();
    public static final VillagerProfession FARMER = builtin("FARMER", "Farmer", 0).sound("step.grass")
        .hidesBiomeHat()
        .workstations("villagertradesbackport:composter", "minecraft:hay_block", "etfuturum:composter")
        .register();
    public static final VillagerProfession FISHERMAN = builtin("FISHERMAN", "Fisherman", 0).sound("random.splash")
        .hidesBiomeHat()
        .workstations("villagertradesbackport:barrel", "etfuturum:barrel")
        .register();
    public static final VillagerProfession FLETCHER = builtin("FLETCHER", "Fletcher", 0).sound("random.bow")
        .hidesBiomeHat()
        .workstations("villagertradesbackport:fletching_table", "etfuturum:fletching_table")
        .register();
    public static final VillagerProfession LEATHERWORKER = builtin("LEATHERWORKER", "Leatherworker", 4)
        .sound("step.cloth")
        .workstations("minecraft:cauldron")
        .register();
    public static final VillagerProfession LIBRARIAN = builtin("LIBRARIAN", "Librarian", 1).hidesBiomeHat()
        .workstations("villagertradesbackport:lectern", "etfuturum:lectern")
        .register();
    public static final VillagerProfession MASON = builtin("MASON", "Mason", 3).sound("dig.stone")
        .workstations("villagertradesbackport:stonecutter", "etfuturum:stonecutter")
        .register();
    public static final VillagerProfession SHEPHERD = builtin("SHEPHERD", "Shepherd", 0).sound("step.cloth")
        .hidesBiomeHat()
        .workstations("villagertradesbackport:loom", "etfuturum:loom")
        .register();
    public static final VillagerProfession TOOLSMITH = builtin("TOOLSMITH", "Toolsmith", 3).sound("random.anvil_use")
        .workstations("villagertradesbackport:smithing_table", "etfuturum:smithing_table")
        .register();
    public static final VillagerProfession WEAPONSMITH = builtin("WEAPONSMITH", "Weaponsmith", 3)
        .sound("random.anvil_use")
        .workstations("villagertradesbackport:grindstone", "etfuturum:grindstone")
        .register();
    public static final VillagerProfession NITWIT = builtin("NITWIT", "Nitwit", 3).register();
    public static final VillagerProfession NONE = builtin("NONE", "Unemployed", 0).register();

    static {
        // Only one modern profession can stand for each profession number of a villager that was not converted yet.
        BY_LEGACY_ID.put(0, FARMER);
        BY_LEGACY_ID.put(1, LIBRARIAN);
        BY_LEGACY_ID.put(2, CLERIC);
        BY_LEGACY_ID.put(3, WEAPONSMITH);
        BY_LEGACY_ID.put(4, BUTCHER);
    }

    private final String id;
    private final String title;
    private final String assetName;
    private final int legacyId;
    private final boolean legacyLook;
    private final boolean hidesBiomeHat;
    private final ResourceLocation texture;
    private final String workSound;
    private final String[] defaultWorkstations;
    private final Map<Integer, List<TradeGenerator>> trades = new HashMap<Integer, List<TradeGenerator>>();
    private final List<ItemStack> heroGifts;

    private VillagerProfession(Builder builder) {
        this.id = builder.id;
        this.title = builder.title;
        this.assetName = builder.id.toLowerCase(Locale.ENGLISH)
            .replace(':', '.');
        this.legacyId = builder.legacyId;
        this.legacyLook = builder.legacyLook;
        this.hidesBiomeHat = builder.hidesBiomeHat;
        this.texture = builder.texture;
        this.workSound = builder.workSound;
        this.defaultWorkstations = builder.workstations;
        this.heroGifts = Collections.unmodifiableList(new ArrayList<ItemStack>(builder.heroGifts));
        for (int level = 1; level <= MAX_LEVEL; ++level) {
            List<TradeGenerator> pool = builder.trades.get(level);
            this.trades.put(level, pool != null ? pool : new ArrayList<TradeGenerator>());
        }
    }

    private static Builder builtin(String id, String title, int vanillaProfession) {
        Builder builder = new Builder(id);
        builder.title = title;
        builder.legacyId = vanillaProfession;
        builder.texture = "NONE".equals(id) ? null
            : new ResourceLocation(
                "villagertradesbackport",
                "textures/entity/villager/profession/" + (id.toLowerCase(Locale.ENGLISH)) + ".png");
        return builder;
    }

    /**
     * Starts a new profession.
     *
     * @param id unique {@code modid:name}, saved with the villagers
     */
    public static Builder builder(String id) {
        if (id == null || id.indexOf(':') <= 0) {
            throw new IllegalArgumentException("A profession id needs the form modid:name, got " + id);
        }
        return new Builder(id);
    }

    public static VillagerProfession[] values() {
        return REGISTRY.values()
            .toArray(new VillagerProfession[0]);
    }

    /** Profession with this id, or null. */
    public static VillagerProfession get(String id) {
        return id == null ? null : REGISTRY.get(id);
    }

    /** Profession with this id, or {@link #NONE} when its mod is gone. */
    public static VillagerProfession fromName(String id) {
        VillagerProfession profession = get(id);
        return profession != null ? profession : NONE;
    }

    /** Profession that a villager with this Forge or vanilla profession number has, or null for unknown numbers. */
    public static VillagerProfession fromLegacyId(int legacyId) {
        return BY_LEGACY_ID.get(legacyId);
    }

    /** Unique id that is stored in worlds. */
    public String name() {
        return this.id;
    }

    /** English name; the screen uses the language key {@code entity.Villager.<name in lower case>} first. */
    public String getTitle() {
        return this.title;
    }

    /** Name of the config option with the workstations. */
    public String getAssetName() {
        return this.assetName;
    }

    /** Number that is safe to store in the profession field of EntityVillager. */
    public int getVanillaProfession() {
        return this.legacyId;
    }

    /** Whether villagers keep the 1.7.10 model with the skin from the Forge villager registry. */
    public boolean hasLegacyLook() {
        return this.legacyLook;
    }

    /** Whether the outfit has its own hat instead of the one of the biome. */
    public boolean hidesBiomeHat() {
        return this.hidesBiomeHat;
    }

    /** Outfit in the layout of the 1.14 profession textures, or null. */
    public ResourceLocation getTexture() {
        return this.texture;
    }

    public String getWorkSound() {
        return this.workSound;
    }

    /** Workstations as {@code modid:name} or {@code modid:name@meta}; players can change them in the config. */
    public String[] getDefaultWorkstations() {
        return this.defaultWorkstations.clone();
    }

    /** Possible gifts for a Hero of the Village; empty for the built-in ones. */
    public List<ItemStack> getHeroGifts() {
        return this.heroGifts;
    }

    public boolean isRealProfession() {
        return this != NITWIT && this != NONE;
    }

    /** Adds an offer to a level from 1 to 5. Works for the built-in professions as well. */
    public void addTrade(int level, TradeGenerator trade) {
        this.poolOf(level)
            .add(trade);
    }

    /** Offers a villager of this level can pick. */
    public List<TradeGenerator> getTrades(int level) {
        return Collections.unmodifiableList(this.poolOf(level));
    }

    private List<TradeGenerator> poolOf(int level) {
        List<TradeGenerator> pool = this.trades.get(level);
        if (pool == null) {
            throw new IllegalArgumentException("Villager levels go from 1 to " + MAX_LEVEL + ", got " + level);
        }
        return pool;
    }

    @Override
    public String toString() {
        return this.id;
    }

    public static final class Builder {

        private final String id;
        private String title;
        private int legacyId;
        private boolean ownsLegacyId;
        private boolean legacyLook;
        private boolean hidesBiomeHat;
        private ResourceLocation texture;
        private String workSound = "random.click";
        private String[] workstations = new String[0];
        private final Map<Integer, List<TradeGenerator>> trades = new HashMap<Integer, List<TradeGenerator>>();
        private final List<ItemStack> heroGifts = new ArrayList<ItemStack>();

        private Builder(String id) {
            this.id = id;
            this.title = id.substring(id.indexOf(':') + 1);
        }

        /** English name for screens without a translation. */
        public Builder title(String title) {
            this.title = title;
            return this;
        }

        /**
         * Ties the profession to a number of the Forge villager registry. Villagers with that number get this
         * profession, and other mods still see the number.
         */
        public Builder legacyId(int legacyId) {
            this.legacyId = legacyId;
            this.ownsLegacyId = true;
            return this;
        }

        /** Keeps the 1.7.10 villager model and the skin that was registered for the legacy id. */
        public Builder legacyLook() {
            this.legacyLook = true;
            return this;
        }

        /** Outfit texture in the layout of the 1.14 profession textures. */
        public Builder texture(ResourceLocation texture) {
            this.texture = texture;
            return this;
        }

        /** The outfit has a hat of its own. */
        public Builder hidesBiomeHat() {
            this.hidesBiomeHat = true;
            return this;
        }

        /** Sound of restocking at the workstation. */
        public Builder sound(String sound) {
            this.workSound = sound;
            return this;
        }

        /** Blocks as {@code modid:name} or {@code modid:name@meta}. Without any, villagers restock where they are. */
        public Builder workstations(String... workstations) {
            this.workstations = workstations.clone();
            return this;
        }

        public Builder trade(int level, TradeGenerator trade) {
            if (level < 1 || level > MAX_LEVEL) {
                throw new IllegalArgumentException("Villager levels go from 1 to " + MAX_LEVEL + ", got " + level);
            }
            this.trades.computeIfAbsent(level, key -> new ArrayList<TradeGenerator>())
                .add(trade);
            return this;
        }

        public Builder heroGift(ItemStack gift) {
            this.heroGifts.add(gift);
            return this;
        }

        public VillagerProfession register() {
            if (REGISTRY.containsKey(this.id)) {
                throw new IllegalStateException("Villager profession " + this.id + " is already registered");
            }
            if (this.ownsLegacyId && (this.legacyId < 5 || BY_LEGACY_ID.containsKey(this.legacyId))) {
                throw new IllegalStateException(
                    "Villager number " + this.legacyId + " of " + this.id + " is already taken");
            }
            VillagerProfession profession = new VillagerProfession(this);
            REGISTRY.put(this.id, profession);
            if (this.ownsLegacyId) {
                BY_LEGACY_ID.put(this.legacyId, profession);
            }
            return profession;
        }
    }
}
