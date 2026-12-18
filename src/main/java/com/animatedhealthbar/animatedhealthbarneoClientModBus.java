package com.animatedhealthbar;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

@EventBusSubscriber(modid = animatedhealthbarneo.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class animatedhealthbarneoClientModBus {

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(animatedhealthbarneoClient.OPEN_EDITOR);
    }
}
