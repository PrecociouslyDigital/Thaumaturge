package com.leclowndu93150.thaumaturge.registry;

import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.leclowndu93150.thaumaturge.platform.particles.PortParticleType;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleOptions;

public final class TTParticleType<T extends ParticleOptions> extends PortParticleType<T> {
    private final MapCodec<T> codec;
    private final StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec;

    public TTParticleType(MapCodec<T> codec, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
        super(false);
        this.codec = codec;
        this.streamCodec = streamCodec;
    }

    @Override
    public MapCodec<T> mapCodec() {
        return codec;
    }

    @Override
    public StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec() {
        return streamCodec;
    }
}
