package com.animatedhealthbar.renderer;

import com.animatedhealthbar.HudConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;

public class HungerBarRenderer {

    private static float displayHunger = -1f;
    private static long lastTime = 0;

    // Цвета заполнения (ARGB)
    private static final int COLOR_HUNGRY     = 0xFF884400; // тёмно-оранжевый (без насыщения)
    private static final int COLOR_SATIATED   = 0xFFFFCC00; // золотой (макс. насыщение)
    private static final int COLOR_EXHAUSTED  = 0xFF553300; // очень тёмный (голод < 6)

    public static void render(GuiGraphics graphics, Player player) {
        Minecraft mc = Minecraft.getInstance();
        if (!HudConfig.HUNGER_ENABLED.get()) return;

        int barWidth  = HudConfig.BAR_WIDTH.get();
        int barHeight = HudConfig.BAR_HEIGHT.get();

        FoodData foodData     = player.getFoodData();
        float currentHunger   = foodData.getFoodLevel();
        float maxHunger       = 20f;
        float saturation      = foodData.getSaturationLevel();

        if (displayHunger < 0) displayHunger = currentHunger;

        long now   = System.currentTimeMillis();
        float delta = Mth.clamp((now - lastTime) / 1000f, 0.016f, 0.1f);
        lastTime = now;

        displayHunger = HudHelper.smoothHealth(displayHunger, currentHunger, delta, 2.5f);
        displayHunger = Mth.clamp(displayHunger, 0, maxHunger);

        // Позиция
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        float x, y;
        if (HudHelper.overrideHungerX != Integer.MIN_VALUE) {
            x = HudHelper.overrideHungerX;
            y = HudHelper.overrideHungerY;
        } else {
            x = HudHelper.defaultHungerX(sw, barWidth) + HudConfig.HUNGER_X_OFFSET.get();
            y = HudHelper.defaultHungerY(sh) + HudConfig.HUNGER_Y_OFFSET.get();
        }

        // Цвет заполнения — градиент по насыщению
        int fillColor = getSaturationColor(saturation, currentHunger);

        // === Рисуем ===

        // 1. Фон
        HudHelper.drawBarBackground(graphics, x, y, barWidth, barHeight);

        // 2. Заполнение с цветом насыщения
        float percent = displayHunger / maxHunger;
        HudHelper.drawBarFill(graphics, x, y, barWidth, barHeight, fillColor, percent);

        // 3. Бегущие точки поверх заполнения
        int filled = Math.round(barWidth * percent);
        HudHelper.drawBarDots(graphics, (int)x, (int)y, filled, barHeight);

        // 4. Текст
        if (HudConfig.HUNGER_TEXT_ENABLED.get()) {
            renderText(graphics, mc, (int)x, (int)y, barWidth, currentHunger, maxHunger);
        }
    }

    private static int getSaturationColor(float saturation, float hunger) {
        // Если голод очень низкий — тёмный цвет
        if (hunger < 6f) {
            float t = hunger / 6f;
            return HudHelper.lerpColor(COLOR_EXHAUSTED, COLOR_HUNGRY, t);
        }
        // Иначе — градиент по насыщению
        float effectiveSat = Math.min(saturation, hunger);
        float maxSat = Math.max(hunger, 1f);
        float satPercent = Mth.clamp(effectiveSat / maxSat, 0f, 1f);
        return HudHelper.lerpColor(COLOR_HUNGRY, COLOR_SATIATED, satPercent);
    }

    private static void renderText(GuiGraphics graphics, Minecraft mc,
                                    int x, int y, int barWidth,
                                    float currentHunger, float maxHunger) {
        String left  = String.valueOf((int) currentHunger);
        String right = String.valueOf((int) maxHunger);

        int iconSize = 8, gap = 2;
        float s = HudHelper.COMPACT_TEXT_SCALE;
        int totalW = mc.font.width(left) + gap + iconSize + gap + mc.font.width(right);
        float startX = x + (barWidth - totalW * s) / 2f;
        float textY  = y - mc.font.lineHeight * s - 2f;

        graphics.pose().pushPose();
        graphics.pose().translate(startX, textY, 0);
        graphics.pose().scale(s, s, 1f);
        graphics.drawString(mc.font, Component.literal(left), 0, 0, 0xFFFFAA00, true);
        int iconX = mc.font.width(left) + gap;
        HudHelper.drawSteakIcon(graphics, iconX, 0, iconSize);
        graphics.drawString(mc.font, Component.literal(right), iconX + iconSize + gap, 0, 0xFFFFAA00, true);
        graphics.pose().popPose();
    }
}
