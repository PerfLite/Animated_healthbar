package com.animatedhealthbar.renderer;

import com.animatedhealthbar.HudConfig;
import com.animatedhealthbar.animatedhealthbarneo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHudLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;

@EventBusSubscriber(modid = animatedhealthbarneo.MODID, value = Dist.CLIENT)
public class HudEventHandler {

    // AppleSkin layers
    private static final Identifier APPLESKIN_HEALTH_OFFSET   = Identifier.parse("appleskin:health_offset");
    private static final Identifier APPLESKIN_FOOD_OFFSET     = Identifier.parse("appleskin:food_offset");
    private static final Identifier APPLESKIN_HEALTH_RESTORED = Identifier.parse("appleskin:health_restored");
    private static final Identifier APPLESKIN_HUNGER_RESTORED = Identifier.parse("appleskin:hunger_restored");
    private static final Identifier APPLESKIN_SATURATION      = Identifier.parse("appleskin:saturation_level");
    private static final Identifier APPLESKIN_EXHAUSTION      = Identifier.parse("appleskin:exhaustion_level");

    @SubscribeEvent
    public static void onRenderHudLayer(RenderHudLayerEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gui.hud.isHidden()) return;
        if (mc.gameMode == null) return;
        GameType mode = mc.gameMode.getPlayerMode();
        if (mode == GameType.SPECTATOR || mode == GameType.CREATIVE) return;

        Player player = mc.player;
        Identifier name = event.getName();

        // HP bar
        if (name.equals(VanillaHudLayers.PLAYER_HEALTH)) {
            if (HudConfig.HP_ENABLED.get()) {
                event.setCanceled(true);
                HealthBarRenderer.render(event.getGuiGraphics(), player);
            } else {
                applyVanillaOffset(event.getGuiGraphics(), HudConfig.HP_X_OFFSET.get(), HudConfig.HP_Y_OFFSET.get());
            }
            return;
        }

        if (name.equals(VanillaHudLayers.FOOD_LEVEL)) {
            if (HudConfig.HUNGER_ENABLED.get()) {
                event.setCanceled(true);
                HungerBarRenderer.render(event.getGuiGraphics(), player);
            } else {
                applyVanillaOffset(event.getGuiGraphics(), HudConfig.HUNGER_X_OFFSET.get(), HudConfig.HUNGER_Y_OFFSET.get());
            }
            return;
        }

        if (name.equals(VanillaHudLayers.ARMOR_LEVEL)) {
            if (HudConfig.ARMOR_ENABLED.get()) {
                event.setCanceled(true);
                ArmorRenderer.render(event.getGuiGraphics(), player);
            } else if (HudConfig.HP_ENABLED.get()) {
                applyVanillaOffset(event.getGuiGraphics(), 0, getVanillaArmorOffsetY());
            }
            return;
        }

        if (name.equals(VanillaHudLayers.AIR_LEVEL)) {
            if (HudConfig.OXYGEN_ENABLED.get()) {
                event.setCanceled(true);
                OxygenBarRenderer.render(event.getGuiGraphics(), player);
            } else {
                applyVanillaOffset(event.getGuiGraphics(), HudConfig.OXYGEN_X_OFFSET.get(), HudConfig.OXYGEN_Y_OFFSET.get());
            }
            return;
        }

        // Mount health bar
        if (name.equals(VanillaHudLayers.VEHICLE_HEALTH)) {
            if (HudConfig.MOUNT_ENABLED.get()) {
                event.setCanceled(true);
                MountHealthRenderer.render(event.getGuiGraphics(), player);
            } else {
                applyVanillaOffset(event.getGuiGraphics(), HudConfig.MOUNT_X_OFFSET.get(), HudConfig.MOUNT_Y_OFFSET.get());
            }
            return;
        }

        // XP bar background (hidden while riding a jumpable mount so the jump meter stays visible)
        if (name.equals(VanillaHudLayers.CONTEXTUAL_INFO_BAR_BACKGROUND)) {
            if (HudConfig.XP_ENABLED.get() && mc.player.jumpableVehicle() == null) {
                event.setCanceled(true);
            }
            return;
        }

        // XP bar
        if (name.equals(VanillaHudLayers.CONTEXTUAL_INFO_BAR)) {
            if (HudConfig.XP_ENABLED.get() && mc.player.jumpableVehicle() == null) {
                event.setCanceled(true);
                XpBarRenderer.render(event.getGuiGraphics(), player);
            }
            return;
        }

        // XP level diamond badge
        if (name.equals(VanillaHudLayers.EXPERIENCE_LEVEL)) {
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

    private static void applyVanillaOffset(GuiGraphicsExtractor graphics, int offsetX, int offsetY) {
        if (offsetX != 0 || offsetY != 0) {
            graphics.pose().translate(offsetX, offsetY);
        }
    }

    @SubscribeEvent
    public static void onRenderHudLayerPost(RenderHudLayerEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gui.hud.isHidden()) return;
        if (mc.gameMode == null) return;
        GameType mode = mc.gameMode.getPlayerMode();
        if (mode == GameType.CREATIVE || mode == GameType.SPECTATOR) return;

        Identifier name = event.getName();

        if (name.equals(VanillaHudLayers.PLAYER_HEALTH) && !HudConfig.HP_ENABLED.get()) {
            restoreVanillaOffset(event.getGuiGraphics(), HudConfig.HP_X_OFFSET.get(), HudConfig.HP_Y_OFFSET.get());
        } else if (name.equals(VanillaHudLayers.ARMOR_LEVEL) && !HudConfig.ARMOR_ENABLED.get() && HudConfig.HP_ENABLED.get()) {
            restoreVanillaOffset(event.getGuiGraphics(), 0, getVanillaArmorOffsetY());
        } else if (name.equals(VanillaHudLayers.FOOD_LEVEL) && !HudConfig.HUNGER_ENABLED.get()) {
            restoreVanillaOffset(event.getGuiGraphics(), HudConfig.HUNGER_X_OFFSET.get(), HudConfig.HUNGER_Y_OFFSET.get());
        } else if (name.equals(VanillaHudLayers.AIR_LEVEL) && !HudConfig.OXYGEN_ENABLED.get()) {
            restoreVanillaOffset(event.getGuiGraphics(), HudConfig.OXYGEN_X_OFFSET.get(), HudConfig.OXYGEN_Y_OFFSET.get());
        } else if (name.equals(VanillaHudLayers.VEHICLE_HEALTH) && !HudConfig.MOUNT_ENABLED.get()) {
            restoreVanillaOffset(event.getGuiGraphics(), HudConfig.MOUNT_X_OFFSET.get(), HudConfig.MOUNT_Y_OFFSET.get());
        }
    }

    private static int getVanillaArmorOffsetY() {
        return HudConfig.HP_TEXT_ENABLED.get() ? -18 : -10;
    }

    private static void restoreVanillaOffset(GuiGraphicsExtractor graphics, int offsetX, int offsetY) {
        if (offsetX != 0 || offsetY != 0) {
            graphics.pose().translate(-offsetX, -offsetY);
        }
    }

    private static boolean isAppleSkinLayer(Identifier name) {
        return name.equals(APPLESKIN_HEALTH_OFFSET) ||
               name.equals(APPLESKIN_FOOD_OFFSET) ||
               name.equals(APPLESKIN_HEALTH_RESTORED) ||
               name.equals(APPLESKIN_HUNGER_RESTORED) ||
               name.equals(APPLESKIN_SATURATION) ||
               name.equals(APPLESKIN_EXHAUSTION);
    }
}
