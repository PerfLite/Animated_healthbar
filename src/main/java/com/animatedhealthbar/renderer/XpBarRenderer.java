package com.animatedhealthbar.renderer;

import com.animatedhealthbar.HudConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

/**
 * Renderer for the rounded glossy Experience (XP) bar.
 */
public class XpBarRenderer {

    private static final int COLOR_LOW    = 0xFF55E655; // 0+  emerald green
    private static final int COLOR_MID    = 0xFF33E6CC; // 15+ aqua teal
    private static final int COLOR_HIGH   = 0xFF4499FF; // 30+ sky blue
    private static final int COLOR_EPIC   = 0xFFAA55FF; // 50+ violet
    private static final int COLOR_LEGEND = 0xFFFFCC33; // 60+ gold

    private static final int XP_BAR_WIDTH = 182;
    private static final int XP_BAR_HEIGHT = 4;

    private static float displayProgress = -1f;
    private static long lastTime = 0;

    public static void render(GuiGraphics graphics, Player player) {
        if (!HudConfig.XP_ENABLED.get()) return;
        if (player instanceof LocalPlayer localPlayer && localPlayer.jumpableVehicle() != null) return;
        Minecraft mc = Minecraft.getInstance();

        float target = Mth.clamp(player.experienceProgress, 0f, 1f);
        if (displayProgress < 0f) displayProgress = target;

        long now = System.currentTimeMillis();
        float delta = Mth.clamp((now - lastTime) / 1000f, 0.016f, 0.1f);
        lastTime = now;

        displayProgress = HudHelper.smoothHealth(displayProgress, target, delta, 4f);
        displayProgress = Mth.clamp(displayProgress, 0f, 1f);

        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        float x = sw / 2f - XP_BAR_WIDTH / 2f;
        float y = sh - 29f;

        int barColor = getLevelColor(player.experienceLevel);

        HudHelper.drawBarBackground(graphics, x, y, XP_BAR_WIDTH, XP_BAR_HEIGHT);
        if (displayProgress > 0f) {
            HudHelper.drawBarFill(graphics, x, y, XP_BAR_WIDTH, XP_BAR_HEIGHT, barColor, displayProgress);
            int filled = Math.round(XP_BAR_WIDTH * displayProgress);
            HudHelper.drawBarDots(graphics, Math.round(x), Math.round(y), filled, XP_BAR_HEIGHT);
        }
    }

    private static int getLevelColor(int level) {
        if (level < 15) {
            return HudHelper.lerpColor(COLOR_LOW, COLOR_MID, level / 15f);
        }
        if (level < 30) {
            return HudHelper.lerpColor(COLOR_MID, COLOR_HIGH, (level - 15) / 15f);
        }
        if (level < 50) {
            return HudHelper.lerpColor(COLOR_HIGH, COLOR_EPIC, (level - 30) / 20f);
        }
        return HudHelper.lerpColor(COLOR_EPIC, COLOR_LEGEND, (level - 50) / 10f);
    }
}
