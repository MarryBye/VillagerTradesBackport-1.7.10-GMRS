package com.marrybye.villagertradesbackport.client.renderer.villager;

import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderVillager;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.ResourceLocation;

import com.marrybye.villagertradesbackport.Config;
import com.marrybye.villagertradesbackport.api.VillagerProfession;
import com.marrybye.villagertradesbackport.common.data.VillagerDataIEEP;
import com.marrybye.villagertradesbackport.common.trade.VillagerTradeManager;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Layered modern villager renderer: base body, biome outfit, profession outfit and level badge on the belt. Children
 * use the adult model and textures at half size, as every version before the 26.x baby models did. Villagers
 * of other mods and unmanaged ones are drawn by the renderer that was registered before this one.
 */
@SideOnly(Side.CLIENT)
public class RenderModernVillager extends RenderVillager {

    private final Render previousRenderer;
    private final ModelVillagerOutfit outfitModel = new ModelVillagerOutfit();

    public RenderModernVillager(Render previousRenderer) {
        super();
        this.previousRenderer = previousRenderer;
        this.setRenderPassModel(this.outfitModel);
    }

    private static boolean usesModernRenderer(EntityVillager villager) {
        if (!Config.enableModernVillagerSkins || villager == null) {
            return false;
        }
        return VillagerTradeManager.isCustomizableVillager(villager)
            && (villager.isChild() || !VillagerTradeManager.getData(villager)
                .getProfession()
                .hasLegacyLook());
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
            return VillagerTextureResolver.getBaseTexture();
        }
        return super.getEntityTexture(villager);
    }

    @Override
    protected int shouldRenderPass(EntityVillager villager, int pass, float partialTicks) {
        if (!usesModernRenderer(villager)) {
            return -1;
        }
        VillagerDataIEEP data = VillagerTradeManager.getData(villager);
        VillagerProfession profession = villager.isChild() ? VillagerProfession.NONE : data.getProfession();
        this.outfitModel
            .setHatVisible(pass != 0 || VillagerTextureResolver.isBiomeHatVisible(data.getBiomeType(), profession));
        if (pass == 0) {
            this.bindTexture(VillagerTextureResolver.getBiomeTexture(data.getBiomeType()));
            return 1;
        }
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
