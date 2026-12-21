package com.marrybye.villagertradesbackport.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.util.StatCollector;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import com.marrybye.mbui.ui.UiPanel;
import com.marrybye.mbui.ui.UiText;
import com.marrybye.villagertradesbackport.client.ClientRaidState;
import com.marrybye.villagertradesbackport.common.raid.Raid;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class GuiRaidBarOverlay {

    private static final int BAR_WIDTH = 182;
    private static final int BAR_HEIGHT = 5;
    private static final int BACKGROUND = 0x80000000;
    private static final int BACKGROUND_BORDER = 0xFF000000;
    private static final int FILL = 0xFFB31B1B;

    private final UiPanel background = new UiPanel();
    private final UiPanel fill = new UiPanel();
    private final UiText title = new UiText("").setColor(0xFFFFFFFF)
        .setShadow(true);

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL || !ClientRaidState.visible) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.thePlayer == null || mc.gameSettings == null) {
            return;
        }
        int screenWidth = event.resolution.getScaledWidth();
        int barX = (screenWidth - BAR_WIDTH) / 2;
        int barY = 16;

        String text;
        float progress;
        if (ClientRaidState.status == Raid.Status.VICTORY.ordinal()) {
            text = StatCollector.translateToLocal("raid.villagertradesbackport.victory");
            progress = 0.0F;
        } else if (ClientRaidState.status == Raid.Status.LOSS.ordinal()) {
            text = StatCollector.translateToLocal("raid.villagertradesbackport.defeat");
            progress = 0.0F;
        } else if (ClientRaidState.remainingRaiders > 0) {
            text = StatCollector.translateToLocalFormatted(
                "raid.villagertradesbackport.wave_remaining",
                Math.max(1, ClientRaidState.currentWave),
                Math.max(1, ClientRaidState.totalWaves),
                ClientRaidState.remainingRaiders);
            float total = Math.max(1.0F, ClientRaidState.waveTotal);
            progress = Math.max(0.0F, Math.min(1.0F, ClientRaidState.remainingRaiders / total));
        } else {
            int nextWave = Math.min(Math.max(1, ClientRaidState.totalWaves), ClientRaidState.currentWave + 1);
            text = StatCollector.translateToLocalFormatted(
                "raid.villagertradesbackport.preparing",
                nextWave,
                Math.max(1, ClientRaidState.totalWaves));
            progress = Math.max(0.0F, Math.min(1.0F, (300 - ClientRaidState.cooldownTicks) / 300.0F));
        }

        int textWidth = mc.fontRenderer.getStringWidth(text);
        this.title.setText(text);
        this.title.x = (screenWidth - textWidth) / 2;
        this.title.y = 4;
        this.title.render(event.mouseX, event.mouseY);

        this.background.x = barX;
        this.background.y = barY;
        this.background.width = BAR_WIDTH;
        this.background.height = BAR_HEIGHT;
        this.background.setFill(BACKGROUND);
        this.background.setBorder(BACKGROUND_BORDER);
        this.background.setPadding(0);
        this.background.setClip(false);
        this.background.render(event.mouseX, event.mouseY);

        int fillWidth = (int) (BAR_WIDTH * progress);
        if (fillWidth > 0) {
            this.fill.x = barX;
            this.fill.y = barY;
            this.fill.width = fillWidth;
            this.fill.height = BAR_HEIGHT;
            this.fill.setFill(FILL);
            this.fill.setBorder(FILL);
            this.fill.setPadding(0);
            this.fill.setClip(false);
            this.fill.render(event.mouseX, event.mouseY);
        }
    }
}
