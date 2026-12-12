package com.leclowndu93150.thaumaturge.content.particle;

import com.leclowndu93150.thaumaturge.platform.codec.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.leclowndu93150.thaumaturge.platform.particles.PortParticleOptions;
import com.leclowndu93150.thaumaturge.registry.TTParticles;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;

public record AirGustParticleOptions(float scale) implements PortParticleOptions {

    public static final MapCodec<AirGustParticleOptions> CODEC = Codec.FLOAT
            .xmap(AirGustParticleOptions::new, AirGustParticleOptions::scale)
            .fieldOf("scale");

    public static final StreamCodec<ByteBuf, AirGustParticleOptions> STREAM_CODEC =
            ByteBufCodecs.FLOAT.map(AirGustParticleOptions::new, AirGustParticleOptions::scale);

    @Override
    public ParticleType<?> getType() {
        return TTParticles.AIR_GUST.get();
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buf) {
        STREAM_CODEC.encode(buf, this);
    }

    @Override
    public String writeToString() {
        return BuiltInRegistries.PARTICLE_TYPE.getId(this.getType()) + " " + this.scale;
    }
}
