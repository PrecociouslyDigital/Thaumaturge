package com.leclowndu93150.thaumaturge.platform.network;

import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.event.IModBusEvent;

/** Posted on the mod bus during common setup. Listeners register every payload the mod sends. */
public final class RegisterPayloadHandlersEvent extends Event implements IModBusEvent {
    public PayloadRegistrar registrar(String version) {
        return new PayloadRegistrar(PayloadChannel.open(version));
    }
}
