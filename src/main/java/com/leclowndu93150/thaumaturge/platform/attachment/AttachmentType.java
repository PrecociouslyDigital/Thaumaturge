package com.leclowndu93150.thaumaturge.platform.attachment;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.mojang.serialization.Codec;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import org.jetbrains.annotations.Nullable;

/**
 * A value that an entity, chunk or level carries. {@link Attachments} reads and writes it. Values with a
 * serializer save with their holder. Values with a sync codec reach the players that the sync predicate allows.
 */
public final class AttachmentType<T> {
    public static final ResourceKey<Registry<AttachmentType<?>>> REGISTRY_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(TTIds.MODID, "attachment_types"));

    final Function<ICapabilityProvider, T> defaultValue;
    final @Nullable Codec<T> codec;
    final Predicate<? super T> shouldSerialize;
    final boolean copyOnDeath;
    final @Nullable BiPredicate<Object, ServerPlayer> syncTo;
    final @Nullable StreamCodec<? super RegistryFriendlyByteBuf, T> syncCodec;

    private AttachmentType(Builder<T> builder) {
        this.defaultValue = builder.defaultValue;
        this.codec = builder.codec;
        this.shouldSerialize = builder.shouldSerialize;
        this.copyOnDeath = builder.copyOnDeath;
        this.syncTo = builder.syncTo;
        this.syncCodec = builder.syncCodec;
    }

    public static <T> Builder<T> builder(Supplier<T> defaultValue) {
        return new Builder<>(holder -> defaultValue.get());
    }

    public static <T> Builder<T> builder(Function<ICapabilityProvider, T> defaultValue) {
        return new Builder<>(defaultValue);
    }

    ResourceLocation id() {
        return AttachmentRegistry.id(this);
    }

    public static final class Builder<T> {
        private final Function<ICapabilityProvider, T> defaultValue;
        private @Nullable Codec<T> codec;
        private Predicate<? super T> shouldSerialize = value -> true;
        private boolean copyOnDeath;
        private @Nullable BiPredicate<Object, ServerPlayer> syncTo;
        private @Nullable StreamCodec<? super RegistryFriendlyByteBuf, T> syncCodec;

        private Builder(Function<ICapabilityProvider, T> defaultValue) {
            this.defaultValue = defaultValue;
        }

        public Builder<T> serialize(Codec<T> codec) {
            this.codec = codec;
            return this;
        }

        public Builder<T> serialize(Codec<T> codec, Predicate<? super T> shouldSerialize) {
            this.codec = codec;
            this.shouldSerialize = shouldSerialize;
            return this;
        }

        public Builder<T> copyOnDeath() {
            this.copyOnDeath = true;
            return this;
        }

        public Builder<T> sync(StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
            return sync((holder, player) -> true, codec);
        }

        /** Sends the value to each player for whom {@code to} holds. Its first argument is the holder. */
        public Builder<T> sync(
                BiPredicate<Object, ServerPlayer> to, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
            this.syncTo = to;
            this.syncCodec = codec;
            return this;
        }

        public AttachmentType<T> build() {
            if (copyOnDeath && codec == null) {
                throw new IllegalStateException("copyOnDeath needs a serializer");
            }
            return new AttachmentType<>(this);
        }
    }
}
