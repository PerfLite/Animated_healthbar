package com.animatedhealthbar;

import com.animatedhealthbar.gui.ArmorEditorScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/**
 * Fabric client entrypoint for Animated Health Bar.
 */
public class AnimatedHealthBarFabricClient implements ClientModInitializer {

    public static final String MODID = "animatedhealthbar";

    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(MODID, "category")
    );

    public static final KeyMapping OPEN_EDITOR = new KeyMapping(
            "key.animatedhealthbar.open_editor",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_HOME,
            CATEGORY
    );

    @Override
    public void onInitializeClient() {
        HudConfig.load();
        KeyMappingHelper.registerKeyMapping(OPEN_EDITOR);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_EDITOR.consumeClick()) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.gui.screen() == null) {
                    mc.gui.setScreen(new ArmorEditorScreen());
                }
            }
        });
    }
}
