package com.marrybye.villagertradesbackport.common.world;

/** Horizontal directions and quarter turns of structure templates. Rotations count clockwise quarter turns. */
final class Orientation {

    static final int SOUTH = 0;
    static final int WEST = 1;
    static final int NORTH = 2;
    static final int EAST = 3;
    /** All directions in the order in which vanilla iterates them. */
    static final int[] HORIZONTAL = { NORTH, EAST, SOUTH, WEST };

    static final int MIRROR_NONE = 0;
    static final int MIRROR_LEFT_RIGHT = 1;
    static final int MIRROR_FRONT_BACK = 2;

    private static final int[] STEP_X = { 0, -1, 0, 1 };
    private static final int[] STEP_Z = { 1, 0, -1, 0 };

    private Orientation() {}

    static int stepX(int direction) {
        return STEP_X[direction];
    }

    static int stepZ(int direction) {
        return STEP_Z[direction];
    }

    static int clockwise(int direction) {
        return direction + 1 & 3;
    }

    static int counterClockwise(int direction) {
        return direction + 3 & 3;
    }

    static int opposite(int direction) {
        return direction + 2 & 3;
    }

    /** Direction by its name in block states, or -1. */
    static int byName(String name) {
        switch (name) {
            case "south":
                return SOUTH;
            case "west":
                return WEST;
            case "north":
                return NORTH;
            case "east":
                return EAST;
            default:
                return -1;
        }
    }

    /** Applies a mirror and then a rotation to a direction. */
    static int transform(int direction, int mirror, int rotation) {
        boolean flip = mirror == MIRROR_LEFT_RIGHT && (direction & 1) == 0
            || mirror == MIRROR_FRONT_BACK && (direction & 1) == 1;
        return (flip ? opposite(direction) : direction) + rotation & 3;
    }

    /** X of a template position after mirroring and rotating around the template origin. */
    static int transformX(int x, int z, int mirror, int rotation) {
        int mirroredX = mirror == MIRROR_FRONT_BACK ? -x : x;
        int mirroredZ = mirror == MIRROR_LEFT_RIGHT ? -z : z;
        switch (rotation) {
            case 1:
                return -mirroredZ;
            case 2:
                return -mirroredX;
            case 3:
                return mirroredZ;
            default:
                return mirroredX;
        }
    }

    /** Z of a template position after mirroring and rotating around the template origin. */
    static int transformZ(int x, int z, int mirror, int rotation) {
        int mirroredX = mirror == MIRROR_FRONT_BACK ? -x : x;
        int mirroredZ = mirror == MIRROR_LEFT_RIGHT ? -z : z;
        switch (rotation) {
            case 1:
                return mirroredX;
            case 2:
                return -mirroredZ;
            case 3:
                return -mirroredX;
            default:
                return mirroredZ;
        }
    }
}
