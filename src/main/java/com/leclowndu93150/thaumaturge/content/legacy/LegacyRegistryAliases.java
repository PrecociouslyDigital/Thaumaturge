package com.leclowndu93150.thaumaturge.content.legacy;

import com.leclowndu93150.thaumaturge.TTIds;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.MissingMappingsEvent;
import org.jetbrains.annotations.Nullable;

public final class LegacyRegistryAliases {
    private static final List<RenamedEntry> RENAMES =
            List.of(new RenamedEntry(Registries.ITEM, TTIds.rl("turret_bore"), TTIds.rl("arcane_bore")));

    private LegacyRegistryAliases() {}

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(LegacyRegistryAliases::onMissingMappings);
    }

    private static void onMissingMappings(MissingMappingsEvent event) {
        remap(event, LegacyRegistryAliases.<Object>registryKey(event));
    }

    @SuppressWarnings("unchecked")
    private static <T> ResourceKey<Registry<T>> registryKey(MissingMappingsEvent event) {
        return (ResourceKey<Registry<T>>) (ResourceKey<?>) event.getKey();
    }

    private static <T> void remap(MissingMappingsEvent event, ResourceKey<? extends Registry<T>> key) {
        @SuppressWarnings("unchecked")
        IForgeRegistry<T> registry = (IForgeRegistry<T>) event.getRegistry();
        for (MissingMappingsEvent.Mapping<T> mapping : event.getAllMappings(key)) {
            ResourceLocation current = current(key, mapping.getKey());
            if (current != null && registry.containsKey(current)) {
                mapping.remap(registry.getValue(current));
            }
        }
    }

    private static @Nullable ResourceLocation current(ResourceKey<?> registry, ResourceLocation missing) {
        for (RenamedEntry rename : RENAMES) {
            if (rename.registry().equals(registry) && rename.legacy().equals(missing)) {
                return rename.current();
            }
        }
        return LegacyIds.LEGACY_NAMESPACE.equals(missing.getNamespace()) ? TTIds.rl(missing.getPath()) : null;
    }

    private record RenamedEntry(
            ResourceKey<?> registry, ResourceLocation legacy, ResourceLocation current) {}
}
