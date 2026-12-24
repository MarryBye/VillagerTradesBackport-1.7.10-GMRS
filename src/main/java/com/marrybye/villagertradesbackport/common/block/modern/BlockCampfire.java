package com.marrybye.villagertradesbackport.common.block.modern;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFlintAndSteel;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.client.renderer.BlockModels;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Campfire that cooks four pieces of food. Metadata: direction (south, west, north, east), 4 when it is out. */
public class BlockCampfire extends BlockContainer implements IModelBlock {

    static final int OUT = 4;
    private static final int CHARCOAL = 1;

    BlockCampfire() {
        super(Material.wood);
        this.setHardness(2.0F);
        this.setStepSound(soundTypeWood);
        this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.4375F, 1.0F);
        ModernBlocks.setup(this, "campfire");
    }

    static boolean isLit(int meta) {
        return (meta & OUT) == 0;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityCampfire();
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        return world.getBlock(x, y, z) == this && isLit(world.getBlockMetadata(x, y, z)) ? 15 : 0;
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        int direction = MathHelper.floor_double(placer.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
        world.setBlockMetadataWithNotify(x, y, z, direction, 2);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        ItemStack held = player.getHeldItem();
        if (held == null) {
            return false;
        }
        boolean lit = isLit(world.getBlockMetadata(x, y, z));
        if (lit && held.getItem() instanceof ItemSpade) {
            if (!world.isRemote) {
                held.damageItem(1, player);
                extinguish(world, x, y, z);
            }
            return true;
        }
        if (!lit && held.getItem() instanceof ItemFlintAndSteel) {
            if (!world.isRemote) {
                held.damageItem(1, player);
                ignite(world, x, y, z);
                world.playSoundEffect(
                    x + 0.5D,
                    y + 0.5D,
                    z + 0.5D,
                    "fire.ignite",
                    1.0F,
                    world.rand.nextFloat() * 0.4F + 0.8F);
            }
            return true;
        }
        if (TileEntityCampfire.getResult(held) == null) {
            return false;
        }
        TileEntity tile = world.getTileEntity(x, y, z);
        if (!world.isRemote && tile instanceof TileEntityCampfire
            && ((TileEntityCampfire) tile).add(held)
            && !player.capabilities.isCreativeMode) {
            --held.stackSize;
        }
        return true;
    }

    private static void ignite(World world, int x, int y, int z) {
        world.setBlockMetadataWithNotify(x, y, z, world.getBlockMetadata(x, y, z) & ~OUT, 3);
        world.func_147451_t(x, y, z);
    }

    /** Puts the fire out and drops the food. */
    static void extinguish(World world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityCampfire) {
            ((TileEntityCampfire) tile).dropAll();
        }
        world.setBlockMetadataWithNotify(x, y, z, world.getBlockMetadata(x, y, z) | OUT, 3);
        world.func_147451_t(x, y, z);
        world.playSoundEffect(
            x + 0.5D,
            y + 0.5D,
            z + 0.5D,
            "random.fizz",
            0.5F,
            2.6F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.8F);
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (world.isRemote) {
            return;
        }
        boolean lit = isLit(world.getBlockMetadata(x, y, z));
        if (lit && entity instanceof EntityLivingBase) {
            entity.attackEntityFrom(DamageSource.inFire, 1.0F);
        } else if (!lit && entity instanceof EntityArrow && entity.isBurning()) {
            ignite(world, x, y, z);
        }
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (!world.isRemote && tile instanceof TileEntityCampfire) {
            ((TileEntityCampfire) tile).dropAll();
        }
        super.breakBlock(world, x, y, z, block, meta);
    }

    static void drop(World world, int x, int y, int z, ItemStack stack) {
        world.spawnEntityInWorld(new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D, stack));
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return Items.coal;
    }

    @Override
    public int damageDropped(int meta) {
        return CHARCOAL;
    }

    @Override
    public int quantityDropped(Random random) {
        return 2;
    }

    @Override
    protected boolean canSilkHarvest() {
        return true;
    }

    @Override
    protected ItemStack createStackedBlock(int meta) {
        return new ItemStack(this);
    }

    @Override
    public int getDamageValue(World world, int x, int y, int z) {
        return 0;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public Item getItem(World world, int x, int y, int z) {
        return Item.getItemFromBlock(this);
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        if (!isLit(world.getBlockMetadata(x, y, z))) {
            return;
        }
        if (random.nextInt(10) == 0) {
            world.playSound(
                x + 0.5D,
                y + 0.5D,
                z + 0.5D,
                "fire.fire",
                0.5F + random.nextFloat(),
                random.nextFloat() * 0.7F + 0.6F,
                false);
        }
        if (random.nextInt(5) == 0) {
            world.spawnParticle(
                "lava",
                x + 0.5D,
                y + 0.5D,
                z + 0.5D,
                random.nextFloat() / 2.0F,
                5.0E-5D,
                random.nextFloat() / 2.0F);
        }
    }

    @Override
    public String getModel(int meta) {
        return isLit(meta) ? "campfire" : "campfire_off";
    }

    @Override
    public int getModelRotation(int meta) {
        return meta & 3;
    }

    @Override
    public int getRenderType() {
        return ModernBlocks.modelRenderId;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public String getItemIconName() {
        return this.getTextureName();
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        this.blockIcon = register.registerIcon(this.getTextureName() + "_log");
        BlockModels.load(register, "campfire");
        BlockModels.load(register, "campfire_off");
    }
}
