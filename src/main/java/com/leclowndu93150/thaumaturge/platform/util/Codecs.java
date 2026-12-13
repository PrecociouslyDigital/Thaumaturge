package com.leclowndu93150.thaumaturge.platform.util;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.RecordBuilder;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** The Codec.validate and MapCodec.validate methods of the newer DataFixerUpper that 1.21 ships. */
public final class Codecs {
    private Codecs() {}

    public static <A> Codec<A> validate(Codec<A> codec, Function<A, DataResult<A>> check) {
        return codec.flatXmap(check, check);
    }

    public static <A> MapCodec<A> validate(MapCodec<A> codec, Function<A, DataResult<A>> check) {
        return codec.flatXmap(check, check);
    }

    /** Codec.listOf(min, max) from newer DataFixerUpper: a list whose size must lie in [min, max]. */
    public static <E> Codec<List<E>> listOf(Codec<E> element, int min, int max) {
        return validate(
                element.listOf(),
                list -> list.size() >= min && list.size() <= max
                        ? DataResult.success(list)
                        : DataResult.error(() ->
                                "List has " + list.size() + " elements, expected between " + min + " and " + max));
    }

    /** Codec.dispatchedMap from newer DataFixerUpper: a map whose value codec depends on the key. */
    public static <K, V> Codec<Map<K, V>> dispatchedMap(
            Codec<K> keyCodec, Function<K, ? extends Codec<? extends V>> valueCodec) {
        return new Codec<>() {
            @Override
            public <T> DataResult<Pair<Map<K, V>, T>> decode(DynamicOps<T> ops, T input) {
                return ops.getMapEntries(input).flatMap(entries -> {
                    Map<K, V> result = new LinkedHashMap<>();
                    StringBuilder errors = new StringBuilder();
                    entries.accept((rawKey, rawValue) -> keyCodec.parse(ops, rawKey)
                            .flatMap(key ->
                                    valueCodec.apply(key).parse(ops, rawValue).map(value -> Pair.of(key, value)))
                            .get()
                            .ifLeft(pair -> result.put(pair.getFirst(), pair.getSecond()))
                            .ifRight(error -> errors.append(error.message()).append("; ")));
                    return errors.isEmpty()
                            ? DataResult.success(Pair.of(result, input))
                            : DataResult.error(errors::toString, Pair.of(result, input));
                });
            }

            @Override
            public <T> DataResult<T> encode(Map<K, V> input, DynamicOps<T> ops, T prefix) {
                RecordBuilder<T> builder = ops.mapBuilder();
                input.forEach((key, value) ->
                        builder.add(keyCodec.encodeStart(ops, key), encodeValue(valueCodec.apply(key), value, ops)));
                return builder.build(prefix);
            }

            @SuppressWarnings("unchecked")
            private <T> DataResult<T> encodeValue(Codec<? extends V> codec, V value, DynamicOps<T> ops) {
                return ((Codec<V>) codec).encodeStart(ops, value);
            }
        };
    }
}
