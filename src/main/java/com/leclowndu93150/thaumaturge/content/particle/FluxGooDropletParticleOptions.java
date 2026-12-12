package com.leclowndu93150.thaumaturge.content.particle;

import com.leclowndu93150.thaumaturge.platform.codec.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.leclowndu93150.thaumaturge.platform.particles.PortParticleOptions;
import com.leclowndu93150.thaumaturge.registry.TTParticles;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;

public record FluxGooDropletParticleOptions(int color, float alpha, int lifetime) implements PortParticleOptions {
    public static final MapCodec<FluxGooDropletParticleOptions> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                    Codec.INT.fieldOf("color").forGetter(FluxGooDropletParticleOptions::color),
                    Codec.FLOAT.fieldOf("alpha").forGetter(FluxGooDropletParticleOptions::alpha),
                    Codec.INT.fieldOf("lifetime").forGetter(FluxGooDropletParticleOptions::lifetime))
            .apply(inst, FluxGooDropletParticleOptions::new));

    public static final StreamCodec<FriendlyByteBuf, FluxGooDropletParticleOptions> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.INT,
                    FluxGooDropletParticleOptions::color,
                    ByteBufCodecs.FLOAT,
                    FluxGooDropletParticleOptions::alpha,
                    ByteBufCodecs.VAR_INT,
                    FluxGooDropletParticleOptions::lifetime,
                    FluxGooDropletParticleOptions::new);

    @Override
    public ParticleType<?> getType() {
        return TTParticles.FLUX_GOO_DROPLET.get();
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buf) {
        STREAM_CODEC.encode(buf, this);
    }

    @Override
    public String writeToString() {
        return BuiltInRegistries.PARTICLE_TYPE.getId(this.getType()) + " " + this.color + " " + this.alpha + " "
                + this.lifetime;
    }
}
