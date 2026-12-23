package com.marrybye.villagertradesbackport.client.renderer.banner;

import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.villagertradesbackport.client.renderer.HeldItemTransforms;

/** Banner item with the display transforms of 26.4 item/template_banner. */
public class ItemRenderBanner implements IItemRenderer {

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return type != ItemRenderType.FIRST_PERSON_MAP;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return type == ItemRenderType.ENTITY
            && (helper == ItemRendererHelper.ENTITY_BOBBING || helper == ItemRendererHelper.ENTITY_ROTATION);
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        GL11.glPushMatrix();
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        switch (type) {
            case INVENTORY:
                GL11.glEnable(GL11.GL_DEPTH_TEST);
                GL11.glTranslatef(8.0F, 8.0F, 16.0F);
                GL11.glScalef(16.0F, -16.0F, 16.0F);
                HeldItemTransforms.applyDisplay(30.0F, 20.0F, 0.0F, 0.0F, -3.25F, 0.0F, 0.5325F);
                break;
            case EQUIPPED:
                HeldItemTransforms.undoThirdPerson();
                HeldItemTransforms.moveToHand();
                HeldItemTransforms.applyDisplay(0.0F, 90.0F, 0.0F, 0.0F, 2.0F, 0.5F, 0.375F);
                break;
            case EQUIPPED_FIRST_PERSON:
                HeldItemTransforms.undoFirstPerson();
                HeldItemTransforms.applyDisplay(0.0F, 90.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.375F);
                break;
            default:
                HeldItemTransforms.applyDisplay(0.0F, 0.0F, 0.0F, 0.0F, 2.0F, 0.0F, 0.5F);
                break;
        }
        GL11.glTranslatef(0.0F, -0.5F, 0.0F);
        BannerRenderer.renderStack(item);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();
        if (type == ItemRenderType.INVENTORY) {
            GL11.glEnable(GL11.GL_BLEND);
        }
    }
}
