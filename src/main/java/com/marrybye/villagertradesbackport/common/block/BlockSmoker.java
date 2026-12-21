package com.marrybye.villagertradesbackport.common.block;

import net.minecraft.client.renderer.texture.IIconRegister;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockSmoker extends BlockFurnaceMachine {

    public BlockSmoker() {
        super(FurnaceKind.SMOKER, "smoker");
        this.setBlockName("villagertradesbackport.smoker");
    }

    @SideOnly(Side.CLIENT)
    @Override
    protected void registerIconsInternal(IIconRegister register) {
        this.frontIcon = register.registerIcon("villagertradesbackport:smoker_front");
        this.frontOnIcon = register.registerIcon("villagertradesbackport:smoker_front_on");
        this.sideIcon = register.registerIcon("villagertradesbackport:smoker_side");
        this.topIcon = register.registerIcon("villagertradesbackport:smoker_top");
        this.bottomIcon = register.registerIcon("villagertradesbackport:smoker_bottom");
    }
}
