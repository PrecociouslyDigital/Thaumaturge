package com.leclowndu93150.thaumaturge.platform.registries.datamaps;

import com.mojang.datafixers.util.Either;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

/** Combines two values that data packs attach to the same registry entry. The default keeps the later value. */
@FunctionalInterface
public interface DataMapValueMerger<R, T> {
    T merge(
            Registry<R> registry,
            Either<TagKey<R>, ResourceKey<R>> first,
            T firstValue,
            Either<TagKey<R>, ResourceKey<R>> second,
            T secondValue);

    static <R, T> DataMapValueMerger<R, T> defaultMerger() {
        return (registry, first, firstValue, second, secondValue) -> secondValue;
    }
}
