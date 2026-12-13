package com.leclowndu93150.thaumaturge.platform.client;

import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.entity.player.Player;

/** Client state that shims need. Only call these on the physical client, which data generation also runs on. */
public final class ClientAccess {
    private ClientAccess() {}

    public static Player player() {
        return Minecraft.getInstance().player;
    }

    public static Optional<RegistryAccess> registryAccess() {
        return Optional.ofNullable(Minecraft.getInstance())
                .map(Minecraft::getConnection)
                .map(ClientPacketListener::registryAccess);
    }
}
