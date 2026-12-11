package com.leclowndu93150.thaumaturge.platform.client;

import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.entity.player.Player;

/** Client state that shims need. Only call these on the physical client. */
public final class ClientAccess {
    private ClientAccess() {}

    public static Player player() {
        return Minecraft.getInstance().player;
    }

    public static Optional<RegistryAccess> registryAccess() {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        return connection == null ? Optional.empty() : Optional.of(connection.registryAccess());
    }
}
