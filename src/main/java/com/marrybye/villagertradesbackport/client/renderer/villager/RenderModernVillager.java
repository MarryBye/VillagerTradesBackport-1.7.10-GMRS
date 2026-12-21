package com.marrybye.villagertradesbackport.client.renderer.villager;

import net.minecraft.client.model.ModelVillager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderVillager;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.ResourceLocation;

import com.marrybye.villagertradesbackport.Config;
import com.marrybye.villagertradesbackport.common.data.VillagerDataIEEP;
import com.marrybye.villagertradesbackport.common.trade.VillagerProfession;
import com.marrybye.villagertradesbackport.common.trade.VillagerTradeManager;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Layered modern villager renderer: base body, biome outfit, profession outfit and level badge on the belt. Modded
 * and otherwise unmanaged villagers are delegated to the renderer that was registered before this one (for example
 * the Village Names renderer or the vanilla VillagerRegistry skin fallback).
 */
@SideOnly(Side.CLIENT)
public class RenderModernVillager extends RenderVillager {

    private final Render previousRenderer;

    public RenderModernVillager(Render previousRenderer) {
        super();
        this.previousRenderer = previousRenderer;
        this.setRenderPassModel(new ModelVillager(0.0F));
    }

    private static boolean usesModernRenderer(EntityVillager villager) {
        if (!Config.enableModernVillagerSkins || villager == null) {
            return false;
        }
        return VillagerTradeManager.isCustomizableVillager(villager);
    }

    @Override
    public void doRender(EntityVillager villager, double x, double y, double z, float yaw, float partialTicks) {
        if (!usesModernRenderer(villager)) {
            if (this.previousRenderer != null && this.previousRenderer != this) {
                this.previousRenderer.doRender(villager, x, y, z, yaw, partialTicks);
                return;
            }
            super.doRender(villager, x, y, z, yaw, partialTicks);
            return;
        }
        super.doRender(villager, x, y, z, yaw, partialTicks);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityVillager villager) {
        if (usesModernRenderer(villager)) {
            return VillagerTextureResolver.getBaseTexture(villager.isChild());
        }
        return super.getEntityTexture(villager);
    }

    @Override
    protected int shouldRenderPass(EntityVillager villager, int pass, float partialTicks) {
        if (!usesModernRenderer(villager)) {
            return -1;
        }
        VillagerDataIEEP data = VillagerTradeManager.getData(villager);
        if (pass == 0) {
            this.bindTexture(VillagerTextureResolver.getBiomeTexture(data.getBiomeType(), villager.isChild()));
            return 1;
        }
        if (villager.isChild()) {
            return -1;
        }
        VillagerProfession profession = data.getProfession();
        if (pass == 1) {
            if (profession == VillagerProfession.NONE) {
                return -1;
            }
            ResourceLocation texture = VillagerTextureResolver.getProfessionTexture(profession);
            if (texture == null) {
                return -1;
            }
            this.bindTexture(texture);
            return 1;
        }
        if (pass == 2) {
            if (!profession.isRealProfession()) {
                return -1;
            }
            this.bindTexture(VillagerTextureResolver.getLevelTexture(data.getLevel()));
            return 1;
        }
        return -1;
    }
}
