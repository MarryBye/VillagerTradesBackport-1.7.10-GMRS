package com.marrybye.villagertradesbackport.client.renderer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.Facing;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.marrybye.villagertradesbackport.VillagerTradesBackport;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Block model of 26.4 that is ready to be drawn. */
@SideOnly(Side.CLIENT)
public final class BlockModel {

    static final BlockModel EMPTY = new BlockModel();

    private static final int DOWN = 0;
    private static final int UP = 1;
    private static final int NORTH = 2;
    private static final int SOUTH = 3;
    private static final int WEST = 4;
    private static final int EAST = 5;
    private static final String[] SIDES = { "down", "up", "north", "south", "west", "east" };
    /** Brightness by side as in the renderer of 1.7.10. */
    private static final float[] SHADES = { 0.5F, 1.0F, 0.8F, 0.8F, 0.6F, 0.6F };
    /** The side a side comes to with a clockwise quarter turn. */
    private static final int[] CLOCKWISE = { DOWN, UP, EAST, WEST, NORTH, SOUTH };
    /** Corners of the sides: 0 is the lower bound and 1 the upper one of x, y and z. The texture starts top left. */
    private static final int[][][] CORNERS = { { { 0, 0, 1 }, { 0, 0, 0 }, { 1, 0, 0 }, { 1, 0, 1 } },
        { { 0, 1, 0 }, { 0, 1, 1 }, { 1, 1, 1 }, { 1, 1, 0 } }, { { 1, 1, 0 }, { 1, 0, 0 }, { 0, 0, 0 }, { 0, 1, 0 } },
        { { 0, 1, 1 }, { 0, 0, 1 }, { 1, 0, 1 }, { 1, 1, 1 } }, { { 0, 1, 0 }, { 0, 0, 0 }, { 0, 0, 1 }, { 0, 1, 1 } },
        { { 1, 1, 1 }, { 1, 0, 1 }, { 1, 0, 0 }, { 1, 1, 0 } } };

    private static final class Quad {

        final double[][] corners = new double[4][];
        final double[] u = new double[4];
        final double[] v = new double[4];
        IIcon icon;
        int side;
        /** Neighbor that hides the quad, or -1. */
        int hiddenBy = -1;
        float shade;
    }

    /** Quads by the number of quarter turns. */
    private final Quad[][] quads = new Quad[4][];

    private BlockModel() {
        for (int turn = 0; turn < 4; ++turn) {
            this.quads[turn] = new Quad[0];
        }
    }

    BlockModel(JsonArray elements, Map<String, String> textures, IIconRegister register) {
        if (elements == null) {
            throw new JsonParseException("No elements");
        }
        Map<String, IIcon> icons = new HashMap<String, IIcon>();
        List<Quad> list = new ArrayList<Quad>();
        for (JsonElement element : elements) {
            JsonObject box = element.getAsJsonObject();
            for (int side = 0; side < SIDES.length; ++side) {
                JsonElement face = box.getAsJsonObject("faces")
                    .get(SIDES[side]);
                if (face != null) {
                    list.add(createQuad(box, face.getAsJsonObject(), side, textures, icons, register));
                }
            }
        }
        this.quads[0] = list.toArray(new Quad[0]);
        for (int turn = 1; turn < 4; ++turn) {
            this.quads[turn] = new Quad[list.size()];
            for (int i = 0; i < list.size(); ++i) {
                this.quads[turn][i] = turn(this.quads[turn - 1][i]);
            }
        }
    }

    private static Quad createQuad(JsonObject box, JsonObject face, int side, Map<String, String> textures,
        Map<String, IIcon> icons, IIconRegister register) {
        double[] from = readNumbers(box.get("from"));
        double[] to = readNumbers(box.get("to"));
        Quad quad = new Quad();
        quad.side = side;
        quad.shade = SHADES[box.has("shade_direction_override") ? UP : side];
        if (face.has("cullface")) {
            String cullface = face.get("cullface")
                .getAsString();
            for (int i = 0; i < SIDES.length; ++i) {
                quad.hiddenBy = SIDES[i].equals(cullface) ? i : quad.hiddenBy;
            }
        }
        String texture = face.get("texture")
            .getAsString();
        for (int depth = 0; texture != null && texture.startsWith("#") && depth < 8; ++depth) {
            texture = textures.get(texture.substring(1));
        }
        if (texture == null) {
            throw new JsonParseException("Unknown texture " + face.get("texture"));
        }
        String name = BlockModels.getName(texture);
        IIcon icon = icons.get(name);
        if (icon == null) {
            icon = register.registerIcon(VillagerTradesBackport.MODID + ":" + name);
            icons.put(name, icon);
        }
        quad.icon = icon;
        double[] uv = face.has("uv") ? readNumbers(face.get("uv")) : getDefaultTexture(side, from, to);
        int turns = face.has("rotation") ? face.get("rotation")
            .getAsInt() / 90 : 0;
        for (int i = 0; i < 4; ++i) {
            int[] corner = CORNERS[side][i];
            double[] position = new double[3];
            for (int axis = 0; axis < 3; ++axis) {
                position[axis] = (corner[axis] == 0 ? from[axis] : to[axis]) / 16.0D;
            }
            if (box.has("rotation")) {
                rotate(position, box.getAsJsonObject("rotation"));
            }
            quad.corners[i] = position;
            int textureCorner = i + turns & 3;
            quad.u[i] = textureCorner < 2 ? uv[0] : uv[2];
            quad.v[i] = textureCorner == 0 || textureCorner == 3 ? uv[1] : uv[3];
        }
        return quad;
    }

