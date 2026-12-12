package com.leclowndu93150.thaumaturge.platform.component;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

/**
 * Component values that every stack of an item carries without storing them. 1.21 sets these with
 * {@code Item.Properties.component}. 1.20.1 properties have no components, so they are kept here per properties
 * object and handed to the item that the properties build.
 */
public final class ItemComponents {
    private static final Map<Item.Properties, Map<DataComponentType<?>, Object>> BY_PROPERTIES =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Item, Map<DataComponentType<?>, Object>> BY_ITEM = new ConcurrentHashMap<>();

    private ItemComponents() {}

    public static <T> Item.Properties component(Item.Properties properties, DataComponentType<T> type, T value) {
        BY_PROPERTIES.computeIfAbsent(properties, key -> new HashMap<>()).put(type, value);
        return properties;
    }

    /** Called when an item is built from its properties. */
    public static void bind(Item item, Item.Properties properties) {
        Map<DataComponentType<?>, Object> values = BY_PROPERTIES.get(properties);
        if (values != null) {
            BY_ITEM.put(item, Map.copyOf(values));
        }
    }

    @SuppressWarnings("unchecked")
    static <T> @Nullable T get(Item item, DataComponentType<T> type) {
        Map<DataComponentType<?>, Object> values = BY_ITEM.get(item);
        return values == null ? null : (T) values.get(type);
    }
}
