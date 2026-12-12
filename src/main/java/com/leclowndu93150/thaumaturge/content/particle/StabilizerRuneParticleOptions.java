package com.leclowndu93150.thaumaturge.content.particle;

import com.leclowndu93150.thaumaturge.platform.codec.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.leclowndu93150.thaumaturge.platform.particles.PortParticleOptions;
import com.leclowndu93150.thaumaturge.registry.TTParticles;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;

public record StabilizerRuneParticleOptions(int life) implements PortParticleOptions {

    public static final MapCodec<StabilizerRuneParticleOptions> CODEC = Codec.INT
            .xmap(StabilizerRuneParticleOptions::new, StabilizerRuneParticleOptions::life)
            .fieldOf("life");

    public static final StreamCodec<ByteBuf, StabilizerRuneParticleOptions> STREAM_CODEC =
            ByteBufCodecs.VAR_INT.map(StabilizerRuneParticleOptions::new, StabilizerRuneParticleOptions::life);

    @Override
    public ParticleType<?> getType() {
        return TTParticles.STABILIZER_RUNE.get();
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buf) {
        STREAM_CODEC.encode(buf, this);
    }

    @Override
    public String writeToString() {
        return this.getType() + "[life=" + this.life + "]";
    }
}
