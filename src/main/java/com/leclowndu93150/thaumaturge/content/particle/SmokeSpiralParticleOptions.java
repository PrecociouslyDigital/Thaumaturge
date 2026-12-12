package com.leclowndu93150.thaumaturge.content.particle;

import com.leclowndu93150.thaumaturge.platform.codec.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.leclowndu93150.thaumaturge.registry.TTParticles;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;

public record SmokeSpiralParticleOptions(float radius, int start, int minY, float r, float g, float b)
        implements ParticleOptions {

    public static final MapCodec<SmokeSpiralParticleOptions> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                    Codec.FLOAT.fieldOf("radius").forGetter(SmokeSpiralParticleOptions::radius),
                    Codec.INT.fieldOf("start").forGetter(SmokeSpiralParticleOptions::start),
                    Codec.INT.fieldOf("min_y").forGetter(SmokeSpiralParticleOptions::minY),
                    Codec.FLOAT.fieldOf("r").forGetter(SmokeSpiralParticleOptions::r),
                    Codec.FLOAT.fieldOf("g").forGetter(SmokeSpiralParticleOptions::g),
                    Codec.FLOAT.fieldOf("b").forGetter(SmokeSpiralParticleOptions::b))
            .apply(inst, SmokeSpiralParticleOptions::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, SmokeSpiralParticleOptions> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.FLOAT,
                    SmokeSpiralParticleOptions::radius,
                    ByteBufCodecs.VAR_INT,
                    SmokeSpiralParticleOptions::start,
                    ByteBufCodecs.VAR_INT,
                    SmokeSpiralParticleOptions::minY,
                    ByteBufCodecs.FLOAT,
                    SmokeSpiralParticleOptions::r,
                    ByteBufCodecs.FLOAT,
                    SmokeSpiralParticleOptions::g,
                    ByteBufCodecs.FLOAT,
                    SmokeSpiralParticleOptions::b,
                    SmokeSpiralParticleOptions::new);

    @Override
    public ParticleType<?> getType() {
        return TTParticles.SMOKE_SPIRAL.get();
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buf) {
        STREAM_CODEC.encode(new RegistryFriendlyByteBuf(buf, RegistryAccess.EMPTY), this);
    }

    @Override
    public String writeToString() {
        return this.getType() + "[radius=" + this.radius + ",start=" + this.start + ",minY=" + this.minY + ",r="
                + this.r + ",g=" + this.g + ",b=" + this.b + "]";
    }
}
