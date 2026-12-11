package com.leclowndu93150.thaumaturge.debug.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.network.PayloadRegistrar;
import com.leclowndu93150.thaumaturge.platform.network.RegisterPayloadHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TTIds.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class TTDebugPayloads {

    private TTDebugPayloads() {}

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(TTIds.MODID + "_debug");
        registrar.playToClient(
                ClientboundToggleRaycastDebugPayload.TYPE,
                ClientboundToggleRaycastDebugPayload.STREAM_CODEC,
                (payload, context) -> ToggleRaycastDebugHandler.handle(payload, context));
        registrar.playToClient(
                ClientboundRaycastDebugPayload.TYPE,
                ClientboundRaycastDebugPayload.STREAM_CODEC,
                (payload, context) -> ToggleRaycastDebugHandler.handleServerRaycast(payload, context));
    }
}
