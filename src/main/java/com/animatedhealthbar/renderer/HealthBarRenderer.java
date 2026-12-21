package com.animatedhealthbar.renderer;

import com.animatedhealthbar.HudConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;

/**
 * Renderer for the player HP bar.
 * Includes pulsation when health drops below 20%.
 */
public class HealthBarRenderer {

    // Fill colors for each status effect (ARGB)
    private static final int BAR_COLOR_NORMAL     = 0xFFE03030;
    private static final int BAR_COLOR_POISON     = 0xFF44AA22;
    private static final int BAR_COLOR_WITHER     = 0xFF4B3D5A;
    private static final int BAR_COLOR_FREEZE     = 0xFF88DDFF;
    private static final int BAR_COLOR_FIRE       = 0xFFFF6600;
    private static final int BAR_COLOR_REGEN      = 0xFFFF88CC;
    private static final int BAR_COLOR_ABSORPTION = 0xFFFFDD00;

    private static float displayHealth = -1f;

    // Pulsation
    private static float pulsePhase = 0f;
    private static final float PULSE_SPEED = 6f;
    private static final float LOW_HP_THRESHOLD = 0.2f;

    // Smooth color transition when effect changes
    private static int currentBarColor = BAR_COLOR_NORMAL;
    private static int targetBarColor  = BAR_COLOR_NORMAL;
    private static float colorLerp = 1f;

    public static void render(GuiGraphicsExtractor graphics, Player player) {
        Minecraft mc = Minecraft.getInstance();
        if (!HudConfig.HP_ENABLED.get()) return;

        int barWidth  = HudConfig.BAR_WIDTH.get();
        int barHeight = HudConfig.BAR_HEIGHT.get();

        float currentHealth = player.getHealth();
        float maxHealth     = player.getMaxHealth();

        if (displayHealth < 0) displayHealth = currentHealth;

        long now   = System.currentTimeMillis();
        float delta = Math.clamp((now - HudHelper.lastUpdateTime) / 1000f, 0.016f, 0.1f);
        HudHelper.lastUpdateTime = now;

        displayHealth = HudHelper.smoothHealth(displayHealth, currentHealth, delta, 2.5f);
        displayHealth = Math.clamp(displayHealth, 0, maxHealth);

        float healthPercent = currentHealth / maxHealth;
        if (healthPercent <= LOW_HP_THRESHOLD && healthPercent > 0) {
            pulsePhase += delta * PULSE_SPEED;
            if (pulsePhase > Math.PI * 2) pulsePhase -= (float)(Math.PI * 2);
        } else {
            pulsePhase = 0f;
        }

        // Smooth color transition when effect changes
        int newTarget = getBarColor(player);
        if (newTarget != targetBarColor) {
            targetBarColor = newTarget;
            colorLerp = 0f;
        }
        if (colorLerp < 1f) {
            colorLerp = Math.min(1f, colorLerp + delta * 3f);
            currentBarColor = HudHelper.lerpColor(currentBarColor, targetBarColor, colorLerp);
        } else {
            currentBarColor = targetBarColor;
        }

        // Position
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        float x, y;
        if (HudHelper.overrideHpX != Integer.MIN_VALUE) {
            x = HudHelper.overrideHpX;
            y = HudHelper.overrideHpY;
        } else {
            x = HudHelper.defaultHpX(sw) + HudConfig.HP_X_OFFSET.get();
            y = HudHelper.defaultHpY(sh) + HudConfig.HP_Y_OFFSET.get();
        }

        // Pulsation: Y offset
        float pulseOffsetY = 0f;
        if (healthPercent <= LOW_HP_THRESHOLD && healthPercent > 0) {
            float intensity = 1f - (healthPercent / LOW_HP_THRESHOLD);
            pulseOffsetY = (float)Math.sin(pulsePhase) * intensity * 2f;
        }
        float renderY = y + pulseOffsetY;

        // === Draw ===

        // 1. Rounded background
        HudHelper.drawBarBackground(graphics, x, renderY, barWidth, barHeight);

        // 2. Fill (with Poison/Wither damage forecast)
        float displayPercent = displayHealth / maxHealth;
        float afterDotHp = predictHealthAfterEffects(player, currentHealth);
        if (afterDotHp < currentHealth) {
            float pulse = 0.45f + 0.35f * (float) (0.5 + 0.5 * Math.sin(now / 220.0));
            int alpha = Math.clamp(Math.round(pulse * 255f), 0, 255);
            int riskRgb = player.hasEffect(MobEffects.WITHER) ? 0xAA4466 : 0x227711;
            HudHelper.drawBarFill(graphics, x, renderY, barWidth, barHeight, (alpha << 24) | riskRgb, displayPercent);
            float safePercent = Math.clamp(Math.min(displayHealth, afterDotHp) / maxHealth, 0f, 1f);
            if (safePercent > 0f) {
                HudHelper.drawBarFill(graphics, x, renderY, barWidth, barHeight, currentBarColor, safePercent);
            }
        } else {
            HudHelper.drawBarFill(graphics, x, renderY, barWidth, barHeight, currentBarColor, displayPercent);
        }

        // 3. Running dots over fill
        int filled = Math.round(barWidth * displayPercent);
        HudHelper.drawBarDots(graphics, (int)x, (int)renderY, filled, barHeight);

        // 4. Red flash at critical HP
        if (healthPercent <= LOW_HP_THRESHOLD && healthPercent > 0) {
            float flashAlpha = (float)Math.abs(Math.sin(pulsePhase))
                    * 0.35f * (1f - healthPercent / LOW_HP_THRESHOLD);
            HudHelper.drawFlashOverlay(graphics, x, renderY, barWidth, barHeight, flashAlpha);
        }

        // 5. Text above bar
        if (HudConfig.HP_TEXT_ENABLED.get()) {
            renderText(graphics, mc, (int)x, (int)renderY, barWidth, currentHealth, maxHealth);
        }
    }

