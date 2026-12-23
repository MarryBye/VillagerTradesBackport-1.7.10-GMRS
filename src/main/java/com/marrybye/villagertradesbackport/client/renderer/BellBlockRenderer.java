package com.marrybye.villagertradesbackport.client.renderer;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.villagertradesbackport.common.block.BlockBell;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Holder of the bell from the four 26.4 block models; the bell itself is drawn by its tile entity. */
@SideOnly(Side.CLIENT)
public class BellBlockRenderer implements ISimpleBlockRenderingHandler {

    private static final int DARK_OAK = 5;

    /** Box in model pixels, followed by the texture area of every face in the order of ForgeDirection, or null. */
    private static final class Box {

        private final float[] size;
        private final float[][] uv;

        private Box(float[] size, float[]... uv) {
            this.size = size;
            this.uv = uv;
        }
    }

    private static final float[] BAR_LONG = { 2, 3, 14, 5 };
    private static final float[] BAR_NORTH = { 2, 2, 14, 4 };
    private static final float[] BAR_END = { 5, 4, 7, 6 };
    private static final float[] POST_END = { 0, 0, 2, 4 };
    private static final float[] POST_NARROW = { 0, 1, 2, 16 };
    private static final float[] POST_WIDE = { 0, 1, 4, 16 };

    private static final Box FLOOR_BAR = new Box(
        new float[] { 2, 13, 7, 14, 15, 9 },
        BAR_LONG,
        BAR_LONG,
        BAR_NORTH,
        BAR_LONG,
        null,
        null);
    private static final Box FLOOR_POST_EAST = post(14);
    private static final Box FLOOR_POST_WEST = post(0);
    private static final Box CEILING_BAR = new Box(
        new float[] { 7, 13, 7, 9, 16, 9 },
        null,
        new float[] { 1, 3, 3, 5 },
        new float[] { 7, 2, 9, 5 },
        new float[] { 6, 2, 8, 5 },
        new float[] { 4, 2, 6, 5 },
        new float[] { 1, 2, 3, 5 });
    private static final Box WALL_BAR = wallBar(3);
    private static final Box DOUBLE_WALL_BAR = wallBar(0);

    private static Box post(float x) {
        return new Box(
            new float[] { x, 0, 6, x + 2, 16, 10 },
            POST_END,
            POST_END,
            POST_NARROW,
            POST_NARROW,
            POST_WIDE,
            POST_WIDE);
    }

    private static Box wallBar(float start) {
        return new Box(
            new float[] { start, 13, 7, 16, 15, 9 },
            BAR_LONG,
            BAR_LONG,
            BAR_NORTH,
            BAR_LONG,
            BAR_END,
            BAR_END);
    }

    @Override
    public int getRenderId() {
        return BlockBell.renderId;
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return false;
    }

    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {}

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId,
        RenderBlocks renderer) {
        Tessellator tessellator = Tessellator.instance;
        tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
        int meta = world.getBlockMetadata(x, y, z);
        ForgeDirection facing = BlockBell.getFacing(meta);
        IIcon wood = icon(renderer, Blocks.planks, DARK_OAK);
        IIcon stone = icon(renderer, Blocks.stone, 0);
        switch (BlockBell.getAttachment(meta)) {
            case BlockBell.FLOOR: {
                int turns = turnsFromNorth(facing);
                append(tessellator, FLOOR_BAR, wood, turns, x, y, z);
                append(tessellator, FLOOR_POST_EAST, stone, turns, x, y, z);
                append(tessellator, FLOOR_POST_WEST, stone, turns, x, y, z);
                break;
            }
            case BlockBell.CEILING:
                append(tessellator, CEILING_BAR, wood, turnsFromNorth(facing), x, y, z);
                break;
            case BlockBell.SINGLE_WALL:
                append(tessellator, WALL_BAR, wood, turnsFromNorth(facing) + 3, x, y, z);
                break;
            default:
                append(tessellator, DOUBLE_WALL_BAR, wood, turnsFromNorth(facing) + 3, x, y, z);
                break;
        }
        return true;
    }

    /** While the block is being broken every face shows the cracks. */
    private static IIcon icon(RenderBlocks renderer, Block block, int meta) {
        return renderer.hasOverrideBlockTexture() ? renderer.overrideBlockTexture : block.getIcon(2, meta);
    }

    /** Clockwise quarter turns, the "y" rotation of a block state. */
    private static int turnsFromNorth(ForgeDirection facing) {
        switch (facing) {
            case EAST:
                return 1;
            case SOUTH:
                return 2;
            case WEST:
                return 3;
            default:
                return 0;
        }
    }

    private static void append(Tessellator tessellator, Box box, IIcon icon, int turns, int x, int y, int z) {
        for (int side = 0; side < box.uv.length; ++side) {
            float[] uv = box.uv[side];
            if (uv == null) {
                continue;
            }
            ForgeDirection normal = ForgeDirection.getOrientation(side);
            for (int i = 0; i < (turns & 3); ++i) {
                normal = normal.getRotation(ForgeDirection.UP);
            }
            float shade = normal == ForgeDirection.DOWN ? 0.5F
                : normal == ForgeDirection.UP ? 1.0F : normal.offsetX != 0 ? 0.6F : 0.8F;
            tessellator.setColorOpaque_F(shade, shade, shade);
            tessellator.setNormal(normal.offsetX, normal.offsetY, normal.offsetZ);
            for (int corner = 0; corner < 4; ++corner) {
                boolean right = corner >= 2;
                boolean bottom = corner == 1 || corner == 2;
                float[] point = getCorner(box.size, side, right, bottom);
                float dx = point[0] - 8.0F;
                float dz = point[2] - 8.0F;
                for (int i = 0; i < (turns & 3); ++i) {
                    float previous = dx;
                    dx = -dz;
                    dz = previous;
                }
                tessellator.addVertexWithUV(
                    x + (dx + 8.0F) / 16.0D,
                    y + point[1] / 16.0D,
                    z + (dz + 8.0F) / 16.0D,
                    icon.getInterpolatedU(right ? uv[2] : uv[0]),
                    icon.getInterpolatedV(bottom ? uv[3] : uv[1]));
            }
        }
    }

    /** Corner of a face as it is seen from outside, 26.4 FaceInfo. */
    private static float[] getCorner(float[] size, int side, boolean right, boolean bottom) {
        float minX = size[0];
        float minY = size[1];
        float minZ = size[2];
        float maxX = size[3];
        float maxY = size[4];
        float maxZ = size[5];
        switch (side) {
            case 0:
                return new float[] { right ? maxX : minX, minY, bottom ? minZ : maxZ };
            case 1:
                return new float[] { right ? maxX : minX, maxY, bottom ? maxZ : minZ };
            case 2:
                return new float[] { right ? minX : maxX, bottom ? minY : maxY, minZ };
            case 3:
                return new float[] { right ? maxX : minX, bottom ? minY : maxY, maxZ };
            case 4:
                return new float[] { minX, bottom ? minY : maxY, right ? maxZ : minZ };
            default:
                return new float[] { maxX, bottom ? minY : maxY, right ? minZ : maxZ };
        }
    }
}
