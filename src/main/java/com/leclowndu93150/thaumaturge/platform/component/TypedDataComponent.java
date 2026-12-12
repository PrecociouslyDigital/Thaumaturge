package com.leclowndu93150.thaumaturge.platform.component;

import net.minecraft.world.item.ItemStack;

/** A component type with its value. */
public record TypedDataComponent<T>(DataComponentType<T> type, T value) {
    public void applyTo(ItemStack stack) {
        Components.set(stack, type, value);
    }
}
