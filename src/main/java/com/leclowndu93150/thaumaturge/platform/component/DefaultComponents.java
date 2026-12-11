package com.leclowndu93150.thaumaturge.platform.component;

import org.jetbrains.annotations.Nullable;

/**
 * An item whose stacks carry component values without storing them. 1.21 sets these with
 * {@code Item.Properties.component}. 1.20.1 properties have no components, so the item answers instead.
 */
public interface DefaultComponents {
    <T> @Nullable T defaultComponent(DataComponentType<T> type);
}
