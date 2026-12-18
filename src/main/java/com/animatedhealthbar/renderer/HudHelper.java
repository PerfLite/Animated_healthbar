package com.animatedhealthbar.renderer;

import com.animatedhealthbar.animatedhealthbarneo;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Items;

/**
 * Общие утилиты для всех рендереров HUD.
 */
public class HudHelper {

    // Анимация бегущих точек (общая для HP и Hunger)
    public static final int BAR_DOTS_TEXTURE_WIDTH = 160;
    public static final int DOT_LOOP_WIDTH = 80;
    public static float dotOffset = 0f;
    public static long lastUpdateTime = 0;

    // === Override позиции из редактора ===
    public static int overrideHpX = Integer.MIN_VALUE, overrideHpY = Integer.MIN_VALUE;
    public static int overrideHungerX = Integer.MIN_VALUE, overrideHungerY = Integer.MIN_VALUE;
    public static int overrideOxygenX = Integer.MIN_VALUE, overrideOxygenY = Integer.MIN_VALUE;
    public static int overrideMountX = Integer.MIN_VALUE, overrideMountY = Integer.MIN_VALUE;

    // === Базовые позиции полосок (единый источник для рендереров и редактора) ===
    public static int defaultHpX(int screenWidth)                    { return screenWidth / 2 - 91; }
    public static int defaultHpY(int screenHeight)                   { return screenHeight - 39; }
    public static int defaultHungerX(int screenWidth, int barWidth)  { return screenWidth / 2 + 91 - barWidth; }
    public static int defaultHungerY(int screenHeight)               { return screenHeight - 39; }
    public static int defaultOxygenX(int screenWidth, int barWidth)  { return screenWidth / 2 + 91 - barWidth; }
    public static int defaultOxygenY(int screenHeight)               { return screenHeight - 59; }
    public static int defaultMountX(int screenWidth, int barWidth)   { return screenWidth / 2 + 91 - barWidth; }
    public static int defaultMountY(int screenHeight)                { return screenHeight - 49; }

    public static void clearOverrides() {
        overrideHpX = overrideHpY = Integer.MIN_VALUE;
        overrideHungerX = overrideHungerY = Integer.MIN_VALUE;
        overrideOxygenX = overrideOxygenY = Integer.MIN_VALUE;
        overrideMountX = overrideMountY = Integer.MIN_VALUE;
    }

    public static void updateAnimation(float delta) {
        dotOffset -= delta * 8f;
        if (dotOffset < 0) dotOffset += DOT_LOOP_WIDTH;
    }

