package com.leclowndu93150.thaumaturge.platform;

import com.leclowndu93150.thaumaturge.platform.client.ClientAccess;
import com.leclowndu93150.thaumaturge.platform.data.BootstrapOps;
import com.mojang.serialization.DynamicOps;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.data.loading.DatagenModLoader;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

/**
 * The registries of the running game: the server's if one runs in this process, else the client connection's,
 * else those of the datapack load in progress.
 */
public final class CurrentRegistries {
    private static volatile @Nullable HolderLookup.Provider datagen;
    private static volatile @Nullable RegistryAccess reloading;

    private CurrentRegistries() {}

    /** Data generation runs without a world. GatherData hands its registry lookup over here. */
    public static HolderLookup.Provider useForDatagen(HolderLookup.Provider registries) {
        datagen = registries;
        return registries;
    }

    /**
     * A world's first datapack load runs before its server exists, and recipes need registries to decode.
     * Each load's registries arrive through AddReloadListenerEvent.
     */
    public static void init(IEventBus gameBus) {
        gameBus.addListener((AddReloadListenerEvent event) -> reloading = event.getRegistryAccess());
    }

    /** The running game's registries, or the data generator's when no world runs, for encoding with RegistryOps. */
    public static Optional<HolderLookup.Provider> lookup() {
        return find().<HolderLookup.Provider>map(access -> access).or(() -> Optional.ofNullable(datagen));
    }

    /** The base ops wrapped with the current registries. Data bootstraps, which run before any, get BootstrapOps. */
    public static <T> DynamicOps<T> ops(DynamicOps<T> base) {
        return lookup().<DynamicOps<T>>map(registries -> RegistryOps.create(base, registries))
                .orElseGet(() -> DatagenModLoader.isRunningDataGen() ? BootstrapOps.create(base) : base);
    }

    public static Optional<RegistryAccess> find() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            return Optional.of(server.registryAccess());
        }
        Optional<RegistryAccess> client =
                FMLEnvironment.dist.isClient() ? ClientAccess.registryAccess() : Optional.empty();
        return client.or(() -> Optional.ofNullable(reloading));
    }

    /**
     * A block entity's registries: its level's, as 1.21 passes them to its NBT methods, else the current ones. On a
     * single player client the level's registries are the client's, not the integrated server's.
     */
    public static RegistryAccess of(BlockEntity blockEntity) {
        Level level = blockEntity.getLevel();
        return level != null ? level.registryAccess() : get();
    }

    public static RegistryAccess get() {
        return find().orElseThrow(() -> new IllegalStateException("No world is loaded"));
    }
}
