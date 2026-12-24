package com.marrybye.villagertradesbackport.common.block.modern;

import java.util.Random;

import net.minecraft.block.BlockSign;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.marrybye.villagertradesbackport.client.renderer.BlockModels;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Sign of a wood other than oak. The renderer of the tile entity draws the board and the text. */
public class BlockModernSign extends BlockSign implements IModelBlock {

    /** Models of standing signs, the other directions are quarter turns of them. */
    private static final int TURNED_MODELS = 4;

    /** Quarter turns by the metadata of wall signs. */
    private static final int[] WALL_ROTATION = { 0, 0, 2, 0, 1, 3, 0, 0 };

    private final String item;
    private final String wallModel;
    private final int wood;
    public final boolean standing;

    BlockModernSign(String name, int wood, boolean standing) {
        super(TileEntityModernSign.class, standing);
        this.item = name + "_sign";
        this.wallModel = name + "_wall_sign";
        this.wood = wood;
        this.standing = standing;
        this.setHardness(1.0F);
        this.setStepSound(soundTypeWood);
        this.disableStats();
        ModernBlocks.setup(this, this.item)
            .setCreativeTab(null);
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return ModernBlocks.getItem(this.item);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public Item getItem(World world, int x, int y, int z) {
        return ModernBlocks.getItem(this.item);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return Blocks.planks.getIcon(side, this.wood);
    }

    @Override
    public String getModel(int meta) {
        return this.standing ? this.item + "_rot_" + meta % TURNED_MODELS : this.wallModel;
    }

    @Override
    public int getModelRotation(int meta) {
        return this.standing ? meta / TURNED_MODELS : WALL_ROTATION[meta & 7];
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        for (int turn = 0; turn < TURNED_MODELS; ++turn) {
            BlockModels.load(register, this.item + "_rot_" + turn);
        }
        BlockModels.load(register, this.wallModel);
    }
}
