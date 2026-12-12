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

public record SlimyBubbleParticleOptions(int color, float alpha, float scale, int age) implements ParticleOptions {

    public static final MapCodec<SlimyBubbleParticleOptions> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                    Codec.INT.fieldOf("color").forGetter(SlimyBubbleParticleOptions::color),
                    Codec.FLOAT.fieldOf("alpha").forGetter(SlimyBubbleParticleOptions::alpha),
                    Codec.FLOAT.fieldOf("scale").forGetter(SlimyBubbleParticleOptions::scale),
                    Codec.INT.fieldOf("age").forGetter(SlimyBubbleParticleOptions::age))
            .apply(inst, SlimyBubbleParticleOptions::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, SlimyBubbleParticleOptions> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.INT,
                    SlimyBubbleParticleOptions::color,
                    ByteBufCodecs.FLOAT,
                    SlimyBubbleParticleOptions::alpha,
                    ByteBufCodecs.FLOAT,
                    SlimyBubbleParticleOptions::scale,
                    ByteBufCodecs.VAR_INT,
                    SlimyBubbleParticleOptions::age,
                    SlimyBubbleParticleOptions::new);

    @Override
    public ParticleType<?> getType() {
        return TTParticles.SLIMY_BUBBLE.get();
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buf) {
        STREAM_CODEC.encode(new RegistryFriendlyByteBuf(buf, RegistryAccess.EMPTY), this);
    }

    @Override
    public String writeToString() {
        return this.getType() + "[color=" + this.color + ",alpha=" + this.alpha + ",scale=" + this.scale + ",age="
                + this.age + "]";
    }
}
