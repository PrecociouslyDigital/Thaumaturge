package com.leclowndu93150.thaumaturge.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.codec.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.leclowndu93150.thaumaturge.platform.codec.VanillaStreamCodecs;
import com.leclowndu93150.thaumaturge.platform.network.CustomPacketPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public record ClientboundGolemPressStuffPayload(BlockPos pos, byte[] stuff) implements CustomPacketPayload {
    public static final Type<ClientboundGolemPressStuffPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TTIds.MODID, "golem_press_stuff"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundGolemPressStuffPayload> STREAM_CODEC =
            StreamCodec.composite(
                    VanillaStreamCodecs.BLOCK_POS,
                    ClientboundGolemPressStuffPayload::pos,
                    ByteBufCodecs.BYTE_ARRAY,
                    ClientboundGolemPressStuffPayload::stuff,
                    ClientboundGolemPressStuffPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
