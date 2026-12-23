package com.marrybye.villagertradesbackport.common.container;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

import com.marrybye.villagertradesbackport.common.banner.BannerData;
import com.marrybye.villagertradesbackport.common.banner.BannerPattern;
import com.marrybye.villagertradesbackport.common.banner.ItemLoomPattern;
import com.marrybye.villagertradesbackport.common.banner.ModBanners;
import com.marrybye.villagertradesbackport.common.block.ModBlocks;
import com.marrybye.villagertradesbackport.common.inventory.ModGuiHandler;

/** Loom of 26.4: banner, dye and an optional pattern item give a banner with one more layer. */
public class ContainerLoom extends AbstractContainerStation implements ISelectableStation {

    public static final int BANNER_SLOT = 0;
    public static final int DYE_SLOT = 1;
    public static final int PATTERN_SLOT = 2;

    /** Ore dictionary names of the dyes in wool order. */
    private static final String[] DYE_ORES = { "dyeWhite", "dyeOrange", "dyeMagenta", "dyeLightBlue", "dyeYellow",
        "dyeLime", "dyePink", "dyeGray", "dyeLightGray", "dyeCyan", "dyePurple", "dyeBlue", "dyeBrown", "dyeGreen",
        "dyeRed", "dyeBlack" };

    private BannerPattern selected;

    public ContainerLoom(InventoryPlayer playerInv, World world, int x, int y, int z) {
        super(playerInv, world, x, y, z);
    }

    @Override
    public int getInputCount() {
        return 3;
    }

    @Override
    public int getInputX(int slot) {
        return slot == BANNER_SLOT ? 13 : slot == DYE_SLOT ? 33 : 23;
    }

    @Override
    public int getInputY(int slot) {
        return slot == PATTERN_SLOT ? 45 : 26;
    }

    @Override
    public int getResultX() {
        return 143;
    }

    @Override
    public int getResultY() {
        return 57;
    }

    @Override
    protected boolean isStationBlock(Block block) {
        return ModBlocks.isStation(block, ModBlocks.loom, ModGuiHandler.GUI_LOOM);
    }

    @Override
    public boolean acceptsInput(int slot, ItemStack stack) {
        switch (slot) {
            case BANNER_SLOT:
                return BannerData.isBanner(stack);
            case DYE_SLOT:
                return getDyeColor(stack) >= 0;
            default:
                return stack != null && stack.getItem() instanceof ItemLoomPattern;
        }
    }

    /** Colour of a dye in wool order, or -1. */
    public static int getDyeColor(ItemStack stack) {
        if (stack == null) {
            return -1;
        }
        if (stack.getItem() == Items.dye) {
            return 15 - (stack.getItemDamage() & 15);
        }
        for (int ore : OreDictionary.getOreIDs(stack)) {
            String name = OreDictionary.getOreName(ore);
            for (int color = 0; color < DYE_ORES.length; ++color) {
                if (DYE_ORES[color].equals(name)) {
                    return color;
                }
            }
        }
        return -1;
    }

    /** Whether the banner already carries as many layers as a loom can add. */
    public boolean isBannerFull() {
        ItemStack banner = this.getInput(BANNER_SLOT);
        return banner != null && BannerData.getLayers(banner)
            .size() >= BannerData.MAX_LAYERS;
    }

    /** Patterns that can be woven with the current inputs. */
    public List<BannerPattern> getAvailablePatterns() {
        if (!BannerData.isBanner(this.getInput(BANNER_SLOT)) || getDyeColor(this.getInput(DYE_SLOT)) < 0
            || this.isBannerFull()) {
            return Collections.emptyList();
        }
        ItemStack patternStack = this.getInput(PATTERN_SLOT);
        List<BannerPattern> patterns = new ArrayList<BannerPattern>();
        if (patternStack != null && patternStack.getItem() instanceof ItemLoomPattern) {
            BannerPattern pattern = ((ItemLoomPattern) patternStack.getItem()).pattern;
            if (ModBanners.supports(pattern)) {
                patterns.add(pattern);
            }
            return patterns;
        }
        for (BannerPattern pattern : BannerPattern.values()) {
            if (!pattern.needsItem()) {
                patterns.add(pattern);
            }
        }
        return patterns;
    }

    public BannerPattern getSelectedPattern() {
        return this.selected;
    }

    public ItemStack getResultStack() {
        return this.outputSlot.getStackInSlot(0);
    }

    @Override
    public void setSelectedRecipe(int index) {
        List<BannerPattern> patterns = this.getAvailablePatterns();
        if (index >= 0 && index < patterns.size()) {
            this.selected = patterns.get(index);
            this.updateResult();
        }
    }

    @Override
    public void updateResult() {
        List<BannerPattern> patterns = this.getAvailablePatterns();
        if (patterns.size() == 1) {
            this.selected = patterns.get(0);
        } else if (!patterns.contains(this.selected)) {
            this.selected = null;
        }
        if (this.selected == null) {
            this.setResult(null);
            return;
        }
        ItemStack result = this.getInput(BANNER_SLOT)
            .copy();
        result.stackSize = 1;
        List<BannerData.Layer> layers = new ArrayList<BannerData.Layer>(BannerData.getLayers(result));
        layers.add(new BannerData.Layer(this.selected, getDyeColor(this.getInput(DYE_SLOT))));
        BannerData.setLayers(result, layers);
        this.setResult(result);
    }

    /** The pattern item is not used up. */
    @Override
    protected void consumeInputs() {
        this.inputSlots.decrStackSize(BANNER_SLOT, 1);
        this.inputSlots.decrStackSize(DYE_SLOT, 1);
    }

    @Override
    protected void playCraftSound() {
        this.worldObj.playSoundEffect(
            this.xCoord + 0.5D,
            this.yCoord + 0.5D,
            this.zCoord + 0.5D,
            "villagertradesbackport:ui.loom.take_result",
            1.0F,
            1.0F);
    }
}
