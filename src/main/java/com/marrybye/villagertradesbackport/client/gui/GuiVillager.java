package com.marrybye.villagertradesbackport.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.IMerchant;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.villagertradesbackport.common.container.ContainerVillager;
import com.marrybye.villagertradesbackport.common.network.ModNetwork;
import com.marrybye.villagertradesbackport.common.trade.ITradeOffer;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Villager trading screen ported from the 26.4 MerchantScreen. Unlike the other mod screens this one intentionally uses
 * vanilla widgets, labels and sprites: trade offer buttons, scrolling, scrollbar, XP bar, discount marks and tooltips
 * match the modern screen layout.
 */
@SideOnly(Side.CLIENT)
public class GuiVillager extends GuiContainer {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        "villagertradesbackport",
        "textures/gui/container/villager.png");
    private static final ResourceLocation BUTTON = new ResourceLocation(
        "villagertradesbackport",
        "textures/gui/sprites/widget/button.png");
    private static final ResourceLocation BUTTON_HIGHLIGHTED = new ResourceLocation(
        "villagertradesbackport",
        "textures/gui/sprites/widget/button_highlighted.png");
    private static final ResourceLocation BUTTON_DISABLED = new ResourceLocation(
        "villagertradesbackport",
        "textures/gui/sprites/widget/button_disabled.png");
    private static final ResourceLocation XP_BACKGROUND = new ResourceLocation(
        "villagertradesbackport",
        "textures/gui/sprites/container/villager/experience_bar_background.png");
    private static final ResourceLocation XP_CURRENT = new ResourceLocation(
        "villagertradesbackport",
        "textures/gui/sprites/container/villager/experience_bar_current.png");
    private static final ResourceLocation XP_RESULT = new ResourceLocation(
        "villagertradesbackport",
        "textures/gui/sprites/container/villager/experience_bar_result.png");
    private static final ResourceLocation SCROLLER = new ResourceLocation(
        "villagertradesbackport",
        "textures/gui/sprites/container/villager/scroller.png");
    private static final ResourceLocation SCROLLER_DISABLED = new ResourceLocation(
        "villagertradesbackport",
        "textures/gui/sprites/container/villager/scroller_disabled.png");
    private static final ResourceLocation TRADE_ARROW = new ResourceLocation(
        "villagertradesbackport",
        "textures/gui/sprites/container/villager/trade_arrow.png");
    private static final ResourceLocation TRADE_ARROW_OUT_OF_STOCK = new ResourceLocation(
        "villagertradesbackport",
        "textures/gui/sprites/container/villager/trade_arrow_out_of_stock.png");
    private static final ResourceLocation DISCOUNT_STRIKETHROUGH = new ResourceLocation(
        "villagertradesbackport",
        "textures/gui/sprites/container/villager/discount_strikethrough.png");
    private static final ResourceLocation OUT_OF_STOCK = new ResourceLocation(
        "villagertradesbackport",
        "textures/gui/sprites/container/villager/out_of_stock.png");

    private static final String[] LEVEL_KEYS = new String[] { "container.villagertrades.novice",
        "container.villagertrades.apprentice", "container.villagertrades.journeyman", "container.villagertrades.expert",
        "container.villagertrades.master" };
    private static final int TRADE_LIST_X = 5;
    private static final int TRADE_LIST_Y = 18;
    private static final int TRADE_LIST_WIDTH = 88;
    private static final int TRADE_LIST_HEIGHT = 139;
    private static final int TRADE_BUTTON_WIDTH = 88;
    private static final int TRADE_BUTTON_HEIGHT = 20;
    private static final int SCROLLBAR_X = 94;
    private static final int SCROLLBAR_WIDTH = 6;
    private static final int SCROLLER_HEIGHT = 27;
    private static final int SCROLL_RATE = 20;
    private static final int TEXT_COLOR = 0x404040;

    private final ContainerVillager container;
    private final IMerchant theMerchant;
    private final String titleText;
    private final List<TradeButton> tradeButtons = new ArrayList<TradeButton>();
    private int selectedTradeIndex;
    private int lastRecipeCount = -1;
    private double scrollAmount;
    private boolean scrolling;
    private int lastScrollMouseY;

    public GuiVillager(ContainerVillager container, IMerchant merchant, String title) {
        super(container);
        this.container = container;
        this.theMerchant = merchant;
        this.titleText = title == null ? "" : title;
        this.inventorySlots = container;
        this.xSize = 276;
        this.ySize = 166;
    }

    public ContainerVillager getContainer() {
        return this.container;
    }

    @Override
    public void initGui() {
        super.initGui();
        this.mc.thePlayer.openContainer = this.inventorySlots;
        ModNetwork.sendSelectTrade(-1);
        this.scrollAmount = 0.0D;
        this.scrolling = false;
        this.lastRecipeCount = -1;
        this.tradeButtons.clear();
        this.buttonList.clear();
        this.refreshTradeButtons();
    }

    private MerchantRecipeList getRecipes() {
        return this.theMerchant.getRecipes(this.mc.thePlayer);
    }

    private void refreshTradeButtons() {
        MerchantRecipeList recipes = this.getRecipes();
        int size = recipes == null ? 0 : recipes.size();
        if (size != this.lastRecipeCount) {
            this.lastRecipeCount = size;
            this.tradeButtons.clear();
            this.buttonList.clear();
            for (int index = 0; index < size; ++index) {
                TradeButton button = new TradeButton(index);
                this.tradeButtons.add(button);
                this.buttonList.add(button);
            }
            if (this.selectedTradeIndex >= size) {
                this.selectedTradeIndex = 0;
            }
            this.setScrollAmount(this.scrollAmount);
        }
        this.updateTradeButtonPositions();
    }

    private void updateTradeButtonPositions() {
        int offset = (int) Math.floor(this.scrollAmount);
        for (int index = 0; index < this.tradeButtons.size(); ++index) {
            TradeButton button = this.tradeButtons.get(index);
            button.xPosition = this.guiLeft + TRADE_LIST_X;
            button.yPosition = this.guiTop + TRADE_LIST_Y + index * TRADE_BUTTON_HEIGHT - offset;
        }
    }

    private int maxScrollAmount() {
        return Math.max(0, this.tradeButtons.size() * TRADE_BUTTON_HEIGHT - TRADE_LIST_HEIGHT);
    }

    private void setScrollAmount(double amount) {
        double max = this.maxScrollAmount();
        this.scrollAmount = Math.max(0.0D, Math.min(max, amount));
        this.updateTradeButtonPositions();
    }

    private void selectTrade(int index) {
        MerchantRecipeList recipes = this.getRecipes();
        if (recipes == null || index < 0 || index >= recipes.size()) {
            return;
        }
        boolean shiftClick = Keyboard.isKeyDown(Keyboard.KEY_LSHIFT) || Keyboard.isKeyDown(Keyboard.KEY_RSHIFT);
        this.selectedTradeIndex = index;
        this.container.setCurrentRecipeIndex(index);
        ModNetwork.sendSelectTrade(index, shiftClick);
    }

    private String getLevelName(int level) {
        return StatCollector.translateToLocal(LEVEL_KEYS[Math.max(0, Math.min(4, level - 1))]);
    }

    private String getTitleLine() {
        int level = this.container.getVillagerLevel();
        String levelName = this.getLevelName(level);
        String customName = this.container.getCustomName();
        String professionTitle = this.container.getProfessionTitle();
        String displayName;
        if (customName != null && !customName.trim()
            .isEmpty()) {
            displayName = customName.trim();
        } else if (professionTitle != null && !professionTitle.trim()
            .isEmpty()) {
                String key = "entity.Villager." + professionTitle.trim()
                    .toLowerCase();
                displayName = StatCollector.canTranslate(key) ? StatCollector.translateToLocal(key)
                    : professionTitle.trim();
            } else if (!this.titleText.trim()
                .isEmpty()) {
                    displayName = this.titleText.trim();
                } else {
                    displayName = StatCollector.translateToLocal("entity.Villager.name");
                }
        if (level >= 1 && level <= 5) {
            return displayName + " - " + levelName;
        }
        return displayName;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = this.getTitleLine();
        int titleWidth = this.fontRendererObj.getStringWidth(title);
        this.fontRendererObj.drawString(title, 49 + this.xSize / 2 - titleWidth / 2, 6, TEXT_COLOR);

        String inventoryName = this.container.getPlayerInv()
            .hasCustomInventoryName()
                ? this.container.getPlayerInv()
                    .getInventoryName()
                : StatCollector.translateToLocal(
                    this.container.getPlayerInv()
                        .getInventoryName());
        this.fontRendererObj.drawString(inventoryName, 107, this.ySize - 94, TEXT_COLOR);

        String tradesLabel = StatCollector.translateToLocal("container.villagertrades.trades");
        int tradesWidth = this.fontRendererObj.getStringWidth(tradesLabel);
        this.fontRendererObj.drawString(tradesLabel, 5 - tradesWidth / 2 + 48, 6, TEXT_COLOR);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(GL11.GL_LIGHTING);
        drawSpriteRegion(this.mc, TEXTURE, 512, 256, this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
        MerchantRecipeList recipes = this.getRecipes();
        if (recipes != null && !recipes.isEmpty()
            && this.selectedTradeIndex >= 0
            && this.selectedTradeIndex < recipes.size()) {
            MerchantRecipe selected = (MerchantRecipe) recipes.get(this.selectedTradeIndex);
            if (selected != null && selected.isRecipeDisabled()) {
                drawSpriteRegion(this.mc, OUT_OF_STOCK, 28, 21, this.guiLeft + 83 + 99, this.guiTop + 35, 0, 0, 28, 21);
            }
        }
        this.drawProgressBar();
        this.drawScrollbar();
    }

    private void drawProgressBar() {
        int level = this.container.getVillagerLevel();
        if (level < 1 || level >= 5) {
            return;
        }
        int x = this.guiLeft + 136;
        int y = this.guiTop + 16;
        drawSpriteRegion(this.mc, XP_BACKGROUND, 102, 5, x, y, 0, 0, 102, 5);
        int xp = this.container.getVillagerXp();
        int minXp = this.container.getMinXp();
        int maxXp = this.container.getMaxXp();
        if (maxXp <= minXp || xp < minXp) {
            return;
        }
        float multiplier = 102.0F / (float) (maxXp - minXp);
        int currentWidth = Math.min((int) Math.floor(multiplier * (float) (xp - minXp)), 102);
        if (currentWidth > 0) {
            drawSpriteRegion(this.mc, XP_CURRENT, 102, 5, x, y, 0, 0, currentWidth, 5);
        }
        int futureXp = this.container.getFutureTraderXp();
        if (futureXp > 0 && currentWidth < 102) {
            int futureWidth = Math.min((int) Math.floor((float) futureXp * multiplier), 102 - currentWidth);
            if (futureWidth > 0) {
                drawSpriteRegion(this.mc, XP_RESULT, 102, 5, x + currentWidth, y, currentWidth, 0, futureWidth, 5);
            }
        }
    }

    private void drawScrollbar() {
        int max = this.maxScrollAmount();
        int x = this.guiLeft + SCROLLBAR_X;
        int y = this.guiTop + TRADE_LIST_Y;
        if (max <= 0) {
            drawSpriteRegion(this.mc, SCROLLER_DISABLED, 6, 27, x, y, 0, 0, 6, SCROLLER_HEIGHT);
            return;
        }
        int scrollerY = Math
            .max(0, (int) Math.floor(this.scrollAmount * (TRADE_LIST_HEIGHT - SCROLLER_HEIGHT) / (double) max));
        drawSpriteRegion(this.mc, SCROLLER, 6, 27, x, y + scrollerY, 0, 0, 6, SCROLLER_HEIGHT);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.refreshTradeButtons();
        super.drawScreen(mouseX, mouseY, partialTicks);
        this.drawTradeTooltips(mouseX, mouseY);
        GL11.glDisable(GL11.GL_LIGHTING);
        RenderHelper.disableStandardItemLighting();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void drawTradeTooltips(int mouseX, int mouseY) {
        for (TradeButton button : this.tradeButtons) {
            if (!button.isMouseOverRow(mouseX, mouseY)) {
                continue;
            }
            MerchantRecipeList recipes = this.getRecipes();
            if (recipes == null || button.tradeIndex < 0 || button.tradeIndex >= recipes.size()) {
                return;
            }
            MerchantRecipe recipe = (MerchantRecipe) recipes.get(button.tradeIndex);
            ItemStack hoveredStack = null;
            if (mouseX < button.xPosition + 20) {
                hoveredStack = recipe.getItemToBuy();
            } else if (mouseX > button.xPosition + 30 && mouseX < button.xPosition + 50) {
                hoveredStack = recipe.getSecondItemToBuy();
            } else if (mouseX > button.xPosition + 65) {
                hoveredStack = recipe.getItemToSell();
            }
            if (hoveredStack != null) {
                this.renderToolTip(hoveredStack, mouseX, mouseY);
                return;
            }
            if (recipe.isRecipeDisabled()) {
                List<String> lines = new ArrayList<String>();
                lines.add(
                    EnumChatFormatting.RED + StatCollector.translateToLocal("container.villagertrades.out_of_stock"));
                lines.add(
                    EnumChatFormatting.GRAY + StatCollector.translateToLocal("container.villagertrades.restock_hint"));
                this.drawHoveringText(lines, mouseX, mouseY, this.fontRendererObj);
                return;
            }
            return;
        }

        MerchantRecipeList recipes = this.getRecipes();
        if (recipes != null && !recipes.isEmpty()
            && this.selectedTradeIndex >= 0
            && this.selectedTradeIndex < recipes.size()) {
            MerchantRecipe selected = (MerchantRecipe) recipes.get(this.selectedTradeIndex);
            if (selected != null && selected.isRecipeDisabled()
                && mouseX >= this.guiLeft + 186
                && mouseX < this.guiLeft + 208
                && mouseY >= this.guiTop + 35
                && mouseY < this.guiTop + 56) {
                List<String> lines = new ArrayList<String>();
                lines.add(StatCollector.translateToLocal("merchant.deprecated"));
                this.drawHoveringText(lines, mouseX, mouseY, this.fontRendererObj);
            }
        }
    }

    private boolean isOverScrollbar(int mouseX, int mouseY) {
        return mouseX >= this.guiLeft + SCROLLBAR_X && mouseX < this.guiLeft + SCROLLBAR_X + SCROLLBAR_WIDTH
            && mouseY >= this.guiTop + TRADE_LIST_Y
            && mouseY < this.guiTop + TRADE_LIST_Y + TRADE_LIST_HEIGHT;
    }

    private boolean isOverTradeList(int mouseX, int mouseY) {
        return mouseX >= this.guiLeft + TRADE_LIST_X && mouseX < this.guiLeft + SCROLLBAR_X + SCROLLBAR_WIDTH
            && mouseY >= this.guiTop + TRADE_LIST_Y
            && mouseY < this.guiTop + TRADE_LIST_Y + TRADE_LIST_HEIGHT;
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        this.refreshTradeButtons();
        if (mouseButton == 0 && this.isOverScrollbar(mouseX, mouseY)) {
            if (this.maxScrollAmount() > 0) {
                this.scrolling = true;
                this.lastScrollMouseY = mouseY;
            }
            return;
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        if (this.scrolling && clickedMouseButton == 0) {
            int areaTop = this.guiTop + TRADE_LIST_Y;
            int areaBottom = areaTop + TRADE_LIST_HEIGHT;
            if (mouseY < areaTop) {
                this.setScrollAmount(0.0D);
            } else if (mouseY > areaBottom) {
                this.setScrollAmount(this.maxScrollAmount());
            } else {
                double max = Math.max(1, this.maxScrollAmount());
                double scale = max / Math.max(1, TRADE_LIST_HEIGHT - SCROLLER_HEIGHT);
                this.setScrollAmount(this.scrollAmount + (mouseY - this.lastScrollMouseY) * scale);
            }
            this.lastScrollMouseY = mouseY;
            return;
        }
        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
    }

    @Override
    protected void mouseMovedOrUp(int mouseX, int mouseY, int button) {
        if (this.scrolling) {
            this.scrolling = false;
        }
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
        if (this.isOverTradeList(mouseX, mouseY)) {
            this.setScrollAmount(this.scrollAmount - (delta / 120.0D) * SCROLL_RATE);
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button instanceof TradeButton) {
            this.selectTrade(((TradeButton) button).tradeIndex);
        }
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        if (!this.mc.thePlayer.isEntityAlive() || this.mc.thePlayer.isDead) {
            this.mc.thePlayer.closeScreen();
        }
        this.refreshTradeButtons();
    }

    private void enableTradeScissor(Minecraft mc) {
        int scale = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight).getScaleFactor();
        int x = (this.guiLeft + TRADE_LIST_X) * scale;
        int y = mc.displayHeight - (this.guiTop + TRADE_LIST_Y + TRADE_LIST_HEIGHT) * scale;
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(x, y, 95 * scale, TRADE_LIST_HEIGHT * scale);
    }

    private void disableTradeScissor() {
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    private static void drawSpriteRegion(Minecraft mc, ResourceLocation texture, int textureWidth, int textureHeight,
        int x, int y, int u, int v, int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        mc.getTextureManager()
            .bindTexture(texture);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        double minU = (double) u / (double) textureWidth;
        double maxU = (double) (u + width) / (double) textureWidth;
        double minV = (double) v / (double) textureHeight;
        double maxV = (double) (v + height) / (double) textureHeight;
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(x, y + height, 0.0D, minU, maxV);
        tessellator.addVertexWithUV(x + width, y + height, 0.0D, maxU, maxV);
        tessellator.addVertexWithUV(x + width, y, 0.0D, maxU, minV);
        tessellator.addVertexWithUV(x, y, 0.0D, minU, minV);
        tessellator.draw();
    }

    private static void drawButtonBackground(Minecraft mc, int x, int y, int width, int height, boolean highlighted,
        boolean enabled) {
        ResourceLocation texture = !enabled ? BUTTON_DISABLED : highlighted ? BUTTON_HIGHLIGHTED : BUTTON;
        // button_disabled.png.mcmeta uses border 1, enabled sprites use border 3.
        int border = Math.min(!enabled ? 1 : 3, Math.min(width, height) / 2);
        drawSpriteRegion(mc, texture, 200, 20, x, y, 0, 0, border, height);
        int innerWidth = width - border * 2;
        int sourceInnerWidth = 200 - border * 2;
        int drawInner = Math.min(innerWidth, sourceInnerWidth);
        if (drawInner > 0) {
            drawSpriteRegion(mc, texture, 200, 20, x + border, y, border, 0, drawInner, height);
        }
        if (border > 0) {
            drawSpriteRegion(mc, texture, 200, 20, x + width - border, y, 200 - border, 0, border, height);
        }
    }

    private static void drawItemCountText(FontRenderer font, String text, int itemX, int itemY) {
        font.drawStringWithShadow(text, itemX + 19 - 2 - font.getStringWidth(text), itemY + 6 + 3, 0xFFFFFF);
    }

    private void drawTradeItem(Minecraft mc, ItemStack stack, int x, int y) {
        if (stack == null) {
            return;
        }
        // Match GuiContainer's item slot setup. Depth testing masks the 1.7.10 glint quad (GL_EQUAL) to the item
        // pixels, while lightmap, rescale-normal and GUI lighting keep 3D block icons (for example bookshelves)
        // shaded exactly like inventory items.
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
        RenderHelper.enableGUIStandardItemLighting();
        this.itemRender.zLevel = 100.0F;
        this.itemRender.renderItemAndEffectIntoGUI(this.fontRendererObj, mc.getTextureManager(), stack, x, y);
        this.itemRender.zLevel = 0.0F;
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_BLEND);
    }

    private void drawTradeContents(Minecraft mc, int rowX, int rowY, MerchantRecipe trade) {
        ItemStack costA = trade.getItemToBuy();
        ItemStack costB = trade.getSecondItemToBuy();
        ItemStack result = trade.getItemToSell();
        int decorHeight = rowY + 1;

        if (costA != null) {
            this.drawTradeItem(mc, costA, rowX + 5, decorHeight);
            int adjustedCount = costA.stackSize;
            int baseCount = trade instanceof ITradeOffer ? ((ITradeOffer) trade).getBaseCostCount() : adjustedCount;
            if (baseCount == adjustedCount) {
                if (adjustedCount != 1) {
                    drawItemCountText(this.fontRendererObj, String.valueOf(adjustedCount), rowX + 5, decorHeight);
                }
            } else {
                drawItemCountText(this.fontRendererObj, String.valueOf(baseCount), rowX + 5, decorHeight);
                drawItemCountText(this.fontRendererObj, String.valueOf(adjustedCount), rowX + 5 + 14, decorHeight);
                drawSpriteRegion(mc, DISCOUNT_STRIKETHROUGH, 9, 2, rowX + 5 + 7, decorHeight + 12, 0, 0, 9, 2);
            }
        }
        if (costB != null) {
            this.drawTradeItem(mc, costB, rowX + 35, decorHeight);
            if (costB.stackSize != 1) {
                drawItemCountText(this.fontRendererObj, String.valueOf(costB.stackSize), rowX + 35, decorHeight);
            }
        }
        drawSpriteRegion(
            mc,
            trade.isRecipeDisabled() ? TRADE_ARROW_OUT_OF_STOCK : TRADE_ARROW,
            10,
            9,
            rowX + 55,
            decorHeight + 3,
            0,
            0,
            10,
            9);
        if (result != null) {
            this.drawTradeItem(mc, result, rowX + 68, decorHeight);
            if (result.stackSize != 1) {
                drawItemCountText(this.fontRendererObj, String.valueOf(result.stackSize), rowX + 68, decorHeight);
            }
        }
    }

    private class TradeButton extends GuiButton {

        private final int tradeIndex;

        TradeButton(int tradeIndex) {
            super(tradeIndex, 0, 106, TRADE_BUTTON_WIDTH, TRADE_BUTTON_HEIGHT, "");
            this.tradeIndex = tradeIndex;
        }

        boolean isMouseOverRow(int mouseX, int mouseY) {
            return this.enabled && this.visible
                && mouseX >= this.xPosition
                && mouseX < this.xPosition + this.width
                && mouseY >= this.yPosition
                && mouseY < this.yPosition + this.height
                && mouseY >= GuiVillager.this.guiTop + TRADE_LIST_Y
                && mouseY < GuiVillager.this.guiTop + TRADE_LIST_Y + TRADE_LIST_HEIGHT;
        }

        @Override
        public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
            return this.isMouseOverRow(mouseX, mouseY);
        }

        @Override
        public void drawButton(Minecraft mc, int mouseX, int mouseY) {
            if (!this.visible) {
                return;
            }
            int areaTop = GuiVillager.this.guiTop + TRADE_LIST_Y;
            int areaBottom = areaTop + TRADE_LIST_HEIGHT;
            if (this.yPosition + this.height <= areaTop || this.yPosition >= areaBottom) {
                this.field_146123_n = false;
                return;
            }
            boolean hovered = this.isMouseOverRow(mouseX, mouseY);
            this.field_146123_n = hovered;
            MerchantRecipeList recipes = GuiVillager.this.getRecipes();
            if (recipes == null || this.tradeIndex < 0 || this.tradeIndex >= recipes.size()) {
                return;
            }
            MerchantRecipe trade = (MerchantRecipe) recipes.get(this.tradeIndex);
            if (trade == null) {
                return;
            }

            GuiVillager.this.enableTradeScissor(mc);
            drawButtonBackground(mc, this.xPosition, this.yPosition, this.width, this.height, hovered, this.enabled);
            GuiVillager.this.drawTradeContents(mc, this.xPosition, this.yPosition, trade);
            GuiVillager.this.disableTradeScissor();
        }
    }
}
