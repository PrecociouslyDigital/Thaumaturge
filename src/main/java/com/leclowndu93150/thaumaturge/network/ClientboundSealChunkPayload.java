package com.leclowndu93150.thaumaturge.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.golem.seals.SealEntity;
import com.leclowndu93150.thaumaturge.platform.codec.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.leclowndu93150.thaumaturge.platform.network.CustomPacketPayload;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;

public record ClientboundSealChunkPayload(ChunkPos chunk, List<SealEntity> seals) implements CustomPacketPayload {
    public static final Type<ClientboundSealChunkPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TTIds.MODID, "seal_chunk"));

    private static final StreamCodec<RegistryFriendlyByteBuf, ChunkPos> CHUNK_POS_CODEC =
            StreamCodec.of((buf, chunk) -> buf.writeLong(chunk.toLong()), buf -> new ChunkPos(buf.readLong()));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundSealChunkPayload> STREAM_CODEC =
            StreamCodec.composite(
                    CHUNK_POS_CODEC,
                    ClientboundSealChunkPayload::chunk,
                    ByteBufCodecs.fromCodecWithRegistries(SealEntity.CODEC).apply(ByteBufCodecs.list()),
                    ClientboundSealChunkPayload::seals,
                    ClientboundSealChunkPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
