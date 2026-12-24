package com.marrybye.villagertradesbackport.common.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockWall;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.villagertradesbackport.common.item.ModCreativeTab;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 26.4 BellBlock. The metadata holds the facing in bits 0-1 and the attachment in bits 2-3. */
public class BlockBell extends BlockContainer {

    public static final int FLOOR = 0;
    public static final int CEILING = 1;
    public static final int SINGLE_WALL = 2;
    public static final int DOUBLE_WALL = 3;

    /** Order of the facing bits, the same as the four quarters of the player rotation. */
    private static final ForgeDirection[] FACINGS = { ForgeDirection.SOUTH, ForgeDirection.WEST, ForgeDirection.NORTH,
        ForgeDirection.EAST };
    private static final float MAX_HIT_HEIGHT = 0.8124F;

    public static int renderId = -1;

    public BlockBell() {
        super(Material.iron);
        this.setHardness(5.0F);
        this.setResistance(5.0F * 5.0F / 3.0F);
        this.setStepSound(soundTypeAnvil);
        this.setBlockName("villagertradesbackport.bell");
        this.setCreativeTab(ModCreativeTab.INSTANCE);
    }

    public static ForgeDirection getFacing(int meta) {
        return FACINGS[meta & 3];
    }

    public static int getAttachment(int meta) {
        return meta >> 2 & 3;
    }

    private static int getMeta(int attachment, ForgeDirection facing) {
        int index = 0;
        while (FACINGS[index] != facing) {
            index++;
        }
        return attachment << 2 | index;
    }

    /**
     * @param attachment name of the attachment in the states of 26.4
     * @param direction  south, west, north or east, counted from 0
     */
    public static int getMeta(String attachment, int direction) {
        int index = "ceiling".equals(attachment) ? CEILING
            : "single_wall".equals(attachment) ? SINGLE_WALL : "double_wall".equals(attachment) ? DOUBLE_WALL : FLOOR;
        return index << 2 | direction;
    }

    private static boolean isSameAxis(ForgeDirection first, ForgeDirection second) {
        return first == second || first == second.getOpposite();
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityBell();
    }

    // --- Placement ---

    /** Whether the block next to the bell in this direction can carry it. */
    private static boolean isSupported(IBlockAccess world, int x, int y, int z, ForgeDirection direction) {
        int supportX = x + direction.offsetX;
        int supportY = y + direction.offsetY;
        int supportZ = z + direction.offsetZ;
        Block support = world.getBlock(supportX, supportY, supportZ);
        return support.isSideSolid(world, supportX, supportY, supportZ, direction.getOpposite())
            || direction == ForgeDirection.UP && (support instanceof BlockFence || support instanceof BlockWall);
    }

    /** @return metadata for a bell placed against a side of its neighbour, or -1 where it cannot hang or stand */
    private static int getPlacedMeta(IBlockAccess world, int x, int y, int z, int side) {
        ForgeDirection clicked = ForgeDirection.getOrientation(side);
        if (clicked == ForgeDirection.UP) {
            return isSupported(world, x, y, z, ForgeDirection.DOWN) ? getMeta(FLOOR, ForgeDirection.NORTH) : -1;
        }
        if (clicked == ForgeDirection.DOWN) {
            return isSupported(world, x, y, z, ForgeDirection.UP) ? getMeta(CEILING, ForgeDirection.NORTH) : -1;
        }
        ForgeDirection facing = clicked.getOpposite();
        if (isSupported(world, x, y, z, facing)) {
            return getMeta(isSupported(world, x, y, z, clicked) ? DOUBLE_WALL : SINGLE_WALL, facing);
        }
        if (isSupported(world, x, y, z, ForgeDirection.DOWN)) {
            return getMeta(FLOOR, facing);
        }
        return isSupported(world, x, y, z, ForgeDirection.UP) ? getMeta(CEILING, facing) : -1;
    }

    @Override
    public boolean canPlaceBlockOnSide(World world, int x, int y, int z, int side) {
        return super.canPlaceBlockAt(world, x, y, z) && getPlacedMeta(world, x, y, z, side) >= 0;
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
        return Math.max(0, getPlacedMeta(world, x, y, z, side));
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        int attachment = getAttachment(world.getBlockMetadata(x, y, z));
        if (attachment == FLOOR || attachment == CEILING) {
            int facing = MathHelper.floor_double(placer.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
            world.setBlockMetadataWithNotify(x, y, z, attachment << 2 | facing, 2);
        }
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbour) {
        if (world.isRemote || !this.updateAttachment(world, x, y, z)) {
            return;
        }
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityBell
            && ((TileEntityBell) tile).updatePower(world.isBlockIndirectlyGettingPowered(x, y, z))) {
            this.ring(world, x, y, z, getFacing(world.getBlockMetadata(x, y, z)));
        }
    }

