package com.marrybye.villagertradesbackport.mixins;

import net.minecraft.client.Minecraft;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.villagertradesbackport.client.renderer.PotionIconRenderer;
import com.marrybye.villagertradesbackport.common.potion.ModPotions;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
@Mixin(value = Potion.class, remap = false)
public abstract class MixinPotion {

    private static final ResourceLocation BAD_OMEN_ICON = new ResourceLocation(
        "villagertradesbackport",
        "textures/gui/potion_bad_omen.png");
    private static final ResourceLocation HERO_ICON = new ResourceLocation(
        "villagertradesbackport",
        "textures/gui/potion_hero_of_the_village.png");

    @Inject(method = "renderInventoryEffect", at = @At("HEAD"), cancellable = true, remap = false)
    private void villagertrades$renderInventoryEffect(int x, int y, PotionEffect effect, Minecraft mc,
        CallbackInfo ci) {
        Object self = this;
        if (self == ModPotions.badOmen) {
            PotionIconRenderer.drawIcon(mc, BAD_OMEN_ICON, x + 6, y + 7);
            ci.cancel();
        } else if (self == ModPotions.heroOfVillage) {
            PotionIconRenderer.drawIcon(mc, HERO_ICON, x + 6, y + 7);
            ci.cancel();
        }
    }
}
