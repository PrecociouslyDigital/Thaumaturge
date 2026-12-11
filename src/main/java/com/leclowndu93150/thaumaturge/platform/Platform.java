package com.leclowndu93150.thaumaturge.platform;

import com.leclowndu93150.thaumaturge.platform.network.RegisterPayloadHandlersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/** Wires the NeoForge-shaped shims in this package to Forge. The mod constructor calls {@link #init} first. */
public final class Platform {
    private Platform() {}

    /** Registers payload handlers once common setup starts. */
    public static void init(IEventBus modBus) {
        modBus.addListener((FMLCommonSetupEvent event) -> modBus.post(new RegisterPayloadHandlersEvent()));
    }
}
