package com.leclowndu93150.thaumaturge.network.effect;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.leclowndu93150.thaumaturge.platform.codec.VanillaStreamCodecs;
import com.leclowndu93150.thaumaturge.platform.network.CustomPacketPayload;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.ResourceLocation;

public record ClientboundSpawnParticlePayload(
        ParticleOptions options, double x, double y, double z, double vx, double vy, double vz)
        implements CustomPacketPayload {
    public static final Type<ClientboundSpawnParticlePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TTIds.MODID, "spawn_particle"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundSpawnParticlePayload> STREAM_CODEC =
            StreamCodec.of(
                    (buf, p) -> {
                        VanillaStreamCodecs.PARTICLE.encode(buf, p.options());
                        buf.writeDouble(p.x());
                        buf.writeDouble(p.y());
                        buf.writeDouble(p.z());
                        buf.writeDouble(p.vx());
                        buf.writeDouble(p.vy());
                        buf.writeDouble(p.vz());
                    },
                    buf -> new ClientboundSpawnParticlePayload(
                            VanillaStreamCodecs.PARTICLE.decode(buf),
                            buf.readDouble(),
                            buf.readDouble(),
                            buf.readDouble(),
                            buf.readDouble(),
                            buf.readDouble(),
                            buf.readDouble()));

    public ClientboundSpawnParticlePayload(ParticleOptions options, double x, double y, double z) {
        this(options, x, y, z, 0.0, 0.0, 0.0);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