    private static double[] readNumbers(JsonElement element) {
        JsonArray array = element.getAsJsonArray();
        double[] numbers = new double[array.size()];
        for (int i = 0; i < numbers.length; ++i) {
            numbers[i] = array.get(i)
                .getAsDouble();
        }
        return numbers;
    }

    private static double[] getDefaultTexture(int side, double[] from, double[] to) {
        switch (side) {
            case DOWN:
                return new double[] { from[0], 16.0D - to[2], to[0], 16.0D - from[2] };
            case UP:
                return new double[] { from[0], from[2], to[0], to[2] };
            case NORTH:
                return new double[] { 16.0D - to[0], 16.0D - to[1], 16.0D - from[0], 16.0D - from[1] };
            case SOUTH:
                return new double[] { from[0], 16.0D - to[1], to[0], 16.0D - from[1] };
            case WEST:
                return new double[] { from[2], 16.0D - to[1], to[2], 16.0D - from[1] };
            default:
                return new double[] { 16.0D - to[2], 16.0D - to[1], 16.0D - from[2], 16.0D - from[1] };
        }
    }

    /** Turns a point around the axis of an element. */
    private static void rotate(double[] position, JsonObject rotation) {
        double[] origin = readNumbers(rotation.get("origin"));
        double angle = Math.toRadians(
            rotation.get("angle")
                .getAsDouble());
        int axis = "xyz".indexOf(
            rotation.get("axis")
                .getAsString());
        int first = (axis + 1) % 3;
        int second = (axis + 2) % 3;
        double scale = rotation.has("rescale") && rotation.get("rescale")
            .getAsBoolean() ? 1.0D / Math.cos(angle) : 1.0D;
        double a = position[first] - origin[first] / 16.0D;
        double b = position[second] - origin[second] / 16.0D;
        position[first] = origin[first] / 16.0D + (a * Math.cos(angle) - b * Math.sin(angle)) * scale;
        position[second] = origin[second] / 16.0D + (a * Math.sin(angle) + b * Math.cos(angle)) * scale;
    }

    private static Quad turn(Quad quad) {
        Quad turned = new Quad();
        turned.icon = quad.icon;
        turned.side = CLOCKWISE[quad.side];
        turned.hiddenBy = quad.hiddenBy < 0 ? -1 : CLOCKWISE[quad.hiddenBy];
        // Turned sides are shaded by their new direction, flat elements stay bright.
        turned.shade = quad.shade == SHADES[quad.side] ? SHADES[turned.side] : quad.shade;
        for (int i = 0; i < 4; ++i) {
            double[] corner = quad.corners[i];
            turned.corners[i] = new double[] { 1.0D - corner[2], corner[1], corner[0] };
            turned.u[i] = quad.u[i];
            turned.v[i] = quad.v[i];
        }
        return turned;
    }

    /** Adds the model of a block in the world to the current chunk. */
    void renderBlock(IBlockAccess world, Block block, int x, int y, int z, int turns, IIcon override) {
        Tessellator tessellator = Tessellator.instance;
        int brightness = block.getMixedBrightnessForBlock(world, x, y, z);
        for (Quad quad : this.quads[turns & 3]) {
            if (quad.hiddenBy >= 0) {
                int sideX = x + Facing.offsetsXForSide[quad.hiddenBy];
                int sideY = y + Facing.offsetsYForSide[quad.hiddenBy];
                int sideZ = z + Facing.offsetsZForSide[quad.hiddenBy];
                if (world.getBlock(sideX, sideY, sideZ)
                    .isOpaqueCube()) {
                    continue;
                }
                tessellator.setBrightness(block.getMixedBrightnessForBlock(world, sideX, sideY, sideZ));
            } else {
                tessellator.setBrightness(brightness);
            }
            tessellator.setColorOpaque_F(quad.shade, quad.shade, quad.shade);
            addCorners(tessellator, quad, x, y, z, override != null ? override : quad.icon);
        }
    }

    /** Draws the model with the light of items and entities. The texture of the blocks has to be bound. */
    public void render(int turns) {
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        for (Quad quad : this.quads[turns & 3]) {
            int side = quad.shade == SHADES[quad.side] ? quad.side : UP;
            tessellator
                .setNormal(Facing.offsetsXForSide[side], Facing.offsetsYForSide[side], Facing.offsetsZForSide[side]);
            addCorners(tessellator, quad, 0.0D, 0.0D, 0.0D, quad.icon);
        }
        tessellator.draw();
    }

    private static void addCorners(Tessellator tessellator, Quad quad, double x, double y, double z, IIcon icon) {
        for (int i = 0; i < 4; ++i) {
            double[] corner = quad.corners[i];
            tessellator.addVertexWithUV(
                x + corner[0],
                y + corner[1],
                z + corner[2],
                icon.getInterpolatedU(quad.u[i]),
                icon.getInterpolatedV(quad.v[i]));
        }
    }
}
