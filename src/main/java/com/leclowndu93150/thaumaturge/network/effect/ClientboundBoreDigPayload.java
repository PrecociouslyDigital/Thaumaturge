package com.leclowndu93150.thaumaturge.network.effect;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.codec.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.leclowndu93150.thaumaturge.platform.codec.VanillaStreamCodecs;
import com.leclowndu93150.thaumaturge.platform.network.CustomPacketPayload;
import net.minecraft.core.BlockPos;

public record ClientboundBoreDigPayload(BlockPos target, int boreEntityId, BlockPos borePos, int delay)
        implements CustomPacketPayload {
    public static final Type<ClientboundBoreDigPayload> TYPE = new Type<>(TTIds.rl("bore_dig"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundBoreDigPayload> STREAM_CODEC =
            StreamCodec.composite(
                    VanillaStreamCodecs.BLOCK_POS,
                    ClientboundBoreDigPayload::target,
                    ByteBufCodecs.VAR_INT,
                    ClientboundBoreDigPayload::boreEntityId,
                    VanillaStreamCodecs.BLOCK_POS,
                    ClientboundBoreDigPayload::borePos,
                    ByteBufCodecs.VAR_INT,
                    ClientboundBoreDigPayload::delay,
                    ClientboundBoreDigPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
