package com.marrybye.villagertradesbackport.common.block;

import net.minecraft.client.renderer.texture.IIconRegister;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockBlastFurnace extends BlockFurnaceMachine {

    public BlockBlastFurnace() {
        super(FurnaceKind.BLAST_FURNACE, "blast_furnace");
        this.setBlockName("villagertradesbackport.blast_furnace");
    }

    @SideOnly(Side.CLIENT)
    @Override
    protected void registerIconsInternal(IIconRegister register) {
        this.frontIcon = register.registerIcon("villagertradesbackport:blast_furnace_front");
        this.frontOnIcon = register.registerIcon("villagertradesbackport:blast_furnace_front_on");
        this.sideIcon = register.registerIcon("villagertradesbackport:blast_furnace_side");
        this.topIcon = register.registerIcon("villagertradesbackport:blast_furnace_top");
        this.bottomIcon = register.registerIcon("villagertradesbackport:blast_furnace_top");
    }
}
