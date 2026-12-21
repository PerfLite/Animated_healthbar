package com.animatedhealthbar.mixin;

import com.animatedhealthbar.HudConfig;
import com.animatedhealthbar.renderer.ArmorRenderer;
import com.animatedhealthbar.renderer.HealthBarRenderer;
import com.animatedhealthbar.renderer.HudHelper;
import com.animatedhealthbar.renderer.HungerBarRenderer;
import com.animatedhealthbar.renderer.MountHealthRenderer;
import com.animatedhealthbar.renderer.OxygenBarRenderer;
import com.animatedhealthbar.renderer.XpBarRenderer;
import com.animatedhealthbar.renderer.XpLevelRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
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
@Mixin(Gui.class)
public class GuiMixin {

    @Shadow @Final private Minecraft minecraft;

    @Unique private static long animatedhealthbar$lastAnimTime = 0L;

    @Unique
    private boolean animatedhealthbar$canRenderCustom() {
        if (minecraft.player == null || minecraft.options.hideGui || minecraft.gameMode == null) {
            return false;
        }
        GameType mode = minecraft.gameMode.getPlayerMode();
        return mode != GameType.SPECTATOR && mode != GameType.CREATIVE;
    }

    @Inject(method = "renderPlayerHealth", at = @At("HEAD"), cancellable = true)
    private void animatedhealthbar$renderPlayerHealth(GuiGraphics graphics, CallbackInfo ci) {
        if (!animatedhealthbar$canRenderCustom()) return;

        Player player = minecraft.player;
        if (player == null) return;

        boolean hp = HudConfig.HP_ENABLED.get();
        boolean hunger = HudConfig.HUNGER_ENABLED.get();
        boolean armor = HudConfig.ARMOR_ENABLED.get();
        boolean oxygen = HudConfig.OXYGEN_ENABLED.get();

        // When all four survival bars are managed by our mod, cancel the vanilla method once
        // and render them together cleanly (including the inline vanilla air bubbles).
        if (hp && hunger && armor && oxygen) {
            HealthBarRenderer.render(graphics, player);
            HungerBarRenderer.render(graphics, player);
            ArmorRenderer.render(graphics, player);
            OxygenBarRenderer.render(graphics, player);
            ci.cancel();
        }
    }

    @Inject(method = "renderHearts", at = @At("HEAD"), cancellable = true)
    private void animatedhealthbar$renderHearts(
            GuiGraphics graphics, Player player, int x, int y, int height,
            int offsetHeartIndex, float maxHealth, int currentHealth,
            int displayHealth, int absorptionAmount, boolean renderHighlight,
            CallbackInfo ci) {
        if (!animatedhealthbar$canRenderCustom() || !HudConfig.HP_ENABLED.get()) return;

        HealthBarRenderer.render(graphics, player);
        ci.cancel();
    }

    @Unique private static boolean animatedhealthbar$armorShifted = false;

    @Inject(method = "renderArmor", at = @At("HEAD"), cancellable = true)
    private static void animatedhealthbar$renderArmor(
            GuiGraphics graphics, Player player, int y, int heartRows,
            int height, int x, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.gameMode == null) return;
        GameType mode = mc.gameMode.getPlayerMode();
        if (mode == GameType.SPECTATOR || mode == GameType.CREATIVE) return;
        if (HudConfig.ARMOR_ENABLED.get()) {
            ArmorRenderer.render(graphics, player);
            ci.cancel();
            return;
        }
        // Keep vanilla armor icons above our compact HP numbers when custom armor is disabled
        if (HudConfig.HP_ENABLED.get() && HudConfig.HP_TEXT_ENABLED.get()) {
            graphics.pose().pushPose();
            graphics.pose().translate(0, -8, 0);
            animatedhealthbar$armorShifted = true;
        }
    }

    @Inject(method = "renderArmor", at = @At("RETURN"))
    private static void animatedhealthbar$renderArmorReturn(
            GuiGraphics graphics, Player player, int y, int heartRows,
            int height, int x, CallbackInfo ci) {
        if (animatedhealthbar$armorShifted) {
            graphics.pose().popPose();
            animatedhealthbar$armorShifted = false;
        }
    }

    @Inject(method = "renderFood", at = @At("HEAD"), cancellable = true)
    private void animatedhealthbar$renderFood(GuiGraphics graphics, Player player, int y, int x, CallbackInfo ci) {
        if (!animatedhealthbar$canRenderCustom() || !HudConfig.HUNGER_ENABLED.get()) return;

        HungerBarRenderer.render(graphics, player);
        ci.cancel();
    }

    @Inject(method = "renderVehicleHealth", at = @At("HEAD"), cancellable = true)
    private void animatedhealthbar$renderVehicleHealth(GuiGraphics graphics, CallbackInfo ci) {
        if (!animatedhealthbar$canRenderCustom() || !HudConfig.MOUNT_ENABLED.get()) return;

        Player player = minecraft.player;
        if (player != null) {
            MountHealthRenderer.render(graphics, player);
        }
        ci.cancel();
    }

    @Inject(method = "renderExperienceBar", at = @At("HEAD"), cancellable = true)
    private void animatedhealthbar$renderExperienceBar(GuiGraphics graphics, int x, CallbackInfo ci) {
        if (!animatedhealthbar$canRenderCustom() || !HudConfig.XP_ENABLED.get()) return;

        Player player = minecraft.player;
        if (player != null) {
            XpBarRenderer.render(graphics, player);
        }
        ci.cancel();
    }

    @Inject(method = "renderExperienceLevel", at = @At("HEAD"), cancellable = true)
    private void animatedhealthbar$renderExperienceLevel(GuiGraphics graphics, net.minecraft.client.DeltaTracker deltaTracker, CallbackInfo ci) {
        if (!animatedhealthbar$canRenderCustom() || !HudConfig.XP_LEVEL_ENABLED.get()) return;

        Player player = minecraft.player;
        if (player != null) {
            XpLevelRenderer.render(graphics, player);
        }
        ci.cancel();
    }
}
