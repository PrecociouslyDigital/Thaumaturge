package com.leclowndu93150.thaumaturge.platform.codec;

import java.util.function.Function;

/** Reads and writes values of type {@code V} on buffers of type {@code B}. */
public interface StreamCodec<B, V> {
    V decode(B buf);

    void encode(B buf, V value);

    @FunctionalInterface
    interface Encoder<B, V> {
        void encode(B buf, V value);
    }

    @FunctionalInterface
    interface MemberEncoder<B, V> {
        void encode(V value, B buf);
    }

    @FunctionalInterface
    interface Decoder<B, V> {
        V decode(B buf);
    }

    @FunctionalInterface
    interface CodecOperation<B, S, T> {
        StreamCodec<B, T> apply(StreamCodec<B, S> codec);
    }

    static <B, V> StreamCodec<B, V> of(Encoder<B, V> encoder, Decoder<B, V> decoder) {
        return new StreamCodec<>() {
            @Override
            public V decode(B buf) {
                return decoder.decode(buf);
            }

            @Override
            public void encode(B buf, V value) {
                encoder.encode(buf, value);
            }
        };
    }

    static <B, V> StreamCodec<B, V> ofMember(MemberEncoder<B, V> encoder, Decoder<B, V> decoder) {
        return of((buf, value) -> encoder.encode(value, buf), decoder);
    }

    /** Writes nothing and always reads {@code value}. */
    static <B, V> StreamCodec<B, V> unit(V value) {
        return of(
                (buf, written) -> {
                    if (!value.equals(written)) {
                        throw new IllegalStateException("Unit codec for " + value + " cannot encode " + written);
                    }
                },
                buf -> value);
    }

    default <O> StreamCodec<B, O> apply(CodecOperation<B, V, O> operation) {
        return operation.apply(this);
    }

    /** Converts between {@code V} and {@code O} around this codec. */
    default <O> StreamCodec<B, O> map(Function<? super V, ? extends O> to, Function<? super O, ? extends V> from) {
        StreamCodec<B, V> self = this;
        return of((buf, value) -> self.encode(buf, from.apply(value)), buf -> to.apply(self.decode(buf)));
    }

    /** Adapts this codec to a buffer type that converts to {@code B}. */
    default <O> StreamCodec<O, V> mapStream(Function<O, ? extends B> toBuffer) {
        StreamCodec<B, V> self = this;
        return of((buf, value) -> self.encode(toBuffer.apply(buf), value), buf -> self.decode(toBuffer.apply(buf)));
    }

    /** Writes the value's key with this codec, then the value with the codec chosen by that key. */
    default <U> StreamCodec<B, U> dispatch(
            Function<? super U, ? extends V> keyOf,
            Function<? super V, ? extends StreamCodec<? super B, ? extends U>> codecOf) {
        StreamCodec<B, V> self = this;
        return of(
                (buf, value) -> {
                    V key = keyOf.apply(value);
                    self.encode(buf, key);
                    encodeUnchecked(codecOf.apply(key), buf, value);
                },
                buf -> codecOf.apply(self.decode(buf)).decode(buf));
    }

    @SuppressWarnings("unchecked")
    private static <B, U> void encodeUnchecked(StreamCodec<? super B, ? extends U> codec, B buf, U value) {
        ((StreamCodec<? super B, U>) codec).encode(buf, value);
    }

    @SuppressWarnings("unchecked")
    default <S extends B> StreamCodec<S, V> cast() {
        return (StreamCodec<S, V>) this;
    }

    /** Encodes each field in order. Overloads cover one to six fields. */
    static <B, C, T1> StreamCodec<B, C> composite(
            StreamCodec<? super B, T1> c1, Function<C, T1> g1, Function<T1, C> factory) {
        return of((buf, value) -> c1.encode(buf, g1.apply(value)), buf -> factory.apply(c1.decode(buf)));
    }

    static <B, C, T1, T2> StreamCodec<B, C> composite(
            StreamCodec<? super B, T1> c1,
            Function<C, T1> g1,
            StreamCodec<? super B, T2> c2,
            Function<C, T2> g2,
            Function2<T1, T2, C> factory) {
        return of(
                (buf, value) -> {
                    c1.encode(buf, g1.apply(value));
                    c2.encode(buf, g2.apply(value));
                },
                buf -> {
                    T1 v1 = c1.decode(buf);
                    T2 v2 = c2.decode(buf);
                    return factory.apply(v1, v2);
                });
    }

