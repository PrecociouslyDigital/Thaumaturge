package com.leclowndu93150.thaumaturge.platform.component;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** DataComponentMap from 1.21: a set of component values, such as the ones a block entity puts on its drop. */
public final class DataComponentMap implements Iterable<TypedDataComponent<?>> {
    public static final DataComponentMap EMPTY = new DataComponentMap(Map.of());

    private final Map<DataComponentType<?>, Object> values;

    private DataComponentMap(Map<DataComponentType<?>, Object> values) {
        this.values = values;
    }

    public static Builder builder() {
        return new Builder();
    }

    @SuppressWarnings("unchecked")
    public <T> @Nullable T get(DataComponentType<? extends T> type) {
        return (T) values.get(type);
    }

    public boolean has(DataComponentType<?> type) {
        return values.containsKey(type);
    }

    public int size() {
        return values.size();
    }

    public boolean isEmpty() {
        return values.isEmpty();
    }

    public void applyTo(ItemStack stack) {
        forEach(component -> component.applyTo(stack));
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public Iterator<TypedDataComponent<?>> iterator() {
        List<TypedDataComponent<?>> components = new ArrayList<>();
        values.forEach((type, value) -> components.add(new TypedDataComponent(type, value)));
        return components.iterator();
    }

    public static final class Builder {
        private final Map<DataComponentType<?>, Object> values = new LinkedHashMap<>();

        public <T> Builder set(DataComponentType<T> type, @Nullable T value) {
            if (value == null) {
                values.remove(type);
            } else {
                values.put(type, value);
            }
            return this;
        }

        public Builder addAll(DataComponentMap map) {
            values.putAll(map.values);
            return this;
        }

        public DataComponentMap build() {
            return values.isEmpty() ? EMPTY : new DataComponentMap(new LinkedHashMap<>(values));
        }
    }
}