    /** @return whether the bell is still there */
    private boolean updateAttachment(World world, int x, int y, int z) {
        int meta = world.getBlockMetadata(x, y, z);
        ForgeDirection facing = getFacing(meta);
        int updated = meta;
        boolean supported;
        switch (getAttachment(meta)) {
            case FLOOR:
                supported = isSupported(world, x, y, z, ForgeDirection.DOWN);
                break;
            case CEILING:
                supported = isSupported(world, x, y, z, ForgeDirection.UP);
                break;
            default: {
                boolean front = isSupported(world, x, y, z, facing);
                boolean back = isSupported(world, x, y, z, facing.getOpposite());
                supported = front || back && getAttachment(meta) == DOUBLE_WALL;
                updated = getMeta(front && back ? DOUBLE_WALL : SINGLE_WALL, front ? facing : facing.getOpposite());
                break;
            }
        }
        if (!supported) {
            this.dropBlockAsItem(world, x, y, z, meta, 0);
            world.setBlockToAir(x, y, z);
            return false;
        }
        if (updated != meta) {
            world.setBlockMetadataWithNotify(x, y, z, updated, 2);
        }
        return true;
    }

    // --- Ringing ---

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        ForgeDirection direction = ForgeDirection.getOrientation(side);
        if (!isProperHit(world.getBlockMetadata(x, y, z), direction, hitY)) {
            return false;
        }
        if (!world.isRemote) {
            this.ring(world, x, y, z, direction);
        }
        return true;
    }

    /** Only the bell itself rings, not the bar above it, and only when it can swing in that direction. */
    static boolean isProperHit(int meta, ForgeDirection side, double hitY) {
        if (side.offsetY != 0 || hitY > MAX_HIT_HEIGHT) {
            return false;
        }
        switch (getAttachment(meta)) {
            case FLOOR:
                return isSameAxis(getFacing(meta), side);
            case CEILING:
                return true;
            default:
                return !isSameAxis(getFacing(meta), side);
        }
    }

    /** Arrows ring the bell when they hit it; they shake only in the tick of the hit. */
    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (world.isRemote || !(entity instanceof EntityArrow) || ((EntityArrow) entity).arrowShake <= 0) {
            return;
        }
        ForgeDirection side = Math.abs(entity.motionX) > Math.abs(entity.motionZ)
            ? entity.motionX > 0.0D ? ForgeDirection.WEST : ForgeDirection.EAST
            : entity.motionZ > 0.0D ? ForgeDirection.NORTH : ForgeDirection.SOUTH;
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityBell && !((TileEntityBell) tile).wasRungNow()
            && isProperHit(world.getBlockMetadata(x, y, z), side, entity.posY - y)) {
            this.ring(world, x, y, z, side);
        }
    }

    /** Rings a bell without anyone touching it. */
    public static void ringBell(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        if (block instanceof BlockBell) {
            ((BlockBell) block).ring(world, x, y, z, getFacing(world.getBlockMetadata(x, y, z)));
        }
    }

    public void ring(World world, int x, int y, int z, ForgeDirection side) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityBell) {
            ((TileEntityBell) tile).ring(side);
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "villagertradesbackport:block.bell.use", 2.0F, 1.0F);
        }
    }

    // --- Shape ---

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        int meta = world.getBlockMetadata(x, y, z);
        ForgeDirection facing = getFacing(meta);
        boolean alongX = facing.offsetX != 0;
        switch (getAttachment(meta)) {
            case FLOOR:
                if (alongX) {
                    this.setBlockBounds(0.25F, 0.0F, 0.0F, 0.75F, 1.0F, 1.0F);
                } else {
                    this.setBlockBounds(0.0F, 0.0F, 0.25F, 1.0F, 1.0F, 0.75F);
                }
                break;
            case CEILING:
                this.setBlockBounds(0.25F, 0.25F, 0.25F, 0.75F, 1.0F, 0.75F);
                break;
            case SINGLE_WALL:
                this.setBlockBounds(
                    facing == ForgeDirection.WEST ? 0.0F : facing == ForgeDirection.EAST ? 0.1875F : 0.25F,
                    0.25F,
                    facing == ForgeDirection.NORTH ? 0.0F : facing == ForgeDirection.SOUTH ? 0.1875F : 0.25F,
                    facing == ForgeDirection.EAST ? 1.0F : facing == ForgeDirection.WEST ? 0.8125F : 0.75F,
                    0.9375F,
                    facing == ForgeDirection.SOUTH ? 1.0F : facing == ForgeDirection.NORTH ? 0.8125F : 0.75F);
                break;
            default:
                if (alongX) {
                    this.setBlockBounds(0.0F, 0.25F, 0.25F, 1.0F, 0.9375F, 0.75F);
                } else {
                    this.setBlockBounds(0.25F, 0.25F, 0.0F, 0.75F, 0.9375F, 1.0F);
                }
                break;
        }
    }

    @Override
    public net.minecraft.util.AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        this.setBlockBoundsBasedOnState(world, x, y, z);
        return super.getCollisionBoundingBoxFromPool(world, x, y, z);
    }

    @Override
    public int getRenderType() {
        return renderId;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    /** The bell also drops when it is broken by hand. */
    @Override
    public boolean canHarvestBlock(EntityPlayer player, int meta) {
        return true;
    }

    /** Pistons break the bell. */
    @Override
    public int getMobilityFlag() {
        return 1;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        this.blockIcon = register.registerIcon("villagertradesbackport:bell_bottom");
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return this.blockIcon;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public String getItemIconName() {
        return "villagertradesbackport:bell";
    }
}