    static <B, C, T1, T2, T3> StreamCodec<B, C> composite(
            StreamCodec<? super B, T1> c1,
            Function<C, T1> g1,
            StreamCodec<? super B, T2> c2,
            Function<C, T2> g2,
            StreamCodec<? super B, T3> c3,
            Function<C, T3> g3,
            Function3<T1, T2, T3, C> factory) {
        return of(
                (buf, value) -> {
                    c1.encode(buf, g1.apply(value));
                    c2.encode(buf, g2.apply(value));
                    c3.encode(buf, g3.apply(value));
                },
                buf -> {
                    T1 v1 = c1.decode(buf);
                    T2 v2 = c2.decode(buf);
                    T3 v3 = c3.decode(buf);
                    return factory.apply(v1, v2, v3);
                });
    }

    static <B, C, T1, T2, T3, T4> StreamCodec<B, C> composite(
            StreamCodec<? super B, T1> c1,
            Function<C, T1> g1,
            StreamCodec<? super B, T2> c2,
            Function<C, T2> g2,
            StreamCodec<? super B, T3> c3,
            Function<C, T3> g3,
            StreamCodec<? super B, T4> c4,
            Function<C, T4> g4,
            Function4<T1, T2, T3, T4, C> factory) {
        return of(
                (buf, value) -> {
                    c1.encode(buf, g1.apply(value));
                    c2.encode(buf, g2.apply(value));
                    c3.encode(buf, g3.apply(value));
                    c4.encode(buf, g4.apply(value));
                },
                buf -> {
                    T1 v1 = c1.decode(buf);
                    T2 v2 = c2.decode(buf);
                    T3 v3 = c3.decode(buf);
                    T4 v4 = c4.decode(buf);
                    return factory.apply(v1, v2, v3, v4);
                });
    }

    static <B, C, T1, T2, T3, T4, T5> StreamCodec<B, C> composite(
            StreamCodec<? super B, T1> c1,
            Function<C, T1> g1,
            StreamCodec<? super B, T2> c2,
            Function<C, T2> g2,
            StreamCodec<? super B, T3> c3,
            Function<C, T3> g3,
            StreamCodec<? super B, T4> c4,
            Function<C, T4> g4,
            StreamCodec<? super B, T5> c5,
            Function<C, T5> g5,
            Function5<T1, T2, T3, T4, T5, C> factory) {
        return of(
                (buf, value) -> {
                    c1.encode(buf, g1.apply(value));
                    c2.encode(buf, g2.apply(value));
                    c3.encode(buf, g3.apply(value));
                    c4.encode(buf, g4.apply(value));
                    c5.encode(buf, g5.apply(value));
                },
                buf -> {
                    T1 v1 = c1.decode(buf);
                    T2 v2 = c2.decode(buf);
                    T3 v3 = c3.decode(buf);
                    T4 v4 = c4.decode(buf);
                    T5 v5 = c5.decode(buf);
                    return factory.apply(v1, v2, v3, v4, v5);
                });
    }

    static <B, C, T1, T2, T3, T4, T5, T6> StreamCodec<B, C> composite(
            StreamCodec<? super B, T1> c1,
            Function<C, T1> g1,
            StreamCodec<? super B, T2> c2,
            Function<C, T2> g2,
            StreamCodec<? super B, T3> c3,
            Function<C, T3> g3,
            StreamCodec<? super B, T4> c4,
            Function<C, T4> g4,
            StreamCodec<? super B, T5> c5,
            Function<C, T5> g5,
            StreamCodec<? super B, T6> c6,
            Function<C, T6> g6,
            Function6<T1, T2, T3, T4, T5, T6, C> factory) {
        return of(
                (buf, value) -> {
                    c1.encode(buf, g1.apply(value));
                    c2.encode(buf, g2.apply(value));
                    c3.encode(buf, g3.apply(value));
                    c4.encode(buf, g4.apply(value));
                    c5.encode(buf, g5.apply(value));
                    c6.encode(buf, g6.apply(value));
                },
                buf -> {
                    T1 v1 = c1.decode(buf);
                    T2 v2 = c2.decode(buf);
                    T3 v3 = c3.decode(buf);
                    T4 v4 = c4.decode(buf);
                    T5 v5 = c5.decode(buf);
                    T6 v6 = c6.decode(buf);
                    return factory.apply(v1, v2, v3, v4, v5, v6);
                });
    }

    @FunctionalInterface
    interface Function2<A, B, R> {
        R apply(A a, B b);
    }

    @FunctionalInterface
    interface Function3<A, B, C, R> {
        R apply(A a, B b, C c);
    }

    @FunctionalInterface
    interface Function4<A, B, C, D, R> {
        R apply(A a, B b, C c, D d);
    }

    @FunctionalInterface
    interface Function5<A, B, C, D, E, R> {
        R apply(A a, B b, C c, D d, E e);
    }

    @FunctionalInterface
    interface Function6<A, B, C, D, E, F, R> {
        R apply(A a, B b, C c, D d, E e, F f);
    }
}
