package com.marrybye.villagertradesbackport.client.gui;

import java.util.Collections;
import java.util.List;
import java.util.function.IntConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.mbui.ui.UiComponent;
import com.marrybye.villagertradesbackport.client.renderer.banner.BannerRenderer;
import com.marrybye.villagertradesbackport.common.banner.BannerPattern;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Scrollable grid of banner patterns on the 26.4 loom screen. */
@SideOnly(Side.CLIENT)
class UiPatternGrid extends UiComponent {

    private static final int COLUMNS = 4;
    private static final int VISIBLE_ROWS = 4;
    private static final int CELL = 14;
    private static final int SCROLLER_GAP = 3;
    private static final int SCROLLER_WIDTH = 12;
    private static final int SCROLLER_HEIGHT = 15;
    private static final int ICON_BACKGROUND = 0xFF474F52;

    private static final ResourceLocation BUTTON = sprite("pattern");
    private static final ResourceLocation BUTTON_HIGHLIGHTED = sprite("pattern_highlighted");
    private static final ResourceLocation BUTTON_SELECTED = sprite("pattern_selected");
    private static final ResourceLocation SCROLLER = sprite("scroller");
    private static final ResourceLocation SCROLLER_DISABLED = sprite("scroller_disabled");

    private List<BannerPattern> patterns = Collections.emptyList();
    private BannerPattern selected;
    private int firstRow;
    private boolean dragging;
    private IntConsumer onSelect;

    UiPatternGrid(IntConsumer onSelect) {
        this.onSelect = onSelect;
        this.width = COLUMNS * CELL + SCROLLER_GAP + SCROLLER_WIDTH;
        this.height = VISIBLE_ROWS * CELL;
    }

    static ResourceLocation sprite(String name) {
        return new ResourceLocation("villagertradesbackport", "textures/gui/sprites/container/loom/" + name + ".png");
    }

    void setPatterns(List<BannerPattern> patterns, BannerPattern selected) {
        this.patterns = patterns;
        this.selected = selected;
        this.firstRow = Math.min(this.firstRow, this.getHiddenRows());
    }

    private int getHiddenRows() {
        return Math.max(0, (this.patterns.size() + COLUMNS - 1) / COLUMNS - VISIBLE_ROWS);
    }

    /** Pattern under the mouse, or null. */
    BannerPattern getHovered(int mouseX, int mouseY) {
        int index = this.getIndexAt(mouseX, mouseY);
        return index >= 0 ? this.patterns.get(index) : null;
    }

    private int getIndexAt(int mouseX, int mouseY) {
        if (!inside(mouseX, mouseY, this.x, this.y, COLUMNS * CELL, this.height)) {
            return -1;
        }
        int index = (this.firstRow + (mouseY - this.y) / CELL) * COLUMNS + (mouseX - this.x) / CELL;
        return index < this.patterns.size() ? index : -1;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        Minecraft mc = Minecraft.getMinecraft();
        int hovered = this.getIndexAt(mouseX, mouseY);
        for (int cell = 0; cell < COLUMNS * VISIBLE_ROWS; ++cell) {
            int index = this.firstRow * COLUMNS + cell;
            if (index >= this.patterns.size()) {
                break;
            }
            BannerPattern pattern = this.patterns.get(index);
            int cellX = this.x + cell % COLUMNS * CELL;
            int cellY = this.y + cell / COLUMNS * CELL;
            drawSprite(
                mc,
                pattern == this.selected ? BUTTON_SELECTED : index == hovered ? BUTTON_HIGHLIGHTED : BUTTON,
                cellX,
                cellY,
                CELL,
                CELL);
            Gui.drawRect(cellX + 4, cellY + 2, cellX + 9, cellY + 12, ICON_BACKGROUND);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            drawFlag(mc, BannerRenderer.getPatternTexture(pattern), cellX + 4, cellY + 2, 5, 10);
        }
        int hidden = this.getHiddenRows();
        int travel = this.height - SCROLLER_HEIGHT;
        int scrollerY = this.y + (hidden > 0 ? travel * this.firstRow / hidden : 0);
        drawSprite(
            mc,
            hidden > 0 ? SCROLLER : SCROLLER_DISABLED,
            this.x + COLUMNS * CELL + SCROLLER_GAP,
            scrollerY,
            SCROLLER_WIDTH,
            SCROLLER_HEIGHT);
    }

    static void drawSprite(Minecraft mc, ResourceLocation texture, int x, int y, int width, int height) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glEnable(GL11.GL_BLEND);
        mc.getTextureManager()
            .bindTexture(texture);
        Gui.func_146110_a(x, y, 0.0F, 0.0F, width, height, width, height);
    }

    /** Draws the front of the flag from a banner texture with the current colour. */
    static void drawFlag(Minecraft mc, ResourceLocation texture, int x, int y, int width, int height) {
        GL11.glEnable(GL11.GL_BLEND);
        mc.getTextureManager()
            .bindTexture(texture);
        Gui.func_152125_a(x, y, 1.0F, 1.0F, 20, 40, width, height, 64.0F, 64.0F);
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (button != 0 || !this.contains(mouseX, mouseY)) {
            return false;
        }
        int index = this.getIndexAt(mouseX, mouseY);
        if (index >= 0) {
            this.onSelect.accept(index);
        } else if (mouseX >= this.x + COLUMNS * CELL + SCROLLER_GAP && this.getHiddenRows() > 0) {
            this.dragging = true;
            this.scrollTo(mouseY);
        }
        return true;
    }

    private void scrollTo(int mouseY) {
        float position = (mouseY - this.y - SCROLLER_HEIGHT / 2.0F) / (this.height - SCROLLER_HEIGHT);
        this.firstRow = Math.round(Math.max(0.0F, Math.min(1.0F, position)) * this.getHiddenRows());
    }

    @Override
    public void mouseDragged(int mouseX, int mouseY, int button, long timeSinceLastClick) {
        if (this.dragging) {
            this.scrollTo(mouseY);
        }
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int button) {
        if (button >= 0) {
            this.dragging = false;
        }
    }

    @Override
    public void mouseScrolled(int delta) {
        this.firstRow = Math.max(0, Math.min(this.getHiddenRows(), this.firstRow - Integer.signum(delta)));
    }
}
