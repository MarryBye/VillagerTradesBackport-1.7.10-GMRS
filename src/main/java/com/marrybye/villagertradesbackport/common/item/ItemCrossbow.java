package com.marrybye.villagertradesbackport.common.item;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Crossbow of 1.14: hold use to draw it, use it again to shoot. */
public class ItemCrossbow extends Item {

    private static final float ARROW_POWER = 3.15F;
    /** Share of the charge time after which 26.4 shows the second pulling texture. */
    private static final float SECOND_PULL = 0.58F;

    @SideOnly(Side.CLIENT)
    private IIcon[] pullingIcons;
    @SideOnly(Side.CLIENT)
    private IIcon chargedIcon;

    public ItemCrossbow() {
        this.setUnlocalizedName("villagertradesbackport.crossbow");
        this.setTextureName("villagertradesbackport:crossbow_standby");
        this.setMaxStackSize(1);
        this.setMaxDamage(465);
        this.setCreativeTab(ModCreativeTab.INSTANCE);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (CrossbowShooting.isCharged(stack)) {
            if (world.isRemote) {
                CrossbowShooting.setCharged(stack, false);
            } else {
                CrossbowShooting.shootForward(player, stack, ARROW_POWER);
            }
        } else if (hasAmmo(player)) {
            player.setItemInUse(stack, this.getMaxItemUseDuration(stack));
        }
        return stack;
    }

    private static boolean hasAmmo(EntityPlayer player) {
        return player.capabilities.isCreativeMode || player.inventory.hasItem(Items.arrow);
    }

    @Override
    public void onUsingTick(ItemStack stack, EntityPlayer player, int remaining) {
        if (!player.worldObj.isRemote) {
            CrossbowShooting.playDrawSounds(
                player,
                stack,
                this.getMaxItemUseDuration(stack) - remaining,
                CrossbowShooting.getChargeDuration(stack));
        }
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int remaining) {
        int used = this.getMaxItemUseDuration(stack) - remaining;
        if (used < CrossbowShooting.getChargeDuration(stack) || CrossbowShooting.isCharged(stack) || !hasAmmo(player)) {
            return;
        }
        if (!player.capabilities.isCreativeMode) {
            player.inventory.consumeInventoryItem(Items.arrow);
        }
        CrossbowShooting.setCharged(stack, true);
        if (!world.isRemote) {
            CrossbowShooting.playLoadedSound(player);
        }
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.none;
    }

    @Override
    public int getItemEnchantability() {
        return 1;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        super.registerIcons(register);
        this.pullingIcons = new IIcon[3];
        for (int i = 0; i < this.pullingIcons.length; ++i) {
            this.pullingIcons[i] = register.registerIcon("villagertradesbackport:crossbow_pulling_" + i);
        }
        this.chargedIcon = register.registerIcon("villagertradesbackport:crossbow_arrow");
    }

    /** Icon of a crossbow that has been drawn for the given number of ticks, 0 when it is not in use. */
    @SideOnly(Side.CLIENT)
    public IIcon getDrawIcon(ItemStack stack, int drawTicks) {
        if (CrossbowShooting.isCharged(stack)) {
            return this.chargedIcon;
        }
        if (drawTicks <= 0) {
            return this.itemIcon;
        }
        float pull = (float) drawTicks / CrossbowShooting.getChargeDuration(stack);
        return this.pullingIcons[pull >= 1.0F ? 2 : pull >= SECOND_PULL ? 1 : 0];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconIndex(ItemStack stack) {
        return this.getDrawIcon(stack, 0);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(ItemStack stack, int pass) {
        return this.getDrawIcon(stack, 0);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(ItemStack stack, int pass, EntityPlayer player, ItemStack usingItem, int useRemaining) {
        return this.getDrawIcon(stack, usingItem == stack ? this.getMaxItemUseDuration(stack) - useRemaining : 0);
    }
}
