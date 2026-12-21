package com.animatedhealthbar.renderer;

import com.animatedhealthbar.HudConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

public class HungerBarRenderer {

    private static float displayHunger = -1f;
    private static long lastTime = 0;

    // Fill colors (ARGB)
    private static final int COLOR_HUNGRY     = 0xFF884400; // dark orange (no saturation)
    private static final int COLOR_SATIATED   = 0xFFFFCC00; // gold (max saturation)
    private static final int COLOR_EXHAUSTED  = 0xFF553300; // very dark (hunger < 6)

    public static void render(GuiGraphics graphics, Player player) {
        Minecraft mc = Minecraft.getInstance();
        if (!HudConfig.HUNGER_ENABLED.get()) return;

        // Hide hunger while riding a living mount (matches vanilla; editor preview still shows via override)
        if (HudHelper.overrideHungerX == Integer.MIN_VALUE && player.getVehicle() instanceof LivingEntity) {
            return;
        }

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

        // Position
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

        // Fill color — saturation gradient
        int fillColor = getSaturationColor(saturation, currentHunger);

        // === Draw ===

        // 1. Background
        HudHelper.drawBarBackground(graphics, x, y, barWidth, barHeight);

        // 2. Held food restore preview (under current fill)
        if (HudConfig.FOOD_PREVIEW_ENABLED.get() && currentHunger < maxHunger) {
            renderFoodPreview(graphics, player, x, y, barWidth, barHeight, currentHunger, maxHunger, now);
        }

        // 3. Fill with saturation color
        float percent = displayHunger / maxHunger;
        HudHelper.drawBarFill(graphics, x, y, barWidth, barHeight, fillColor, percent);

        // 4. Running dots over fill
        int filled = Math.round(barWidth * percent);
        HudHelper.drawBarDots(graphics, (int)x, (int)y, filled, barHeight);

        // 5. Text
        if (HudConfig.HUNGER_TEXT_ENABLED.get()) {
            renderText(graphics, mc, (int)x, (int)y, barWidth, currentHunger, maxHunger);
        }
    }

    private static void renderFoodPreview(GuiGraphics graphics, Player player,
                                          float x, float y, int barWidth, int barHeight,
                                          float currentHunger, float maxHunger, long now) {
        FoodProperties food = getHeldFood(player);
        if (food == null || food.nutrition() <= 0) return;

        float previewHunger = Math.min(maxHunger, currentHunger + food.nutrition());
        if (previewHunger <= currentHunger) return;

        float pulse = 0.30f + 0.25f * (float) (0.5 + 0.5 * Math.sin(now / 260.0));
        int alpha = Mth.clamp(Math.round(pulse * 255f), 0, 255);
        int previewColor = (alpha << 24) | 0xFFDD44;
        HudHelper.drawBarFill(graphics, x, y, barWidth, barHeight, previewColor, previewHunger / maxHunger);
    }

    private static FoodProperties getHeldFood(Player player) {
        ItemStack main = player.getMainHandItem();
        FoodProperties props = main.get(DataComponents.FOOD);
        if (props != null) return props;
        ItemStack off = player.getOffhandItem();
        return off.get(DataComponents.FOOD);
    }

    private static int getSaturationColor(float saturation, float hunger) {
        // Very low hunger — dark color
        if (hunger < 6f) {
            float t = hunger / 6f;
            return HudHelper.lerpColor(COLOR_EXHAUSTED, COLOR_HUNGRY, t);
        }
        // Otherwise — saturation gradient
        float effectiveSat = Math.min(saturation, hunger);
        float maxSat = Math.max(hunger, 1f);
        float satPercent = Mth.clamp(effectiveSat / maxSat, 0f, 1f);
        return HudHelper.lerpColor(COLOR_HUNGRY, COLOR_SATIATED, satPercent);
    }

    private static void renderText(GuiGraphics graphics, Minecraft mc,
                                    int x, int y, int barWidth,
                                    float currentHunger, float maxHunger) {
        Component left  = HudHelper.hudText(String.valueOf((int) currentHunger));
        Component right = HudHelper.hudText(String.valueOf((int) maxHunger));
        int leftW = mc.font.width(left);
        int rightW = mc.font.width(right);

        int iconSize = 9, gap = 2;
        float s = HudHelper.COMPACT_TEXT_SCALE;
        int totalW = leftW + gap + iconSize + gap + rightW;
        float startX = x + (barWidth - totalW * s) / 2f;
        float textY  = y - mc.font.lineHeight * s - 2f;

        graphics.pose().pushPose();
        graphics.pose().translate(startX, textY, 0);
        graphics.pose().scale(s, s, 1f);
        graphics.drawString(mc.font, left, 0, 0, 0xFFFFAA00, true);
        int iconX = leftW + gap;
        HudHelper.drawSteakIcon(graphics, iconX, 0, iconSize);
        graphics.drawString(mc.font, right, iconX + iconSize + gap, 0, 0xFFFFAA00, true);
        graphics.pose().popPose();
    }
}
