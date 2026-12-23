package com.marrybye.villagertradesbackport.client.renderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/** Places held items like 26.4: undoes the 1.7.10 placement and applies the one of the modern item models. */
public final class HeldItemTransforms {

    private static final ResourceLocation GLINT = new ResourceLocation("textures/misc/enchanted_item_glint.png");
    private static final float THICKNESS = 0.0625F;

    private HeldItemTransforms() {}

    /** Inverse of ForgeHooksClient.renderEquippedItem. */
    private static void undoForgePlacement() {
        GL11.glTranslatef(0.9375F, 0.0625F, 0.0F);
        GL11.glRotatef(-335.0F, 0.0F, 0.0F, 1.0F);
        GL11.glRotatef(-50.0F, 0.0F, 1.0F, 0.0F);
        GL11.glScalef(1.0F / 1.5F, 1.0F / 1.5F, 1.0F / 1.5F);
        GL11.glTranslatef(0.0F, 0.3F, 0.0F);
    }

    /** From the EQUIPPED placement of a flat item to the frame of the right arm. */
    public static void undoThirdPerson() {
        undoForgePlacement();
        GL11.glRotatef(-20.0F, 0.0F, 0.0F, 1.0F);
        GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(-60.0F, 0.0F, 0.0F, 1.0F);
        GL11.glScalef(1.0F / 0.375F, 1.0F / 0.375F, 1.0F / 0.375F);
        GL11.glTranslatef(-0.25F, -0.1875F, 0.1875F);
        GL11.glTranslatef(0.0625F, -0.4375F, -0.0625F);
    }

    /** From the EQUIPPED_FIRST_PERSON placement to the frame in which 26.4 applies item model transforms. */
    public static void undoFirstPerson() {
        undoForgePlacement();
        GL11.glScalef(2.5F, 2.5F, 2.5F);
        GL11.glRotatef(-45.0F, 0.0F, 1.0F, 0.0F);
    }

    /** ItemInHandLayer: from the frame of the right arm to the hand. */
    public static void moveToHand() {
        GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(0.0625F, 0.125F, -0.625F);
    }

    /** Display entry of an item model, in the units of the model file. */
    public static void applyDisplay(float rotX, float rotY, float rotZ, float x, float y, float z, float scale) {
        GL11.glTranslatef(x / 16.0F, y / 16.0F, z / 16.0F);
        GL11.glRotatef(rotX, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(rotY, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(rotZ, 0.0F, 0.0F, 1.0F);
        GL11.glScalef(scale, scale, scale);
    }

    /** Third person display of item/handheld. */
    public static void applyHandheldDisplay() {
        applyDisplay(0.0F, -90.0F, 55.0F, 0.0F, 4.0F, 0.5F, 0.85F);
    }

    /** Third person display of item/crossbow. */
    public static void applyCrossbowDisplay() {
        applyDisplay(-90.0F, 0.0F, -60.0F, 2.0F, 0.1F, -3.0F, 0.9F);
    }

    /** Draws an item sprite with thickness around the origin. */
    public static void renderSprite(ItemStack stack, IIcon icon) {
        if (icon == null) {
            return;
        }
        TextureManager textures = Minecraft.getMinecraft()
            .getTextureManager();
        ResourceLocation sheet = textures.getResourceLocation(stack.getItemSpriteNumber());
        textures.bindTexture(sheet);
        TextureUtil.func_152777_a(false, false, 1.0F);
        GL11.glPushMatrix();
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glTranslatef(-0.5F, -0.5F, THICKNESS / 2.0F);
        ItemRenderer.renderItemIn2D(
            Tessellator.instance,
            icon.getMinU(),
            icon.getMinV(),
            icon.getMaxU(),
            icon.getMaxV(),
            icon.getIconWidth(),
            icon.getIconHeight(),
            THICKNESS);
        if (stack.hasEffect(0)) {
            renderGlint(textures);
        }
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();
        textures.bindTexture(sheet);
        TextureUtil.func_147945_b();
    }

    /** Enchantment glint of vanilla ItemRenderer. */
    private static void renderGlint(TextureManager textures) {
        GL11.glDepthFunc(GL11.GL_EQUAL);
        GL11.glDisable(GL11.GL_LIGHTING);
        textures.bindTexture(GLINT);
        GL11.glEnable(GL11.GL_BLEND);
        OpenGlHelper.glBlendFunc(768, 1, 1, 0);
        GL11.glColor4f(0.38F, 0.19F, 0.608F, 1.0F);
        GL11.glMatrixMode(GL11.GL_TEXTURE);
        renderGlintLayer(Minecraft.getSystemTime() % 3000L / 3000.0F * 8.0F, -50.0F);
        renderGlintLayer(-(Minecraft.getSystemTime() % 4873L / 4873.0F * 8.0F), 10.0F);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glDepthFunc(GL11.GL_LEQUAL);
    }

    private static void renderGlintLayer(float offset, float angle) {
        GL11.glPushMatrix();
        GL11.glScalef(0.125F, 0.125F, 0.125F);
        GL11.glTranslatef(offset, 0.0F, 0.0F);
        GL11.glRotatef(angle, 0.0F, 0.0F, 1.0F);
        ItemRenderer.renderItemIn2D(Tessellator.instance, 0.0F, 0.0F, 1.0F, 1.0F, 256, 256, THICKNESS);
        GL11.glPopMatrix();
    }
}
