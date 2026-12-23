package com.marrybye.villagertradesbackport.mixins;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.villagertradesbackport.client.renderer.illager.ModelIllager;
import com.marrybye.villagertradesbackport.common.item.CrossbowShooting;
import com.marrybye.villagertradesbackport.common.item.ItemCrossbow;

/** Arms of a player who draws or holds a loaded crossbow. */
@Mixin(ModelBiped.class)
public abstract class MixinModelBiped {

    @Shadow
    public ModelRenderer bipedHead;
    @Shadow
    public ModelRenderer bipedRightArm;
    @Shadow
    public ModelRenderer bipedLeftArm;

    @Inject(method = "setRotationAngles", at = @At("TAIL"))
    private void villagertradesbackport$poseCrossbow(float limbSwing, float limbSwingAmount, float age, float headYaw,
        float headPitch, float scale, Entity entity, CallbackInfo ci) {
        if (!(entity instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) entity;
        ItemStack held = player.getHeldItem();
        if (held == null || !(held.getItem() instanceof ItemCrossbow)) {
            return;
        }
        if (CrossbowShooting.isCharged(held)) {
            ModelIllager.poseCrossbowHold(this.bipedRightArm, this.bipedLeftArm, this.bipedHead);
        } else if (player.isUsingItem()) {
            float progress = (float) player.getItemInUseDuration() / CrossbowShooting.getChargeDuration(held);
            ModelIllager.poseCrossbowCharge(this.bipedRightArm, this.bipedLeftArm, progress);
        }
    }
}
