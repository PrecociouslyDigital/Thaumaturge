package com.leclowndu93150.thaumaturge.platform.network;

import com.leclowndu93150.thaumaturge.TTIds;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.event.IModBusEvent;

/** Posted on the mod bus during common setup. Listeners register every payload the mod sends. */
public final class RegisterPayloadHandlersEvent extends Event implements IModBusEvent {
    private static final ResourceLocation CHANNEL = ResourceLocation.fromNamespaceAndPath(TTIds.MODID, "payloads");

    public PayloadRegistrar registrar(String version) {
        return PayloadRegistrar.forChannel(CHANNEL, version);
    }
}
