package com.animatedhealthbar.renderer;

import com.animatedhealthbar.HudConfig;
import com.animatedhealthbar.animatedhealthbarneo;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;

@EventBusSubscriber(modid = animatedhealthbarneo.MODID, value = Dist.CLIENT)
public class HudEventHandler {

    // Vanilla layers
    private static final ResourceLocation HEALTH         = ResourceLocation.parse("minecraft:player_health");
    private static final ResourceLocation FOOD           = ResourceLocation.parse("minecraft:food_level");
    private static final ResourceLocation ARMOR          = ResourceLocation.parse("minecraft:armor_level");
    private static final ResourceLocation AIR            = ResourceLocation.parse("minecraft:air_level");
    private static final ResourceLocation VEHICLE_HEALTH = ResourceLocation.parse("minecraft:vehicle_health");
    private static final ResourceLocation EXPERIENCE_BAR = ResourceLocation.parse("minecraft:experience_bar");
    private static final ResourceLocation EXPERIENCE_LEVEL = ResourceLocation.parse("minecraft:experience_level");

    // AppleSkin layers
    private static final ResourceLocation APPLESKIN_HEALTH_OFFSET   = ResourceLocation.parse("appleskin:health_offset");
    private static final ResourceLocation APPLESKIN_FOOD_OFFSET     = ResourceLocation.parse("appleskin:food_offset");
    private static final ResourceLocation APPLESKIN_HEALTH_RESTORED = ResourceLocation.parse("appleskin:health_restored");
    private static final ResourceLocation APPLESKIN_HUNGER_RESTORED = ResourceLocation.parse("appleskin:hunger_restored");
    private static final ResourceLocation APPLESKIN_SATURATION      = ResourceLocation.parse("appleskin:saturation_level");
    private static final ResourceLocation APPLESKIN_EXHAUSTION      = ResourceLocation.parse("appleskin:exhaustion_level");

    private static long lastAnimTime = 0;

    @SubscribeEvent
    public static void onRenderGuiLayer(RenderGuiLayerEvent.Pre event) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        if (mc.gameMode == null) return;
        GameType mode = mc.gameMode.getPlayerMode();
        if (mode == GameType.SPECTATOR) return;

        Player player = mc.player;
        var name = event.getName();

        // Hide other bars in Creative
        if (mode == GameType.CREATIVE) return;

        // HP bar
        if (name.equals(HEALTH)) {
            if (HudConfig.HP_ENABLED.get()) {
                event.setCanceled(true);
                HealthBarRenderer.render(event.getGuiGraphics(), player);
            } else {
                // Custom bar disabled — offset vanilla render via PoseStack
                applyVanillaOffset(event.getGuiGraphics(), HudConfig.HP_X_OFFSET.get(), HudConfig.HP_Y_OFFSET.get());
            }
            return;
        }

        if (name.equals(FOOD)) {
            if (HudConfig.HUNGER_ENABLED.get()) {
                event.setCanceled(true);
                HungerBarRenderer.render(event.getGuiGraphics(), player);
            } else {
                applyVanillaOffset(event.getGuiGraphics(), HudConfig.HUNGER_X_OFFSET.get(), HudConfig.HUNGER_Y_OFFSET.get());
            }
            return;
        }

        if (name.equals(ARMOR)) {
            if (HudConfig.ARMOR_ENABLED.get()) {
                event.setCanceled(true);
                ArmorRenderer.render(event.getGuiGraphics(), player);
            } else if (HudConfig.HP_ENABLED.get()) {
                applyVanillaOffset(event.getGuiGraphics(), 0, getVanillaArmorOffsetY());
            }
            return;
        }

        if (name.equals(AIR)) {
            if (HudConfig.OXYGEN_ENABLED.get()) {
                event.setCanceled(true);
                OxygenBarRenderer.render(event.getGuiGraphics(), player);
            } else {
                applyVanillaOffset(event.getGuiGraphics(), HudConfig.OXYGEN_X_OFFSET.get(), HudConfig.OXYGEN_Y_OFFSET.get());
            }
            return;
        }

