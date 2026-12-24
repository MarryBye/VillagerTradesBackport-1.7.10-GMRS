package com.marrybye.villagertradesbackport.common.block.modern;

import java.util.List;

import net.minecraft.block.BlockWall;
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

/** Walls of sandstone, granite, diorite and andesite. */
public class BlockModernWall extends BlockWall implements IVariantNames {

    private final String[] names;
    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    BlockModernWall(String[] names) {
        super(Blocks.stone);
        this.names = names;
        this.setHardness(1.5F);
        this.setResistance(10.0F);
        this.setStepSound(soundTypePiston);
        ModernBlocks.setup(this, names[0]);
    }

    @Override
    public String getVariantName(int meta) {
        return this.names[meta % this.names.length];
    }

    @Override
    public float getBlockHardness(World world, int x, int y, int z) {
        return world.getBlockMetadata(x, y, z) == 0 ? Blocks.sandstone.getBlockHardness(world, x, y, z)
            : this.blockHardness;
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

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        int variant = meta % this.names.length;
        return variant == 0 ? Blocks.sandstone.getIcon(2, 0) : this.icons[variant];
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        this.icons = new IIcon[this.names.length];
        for (int i = 1; i < this.names.length; ++i) {
            this.icons[i] = register.registerIcon(VillagerTradesBackport.MODID + ":" + ModernBlocks.WALLS[i]);
        }
    }
}
