package com.leclowndu93150.thaumaturge.content.particle;

import com.leclowndu93150.thaumaturge.platform.codec.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.leclowndu93150.thaumaturge.platform.particles.PortParticleOptions;
import com.leclowndu93150.thaumaturge.registry.TTParticles;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleType;

public record NitorCoreParticleOptions(float r, float g, float b) implements PortParticleOptions {
    public static final MapCodec<NitorCoreParticleOptions> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                    Codec.FLOAT.fieldOf("r").forGetter(NitorCoreParticleOptions::r),
                    Codec.FLOAT.fieldOf("g").forGetter(NitorCoreParticleOptions::g),
                    Codec.FLOAT.fieldOf("b").forGetter(NitorCoreParticleOptions::b))
            .apply(inst, NitorCoreParticleOptions::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, NitorCoreParticleOptions> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.FLOAT,
                    NitorCoreParticleOptions::r,
                    ByteBufCodecs.FLOAT,
                    NitorCoreParticleOptions::g,
                    ByteBufCodecs.FLOAT,
                    NitorCoreParticleOptions::b,
                    NitorCoreParticleOptions::new);

    @Override
    public ParticleType<?> getType() {
        return TTParticles.NITOR_CORE.get();
    }
}
