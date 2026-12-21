package com.animatedhealthbar.renderer;

import com.animatedhealthbar.AnimatedHealthBarFabricClient;
import com.animatedhealthbar.HudConfig;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Items;

import java.io.InputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Shared utilities for all HUD renderers.
 */
public class HudHelper {

    // Running dots animation (shared across all bars)
    private static final int DOT_LOOP_SPAN = 64;
    public static float dotOffset = 0f;
    public static long lastUpdateTime = 0;
    private static long lastDotTickTime = 0L;

    // === Editor position overrides ===
    public static int overrideHpX = Integer.MIN_VALUE, overrideHpY = Integer.MIN_VALUE;
    public static int overrideHungerX = Integer.MIN_VALUE, overrideHungerY = Integer.MIN_VALUE;
    public static int overrideOxygenX = Integer.MIN_VALUE, overrideOxygenY = Integer.MIN_VALUE;
    public static int overrideMountX = Integer.MIN_VALUE, overrideMountY = Integer.MIN_VALUE;
    public static int overrideXpLevelX = Integer.MIN_VALUE, overrideXpLevelY = Integer.MIN_VALUE;

    // === Default bar positions (single source of truth for renderers and editor) ===
    public static int defaultHpX(int screenWidth)                    { return screenWidth / 2 - 91; }
    public static int defaultHpY(int screenHeight)                   { return screenHeight - 39; }
    public static int defaultHungerX(int screenWidth, int barWidth)  { return screenWidth / 2 + 91 - barWidth; }
    public static int defaultHungerY(int screenHeight)               { return screenHeight - 39; }
    public static int defaultOxygenX(int screenWidth, int barWidth)  { return screenWidth / 2 + 91 - barWidth; }
    public static int defaultOxygenY(int screenHeight)               { return screenHeight - 55; }
    public static int defaultMountX(int screenWidth, int barWidth)   { return screenWidth / 2 + 91 - barWidth; }
    public static int defaultMountY(int screenHeight)                { return screenHeight - 39; }
    public static int defaultXpLevelX(int screenWidth)               { return screenWidth / 2; }
    public static int defaultXpLevelY(int screenHeight)              { return screenHeight - 36; }

    public static void clearOverrides() {
        overrideHpX = overrideHpY = Integer.MIN_VALUE;
        overrideHungerX = overrideHungerY = Integer.MIN_VALUE;
        overrideOxygenX = overrideOxygenY = Integer.MIN_VALUE;
        overrideMountX = overrideMountY = Integer.MIN_VALUE;
        overrideXpLevelX = overrideXpLevelY = Integer.MIN_VALUE;
    }

    public static void updateAnimation(float delta) {
        float speed = HudConfig.DOT_SPEED.get();
        if (speed <= 0f) return;
        dotOffset -= delta * speed;
        if (dotOffset < 0) dotOffset += DOT_LOOP_SPAN;
    }

    /**
     * Advances dot animation once per frame based on wall clock,
     * independent of whether the HP bar is enabled.
     */
    public static void tickAnimation() {
        long now = System.currentTimeMillis();
        if (lastDotTickTime == 0L) {
            lastDotTickTime = now;
            return;
        }
        long elapsedMs = now - lastDotTickTime;
        if (elapsedMs < 4L) return;
        lastDotTickTime = now;
        float delta = Mth.clamp(elapsedMs / 1000f, 0.004f, 0.1f);
        updateAnimation(delta);
    }

