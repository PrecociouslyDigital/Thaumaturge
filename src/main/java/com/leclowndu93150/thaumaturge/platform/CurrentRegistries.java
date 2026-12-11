package com.leclowndu93150.thaumaturge.platform;

import com.leclowndu93150.thaumaturge.platform.client.ClientAccess;
import java.util.Optional;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.server.ServerLifecycleHooks;

/** The registries of the running game: the server's if one runs in this process, else the client connection's. */
public final class CurrentRegistries {
    private CurrentRegistries() {}

    public static Optional<RegistryAccess> find() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            return Optional.of(server.registryAccess());
        }
        return FMLEnvironment.dist.isClient() ? ClientAccess.registryAccess() : Optional.empty();
    }

    public static RegistryAccess get() {
        return find().orElseThrow(() -> new IllegalStateException("No world is loaded"));
    }
}
