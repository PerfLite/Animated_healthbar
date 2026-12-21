package com.animatedhealthbar.renderer;

import com.animatedhealthbar.HudConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Renderer for the mount health bar (horse, camel, etc.).
 */
public class MountHealthRenderer {

    private static float displayHealth = -1f;
    private static long lastTime = 0;

    // Mount bar color (warm orange)
    private static final int BAR_COLOR = 0xFFFF9922;

    public static void render(GuiGraphicsExtractor graphics, Player player) {
        Minecraft mc = Minecraft.getInstance();
        if (!HudConfig.MOUNT_ENABLED.get()) return;

        if (!(player.getVehicle() instanceof LivingEntity mount)) return;

        float currentHealth = mount.getHealth();
        float maxHealth     = mount.getMaxHealth();

        if (displayHealth < 0) displayHealth = currentHealth;

        long now   = System.currentTimeMillis();
        float delta = Math.clamp((now - lastTime) / 1000f, 0.016f, 0.1f);
        lastTime = now;

        displayHealth = HudHelper.smoothHealth(displayHealth, currentHealth, delta, 2.5f);
        displayHealth = Math.clamp(displayHealth, 0, maxHealth);

        int barWidth  = HudConfig.BAR_WIDTH.get();
        int barHeight = HudConfig.BAR_HEIGHT.get();

        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        float x, y;
        if (HudHelper.overrideMountX != Integer.MIN_VALUE) {
            x = HudHelper.overrideMountX;
            y = HudHelper.overrideMountY;
        } else {
            x = HudHelper.defaultMountX(sw, barWidth) + HudConfig.MOUNT_X_OFFSET.get();
            y = HudHelper.defaultMountY(sh) + HudConfig.MOUNT_Y_OFFSET.get();
        }

        HudHelper.drawBarBackground(graphics, x, y, barWidth, barHeight);

        float percent = displayHealth / maxHealth;
        HudHelper.drawBarFill(graphics, x, y, barWidth, barHeight, BAR_COLOR, percent);

        int filled = Math.round(barWidth * percent);
        HudHelper.drawBarDots(graphics, (int)x, (int)y, filled, barHeight);

        if (HudConfig.MOUNT_TEXT_ENABLED.get()) {
            renderText(graphics, mc, (int)x, (int)y, barWidth, currentHealth, maxHealth);
        }
    }

    private static void renderText(GuiGraphicsExtractor graphics, Minecraft mc,
                                    int x, int y, int barWidth,
                                    float current, float max) {
        Component left  = HudHelper.hudText(String.valueOf((int) Math.ceil(current)));
        Component right = HudHelper.hudText(String.valueOf((int) max));
        int leftW = mc.font.width(left);
        int rightW = mc.font.width(right);
        int iconSize = 9, gap = 2;
        float s = HudHelper.COMPACT_TEXT_SCALE;
        int totalW = leftW + gap + iconSize + gap + rightW;
        float startX = x + (barWidth - totalW * s) / 2f;
        float textY  = y - mc.font.lineHeight * s - 2f;

        graphics.pose().pushMatrix();
        graphics.pose().translate(startX, textY);
        graphics.pose().scale(s, s);
        graphics.text(mc.font, left, 0, 0, 0xFFFFAA00, true);
        int iconX = leftW + gap;
        graphics.blitSprite(GuiPipeline.TEXTURED, Identifier.withDefaultNamespace("hud/heart/full"),
                iconX, 0, iconSize, iconSize);
        graphics.text(mc.font, right, iconX + iconSize + gap, 0, 0xFFFFAA00, true);
        graphics.pose().popMatrix();
    }

    public static void reset() {
        displayHealth = -1f;
    }
}
