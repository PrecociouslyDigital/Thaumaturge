package com.leclowndu93150.thaumaturge.platform.component;

import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** BlockEntity.DataComponentInput from 1.21: the components of the stack a block entity was placed from. */
public interface DataComponentInput {
    <T> @Nullable T get(DataComponentType<T> type);

    default <T> T getOrDefault(DataComponentType<? extends T> type, T fallback) {
        T value = get(type);
        return value != null ? value : fallback;
    }

    static DataComponentInput of(ItemStack stack) {
        return new DataComponentInput() {
            @Override
            public <T> @Nullable T get(DataComponentType<T> type) {
                return Components.get(stack, type);
            }
        };
    }
}
