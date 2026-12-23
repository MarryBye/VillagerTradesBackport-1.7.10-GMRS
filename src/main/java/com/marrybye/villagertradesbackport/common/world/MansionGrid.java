package com.marrybye.villagertradesbackport.common.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Floor plan of a woodland mansion: corridors grow from the entrance hall and the gaps between them become rooms. */
final class MansionGrid {

    static final int CLEAR = 0;
    static final int CORRIDOR = 1;
    static final int ROOM = 2;
    static final int START_ROOM = 3;
    private static final int BLOCKED = 5;

    static final int ROOM_1X1 = 0x10000;
    static final int ROOM_1X2 = 0x20000;
    static final int ROOM_2X2 = 0x40000;
    static final int TYPE_MASK = 0xF0000;
    static final int ID_MASK = 0xFFFF;
    static final int ORIGIN = 0x100000;
    static final int DOOR = 0x200000;
    static final int STAIRS = 0x400000;
    static final int OPEN_TO_CORRIDOR = 0x800000;

    static final int SIZE = 11;
    static final int ENTRANCE_X = 7;
    static final int ENTRANCE_Y = 4;

    /** Square of cells that reads as blocked outside of its bounds. */
    static final class Cells {

        private final int[][] values = new int[SIZE][SIZE];

        int get(int x, int y) {
            return x >= 0 && x < SIZE && y >= 0 && y < SIZE ? this.values[x][y] : BLOCKED;
        }

        void set(int x, int y, int value) {
            if (x >= 0 && x < SIZE && y >= 0 && y < SIZE) {
                this.values[x][y] = value;
            }
        }

        private void fill(int fromX, int fromY, int toX, int toY, int value) {
            for (int x = fromX; x <= toX; ++x) {
                for (int y = fromY; y <= toY; ++y) {
                    this.set(x, y, value);
                }
            }
        }

        private void claim(int x, int y, int value) {
            if (this.get(x, y) == CLEAR) {
                this.set(x, y, value);
            }
        }

        private boolean touchesCorridor(int x, int y) {
            return this.get(x - 1, y) == CORRIDOR || this.get(x + 1, y) == CORRIDOR
                || this.get(x, y - 1) == CORRIDOR
                || this.get(x, y + 1) == CORRIDOR;
        }

        boolean isHouse(int x, int y) {
            int value = this.get(x, y);
            return value != CLEAR && value != BLOCKED;
        }

        private int house(int x, int y) {
            return this.isHouse(x, y) ? 1 : 0;
        }
    }

    private final Random random;
    /** Plan of the first two floors. */
    final Cells base = new Cells();
    final Cells third = new Cells();
    /** Room type, number and flags per floor. */
    final Cells[] rooms = { new Cells(), new Cells(), new Cells() };

    MansionGrid(Random random) {
        this.random = random;
        int x = ENTRANCE_X;
        int y = ENTRANCE_Y;
        this.base.fill(x, y, x + 1, y + 1, START_ROOM);
        this.base.fill(x - 1, y, x - 1, y + 1, ROOM);
        this.base.fill(x + 2, y - 2, x + 3, y + 3, BLOCKED);
        this.base.fill(x + 1, y - 2, x + 1, y - 1, CORRIDOR);
        this.base.fill(x + 1, y + 2, x + 1, y + 3, CORRIDOR);
        this.base.set(x - 1, y - 1, CORRIDOR);
        this.base.set(x - 1, y + 2, CORRIDOR);
        this.base.fill(0, 0, SIZE, 1, BLOCKED);
        this.base.fill(0, 9, SIZE, SIZE, BLOCKED);
        this.growCorridor(this.base, x, y - 2, Orientation.WEST, 6);
        this.growCorridor(this.base, x, y + 3, Orientation.WEST, 6);
        this.growCorridor(this.base, x - 2, y - 1, Orientation.WEST, 3);
        this.growCorridor(this.base, x - 2, y + 2, Orientation.WEST, 3);
        fillNotches(this.base);

        this.findRooms(this.base, this.rooms[0]);
        this.findRooms(this.base, this.rooms[1]);
        this.rooms[0].fill(x + 1, y, x + 1, y + 1, OPEN_TO_CORRIDOR);
        this.rooms[1].fill(x + 1, y, x + 1, y + 1, OPEN_TO_CORRIDOR);
        this.planThirdFloor();
        this.findRooms(this.third, this.rooms[2]);
    }

