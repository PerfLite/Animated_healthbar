package com.animatedhealthbar.gui;

import com.animatedhealthbar.HudConfig;
import com.animatedhealthbar.renderer.ArmorRenderer;
import com.animatedhealthbar.renderer.HudHelper;
import com.animatedhealthbar.renderer.XpLevelRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * HUD Editor — real-time drag-and-drop for all HUD elements.
 * Bars are rendered by the actual renderers using HudHelper overrides.
 * Opened with the Home key.
 */
public class ArmorEditorScreen extends Screen {

    public static boolean isEditing = false;

    // Element positions (absolute screen coordinates)
    private int hpX, hpY;
    private int hungerX, hungerY;
    private int oxygenX, oxygenY;
    private int mountX, mountY;
    private int armorX, armorY, iconSize;
    private int xpLevelX, xpLevelY;

    // Settings
    private boolean hpEnabled, hpTextEnabled;
    private boolean hungerEnabled, hungerTextEnabled;
    private boolean mountEnabled, mountTextEnabled;
    private boolean armorEnabled, armorTextEnabled, armorVertical;
    private boolean toughnessEnabled, toughnessTextEnabled;
    private boolean foodPreviewEnabled, xpEnabled, xpLevelEnabled;
    private int barWidth, barHeight, dotSpeed, xpLevelOpacity, xpLevelSize;
    private int origBarWidth, origBarHeight, origDotSpeed, origXpLevelOpacity, origXpLevelSize;

    // Drag state
    private enum DragTarget { NONE, HP, HUNGER, OXYGEN, MOUNT, ARMOR, XP_LEVEL }
    private DragTarget dragging = DragTarget.NONE;
    private int dragOffsetX, dragOffsetY;

    private boolean initialized = false;
    private boolean armorMoved = false;

    private static final EquipmentSlot[] SLOTS = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST,
        EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final ItemStack[] PREVIEW = {
        Items.DIAMOND_HELMET.getDefaultInstance(),
        Items.DIAMOND_CHESTPLATE.getDefaultInstance(),
        Items.DIAMOND_LEGGINGS.getDefaultInstance(),
        Items.DIAMOND_BOOTS.getDefaultInstance()
    };

    public ArmorEditorScreen() {
        super(Component.translatable("gui.animatedhealthbar.hud_editor"));
    }

