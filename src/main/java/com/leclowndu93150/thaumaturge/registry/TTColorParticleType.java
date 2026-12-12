package com.leclowndu93150.thaumaturge.registry;

import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.leclowndu93150.thaumaturge.platform.particles.ColorParticleOption;
import com.leclowndu93150.thaumaturge.platform.particles.PortParticleType;
import com.mojang.serialization.MapCodec;

public final class TTColorParticleType extends PortParticleType<ColorParticleOption> {

    public TTColorParticleType() {
        super(false);
    }

    @Override
    public MapCodec<ColorParticleOption> mapCodec() {
        return ColorParticleOption.codec(this);
    }

    @Override
    public StreamCodec<? super RegistryFriendlyByteBuf, ColorParticleOption> streamCodec() {
        return ColorParticleOption.streamCodec(this);
    }
}
