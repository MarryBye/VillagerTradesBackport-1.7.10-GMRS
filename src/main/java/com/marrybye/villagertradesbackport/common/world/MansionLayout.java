package com.marrybye.villagertradesbackport.common.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.world.gen.structure.StructureComponent;

/** Turns the floor plan of a woodland mansion into template pieces like 26.4 WoodlandMansionPieces. */
final class MansionLayout {

    private static final int CELL = 8;
    private static final int NO_DOOR = -1;
    /** The room has no door, but this is the cell that places it. */
    private static final int SECRET = 4;

    /** Position and heading of the walk along the outer walls. */
    private static final class Walker {

        private int x;
        private int y;
        private int z;
        private int rotation;
        private String wall;

        private Walker(int x, int y, int z, int rotation, String wall) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.rotation = rotation;
            this.wall = wall;
        }

        private void move(int east, int south) {
            this.x += Orientation.transformX(east, south, Orientation.MIRROR_NONE, this.rotation);
            this.z += Orientation.transformZ(east, south, Orientation.MIRROR_NONE, this.rotation);
        }
    }

    private final Random random;
    private final int originX;
    private final int originY;
    private final int originZ;
    private final int rotation;
    private final MansionGrid plan;
    private final List<StructureComponent> pieces;

    private MansionLayout(Random random, int x, int y, int z, int rotation, List<StructureComponent> pieces) {
        this.random = random;
        this.originX = x;
        this.originY = y;
        this.originZ = z;
        this.rotation = rotation;
        this.pieces = pieces;
        this.plan = new MansionGrid(random);
    }

    static void create(Random random, int x, int y, int z, int rotation, List<StructureComponent> pieces) {
        new MansionLayout(random, x, y, z, rotation, pieces).build();
    }

    private void build() {
        this.add("entrance", -9, 0, 0, 0);
        this.addOuterWalls();
        this.addRoof(16, this.plan.base, this.plan.third);
        this.addRoof(27, this.plan.third, null);
        for (int floor = 0; floor < 3; ++floor) {
            this.addCorridors(floor);
            this.addRooms(floor);
        }
    }

    /** Adds a piece at an offset from the origin in the frame of the unrotated mansion. */
    private void add(String template, int east, int up, int south, int turn) {
        this.add(template, east, up, south, turn, Orientation.MIRROR_NONE);
    }

    private void add(String template, int east, int up, int south, int turn, int mirror) {
        this.pieces.add(
            TemplatePiece.mansion(
                template,
                this.originX + Orientation.transformX(east, south, Orientation.MIRROR_NONE, this.rotation),
                this.originY + up,
                this.originZ + Orientation.transformZ(east, south, Orientation.MIRROR_NONE, this.rotation),
                this.rotation + turn & 3,
                mirror));
    }

    private static int cellEast(int x) {
        return (x - MansionGrid.ENTRANCE_X - 1) * CELL;
    }

    private static int cellSouth(int y) {
        return CELL + (y - MansionGrid.ENTRANCE_Y - 1) * CELL;
    }

    private void addOuterWalls() {
        MansionGrid.Cells base = this.plan.base;
        int startX = MansionGrid.ENTRANCE_X + 1;
        int startY = MansionGrid.ENTRANCE_Y + 1;
        Walker first = new Walker(this.originX, this.originY, this.originZ, this.rotation, "wall_flat");
        first.move(0, 16);
        Walker second = new Walker(first.x, first.y + 8, first.z, first.rotation, "wall_window");
        this.walkOutline(first, base, startX, startY, startX, MansionGrid.ENTRANCE_Y);
        this.walkOutline(second, base, startX, startY, startX, MansionGrid.ENTRANCE_Y);

        MansionGrid.Cells third = this.plan.third;
        for (int y = 0; y < MansionGrid.SIZE; ++y) {
            for (int x = MansionGrid.SIZE - 1; x >= 0; --x) {
                if (third.isHouse(x, y)) {
                    Walker top = new Walker(first.x, first.y + 19, first.z, first.rotation, "wall_window");
                    int turned = top.rotation;
                    top.rotation = this.rotation;
                    top.move(cellEast(x), cellSouth(y));
                    top.rotation = turned;
                    this.addWall(top);
                    this.walkOutline(top, third, x, y, x, y);
                    return;
                }
            }
        }
    }

    /** Follows the outline clockwise, starting southwards, until it is back at the end cell. */
    private void walkOutline(Walker walker, MansionGrid.Cells cells, int startX, int startY, int endX, int endY) {
        int x = startX;
        int y = startY;
        int heading = Orientation.SOUTH;
        do {
            int nextX = x + Orientation.stepX(heading);
            int nextY = y + Orientation.stepZ(heading);
            int left = Orientation.counterClockwise(heading);
            if (!cells.isHouse(nextX, nextY)) {
                walker.move(0, -1);
                this.addAt(walker, "wall_corner", 0);
                walker.move(6, -7);
                walker.rotation = walker.rotation + 1 & 3;
                heading = Orientation.clockwise(heading);
                if (x != endX || y != endY || heading != Orientation.SOUTH) {
                    this.addWall(walker);
                }
            } else if (cells.isHouse(nextX + Orientation.stepX(left), nextY + Orientation.stepZ(left))) {
                walker.move(8, 6);
                walker.rotation = walker.rotation + 3 & 3;
                x = nextX;
                y = nextY;
                heading = left;
            } else {
                x = nextX;
                y = nextY;
                if (x != endX || y != endY || heading != Orientation.SOUTH) {
                    this.addWall(walker);
                }
            }
        } while (x != endX || y != endY || heading != Orientation.SOUTH);
    }

    private void addWall(Walker walker) {
        this.addAt(walker, walker.wall, 7);
        walker.move(0, 8);
    }

    private void addAt(Walker walker, String template, int east) {
        this.pieces.add(
            TemplatePiece.mansion(
                template,
                walker.x + Orientation.transformX(east, 0, Orientation.MIRROR_NONE, walker.rotation),
                walker.y,
                walker.z + Orientation.transformZ(east, 0, Orientation.MIRROR_NONE, walker.rotation),
                walker.rotation,
                Orientation.MIRROR_NONE));
    }

    private void addRoof(int up, MansionGrid.Cells cells, MansionGrid.Cells above) {
        for (int y = 0; y < MansionGrid.SIZE; ++y) {
            for (int x = 0; x < MansionGrid.SIZE; ++x) {
                if (cells.isHouse(x, y) && (above == null || !above.isHouse(x, y))) {
                    this.addRoofEdges(cells, x, y, up);
                }
            }
        }
        if (above != null) {
            for (int y = 0; y < MansionGrid.SIZE; ++y) {
                for (int x = 0; x < MansionGrid.SIZE; ++x) {
                    if (cells.isHouse(x, y) && above.isHouse(x, y)) {
                        this.addSmallWalls(cells, x, y, up);
                    }
                }
            }
        }
        for (int y = 0; y < MansionGrid.SIZE; ++y) {
            for (int x = 0; x < MansionGrid.SIZE; ++x) {
                if (cells.isHouse(x, y) && (above == null || !above.isHouse(x, y))) {
                    this.addRoofCorners(cells, x, y, up);
                }
            }
        }
    }

    private void addRoofEdges(MansionGrid.Cells cells, int x, int y, int up) {
        int east = cellEast(x);
        int south = cellSouth(y);
        this.add("roof", east, up + 3, south, 0);
        if (!cells.isHouse(x + 1, y)) {
            this.add("roof_front", east + 6, up, south, 0);
        }
        if (!cells.isHouse(x - 1, y)) {
            this.add("roof_front", east, up, south + 7, 2);
        }
        if (!cells.isHouse(x, y - 1)) {
            this.add("roof_front", east - 1, up, south, 3);
        }
        if (!cells.isHouse(x, y + 1)) {
            this.add("roof_front", east + 6, up, south + 6, 1);
        }
    }

    /** Walls between the roof of the second floor and a third floor that reaches the outer wall. */
    private void addSmallWalls(MansionGrid.Cells cells, int x, int y, int up) {
        int east = cellEast(x);
        int south = cellSouth(y);
        boolean openEast = !cells.isHouse(x + 1, y);
        boolean openWest = !cells.isHouse(x - 1, y);
        boolean openNorth = !cells.isHouse(x, y - 1);
        boolean openSouth = !cells.isHouse(x, y + 1);
        if (openEast) {
            this.add("small_wall", east + 7, up, south, 0);
        }
        if (openWest) {
            this.add("small_wall", east - 1, up, south + 6, 2);
        }
        if (openNorth) {
            this.add("small_wall", east, up, south - 1, 3);
        }
        if (openSouth) {
            this.add("small_wall", east + 6, up, south + 7, 1);
        }
        if (openEast && openNorth) {
            this.add("small_wall_corner", east + 7, up, south - 2, 0);
        }
        if (openEast && openSouth) {
            this.add("small_wall_corner", east + 8, up, south + 7, 1);
        }
        if (openWest && openNorth) {
            this.add("small_wall_corner", east - 2, up, south - 1, 3);
        }
        if (openWest && openSouth) {
            this.add("small_wall_corner", east - 1, up, south + 8, 2);
        }
    }

    private void addRoofCorners(MansionGrid.Cells cells, int x, int y, int up) {
        int east = cellEast(x);
        int south = cellSouth(y);
        boolean houseNorth = cells.isHouse(x, y - 1);
        boolean houseSouth = cells.isHouse(x, y + 1);
        if (!cells.isHouse(x + 1, y)) {
            if (!houseSouth) {
                this.add("roof_corner", east + 6, up, south + 6, 0);
            } else if (cells.isHouse(x + 1, y + 1)) {
                this.add("roof_inner_corner", east + 6, up, south + 5, 0);
            }
            if (!houseNorth) {
                this.add("roof_corner", east + 6, up, south, 3);
            } else if (cells.isHouse(x + 1, y - 1)) {
                this.add("roof_inner_corner", east + 9, up, south - 2, 1);
            }
        }
        if (!cells.isHouse(x - 1, y)) {
            if (!houseSouth) {
                this.add("roof_corner", east, up, south + 6, 1);
            } else if (cells.isHouse(x - 1, y + 1)) {
                this.add("roof_inner_corner", east - 3, up, south + 8, 3);
            }
            if (!houseNorth) {
                this.add("roof_corner", east, up, south, 2);
            } else if (cells.isHouse(x - 1, y - 1)) {
                this.add("roof_inner_corner", east, up, south + 1, 2);
            }
        }
    }

    private static int floorHeight(int floor) {
        return floor == 2 ? 19 : floor * 8;
    }

    private boolean leadsToCorridor(MansionGrid.Cells cells, int floor, int x, int y) {
        return cells.get(x, y) == MansionGrid.CORRIDOR
            || (this.plan.rooms[floor].get(x, y) & MansionGrid.OPEN_TO_CORRIDOR) != 0;
    }

    private void addCorridors(int floor) {
        MansionGrid.Cells cells = floor == 2 ? this.plan.third : this.plan.base;
        String suffix = floor == 0 ? "_1" : "_2";
        int up = floorHeight(floor);
        for (int y = 0; y < MansionGrid.SIZE; ++y) {
            for (int x = 0; x < MansionGrid.SIZE; ++x) {
                if (cells.get(x, y) != MansionGrid.CORRIDOR) {
                    continue;
                }
                int east = cellEast(x);
                int south = cellSouth(y);
                this.add("corridor_floor", east, up, south, 0);
                if (this.leadsToCorridor(cells, floor, x, y - 1)) {
                    this.add("carpet_north", east + 1, up + 1, south, 0);
                }
                if (this.leadsToCorridor(cells, floor, x + 1, y)) {
                    this.add("carpet_east", east + 5, up + 1, south + 1, 0);
                }
                if (this.leadsToCorridor(cells, floor, x, y + 1)) {
                    this.add("carpet_south" + suffix, east - 1, up, south + 5, 0);
                }
                if (this.leadsToCorridor(cells, floor, x - 1, y)) {
                    this.add("carpet_west" + suffix, east - 1, up, south - 1, 0);
                }
            }
        }
    }

    private void addRooms(int floor) {
        MansionGrid.Cells cells = floor == 2 ? this.plan.third : this.plan.base;
        for (int y = 0; y < MansionGrid.SIZE; ++y) {
            for (int x = 0; x < MansionGrid.SIZE; ++x) {
                if (cells.get(x, y) == MansionGrid.ROOM || floor == 2 && cells.get(x, y) == MansionGrid.START_ROOM) {
                    this.addRoom(cells, floor, x, y);
                }
            }
        }
    }

    private int pickDoor(MansionGrid.Cells cells, int room, int x, int y) {
        List<Integer> doors = new ArrayList<Integer>();
        if ((room & MansionGrid.DOOR) != 0) {
            for (int direction : Orientation.HORIZONTAL) {
                if (cells.get(x + Orientation.stepX(direction), y + Orientation.stepZ(direction))
                    == MansionGrid.CORRIDOR) {
                    doors.add(direction);
                }
            }
        }
        if (!doors.isEmpty()) {
            return doors.get(this.random.nextInt(doors.size()));
        }
        return (room & MansionGrid.ORIGIN) != 0 ? SECRET : NO_DOOR;
    }

    private void addRoom(MansionGrid.Cells cells, int floor, int x, int y) {
        int room = this.plan.rooms[floor].get(x, y);
        int roomId = room & MansionGrid.ID_MASK;
        boolean stairsTop = cells.get(x, y) == MansionGrid.START_ROOM && (room & MansionGrid.OPEN_TO_CORRIDOR) != 0;
        int door = this.pickDoor(cells, room, x, y);
        int east = cellEast(x) - 1;
        int south = cellSouth(y);
        int up = floorHeight(floor);
        String wall = floor == 0 ? "indoors_wall_1" : "indoors_wall_2";
        String doorway = floor == 0 ? "indoors_door_1" : "indoors_door_2";
        if (cells.isHouse(x - 1, y) && !this.plan.isSameRoom(x - 1, y, floor, roomId)) {
            this.add(door == Orientation.WEST ? doorway : wall, east, up, south, 0);
        }
        if (cells.get(x + 1, y) == MansionGrid.CORRIDOR && !stairsTop) {
            this.add(door == Orientation.EAST ? doorway : wall, east + 8, up, south, 0);
        }
        if (cells.isHouse(x, y + 1) && !this.plan.isSameRoom(x, y + 1, floor, roomId)) {
            this.add(door == Orientation.SOUTH ? doorway : wall, east + 7, up, south + 7, 1);
        }
        if (cells.get(x, y - 1) == MansionGrid.CORRIDOR && !stairsTop) {
            this.add(door == Orientation.NORTH ? doorway : wall, east + 7, up, south - 1, 1);
        }
        switch (room & MansionGrid.TYPE_MASK) {
            case MansionGrid.ROOM_1X1:
                this.addSingleRoom(floor, door, east, up, south);
                break;
            case MansionGrid.ROOM_1X2:
                if (door != NO_DOOR) {
                    this.addDoubleRoom(
                        floor,
                        door,
                        this.plan.getOtherHalf(x, y, floor, roomId),
                        (room & MansionGrid.STAIRS) != 0,
                        east,
                        up,
                        south);
                }
                break;
            case MansionGrid.ROOM_2X2:
                if (door == SECRET) {
                    this.add("2x2_s1", east + 1, up, south, 0);
                } else if (door != NO_DOOR) {
                    int side = Orientation.clockwise(door);
                    if (!this.plan
                        .isSameRoom(x + Orientation.stepX(side), y + Orientation.stepZ(side), floor, roomId)) {
                        side = Orientation.opposite(side);
                    }
                    this.addLargeRoom(floor, door, side, east, up, south);
                }
                break;
            default:
                break;
        }
    }

    private String pick(String prefix, int count) {
        return prefix + (this.random.nextInt(count) + 1);
    }

    private void addSingleRoom(int floor, int door, int east, int up, int south) {
        String template = this.pick(floor == 0 ? "1x1_a" : "1x1_b", 5);
        switch (door) {
            case Orientation.EAST:
                this.add(template, east + 1, up, south, 0);
                break;
            case Orientation.SOUTH:
                this.add(template, east + 7, up, south, 1);
                break;
            case Orientation.WEST:
                this.add(template, east + 7, up, south + 6, 2);
                break;
            case Orientation.NORTH:
                this.add(template, east + 1, up, south + 6, 3);
                break;
            default:
                this.add(this.pick("1x1_as", 4), east + 1, up, south, 0);
                break;
        }
    }

    private String pickSideEntrance(int floor, boolean stairs) {
        return floor == 0 ? this.pick("1x2_a", 9) : stairs ? "1x2_c_stairs" : this.pick("1x2_c", 4);
    }

    private String pickFrontEntrance(int floor, boolean stairs) {
        return floor == 0 ? this.pick("1x2_b", 5) : stairs ? "1x2_d_stairs" : this.pick("1x2_d", 5);
    }

    /** @param other direction from the cell with the door to the other cell of the room */
    private void addDoubleRoom(int floor, int door, int other, boolean stairs, int east, int up, int south) {
        if (door == SECRET) {
            String template = floor == 0 ? this.pick("1x2_s", 2) : "1x2_se1";
            if (other == Orientation.EAST) {
                this.add(template, east + 15, up, south, 1);
            } else if (other == Orientation.SOUTH) {
                this.add(template, east + 1, up, south, 0);
            }
            return;
        }
        if (other == Orientation.opposite(door)) {
            String template = this.pickFrontEntrance(floor, stairs);
            switch (door) {
                case Orientation.SOUTH:
                    this.add(template, east + 1, up, south - 8, 0);
                    break;
                case Orientation.NORTH:
                    this.add(template, east + 7, up, south + 14, 2);
                    break;
                case Orientation.WEST:
                    this.add(template, east + 15, up, south, 1);
                    break;
                default:
                    this.add(template, east - 7, up, south + 6, 3);
                    break;
            }
            return;
        }
        String template = this.pickSideEntrance(floor, stairs);
        boolean first = other == Orientation.SOUTH || other == Orientation.EAST;
        switch (door) {
            case Orientation.EAST:
                if (first) {
                    this.add(template, east + 1, up, south, 0);
                } else {
                    this.add(template, east + 1, up, south + 6, 0, Orientation.MIRROR_LEFT_RIGHT);
                }
                break;
            case Orientation.WEST:
                if (first) {
                    this.add(template, east + 7, up, south, 0, Orientation.MIRROR_FRONT_BACK);
                } else {
                    this.add(template, east + 7, up, south + 6, 2);
                }
                break;
            case Orientation.SOUTH:
                if (first) {
                    this.add(template, east + 1, up, south, 1, Orientation.MIRROR_LEFT_RIGHT);
                } else {
                    this.add(template, east + 7, up, south, 1);
                }
                break;
            default:
                if (first) {
                    this.add(template, east + 1, up, south + 6, 3);
                } else {
                    this.add(template, east + 7, up, south + 6, 1, Orientation.MIRROR_FRONT_BACK);
                }
                break;
        }
    }

    /** @param side direction in which the room continues next to the door */
    private void addLargeRoom(int floor, int door, int side, int east, int up, int south) {
        String template = floor == 0 ? this.pick("2x2_a", 4) : this.pick("2x2_b", 5);
        boolean first = side == Orientation.SOUTH || side == Orientation.EAST;
        switch (door) {
            case Orientation.EAST:
                if (first) {
                    this.add(template, east - 7, up, south, 0);
                } else {
                    this.add(template, east - 7, up, south + 6, 0, Orientation.MIRROR_LEFT_RIGHT);
                }
                break;
            case Orientation.WEST:
                if (first) {
                    this.add(template, east + 15, up, south, 0, Orientation.MIRROR_FRONT_BACK);
                } else {
                    this.add(template, east + 15, up, south + 6, 2);
                }
                break;
            case Orientation.SOUTH:
                if (first) {
                    this.add(template, east + 1, up, south - 8, 1, Orientation.MIRROR_LEFT_RIGHT);
                } else {
                    this.add(template, east + 7, up, south - 8, 1);
                }
                break;
            default:
                if (first) {
                    this.add(template, east + 1, up, south + 14, 3);
                } else {
                    this.add(template, east + 7, up, south + 14, 3, Orientation.MIRROR_LEFT_RIGHT);
                }
                break;
        }
    }
}
