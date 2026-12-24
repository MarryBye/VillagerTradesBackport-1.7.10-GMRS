package com.marrybye.villagertradesbackport.common.block.modern;

import java.util.ArrayList;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockCrops;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Beetroots grow in four stages. */
public class BlockBeetroots extends BlockCrops {

    static final int RIPE = 3;
    private static final int EXTRA_SEEDS = 3;
    private static final float EXTRA_SEED_CHANCE = 0.5714286F;

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    BlockBeetroots() {
        this.setBlockName(VillagerTradesBackport.MODID + ".beetroots");
        this.setBlockTextureName(VillagerTradesBackport.MODID + ":beetroots");
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        int height = 2 + 2 * Math.min(RIPE, world.getBlockMetadata(x, y, z));
        this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, height / 16.0F, 1.0F);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        this.checkAndDropBlock(world, x, y, z);
        int age = world.getBlockMetadata(x, y, z);
        if (world.getBlock(x, y, z) == this && random.nextInt(3) != 0
            && age < RIPE
            && world.getBlockLightValue(x, y + 1, z) >= 9
            && random.nextInt((int) (25.0F / this.getGrowthSpeed(world, x, y, z)) + 1) == 0) {
            world.setBlockMetadataWithNotify(x, y, z, age + 1, 2);
        }
    }

    /** The rule of all crops, which {@link BlockCrops} keeps private. */
    private float getGrowthSpeed(World world, int x, int y, int z) {
        float speed = 1.0F;
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dz = -1; dz <= 1; ++dz) {
                Block ground = world.getBlock(x + dx, y - 1, z + dz);
                float gain = 0.0F;
                if (ground.canSustainPlant(world, x + dx, y - 1, z + dz, ForgeDirection.UP, this)) {
                    gain = ground.isFertile(world, x + dx, y - 1, z + dz) ? 3.0F : 1.0F;
                }
                speed += dx == 0 && dz == 0 ? gain : gain / 4.0F;
            }
        }
        boolean alongX = world.getBlock(x - 1, y, z) == this || world.getBlock(x + 1, y, z) == this;
        boolean alongZ = world.getBlock(x, y, z - 1) == this || world.getBlock(x, y, z + 1) == this;
        boolean diagonal = world.getBlock(x - 1, y, z - 1) == this || world.getBlock(x + 1, y, z - 1) == this
            || world.getBlock(x + 1, y, z + 1) == this
            || world.getBlock(x - 1, y, z + 1) == this;
        return diagonal || alongX && alongZ ? speed / 2.0F : speed;
    }

    /** Whether bone meal can be used. */
    @Override
    public boolean func_149851_a(World world, int x, int y, int z, boolean isClient) {
        return world.getBlockMetadata(x, y, z) < RIPE;
    }

    /** Growth by bone meal: a third of that of other crops. */
    @Override
    public void func_149863_m(World world, int x, int y, int z) {
        int growth = MathHelper.getRandomIntegerInRange(world.rand, 2, 5) / 3;
        world.setBlockMetadataWithNotify(x, y, z, Math.min(RIPE, world.getBlockMetadata(x, y, z) + growth), 2);
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<ItemStack>();
        if (meta < RIPE) {
            drops.add(new ItemStack(this.func_149866_i()));
            return drops;
        }
        drops.add(new ItemStack(this.func_149865_P()));
        for (int i = 0; i < EXTRA_SEEDS + fortune; ++i) {
            if (world.rand.nextFloat() < EXTRA_SEED_CHANCE) {
                drops.add(new ItemStack(this.func_149866_i()));
            }
        }
        return drops;
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return meta >= RIPE ? this.func_149865_P() : this.func_149866_i();
    }

    @Override
    protected Item func_149866_i() {
        return ModernBlocks.getItem("beetroot_seeds");
    }

    @Override
    protected Item func_149865_P() {
        return ModernBlocks.getItem("beetroot");
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return this.icons[Math.min(RIPE, meta)];
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        this.icons = new IIcon[RIPE + 1];
        for (int i = 0; i <= RIPE; ++i) {
            this.icons[i] = register.registerIcon(this.getTextureName() + "_stage" + i);
        }
    }
}
