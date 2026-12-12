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

public record BoltParticleOptions(
        double targetX, double targetY, double targetZ, float r, float g, float b, float width)
        implements PortParticleOptions {
    public static final MapCodec<BoltParticleOptions> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Codec.DOUBLE.fieldOf("target_x").forGetter(BoltParticleOptions::targetX),
                    Codec.DOUBLE.fieldOf("target_y").forGetter(BoltParticleOptions::targetY),
                    Codec.DOUBLE.fieldOf("target_z").forGetter(BoltParticleOptions::targetZ),
                    Codec.FLOAT.fieldOf("r").forGetter(BoltParticleOptions::r),
                    Codec.FLOAT.fieldOf("g").forGetter(BoltParticleOptions::g),
                    Codec.FLOAT.fieldOf("b").forGetter(BoltParticleOptions::b),
                    Codec.FLOAT.fieldOf("width").forGetter(BoltParticleOptions::width))
            .apply(instance, BoltParticleOptions::new));

    public static final StreamCodec<FriendlyByteBuf, BoltParticleOptions> STREAM_CODEC = StreamCodec.of(
            (buf, o) -> {
                buf.writeDouble(o.targetX());
                buf.writeDouble(o.targetY());
                buf.writeDouble(o.targetZ());
                buf.writeFloat(o.r());
                buf.writeFloat(o.g());
                buf.writeFloat(o.b());
                buf.writeFloat(o.width());
            },
            buf -> new BoltParticleOptions(
                    buf.readDouble(),
                    buf.readDouble(),
                    buf.readDouble(),
                    buf.readFloat(),
                    buf.readFloat(),
                    buf.readFloat(),
                    buf.readFloat()));

    @Override
    public ParticleType<?> getType() {
        return TTParticles.BOLT.get();
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buf) {
        STREAM_CODEC.encode(buf, this);
    }

    @Override
    public String writeToString() {
        return BuiltInRegistries.PARTICLE_TYPE.getId(this.getType()) + " " + this.targetX + " " + this.targetY + " "
                + this.targetZ + " " + this.r + " " + this.g + " " + this.b + " " + this.width;
    }
}
