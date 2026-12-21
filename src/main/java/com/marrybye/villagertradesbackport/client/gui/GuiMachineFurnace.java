package com.marrybye.villagertradesbackport.client.gui;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.mbui.ui.UiText;
import com.marrybye.villagertradesbackport.common.block.TileEntityMachineFurnace;
import com.marrybye.villagertradesbackport.common.container.ContainerMachineFurnace;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class GuiMachineFurnace extends GuiContainer {

    private static final int VANILLA_TEXT_COLOR = 0xFF404040;
    private final ResourceLocation texture;
    private final String titleKey;
    private final ContainerMachineFurnace container;
    private final UiText titleLabel = new UiText("").setColor(VANILLA_TEXT_COLOR);
    private final UiText inventoryLabel = new UiText("").setColor(VANILLA_TEXT_COLOR);

    public GuiMachineFurnace(InventoryPlayer playerInv, TileEntityMachineFurnace tile) {
        super(new ContainerMachineFurnace(playerInv, tile));
        this.container = (ContainerMachineFurnace) this.inventorySlots;
        this.xSize = 176;
        this.ySize = 166;
        boolean blast = tile.getKind()
            == com.marrybye.villagertradesbackport.common.block.BlockFurnaceMachine.FurnaceKind.BLAST_FURNACE;
        this.texture = new ResourceLocation(
            "villagertradesbackport",
            blast ? "textures/gui/container/blast_furnace.png" : "textures/gui/container/smoker.png");
        this.titleKey = blast ? "container.villagertradesbackport.blast_furnace"
            : "container.villagertradesbackport.smoker";
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = I18n.format(this.titleKey);
        this.titleLabel.setText(title);
        this.titleLabel.x = (this.xSize - this.fontRendererObj.getStringWidth(title)) / 2;
        this.titleLabel.y = 6;
        this.titleLabel.render(mouseX, mouseY);
        String inv = I18n.format("container.inventory");
        this.inventoryLabel.setText(inv);
        this.inventoryLabel.x = 8;
        this.inventoryLabel.y = this.ySize - 96 + 2;
        this.inventoryLabel.render(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager()
            .bindTexture(this.texture);
        int k = (this.width - this.xSize) / 2;
        int l = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(k, l, 0, 0, this.xSize, this.ySize);
    }
}
