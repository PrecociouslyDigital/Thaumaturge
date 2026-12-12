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

public record LightningFlashParticleOptions(int color, float alpha, float scale) implements PortParticleOptions {

    public static final MapCodec<LightningFlashParticleOptions> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                    Codec.INT.fieldOf("color").forGetter(LightningFlashParticleOptions::color),
                    Codec.FLOAT.fieldOf("alpha").forGetter(LightningFlashParticleOptions::alpha),
                    Codec.FLOAT.fieldOf("scale").forGetter(LightningFlashParticleOptions::scale))
            .apply(inst, LightningFlashParticleOptions::new));

    public static final StreamCodec<FriendlyByteBuf, LightningFlashParticleOptions> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.INT,
                    LightningFlashParticleOptions::color,
                    ByteBufCodecs.FLOAT,
                    LightningFlashParticleOptions::alpha,
                    ByteBufCodecs.FLOAT,
                    LightningFlashParticleOptions::scale,
                    LightningFlashParticleOptions::new);

    @Override
    public ParticleType<?> getType() {
        return TTParticles.LIGHTNING_FLASH.get();
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buf) {
        STREAM_CODEC.encode(buf, this);
    }

    @Override
    public String writeToString() {
        return BuiltInRegistries.PARTICLE_TYPE.getId(this.getType()) + " " + this.color + " " + this.alpha + " "
                + this.scale;
    }
}
