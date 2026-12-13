package com.leclowndu93150.thaumaturge.platform.registries.datamaps;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.Nullable;

/** A value attached to registry entries from data packs, read from data/<namespace>/data_maps/<registry>/<path>.json. */
public class DataMapType<R, T> {
    private final ResourceKey<Registry<R>> registryKey;
    private final ResourceLocation id;
    private final Codec<T> codec;
    private final @Nullable Codec<T> networkCodec;
    private final boolean mandatorySync;
    private final DataMapValueMerger<R, T> merger;
    private final @Nullable Codec<? extends DataMapValueRemover<R, T>> remover;

    DataMapType(
            ResourceKey<Registry<R>> registryKey,
            ResourceLocation id,
            Codec<T> codec,
            @Nullable Codec<T> networkCodec,
            boolean mandatorySync,
            DataMapValueMerger<R, T> merger,
            @Nullable Codec<? extends DataMapValueRemover<R, T>> remover) {
        this.registryKey = registryKey;
        this.id = id;
        this.codec = codec;
        this.networkCodec = networkCodec;
        this.mandatorySync = mandatorySync;
        this.merger = merger;
        this.remover = remover;
    }

    public static <T, R> Builder<T, R> builder(ResourceLocation id, ResourceKey<Registry<R>> registry, Codec<T> codec) {
        return new Builder<>(registry, id, codec);
    }

    public ResourceKey<Registry<R>> registryKey() {
        return registryKey;
    }

    public ResourceLocation id() {
        return id;
    }

    public Codec<T> codec() {
        return codec;
    }

    public @Nullable Codec<T> networkCodec() {
        return networkCodec;
    }

    public boolean mandatorySync() {
        return mandatorySync;
    }

    DataMapValueMerger<R, T> merger() {
        return merger;
    }

    /** Reads the "remover" of a removal entry. Plain data maps have none, so their removals drop the whole value. */
    @Nullable
    Codec<? extends DataMapValueRemover<R, T>> remover() {
        return remover;
    }

    public static class Builder<T, R> {
        final ResourceKey<Registry<R>> registryKey;
        final ResourceLocation id;
        final Codec<T> codec;

        @Nullable
        Codec<T> networkCodec;

        boolean mandatorySync;

        Builder(ResourceKey<Registry<R>> registryKey, ResourceLocation id, Codec<T> codec) {
            this.registryKey = registryKey;
            this.id = id;
            this.codec = codec;
        }

        public Builder<T, R> synced(Codec<T> networkCodec, boolean mandatory) {
            this.networkCodec = networkCodec;
            this.mandatorySync = mandatory;
            return this;
        }

        public DataMapType<R, T> build() {
            return new DataMapType<>(
                    registryKey, id, codec, networkCodec, mandatorySync, DataMapValueMerger.defaultMerger(), null);
        }
    }
}