        // Mount health bar
        if (name.equals(VEHICLE_HEALTH)) {
            if (HudConfig.MOUNT_ENABLED.get()) {
                event.setCanceled(true);
                MountHealthRenderer.render(event.getGuiGraphics(), player);
            } else {
                applyVanillaOffset(event.getGuiGraphics(), HudConfig.MOUNT_X_OFFSET.get(), HudConfig.MOUNT_Y_OFFSET.get());
            }
            return;
        }

        // XP bar (hidden while riding a jumpable mount so the jump meter stays visible)
        if (name.equals(EXPERIENCE_BAR)) {
            if (HudConfig.XP_ENABLED.get() && mc.player.jumpableVehicle() == null) {
                event.setCanceled(true);
                XpBarRenderer.render(event.getGuiGraphics(), player);
            }
            return;
        }

        // XP level diamond badge
        if (name.equals(EXPERIENCE_LEVEL)) {
            if (HudConfig.XP_LEVEL_ENABLED.get()) {
                event.setCanceled(true);
                XpLevelRenderer.render(event.getGuiGraphics(), player);
            }
            return;
        }

        // Cancel all AppleSkin layers
        if (isAppleSkinLayer(name)) {
            event.setCanceled(true);
        }
    }

    /**
     * Offsets vanilla rendering via PoseStack translate.
     * Called in Pre-event so the offset applies to the vanilla layer.
     */
    private static void applyVanillaOffset(GuiGraphics graphics, int offsetX, int offsetY) {
        if (offsetX != 0 || offsetY != 0) {
            graphics.pose().translate(offsetX, offsetY, 0);
        }
    }

    /**
     * Restores PoseStack after vanilla rendering.
     */
    @SubscribeEvent
    public static void onRenderGuiLayerPost(RenderGuiLayerEvent.Post event) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        if (mc.gameMode == null) return;
        GameType mode = mc.gameMode.getPlayerMode();
        if (mode == GameType.CREATIVE || mode == GameType.SPECTATOR) return;

        var name = event.getName();

        // Restore translate only when our bar is disabled and an offset was applied
        if (name.equals(HEALTH) && !HudConfig.HP_ENABLED.get()) {
            restoreVanillaOffset(event.getGuiGraphics(), HudConfig.HP_X_OFFSET.get(), HudConfig.HP_Y_OFFSET.get());
        } else if (name.equals(ARMOR) && !HudConfig.ARMOR_ENABLED.get() && HudConfig.HP_ENABLED.get()) {
            restoreVanillaOffset(event.getGuiGraphics(), 0, getVanillaArmorOffsetY());
        } else if (name.equals(FOOD) && !HudConfig.HUNGER_ENABLED.get()) {
            restoreVanillaOffset(event.getGuiGraphics(), HudConfig.HUNGER_X_OFFSET.get(), HudConfig.HUNGER_Y_OFFSET.get());
        } else if (name.equals(AIR) && !HudConfig.OXYGEN_ENABLED.get()) {
            restoreVanillaOffset(event.getGuiGraphics(), HudConfig.OXYGEN_X_OFFSET.get(), HudConfig.OXYGEN_Y_OFFSET.get());
        } else if (name.equals(VEHICLE_HEALTH) && !HudConfig.MOUNT_ENABLED.get()) {
            restoreVanillaOffset(event.getGuiGraphics(), HudConfig.MOUNT_X_OFFSET.get(), HudConfig.MOUNT_Y_OFFSET.get());
        }
    }

    private static int getVanillaArmorOffsetY() {
        return HudConfig.HP_TEXT_ENABLED.get() ? -18 : -10;
    }

    private static void restoreVanillaOffset(GuiGraphics graphics, int offsetX, int offsetY) {
        if (offsetX != 0 || offsetY != 0) {
            graphics.pose().translate(-offsetX, -offsetY, 0);
        }
    }

    private static boolean isAppleSkinLayer(ResourceLocation name) {
        return name.equals(APPLESKIN_HEALTH_OFFSET) ||
               name.equals(APPLESKIN_FOOD_OFFSET) ||
               name.equals(APPLESKIN_HEALTH_RESTORED) ||
               name.equals(APPLESKIN_HUNGER_RESTORED) ||
               name.equals(APPLESKIN_SATURATION) ||
               name.equals(APPLESKIN_EXHAUSTION);
    }
}
