package com.marrybye.villagertradesbackport.client.renderer.illager;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

public class RenderRavager extends RenderLiving {

    private final RaiderTextures textures = new RaiderTextures("ravager");

    public RenderRavager() {
        super(new ModelRavager(), 1.1F);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return this.textures.get(entity);
    }
}
