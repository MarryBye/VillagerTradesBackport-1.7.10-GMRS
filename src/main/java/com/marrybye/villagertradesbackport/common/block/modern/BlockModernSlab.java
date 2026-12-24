package com.marrybye.villagertradesbackport.common.block.modern;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Slabs of stones of newer versions. */
public class BlockModernSlab extends BlockSlab {

    private static final int FIRST_HARD = 6;

    private BlockModernSlab other;
    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    BlockModernSlab(boolean isDouble) {
        super(isDouble, Material.rock);
        this.useNeighborBrightness = true;
        this.setHardness(2.0F);
        this.setResistance(10.0F);
        this.setStepSound(soundTypePiston);
        ModernBlocks.setup(this, "stone_slab");
        if (isDouble) {
            this.setCreativeTab(null);
        }
    }

    void setOther(BlockModernSlab other) {
        this.other = other;
    }

    BlockModernSlab getOther() {
        return this.other;
    }

    /** The single slab, which has the item. */
    private Block getSingle() {
        return this.field_150004_a ? this.other : this;
    }

    /** Granite, diorite and andesite are softer than the others. */
    @Override
    public float getBlockHardness(World world, int x, int y, int z) {
        return (world.getBlockMetadata(x, y, z) & 7) < FIRST_HARD ? 1.5F : this.blockHardness;
    }

    @Override
    public String func_150002_b(int meta) {
        return ModernBlocks.getKey(ModernBlocks.SLABS[meta & 7] + "_slab");
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return Item.getItemFromBlock(this.getSingle());
    }

    @Override
    protected ItemStack createStackedBlock(int meta) {
        return new ItemStack(this.getSingle(), 2, meta & 7);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public Item getItem(World world, int x, int y, int z) {
        return Item.getItemFromBlock(this.getSingle());
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int i = 0; i < ModernBlocks.SLABS.length && !this.field_150004_a; ++i) {
            if (ModernBlocks.isOwn(ModernBlocks.SLABS[i] + "_slab")) {
                list.add(new ItemStack(item, 1, i));
            }
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        IIcon icon = this.icons[meta & 7];
        return icon != null ? icon : Blocks.mossy_cobblestone.getIcon(side, 0);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        this.icons = new IIcon[ModernBlocks.SLABS.length];
        for (int i = 0; i < FIRST_HARD; ++i) {
            this.icons[i] = register.registerIcon(VillagerTradesBackport.MODID + ":" + ModernBlocks.SLABS[i]);
        }
        this.icons[FIRST_HARD] = register.registerIcon("sandstone_top");
    }
}
