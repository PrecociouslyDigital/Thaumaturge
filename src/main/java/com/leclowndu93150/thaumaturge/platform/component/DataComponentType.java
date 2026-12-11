package com.leclowndu93150.thaumaturge.platform.component;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.mojang.serialization.Codec;
import java.util.Objects;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * A typed value that item stacks carry. 1.20.1 stacks only have an NBT tag, so {@link Components} stores each value
 * there, encoded with {@link #codec()}.
 */
public final class DataComponentType<T> {
    public static final ResourceKey<Registry<DataComponentType<?>>> REGISTRY_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(TTIds.MODID, "data_component_type"));

    private final Codec<T> codec;
    private final @Nullable StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec;
    private @Nullable ResourceLocation id;

    private DataComponentType(Codec<T> codec, @Nullable StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
        this.codec = codec;
        this.streamCodec = streamCodec;
    }

    public static <T> Builder<T> builder() {
        return new Builder<>();
    }

    public Codec<T> codec() {
        return codec;
    }

    public Codec<T> codecOrThrow() {
        return codec;
    }

    public @Nullable StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec() {
        return streamCodec;
    }

    public boolean isTransient() {
        return false;
    }

    public ResourceLocation id() {
        return Objects.requireNonNull(id, "Data component type is not registered yet");
    }

    /** Called once when the type is registered. */
    public DataComponentType<T> bind(ResourceLocation id) {
        if (this.id != null && !this.id.equals(id)) {
            throw new IllegalStateException("Data component type " + this.id + " cannot also be " + id);
        }
        this.id = id;
        return this;
    }

    @Override
    public String toString() {
        return "DataComponentType{" + id + "}";
    }

    public static final class Builder<T> {
        private @Nullable Codec<T> codec;
        private @Nullable StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec;

        public Builder<T> persistent(Codec<T> codec) {
            this.codec = codec;
            return this;
        }

        public Builder<T> networkSynchronized(StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
            this.streamCodec = streamCodec;
            return this;
        }

        public Builder<T> cacheEncoding() {
            return this;
        }

        public DataComponentType<T> build() {
            if (codec == null) {
                throw new IllegalStateException(
                        "Stack components need a persistent codec, because the stack's tag stores them");
            }
            return new DataComponentType<>(codec, streamCodec);
        }
    }
}
