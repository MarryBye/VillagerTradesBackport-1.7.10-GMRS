package com.marrybye.villagertradesbackport.client.gui;

import java.util.Collections;

import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import com.marrybye.mbui.ui.UiText;
import com.marrybye.villagertradesbackport.client.renderer.banner.BannerRenderer;
import com.marrybye.villagertradesbackport.common.banner.BannerData;
import com.marrybye.villagertradesbackport.common.banner.BannerPattern;
import com.marrybye.villagertradesbackport.common.container.ContainerLoom;
import com.marrybye.villagertradesbackport.common.network.ModNetwork;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Loom screen of 26.4: pattern grid in the middle and a preview above the result. */
@SideOnly(Side.CLIENT)
public class GuiLoom extends GuiContainer {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        "villagertradesbackport",
        "textures/gui/container/loom.png");
    private static final ResourceLocation ERROR = UiPatternGrid.sprite("error");
    private static final ResourceLocation[] EMPTY_SLOTS = { UiPatternGrid.sprite("slot_banner"),
        UiPatternGrid.sprite("slot_dye"), UiPatternGrid.sprite("slot_pattern") };
    private static final int VANILLA_TEXT_COLOR = 0xFF404040;

    private final ContainerLoom loom;
    private final UiText titleLabel = new UiText("").setColor(VANILLA_TEXT_COLOR);
    private final UiText inventoryLabel = new UiText("").setColor(VANILLA_TEXT_COLOR);
    private final UiPatternGrid grid = new UiPatternGrid(this::selectPattern);

    public GuiLoom(InventoryPlayer playerInv, World world, int x, int y, int z) {
        super(new ContainerLoom(playerInv, world, x, y, z));
        this.loom = (ContainerLoom) this.inventorySlots;
    }

    @Override
    public void initGui() {
        super.initGui();
        this.grid.x = this.guiLeft + 60;
        this.grid.y = this.guiTop + 13;
        this.titleLabel.setText(I18n.format("container.villagertradesbackport.loom"));
        this.titleLabel.x = 8;
        this.titleLabel.y = 4;
        this.inventoryLabel.setText(I18n.format("container.inventory"));
        this.inventoryLabel.x = 8;
        this.inventoryLabel.y = this.ySize - 94;
    }

    private void selectPattern(int index) {
        if (this.loom.getAvailablePatterns()
            .get(index) == this.loom.getSelectedPattern()) {
            return;
        }
        this.loom.setSelectedRecipe(index);
        ModNetwork.sendSelectStationRecipe(index);
        this.mc.getSoundHandler()
            .playSound(
                PositionedSoundRecord
                    .func_147674_a(new ResourceLocation("villagertradesbackport", "ui.loom.select_pattern"), 1.0F));
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.grid.setPatterns(this.loom.getAvailablePatterns(), this.loom.getSelectedPattern());
        super.drawScreen(mouseX, mouseY, partialTicks);
        BannerPattern hovered = this.grid.getHovered(mouseX, mouseY);
        ItemStack dye = this.loom.getInput(ContainerLoom.DYE_SLOT);
        if (hovered != null && dye != null) {
            this.drawHoveringText(
                Collections.singletonList(
                    I18n.format(
                        "item.villagertradesbackport.banner." + hovered.getAssetName()
                            + "."
                            + BannerData.getColorName(ContainerLoom.getDyeColor(dye)))),
                mouseX,
                mouseY,
                this.fontRendererObj);
        }
        GL11.glDisable(GL11.GL_LIGHTING);
        RenderHelper.disableStandardItemLighting();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        this.titleLabel.render(mouseX, mouseY);
        this.inventoryLabel.render(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager()
            .bindTexture(TEXTURE);
        this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
        for (int slot = 0; slot < EMPTY_SLOTS.length; ++slot) {
            if (this.loom.getInput(slot) == null) {
                UiPatternGrid.drawSprite(
                    this.mc,
                    EMPTY_SLOTS[slot],
                    this.guiLeft + this.loom.getInputX(slot),
                    this.guiTop + this.loom.getInputY(slot),
                    16,
                    16);
            }
        }
        this.grid.render(mouseX, mouseY);
        if (this.loom.isBannerFull()) {
            UiPatternGrid.drawSprite(
                this.mc,
                ERROR,
                this.guiLeft + this.loom.getResultX() - 5,
                this.guiTop + this.loom.getResultY() - 5,
                26,
                26);
            return;
        }
        ItemStack result = this.loom.getResultStack();
        if (result != null) {
            this.drawPreview(BannerRenderer.getBaseTexture(), BannerData.getBaseColor(result));
            for (BannerData.Layer layer : BannerData.getLayers(result)) {
                this.drawPreview(BannerRenderer.getPatternTexture(layer.pattern), layer.color);
            }
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    private void drawPreview(ResourceLocation texture, int color) {
        int rgb = BannerData.getColor(color);
        GL11.glColor4f((rgb >> 16 & 255) / 255.0F, (rgb >> 8 & 255) / 255.0F, (rgb & 255) / 255.0F, 1.0F);
        UiPatternGrid.drawFlag(this.mc, texture, this.guiLeft + 141, this.guiTop + 8, 20, 40);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        if (!this.grid.mouseClicked(mouseX, mouseY, button)) {
            super.mouseClicked(mouseX, mouseY, button);
        }
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long timeSinceLastClick) {
        this.grid.mouseDragged(mouseX, mouseY, button, timeSinceLastClick);
        super.mouseClickMove(mouseX, mouseY, button, timeSinceLastClick);
    }

    @Override
    protected void mouseMovedOrUp(int mouseX, int mouseY, int button) {
        this.grid.mouseReleased(mouseX, mouseY, button);
        super.mouseMovedOrUp(mouseX, mouseY, button);
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        int delta = Mouse.getEventDWheel();
        if (delta != 0) {
            this.grid.mouseScrolled(delta);
        }
    }
}
