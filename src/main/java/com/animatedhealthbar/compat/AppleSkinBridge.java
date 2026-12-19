package com.animatedhealthbar.compat;

import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModList;

/**
 * Safe bridge for AppleSkin.
 *
 * All methods can be called regardless of whether AppleSkin is installed.
 * Classes from squeek.* are only loaded when isLoaded() == true,
 * preventing ClassNotFoundException.
 */
public final class AppleSkinBridge {

    private static final boolean LOADED =
            ModList.get().isLoaded("appleskin");

    private AppleSkinBridge() {}

    /** Whether AppleSkin is loaded. */
    public static boolean isLoaded() {
        return LOADED;
    }

    /**
     * Saturation synced from the server by AppleSkin.
     * Without AppleSkin, returns FoodData value (client only has an approximate value).
     */
    public static float getSaturation(Player player) {
        if (!LOADED) return player.getFoodData().getSaturationLevel();
        return AppleSkinDataHelper.getSaturation(player);
    }

    /**
     * Exhaustion (0..4) synced by AppleSkin.
     * Reaching 4 reduces saturation (or hunger when saturation is 0).
     */
    public static float getExhaustion(Player player) {
        if (!LOADED) return 0f;
        return AppleSkinDataHelper.getExhaustion(player);
    }
}
