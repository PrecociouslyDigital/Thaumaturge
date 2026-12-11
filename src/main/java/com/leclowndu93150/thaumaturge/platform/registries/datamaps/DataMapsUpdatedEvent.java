package com.leclowndu93150.thaumaturge.platform.registries.datamaps;

import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraftforge.eventbus.api.Event;

/** Posted on the game bus once per registry after its data maps load on the server or arrive on the client. */
public final class DataMapsUpdatedEvent extends Event {
    private final RegistryAccess registries;
    private final ResourceKey<? extends Registry<?>> registryKey;
    private final UpdateCause cause;

    public DataMapsUpdatedEvent(
            RegistryAccess registries, ResourceKey<? extends Registry<?>> registryKey, UpdateCause cause) {
        this.registries = registries;
        this.registryKey = registryKey;
        this.cause = cause;
    }

    public RegistryAccess getRegistries() {
        return registries;
    }

    public ResourceKey<? extends Registry<?>> getRegistryKey() {
        return registryKey;
    }

    public UpdateCause getCause() {
        return cause;
    }

    public <T> void ifRegistry(ResourceKey<Registry<T>> key, Consumer<Registry<T>> consumer) {
        if (registryKey.equals(key)) {
            consumer.accept(registries.registryOrThrow(key));
        }
    }

    public enum UpdateCause {
        SERVER_RELOAD,
        CLIENT_SYNC
    }
}
