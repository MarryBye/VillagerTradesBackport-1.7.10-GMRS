package com.marrybye.villagertradesbackport.common.world;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Random;

import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;

import com.marrybye.villagertradesbackport.Config;
import com.marrybye.villagertradesbackport.api.VillageBuilding;
import com.marrybye.villagertradesbackport.api.VillageStyle;

/** Plans a village by joining templates at their jigsaw blocks, a port of 26.4 JigsawPlacement. */
final class VillageLayout {

    private static final int MAX_DEPTH = 6;
    private static final int MAX_DISTANCE = 80;
    private static final int WORLD_HEIGHT = 256;
    /** Templates up to this height reserve room for the ones they carry. */
    private static final int MAX_EXPANDED_HEIGHT = 16;
    /** The layer of a template that replaces the topmost block of the ground. */
    private static final int GROUND_LEVEL_DELTA = 1;
    /** Smaller templates such as lamps stand on the ground as it is. */
    private static final int MIN_PAD_SIZE = 3;
    private static final int MIN_LEGACY_HEIGHT = 11;

    /** Room for templates: a box without the boxes that are already taken. */
    private static final class Space {

        private final StructureBoundingBox bounds;
        private final List<StructureBoundingBox> taken = new ArrayList<StructureBoundingBox>();
        /**
         * Houses and streets. On slopes vanilla lets them cross at different heights; here the ground is leveled for
         * each house, so nothing may be above or below them.
         */
        private final List<StructureBoundingBox> plots = new ArrayList<StructureBoundingBox>();

        private Space(StructureBoundingBox bounds) {
            this.bounds = bounds;
        }

        private void take(StructureBoundingBox box, boolean isPlot) {
            this.taken.add(box);
            if (isPlot) {
                this.plots.add(box);
            }
        }

        private boolean fits(StructureBoundingBox box, boolean isPlot) {
            if (box.minX < this.bounds.minX || box.maxX > this.bounds.maxX
                || box.minY < this.bounds.minY
                || box.maxY > this.bounds.maxY
                || box.minZ < this.bounds.minZ
                || box.maxZ > this.bounds.maxZ) {
                return false;
            }
            for (StructureBoundingBox other : this.taken) {
                if (box.intersectsWith(other)) {
                    return false;
                }
            }
            if (isPlot) {
                for (StructureBoundingBox other : this.plots) {
                    if (box.intersectsWith(other.minX, other.minZ, other.maxX, other.maxZ)) {
                        return false;
                    }
                }
            }
            return true;
        }
    }

    private static final class Placed {

        private final TemplatePool.Element element;
        private final int x;
        private final int y;
        private final int z;
        private final int rotation;
        private final StructureBoundingBox box;
        private final int groundLevelDelta;
        private final Space space;
        private final int depth;
        private final int priority;
        private final int order;

        private Placed(TemplatePool.Element element, int x, int y, int z, int rotation, StructureBoundingBox box,
            int groundLevelDelta, Space space, int depth, int priority, int order) {
            this.element = element;
            this.x = x;
            this.y = y;
            this.z = z;
            this.rotation = rotation;
            this.box = box;
            this.groundLevelDelta = groundLevelDelta;
            this.space = space;
            this.depth = depth;
            this.priority = priority;
            this.order = order;
        }
    }

    private final Random random;
    private final TerrainProbe terrain;
    private final String housePool;
    private final VillageStyle style;
    private final LegacyBuildings legacyBuildings;
    private final Map<TemplatePool.Element, Integer> limits = new HashMap<TemplatePool.Element, Integer>();
    private final List<TemplatePool.Element> addedHouses = new ArrayList<TemplatePool.Element>();
    private final PriorityQueue<Placed> queue = new PriorityQueue<Placed>(11, new Comparator<Placed>() {

        @Override
        public int compare(Placed first, Placed second) {
            return first.priority != second.priority ? Integer.compare(second.priority, first.priority)
                : Integer.compare(first.order, second.order);
        }
    });
    private final List<StructureComponent> components = new ArrayList<StructureComponent>();
    /** Level ground below the houses. */
    private final List<GroundPad> pads = new ArrayList<GroundPad>();
    private int placedCount;

    VillageLayout(World world, Random random, int x, int z, VillageStyle style) {
        this.random = random;
        this.terrain = new TerrainProbe(world);
        this.style = style;
        this.housePool = "village/" + style.getId() + "/houses";
        this.legacyBuildings = Config.enableLegacyBuildings ? new LegacyBuildings(world, random, x, z) : null;
        for (VillageBuilding building : VillageBuilding.getAll()) {
            if (building.getStyles()
                .contains(style)) {
                TemplatePool.Element element = new TemplatePool.Element(
                    building.getTemplate()
                        .toString(),
                    false,
                    BlockRules.NONE,
                    true,
                    building.getWeight());
                this.addedHouses.add(element);
                this.limits.put(element, building.getLimit());
            }
        }
        this.build(x, z);
    }

