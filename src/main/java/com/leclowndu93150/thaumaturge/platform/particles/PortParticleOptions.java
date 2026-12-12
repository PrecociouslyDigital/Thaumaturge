package com.leclowndu93150.thaumaturge.platform.particles;

import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;

/** Particle options written against 1.21, which only answer getType(). The type's codecs write them for 1.20.1. */
public interface PortParticleOptions extends ParticleOptions {
    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    default void writeToNetwork(FriendlyByteBuf buffer) {
        ((PortParticleType) getType()).streamCodec().encode(RegistryFriendlyByteBuf.of(buffer), this);
    }

    @Override
    default String writeToString() {
        return String.valueOf(BuiltInRegistries.PARTICLE_TYPE.getKey(getType()));
    }
}
