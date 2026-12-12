package com.leclowndu93150.thaumaturge.platform.component;

import com.leclowndu93150.thaumaturge.platform.codec.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.leclowndu93150.thaumaturge.platform.util.Codecs;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.world.item.ItemStack;

/** DataComponentPredicate from 1.21: matches stacks that carry every expected component value. */
public final class DataComponentPredicate {
    public static final DataComponentPredicate EMPTY = new DataComponentPredicate(List.of());
    public static final Codec<DataComponentPredicate> CODEC = Codecs.dispatchedMap(
                    DataComponentType.CODEC, DataComponentPredicate::valueCodec)
            .xmap(DataComponentPredicate::fromMap, DataComponentPredicate::toMap);
    public static final StreamCodec<RegistryFriendlyByteBuf, DataComponentPredicate> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC);

    private final List<TypedDataComponent<?>> expected;

    private DataComponentPredicate(List<TypedDataComponent<?>> expected) {
        this.expected = List.copyOf(expected);
    }

    public static Builder builder() {
        return new Builder();
    }

    public boolean test(ItemStack stack) {
        for (TypedDataComponent<?> component : expected) {
            if (!Objects.equals(Components.get(stack, component.type()), component.value())) {
                return false;
            }
        }
        return true;
    }

    public boolean alwaysMatches() {
        return expected.isEmpty();
    }

    public DataComponentPatch asPatch() {
        DataComponentPatch.Builder patch = DataComponentPatch.builder();
        expected.forEach(patch::set);
        return patch.build();
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof DataComponentPredicate predicate && expected.equals(predicate.expected);
    }

    @Override
    public int hashCode() {
        return expected.hashCode();
    }

    @SuppressWarnings("unchecked")
    private static Codec<Object> valueCodec(DataComponentType<?> type) {
        return (Codec<Object>) type.codec();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static DataComponentPredicate fromMap(Map<DataComponentType<?>, Object> values) {
        List<TypedDataComponent<?>> expected = new ArrayList<>();
        values.forEach((type, value) -> expected.add(new TypedDataComponent(type, value)));
        return new DataComponentPredicate(expected);
    }

    private static Map<DataComponentType<?>, Object> toMap(DataComponentPredicate predicate) {
        Map<DataComponentType<?>, Object> values = new java.util.LinkedHashMap<>();
        predicate.expected.forEach(component -> values.put(component.type(), component.value()));
        return values;
    }

    public static final class Builder {
        private final List<TypedDataComponent<?>> expected = new ArrayList<>();

        public <T> Builder expect(DataComponentType<? super T> type, T value) {
            expected.add(typed(type, value));
            return this;
        }

        @SuppressWarnings({"unchecked", "rawtypes"})
        private static TypedDataComponent<?> typed(DataComponentType<?> type, Object value) {
            return new TypedDataComponent(type, value);
        }

        public DataComponentPredicate build() {
            return expected.isEmpty() ? EMPTY : new DataComponentPredicate(expected);
        }
    }
}
