package com.leclowndu93150.thaumaturge.platform.component;

import com.leclowndu93150.thaumaturge.platform.registries.DeferredHolder;
import java.util.function.BiFunction;
import java.util.function.UnaryOperator;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Reads and writes {@link DataComponentType} values on item stacks. Each method mirrors the 1.21 {@code ItemStack}
 * method of the same name. Values live in the stack's tag under the component id.
 */
public final class Components {
    private Components() {}

    public static <T> @Nullable T get(ItemStack stack, DataComponentType<T> type) {
        T stored = type.storage().get(stack);
        if (stored == null) {
            return stack.getItem() instanceof DefaultComponents defaults
                    ? defaults.defaultComponent(type)
                    : ItemComponents.get(stack.getItem(), type);
        }
        return stored;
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
            type.storage().remove(stack);
        } else {
            type.storage().set(stack, value);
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
}
