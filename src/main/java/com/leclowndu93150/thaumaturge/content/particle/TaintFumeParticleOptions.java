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

public record TaintFumeParticleOptions(int color, float scale) implements PortParticleOptions {

    public static final int RANDOM_COLOR = -1;

    public static final MapCodec<TaintFumeParticleOptions> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                    Codec.INT.fieldOf("color").forGetter(TaintFumeParticleOptions::color),
                    Codec.FLOAT.fieldOf("scale").forGetter(TaintFumeParticleOptions::scale))
            .apply(inst, TaintFumeParticleOptions::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, TaintFumeParticleOptions> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.INT,
                    TaintFumeParticleOptions::color,
                    ByteBufCodecs.FLOAT,
                    TaintFumeParticleOptions::scale,
                    TaintFumeParticleOptions::new);

    @Override
    public ParticleType<?> getType() {
        return TTParticles.TAINT_FUME.get();
    }
}
