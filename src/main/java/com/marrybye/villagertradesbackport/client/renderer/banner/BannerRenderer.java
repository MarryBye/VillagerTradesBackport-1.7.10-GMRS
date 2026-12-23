package com.marrybye.villagertradesbackport.client.renderer.banner;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.villagertradesbackport.common.banner.BannerData;
import com.marrybye.villagertradesbackport.common.banner.BannerPattern;

/** Banner model and pattern layers of 26.4, shared by the block, the item and illager captains. */
public final class BannerRenderer {

    private static final float PIXEL = 0.0625F;
    private static final float MODEL_SCALE = 2.0F / 3.0F;
    private static final ResourceLocation POLE_TEXTURE = texture("banner_base");
    private static final ResourceLocation BASE_TEXTURE = texture("base");
    private static final ResourceLocation[] PATTERN_TEXTURES = new ResourceLocation[BannerPattern.values().length];

    private static final ModelRenderer POLE;
    private static final ModelRenderer STANDING_BAR;
    private static final ModelRenderer WALL_BAR;
    private static final ModelRenderer FLAG;

    static {
        for (BannerPattern pattern : BannerPattern.values()) {
            PATTERN_TEXTURES[pattern.ordinal()] = texture(pattern.getAssetName());
        }
        ModelBase model = new ModelBase() {};
        model.textureWidth = 64;
        model.textureHeight = 64;
        POLE = new ModelRenderer(model, 44, 0);
        POLE.addBox(-1.0F, -42.0F, -1.0F, 2, 42, 2);
        STANDING_BAR = new ModelRenderer(model, 0, 42);
        STANDING_BAR.addBox(-10.0F, -44.0F, -1.0F, 20, 2, 2);
        WALL_BAR = new ModelRenderer(model, 0, 42);
        WALL_BAR.addBox(-10.0F, -20.5F, 9.5F, 20, 2, 2);
        FLAG = new ModelRenderer(model, 0, 0);
        FLAG.addBox(-10.0F, 0.0F, -2.0F, 20, 40, 1);
    }

    private BannerRenderer() {}

    private static ResourceLocation texture(String name) {
        return new ResourceLocation("villagertradesbackport", "textures/entity/banner/" + name + ".png");
    }

    public static ResourceLocation getBaseTexture() {
        return BASE_TEXTURE;
    }

    public static ResourceLocation getPatternTexture(BannerPattern pattern) {
        return PATTERN_TEXTURES[pattern.ordinal()];
    }

    /**
     * Renders a banner that stands on, or hangs over, the origin.
     *
     * @param phase position in the waving animation, 0 to 1
     */
    static void render(int baseColor, List<BannerData.Layer> layers, boolean standing, float phase) {
        TextureManager textures = Minecraft.getMinecraft()
            .getTextureManager();
        GL11.glPushMatrix();
        GL11.glScalef(MODEL_SCALE, -MODEL_SCALE, -MODEL_SCALE);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        textures.bindTexture(POLE_TEXTURE);
        if (standing) {
            POLE.render(PIXEL);
            STANDING_BAR.render(PIXEL);
        } else {
            WALL_BAR.render(PIXEL);
        }
        FLAG.setRotationPoint(0.0F, standing ? -44.0F : -20.5F, standing ? 0.0F : 10.5F);
        FLAG.rotateAngleX = (-0.0125F + 0.01F * MathHelper.cos((float) (Math.PI * 2.0D) * phase)) * (float) Math.PI;
        FLAG.render(PIXEL);

        GL11.glEnable(GL11.GL_BLEND);
        OpenGlHelper.glBlendFunc(770, 771, 1, 0);
        GL11.glDepthMask(false);
        renderLayer(textures, BASE_TEXTURE, baseColor);
        for (BannerData.Layer layer : layers) {
            renderLayer(textures, getPatternTexture(layer.pattern), layer.color);
        }
        GL11.glDepthMask(true);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPopMatrix();
    }

    private static void renderLayer(TextureManager textures, ResourceLocation texture, int color) {
        int rgb = BannerData.getColor(color);
        GL11.glColor4f((rgb >> 16 & 255) / 255.0F, (rgb >> 8 & 255) / 255.0F, (rgb & 255) / 255.0F, 1.0F);
        textures.bindTexture(texture);
        FLAG.render(PIXEL);
    }

    /** Renders a banner item standing on the origin. */
    static void renderStack(ItemStack stack) {
        render(BannerData.getBaseColor(stack), BannerData.getLayers(stack), true, 0.0F);
    }

    /** Renders a banner worn on a head; the current matrix is the one of the head part. */
    public static void renderOnHead(ItemStack stack) {
        GL11.glTranslatef(0.0F, -0.25F, 0.0F);
        GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
        GL11.glScalef(0.625F, -0.625F, -0.625F);
        GL11.glTranslatef(0.0F, 1.0F, 0.4375F);
        GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
        GL11.glScalef(1.5F, 1.5F, 1.5F);
        GL11.glTranslatef(0.0F, -0.5F, 0.0F);
        renderStack(stack);
    }
}
