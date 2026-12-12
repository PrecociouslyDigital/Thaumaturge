package com.leclowndu93150.thaumaturge.platform.component;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * A typed value that item stacks carry. 1.20.1 stacks only have an NBT tag. A mod component lives there under its id,
 * encoded with {@link #codec()}. A vanilla component from {@link DataComponents} reads and writes vanilla's own keys.
 */
public final class DataComponentType<T> {
    public static final ResourceKey<Registry<DataComponentType<?>>> REGISTRY_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(TTIds.MODID, "data_component_type"));
    public static final Codec<DataComponentType<?>> CODEC = ResourceLocation.CODEC.comapFlatMap(
            id -> byId(id).map(DataResult::<DataComponentType<?>>success)
                    .orElseGet(() -> DataResult.error(() -> "Unknown data component type " + id)),
            DataComponentType::id);

    private final Codec<T> codec;
    private final @Nullable StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec;
    private final ComponentStorage<T> storage;
    private @Nullable ResourceLocation id;

    private DataComponentType(Codec<T> codec, @Nullable StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
        this.codec = codec;
        this.streamCodec = streamCodec;
        this.storage = new TagStorage<>(this);
    }

    private DataComponentType(ResourceLocation id, Codec<T> codec, ComponentStorage<T> storage) {
        this.codec = codec;
        this.streamCodec = null;
        this.storage = storage;
        this.id = id;
    }

    static <T> DataComponentType<T> vanilla(String path, Codec<T> codec, ComponentStorage<T> storage) {
        return new DataComponentType<>(ResourceLocation.withDefaultNamespace(path), codec, storage);
    }

    /** Finds a vanilla component from {@link DataComponents} or a registered mod component. */
    @SuppressWarnings("unchecked")
    public static Optional<DataComponentType<?>> byId(ResourceLocation id) {
        Optional<DataComponentType<?>> vanilla = DataComponents.find(id);
        if (vanilla.isPresent()) {
            return vanilla;
        }
        Registry<?> registry = BuiltInRegistries.REGISTRY.get(REGISTRY_KEY.location());
        return registry == null
                ? Optional.empty()
                : Optional.ofNullable(((Registry<DataComponentType<?>>) registry).get(id));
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

    ComponentStorage<T> storage() {
        return storage;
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