    List<StructureComponent> getComponents() {
        return this.components;
    }

    List<GroundPad> getPads() {
        return this.pads;
    }

    private void build(int x, int z) {
        int rotation = this.random.nextInt(4);
        TemplatePool.Element center = this.shuffle(TemplatePool.get("village/" + this.style.getId() + "/town_centers"))
            .get(0);
        StructureBoundingBox box = center.getBox(x, 0, z, rotation);
        int centerX = (box.minX + box.maxX) / 2;
        int centerZ = (box.minZ + box.maxZ) / 2;
        int groundY = this.terrain.getSurface(centerX, centerZ) + 1;
        int y = groundY - GROUND_LEVEL_DELTA;
        box.offset(0, y, 0);
        Space space = new Space(
            new StructureBoundingBox(
                centerX - MAX_DISTANCE,
                Math.max(0, groundY - MAX_DISTANCE),
                centerZ - MAX_DISTANCE,
                centerX + MAX_DISTANCE,
                Math.min(WORLD_HEIGHT - 1, groundY + MAX_DISTANCE),
                centerZ + MAX_DISTANCE));
        space.take(box, true);
        this.add(center, x, y, z, rotation, box, GROUND_LEVEL_DELTA, space, 0, 0, true);
        while (!this.queue.isEmpty()) {
            this.addChildren(this.queue.poll());
        }
    }

    private void add(TemplatePool.Element element, int x, int y, int z, int rotation, StructureBoundingBox box,
        int groundLevelDelta, Space space, int depth, int priority, boolean outside) {
        this.components.add(new VillagePiece(element, x, y, z, rotation, box));
        if (depth <= MAX_DEPTH) {
            this.queue.add(
                new Placed(
                    element,
                    x,
                    y,
                    z,
                    rotation,
                    box,
                    groundLevelDelta,
                    space,
                    depth,
                    priority,
                    this.placedCount++));
        }
        if (outside && element.rigid
            && !element.feature
            && box.getXSize() >= MIN_PAD_SIZE
            && box.getZSize() >= MIN_PAD_SIZE) {
            this.pads.add(new GroundPad(box, box.minY + groundLevelDelta));
        }
    }

    private void addChildren(Placed source) {
        Space inside = new Space(source.box);
        for (Jigsaw jigsaw : this
            .shuffleJigsaws(source.element.getJigsaws(source.x, source.y, source.z, source.rotation))) {
            TemplatePool pool = TemplatePool.get(JsonData.stripDomain(jigsaw.pool));
            int x = jigsaw.x + jigsaw.stepX();
            int y = jigsaw.y + jigsaw.stepY();
            int z = jigsaw.z + jigsaw.stepZ();
            boolean isInside = source.box.isVecInside(x, y, z);
            this.attach(source, jigsaw, pool, isInside ? inside : source.space, !isInside);
        }
    }

    private void attach(Placed source, Jigsaw jigsaw, TemplatePool pool, Space space, boolean outside) {
        List<TemplatePool.Element> choices = new ArrayList<TemplatePool.Element>();
        if (source.depth != MAX_DEPTH) {
            boolean isHouse = this.housePool.equals(JsonData.stripDomain(jigsaw.pool));
            choices.addAll(isHouse ? this.shuffleHouses(pool) : this.shuffle(pool));
        }
        choices.addAll(this.shuffle(pool.getFallback()));
        int groundY = Integer.MIN_VALUE;
        for (TemplatePool.Element element : choices) {
            if (element.isEmpty()) {
                return;
            }
            Integer limit = this.limits.get(element);
            if (limit != null && limit <= 0) {
                continue;
            }
            if (this.legacyBuildings != null && this.legacyBuildings.contains(element)) {
                if (jigsaw.getHorizontalFront() >= 0 && this.attachLegacy(source, jigsaw, element, space)) {
                    return;
                }
                continue;
            }
            List<Integer> rotations = Arrays.asList(0, 1, 2, 3);
            Collections.shuffle(rotations, this.random);
            for (int rotation : rotations) {
                List<Jigsaw> targets = this.shuffleJigsaws(element.getJigsaws(0, 0, 0, rotation));
                int expandTo = getExpansion(element, rotation, targets);
                for (Jigsaw target : targets) {
                    if (!jigsaw.canAttach(target)) {
                        continue;
                    }
                    int x = jigsaw.x + jigsaw.stepX() - target.x;
                    int z = jigsaw.z + jigsaw.stepZ() - target.z;
                    int deltaY = jigsaw.y - source.box.minY - target.y + jigsaw.stepY();
                    int y;
                    if (source.element.rigid && element.rigid) {
                        y = source.box.minY + deltaY;
                    } else {
                        if (groundY == Integer.MIN_VALUE) {
                            groundY = this.terrain.getSurface(jigsaw.x, jigsaw.z) + 1;
                        }
                        y = groundY - target.y;
                    }
                    StructureBoundingBox box = element.getBox(x, y, z, rotation);
                    if (expandTo > 0) {
                        box.maxY = Math.max(box.maxY, box.minY + Math.max(expandTo + 1, box.maxY - box.minY));
                    }
                    boolean isPlot = outside && jigsaw.getHorizontalFront() >= 0;
                    if (space.fits(box, isPlot)) {
                        space.take(box, isPlot);
                        if (limit != null) {
                            this.limits.put(element, limit - 1);
                        }
                        this.add(
                            element,
                            x,
                            y,
                            z,
                            rotation,
                            box,
                            element.rigid ? source.groundLevelDelta - deltaY : GROUND_LEVEL_DELTA,
                            space,
                            source.depth + 1,
                            jigsaw.placementPriority,
                            outside);
                        return;
                    }
                }
            }
        }
    }

