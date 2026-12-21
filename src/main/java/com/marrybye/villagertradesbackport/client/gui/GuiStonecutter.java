package com.marrybye.villagertradesbackport.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import com.marrybye.mbui.ui.UiComponent;
import com.marrybye.mbui.ui.UiPanel;
import com.marrybye.mbui.ui.UiScrollList;
import com.marrybye.mbui.ui.UiSounds;
import com.marrybye.mbui.ui.UiText;
import com.marrybye.mbui.ui.UiTheme;
import com.marrybye.villagertradesbackport.common.container.ContainerStonecutter;
import com.marrybye.villagertradesbackport.common.network.ModNetwork;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class GuiStonecutter extends GuiContainer {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        "villagertradesbackport",
        "textures/gui/container/stonecutter.png");
    private static final int VANILLA_TEXT_COLOR = 0xFF404040;
    private final ContainerStonecutter stonecutter;
    private final UiText titleLabel = new UiText("").setColor(VANILLA_TEXT_COLOR);
    private final UiText inventoryLabel = new UiText("").setColor(VANILLA_TEXT_COLOR);
    private final UiScrollList recipeList = new UiScrollList().setRowHeight(18);
    private final List<RecipeRow> rows = new ArrayList<RecipeRow>();
    private String lastRecipeSignature = "";

    public GuiStonecutter(InventoryPlayer playerInv, net.minecraft.world.World world, int x, int y, int z) {
        super(new ContainerStonecutter(playerInv, world, x, y, z));
        this.stonecutter = (ContainerStonecutter) this.inventorySlots;
        this.xSize = 176;
        this.ySize = 166;
    }

    @Override
    public void initGui() {
        super.initGui();
        this.recipeList.x = this.guiLeft + 52;
        this.recipeList.y = this.guiTop + 17;
        this.recipeList.width = 54;
        this.recipeList.height = 54;
        this.refreshRecipes();
    }

    private void refreshRecipes() {
        List<ItemStack> recipes = this.stonecutter.getRecipes();
        StringBuilder signature = new StringBuilder();
        for (ItemStack stack : recipes) {
            signature.append(
                stack.getItem()
                    .getUnlocalizedName())
                .append('@')
                .append(stack.getItemDamage())
                .append('x')
                .append(stack.stackSize)
                .append(';');
        }
        String sig = signature.toString();
        if (!sig.equals(this.lastRecipeSignature)) {
            this.lastRecipeSignature = sig;
            this.rows.clear();
            for (int i = 0; i < recipes.size(); ++i) {
                final int recipeIndex = i;
                RecipeRow row = new RecipeRow(recipes.get(i), recipeIndex);
                row.setOnPress(() -> this.selectRecipe(recipeIndex));
                this.rows.add(row);
            }
            this.recipeList.setChildren(new ArrayList<UiComponent>(this.rows));
        }
        int selected = this.stonecutter.getSelectedRecipeIndex();
        for (int i = 0; i < this.rows.size(); ++i) {
            this.rows.get(i)
                .setSelected(i == selected);
        }
    }

    private void selectRecipe(int index) {
        this.stonecutter.setSelectedRecipe(index);
        ModNetwork.sendSelectStonecutterRecipe(index);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = I18n.format("container.villagertradesbackport.stonecutter");
        this.titleLabel.setText(title);
        this.titleLabel.x = 8;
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
            .bindTexture(TEXTURE);
        int k = (this.width - this.xSize) / 2;
        int l = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(k, l, 0, 0, this.xSize, this.ySize);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.refreshRecipes();
        super.drawScreen(mouseX, mouseY, partialTicks);
        this.recipeList.render(mouseX, mouseY);
        GL11.glDisable(GL11.GL_LIGHTING);
        RenderHelper.disableStandardItemLighting();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton == 0 && this.recipeList.visible && this.recipeList.contains(mouseX, mouseY)) {
            this.recipeList.mouseClicked(mouseX, mouseY, mouseButton);
            return;
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void mouseMovedOrUp(int mouseX, int mouseY, int button) {
        this.recipeList.mouseReleased(mouseX, mouseY, button);
        super.mouseMovedOrUp(mouseX, mouseY, button);
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        int delta = Mouse.getEventDWheel();
        if (delta == 0) {
            return;
        }
        int mouseX = Mouse.getEventX() * this.width / this.mc.displayWidth;
        int mouseY = this.height - Mouse.getEventY() * this.height / this.mc.displayHeight - 1;
        if (this.recipeList.visible && this.recipeList.contains(mouseX, mouseY)) {
            this.recipeList.mouseScrolled(delta);
        }
    }

    private class RecipeRow extends UiComponent {

        private final ItemStack result;
        private final int recipeIndex;
        private final UiPanel panel = new UiPanel().setPadding(1)
            .setClip(false);
        private boolean selected;
        private boolean pressed;
        private Runnable onPress;

        RecipeRow(ItemStack result, int recipeIndex) {
            this.result = result;
            this.recipeIndex = recipeIndex;
            this.height = 18;
        }

        void setSelected(boolean selected) {
            this.selected = selected;
        }

        void setOnPress(Runnable onPress) {
            this.onPress = onPress;
        }

        @Override
        public void render(int mouseX, int mouseY) {
            if (!this.visible) {
                return;
            }
            boolean hovered = this.enabled && this.contains(mouseX, mouseY);
            this.panel.x = this.x;
            this.panel.y = this.y;
            this.panel.width = this.width;
            this.panel.height = this.height;
            this.panel.setFill(hovered ? UiTheme.ROW_HOVER : 0);
            this.panel.setBorder(this.selected ? UiTheme.TEXT_HOVER : 0);
            this.panel.render(mouseX, mouseY);

            GL11.glPushMatrix();
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            RenderHelper.enableGUIStandardItemLighting();
            itemRender.zLevel = 100.0F;
            itemRender.renderItemAndEffectIntoGUI(
                fontRendererObj,
                mc.getTextureManager(),
                this.result,
                this.x + 2,
                this.y + 1);
            itemRender
                .renderItemOverlayIntoGUI(fontRendererObj, mc.getTextureManager(), this.result, this.x + 2, this.y + 1);
            itemRender.zLevel = 0.0F;
            RenderHelper.disableStandardItemLighting();
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glPopMatrix();
        }

        @Override
        public boolean mouseClicked(int mouseX, int mouseY, int button) {
            if (!this.visible || !this.enabled || button != 0 || !this.contains(mouseX, mouseY)) {
                return false;
            }
            this.pressed = true;
            return true;
        }

        @Override
        public void mouseReleased(int mouseX, int mouseY, int button) {
            if (!this.pressed || button == -1) {
                return;
            }
            this.pressed = false;
            if (button == 0 && this.enabled && this.contains(mouseX, mouseY) && this.onPress != null) {
                UiSounds.playClick();
                this.onPress.run();
            }
        }
    }
}
