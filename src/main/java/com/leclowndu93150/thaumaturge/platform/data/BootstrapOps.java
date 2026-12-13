package com.leclowndu93150.thaumaturge.platform.data;

import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;
import java.util.Optional;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

/**
 * Registry ops for data bootstraps, which build stacks with components before any registry lookup exists. Every
 * registry reports {@link #OWNER}, which HolderReferenceMixin lets any holder serialize in, so holders encode as
 * their ids. These ops cannot decode holders.
 */
public final class BootstrapOps {
    public static final HolderOwner<Object> OWNER = new HolderOwner<>() {};

    private BootstrapOps() {}

    public static <T> DynamicOps<T> create(DynamicOps<T> base) {
        return RegistryOps.create(base, new RegistryOps.RegistryInfoLookup() {
            @Override
            @SuppressWarnings("unchecked")
            public <E> Optional<RegistryOps.RegistryInfo<E>> lookup(ResourceKey<? extends Registry<? extends E>> key) {
                return Optional.of(new RegistryOps.RegistryInfo<>(
                        (HolderOwner<E>) (HolderOwner<?>) OWNER, new EmptyGetter<>(), Lifecycle.stable()));
            }
        });
    }

    private static final class EmptyGetter<E> implements HolderGetter<E> {
        @Override
        public Optional<net.minecraft.core.Holder.Reference<E>> get(ResourceKey<E> key) {
            return Optional.empty();
        }

        @Override
        public Optional<HolderSet.Named<E>> get(TagKey<E> tag) {
            return Optional.empty();
        }
    }
}