    /** Height that has to stay free for the templates that stand inside the box of this one. */
    private static int getExpansion(TemplatePool.Element element, int rotation, List<Jigsaw> jigsaws) {
        StructureBoundingBox box = element.getBox(0, 0, 0, rotation);
        int expansion = 0;
        if (box.getYSize() <= MAX_EXPANDED_HEIGHT) {
            for (Jigsaw jigsaw : jigsaws) {
                if (box.isVecInside(jigsaw.x + jigsaw.stepX(), jigsaw.y + jigsaw.stepY(), jigsaw.z + jigsaw.stepZ())) {
                    TemplatePool pool = TemplatePool.get(JsonData.stripDomain(jigsaw.pool));
                    expansion = Math.max(
                        expansion,
                        Math.max(
                            pool.getMaxHeight(),
                            pool.getFallback()
                                .getMaxHeight()));
                }
            }
        }
        return expansion;
    }

    private boolean attachLegacy(Placed source, Jigsaw jigsaw, TemplatePool.Element element, Space space) {
        int groundY = this.terrain.getSurface(jigsaw.x, jigsaw.z) + 1;
        if (groundY < MIN_LEGACY_HEIGHT) {
            return false;
        }
        StructureComponent building = this.legacyBuildings.build(
            element,
            jigsaw.x + jigsaw.stepX(),
            groundY,
            jigsaw.z + jigsaw.stepZ(),
            jigsaw.getHorizontalFront(),
            source.depth + 1);
        if (building == null) {
            return false;
        }
        StructureBoundingBox box = new StructureBoundingBox(building.getBoundingBox());
        box.offset(0, groundY - 1 - box.minY, 0);
        if (!space.fits(box, true)) {
            return false;
        }
        space.take(box, true);
        this.legacyBuildings.use(element);
        this.components.add(building);
        this.pads.add(new GroundPad(box, groundY));
        return true;
    }

    private List<TemplatePool.Element> shuffleHouses(TemplatePool pool) {
        List<TemplatePool.Element> houses = new ArrayList<TemplatePool.Element>();
        addWeighted(houses, pool.elements);
        addWeighted(houses, this.addedHouses);
        if (this.legacyBuildings != null) {
            houses.addAll(this.legacyBuildings.getElements(pool.getTotalWeight()));
        }
        Collections.shuffle(houses, this.random);
        return houses;
    }

    /** Every element as often as its weight, in random order. */
    private List<TemplatePool.Element> shuffle(TemplatePool pool) {
        List<TemplatePool.Element> elements = new ArrayList<TemplatePool.Element>();
        addWeighted(elements, pool.elements);
        Collections.shuffle(elements, this.random);
        return elements;
    }

    private static void addWeighted(List<TemplatePool.Element> target, List<TemplatePool.Element> elements) {
        for (TemplatePool.Element element : elements) {
            target.addAll(Collections.nCopies(element.weight, element));
        }
    }

    private List<Jigsaw> shuffleJigsaws(List<Jigsaw> jigsaws) {
        Collections.shuffle(jigsaws, this.random);
        Collections.sort(jigsaws, new Comparator<Jigsaw>() {

            @Override
            public int compare(Jigsaw first, Jigsaw second) {
                return Integer.compare(second.selectionPriority, first.selectionPriority);
            }
        });
        return jigsaws;
    }
}
