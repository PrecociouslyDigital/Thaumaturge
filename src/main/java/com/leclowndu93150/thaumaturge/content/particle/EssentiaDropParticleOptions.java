package com.leclowndu93150.thaumaturge.content.particle;

import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.leclowndu93150.thaumaturge.platform.particles.PortParticleOptions;
import com.leclowndu93150.thaumaturge.registry.TTParticles;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;

public record EssentiaDropParticleOptions(int color, float alpha) implements PortParticleOptions {
    public static final MapCodec<EssentiaDropParticleOptions> CODEC =
            RecordCodecBuilder.mapCodec(instance -> instance.group(
                            Codec.INT.fieldOf("color").forGetter(EssentiaDropParticleOptions::color),
                            Codec.FLOAT.fieldOf("alpha").forGetter(EssentiaDropParticleOptions::alpha))
                    .apply(instance, EssentiaDropParticleOptions::new));

    public static final StreamCodec<FriendlyByteBuf, EssentiaDropParticleOptions> STREAM_CODEC = StreamCodec.of(
            (buf, data) -> {
                buf.writeInt(data.color);
                buf.writeFloat(data.alpha);
            },
            buf -> new EssentiaDropParticleOptions(buf.readInt(), buf.readFloat()));

    @Override
    public ParticleType<?> getType() {
        return TTParticles.ESSENTIA_DROP.get();
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buf) {
        STREAM_CODEC.encode(buf, this);
    }

    @Override
    public String writeToString() {
        return BuiltInRegistries.PARTICLE_TYPE.getId(this.getType()) + " " + this.color + " " + this.alpha;
    }
}
