package com.animatedhealthbar.compat;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;

/**
 * Helper for retrieving food data.
 *
 * AppleSkin 3.x for NeoForge removed the public FoodDataAccessor API.
 * Server-side saturation/exhaustion is not synced to the client in vanilla,
 * so this falls back to vanilla FoodData methods.
 */
final class AppleSkinDataHelper {

    private AppleSkinDataHelper() {}

    /**
     * Returns the player's saturation level from FoodData.
     * On the client this value is approximate (not synced with the server).
     */
    static float getSaturation(Player player) {
        return player.getFoodData().getSaturationLevel();
    }

    /**
     * Returns the player's exhaustion level (0..4).
     * Returns 0 because the client does not have the exact synced value.
     */
    static float getExhaustion(Player player) {
        return 0f;
    }
}
