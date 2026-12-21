package com.animatedhealthbar.mixin;

import com.animatedhealthbar.HudConfig;
import com.animatedhealthbar.renderer.XpLevelRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.contextualbar.ContextualBar;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces vanilla experience level text with Animated Health Bar XP level badge on Fabric.
 */
@Mixin(ContextualBar.class)
public interface ContextualBarMixin {

    @Inject(method = "extractExperienceLevel", at = @At("HEAD"), cancellable = true)
    private static void animatedhealthbar$extractExperienceLevel(
            GuiGraphicsExtractor graphics, Font font, int level, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gui.hud.isHidden() || mc.gameMode == null) return;
        GameType mode = mc.gameMode.getPlayerMode();
        if (mode == GameType.SPECTATOR || mode == GameType.CREATIVE) return;
        if (!HudConfig.XP_LEVEL_ENABLED.get()) return;

        Player player = mc.player;
        if (player != null) {
            XpLevelRenderer.render(graphics, player);
        }
        ci.cancel();
    }
}
