package com.leclowndu93150.thaumaturge.platform.particles;

import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.FriendlyByteBuf;

/**
 * A particle type written against 1.21: a MapCodec and a StreamCodec. 1.20.1 wants a Codec and a Deserializer, which
 * this builds from them. The /particle command reads the options as SNBT.
 */
public abstract class PortParticleType<T extends ParticleOptions> extends ParticleType<T> {
    protected PortParticleType(boolean overrideLimiter) {
        super(overrideLimiter, new Deserializer<>());
    }

    public abstract MapCodec<T> mapCodec();

    public abstract StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec();

    @Override
    public Codec<T> codec() {
        return mapCodec().codec();
    }

    private static final class Deserializer<T extends ParticleOptions> implements ParticleOptions.Deserializer<T> {
        @Override
        public T fromCommand(ParticleType<T> type, StringReader reader) throws CommandSyntaxException {
            reader.expect(' ');
            CompoundTag tag = new TagParser(reader).readStruct();
            return type.codec().parse(NbtOps.INSTANCE, tag).getOrThrow(false, message -> {});
        }

        @Override
        public T fromNetwork(ParticleType<T> type, FriendlyByteBuf buffer) {
            return ((PortParticleType<T>) type).streamCodec().decode(RegistryFriendlyByteBuf.of(buffer));
        }
    }
}
