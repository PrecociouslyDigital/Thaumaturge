package com.leclowndu93150.thaumaturge.content.particle;

import com.leclowndu93150.thaumaturge.platform.codec.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.leclowndu93150.thaumaturge.registry.TTParticles;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;

public record BubbleParticleOptions(int color, float alpha, float scale, int age, float buoyancy, boolean droplet)
        implements ParticleOptions {

    public static final MapCodec<BubbleParticleOptions> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                    Codec.INT.fieldOf("color").forGetter(BubbleParticleOptions::color),
                    Codec.FLOAT.fieldOf("alpha").forGetter(BubbleParticleOptions::alpha),
                    Codec.FLOAT.fieldOf("scale").forGetter(BubbleParticleOptions::scale),
                    Codec.INT.fieldOf("age").forGetter(BubbleParticleOptions::age),
                    Codec.FLOAT.fieldOf("buoyancy").forGetter(BubbleParticleOptions::buoyancy),
                    Codec.BOOL.fieldOf("droplet").forGetter(BubbleParticleOptions::droplet))
            .apply(inst, BubbleParticleOptions::new));

    public static final StreamCodec<FriendlyByteBuf, BubbleParticleOptions> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.INT,
                    BubbleParticleOptions::color,
                    ByteBufCodecs.FLOAT,
                    BubbleParticleOptions::alpha,
                    ByteBufCodecs.FLOAT,
                    BubbleParticleOptions::scale,
                    ByteBufCodecs.VAR_INT,
                    BubbleParticleOptions::age,
                    ByteBufCodecs.FLOAT,
                    BubbleParticleOptions::buoyancy,
                    ByteBufCodecs.BOOL,
                    BubbleParticleOptions::droplet,
                    BubbleParticleOptions::new);

    @Override
    public ParticleType<?> getType() {
        return TTParticles.BUBBLE.get();
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buf) {
        STREAM_CODEC.encode(buf, this);
    }

    @Override
    public String writeToString() {
        return BuiltInRegistries.PARTICLE_TYPE.getId(this.getType()) + " " + this.color + " " + this.alpha
                + " " + this.scale + " " + this.age + " " + this.buoyancy + " " + this.droplet;
    }
}
