package com.leclowndu93150.thaumaturge.platform.registries;

import com.mojang.datafixers.util.Either;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraftforge.registries.RegistryObject;

/**
 * A registry entry that exists before the registry fills in. {@code R} is the registry's type and {@code T} the
 * entry's own type. Backed by a Forge {@link RegistryObject}.
 */
public class DeferredHolder<R, T extends R> implements Holder<R> {
    private final ResourceKey<R> key;
    private final RegistryObject<T> object;

    protected DeferredHolder(ResourceKey<R> key, RegistryObject<T> object) {
        this.key = key;
        this.object = object;
    }

    public static <R, T extends R> DeferredHolder<R, T> create(
            ResourceKey<? extends Registry<R>> registry, ResourceLocation id) {
        return create(ResourceKey.create(registry, id));
    }

    public static <R, T extends R> DeferredHolder<R, T> create(ResourceKey<R> key) {
        return new DeferredHolder<>(
                key,
                RegistryObject.create(
                        key.location(), key.registry(), key.location().getNamespace()));
    }

    @Override
    public T get() {
        return object.get();
    }

    @Override
    public T value() {
        return object.get();
    }

    public ResourceLocation getId() {
        return key.location();
    }

    public ResourceKey<R> getKey() {
        return key;
    }

    public String getRegisteredName() {
        return key.location().toString();
    }

    @Override
    public boolean isBound() {
        return object.isPresent();
    }

    @Override
    public boolean is(ResourceLocation id) {
        return key.location().equals(id);
    }

    @Override
    public boolean is(ResourceKey<R> other) {
        return key.equals(other);
    }

    @Override
    public boolean is(Predicate<ResourceKey<R>> predicate) {
        return predicate.test(key);
    }

    @Override
    public boolean is(TagKey<R> tag) {
        return getDelegate().is(tag);
    }

    @Override
    public Stream<TagKey<R>> tags() {
        return getDelegate().tags();
    }

    @Override
    public Either<ResourceKey<R>, R> unwrap() {
        return Either.left(key);
    }

    @Override
    public Optional<ResourceKey<R>> unwrapKey() {
        return Optional.of(key);
    }

    @Override
    public Kind kind() {
        return Kind.REFERENCE;
    }

    @Override
    public boolean canSerializeIn(HolderOwner<R> owner) {
        return getDelegate().canSerializeIn(owner);
    }

    /** The registry's own holder for this entry. Throws until the registry has been filled. */
    @SuppressWarnings("unchecked")
    public Holder<R> getDelegate() {
        return (Holder<R>) object.getHolder()
                .orElseThrow(() -> new IllegalStateException("Registry entry " + key + " is not registered yet"));
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof DeferredHolder<?, ?> holder && key.equals(holder.key);
    }

    @Override
    public int hashCode() {
        return key.hashCode();
    }

    @Override
    public String toString() {
        return "DeferredHolder{" + key + "}";
    }
}
