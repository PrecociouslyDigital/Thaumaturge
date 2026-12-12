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

public record CrackShardParticleOptions(int color, int variant, float scale, int age) implements ParticleOptions {

    public static final MapCodec<CrackShardParticleOptions> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                    Codec.INT.fieldOf("color").forGetter(CrackShardParticleOptions::color),
                    Codec.INT.fieldOf("variant").forGetter(CrackShardParticleOptions::variant),
                    Codec.FLOAT.fieldOf("scale").forGetter(CrackShardParticleOptions::scale),
                    Codec.INT.fieldOf("age").forGetter(CrackShardParticleOptions::age))
            .apply(inst, CrackShardParticleOptions::new));

    public static final StreamCodec<FriendlyByteBuf, CrackShardParticleOptions> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.INT,
                    CrackShardParticleOptions::color,
                    ByteBufCodecs.VAR_INT,
                    CrackShardParticleOptions::variant,
                    ByteBufCodecs.FLOAT,
                    CrackShardParticleOptions::scale,
                    ByteBufCodecs.VAR_INT,
                    CrackShardParticleOptions::age,
                    CrackShardParticleOptions::new);

    @Override
    public ParticleType<?> getType() {
        return TTParticles.CRACK_SHARD.get();
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buf) {
        STREAM_CODEC.encode(buf, this);
    }

    @Override
    public String writeToString() {
        return BuiltInRegistries.PARTICLE_TYPE.getId(this.getType()) + " " + this.color + " " + this.variant
                + " " + this.scale + " " + this.age;
    }
}