    public static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(
                AnimatedHealthBarFabricClient.MODID, "textures/gui/" + name + ".png");
    }

    // =========================================================================
    //  Bar drawing (3-slice rounded textures)
    // =========================================================================

    private static final int ROUNDED_BG_PADDING = 1;
    private static final int ROUNDED_MIN_CAP_PX = 2;
    private static final int ROUNDED_MIN_FILL_WIDTH = 2;
    private static final float ROUNDED_CAP_HEIGHT_RATIO = 0.5f;
    private static final float ROUNDED_CAP_UV_HEIGHT_RATIO = 0.5f;

    private static final Map<ResourceLocation, int[]> TEXTURE_SIZE_CACHE = new HashMap<>();
    private static final Set<ResourceLocation> LINEAR_FILTER_ENABLED = new HashSet<>();

    private static void ensureLinearFilter(ResourceLocation tex) {
        if (LINEAR_FILTER_ENABLED.contains(tex)) return;
        AbstractTexture texture = Minecraft.getInstance().getTextureManager().getTexture(tex);
        texture.setFilter(true, false);
        LINEAR_FILTER_ENABLED.add(tex);
    }

    private static int[] getTextureSize(ResourceLocation tex) {
        int[] cached = TEXTURE_SIZE_CACHE.get(tex);
        if (cached != null) return cached;

        Minecraft mc = Minecraft.getInstance();
        try (InputStream stream = mc.getResourceManager().open(tex);
             NativeImage image = NativeImage.read(stream)) {
            int[] size = new int[]{image.getWidth(), image.getHeight()};
            TEXTURE_SIZE_CACHE.put(tex, size);
            return size;
        } catch (Exception ignored) {
            return null;
        }
    }

    public static void clearTextureCache() {
        TEXTURE_SIZE_CACHE.clear();
        LINEAR_FILTER_ENABLED.clear();
    }

    /**
     * Draws a rounded texture using 3-slice (left cap + middle + right cap).
     * Texture and cap sizes are read dynamically to support resource packs.
     */
    private static void blitThreeSlice(GuiGraphics graphics, ResourceLocation tex,
                                       int x, int y, int width, int height) {
        if (width <= 0 || height <= 0) return;
        int[] size = getTextureSize(tex);
        if (size == null || size[0] <= 0 || size[1] <= 0) return;

        ensureLinearFilter(tex);

        int texW = size[0];
        int texH = size[1];
        int capUV = Math.min(texW / 3, Math.max(1, Math.round(texH * ROUNDED_CAP_UV_HEIGHT_RATIO)));
        int midUV = texW - capUV * 2;

        int capW = Math.min(Math.max(ROUNDED_MIN_CAP_PX, Math.round(height * ROUNDED_CAP_HEIGHT_RATIO)), width / 2);
        int midW = width - capW * 2;

        // Left cap
        graphics.blit(tex, x, y, capW, height,
                0f, 0f, capUV, texH, texW, texH);
        // Middle
        if (midW > 0 && midUV > 0) {
            graphics.blit(tex, x + capW, y, midW, height,
                    (float) capUV, 0f, midUV, texH, texW, texH);
        }
        // Right cap
        graphics.blit(tex, x + capW + midW, y, capW, height,
                (float) (texW - capUV), 0f, capUV, texH, texW, texH);
    }

    /**
     * Draws the bar background with rounded corners, dark border, and soft shadow.
     */
    public static void drawBarBackground(GuiGraphics graphics, float x, float y, float width, float height) {
        int ix = Math.round(x) - ROUNDED_BG_PADDING;
        int iy = Math.round(y) - ROUNDED_BG_PADDING;
        int iw = Math.round(width) + ROUNDED_BG_PADDING * 2;
        int ih = Math.round(height) + ROUNDED_BG_PADDING * 2;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        blitThreeSlice(graphics, BAR_BG_ROUNDED, ix, iy, iw, ih);
        RenderSystem.disableBlend();
    }

    public static final float COMPACT_TEXT_SCALE = 0.75f;

    /**
     * Draws a rounded glossy bar fill from left to right,
     * tinting the white texture via shaderColor.
     */
    public static void drawBarFill(GuiGraphics graphics,
                                    float x, float y, float width, float height,
                                    int fillColor, float percent) {
        if (percent <= 0f) return;
        int ix = Math.round(x);
        int iy = Math.round(y);
        int fillW = Math.max(ROUNDED_MIN_FILL_WIDTH, Math.round(width * Mth.clamp(percent, 0f, 1f)));
        int ih = Math.round(height);
        float a = ((fillColor >>> 24) & 0xFF) / 255f;
        float r = ((fillColor >>> 16) & 0xFF) / 255f;
        float g = ((fillColor >>> 8) & 0xFF) / 255f;
        float b = (fillColor & 0xFF) / 255f;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(r, g, b, a);
        blitThreeSlice(graphics, BAR_FILL_ROUNDED, ix, iy, fillW, ih);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        RenderSystem.disableBlend();
    }

    private static final int DOTS_INSET_PX = 2;
    private static final float[][] DOT_PATTERN = {
        // {x offset (0..DOT_LOOP_SPAN), normalized y (0..1), diameter ratio (of height), alpha (0..1)}
        {6f,  0.34f, 0.24f, 0.72f},
        {22f, 0.66f, 0.20f, 0.50f},
        {39f, 0.30f, 0.22f, 0.64f},
        {54f, 0.60f, 0.19f, 0.52f},
    };

    /**
     * Draws smooth circular animated sparkle dots over the bar fill using bilinear-filtered dot_circle.png.
     */
    public static void drawBarDots(GuiGraphics graphics,
                                    int x, int y, int filledWidth, int height) {
        tickAnimation();
        int innerW = filledWidth - DOTS_INSET_PX * 2;
        if (innerW <= 0 || height < 2) return;

        int[] size = getTextureSize(DOT_CIRCLE);
        if (size == null || size[0] <= 0 || size[1] <= 0) return;
        ensureLinearFilter(DOT_CIRCLE);

        int texW = size[0];
        int texH = size[1];
        float minX = x + DOTS_INSET_PX;
        float maxX = minX + innerW;
        float scroll = ((dotOffset % DOT_LOOP_SPAN) + DOT_LOOP_SPAN) % DOT_LOOP_SPAN;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        for (float base = -DOT_LOOP_SPAN; base < innerW + DOT_LOOP_SPAN; base += DOT_LOOP_SPAN) {
            for (float[] dot : DOT_PATTERN) {
                float dSize = Math.max(1.2f, height * dot[2]);
                float dx = minX + base + dot[0] - scroll - dSize / 2f;
                if (dx < minX || dx + dSize > maxX) continue;
                float dy = y + dot[1] * (height - dSize);

                RenderSystem.setShaderColor(1f, 1f, 1f, dot[3]);
                graphics.pose().pushPose();
                graphics.pose().translate(dx, dy, 0f);
                graphics.pose().scale(dSize / texW, dSize / texH, 1f);
                graphics.blit(DOT_CIRCLE, 0, 0, 0f, 0f, texW, texH, texW, texH);
                graphics.pose().popPose();
            }
        }
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        RenderSystem.disableBlend();
    }

    /**
     * Draws a rounded red flash overlay over the bar (critical HP).
     */
    public static void drawFlashOverlay(GuiGraphics graphics,
                                         float x, float y, float width, float height,
                                         float alpha) {
        if (alpha <= 0f) return;
        int ix = Math.round(x);
        int iy = Math.round(y);
        int iw = Math.round(width);
        int ih = Math.round(height);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1f, 0f, 0f, Mth.clamp(alpha, 0f, 1f));
        blitThreeSlice(graphics, BAR_FILL_ROUNDED, ix, iy, iw, ih);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        RenderSystem.disableBlend();
    }

    /**
     * Draws the steak icon using vanilla GuiGraphics.renderItem.
     * size=8 matches the original size.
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
     * Linearly interpolates two ARGB colors.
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
    //  Smoothing
    // =========================================================================

    public static float smoothHealth(float display, float target, float delta, float speed) {
        if (Math.abs(display - target) < 0.01f) return target;
        float t = Mth.clamp(1f - (float) Math.exp(-delta * speed), 0f, 1f);
        return Mth.lerp(t, display, target);
    }

    // =========================================================================
    //  Blit helpers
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

    public static void drawXpDiamond(GuiGraphics graphics, float centerX, float centerY,
                                     float size, int accentColor, float opacity) {
        int[] sizeArr = getTextureSize(XP_DIAMOND_BG);
        if (sizeArr == null || sizeArr[0] <= 0 || sizeArr[1] <= 0) return;
        ensureLinearFilter(XP_DIAMOND_BG);
        ensureLinearFilter(XP_DIAMOND_BORDER);

        int texW = sizeArr[0];
        int texH = sizeArr[1];
        float scale = size / texW;
        float drawX = centerX - size / 2f;
        float drawY = centerY - size / 2f;
        float alpha = Mth.clamp(opacity, 0f, 1f);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        if (alpha > 0.01f) {
            RenderSystem.setShaderColor(1f, 1f, 1f, alpha);
            graphics.pose().pushPose();
            graphics.pose().translate(drawX, drawY, 0f);
            graphics.pose().scale(scale, scale, 1f);
            graphics.blit(XP_DIAMOND_BG, 0, 0, 0f, 0f, texW, texH, texW, texH);
            graphics.pose().popPose();
        }

        if (alpha > 0.01f) {
            float r = ((accentColor >>> 16) & 0xFF) / 255f;
            float g = ((accentColor >>> 8) & 0xFF) / 255f;
            float b = (accentColor & 0xFF) / 255f;
            RenderSystem.setShaderColor(r, g, b, Math.min(1f, alpha * 0.95f + 0.05f));
            graphics.pose().pushPose();
            graphics.pose().translate(drawX, drawY, 0f);
            graphics.pose().scale(scale, scale, 1f);
            graphics.blit(XP_DIAMOND_BORDER, 0, 0, 0f, 0f, texW, texH, texW, texH);
            graphics.pose().popPose();
        }

        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        RenderSystem.disableBlend();
    }

    public static final ResourceLocation HUD_FONT =
            ResourceLocation.fromNamespaceAndPath(AnimatedHealthBarFabricClient.MODID, "hud");

    /** Creates a text component using the bundled bold HUD TTF font. */
    public static MutableComponent hudText(String text) {
        return Component.literal(text).withStyle(Style.EMPTY.withFont(HUD_FONT));
    }

    public static final ResourceLocation BAR_BG_ROUNDED    = texture("bar_bg_rounded");
    public static final ResourceLocation BAR_FILL_ROUNDED  = texture("bar_fill_rounded");
    public static final ResourceLocation DOT_CIRCLE        = texture("dot_circle");
    public static final ResourceLocation XP_DIAMOND_BG     = texture("xp_diamond_bg");
    public static final ResourceLocation XP_DIAMOND_BORDER = texture("xp_diamond_border");
}
