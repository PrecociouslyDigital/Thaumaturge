package com.leclowndu93150.thaumaturge.platform.registries.datamaps;

import com.mojang.datafixers.util.Either;
import java.util.Optional;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

/** Takes part of a value away, as a data pack's "remove" entry asks. An empty result removes the whole value. */
@FunctionalInterface
public interface DataMapValueRemover<R, T> {
    Optional<T> remove(T value, Registry<R> registry, Either<TagKey<R>, ResourceKey<R>> source, R object);
}
