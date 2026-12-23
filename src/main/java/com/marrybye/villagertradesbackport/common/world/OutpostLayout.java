package com.marrybye.villagertradesbackport.common.world;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;

/** Assembles a pillager outpost from the pools of 26.4: a tower on a plate and features on up to three side plates. */
final class OutpostLayout {

    private static final int BASE_SIZE = 16;
    private static final int BASE_HEIGHT = 30;
    private static final int PLATE_WIDTH = 16;
    private static final int PLATE_LENGTH = 32;
    private static final float OVERGROWN_INTEGRITY = 0.05F;

    /** Origin and rotation of the feature plates relative to the base plate. */
    private static final int[][] PLATES = { { -16, 0, 0 }, { 0, 31, 3 }, { 31, 15, 2 } };
    /** Feature connectors on a feature plate. */
    private static final int[][] CONNECTORS = { { 1, 17 }, { 1, 30 }, { 2, 23 }, { 3, 19 }, { 3, 28 }, { 5, 21 },
        { 5, 26 }, { 7, 23 }, { 9, 21 }, { 9, 25 }, { 11, 19 }, { 11, 27 }, { 12, 23 }, { 13, 17 }, { 13, 29 } };

    private static final class Feature {

        private final String template;
        private final int[][] connectors;

        private Feature(String template, int[]... connectors) {
            this.template = template;
            this.connectors = connectors;
        }
    }

    private static final Feature[] FEATURES = {
        new Feature(
            "feature_cage1",
            new int[] { 1, 1 },
            new int[] { 1, 6 },
            new int[] { 4, 3 },
            new int[] { 6, 1 },
            new int[] { 6, 6 }),
        new Feature(
            "feature_cage2",
            new int[] { 1, 1 },
            new int[] { 1, 6 },
            new int[] { 4, 3 },
            new int[] { 6, 1 },
            new int[] { 6, 6 }),
        new Feature("feature_logs", new int[] { 0, 0 }, new int[] { 0, 6 }, new int[] { 5, 0 }, new int[] { 5, 6 }),
        new Feature("feature_tent1", new int[] { 0, 1 }, new int[] { 0, 5 }, new int[] { 5, 1 }, new int[] { 5, 5 }),
        new Feature("feature_tent2", new int[] { 0, 1 }, new int[] { 0, 5 }, new int[] { 5, 1 }, new int[] { 5, 5 }),
        new Feature(
            "feature_targets",
            new int[] { 0, 0 },
            new int[] { 0, 6 },
            new int[] { 1, 3 },
            new int[] { 2, 0 },
            new int[] { 2, 6 }) };
    /** Weight of the empty element; the cage with allays counts as empty because 1.7.10 has no allays. */
    private static final int EMPTY_WEIGHT = 7;

    private final TerrainProbe terrain;
    private final Random random;
    private final int originX;
    private final int originZ;
    private final int rotation;
    private int ground;

    OutpostLayout(World world, int x, int z) {
        this.terrain = new TerrainProbe(world);
        this.random = new Random((x >> 4) * 341873128712L ^ (z >> 4) * 132897987541L ^ world.getSeed());
        this.originX = x;
        this.originZ = z;
        this.rotation = this.random.nextInt(4);
    }

    private int worldX(int x, int z) {
        return this.originX + Orientation.transformX(x, z, Orientation.MIRROR_NONE, this.rotation);
    }

    private int worldZ(int x, int z) {
        return this.originZ + Orientation.transformZ(x, z, Orientation.MIRROR_NONE, this.rotation);
    }

    void build(List<StructureComponent> pieces) {
        int centerX = this.worldX(BASE_SIZE / 2, BASE_SIZE / 2);
        int centerZ = this.worldZ(BASE_SIZE / 2, BASE_SIZE / 2);
        if (this.terrain.isLiquidSurface(centerX, centerZ)) {
            return;
        }
        this.ground = this.terrain.getSurface(centerX, centerZ);
        int shift = this.random.nextInt(2);
        int towerX = this.worldX(shift, 0);
        int towerZ = this.worldZ(shift, 0);
        pieces.add(TemplatePiece.outpost("watchtower", towerX, this.ground, towerZ, this.rotation, true, 1.0F));
        pieces.add(
            TemplatePiece.outpost(
                "watchtower_overgrown",
                towerX,
                this.ground,
                towerZ,
                this.rotation,
                false,
                OVERGROWN_INTEGRITY));
        for (int[] plate : PLATES) {
            this.addFeatures(plate, pieces);
        }
    }

