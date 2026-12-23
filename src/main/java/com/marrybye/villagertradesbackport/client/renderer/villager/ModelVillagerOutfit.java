package com.marrybye.villagertradesbackport.client.renderer.villager;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelVillager;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Villager model with the 1.14+ hat, hat rim and long jacket that the vanilla 1.7.10 model lacks. */
@SideOnly(Side.CLIENT)
public class ModelVillagerOutfit extends ModelVillager {

    private static final int TEXTURE_SIZE = 64;

    private final ModelRenderer hat;

    public ModelVillagerOutfit() {
        super(0.0F);
        this.hat = new ModelRenderer(this).setTextureSize(TEXTURE_SIZE, TEXTURE_SIZE);
        this.hat.setTextureOffset(32, 0)
            .addBox(-4.0F, -10.0F, -4.0F, 8, 10, 8, 0.51F);
        ModelRenderer rim = new ModelRenderer(this).setTextureSize(TEXTURE_SIZE, TEXTURE_SIZE);
        rim.setTextureOffset(30, 47)
            .addBox(-8.0F, -8.0F, -6.0F, 16, 16, 1);
        rim.rotateAngleX = (float) (-Math.PI / 2.0D);
        this.hat.addChild(rim);
        this.villagerHead.addChild(this.hat);

        this.villagerBody = new ModelRenderer(this).setTextureSize(TEXTURE_SIZE, TEXTURE_SIZE);
        this.villagerBody.setTextureOffset(16, 20)
            .addBox(-4.0F, 0.0F, -3.0F, 8, 12, 6, 0.0F);
        this.villagerBody.setTextureOffset(0, 38)
            .addBox(-4.0F, 0.0F, -3.0F, 8, 20, 6, 0.5F);
    }

    public void setHatVisible(boolean visible) {
        this.hat.showModel = visible;
    }
}
