package com.animatedhealthbar.mixin;

import com.animatedhealthbar.HudConfig;
import com.animatedhealthbar.renderer.XpBarRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.contextualbar.ExperienceBar;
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
 * Replaces vanilla experience bar rendering with Animated Health Bar XP renderer on Fabric.
 */
@Mixin(ExperienceBar.class)
public class ExperienceBarMixin {

    @Shadow @Final private Minecraft minecraft;

    @Unique
    private boolean animatedhealthbar$canRenderCustom() {
        if (minecraft.player == null || minecraft.gui.hud.isHidden() || minecraft.gameMode == null) {
            return false;
        }
        GameType mode = minecraft.gameMode.getPlayerMode();
        return mode != GameType.SPECTATOR && mode != GameType.CREATIVE;
    }

    @Inject(method = "extractBackground", at = @At("HEAD"), cancellable = true)
    private void animatedhealthbar$extractBackground(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (!animatedhealthbar$canRenderCustom() || !HudConfig.XP_ENABLED.get()) return;
        ci.cancel();
    }

    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void animatedhealthbar$extractRenderState(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (!animatedhealthbar$canRenderCustom() || !HudConfig.XP_ENABLED.get()) return;

        Player player = minecraft.player;
        if (player != null) {
            XpBarRenderer.render(graphics, player);
        }
        ci.cancel();
    }
}
