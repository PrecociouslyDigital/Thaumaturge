package com.leclowndu93150.thaumaturge.platform.registries.datamaps;

import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.event.IModBusEvent;

/** Posted on the mod bus during common setup. */
public final class RegisterDataMapTypesEvent extends Event implements IModBusEvent {
    public void register(DataMapType<?, ?> type) {
        DataMaps.register(type);
    }
}
