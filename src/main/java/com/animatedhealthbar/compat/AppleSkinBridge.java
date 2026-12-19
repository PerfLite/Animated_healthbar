package com.animatedhealthbar.compat;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.player.Player;

/**
 * Safe bridge for AppleSkin on Fabric.
 */
public final class AppleSkinBridge {

    private static final boolean LOADED =
            FabricLoader.getInstance().isModLoaded("appleskin");

    private AppleSkinBridge() {}

    /** Whether AppleSkin is loaded. */
    public static boolean isLoaded() {
        return LOADED;
    }

    public static float getSaturation(Player player) {
        if (!LOADED) return player.getFoodData().getSaturationLevel();
        return AppleSkinDataHelper.getSaturation(player);
    }

    public static float getExhaustion(Player player) {
        if (!LOADED) return 0f;
        return AppleSkinDataHelper.getExhaustion(player);
    }
}
