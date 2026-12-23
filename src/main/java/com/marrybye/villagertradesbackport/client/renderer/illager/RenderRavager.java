package com.marrybye.villagertradesbackport.client.renderer.illager;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

public class RenderRavager extends RenderLiving {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        "villagertradesbackport",
        "textures/entity/illager/ravager.png");

    public RenderRavager() {
        super(new ModelRavager(), 1.1F);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }
}
