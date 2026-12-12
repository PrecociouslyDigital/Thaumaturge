package com.leclowndu93150.thaumaturge.platform.component;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.leclowndu93150.thaumaturge.platform.CurrentRegistries;
import com.mojang.serialization.DynamicOps;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Stores a mod component in the stack's tag under the component id, encoded with the component's codec. */
final class TagStorage<T> implements ComponentStorage<T> {
    private static final Cache<Tag, Optional<Object>> DECODED =
            CacheBuilder.newBuilder().weakKeys().maximumSize(8192).build();

    private final DataComponentType<T> type;

    TagStorage(DataComponentType<T> type) {
        this.type = type;
    }

    @Override
    public @Nullable T get(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        Tag stored = tag == null ? null : tag.get(key());
        return stored == null ? null : decode(stored);
    }

    @Override
    public void set(ItemStack stack, T value) {
        stack.getOrCreateTag().put(key(), encode(value));
    }

    @Override
    public void remove(ItemStack stack) {
        stack.removeTagKey(key());
    }

    private String key() {
        return type.id().toString();
    }

    private Tag encode(T value) {
        return type.codec().encodeStart(ops(), value).getOrThrow(false, message -> {
            throw new IllegalArgumentException("Cannot store " + value + " as " + type + ": " + message);
        });
    }

    @SuppressWarnings("unchecked")
    private @Nullable T decode(Tag stored) {
        try {
            return (T) DECODED.get(
                            stored,
                            () -> type.codec().parse(ops(), stored).result().map(value -> value))
                    .orElse(null);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Cannot read " + type + " from " + stored, e.getCause());
        }
    }

    private static DynamicOps<Tag> ops() {
        return CurrentRegistries.find()
                .<DynamicOps<Tag>>map(registries -> RegistryOps.create(NbtOps.INSTANCE, registries))
                .orElse(NbtOps.INSTANCE);
    }
}
