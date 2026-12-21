package com.animatedhealthbar.mixin;

import com.animatedhealthbar.HudConfig;
import com.animatedhealthbar.renderer.ArmorRenderer;
import com.animatedhealthbar.renderer.HealthBarRenderer;
import com.animatedhealthbar.renderer.HungerBarRenderer;
import com.animatedhealthbar.renderer.MountHealthRenderer;
import com.animatedhealthbar.renderer.OxygenBarRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces vanilla HUD bar rendering with Animated Health Bar renderers on Fabric.
 */
@Mixin(Hud.class)
public class GuiMixin {

    @Shadow @Final private Minecraft minecraft;

    @Unique private static boolean animatedhealthbar$armorShifted = false;

    @Unique
    private boolean animatedhealthbar$canRenderCustom() {
        if (minecraft.player == null || minecraft.gui.hud.isHidden() || minecraft.gameMode == null) {
            return false;
        }
        GameType mode = minecraft.gameMode.getPlayerMode();
        return mode != GameType.SPECTATOR && mode != GameType.CREATIVE;
    }

    @Inject(method = "extractPlayerHealth", at = @At("HEAD"), cancellable = true)
    private void animatedhealthbar$extractPlayerHealth(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (!animatedhealthbar$canRenderCustom()) return;

        Player player = minecraft.player;
        if (player == null) return;

        boolean hp = HudConfig.HP_ENABLED.get();
        boolean hunger = HudConfig.HUNGER_ENABLED.get();
        boolean armor = HudConfig.ARMOR_ENABLED.get();
        boolean oxygen = HudConfig.OXYGEN_ENABLED.get();

        // When all four survival bars are managed by our mod, cancel the vanilla method once
        // and render them together cleanly.
        if (hp && hunger && armor && oxygen) {
            HealthBarRenderer.render(graphics, player);
            HungerBarRenderer.render(graphics, player);
            ArmorRenderer.render(graphics, player);
            OxygenBarRenderer.render(graphics, player);
            ci.cancel();
        }
    }

    @Inject(method = "extractHearts", at = @At("HEAD"), cancellable = true)
    private void animatedhealthbar$extractHearts(
            GuiGraphicsExtractor graphics, Player player, int x, int y, int height,
            int offsetHeartIndex, float maxHealth, int currentHealth,
            int displayHealth, int absorptionAmount, boolean renderHighlight,
            CallbackInfo ci) {
        if (!animatedhealthbar$canRenderCustom() || !HudConfig.HP_ENABLED.get()) return;

        HealthBarRenderer.render(graphics, player);
        ci.cancel();
    }

    @Inject(method = "extractArmor", at = @At("HEAD"), cancellable = true)
    private static void animatedhealthbar$extractArmor(
            GuiGraphicsExtractor graphics, Player player, int y, int heartRows,
            int height, int x, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gui.hud.isHidden() || mc.gameMode == null) return;
        GameType mode = mc.gameMode.getPlayerMode();
        if (mode == GameType.SPECTATOR || mode == GameType.CREATIVE) return;
        if (HudConfig.ARMOR_ENABLED.get()) {
            ArmorRenderer.render(graphics, player);
            ci.cancel();
            return;
        }
        // Keep vanilla armor icons above our compact HP numbers when custom armor is disabled
        if (HudConfig.HP_ENABLED.get() && HudConfig.HP_TEXT_ENABLED.get()) {
            graphics.pose().pushMatrix();
            graphics.pose().translate(0f, -8f);
            animatedhealthbar$armorShifted = true;
        }
    }

    @Inject(method = "extractArmor", at = @At("RETURN"))
    private static void animatedhealthbar$extractArmorReturn(
            GuiGraphicsExtractor graphics, Player player, int y, int heartRows,
            int height, int x, CallbackInfo ci) {
        if (animatedhealthbar$armorShifted) {
            graphics.pose().popMatrix();
            animatedhealthbar$armorShifted = false;
        }
    }

    @Inject(method = "extractFood", at = @At("HEAD"), cancellable = true)
    private void animatedhealthbar$extractFood(GuiGraphicsExtractor graphics, Player player, int y, int x, CallbackInfo ci) {
        if (!animatedhealthbar$canRenderCustom() || !HudConfig.HUNGER_ENABLED.get()) return;

        HungerBarRenderer.render(graphics, player);
        ci.cancel();
    }

    @Inject(method = "extractAirBubbles", at = @At("HEAD"), cancellable = true)
    private void animatedhealthbar$extractAirBubbles(GuiGraphicsExtractor graphics, Player player, int vehicleMaxHealth, int y, int x, CallbackInfo ci) {
        if (!animatedhealthbar$canRenderCustom() || !HudConfig.OXYGEN_ENABLED.get()) return;

        OxygenBarRenderer.render(graphics, player);
        ci.cancel();
    }

    @Inject(method = "extractVehicleHealth", at = @At("HEAD"), cancellable = true)
    private void animatedhealthbar$extractVehicleHealth(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (!animatedhealthbar$canRenderCustom() || !HudConfig.MOUNT_ENABLED.get()) return;

        Player player = minecraft.player;
        if (player != null) {
            MountHealthRenderer.render(graphics, player);
        }
        ci.cancel();
    }
}