    @Override
    protected void init() {
        isEditing = true;

        if (!initialized) {
            iconSize          = HudConfig.ARMOR_ICON_SIZE.get();
            hpEnabled         = HudConfig.HP_ENABLED.get();
            hpTextEnabled     = HudConfig.HP_TEXT_ENABLED.get();
            hungerEnabled     = HudConfig.HUNGER_ENABLED.get();
            hungerTextEnabled = HudConfig.HUNGER_TEXT_ENABLED.get();
            mountEnabled      = HudConfig.MOUNT_ENABLED.get();
            mountTextEnabled  = HudConfig.MOUNT_TEXT_ENABLED.get();
            armorEnabled      = HudConfig.ARMOR_ENABLED.get();
            armorTextEnabled  = HudConfig.ARMOR_TEXT_ENABLED.get();
            armorVertical     = HudConfig.ARMOR_VERTICAL.get();
            toughnessEnabled  = HudConfig.TOUGHNESS_ENABLED.get();
            toughnessTextEnabled = HudConfig.TOUGHNESS_TEXT_ENABLED.get();
            foodPreviewEnabled = HudConfig.FOOD_PREVIEW_ENABLED.get();
            xpEnabled          = HudConfig.XP_ENABLED.get();
            xpLevelEnabled     = HudConfig.XP_LEVEL_ENABLED.get();
            barWidth          = HudConfig.BAR_WIDTH.get();
            barHeight         = HudConfig.BAR_HEIGHT.get();
            dotSpeed          = HudConfig.DOT_SPEED.get();
            xpLevelOpacity    = HudConfig.XP_LEVEL_OPACITY.get();
            xpLevelSize       = HudConfig.XP_LEVEL_SIZE.get();
            origBarWidth      = barWidth;
            origBarHeight     = barHeight;
            origDotSpeed      = dotSpeed;
            origXpLevelOpacity = xpLevelOpacity;
            origXpLevelSize   = xpLevelSize;

            // Compute absolute positions from offsets
            hpX      = HudHelper.defaultHpX(width) + HudConfig.HP_X_OFFSET.get();
            hpY      = HudHelper.defaultHpY(height) + HudConfig.HP_Y_OFFSET.get();
            hungerX  = HudHelper.defaultHungerX(width, barWidth) + HudConfig.HUNGER_X_OFFSET.get();
            hungerY  = HudHelper.defaultHungerY(height) + HudConfig.HUNGER_Y_OFFSET.get();
            oxygenX  = HudHelper.defaultOxygenX(width, barWidth) + HudConfig.OXYGEN_X_OFFSET.get();
            oxygenY  = HudHelper.defaultOxygenY(height) + HudConfig.OXYGEN_Y_OFFSET.get();
            mountX   = HudHelper.defaultMountX(width, barWidth) + HudConfig.MOUNT_X_OFFSET.get();
            mountY   = HudHelper.defaultMountY(height) + HudConfig.MOUNT_Y_OFFSET.get();
            xpLevelX = HudHelper.defaultXpLevelX(width) + HudConfig.XP_LEVEL_X_OFFSET.get();
            xpLevelY = HudHelper.defaultXpLevelY(height) + HudConfig.XP_LEVEL_Y_OFFSET.get();

            if (HudConfig.ARMOR_POSITION.get() == HudConfig.ArmorPosition.CUSTOM) {
                armorX = width / 2 + HudConfig.ARMOR_X_OFFSET.get();
                armorY = height / 2 + HudConfig.ARMOR_Y_OFFSET.get();
            } else if (HudConfig.ARMOR_POSITION.get() == HudConfig.ArmorPosition.LEFT_OF_HOTBAR) {
                armorX = width / 2 - 91 - iconSize - 3;
                armorY = height - 22 - iconSize * 4 - 2 * 3;
            } else {
                armorX = width / 2 - 91;
                armorY = height - 39 - iconSize - 2;
            }
            initialized = true;
        }

        // Set override positions for renderers
        updateOverrides();

        int panelX = 8;
        int btnW = 150, btnH = 18, gap = 22, sy = 30;

        // Toggles
        addRenderableWidget(makeToggle("gui.animatedhealthbar.toggle_hp",             panelX, sy,           btnW, btnH, () -> hpEnabled,         v -> hpEnabled = v));
        addRenderableWidget(makeToggle("gui.animatedhealthbar.toggle_hp_text",        panelX, sy + gap,     btnW, btnH, () -> hpTextEnabled,     v -> hpTextEnabled = v));
        addRenderableWidget(makeToggle("gui.animatedhealthbar.toggle_hunger",         panelX, sy + gap * 2, btnW, btnH, () -> hungerEnabled,     v -> hungerEnabled = v));
        addRenderableWidget(makeToggle("gui.animatedhealthbar.toggle_hunger_text",    panelX, sy + gap * 3, btnW, btnH, () -> hungerTextEnabled, v -> hungerTextEnabled = v));
        addRenderableWidget(makeToggle("gui.animatedhealthbar.toggle_mount",          panelX, sy + gap * 4, btnW, btnH, () -> mountEnabled,      v -> mountEnabled = v));
        addRenderableWidget(makeToggle("gui.animatedhealthbar.toggle_mount_text",     panelX, sy + gap * 5, btnW, btnH, () -> mountTextEnabled,  v -> mountTextEnabled = v));
        addRenderableWidget(makeToggle("gui.animatedhealthbar.toggle_armor",          panelX, sy + gap * 6, btnW, btnH, () -> armorEnabled,      v -> armorEnabled = v));
        addRenderableWidget(makeToggle("gui.animatedhealthbar.toggle_armor_vertical", panelX, sy + gap * 7, btnW, btnH, () -> armorVertical,     v -> armorVertical = v));

        // Armor toughness, food preview, XP, and animation controls (second column)
        int panelX2 = panelX + btnW + 6;
        addRenderableWidget(makeToggle("gui.animatedhealthbar.toggle_toughness",      panelX2, sy,           btnW, btnH, () -> toughnessEnabled,     v -> toughnessEnabled = v));
        addRenderableWidget(makeToggle("gui.animatedhealthbar.toggle_toughness_text", panelX2, sy + gap,     btnW, btnH, () -> toughnessTextEnabled, v -> toughnessTextEnabled = v));
        addRenderableWidget(makeToggle("gui.animatedhealthbar.toggle_food_preview",   panelX2, sy + gap * 2, btnW, btnH, () -> foodPreviewEnabled,   v -> foodPreviewEnabled = v));
        addRenderableWidget(makeToggle("gui.animatedhealthbar.toggle_xp",             panelX2, sy + gap * 3, btnW, btnH, () -> xpEnabled,            v -> xpEnabled = v));
        addRenderableWidget(makeToggle("gui.animatedhealthbar.toggle_xp_level",       panelX2, sy + gap * 4, btnW, btnH, () -> xpLevelEnabled,       v -> xpLevelEnabled = v));
        addRenderableWidget(new IntSlider("gui.animatedhealthbar.dot_speed", panelX2, sy + gap * 5, btnW, btnH,
                dotSpeed, HudConfig.MIN_DOT_SPEED, HudConfig.MAX_DOT_SPEED,
                v -> { dotSpeed = v; HudConfig.DOT_SPEED.set(v); }));
        addRenderableWidget(new IntSlider("gui.animatedhealthbar.xp_level_opacity", panelX2, sy + gap * 6, btnW, btnH,
                xpLevelOpacity, HudConfig.MIN_XP_LEVEL_OPACITY, HudConfig.MAX_XP_LEVEL_OPACITY,
                v -> { xpLevelOpacity = v; HudConfig.XP_LEVEL_OPACITY.set(v); }));
        addRenderableWidget(makeToggle("gui.animatedhealthbar.toggle_armor_text",     panelX2, sy + gap * 7, btnW, btnH, () -> armorTextEnabled,     v -> armorTextEnabled = v));

        // Bar scale sliders
        int scaleY = sy + gap * 8 + 6;
        addRenderableWidget(new IntSlider("gui.animatedhealthbar.bar_width", panelX, scaleY, btnW, btnH,
                barWidth, HudConfig.MIN_BAR_WIDTH, HudConfig.MAX_BAR_WIDTH,
                v -> { barWidth = v; HudConfig.BAR_WIDTH.set(v); }));
        addRenderableWidget(new IntSlider("gui.animatedhealthbar.bar_height", panelX, scaleY + gap, btnW, btnH,
                barHeight, HudConfig.MIN_BAR_HEIGHT, HudConfig.MAX_BAR_HEIGHT,
                v -> { barHeight = v; HudConfig.BAR_HEIGHT.set(v); }));

        // Save/Cancel/Reset buttons
        int btnY = scaleY + gap * 2 + 6;
        addRenderableWidget(Button.builder(Component.translatable("gui.animatedhealthbar.save"),   btn -> saveAndClose()).bounds(panelX, btnY,          btnW, btnH).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.animatedhealthbar.cancel"), btn -> cancelAndClose()).bounds(panelX, btnY + gap,  btnW, btnH).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.animatedhealthbar.reset"),  btn -> resetToDefault()).bounds(panelX, btnY + gap*2, btnW, btnH).build());
    }

    /**
     * Updates override positions in HudHelper for real-time rendering.
     */
    private void updateOverrides() {
        HudHelper.overrideHpX = hpX;
        HudHelper.overrideHpY = hpY;
        HudHelper.overrideHungerX = hungerX;
        HudHelper.overrideHungerY = hungerY;
        HudHelper.overrideOxygenX = oxygenX;
        HudHelper.overrideOxygenY = oxygenY;
        HudHelper.overrideMountX = mountX;
        HudHelper.overrideMountY = mountY;
        HudHelper.overrideXpLevelX = xpLevelX;
        HudHelper.overrideXpLevelY = xpLevelY;
    }

    private static final class IntSlider extends AbstractSliderButton {
        private final String labelKey;
        private final int min;
        private final int max;
        private final java.util.function.Consumer<Integer> onChange;
        private int currentValue;

        IntSlider(String labelKey, int x, int y, int width, int height,
                  int initialValue, int min, int max,
                  java.util.function.Consumer<Integer> onChange) {
            super(x, y, width, height, Component.empty(),
                    max > min ? (double) (initialValue - min) / (max - min) : 0.0);
            this.labelKey = labelKey;
            this.min = min;
            this.max = max;
            this.onChange = onChange;
            this.currentValue = initialValue;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable(labelKey).append(": " + currentValue));
        }

        @Override
        protected void applyValue() {
            currentValue = Math.clamp(Math.round(Mth.lerp((float) this.value, min, max)), min, max);
            onChange.accept(currentValue);
        }
    }

    private Button makeToggle(String key, int x, int y, int w, int h,
                               java.util.function.Supplier<Boolean> getter,
                               java.util.function.Consumer<Boolean> setter) {
        return Button.builder(toggleLabel(key, getter.get()), btn -> {
            boolean v = !getter.get();
            setter.accept(v);
            btn.setMessage(toggleLabel(key, v));
        }).bounds(x, y, w, h).build();
    }

    private Component toggleLabel(String key, boolean on) {
        String stateKey = on ? "gui.animatedhealthbar.state_on" : "gui.animatedhealthbar.state_off";
        return Component.translatable(stateKey)
                .append(" ")
                .append(Component.translatable(key));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics) {
        guiGraphics.fill(0, 0, this.width, this.height, 0x88000000);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        // Update overrides every frame (for real-time drag-and-drop)
        updateOverrides();

        graphics.centeredText(font, title, width / 2, 8, 0xFFFFFF);
        graphics.centeredText(font,
                Component.translatable("gui.animatedhealthbar.drag_hint"),
                width / 2, 20, 0xAAAAAA);

        graphics.text(font,
                Component.translatable("gui.animatedhealthbar.toggles_header"),
                10, 20, 0xFFFFAA);

        // Draw frames around bars (drag handles hint)
        if (hpEnabled) {
            drawBarFrame(graphics, hpX, hpY, Component.translatable("gui.animatedhealthbar.label_hp"), 0x66FF4444);
        }
        if (hungerEnabled) {
            drawBarFrame(graphics, hungerX, hungerY, Component.translatable("gui.animatedhealthbar.label_food"), 0x66FFAA00);
        }
        drawBarFrame(graphics, oxygenX, oxygenY, Component.translatable("gui.animatedhealthbar.label_oxygen"), 0x6655FFFF);
        if (mountEnabled) {
            drawBarFrame(graphics, mountX, mountY, Component.translatable("gui.animatedhealthbar.label_mount"), 0x66FFAA00);
        }
        if (xpLevelEnabled) {
            int half = xpLevelSize / 2;
            graphics.fill(xpLevelX - half - 2, xpLevelY - half - 2, xpLevelX + half + 2, xpLevelY + half + 2, 0x4455FF88);
            XpLevelRenderer.render(graphics, Minecraft.getInstance().player);
        }

        // Armor preview
        if (armorEnabled) {
            renderArmorPreview(graphics);
            int total = 4 * (iconSize + 2);
            if (armorVertical) {
                graphics.fill(armorX - 2, armorY - 2, armorX + iconSize + 2, armorY + total + 2, 0x44FFFFFF);
            } else {
                graphics.fill(armorX - 2, armorY - 2, armorX + total + 2, armorY + iconSize + 2, 0x44FFFFFF);
            }
        }

        super.extractRenderState(graphics);
    }

    /**
     * Draws a frame and label around a bar (the bar itself is drawn by its renderer).
     */
    private void drawBarFrame(GuiGraphicsExtractor graphics, int x, int y, Component label, int frameColor) {
        // Frame
        graphics.fill(x - 2, y - 2, x + barWidth + 2, y + barHeight + 2, frameColor);
        // Label
        graphics.text(font, label, x, y - 11, 0xFFFFFFFF);
    }

    private void renderArmorPreview(GuiGraphicsExtractor graphics) {
        Minecraft mc = Minecraft.getInstance();
        float scale = iconSize / 16f;
        for (int i = 0; i < SLOTS.length; i++) {
            ItemStack stack = mc.player != null ? mc.player.getItemBySlot(SLOTS[i]) : ItemStack.EMPTY;
            if (stack.isEmpty()) stack = PREVIEW[i];
            int ix = armorVertical ? armorX : armorX + i * (iconSize + 2);
            int iy = armorVertical ? armorY + i * (iconSize + 2) : armorY;
            graphics.pose().pushMatrix();
            graphics.pose().translate(ix, iy);
            graphics.pose().scale(scale, scale);
            graphics.item(stack, 0, 0);
            graphics.pose().popMatrix();
        }
        int toughnessYOffset = 0;
        if (armorTextEnabled) {
            int previewArmor = mc.player != null ? mc.player.getArmorValue() : 0;
            if (previewArmor <= 0) previewArmor = 20;
            toughnessYOffset = ArmorRenderer.renderArmorValue(graphics, mc, armorX, armorY, iconSize,
                    armorVertical, previewArmor);
        }
        if (toughnessEnabled || toughnessTextEnabled) {
            float previewToughness = mc.player != null
                    ? (float) mc.player.getAttributeValue(Attributes.ARMOR_TOUGHNESS)
                    : 0f;
            if (previewToughness <= 0f) previewToughness = 8f;
            ArmorRenderer.renderToughness(graphics, mc, armorX, armorY - toughnessYOffset, iconSize,
                    armorVertical, previewToughness, toughnessEnabled, toughnessTextEnabled);
        }
    }

    // ===== DRAG AND DROP =====

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
        double mx = event.x();
        double my = event.y();
        if (event.isLeftMouse()) {
            if (xpLevelEnabled && isOverXpLevel(mx, my)) {
                dragging = DragTarget.XP_LEVEL;
                dragOffsetX = (int)mx - xpLevelX;
                dragOffsetY = (int)my - xpLevelY;
                return true;
            }
            if (armorEnabled && isOverArmor(mx, my)) {
                dragging = DragTarget.ARMOR;
                dragOffsetX = (int)mx - armorX;
                dragOffsetY = (int)my - armorY;
                return true;
            }
            if (mountEnabled && isOverBar(mx, my, mountX, mountY)) {
                dragging = DragTarget.MOUNT;
                dragOffsetX = (int)mx - mountX;
                dragOffsetY = (int)my - mountY;
                return true;
            }
            if (isOverBar(mx, my, oxygenX, oxygenY)) {
                dragging = DragTarget.OXYGEN;
                dragOffsetX = (int)mx - oxygenX;
                dragOffsetY = (int)my - oxygenY;
                return true;
            }
            if (hungerEnabled && isOverBar(mx, my, hungerX, hungerY)) {
                dragging = DragTarget.HUNGER;
                dragOffsetX = (int)mx - hungerX;
                dragOffsetY = (int)my - hungerY;
                return true;
            }
            if (hpEnabled && isOverBar(mx, my, hpX, hpY)) {
                dragging = DragTarget.HP;
                dragOffsetX = (int)mx - hpX;
                dragOffsetY = (int)my - hpY;
                return true;
            }
        }
        return super.mouseClicked(event, isDoubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = DragTarget.NONE;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging != DragTarget.NONE) {
            double mx = event.x();
            double my = event.y();
            int newX = (int)mx - dragOffsetX;
            int newY = (int)my - dragOffsetY;
            switch (dragging) {
                case HP     -> { hpX = newX; hpY = newY; }
                case HUNGER -> { hungerX = newX; hungerY = newY; }
                case OXYGEN -> { oxygenX = newX; oxygenY = newY; }
                case MOUNT  -> { mountX = newX; mountY = newY; }
                case ARMOR    -> { armorX = newX; armorY = newY; armorMoved = true; }
                case XP_LEVEL -> { xpLevelX = newX; xpLevelY = newY; }
                default -> {}
            }
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (xpLevelEnabled && isOverXpLevel(mx, my)) {
            if (sy > 0 && xpLevelSize < HudConfig.MAX_XP_LEVEL_SIZE) xpLevelSize += 1;
            if (sy < 0 && xpLevelSize > HudConfig.MIN_XP_LEVEL_SIZE) xpLevelSize -= 1;
            HudConfig.XP_LEVEL_SIZE.set(xpLevelSize);
            return true;
        }
        if (armorEnabled && isOverArmor(mx, my)) {
            if (sy > 0 && iconSize < HudConfig.MAX_ARMOR_ICON_SIZE) iconSize += 2;
            if (sy < 0 && iconSize > HudConfig.MIN_ARMOR_ICON_SIZE) iconSize -= 2;
            return true;
        }
        return super.mouseScrolled(mx, my, sx, sy);
    }

    private boolean isOverBar(double mx, double my, int bx, int by) {
        return mx >= bx - 4 && mx <= bx + barWidth + 4 &&
               my >= by - 12 && my <= by + barHeight + 4;
    }

    private boolean isOverXpLevel(double mx, double my) {
        int half = xpLevelSize / 2 + 3;
        return mx >= xpLevelX - half && mx <= xpLevelX + half &&
               my >= xpLevelY - half && my <= xpLevelY + half;
    }

    private boolean isOverArmor(double mx, double my) {
        int total = 4 * (iconSize + 2);
        if (armorVertical)
            return mx >= armorX - 4 && mx <= armorX + iconSize + 4 && my >= armorY - 4 && my <= armorY + total + 4;
        else
            return mx >= armorX - 4 && mx <= armorX + total + 4 && my >= armorY - 4 && my <= armorY + iconSize + 4;
    }

    // ===== SAVE / CANCEL / RESET =====

    private void saveAndClose() {
        HudConfig.HP_ENABLED.set(hpEnabled);
        HudConfig.HP_TEXT_ENABLED.set(hpTextEnabled);
        HudConfig.HUNGER_ENABLED.set(hungerEnabled);
        HudConfig.HUNGER_TEXT_ENABLED.set(hungerTextEnabled);
        HudConfig.MOUNT_ENABLED.set(mountEnabled);
        HudConfig.MOUNT_TEXT_ENABLED.set(mountTextEnabled);
        HudConfig.ARMOR_ENABLED.set(armorEnabled);
        HudConfig.ARMOR_TEXT_ENABLED.set(armorTextEnabled);
        HudConfig.ARMOR_VERTICAL.set(armorVertical);
        HudConfig.TOUGHNESS_ENABLED.set(toughnessEnabled);
        HudConfig.TOUGHNESS_TEXT_ENABLED.set(toughnessTextEnabled);
        HudConfig.FOOD_PREVIEW_ENABLED.set(foodPreviewEnabled);
        HudConfig.XP_ENABLED.set(xpEnabled);
        HudConfig.XP_LEVEL_ENABLED.set(xpLevelEnabled);
        HudConfig.BAR_WIDTH.set(barWidth);
        HudConfig.BAR_HEIGHT.set(barHeight);
        HudConfig.DOT_SPEED.set(dotSpeed);
        HudConfig.XP_LEVEL_OPACITY.set(xpLevelOpacity);
        HudConfig.XP_LEVEL_SIZE.set(xpLevelSize);

        // Save offsets (absolute position -> offset from default)
        HudConfig.HP_X_OFFSET.set(hpX - HudHelper.defaultHpX(width));
        HudConfig.HP_Y_OFFSET.set(hpY - HudHelper.defaultHpY(height));
        HudConfig.HUNGER_X_OFFSET.set(hungerX - HudHelper.defaultHungerX(width, barWidth));
        HudConfig.HUNGER_Y_OFFSET.set(hungerY - HudHelper.defaultHungerY(height));
        HudConfig.OXYGEN_X_OFFSET.set(oxygenX - HudHelper.defaultOxygenX(width, barWidth));
        HudConfig.OXYGEN_Y_OFFSET.set(oxygenY - HudHelper.defaultOxygenY(height));
        HudConfig.MOUNT_X_OFFSET.set(mountX - HudHelper.defaultMountX(width, barWidth));
        HudConfig.MOUNT_Y_OFFSET.set(mountY - HudHelper.defaultMountY(height));
        HudConfig.XP_LEVEL_X_OFFSET.set(xpLevelX - HudHelper.defaultXpLevelX(width));
        HudConfig.XP_LEVEL_Y_OFFSET.set(xpLevelY - HudHelper.defaultXpLevelY(height));

        HudConfig.ARMOR_ICON_SIZE.set(iconSize);
        if (armorMoved) {
            HudConfig.ARMOR_X_OFFSET.set(armorX - width / 2);
            HudConfig.ARMOR_Y_OFFSET.set(armorY - height / 2);
            HudConfig.ARMOR_POSITION.set(HudConfig.ArmorPosition.CUSTOM);
        }

        HudConfig.SPEC.save();
        HudHelper.clearOverrides();
        isEditing = false;
        onClose();
    }

    private void cancelAndClose() {
        HudConfig.BAR_WIDTH.set(origBarWidth);
        HudConfig.BAR_HEIGHT.set(origBarHeight);
        HudConfig.DOT_SPEED.set(origDotSpeed);
        HudConfig.XP_LEVEL_OPACITY.set(origXpLevelOpacity);
        HudConfig.XP_LEVEL_SIZE.set(origXpLevelSize);
        HudHelper.clearOverrides();
        isEditing = false;
        onClose();
    }

    private void resetToDefault() {
        hpEnabled = hpTextEnabled = hungerEnabled = hungerTextEnabled = armorEnabled = armorTextEnabled = armorVertical = true;
        mountEnabled = mountTextEnabled = true;
        toughnessEnabled = toughnessTextEnabled = false;
        foodPreviewEnabled = xpEnabled = xpLevelEnabled = true;
        barWidth = HudConfig.DEFAULT_BAR_WIDTH;
        barHeight = HudConfig.DEFAULT_BAR_HEIGHT;
        dotSpeed = HudConfig.DEFAULT_DOT_SPEED;
        xpLevelOpacity = HudConfig.DEFAULT_XP_LEVEL_OPACITY;
        xpLevelSize = HudConfig.DEFAULT_XP_LEVEL_SIZE;
        HudConfig.BAR_WIDTH.set(barWidth);
        HudConfig.BAR_HEIGHT.set(barHeight);
        HudConfig.DOT_SPEED.set(dotSpeed);
        HudConfig.XP_LEVEL_OPACITY.set(xpLevelOpacity);
        HudConfig.XP_LEVEL_SIZE.set(xpLevelSize);
        iconSize = HudConfig.DEFAULT_ARMOR_ICON_SIZE;
        armorMoved = false;

        // Default positions
        hpX      = HudHelper.defaultHpX(width);
        hpY      = HudHelper.defaultHpY(height);
        hungerX  = HudHelper.defaultHungerX(width, barWidth);
        hungerY  = HudHelper.defaultHungerY(height);
        oxygenX  = HudHelper.defaultOxygenX(width, barWidth);
        oxygenY  = HudHelper.defaultOxygenY(height);
        mountX   = HudHelper.defaultMountX(width, barWidth);
        mountY   = HudHelper.defaultMountY(height);
        xpLevelX = HudHelper.defaultXpLevelX(width);
        xpLevelY = HudHelper.defaultXpLevelY(height);
        armorX  = width / 2 - 91 - iconSize - 3;
        armorY  = height - 22 - iconSize * 4 - 2 * 3;
        HudConfig.ARMOR_POSITION.set(HudConfig.ArmorPosition.LEFT_OF_HOTBAR);
        HudConfig.ARMOR_X_OFFSET.set(0);
        HudConfig.ARMOR_Y_OFFSET.set(0);

        clearWidgets(); init();
    }

    @Override
    public void onClose() {
        HudHelper.clearOverrides();
        isEditing = false;
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
