package com.marrybye.villagertradesbackport.common.world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureVillagePieces;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;

import cpw.mods.fml.common.registry.VillagerRegistry;

/**
 * Buildings that mods add to the villages of 1.7.10 through the villager registry of Forge. Each handler is asked for
 * its weight and limit once per village and builds its component at the plot of a house, facing the street.
 */
final class LegacyBuildings {

    /** Sum of the weights of the vanilla houses in 1.7.10, the measure for the weights of other mods. */
    private static final float VANILLA_WEIGHT = 91.0F;

    private final Random random;
    private final StructureVillagePieces.Start start;
    private final Map<TemplatePool.Element, StructureVillagePieces.PieceWeight> weights = new HashMap<TemplatePool.Element, StructureVillagePieces.PieceWeight>();
    private final List<TemplatePool.Element> elements = new ArrayList<TemplatePool.Element>();

    LegacyBuildings(World world, Random random, int x, int z) {
        this.random = random;
        ArrayList<StructureVillagePieces.PieceWeight> pieces = new ArrayList<StructureVillagePieces.PieceWeight>();
        VillagerRegistry.addExtraVillageComponents(pieces, random, 0);
        // Not a part of the village: the components read the biome and the style from it.
        this.start = new StructureVillagePieces.Start(world.getWorldChunkManager(), 0, random, x + 2, z + 2, pieces, 0);
        for (StructureVillagePieces.PieceWeight piece : pieces) {
            if (piece != null && piece.villagePieceWeight > 0 && piece.villagePiecesLimit > 0) {
                TemplatePool.Element element = new TemplatePool.Element(
                    piece.villagePieceClass.getName(),
                    false,
                    BlockRules.NONE,
                    true,
                    piece.villagePieceWeight);
                this.weights.put(element, piece);
                this.elements.add(element);
            }
        }
    }

    boolean contains(TemplatePool.Element element) {
        return this.weights.containsKey(element);
    }

    /** The buildings that can still be added, as often as their weight asks for among houses of the given weight. */
    List<TemplatePool.Element> getElements(int houseWeight) {
        List<TemplatePool.Element> result = new ArrayList<TemplatePool.Element>();
        for (TemplatePool.Element element : this.elements) {
            if (this.weights.get(element)
                .canSpawnMoreVillagePieces()) {
                int copies = Math.max(1, Math.round(element.weight * houseWeight / VANILLA_WEIGHT));
                for (int i = 0; i < copies; ++i) {
                    result.add(element);
                }
            }
        }
        return result;
    }

    void use(TemplatePool.Element element) {
        ++this.weights.get(element).villagePiecesSpawned;
    }

    /**
     * Builds a component with the middle of its front at a position.
     *
     * @param direction direction from the street into the plot
     * @return the component, or null where the mod does not want it
     */
    StructureComponent build(TemplatePool.Element element, int x, int y, int z, int direction, int depth) {
        StructureComponent sample = this.create(element, x, y, z, direction, depth);
        if (sample == null) {
            return null;
        }
        StructureBoundingBox box = sample.getBoundingBox();
        boolean alongX = (direction & 1) == 0;
        int shift = alongX ? (box.minX + box.maxX) / 2 - x : (box.minZ + box.maxZ) / 2 - z;
        return shift == 0 ? sample
            : this.create(element, alongX ? x - shift : x, y, alongX ? z : z - shift, direction, depth);
    }

    private StructureComponent create(TemplatePool.Element element, int x, int y, int z, int direction, int depth) {
        // The free room is checked by the layout, which knows the boxes of the modern houses.
        List<StructureComponent> pieces = new ArrayList<StructureComponent>();
        Object component = VillagerRegistry
            .getVillageComponent(this.weights.get(element), this.start, pieces, this.random, x, y, z, direction, depth);
        if (component instanceof StructureComponent && ((StructureComponent) component).getBoundingBox() != null) {
            return (StructureComponent) component;
        }
        VillagerTradesBackport.debug("{} does not fit at {} {} {}", element.name, x, y, z);
        return null;
    }
}
