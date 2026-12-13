package com.leclowndu93150.thaumaturge.platform.component;

import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Where a component's value lives on a 1.20.1 stack: under its own key in the tag, or in vanilla's own tag keys. */
interface ComponentStorage<T> {
    @Nullable
    T get(ItemStack stack);

    void set(ItemStack stack, T value);

    void remove(ItemStack stack);
}
