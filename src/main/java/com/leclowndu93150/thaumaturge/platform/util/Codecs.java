package com.leclowndu93150.thaumaturge.platform.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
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
}
