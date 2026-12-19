package com.animatedhealthbar.gui;

import com.animatedhealthbar.HudConfig;
import com.animatedhealthbar.renderer.ArmorRenderer;
import com.animatedhealthbar.renderer.HudHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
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

    // Settings
    private boolean hpEnabled, hpTextEnabled;
    private boolean hungerEnabled, hungerTextEnabled;
    private boolean mountEnabled, mountTextEnabled;
    private boolean armorEnabled, armorVertical;
    private boolean toughnessEnabled, toughnessTextEnabled;
    private boolean foodPreviewEnabled, xpEnabled;
    private int barWidth, barHeight;

    // Drag state
    private enum DragTarget { NONE, HP, HUNGER, OXYGEN, MOUNT, ARMOR }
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
            armorVertical     = HudConfig.ARMOR_VERTICAL.get();
            toughnessEnabled  = HudConfig.TOUGHNESS_ENABLED.get();
            toughnessTextEnabled = HudConfig.TOUGHNESS_TEXT_ENABLED.get();
            foodPreviewEnabled = HudConfig.FOOD_PREVIEW_ENABLED.get();
            xpEnabled          = HudConfig.XP_ENABLED.get();
            barWidth          = HudConfig.BAR_WIDTH.get();
            barHeight         = HudConfig.BAR_HEIGHT.get();

            // Compute absolute positions from offsets
            hpX     = HudHelper.defaultHpX(width) + HudConfig.HP_X_OFFSET.get();
            hpY     = HudHelper.defaultHpY(height) + HudConfig.HP_Y_OFFSET.get();
            hungerX = HudHelper.defaultHungerX(width, barWidth) + HudConfig.HUNGER_X_OFFSET.get();
            hungerY = HudHelper.defaultHungerY(height) + HudConfig.HUNGER_Y_OFFSET.get();
            oxygenX = HudHelper.defaultOxygenX(width, barWidth) + HudConfig.OXYGEN_X_OFFSET.get();
            oxygenY = HudHelper.defaultOxygenY(height) + HudConfig.OXYGEN_Y_OFFSET.get();
            mountX  = HudHelper.defaultMountX(width, barWidth) + HudConfig.MOUNT_X_OFFSET.get();
            mountY  = HudHelper.defaultMountY(height) + HudConfig.MOUNT_Y_OFFSET.get();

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

        // Armor toughness, food preview, and XP toggles (second column)
        int panelX2 = panelX + btnW + 6;
        addRenderableWidget(makeToggle("gui.animatedhealthbar.toggle_toughness",      panelX2, sy,          btnW, btnH, () -> toughnessEnabled,     v -> toughnessEnabled = v));
        addRenderableWidget(makeToggle("gui.animatedhealthbar.toggle_toughness_text", panelX2, sy + gap,    btnW, btnH, () -> toughnessTextEnabled, v -> toughnessTextEnabled = v));
        addRenderableWidget(makeToggle("gui.animatedhealthbar.toggle_food_preview",   panelX2, sy + gap * 2, btnW, btnH, () -> foodPreviewEnabled,  v -> foodPreviewEnabled = v));
        addRenderableWidget(makeToggle("gui.animatedhealthbar.toggle_xp",             panelX2, sy + gap * 3, btnW, btnH, () -> xpEnabled,           v -> xpEnabled = v));

        // Bar scale
        int scaleY = sy + gap * 8 + 6;
        addScaleRow("gui.animatedhealthbar.bar_width", panelX, scaleY, btnW,
                () -> barWidth, v -> barWidth = v, HudConfig.MIN_BAR_WIDTH, HudConfig.MAX_BAR_WIDTH, 10);
        addScaleRow("gui.animatedhealthbar.bar_height", panelX, scaleY + gap, btnW,
                () -> barHeight, v -> barHeight = v, HudConfig.MIN_BAR_HEIGHT, HudConfig.MAX_BAR_HEIGHT, 1);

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
    }

    private void addScaleRow(String key, int x, int y, int totalW,
                              java.util.function.Supplier<Integer> getter,
                              java.util.function.Consumer<Integer> setter,
                              int min, int max, int step) {
        int btnSize = 20;
        addRenderableWidget(Button.builder(Component.literal("-"), btn -> {
            int v = Math.max(min, getter.get() - step);
            setter.accept(v);
            clearWidgets(); init();
        }).bounds(x, y, btnSize, 18).build());

        Component label = Component.translatable(key).append(": " + getter.get());
        Button labelBtn = Button.builder(label, btn -> {}).bounds(x + btnSize + 2, y, totalW - btnSize * 2 - 4, 18).build();
        labelBtn.active = false;
        addRenderableWidget(labelBtn);

        addRenderableWidget(Button.builder(Component.literal("+"), btn -> {
            int v = Math.min(max, getter.get() + step);
            setter.accept(v);
            clearWidgets(); init();
        }).bounds(x + totalW - btnSize, y, btnSize, 18).build());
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
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.fill(0, 0, this.width, this.height, 0x88000000);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        // Update overrides every frame (for real-time drag-and-drop)
        updateOverrides();

        graphics.drawCenteredString(font, title, width / 2, 8, 0xFFFFFF);
        graphics.drawCenteredString(font,
                Component.translatable("gui.animatedhealthbar.drag_hint"),
                width / 2, 20, 0xAAAAAA);

        graphics.drawString(font,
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

        super.render(graphics, mouseX, mouseY, delta);
    }

    /**
     * Draws a frame and label around a bar (the bar itself is drawn by its renderer).
     */
    private void drawBarFrame(GuiGraphics graphics, int x, int y, Component label, int frameColor) {
        // Frame
        graphics.fill(x - 2, y - 2, x + barWidth + 2, y + barHeight + 2, frameColor);
        // Label
        graphics.drawString(font, label, x, y - 11, 0xFFFFFFFF);
    }

    private void renderArmorPreview(GuiGraphics graphics) {
        Minecraft mc = Minecraft.getInstance();
        float scale = iconSize / 16f;
        for (int i = 0; i < SLOTS.length; i++) {
            ItemStack stack = mc.player != null ? mc.player.getItemBySlot(SLOTS[i]) : ItemStack.EMPTY;
            if (stack.isEmpty()) stack = PREVIEW[i];
            int ix = armorVertical ? armorX : armorX + i * (iconSize + 2);
            int iy = armorVertical ? armorY + i * (iconSize + 2) : armorY;
            graphics.pose().pushPose();
            graphics.pose().translate(ix, iy, 0);
            graphics.pose().scale(scale, scale, 1f);
            graphics.renderItem(stack, 0, 0);
            graphics.pose().popPose();
        }
        if (toughnessEnabled || toughnessTextEnabled) {
            float previewToughness = mc.player != null
                    ? (float) mc.player.getAttributeValue(Attributes.ARMOR_TOUGHNESS)
                    : 0f;
            if (previewToughness <= 0f) previewToughness = 8f;
            ArmorRenderer.renderToughness(graphics, mc, armorX, armorY, iconSize,
                    armorVertical, previewToughness, toughnessEnabled, toughnessTextEnabled);
        }
    }

    // ===== DRAG AND DROP =====

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        if (btn == 0) {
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
        return super.mouseClicked(mx, my, btn);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int btn) {
        dragging = DragTarget.NONE;
        return super.mouseReleased(mx, my, btn);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy) {
        if (dragging != DragTarget.NONE) {
            int newX = (int)mx - dragOffsetX;
            int newY = (int)my - dragOffsetY;
            switch (dragging) {
                case HP     -> { hpX = newX; hpY = newY; }
                case HUNGER -> { hungerX = newX; hungerY = newY; }
                case OXYGEN -> { oxygenX = newX; oxygenY = newY; }
                case MOUNT  -> { mountX = newX; mountY = newY; }
                case ARMOR  -> { armorX = newX; armorY = newY; armorMoved = true; }
                default -> {}
            }
            return true;
        }
        return super.mouseDragged(mx, my, btn, dx, dy);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (sy > 0 && iconSize < HudConfig.MAX_ARMOR_ICON_SIZE) iconSize += 2;
        if (sy < 0 && iconSize > HudConfig.MIN_ARMOR_ICON_SIZE) iconSize -= 2;
        return true;
    }

    private boolean isOverBar(double mx, double my, int bx, int by) {
        return mx >= bx - 4 && mx <= bx + barWidth + 4 &&
               my >= by - 12 && my <= by + barHeight + 4;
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
        HudConfig.ARMOR_VERTICAL.set(armorVertical);
        HudConfig.TOUGHNESS_ENABLED.set(toughnessEnabled);
        HudConfig.TOUGHNESS_TEXT_ENABLED.set(toughnessTextEnabled);
        HudConfig.FOOD_PREVIEW_ENABLED.set(foodPreviewEnabled);
        HudConfig.XP_ENABLED.set(xpEnabled);
        HudConfig.BAR_WIDTH.set(barWidth);
        HudConfig.BAR_HEIGHT.set(barHeight);

        // Save offsets (absolute position -> offset from default)
        HudConfig.HP_X_OFFSET.set(hpX - HudHelper.defaultHpX(width));
        HudConfig.HP_Y_OFFSET.set(hpY - HudHelper.defaultHpY(height));
        HudConfig.HUNGER_X_OFFSET.set(hungerX - HudHelper.defaultHungerX(width, barWidth));
        HudConfig.HUNGER_Y_OFFSET.set(hungerY - HudHelper.defaultHungerY(height));
        HudConfig.OXYGEN_X_OFFSET.set(oxygenX - HudHelper.defaultOxygenX(width, barWidth));
        HudConfig.OXYGEN_Y_OFFSET.set(oxygenY - HudHelper.defaultOxygenY(height));
        HudConfig.MOUNT_X_OFFSET.set(mountX - HudHelper.defaultMountX(width, barWidth));
        HudConfig.MOUNT_Y_OFFSET.set(mountY - HudHelper.defaultMountY(height));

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
        HudHelper.clearOverrides();
        isEditing = false;
        onClose();
    }

    private void resetToDefault() {
        hpEnabled = hpTextEnabled = hungerEnabled = hungerTextEnabled = armorEnabled = armorVertical = true;
        mountEnabled = mountTextEnabled = toughnessEnabled = toughnessTextEnabled = true;
        foodPreviewEnabled = xpEnabled = true;
        barWidth = HudConfig.DEFAULT_BAR_WIDTH;
        barHeight = HudConfig.DEFAULT_BAR_HEIGHT;
        iconSize = HudConfig.DEFAULT_ARMOR_ICON_SIZE;
        armorMoved = false;

        // Default positions
        hpX     = HudHelper.defaultHpX(width);
        hpY     = HudHelper.defaultHpY(height);
        hungerX = HudHelper.defaultHungerX(width, barWidth);
        hungerY = HudHelper.defaultHungerY(height);
        oxygenX = HudHelper.defaultOxygenX(width, barWidth);
        oxygenY = HudHelper.defaultOxygenY(height);
        mountX  = HudHelper.defaultMountX(width, barWidth);
        mountY  = HudHelper.defaultMountY(height);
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