    boolean isSameRoom(int x, int y, int floor, int roomId) {
        return (this.rooms[floor].get(x, y) & ID_MASK) == roomId;
    }

    /** Direction from one cell of a double room to the other, or -1. */
    int getOtherHalf(int x, int y, int floor, int roomId) {
        for (int direction : Orientation.HORIZONTAL) {
            if (this.isSameRoom(x + Orientation.stepX(direction), y + Orientation.stepZ(direction), floor, roomId)) {
                return direction;
            }
        }
        return -1;
    }

    private void growCorridor(Cells cells, int x, int y, int heading, int depth) {
        if (depth <= 0) {
            return;
        }
        int nextX = x + Orientation.stepX(heading);
        int nextY = y + Orientation.stepZ(heading);
        cells.set(x, y, CORRIDOR);
        cells.claim(nextX, nextY, CORRIDOR);
        for (int attempt = 0; attempt < 8; ++attempt) {
            int turn = this.random.nextInt(4);
            if (turn == Orientation.opposite(heading) || turn == Orientation.EAST && this.random.nextBoolean()) {
                continue;
            }
            int turnX = Orientation.stepX(turn);
            int turnY = Orientation.stepZ(turn);
            if (cells.get(nextX + turnX, nextY + turnY) == CLEAR
                && cells.get(nextX + turnX * 2, nextY + turnY * 2) == CLEAR) {
                this.growCorridor(cells, nextX + turnX, nextY + turnY, turn, depth - 1);
                break;
            }
        }
        int right = Orientation.clockwise(heading);
        int sideX = Orientation.stepX(right);
        int sideY = Orientation.stepZ(right);
        cells.claim(x + sideX, y + sideY, ROOM);
        cells.claim(x - sideX, y - sideY, ROOM);
        cells.claim(nextX + sideX, nextY + sideY, ROOM);
        cells.claim(nextX - sideX, nextY - sideY, ROOM);
        cells.claim(nextX + Orientation.stepX(heading), nextY + Orientation.stepZ(heading), ROOM);
        cells.claim(x + sideX * 2, y + sideY * 2, ROOM);
        cells.claim(x - sideX * 2, y - sideY * 2, ROOM);
    }

    /** Turns narrow gaps in the outline into rooms until the outline is smooth. */
    private static void fillNotches(Cells cells) {
        boolean changed;
        do {
            changed = false;
            for (int y = 0; y < SIZE; ++y) {
                for (int x = 0; x < SIZE; ++x) {
                    if (cells.get(x, y) != CLEAR) {
                        continue;
                    }
                    int sides = cells.house(x + 1, y) + cells.house(x - 1, y)
                        + cells.house(x, y + 1)
                        + cells.house(x, y - 1);
                    int corners = cells.house(x + 1, y + 1) + cells.house(x - 1, y + 1)
                        + cells.house(x + 1, y - 1)
                        + cells.house(x - 1, y - 1);
                    if (sides >= 3 || sides == 2 && corners <= 1) {
                        cells.set(x, y, ROOM);
                        changed = true;
                    }
                }
            }
        } while (changed);
    }

