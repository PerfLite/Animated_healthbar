package com.animatedhealthbar;

import com.animatedhealthbar.gui.ArmorEditorScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = animatedhealthbarneo.MODID, value = Dist.CLIENT)
public class animatedhealthbarneoClient {

    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(
            Identifier.fromNamespaceAndPath(animatedhealthbarneo.MODID, "category")
    );

    public static final KeyMapping OPEN_EDITOR = new KeyMapping(
            "key.animatedhealthbar.open_editor",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_HOME, // default Home key
            CATEGORY
    );

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        while (OPEN_EDITOR.consumeClick()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.gui.screen() == null) {
                mc.gui.setScreen(new ArmorEditorScreen());
            }
        }
    }
}
