package com.animatedhealthbar.renderer;

import com.animatedhealthbar.HudConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

public class OxygenBarRenderer {

    private static float displayAir = -1f;
    private static long lastTime = 0;

    private static final Identifier VANILLA_AIR_BUBBLE = Identifier.withDefaultNamespace("hud/air");

    // Oxygen bar color (cyan)
    private static final int BAR_COLOR = 0xFF55EEFF;

    public static void render(GuiGraphicsExtractor graphics, Player player) {
        Minecraft mc = Minecraft.getInstance();
        if (!HudConfig.OXYGEN_ENABLED.get()) return;

        int barWidth  = HudConfig.BAR_WIDTH.get();
        int barHeight = HudConfig.BAR_HEIGHT.get();

        int maxAir     = player.getMaxAirSupply();
        int currentAir = Math.max(0, player.getAirSupply());
        if (currentAir >= maxAir) {
            displayAir = -1f;
            return;
        }

        if (displayAir < 0) displayAir = currentAir;

        long now   = System.currentTimeMillis();
        float delta = Math.clamp((now - lastTime) / 1000f, 0.016f, 0.1f);
        lastTime = now;

        displayAir = HudHelper.smoothHealth(displayAir, currentAir, delta, 3f);
        displayAir = Math.clamp(displayAir, 0, maxAir);

        // Position
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        float x, y;
        if (HudHelper.overrideOxygenX != Integer.MIN_VALUE) {
            x = HudHelper.overrideOxygenX;
            y = HudHelper.overrideOxygenY;
        } else {
            x = HudHelper.defaultOxygenX(sw, barWidth) + HudConfig.OXYGEN_X_OFFSET.get();
            y = HudHelper.defaultOxygenY(sh) + HudConfig.OXYGEN_Y_OFFSET.get();
        }

        HudHelper.drawBarBackground(graphics, x, y, barWidth, barHeight);

        float percent = displayAir / (float) maxAir;
        HudHelper.drawBarFill(graphics, x, y, barWidth, barHeight, BAR_COLOR, percent);

        int filled = Math.round(barWidth * percent);
        HudHelper.drawBarDots(graphics, (int)x, (int)y, filled, barHeight);

        // Text
        if (HudConfig.OXYGEN_TEXT_ENABLED.get()) {
            int bubbles = (int) Math.ceil(displayAir / (maxAir / 10f));
            bubbles = Math.clamp(bubbles, 0, 10);
            Component left  = HudHelper.hudText(String.valueOf(bubbles));
            Component right = HudHelper.hudText("10");
            int leftW = mc.font.width(left);
            int rightW = mc.font.width(right);
            int iconSize = 8, gap = 2;
            float s = HudHelper.COMPACT_TEXT_SCALE;
            int totalW = leftW + gap + iconSize + gap + rightW;
            float startX = x + (barWidth - totalW * s) / 2f;
            float textY  = y - mc.font.lineHeight * s - 2f;

            graphics.pose().pushMatrix();
            graphics.pose().translate(startX, textY);
            graphics.pose().scale(s, s);
            graphics.text(mc.font, left, 0, 0, 0xFF55FFFF, true);
            int iconX = leftW + gap;
            graphics.blitSprite(GuiPipeline.TEXTURED, VANILLA_AIR_BUBBLE, iconX, 0, 7, 7);
            graphics.text(mc.font, right, iconX + iconSize + gap, 0, 0xFF55FFFF, true);
            graphics.pose().popMatrix();
        }
    }
}
