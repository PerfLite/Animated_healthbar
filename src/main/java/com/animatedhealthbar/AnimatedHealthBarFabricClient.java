package com.animatedhealthbar;

import com.animatedhealthbar.gui.ArmorEditorScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/**
 * Fabric client entrypoint for Animated Health Bar.
 */
public class AnimatedHealthBarFabricClient implements ClientModInitializer {

    public static final String MODID = "animatedhealthbar";

    public static final KeyMapping OPEN_EDITOR = new KeyMapping(
            "key.animatedhealthbar.open_editor",
            InputConstants.Type.KEYSYM,
            InputConstants.KEY_HOME,
            "key.categories.animatedhealthbar"
    );

    @Override
    public void onInitializeClient() {
        HudConfig.load();
        KeyBindingHelper.registerKeyBinding(OPEN_EDITOR);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_EDITOR.consumeClick()) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.screen == null) {
                    mc.setScreen(new ArmorEditorScreen());
                }
            }
        });
    }
}
