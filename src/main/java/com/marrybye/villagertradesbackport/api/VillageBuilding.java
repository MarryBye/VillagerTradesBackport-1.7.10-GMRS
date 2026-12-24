package com.marrybye.villagertradesbackport.api;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import net.minecraft.util.ResourceLocation;

/**
 * A house that other mods add to the villages. Its shape is a structure file of modern Minecraft at
 * {@code assets/<domain>/structures/<path>.nbt} with a jigsaw block at the entrance: name
 * {@code minecraft:building_entrance}, facing the street. Further jigsaw blocks can place villagers with the pools of
 * the village, for example {@code minecraft:village/plains/villagers}.
 * <p>
 * Vanilla blocks are translated to 1.7.10. Blocks of mods are written as {@code modid:name} with the optional block
 * state property {@code meta}.
 */
public final class VillageBuilding {

    private static final List<VillageBuilding> REGISTRY = new ArrayList<VillageBuilding>();

    private final ResourceLocation template;
    private final Set<VillageStyle> styles;
    private final int weight;
    private final int limit;

    private VillageBuilding(Builder builder) {
        this.template = builder.template;
        this.styles = Collections.unmodifiableSet(EnumSet.copyOf(builder.styles));
        this.weight = builder.weight;
        this.limit = builder.limit;
    }

    public static Builder builder(ResourceLocation template) {
        return new Builder(template);
    }

    public static List<VillageBuilding> getAll() {
        return Collections.unmodifiableList(REGISTRY);
    }

    public ResourceLocation getTemplate() {
        return this.template;
    }

    public Set<VillageStyle> getStyles() {
        return this.styles;
    }

    public int getWeight() {
        return this.weight;
    }

    /** Most buildings of this kind in one village. */
    public int getLimit() {
        return this.limit;
    }

    public static final class Builder {

        private final ResourceLocation template;
        private Set<VillageStyle> styles = EnumSet.allOf(VillageStyle.class);
        private int weight = 2;
        private int limit = Integer.MAX_VALUE;

        private Builder(ResourceLocation template) {
            this.template = template;
        }

        /** Villages that can have the building; all by default. */
        public Builder styles(VillageStyle first, VillageStyle... others) {
            this.styles = EnumSet.of(first, others);
            return this;
        }

        /** Vanilla houses have weights from 1 to 5; 2 by default. */
        public Builder weight(int weight) {
            if (weight < 1) {
                throw new IllegalArgumentException("The weight has to be positive");
            }
            this.weight = weight;
            return this;
        }

        public Builder limit(int limit) {
            if (limit < 1) {
                throw new IllegalArgumentException("The limit has to be positive");
            }
            this.limit = limit;
            return this;
        }

        /** Adds the building; call it before the first world loads. */
        public VillageBuilding register() {
            VillageBuilding building = new VillageBuilding(this);
            REGISTRY.add(building);
            return building;
        }
    }
}
