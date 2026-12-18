package com.animatedhealthbar.renderer;

import com.animatedhealthbar.HudConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;

/**
 * Рендерер полоски HP.
 * Использует LDLib2 SDFRectTexture для скруглённых углов.
 * Включает пульсацию при низком здоровье (< 20%).
 */
public class HealthBarRenderer {

    // Цвета заполнения для каждого состояния (ARGB)
    private static final int BAR_COLOR_NORMAL     = 0xFFE03030;
    private static final int BAR_COLOR_POISON     = 0xFF44AA22;
    private static final int BAR_COLOR_WITHER     = 0xFF222222;
    private static final int BAR_COLOR_FREEZE     = 0xFF88DDFF;
    private static final int BAR_COLOR_FIRE       = 0xFFFF6600;
    private static final int BAR_COLOR_REGEN      = 0xFFFF88CC;
    private static final int BAR_COLOR_ABSORPTION = 0xFFFFDD00;

    private static float displayHealth = -1f;

    // Пульсация
    private static float pulsePhase = 0f;
    private static final float PULSE_SPEED = 6f;
    private static final float LOW_HP_THRESHOLD = 0.2f;

    // Плавная смена цвета при смене эффекта
    private static int currentBarColor = BAR_COLOR_NORMAL;
    private static int targetBarColor  = BAR_COLOR_NORMAL;
    private static float colorLerp = 1f;

    public static void render(GuiGraphics graphics, Player player) {
        Minecraft mc = Minecraft.getInstance();
        if (!HudConfig.HP_ENABLED.get()) return;

        int barWidth  = HudConfig.BAR_WIDTH.get();
        int barHeight = HudConfig.BAR_HEIGHT.get();

        float currentHealth = player.getHealth();
        float maxHealth     = player.getMaxHealth();

        if (displayHealth < 0) displayHealth = currentHealth;

        long now   = System.currentTimeMillis();
        float delta = Mth.clamp((now - HudHelper.lastUpdateTime) / 1000f, 0.016f, 0.1f);
        HudHelper.updateAnimation(delta);
        HudHelper.lastUpdateTime = now;

        displayHealth = HudHelper.smoothHealth(displayHealth, currentHealth, delta, 2.5f);
        displayHealth = Mth.clamp(displayHealth, 0, maxHealth);

        float healthPercent = currentHealth / maxHealth;
        if (healthPercent <= LOW_HP_THRESHOLD && healthPercent > 0) {
            pulsePhase += delta * PULSE_SPEED;
            if (pulsePhase > Math.PI * 2) pulsePhase -= (float)(Math.PI * 2);
        } else {
            pulsePhase = 0f;
        }

        // Плавная смена цвета при смене эффекта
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

        // Позиция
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

        // Пульсация: смещение Y
        float pulseOffsetY = 0f;
        if (healthPercent <= LOW_HP_THRESHOLD && healthPercent > 0) {
            float intensity = 1f - (healthPercent / LOW_HP_THRESHOLD);
            pulseOffsetY = (float)Math.sin(pulsePhase) * intensity * 2f;
        }
        float renderY = y + pulseOffsetY;

        // === Рисуем ===

        // 1. Фон с SDF-скруглёнными углами
        HudHelper.drawBarBackground(graphics, x, renderY, barWidth, barHeight);

        // 2. SDF-заполнение (цвет)
        float displayPercent = displayHealth / maxHealth;
        HudHelper.drawBarFill(graphics, x, renderY, barWidth, barHeight, currentBarColor, displayPercent);

        // 3. Бегущие точки поверх заполнения
        int filled = Math.round(barWidth * displayPercent);
        HudHelper.drawBarDots(graphics, (int)x, (int)renderY, filled, barHeight);

        // 4. Красная вспышка при критическом HP
        if (healthPercent <= LOW_HP_THRESHOLD && healthPercent > 0) {
            float flashAlpha = (float)Math.abs(Math.sin(pulsePhase))
                    * 0.35f * (1f - healthPercent / LOW_HP_THRESHOLD);
            HudHelper.drawFlashOverlay(graphics, x, renderY, barWidth, barHeight, flashAlpha);
        }

        // 5. Текст над полоской
        if (HudConfig.HP_TEXT_ENABLED.get()) {
            renderText(graphics, mc, (int)x, (int)renderY, barWidth, currentHealth, maxHealth);
        }
    }

    private static void renderText(GuiGraphics graphics, Minecraft mc,
                                    int x, int y, int barWidth,
                                    float current, float max) {
        String left  = String.valueOf((int)Math.ceil(current));
        String right = String.valueOf((int)max);
        int iconSize = 8, gap = 2;
        float s = HudHelper.COMPACT_TEXT_SCALE;
        int totalW = mc.font.width(left) + gap + iconSize + gap + mc.font.width(right);
        float startX = x + (barWidth - totalW * s) / 2f;
        float textY  = y - mc.font.lineHeight * s - 2f;

        graphics.pose().pushPose();
        graphics.pose().translate(startX, textY, 0);
        graphics.pose().scale(s, s, 1f);
        graphics.drawString(mc.font, Component.literal(left), 0, 0, 0xFFFF6666, true);
        int iconX = mc.font.width(left) + gap;
        graphics.blitSprite(ResourceLocation.withDefaultNamespace("hud/heart/full"),
                iconX, 0, 0, iconSize, iconSize);
        graphics.drawString(mc.font, Component.literal(right), iconX + iconSize + gap, 0, 0xFFFF6666, true);
        graphics.pose().popPose();
    }

    /** Возвращает цвет SDF-заполнения в зависимости от эффекта. */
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
