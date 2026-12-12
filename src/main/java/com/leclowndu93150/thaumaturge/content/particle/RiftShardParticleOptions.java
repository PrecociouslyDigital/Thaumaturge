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

public record RiftShardParticleOptions(float scale) implements PortParticleOptions {

    public static final MapCodec<RiftShardParticleOptions> CODEC = Codec.FLOAT
            .xmap(RiftShardParticleOptions::new, RiftShardParticleOptions::scale)
            .fieldOf("scale");

    public static final StreamCodec<ByteBuf, RiftShardParticleOptions> STREAM_CODEC =
            ByteBufCodecs.FLOAT.map(RiftShardParticleOptions::new, RiftShardParticleOptions::scale);

    @Override
    public ParticleType<?> getType() {
        return TTParticles.RIFT_SHARD.get();
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buf) {
        STREAM_CODEC.encode(buf, this);
    }

    @Override
    public String writeToString() {
        return this.getType() + "[scale=" + this.scale + "]";
    }
}
