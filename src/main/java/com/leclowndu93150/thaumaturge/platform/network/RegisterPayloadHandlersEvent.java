package com.leclowndu93150.thaumaturge.platform.network;

import com.leclowndu93150.thaumaturge.TTIds;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.event.IModBusEvent;

/**
 * Posted on the mod bus during common setup. Listeners register every payload the mod sends.
 * Forge versions a whole channel where NeoForge versions each payload, so each version string gets its own channel.
 */
public final class RegisterPayloadHandlersEvent extends Event implements IModBusEvent {
    public PayloadRegistrar registrar(String version) {
        return PayloadRegistrar.forChannel(
                ResourceLocation.fromNamespaceAndPath(TTIds.MODID, "payloads/" + version), version);
    }
}
