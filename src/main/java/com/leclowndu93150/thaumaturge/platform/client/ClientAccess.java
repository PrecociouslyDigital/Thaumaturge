package com.leclowndu93150.thaumaturge.platform.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.entity.player.Player;

/** Client state that shims need. Only call these on the physical client. */
public final class ClientAccess {
    private ClientAccess() {}

    public static Player player() {
        return Minecraft.getInstance().player;
    }

    public static RegistryAccess registryAccess() {
        return Minecraft.getInstance().getConnection().registryAccess();
    }
}
