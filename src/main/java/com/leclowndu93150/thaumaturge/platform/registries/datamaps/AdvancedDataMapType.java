package com.leclowndu93150.thaumaturge.platform.registries.datamaps;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.Nullable;

/** A data map whose values merge across data packs and can be partly removed. */
public final class AdvancedDataMapType<R, T, VR extends DataMapValueRemover<R, T>> extends DataMapType<R, T> {
    private AdvancedDataMapType(
            ResourceKey<Registry<R>> registryKey,
            ResourceLocation id,
            Codec<T> codec,
            @Nullable Codec<T> networkCodec,
            boolean mandatorySync,
            DataMapValueMerger<R, T> merger,
            @Nullable Codec<VR> remover) {
        super(registryKey, id, codec, networkCodec, mandatorySync, merger, remover);
    }

    public static <T, R> Builder<T, R, DataMapValueRemover<R, T>> builder(
            ResourceLocation id, ResourceKey<Registry<R>> registry, Codec<T> codec) {
        return new Builder<>(registry, id, codec);
    }

    public static final class Builder<T, R, VR extends DataMapValueRemover<R, T>> extends DataMapType.Builder<T, R> {
        private DataMapValueMerger<R, T> merger = DataMapValueMerger.defaultMerger();
        private @Nullable Codec<VR> remover;

        private Builder(ResourceKey<Registry<R>> registryKey, ResourceLocation id, Codec<T> codec) {
            super(registryKey, id, codec);
        }

        @Override
        public Builder<T, R, VR> synced(Codec<T> networkCodec, boolean mandatory) {
            super.synced(networkCodec, mandatory);
            return this;
        }

        public Builder<T, R, VR> merger(DataMapValueMerger<R, T> merger) {
            this.merger = merger;
            return this;
        }

        @SuppressWarnings("unchecked")
        public <VR2 extends DataMapValueRemover<R, T>> Builder<T, R, VR2> remover(Codec<VR2> remover) {
            Builder<T, R, VR2> self = (Builder<T, R, VR2>) this;
            self.remover = remover;
            return self;
        }

        @Override
        public AdvancedDataMapType<R, T, VR> build() {
            return new AdvancedDataMapType<>(registryKey, id, codec, networkCodec, mandatorySync, merger, remover);
        }
    }
}
