package com.animatedhealthbar.renderer;

import com.animatedhealthbar.HudConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/**
 * Renderer for the draggable rounded-diamond XP level badge.
 */
public class XpLevelRenderer {

    public static void render(GuiGraphicsExtractor graphics, Player player) {
        if (!HudConfig.XP_LEVEL_ENABLED.get()) return;
        Minecraft mc = Minecraft.getInstance();

        boolean inEditor = HudHelper.overrideXpLevelX != Integer.MIN_VALUE;
        int level = player != null ? player.experienceLevel : 0;
        if (level <= 0 && !inEditor) return;

        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        float centerX = inEditor
                ? HudHelper.overrideXpLevelX
                : HudHelper.defaultXpLevelX(sw) + HudConfig.XP_LEVEL_X_OFFSET.get();
        float centerY = inEditor
                ? HudHelper.overrideXpLevelY
                : HudHelper.defaultXpLevelY(sh) + HudConfig.XP_LEVEL_Y_OFFSET.get();

        int diamondSize = HudConfig.XP_LEVEL_SIZE.get();
        int accentColor = XpBarRenderer.getLevelColor(level);
        float opacity = HudConfig.XP_LEVEL_OPACITY.get() / 100f;

        HudHelper.drawXpDiamond(graphics, centerX, centerY, diamondSize, accentColor, opacity);

        String text = String.valueOf(level);
        Component textComp = HudHelper.hudText(text);
        int textW = mc.font.width(textComp);
        float sizeRatio = diamondSize / 20f;
        float baseScale = text.length() >= 3 ? 0.56f : (text.length() == 2 ? 0.70f : 0.78f);
        float scale = baseScale * sizeRatio;
        float drawX = centerX - (textW * scale) / 2f;
        float drawY = centerY - (mc.font.lineHeight * scale) / 2f + 0.5f * sizeRatio;

        graphics.pose().pushMatrix();
        graphics.pose().translate(drawX, drawY);
        graphics.pose().scale(scale, scale);
        graphics.text(mc.font, textComp, 0, 0, accentColor, true);
        graphics.pose().popMatrix();
    }
}
