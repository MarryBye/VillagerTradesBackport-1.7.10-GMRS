package com.marrybye.villagertradesbackport.common.block.modern;

import java.util.List;

import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Stripped logs, stripped wood and wood with bark on all sides. */
public class BlockWoodPillar extends BlockRotatedPillar implements IVariantNames {

    private final String[] names;
    private final int firstWood;
    private final boolean hasBark;
    private final boolean hasRings;
    @SideOnly(Side.CLIENT)
    private IIcon[] sides;
    @SideOnly(Side.CLIENT)
    private IIcon[] ends;

    BlockWoodPillar(String[] names, int firstWood, boolean hasBark, boolean hasRings) {
        super(Material.wood);
        this.names = names;
        this.firstWood = firstWood;
        this.hasBark = hasBark;
        this.hasRings = hasRings;
        this.setHardness(2.0F);
        this.setStepSound(soundTypeWood);
        ModernBlocks.setup(this, names[0]);
    }

    boolean hasBark() {
        return this.hasBark;
    }

    /** Index in {@link ModernBlocks#WOODS}. */
    int getWood(int meta) {
        return this.firstWood + (meta & 3) % this.names.length;
    }

    @Override
    public String getVariantName(int meta) {
        return this.names[(meta & 3) % this.names.length];
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int i = 0; i < this.names.length; ++i) {
            if (ModernBlocks.isOwn(this.names[i])) {
                list.add(new ItemStack(item, 1, i));
            }
        }
    }

    @Override
    public boolean isWood(IBlockAccess world, int x, int y, int z) {
        return true;
    }

    @Override
    public boolean canSustainLeaves(IBlockAccess world, int x, int y, int z) {
        return true;
    }

    @SideOnly(Side.CLIENT)
    @Override
    protected IIcon getSideIcon(int meta) {
        int variant = meta % this.names.length;
        if (this.hasBark) {
            return (this.firstWood == 0 ? Blocks.log : Blocks.log2).getIcon(2, variant);
        }
        return this.sides[variant];
    }

    @SideOnly(Side.CLIENT)
    @Override
    protected IIcon getTopIcon(int meta) {
        return this.hasRings ? this.ends[meta % this.names.length] : this.getSideIcon(meta);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        this.sides = new IIcon[this.names.length];
        this.ends = new IIcon[this.names.length];
        for (int i = 0; i < this.names.length && !this.hasBark; ++i) {
            String log = VillagerTradesBackport.MODID + ":stripped_" + ModernBlocks.WOODS[this.firstWood + i] + "_log";
            this.sides[i] = register.registerIcon(log);
            this.ends[i] = register.registerIcon(log + "_top");
        }
    }
}