    public static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(
                animatedhealthbarneo.MODID, "textures/gui/" + name + ".png");
    }

    // =========================================================================
    //  Рисование полосок (ванильный GuiGraphics)
    // =========================================================================

    /**
     * Рисует фон полоски с мягкой внешней тенью и чёткой тёмной рамкой.
     */
    public static void drawBarBackground(GuiGraphics graphics, float x, float y, float width, float height) {
        int ix = Math.round(x);
        int iy = Math.round(y);
        int iw = Math.round(width);
        int ih = Math.round(height);
        // Мягкий внешний контур (без острых углов)
        graphics.fill(ix - 1, iy - 2, ix + iw + 1, iy - 1, 0x33000000);
        graphics.fill(ix - 1, iy + ih + 1, ix + iw + 1, iy + ih + 2, 0x33000000);
        graphics.fill(ix - 2, iy - 1, ix - 1, iy + ih + 1, 0x33000000);
        graphics.fill(ix + iw + 1, iy - 1, ix + iw + 2, iy + ih + 1, 0x33000000);
        // Основная рамка
        graphics.fill(ix - 1, iy - 1, ix + iw + 1, iy + ih + 1, 0xCC181818);
        // Фон внутри полоски
        graphics.fill(ix, iy, ix + iw, iy + ih, 0xAA1E1E1E);
    }

    public static final float COMPACT_TEXT_SCALE = 0.75f;

    /**
     * Рисует заполнение полоски слева направо (HP, голод, кислород, маунт)
     * с верхним бликом и тонкой нижней кромкой.
     */
    public static void drawBarFill(GuiGraphics graphics,
                                    float x, float y, float width, float height,
                                    int fillColor, float percent) {
        if (percent <= 0f) return;
        int ix = Math.round(x);
        int iy = Math.round(y);
        int fillW = Math.max(1, Math.round(width * Mth.clamp(percent, 0f, 1f)));
        int ih = Math.round(height);
        graphics.fill(ix, iy, ix + fillW, iy + ih, fillColor);
        if (ih >= 3) {
            // Верхний глянцевый блик
            graphics.fill(ix, iy, ix + fillW, iy + 1, 0x66FFFFFF);
            // Тонкая светлая кромка снизу
            graphics.fill(ix, iy + ih - 1, ix + fillW, iy + ih, 0x33FFFFFF);
        }
    }

    /**
     * Рисует анимацию бегущих точек поверх заполнения.
     * Использует bar_dots.png — только точки на прозрачном фоне.
     */
    public static void drawBarDots(GuiGraphics graphics,
                                    int x, int y, int filledWidth, int height) {
        if (filledWidth <= 0) return;
        blitPositioned(graphics, BAR_DOTS, x, y,
                (int) dotOffset, 0,
                filledWidth, height,
                BAR_DOTS_TEXTURE_WIDTH, height);
    }

    /**
     * Рисует красную вспышку поверх полоски (критическое HP).
     */
    public static void drawFlashOverlay(GuiGraphics graphics,
                                         float x, float y, float width, float height,
                                         float alpha) {
        if (alpha <= 0f) return;
        int ix = Math.round(x);
        int iy = Math.round(y);
        int iw = Math.round(width);
        int ih = Math.round(height);
        int a = Mth.clamp(Math.round(alpha * 255f), 0, 255);
        graphics.fill(ix, iy, ix + iw, iy + ih, (a << 24) | 0xFF0000);
    }

    /**
     * Рисует иконку стейка через ванильный GuiGraphics.renderItem.
     * size=8 — оригинальный размер.
     */
    public static void drawSteakIcon(GuiGraphics graphics, float x, float y, float size) {
        float scale = size / 16f;
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale(scale, scale, 1f);
        graphics.renderItem(Items.COOKED_BEEF.getDefaultInstance(), 0, 0);
        graphics.pose().popPose();
    }

    /**
     * Линейная интерполяция двух ARGB-цветов.
     */
    public static int lerpColor(int from, int to, float t) {
        float clamped = Mth.clamp(t, 0f, 1f);
        int a = Math.round(Mth.lerp(clamped, (from >>> 24) & 0xFF, (to >>> 24) & 0xFF));
        int r = Math.round(Mth.lerp(clamped, (from >>> 16) & 0xFF, (to >>> 16) & 0xFF));
        int g = Math.round(Mth.lerp(clamped, (from >>> 8) & 0xFF, (to >>> 8) & 0xFF));
        int b = Math.round(Mth.lerp(clamped, from & 0xFF, to & 0xFF));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    // =========================================================================
    //  Сглаживание
    // =========================================================================

    public static float smoothHealth(float display, float target, float delta, float speed) {
        if (Math.abs(display - target) < 0.01f) return target;
        float t = Mth.clamp(1f - (float) Math.exp(-delta * speed), 0f, 1f);
        return Mth.lerp(t, display, target);
    }

    // =========================================================================
    //  Blit-хелперы
    // =========================================================================

    public static void blitPositioned(GuiGraphics graphics,
                                       ResourceLocation texture,
                                       int x, int y,
                                       int textureU, int textureV,
                                       int width, int height,
                                       int textureWidth, int textureHeight) {
        graphics.blit(texture, x, y, 0, (float) textureU, (float) textureV,
                width, height, textureWidth, textureHeight);
    }

    public static void blitSimple(GuiGraphics graphics,
                                   ResourceLocation texture,
                                   int x, int y,
                                   int width, int height,
                                   int textureWidth, int textureHeight) {
        graphics.blit(texture, x, y, 0, 0f, 0f,
                width, height, textureWidth, textureHeight);
    }

    public static final ResourceLocation BAR_DOTS      = texture("bar_dots");   // только точки, прозрачный фон
    public static final ResourceLocation BAR_BG         = texture("bar_bg");
    public static final ResourceLocation BAR_RED        = texture("bar_fill_red");
    public static final ResourceLocation BAR_ORANGE     = texture("bar_fill_orange");
    public static final ResourceLocation BAR_POISON     = texture("bar_fill_poison");
    public static final ResourceLocation BAR_WITHER     = texture("bar_fill_wither");
    public static final ResourceLocation BAR_FREEZE     = texture("bar_fill_freeze");
    public static final ResourceLocation BAR_FIRE       = texture("bar_fill_fire");
    public static final ResourceLocation BAR_REGEN      = texture("bar_fill_regen");
    public static final ResourceLocation BAR_ABSORPTION = texture("bar_fill_absorption");
}
