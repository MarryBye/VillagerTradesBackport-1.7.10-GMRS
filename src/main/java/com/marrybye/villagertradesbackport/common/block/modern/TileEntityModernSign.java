package com.marrybye.villagertradesbackport.common.block.modern;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntitySign;

/** Text of a sign of a newer version. */
public class TileEntityModernSign extends TileEntitySign {

    /** The screen of 1.7.10 only turns its own standing sign to the player. */
    @Override
    public Block getBlockType() {
        Block block = super.getBlockType();
        return this.hasWorldObj() && this.worldObj.isRemote && isStanding(block) ? Blocks.standing_sign : block;
    }

    private static boolean isStanding(Block block) {
        return block instanceof BlockModernSign && ((BlockModernSign) block).standing;
    }
}
