package com.marrybye.villagertradesbackport.common.block.modern;

import java.util.Random;

import net.minecraft.block.BlockDoor;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Door of a wood other than oak. */
public class BlockModernDoor extends BlockDoor {

    private final String name;

    BlockModernDoor(String wood) {
        super(Material.wood);
        this.name = wood + "_door";
        this.setHardness(3.0F);
        this.setStepSound(soundTypeWood);
        this.disableStats();
        ModernBlocks.setup(this, this.name)
            .setCreativeTab(null);
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return (meta & 8) != 0 ? null : ModernBlocks.getItem(this.name);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public Item getItem(World world, int x, int y, int z) {
        return ModernBlocks.getItem(this.name);
    }
}