    /** The third floor starts at the stairs in one of the double rooms of the second floor. */
    private void planThirdFloor() {
        Cells second = this.rooms[1];
        List<int[]> candidates = new ArrayList<int[]>();
        for (int y = 0; y < SIZE; ++y) {
            for (int x = 0; x < SIZE; ++x) {
                int room = second.get(x, y);
                if ((room & TYPE_MASK) == ROOM_1X2 && (room & DOOR) != 0) {
                    candidates.add(new int[] { x, y });
                }
            }
        }
        if (candidates.isEmpty()) {
            this.third.fill(0, 0, SIZE, SIZE, BLOCKED);
            return;
        }
        int[] stairs = candidates.get(this.random.nextInt(candidates.size()));
        int room = second.get(stairs[0], stairs[1]);
        int direction = this.getOtherHalf(stairs[0], stairs[1], 1, room & ID_MASK);
        int endX = stairs[0] + Orientation.stepX(direction);
        int endY = stairs[1] + Orientation.stepZ(direction);
        for (int y = 0; y < SIZE; ++y) {
            for (int x = 0; x < SIZE; ++x) {
                if (!this.base.isHouse(x, y)) {
                    this.third.set(x, y, BLOCKED);
                }
            }
        }
        this.third.set(stairs[0], stairs[1], START_ROOM);
        this.third.set(endX, endY, START_ROOM);
        List<Integer> exits = new ArrayList<Integer>();
        for (int exit : Orientation.HORIZONTAL) {
            if (this.third.get(endX + Orientation.stepX(exit), endY + Orientation.stepZ(exit)) == CLEAR) {
                exits.add(exit);
            }
        }
        if (exits.isEmpty()) {
            this.third.fill(0, 0, SIZE, SIZE, BLOCKED);
            return;
        }
        second.set(stairs[0], stairs[1], room | STAIRS);
        this.rooms[2].set(endX, endY, OPEN_TO_CORRIDOR);
        int exit = exits.get(this.random.nextInt(exits.size()));
        this.growCorridor(this.third, endX + Orientation.stepX(exit), endY + Orientation.stepZ(exit), exit, 4);
        fillNotches(this.third);
    }

    /** Groups room cells into rooms of one, two or four cells and picks a cell with a door for each of them. */
    private void findRooms(Cells plan, Cells result) {
        List<int[]> cells = new ArrayList<int[]>();
        for (int y = 0; y < SIZE; ++y) {
            for (int x = 0; x < SIZE; ++x) {
                if (plan.get(x, y) == ROOM) {
                    cells.add(new int[] { x, y });
                }
            }
        }
        Collections.shuffle(cells, this.random);
        int[][] squares = { { 1, 1 }, { -1, 1 }, { -1, -1 } };
        int[][] pairs = { { 1, 0 }, { 0, 1 }, { -1, 0 }, { 0, -1 } };
        int roomId = 10;
        for (int[] cell : cells) {
            int x = cell[0];
            int y = cell[1];
            if (result.get(x, y) != CLEAR) {
                continue;
            }
            int type = ROOM_1X1;
            int otherX = x;
            int otherY = y;
            for (int[] square : squares) {
                if (isFree(plan, result, x + square[0], y) && isFree(plan, result, x, y + square[1])
                    && isFree(plan, result, x + square[0], y + square[1])) {
                    type = ROOM_2X2;
                    otherX = x + square[0];
                    otherY = y + square[1];
                    break;
                }
            }
            for (int i = 0; type == ROOM_1X1 && i < pairs.length; ++i) {
                if (isFree(plan, result, x + pairs[i][0], y + pairs[i][1])) {
                    type = ROOM_1X2;
                    otherX = x + pairs[i][0];
                    otherY = y + pairs[i][1];
                }
            }
            this.addRoom(
                plan,
                result,
                Math.min(x, otherX),
                Math.min(y, otherY),
                Math.max(x, otherX),
                Math.max(y, otherY),
                type | roomId++);
        }
    }

    private static boolean isFree(Cells plan, Cells result, int x, int y) {
        return plan.get(x, y) == ROOM && result.get(x, y) == CLEAR;
    }

    private void addRoom(Cells plan, Cells result, int minX, int minY, int maxX, int maxY, int room) {
        int doorX = this.random.nextBoolean() ? minX : maxX;
        int doorY = this.random.nextBoolean() ? minY : maxY;
        int flipX = minX + maxX;
        int flipY = minY + maxY;
        int[][] corners = { { doorX, doorY }, { flipX - doorX, flipY - doorY }, { flipX - doorX, doorY },
            { doorX, flipY - doorY } };
        int[] origin = { minX, minY };
        int flags = ORIGIN;
        for (int[] corner : corners) {
            if (plan.touchesCorridor(corner[0], corner[1])) {
                origin = corner;
                flags |= DOOR;
                break;
            }
        }
        result.fill(minX, minY, maxX, maxY, room);
        result.set(origin[0], origin[1], room | flags);
    }
}