    private static void renderText(GuiGraphicsExtractor graphics, Minecraft mc,
                                    int x, int y, int barWidth,
                                    float current, float max) {
        Component left  = HudHelper.hudText(String.valueOf((int)Math.ceil(current)));
        Component right = HudHelper.hudText(String.valueOf((int)max));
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
        graphics.text(mc.font, left, 0, 0, 0xFFFF6666, true);
        int iconX = leftW + gap;
        graphics.blitSprite(GuiPipeline.TEXTURED, Identifier.withDefaultNamespace("hud/heart/full"),
                iconX, 0, iconSize, iconSize);
        graphics.text(mc.font, right, iconX + iconSize + gap, 0, 0xFFFF6666, true);
        graphics.pose().popMatrix();
    }

    /** Predicts remaining health after active Poison and Wither durations complete. */
    private static float predictHealthAfterEffects(Player player, float currentHealth) {
        float predicted = currentHealth;

        MobEffectInstance wither = player.getEffect(MobEffects.WITHER);
        if (wither != null) {
            int interval = Math.max(1, 40 >> wither.getAmplifier());
            int damage = Math.max(0, wither.getDuration() / interval);
            predicted = Math.max(0f, predicted - damage);
        }

        MobEffectInstance poison = player.getEffect(MobEffects.POISON);
        if (poison != null && predicted > 1f) {
            int interval = Math.max(1, 25 >> poison.getAmplifier());
            int damage = Math.max(0, poison.getDuration() / interval);
            predicted = Math.max(1f, predicted - damage);
        }

        return predicted;
    }

    /** Returns the fill color based on active status effects. */
    private static int getBarColor(Player player) {
        if (player.hasEffect(MobEffects.WITHER) || player.getActiveEffectsMap().keySet().stream()
                .anyMatch(e -> e.value().getDescriptionId().contains("wither")))
            return BAR_COLOR_WITHER;
        if (player.hasEffect(MobEffects.POISON))       return BAR_COLOR_POISON;
        if (player.isFullyFrozen())                     return BAR_COLOR_FREEZE;
        if (player.isOnFire())                          return BAR_COLOR_FIRE;
        if (player.hasEffect(MobEffects.REGENERATION))  return BAR_COLOR_REGEN;
        if (player.hasEffect(MobEffects.ABSORPTION))    return BAR_COLOR_ABSORPTION;
        return BAR_COLOR_NORMAL;
    }
}