    /** Box of the base plate, in which guards spawn. */
    StructureBoundingBox getCamp() {
        int endX = this.worldX(BASE_SIZE - 1, BASE_SIZE - 1);
        int endZ = this.worldZ(BASE_SIZE - 1, BASE_SIZE - 1);
        StructureBoundingBox camp = new StructureBoundingBox(
            Math.min(this.originX, endX),
            this.ground,
            Math.min(this.originZ, endZ),
            Math.max(this.originX, endX),
            this.ground + BASE_HEIGHT - 1,
            Math.max(this.originZ, endZ));
        for (int[] plate : PLATES) {
            camp.expandTo(this.getPlateBox(plate));
        }
        return camp;
    }

    private StructureBoundingBox getPlateBox(int[] plate) {
        int x = this.worldX(plate[0], plate[1]);
        int z = this.worldZ(plate[0], plate[1]);
        int turn = this.rotation + plate[2] & 3;
        int endX = x + Orientation.transformX(PLATE_WIDTH - 1, PLATE_LENGTH - 1, Orientation.MIRROR_NONE, turn);
        int endZ = z + Orientation.transformZ(PLATE_WIDTH - 1, PLATE_LENGTH - 1, Orientation.MIRROR_NONE, turn);
        return new StructureBoundingBox(
            Math.min(x, endX),
            this.ground,
            Math.min(z, endZ),
            Math.max(x, endX),
            this.ground,
            Math.max(z, endZ));
    }

    private void addFeatures(int[] plate, List<StructureComponent> pieces) {
        int plateX = this.worldX(plate[0], plate[1]);
        int plateZ = this.worldZ(plate[0], plate[1]);
        int turn = this.rotation + plate[2] & 3;
        StructureBoundingBox bounds = this.getPlateBox(plate);
        List<StructureBoundingBox> taken = new ArrayList<StructureBoundingBox>();
        List<int[]> connectors = new ArrayList<int[]>(Arrays.asList(CONNECTORS));
        Collections.shuffle(connectors, this.random);
        for (int[] connector : connectors) {
            int x = plateX + Orientation.transformX(connector[0], connector[1], Orientation.MIRROR_NONE, turn);
            int z = plateZ + Orientation.transformZ(connector[0], connector[1], Orientation.MIRROR_NONE, turn);
            if (!this.terrain.isLiquidSurface(x, z)) {
                this.addFeature(x, this.terrain.getSurface(x, z) + 1, z, bounds, taken, pieces);
            }
        }
    }

    /** Tries the pool in random order until something fits or the empty element comes up. */
    private void addFeature(int x, int y, int z, StructureBoundingBox bounds, List<StructureBoundingBox> taken,
        List<StructureComponent> pieces) {
        List<Feature> pool = new ArrayList<Feature>(Arrays.asList(FEATURES));
        pool.addAll(Collections.<Feature>nCopies(EMPTY_WEIGHT, null));
        Collections.shuffle(pool, this.random);
        List<Integer> rotations = Arrays.asList(0, 1, 2, 3);
        for (Feature feature : pool) {
            if (feature == null) {
                return;
            }
            Collections.shuffle(rotations, this.random);
            for (int turn : rotations) {
                List<int[]> connectors = Arrays.asList(feature.connectors.clone());
                Collections.shuffle(connectors, this.random);
                for (int[] connector : connectors) {
                    int pieceX = x - Orientation.transformX(connector[0], connector[1], Orientation.MIRROR_NONE, turn);
                    int pieceZ = z - Orientation.transformZ(connector[0], connector[1], Orientation.MIRROR_NONE, turn);
                    TemplatePiece piece = TemplatePiece.outpost(feature.template, pieceX, y, pieceZ, turn, false, 1.0F);
                    StructureBoundingBox box = piece.getBoundingBox();
                    if (fits(box, bounds, taken)) {
                        taken.add(box);
                        pieces.add(piece);
                        return;
                    }
                }
            }
        }
    }

    private static boolean fits(StructureBoundingBox box, StructureBoundingBox bounds,
        List<StructureBoundingBox> taken) {
        if (box.minX < bounds.minX || box.maxX > bounds.maxX || box.minZ < bounds.minZ || box.maxZ > bounds.maxZ) {
            return false;
        }
        for (StructureBoundingBox other : taken) {
            if (box.intersectsWith(other.minX, other.minZ, other.maxX, other.maxZ)) {
                return false;
            }
        }
        return true;
    }
}
