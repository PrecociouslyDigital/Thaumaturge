package com.leclowndu93150.thaumaturge.content.legacy;

import com.leclowndu93150.thaumaturge.TTIds;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegisterEvent;

public final class LegacyRegistryAliases {
    private static final List<RenamedEntry> RENAMES =
            List.of(new RenamedEntry(Registries.ITEM, TTIds.rl("turret_bore"), TTIds.rl("arcane_bore")));

    private LegacyRegistryAliases() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(LegacyRegistryAliases::onRegister);
        MinecraftForge.EVENT_BUS.addListener(LegacyRegistryAliases::onServerAboutToStart);
    }

    private static void onRegister(RegisterEvent event) {
        IForgeRegistry<?> forgeRegistry = event.getForgeRegistry();
        if (forgeRegistry instanceof ForgeRegistry<?> registry) {
            alias(registry);
        }
    }

    private static void onServerAboutToStart(ServerAboutToStartEvent event) {
        event.getServer().registryAccess().registries().forEach(entry -> {
            if (entry.value() instanceof ForgeRegistry<?> registry) {
                alias(registry);
            }
        });
    }

    private static void alias(ForgeRegistry<?> registry) {
        for (ResourceLocation id : List.copyOf(registry.getKeys())) {
            if (!TTIds.MODID.equals(id.getNamespace())) {
                continue;
            }
            ResourceLocation legacy = new ResourceLocation(LegacyIds.LEGACY_NAMESPACE, id.getPath());
            if (registry.containsKey(legacy)) {
                continue;
            }
            registry.addAlias(legacy, id);
        }
        for (RenamedEntry rename : RENAMES) {
            if (!registry.getRegistryKey().equals(rename.registry()) || !registry.containsKey(rename.current())) {
                continue;
            }
            if (registry.containsKey(rename.legacy())) {
                continue;
            }
            registry.addAlias(rename.legacy(), rename.current());
        }
    }

    private record RenamedEntry(
            ResourceKey<? extends Registry<?>> registry, ResourceLocation legacy, ResourceLocation current) {}
}
