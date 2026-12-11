package com.leclowndu93150.thaumaturge.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.codec.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.leclowndu93150.thaumaturge.platform.codec.VanillaStreamCodecs;
import com.leclowndu93150.thaumaturge.platform.network.CustomPacketPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public record ClientboundTubeVentPayload(BlockPos pos, int color) implements CustomPacketPayload {
    public static final Type<ClientboundTubeVentPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TTIds.MODID, "tube_vent"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundTubeVentPayload> STREAM_CODEC =
            StreamCodec.composite(
                    VanillaStreamCodecs.BLOCK_POS,
                    ClientboundTubeVentPayload::pos,
                    ByteBufCodecs.INT,
                    ClientboundTubeVentPayload::color,
                    ClientboundTubeVentPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
