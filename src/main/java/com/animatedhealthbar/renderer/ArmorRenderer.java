package com.animatedhealthbar.renderer;

import com.animatedhealthbar.HudConfig;
import com.animatedhealthbar.gui.ArmorEditorScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ArmorRenderer {

    // Always top-to-bottom: helmet -> chestplate -> leggings -> boots
    // Vertical: helmet on top, boots on bottom
    // Horizontal: helmet on left, boots on right
    private static final EquipmentSlot[] SLOTS = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST,
        EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    private static final int ARMOR_TEXT_COLOR     = 0xFFD9E2EC;
    private static final int TOUGHNESS_BAR_COLOR  = 0xFF77B5FE;
    private static final int TOUGHNESS_TEXT_COLOR = 0xFFAAD4FF;
    private static final float BASE_MAX_TOUGHNESS = 20f;

    private static float displayToughness = -1f;
    private static long lastTime = 0;

    public static void render(GuiGraphics graphics, Player player) {
        if (!HudConfig.ARMOR_ENABLED.get()) return;
        if (ArmorEditorScreen.isEditing) return;

        int armorValue = player.getArmorValue();
        float toughness = (float) player.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
        boolean hasArmor = armorValue > 0;
        if (!hasArmor && toughness <= 0f) {
            displayToughness = -1f;
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();

        int iconSize = HudConfig.ARMOR_ICON_SIZE.get();
        boolean vertical = HudConfig.ARMOR_VERTICAL.get();
        float scale = iconSize / 16f;

        int startX = getStartX(sw, sh, iconSize);
        int startY = getStartY(sw, sh, iconSize);

        if (hasArmor) {
            for (int i = 0; i < SLOTS.length; i++) {
                ItemStack stack = player.getItemBySlot(SLOTS[i]);
                if (stack.isEmpty()) continue;

                int ax, ay;
                if (vertical) {
                    // Vertical: i=0 (helmet) top, i=3 (boots) bottom
                    ax = startX;
                    ay = startY + i * (iconSize + 2);
                } else {
                    // Horizontal: i=0 (helmet) left, i=3 (boots) right
                    ax = startX + i * (iconSize + 2);
                    ay = startY;
                }

                graphics.pose().pushPose();
                graphics.pose().translate(ax, ay, 0);
                graphics.pose().scale(scale, scale, 1f);
                graphics.renderItem(stack, 0, 0);
                graphics.pose().popPose();
            }
        }

        boolean showArmorText = hasArmor && HudConfig.ARMOR_TEXT_ENABLED.get();
        int toughnessYOffset = 0;
        if (showArmorText) {
            toughnessYOffset = renderArmorValue(graphics, mc, startX, startY, iconSize, vertical, armorValue);
        }

        boolean showBar = HudConfig.TOUGHNESS_ENABLED.get();
        boolean showText = HudConfig.TOUGHNESS_TEXT_ENABLED.get();
        if ((showBar || showText) && toughness > 0f) {
            renderToughness(graphics, mc, startX, startY - toughnessYOffset, iconSize, vertical, toughness, showBar, showText);
        } else {
            displayToughness = -1f;
        }
    }

    public static int renderArmorValue(GuiGraphics graphics, Minecraft mc,
                                       int startX, int startY, int iconSize,
                                       boolean vertical, int armorValue) {
        String text = armorValue <= 20 ? armorValue + "/20" : String.valueOf(armorValue);
        Component textComp = HudHelper.hudText(text);
        float textScale = HudHelper.COMPACT_TEXT_SCALE;
        float scaledW = mc.font.width(textComp) * textScale;
        float scaledH = mc.font.lineHeight * textScale;
        float centerX = vertical
                ? startX + iconSize / 2f
                : startX + (iconSize * 4 + 2 * 3) / 2f;
        float textX = Math.max(2f, centerX - scaledW / 2f);
        float textY = startY - 2f - scaledH;

        graphics.pose().pushPose();
        graphics.pose().translate(textX, textY, 0);
        graphics.pose().scale(textScale, textScale, 1f);
        graphics.drawString(mc.font, textComp, 0, 0, ARMOR_TEXT_COLOR, true);
        graphics.pose().popPose();

        return (int) Math.ceil(scaledH) + 2;
    }

    public static void renderToughness(GuiGraphics graphics, Minecraft mc,
                                       int startX, int startY, int iconSize,
                                       boolean vertical, float toughness,
                                       boolean showBar, boolean showText) {
        if (displayToughness < 0f) displayToughness = toughness;

        long now = System.currentTimeMillis();
        float delta = Mth.clamp((now - lastTime) / 1000f, 0.016f, 0.1f);
        lastTime = now;

        displayToughness = HudHelper.smoothHealth(displayToughness, toughness, delta, 3f);

        int barWidth = vertical ? Math.max(iconSize * 2, 24) : (iconSize * 4 + 2 * 3);
        int barHeight = 3;
        float barX = vertical
                ? Math.max(2f, startX + (iconSize - barWidth) / 2f)
                : startX;
        float barY = startY - barHeight - 3;

        if (showBar) {
            float maxToughness = Math.max(BASE_MAX_TOUGHNESS, toughness);
            float percent = Mth.clamp(displayToughness / maxToughness, 0f, 1f);
            HudHelper.drawBarBackground(graphics, barX, barY, barWidth, barHeight);
            HudHelper.drawBarFill(graphics, barX, barY, barWidth, barHeight, TOUGHNESS_BAR_COLOR, percent);
        }

        if (showText) {
            String text = (toughness % 1f == 0f)
                    ? String.valueOf((int) toughness)
                    : String.format("%.1f", toughness);
            Component textComp = HudHelper.hudText(text);
            float textScale = HudHelper.COMPACT_TEXT_SCALE;
            float scaledW = mc.font.width(textComp) * textScale;
            float scaledH = mc.font.lineHeight * textScale;
            float centerX = vertical
                    ? (showBar ? barX + barWidth / 2f : startX + iconSize / 2f)
                    : barX + barWidth / 2f;
            float textX = centerX - scaledW / 2f;
            float anchorY = showBar ? (barY - 1f) : (startY - 2f);
            float textY = anchorY - scaledH;

            graphics.pose().pushPose();
            graphics.pose().translate(textX, textY, 0);
            graphics.pose().scale(textScale, textScale, 1f);
            graphics.drawString(mc.font, textComp, 0, 0, TOUGHNESS_TEXT_COLOR, true);
            graphics.pose().popPose();
        }
    }

    private static int getStartX(int sw, int sh, int iconSize) {
        return switch (HudConfig.ARMOR_POSITION.get()) {
            case LEFT_OF_HOTBAR -> sw / 2 - 91 - iconSize - 3 + HudConfig.ARMOR_X_OFFSET.get();
            case ABOVE_HP_BAR   -> sw / 2 - 91               + HudConfig.ARMOR_X_OFFSET.get();
            case CUSTOM         -> sw / 2                     + HudConfig.ARMOR_X_OFFSET.get();
        };
    }

    private static int getStartY(int sw, int sh, int iconSize) {
        return switch (HudConfig.ARMOR_POSITION.get()) {
            // startY = top icon
            case LEFT_OF_HOTBAR -> sh - 22 - iconSize * 4 - 2 * 3 + HudConfig.ARMOR_Y_OFFSET.get();
            case ABOVE_HP_BAR   -> sh - 39 - iconSize - 2           + HudConfig.ARMOR_Y_OFFSET.get();
            case CUSTOM         -> sh / 2                            + HudConfig.ARMOR_Y_OFFSET.get();
        };
    }
}
