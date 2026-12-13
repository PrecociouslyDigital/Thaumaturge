package com.leclowndu93150.thaumaturge.platform.data;

import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.tags.TagKey;

/**
 * A built-in registry's lookup that creates tag sets on demand, as 1.21's data generation lookups do. 1.20.1's lookup
 * only finds bound tags, and data generation binds none.
 */
public final class TagCreatingLookup {
    private TagCreatingLookup() {}

    public static <T> HolderLookup.RegistryLookup<T> of(Registry<T> registry) {
        return new HolderLookup.RegistryLookup.Delegate<>() {
            @Override
            protected HolderLookup.RegistryLookup<T> parent() {
                return registry.asLookup();
            }

            @Override
            public Optional<HolderSet.Named<T>> get(TagKey<T> tag) {
                return Optional.of(registry.getOrCreateTag(tag));
            }
        };
    }
}
