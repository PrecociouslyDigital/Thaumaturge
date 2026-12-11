package com.leclowndu93150.thaumaturge.content.particle;

import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.leclowndu93150.thaumaturge.registry.TTParticles;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public record BoreDebrisParticleOptions(
        BlockState state, int targetEntityId, double tx, double ty, double tz, double sx, double sy, double sz)
        implements ParticleOptions {
    public static final int NO_ENTITY = -1;
    private static final Codec<BlockState> BLOCK_STATE_CODEC = Codec.either(
                    BlockState.CODEC,
                    BuiltInRegistries.BLOCK.byNameCodec().xmap(Block::defaultBlockState, BlockState::getBlock))
            .xmap(either -> either.map(state -> state, state -> state), Either::left);

    public static final MapCodec<BoreDebrisParticleOptions> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                    BLOCK_STATE_CODEC.fieldOf("block_state").forGetter(BoreDebrisParticleOptions::state),
                    Codec.INT.fieldOf("target_entity_id").forGetter(BoreDebrisParticleOptions::targetEntityId),
                    Codec.DOUBLE.fieldOf("tx").forGetter(BoreDebrisParticleOptions::tx),
                    Codec.DOUBLE.fieldOf("ty").forGetter(BoreDebrisParticleOptions::ty),
                    Codec.DOUBLE.fieldOf("tz").forGetter(BoreDebrisParticleOptions::tz),
                    Codec.DOUBLE.fieldOf("sx").forGetter(BoreDebrisParticleOptions::sx),
                    Codec.DOUBLE.fieldOf("sy").forGetter(BoreDebrisParticleOptions::sy),
                    Codec.DOUBLE.fieldOf("sz").forGetter(BoreDebrisParticleOptions::sz))
            .apply(inst, BoreDebrisParticleOptions::new));

    public static final StreamCodec<FriendlyByteBuf, BoreDebrisParticleOptions> STREAM_CODEC = StreamCodec.of(
            (buf, o) -> {
                buf.writeVarInt(Block.getId(o.state()));
                buf.writeVarInt(o.targetEntityId());
                buf.writeDouble(o.tx());
                buf.writeDouble(o.ty());
                buf.writeDouble(o.tz());
                buf.writeDouble(o.sx());
                buf.writeDouble(o.sy());
                buf.writeDouble(o.sz());
            },
            buf -> new BoreDebrisParticleOptions(
                    Block.stateById(buf.readVarInt()),
                    buf.readVarInt(),
                    buf.readDouble(),
                    buf.readDouble(),
                    buf.readDouble(),
                    buf.readDouble(),
                    buf.readDouble(),
                    buf.readDouble()));

    public BoreDebrisParticleOptions(
            BlockState state, double tx, double ty, double tz, double sx, double sy, double sz) {
        this(state, NO_ENTITY, tx, ty, tz, sx, sy, sz);
    }

    @Override
    public ParticleType<?> getType() {
        return TTParticles.BORE_DEBRIS.get();
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buf) {
        STREAM_CODEC.encode(buf, this);
    }

    @Override
    public String writeToString() {
        return BuiltInRegistries.PARTICLE_TYPE.getId(this.getType()) + " " + this.state + " " + this.targetEntityId
                + " " + this.tx + " " + this.ty + " " + this.tz + " " + this.sx + " " + this.sy + " " + this.sz;
    }
}
