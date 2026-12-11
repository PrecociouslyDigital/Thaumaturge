package com.leclowndu93150.thaumaturge.platform.component;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.leclowndu93150.thaumaturge.platform.CurrentRegistries;
import com.leclowndu93150.thaumaturge.platform.registries.DeferredHolder;
import com.mojang.serialization.DynamicOps;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.function.BiFunction;
import java.util.function.UnaryOperator;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Reads and writes {@link DataComponentType} values on item stacks. Each method mirrors the 1.21 {@code ItemStack}
 * method of the same name. Values live in the stack's tag under the component id.
 */
public final class Components {
    private static final Cache<Tag, Optional<Object>> DECODED =
            CacheBuilder.newBuilder().weakKeys().maximumSize(8192).build();

    private Components() {}

    public static <T> @Nullable T get(ItemStack stack, DataComponentType<T> type) {
        CompoundTag tag = stack.getTag();
        Tag stored = tag == null ? null : tag.get(key(type));
        if (stored == null) {
            return stack.getItem() instanceof DefaultComponents defaults ? defaults.defaultComponent(type) : null;
        }
        return decode(type, stored);
    }

    public static <T> @Nullable T get(
            ItemStack stack, DeferredHolder<DataComponentType<?>, DataComponentType<T>> type) {
        return get(stack, type.get());
    }

    public static <T> T getOrDefault(ItemStack stack, DataComponentType<T> type, T fallback) {
        T value = get(stack, type);
        return value != null ? value : fallback;
    }

    public static <T> T getOrDefault(
            ItemStack stack, DeferredHolder<DataComponentType<?>, DataComponentType<T>> type, T fallback) {
        return getOrDefault(stack, type.get(), fallback);
    }

    public static boolean has(ItemStack stack, DataComponentType<?> type) {
        return get(stack, type) != null;
    }

    public static boolean has(
            ItemStack stack, DeferredHolder<DataComponentType<?>, ? extends DataComponentType<?>> type) {
        return has(stack, type.get());
    }

    /** Stores the value, or removes the component when the value is null. Returns the previous value. */
    public static <T> @Nullable T set(ItemStack stack, DataComponentType<T> type, @Nullable T value) {
        T previous = get(stack, type);
        if (value == null) {
            stack.removeTagKey(key(type));
        } else {
            stack.getOrCreateTag().put(key(type), encode(type, value));
        }
        return previous;
    }

    public static <T> @Nullable T set(
            ItemStack stack, DeferredHolder<DataComponentType<?>, DataComponentType<T>> type, @Nullable T value) {
        return set(stack, type.get(), value);
    }

    public static <T> @Nullable T remove(ItemStack stack, DataComponentType<T> type) {
        return set(stack, type, null);
    }

    public static <T> @Nullable T remove(
            ItemStack stack, DeferredHolder<DataComponentType<?>, DataComponentType<T>> type) {
        return remove(stack, type.get());
    }

    public static <T> T update(ItemStack stack, DataComponentType<T> type, T fallback, UnaryOperator<T> change) {
        T updated = change.apply(getOrDefault(stack, type, fallback));
        set(stack, type, updated);
        return updated;
    }

    public static <T> T update(
            ItemStack stack,
            DeferredHolder<DataComponentType<?>, DataComponentType<T>> type,
            T fallback,
            UnaryOperator<T> change) {
        return update(stack, type.get(), fallback, change);
    }

    public static <T, U> T update(
            ItemStack stack, DataComponentType<T> type, T fallback, U argument, BiFunction<T, U, T> change) {
        return update(stack, type, fallback, value -> change.apply(value, argument));
    }

    public static <T, U> T update(
            ItemStack stack,
            DeferredHolder<DataComponentType<?>, DataComponentType<T>> type,
            T fallback,
            U argument,
            BiFunction<T, U, T> change) {
        return update(stack, type.get(), fallback, argument, change);
    }

    private static String key(DataComponentType<?> type) {
        return type.id().toString();
    }

    private static <T> Tag encode(DataComponentType<T> type, T value) {
        return type.codec().encodeStart(ops(), value).getOrThrow(false, message -> {
            throw new IllegalArgumentException("Cannot store " + value + " as " + type + ": " + message);
        });
    }

    @SuppressWarnings("unchecked")
    private static <T> @Nullable T decode(DataComponentType<T> type, Tag stored) {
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
