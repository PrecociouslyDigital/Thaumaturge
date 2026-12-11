package com.leclowndu93150.thaumaturge.platform.registries;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Lifecycle;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.Nullable;

/**
 * A mod registry as a vanilla {@link Registry}, available before Forge builds it. Every call except {@link #key()}
 * reads the vanilla wrapper that Forge puts in {@code BuiltInRegistries.REGISTRY} during {@code NewRegistryEvent}.
 */
final class RegistryView<T> implements Registry<T> {
    private final ResourceKey<? extends Registry<T>> key;
    private @Nullable Registry<T> registry;

    RegistryView(ResourceKey<? extends Registry<T>> key) {
        this.key = key;
    }

    @SuppressWarnings("unchecked")
    private Registry<T> registry() {
        if (registry == null) {
            Registry<?> found = BuiltInRegistries.REGISTRY.get(key.location());
            if (found == null) {
                throw new IllegalStateException("Registry " + key.location() + " does not exist yet");
            }
            registry = (Registry<T>) found;
        }
        return registry;
    }

    @Override
    public ResourceKey<? extends Registry<T>> key() {
        return key;
    }

    @Override
    public @Nullable ResourceLocation getKey(T value) {
        return registry().getKey(value);
    }

    @Override
    public Optional<ResourceKey<T>> getResourceKey(T value) {
        return registry().getResourceKey(value);
    }

    @Override
    public int getId(@Nullable T value) {
        return registry().getId(value);
    }

    @Override
    public @Nullable T byId(int id) {
        return registry().byId(id);
    }

    @Override
    public int size() {
        return registry().size();
    }

    @Override
    public @Nullable T get(@Nullable ResourceKey<T> key) {
        return registry().get(key);
    }

    @Override
    public @Nullable T get(@Nullable ResourceLocation id) {
        return registry().get(id);
    }

    @Override
    public Lifecycle lifecycle(T value) {
        return registry().lifecycle(value);
    }

    @Override
    public Lifecycle registryLifecycle() {
        return registry().registryLifecycle();
    }

    @Override
    public Set<ResourceLocation> keySet() {
        return registry().keySet();
    }

    @Override
    public Set<Map.Entry<ResourceKey<T>, T>> entrySet() {
        return registry().entrySet();
    }

    @Override
    public Set<ResourceKey<T>> registryKeySet() {
        return registry().registryKeySet();
    }

    @Override
    public Optional<Holder.Reference<T>> getRandom(RandomSource random) {
        return registry().getRandom(random);
    }

    @Override
    public boolean containsKey(ResourceLocation id) {
        return registry().containsKey(id);
    }

    @Override
    public boolean containsKey(ResourceKey<T> key) {
        return registry().containsKey(key);
    }

    @Override
    public Registry<T> freeze() {
        return registry().freeze();
    }

    @Override
    public Holder.Reference<T> createIntrusiveHolder(T value) {
        return registry().createIntrusiveHolder(value);
    }

    @Override
    public Optional<Holder.Reference<T>> getHolder(int id) {
        return registry().getHolder(id);
    }

    @Override
    public Optional<Holder.Reference<T>> getHolder(ResourceKey<T> key) {
        return registry().getHolder(key);
    }

    @Override
    public Holder<T> wrapAsHolder(T value) {
        return registry().wrapAsHolder(value);
    }

    @Override
    public Stream<Holder.Reference<T>> holders() {
        return registry().holders();
    }

    @Override
    public Optional<HolderSet.Named<T>> getTag(TagKey<T> tag) {
        return registry().getTag(tag);
    }

    @Override
    public HolderSet.Named<T> getOrCreateTag(TagKey<T> tag) {
        return registry().getOrCreateTag(tag);
    }

    @Override
    public Stream<Pair<TagKey<T>, HolderSet.Named<T>>> getTags() {
        return registry().getTags();
    }

    @Override
    public Stream<TagKey<T>> getTagNames() {
        return registry().getTagNames();
    }

    @Override
    public void resetTags() {
        registry().resetTags();
    }

    @Override
    public void bindTags(Map<TagKey<T>, List<Holder<T>>> tags) {
        registry().bindTags(tags);
    }

    @Override
    public HolderOwner<T> holderOwner() {
        return registry().holderOwner();
    }

    @Override
    public HolderLookup.RegistryLookup<T> asLookup() {
        return registry().asLookup();
    }

    @Override
    public Iterator<T> iterator() {
        return registry().iterator();
    }
}
