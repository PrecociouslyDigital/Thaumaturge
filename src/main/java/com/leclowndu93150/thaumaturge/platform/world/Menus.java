package com.leclowndu93150.thaumaturge.platform.world;

import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkHooks;

/**
 * NeoForge's Player.openMenu overloads that send extra data with the menu. Forge sends it through NetworkHooks, which
 * only a server player can call. On the client these do nothing, as NeoForge's do.
 */
public final class Menus {
    private Menus() {}

    public static void openMenu(Player player, MenuProvider provider, Consumer<RegistryFriendlyByteBuf> extraData) {
        if (player instanceof ServerPlayer serverPlayer) {
            NetworkHooks.openScreen(serverPlayer, provider, buf -> extraData.accept(RegistryFriendlyByteBuf.of(buf)));
        }
    }

    public static void openMenu(Player player, MenuProvider provider, BlockPos pos) {
        if (player instanceof ServerPlayer serverPlayer) {
            NetworkHooks.openScreen(serverPlayer, provider, pos);
        }
    }
}
