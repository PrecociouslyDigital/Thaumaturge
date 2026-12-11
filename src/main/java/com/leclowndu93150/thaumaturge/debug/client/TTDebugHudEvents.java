package com.leclowndu93150.thaumaturge.debug.client;

import com.leclowndu93150.thaumaturge.TTIds;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@Mod.EventBusSubscriber(value = Dist.CLIENT, modid = TTIds.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class TTDebugHudEvents {
    private TTDebugHudEvents() {}

    @SubscribeEvent
    public static void registerLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.EXPERIENCE_LEVEL, TTIds.rl("raycast_debug"), new RaycastDebugOverlay());
    }
}
